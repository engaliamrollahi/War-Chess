package com.example.ai

import android.util.Log
import com.example.chess.AiDifficulty
import com.example.chess.ChessMove
import com.example.chess.GameBoardState
import com.example.chess.PieceColor
import com.example.chess.WarChessEngine
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiTacticalRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class GeminiMoveDecision(
    val move: ChessMove,
    val tacticalReport: String,
    val modelUsed: String
)

sealed interface AdvisorStreamState {
    data object Idle : AdvisorStreamState
    data object Loading : AdvisorStreamState
    data class Streaming(val text: String) : AdvisorStreamState
    data class Success(val text: String) : AdvisorStreamState
    data class Error(val message: String) : AdvisorStreamState
}

class GeminiTacticalRepository {

    private val moveSchema = Schema.obj(
        properties = mapOf(
            "uciMove" to Schema.string(
                description = "Exact UCI move chosen from the provided legalMoves list (e.g. e7e5 or g8f6)."
            ),
            "tacticalReport" to Schema.string(
                description = "Short 1-sentence military tactical report in Persian explaining the move."
            )
        )
    )

    private fun moveConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = moveSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryMoveModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = moveConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "You are the tactical commander AI of the Omega Legion in War Chess. " +
                        "Always select one legal UCI move strictly from the legalMoves array provided, " +
                        "prioritizing checkmates, captures of undefended units, king safety, and center control. " +
                        "Write tacticalReport in concise, natural Persian."
                )
            }
        )
    }

    private val fallbackMoveModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = moveConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "You are the tactical commander AI of the Omega Legion in War Chess. " +
                        "Always select one legal UCI move strictly from the legalMoves array provided, " +
                        "prioritizing checkmates, captures of undefended units, king safety, and center control. " +
                        "Write tacticalReport in concise, natural Persian."
                )
            }
        )
    }

    private fun advisorConfig(level: ThinkingLevel) = generationConfig {
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryAdvisorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = advisorConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "تو افسر تحلیل‌گر تاکتیکی در بازی «شطرنج جنگی» هستی. " +
                        "به زبان فارسی روان و نظامی، موقعیت فعلی صفحه را تحلیل کن، تهدیدهای دشمن را بگو و بهترین حرکت پیشنهادی (با ذکر مهره و خانه مقصد) را در ۳ تا ۴ جمله کوتاه معرفی کن."
                )
            }
        )
    }

    private val fallbackAdvisorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = advisorConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "تو افسر تحلیل‌گر تاکتیکی در بازی «شطرنج جنگی» هستی. " +
                        "به زبان فارسی روان و نظامی، موقعیت فعلی صفحه را تحلیل کن، تهدیدهای دشمن را بگو و بهترین حرکت پیشنهادی (با ذکر مهره و خانه مقصد) را در ۳ تا ۴ جمله کوتاه معرفی کن."
                )
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel, String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary, PRIMARY_MODEL) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback, FALLBACK_MODEL) }
    }

    suspend fun chooseOpponentMove(
        state: GameBoardState,
        difficulty: AiDifficulty
    ): Result<GeminiMoveDecision> {
        val legalMoves = WarChessEngine.getLegalMoves(state)
        if (legalMoves.isEmpty()) {
            return Result.failure(IllegalStateException("حرکت قانونی دیگری وجود ندارد."))
        }

        val fen = WarChessEngine.toFen(state)
        val legalUciList = legalMoves.joinToString(", ") { it.toUci() }
        val lastMoves = state.moveHistory.takeLast(8).joinToString(" ") { it.toUci() }

        val prompt = """
            Current FEN: $fen
            Side to move: ${if (state.turn == PieceColor.ALPHA) "Alpha (White)" else "Omega (Black)"}
            Difficulty directive: ${difficulty.name}
            Recent moves: ${lastMoves.ifBlank { "opening" }}
            legalMoves: [$legalUciList]

            Choose the strongest tactical move from legalMoves.
        """.trimIndent()

        return try {
            val (jsonString, modelUsed) = runWithFallback(
                primary = primaryMoveModel,
                fallback = fallbackMoveModel
            ) { model, modelName ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString() to modelName
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("پاسخ خالی از هوش مصنوعی جمنای دریافت شد."))
            }

            val json = JSONObject(jsonString)
            val chosenUci = json.optString("uciMove", "").trim()
            val report = json.optString("tacticalReport", "واحدهای امگا موضع گرفتند.")
            val matchedMove = WarChessEngine.findMoveByUci(state, chosenUci)
                ?: return Result.failure(
                    IllegalStateException("حرکت پیشنهادی جمنای ($chosenUci) در لیست حرکات مجاز نبود.")
                )

            Result.success(
                GeminiMoveDecision(
                    move = matchedMove,
                    tacticalReport = report,
                    modelUsed = modelUsed
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini opponent move timed out", e)
            Result.failure(Exception("زمان پاسخگویی جمنای به پایان رسید. اتصال اینترنت را بررسی کنید.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini opponent move failed", e)
            Result.failure(e)
        }
    }

    fun streamTacticalAdvice(state: GameBoardState): Flow<AdvisorStreamState> = flow {
        emit(AdvisorStreamState.Loading)
        val legalMoves = WarChessEngine.getLegalMoves(state)
        if (legalMoves.isEmpty()) {
            emit(AdvisorStreamState.Error("نبرد به پایان رسیده و حرکتی باقی نمانده است."))
            return@flow
        }

        val fen = WarChessEngine.toFen(state)
        val legalSample = legalMoves.take(30).joinToString(", ") { it.toUci() }
        val turnLabel = if (state.turn == PieceColor.ALPHA) "نیروهای آلفا (سفید)" else "لژیون امگا (مشکی/قرمز)"
        val prompt = """
            نوبت فعلی: $turnLabel
            وضعیت کیش: ${if (state.isInCheck) "شاه در خطر کیش است!" else "عادی"}
            FEN: $fen
            حرکات مجاز نمونه: $legalSample
            لطفاً بهترین تاکتیک و حرکت بعدی را به فارسی تحلیل کن.
        """.trimIndent()

        try {
            val fullText = runWithFallback(
                primary = primaryAdvisorModel,
                fallback = fallbackAdvisorModel
            ) { model, _ ->
                val accumulated = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(AdvisorStreamState.Streaming(accumulated.toString()))
                    }
                }
                accumulated.toString()
            }

            if (fullText.isNotBlank()) {
                emit(AdvisorStreamState.Success(fullText))
            } else {
                emit(AdvisorStreamState.Error("تحلیل جمنای خالی بود."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini advisor timed out", e)
            emit(AdvisorStreamState.Error("زمان تحلیل تاکتیکی به پایان رسید. لطفاً دوباره تلاش کنید."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini advisor failed", e)
            emit(AdvisorStreamState.Error(e.localizedMessage ?: "خطا در ارتباط با سرویس جمنای."))
        }
    }
}
