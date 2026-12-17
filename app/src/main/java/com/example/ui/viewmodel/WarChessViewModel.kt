package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AdvisorStreamState
import com.example.ai.GeminiTacticalRepository
import com.example.chess.AiDifficulty
import com.example.chess.ArmyCountry
import com.example.chess.ArmyMode
import com.example.chess.BattleEnvironment
import com.example.chess.BoardTheme
import com.example.chess.BoardViewMode
import com.example.chess.ChessMove
import com.example.chess.CombatEffect
import com.example.chess.EndgameScenario
import com.example.chess.FactionColorPreset
import com.example.chess.FactionCustomization
import com.example.chess.GameBoardState
import com.example.chess.GameFranchise
import com.example.chess.GameMode
import com.example.chess.GameOutcome
import com.example.chess.HistoricalWar
import com.example.chess.MilitaryArsenalCatalog
import com.example.chess.MilitaryUnitSpec
import com.example.chess.OfflineTacticalAi
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.ResolvedBattleEnvironment
import com.example.chess.Square
import com.example.chess.TimeControlMode
import com.example.chess.UnitCategory
import com.example.chess.WarChessEngine
import com.example.chess.WarFaction
import com.example.data.CloudBattleRecord
import com.example.data.CloudCommanderProfile
import com.example.data.CloudSyncRepository
import com.example.data.LocalCommanderStats
import com.example.data.LocalPreferencesRepository
import com.example.data.PlayUpdateManager
import com.example.data.PlayUpdateUiState
import com.example.data.authStateFlow
import com.example.data.onOptionalGoogleSignInClicked
import com.example.data.signOutOptionalGoogle
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "WarChessVM"

sealed interface CloudMatchesUiState {
    data object SignedOut : CloudMatchesUiState
    data object Loading : CloudMatchesUiState
    data class Success(val matches: List<CloudBattleRecord>) : CloudMatchesUiState
    data class Error(val message: String) : CloudMatchesUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class WarChessViewModel(
    private val localPrefs: LocalPreferencesRepository,
    private val cloudSync: CloudSyncRepository,
    private val geminiRepo: GeminiTacticalRepository,
    private val playUpdateManager: PlayUpdateManager
) : ViewModel() {

    private val auth = Firebase.auth

    private val _boardState = MutableStateFlow(WarChessEngine.createInitialState())
    val boardState: StateFlow<GameBoardState> = _boardState.asStateFlow()

    private val _undoStack = mutableListOf<GameBoardState>()

    private val _gameMode = MutableStateFlow(GameMode.OFFLINE_AI)
    val gameMode: StateFlow<GameMode> = _gameMode.asStateFlow()

    private val _activeTimeControl = MutableStateFlow(TimeControlMode.NO_LIMIT)
    val activeTimeControl: StateFlow<TimeControlMode> = _activeTimeControl.asStateFlow()

    private val _alphaClockSeconds = MutableStateFlow(0)
    val alphaClockSeconds: StateFlow<Int> = _alphaClockSeconds.asStateFlow()

    private val _omegaClockSeconds = MutableStateFlow(0)
    val omegaClockSeconds: StateFlow<Int> = _omegaClockSeconds.asStateFlow()

    private val _timeoutBanner = MutableStateFlow<String?>(null)
    val timeoutBanner: StateFlow<String?> = _timeoutBanner.asStateFlow()

    private val _selectedSquare = MutableStateFlow<Square?>(null)
    val selectedSquare: StateFlow<Square?> = _selectedSquare.asStateFlow()

    private val _legalMovesForSelected = MutableStateFlow<List<ChessMove>>(emptyList())
    val legalMovesForSelected: StateFlow<List<ChessMove>> = _legalMovesForSelected.asStateFlow()

    private val _pendingPromotionChoices = MutableStateFlow<List<ChessMove>>(emptyList())
    val pendingPromotionChoices: StateFlow<List<ChessMove>> = _pendingPromotionChoices.asStateFlow()

    private val _boardFlipped = MutableStateFlow(false)
    val boardFlipped: StateFlow<Boolean> = _boardFlipped.asStateFlow()

    private val _aiThinking = MutableStateFlow(false)
    val aiThinking: StateFlow<Boolean> = _aiThinking.asStateFlow()

    private val _aiStatusBanner = MutableStateFlow<String?>(null)
    val aiStatusBanner: StateFlow<String?> = _aiStatusBanner.asStateFlow()

    private val _aiErrorBanner = MutableStateFlow<String?>(null)
    val aiErrorBanner: StateFlow<String?> = _aiErrorBanner.asStateFlow()

    private val _combatEffect = MutableStateFlow<CombatEffect?>(null)
    val combatEffect: StateFlow<CombatEffect?> = _combatEffect.asStateFlow()

    private val _advisorState = MutableStateFlow<AdvisorStreamState>(AdvisorStreamState.Idle)
    val advisorState: StateFlow<AdvisorStreamState> = _advisorState.asStateFlow()

    private val _cloudSyncStatus = MutableStateFlow<String?>(null)
    val cloudSyncStatus: StateFlow<String?> = _cloudSyncStatus.asStateFlow()

    val localStats: StateFlow<LocalCommanderStats> = localPrefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalCommanderStats())

    val resolvedEnvironment: StateFlow<ResolvedBattleEnvironment> = localStats
        .map { stats ->
            MilitaryArsenalCatalog.resolveEnvironment(
                preferred = stats.battleEnvironment,
                alpha = stats.alphaLoadout,
                omega = stats.omegaLoadout
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            MilitaryArsenalCatalog.resolveEnvironment(
                preferred = BattleEnvironment.DESERT,
                alpha = FactionCustomization(FactionColorPreset.BLUE),
                omega = FactionCustomization(FactionColorPreset.RED)
            )
        )

    val currentUser: StateFlow<FirebaseUser?> = auth.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), auth.currentUser)

    val cloudProfile: StateFlow<CloudCommanderProfile?> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.uid.isBlank()) flowOf(null)
            else cloudSync.observeProfile(user.uid)
                .catch { error ->
                    if (error is CancellationException) throw error
                    Log.w(TAG, "Profile stream error", error)
                    emit(null)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val cloudMatchesState: StateFlow<CloudMatchesUiState> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.uid.isBlank()) {
                flowOf(CloudMatchesUiState.SignedOut)
            } else {
                cloudSync.observeRecentMatches(user.uid)
                    .map<List<CloudBattleRecord>, CloudMatchesUiState> { CloudMatchesUiState.Success(it) }
                    .catch { error ->
                        if (error is CancellationException) throw error
                        Log.w(TAG, "Matches stream error", error)
                        emit(CloudMatchesUiState.Error(error.localizedMessage ?: "خطا در دریافت سوابق ابری"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudMatchesUiState.SignedOut)

    val playUpdateState: StateFlow<PlayUpdateUiState> = playUpdateManager.state

    private var aiJob: Job? = null
    private var advisorJob: Job? = null
    private var clockJob: Job? = null
    private var hasRecordedCurrentMatch = false
    private var initialPrefsLoaded = false

    init {
        viewModelScope.launch {
            localPrefs.settingsFlow.collect { prefs ->
                if (!initialPrefsLoaded && _boardState.value.moveHistory.isEmpty()) {
                    initialPrefsLoaded = true
                    _gameMode.value = prefs.defaultMode
                    _activeTimeControl.value = prefs.timeControl
                    _alphaClockSeconds.value = prefs.timeControl.initialSeconds
                    _omegaClockSeconds.value = prefs.timeControl.initialSeconds
                }
            }
        }
        playUpdateManager.registerListener()
        playUpdateManager.checkForLightweightUpdate(userInitiated = false)
    }

    override fun onCleared() {
        super.onCleared()
        clockJob?.cancel()
        playUpdateManager.unregisterListener()
    }

    fun selectMode(mode: GameMode) {
        if (_gameMode.value == mode) return
        _gameMode.value = mode
        viewModelScope.launch { localPrefs.setDefaultMode(mode) }
        startNewGame()
    }

    fun selectDifficulty(difficulty: AiDifficulty) {
        viewModelScope.launch { localPrefs.setDifficulty(difficulty) }
    }

    fun setBoardViewMode(mode: BoardViewMode) {
        viewModelScope.launch { localPrefs.setBoardViewMode(mode) }
    }

    fun setBoardTheme(theme: BoardTheme) {
        viewModelScope.launch { localPrefs.setBoardTheme(theme) }
    }

    fun setTimeControl(mode: TimeControlMode) {
        _activeTimeControl.value = mode
        viewModelScope.launch { localPrefs.setTimeControl(mode) }
        startNewGame(mode)
    }

    fun setCameraTilt(degrees: Float) {
        viewModelScope.launch { localPrefs.setCameraTilt(degrees) }
    }

    fun setCombatVfx(enabled: Boolean) {
        viewModelScope.launch { localPrefs.setCombatVfx(enabled) }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { localPrefs.setHaptics(enabled) }
    }

    fun setAutoFlipPvp(enabled: Boolean) {
        viewModelScope.launch { localPrefs.setAutoFlipPvp(enabled) }
    }

    fun setBattleEnvironment(env: BattleEnvironment) {
        viewModelScope.launch { localPrefs.setBattleEnvironment(env) }
    }

    private fun currentLoadout(side: PieceColor): FactionCustomization =
        if (side == PieceColor.ALPHA) localStats.value.alphaLoadout else localStats.value.omegaLoadout

    private fun saveLoadout(side: PieceColor, loadout: FactionCustomization) {
        viewModelScope.launch {
            if (side == PieceColor.ALPHA) {
                localPrefs.setAlphaLoadout(loadout)
            } else {
                localPrefs.setOmegaLoadout(loadout)
            }
        }
    }

    private fun normalizeAndApplyCategory(
        base: FactionCustomization,
        desiredCategory: UnitCategory = base.activeCategory,
        resetPieceOverrides: Boolean = true
    ): FactionCustomization {
        val available = MilitaryArsenalCatalog.availableCategoriesFor(base)
        val safeCat = if (desiredCategory in available) {
            desiredCategory
        } else {
            available.firstOrNull() ?: UnitCategory.INFANTRY
        }
        val unitsMap = if (resetPieceOverrides) {
            val matching = MilitaryArsenalCatalog.filterUnits(base, safeCat)
            if (matching.isEmpty()) {
                emptyMap()
            } else {
                PieceType.entries.associateWith { pt ->
                    (matching.firstOrNull { it.suggestedRole == pt } ?: matching.first()).id
                }
            }
        } else {
            base.unitIdsByPiece
        }
        return base.copy(activeCategory = safeCat, unitIdsByPiece = unitsMap)
    }

    fun updateFactionColor(side: PieceColor, preset: FactionColorPreset) {
        val updated = currentLoadout(side).copy(colorPreset = preset)
        saveLoadout(side, updated)
    }

    fun updateFactionMode(side: PieceColor, mode: ArmyMode) {
        val updated = normalizeAndApplyCategory(currentLoadout(side).copy(mode = mode))
        saveLoadout(side, updated)
    }

    fun updateFactionCountry(side: PieceColor, country: ArmyCountry) {
        val updated = normalizeAndApplyCategory(currentLoadout(side).copy(country = country))
        saveLoadout(side, updated)
    }

    fun updateFactionWar(side: PieceColor, war: HistoricalWar) {
        val defaultFaction = war.factions.first()
        val updated = normalizeAndApplyCategory(
            currentLoadout(side).copy(war = war, warFaction = defaultFaction)
        )
        saveLoadout(side, updated)
    }

    fun updateFactionWarFaction(side: PieceColor, faction: WarFaction) {
        val updated = normalizeAndApplyCategory(currentLoadout(side).copy(warFaction = faction))
        saveLoadout(side, updated)
    }

    fun updateFactionGame(side: PieceColor, game: GameFranchise) {
        val updated = normalizeAndApplyCategory(currentLoadout(side).copy(game = game))
        saveLoadout(side, updated)
    }

    fun updateFactionCategory(side: PieceColor, category: UnitCategory) {
        val cur = currentLoadout(side)
        val available = MilitaryArsenalCatalog.availableCategoriesFor(cur)
        if (category !in available) return
        val updated = normalizeAndApplyCategory(cur, desiredCategory = category, resetPieceOverrides = true)
        saveLoadout(side, updated)
    }

    fun equipUnitForSide(side: PieceColor, targetPiece: PieceType?, spec: MilitaryUnitSpec) {
        val cur = currentLoadout(side)
        val nextMap = if (targetPiece == null) {
            PieceType.entries.associateWith { spec.id }
        } else {
            cur.unitIdsByPiece + (targetPiece to spec.id)
        }
        saveLoadout(
            side,
            cur.copy(activeCategory = spec.category, unitIdsByPiece = nextMap)
        )
    }

    fun resetSideLoadout(side: PieceColor) {
        val defaultColor = if (side == PieceColor.ALPHA) FactionColorPreset.BLUE else FactionColorPreset.RED
        saveLoadout(side, FactionCustomization(colorPreset = defaultColor))
    }

    fun toggleBoardFlip() {
        _boardFlipped.value = !_boardFlipped.value
    }

    fun recordPuzzleAttempt(solved: Boolean) {
        viewModelScope.launch { localPrefs.recordPuzzleResult(solved) }
    }

    fun recordVisionScore(score: Int) {
        viewModelScope.launch { localPrefs.recordVisionScore(score) }
    }

    fun startEndgameDrill(scenario: EndgameScenario) {
        aiJob?.cancel()
        advisorJob?.cancel()
        clockJob?.cancel()
        _gameMode.value = GameMode.OFFLINE_AI
        _activeTimeControl.value = TimeControlMode.NO_LIMIT
        _alphaClockSeconds.value = 0
        _omegaClockSeconds.value = 0
        _timeoutBanner.value = null
        _aiThinking.value = false
        _aiStatusBanner.value = "تمرین آخر بازی: ${scenario.title}"
        _aiErrorBanner.value = null
        _advisorState.value = AdvisorStreamState.Idle
        _selectedSquare.value = null
        _legalMovesForSelected.value = emptyList()
        _pendingPromotionChoices.value = emptyList()
        _combatEffect.value = null
        _undoStack.clear()
        _boardFlipped.value = false
        hasRecordedCurrentMatch = false
        _boardState.value = WarChessEngine.fromFen(scenario.fen)
    }

    fun startNewGame(overrideTimeControl: TimeControlMode? = null) {
        aiJob?.cancel()
        advisorJob?.cancel()
        clockJob?.cancel()
        val tc = overrideTimeControl ?: _activeTimeControl.value
        _activeTimeControl.value = tc
        _alphaClockSeconds.value = tc.initialSeconds
        _omegaClockSeconds.value = tc.initialSeconds
        _timeoutBanner.value = null
        _aiThinking.value = false
        _aiStatusBanner.value = null
        _aiErrorBanner.value = null
        _advisorState.value = AdvisorStreamState.Idle
        _selectedSquare.value = null
        _legalMovesForSelected.value = emptyList()
        _pendingPromotionChoices.value = emptyList()
        _combatEffect.value = null
        _undoStack.clear()
        hasRecordedCurrentMatch = false
        _boardState.value = WarChessEngine.createInitialState()
    }

    private fun startClockIfNeeded() {
        val tc = _activeTimeControl.value
        if (tc == TimeControlMode.NO_LIMIT) return
        if (clockJob?.isActive == true) return
        clockJob = viewModelScope.launch {
            while (_boardState.value.outcome == GameOutcome.ONGOING && _timeoutBanner.value == null) {
                delay(1000L)
                if (_boardState.value.outcome != GameOutcome.ONGOING || _timeoutBanner.value != null) break
                val turn = _boardState.value.turn
                if (turn == PieceColor.ALPHA) {
                    val next = (_alphaClockSeconds.value - 1).coerceAtLeast(0)
                    _alphaClockSeconds.value = next
                    if (next == 0) {
                        handleClockFlagged(PieceColor.ALPHA)
                        break
                    }
                } else {
                    val next = (_omegaClockSeconds.value - 1).coerceAtLeast(0)
                    _omegaClockSeconds.value = next
                    if (next == 0) {
                        handleClockFlagged(PieceColor.OMEGA)
                        break
                    }
                }
            }
        }
    }

    private fun handleClockFlagged(flaggedSide: PieceColor) {
        aiJob?.cancel()
        _aiThinking.value = false
        val outcome = if (flaggedSide == PieceColor.ALPHA) GameOutcome.OMEGA_WIN else GameOutcome.ALPHA_WIN
        _timeoutBanner.value = if (flaggedSide == PieceColor.ALPHA) {
            "زمان نیروهای آلفا به پایان رسید!"
        } else {
            "زمان لژیون امگا به پایان رسید! پیروزی آلفا."
        }
        val finalState = _boardState.value.copy(outcome = outcome)
        _boardState.value = finalState
        handleMatchCompleted(finalState)
    }

    fun undoLastTurn() {
        if (_aiThinking.value || _undoStack.isEmpty()) return
        val mode = _gameMode.value
        val stepsBack = if (mode != GameMode.LOCAL_PVP && _undoStack.size >= 2) 2 else 1
        repeat(stepsBack) {
            if (_undoStack.isNotEmpty()) {
                _boardState.value = _undoStack.removeAt(_undoStack.lastIndex)
            }
        }
        _selectedSquare.value = null
        _legalMovesForSelected.value = emptyList()
        _aiStatusBanner.value = null
        _aiErrorBanner.value = null
        _timeoutBanner.value = null
        hasRecordedCurrentMatch = false
    }

    fun onSquareTapped(square: Square) {
        val current = _boardState.value
        if (current.outcome != GameOutcome.ONGOING) return
        if (_aiThinking.value) return
        if (_gameMode.value != GameMode.LOCAL_PVP && current.turn == PieceColor.OMEGA) return

        val selected = _selectedSquare.value
        val matchingMoves = _legalMovesForSelected.value.filter { it.to == square }

        if (selected != null && matchingMoves.isNotEmpty()) {
            if (matchingMoves.size > 1 && matchingMoves.any { it.promotion != null }) {
                _pendingPromotionChoices.value = matchingMoves
                return
            }
            executeMove(matchingMoves.first())
            return
        }

        val tappedPiece = current.board[square.index]
        if (tappedPiece != null && tappedPiece.color == current.turn) {
            if (selected == square) {
                _selectedSquare.value = null
                _legalMovesForSelected.value = emptyList()
            } else {
                _selectedSquare.value = square
                _legalMovesForSelected.value = WarChessEngine.getLegalMovesFrom(current, square)
            }
        } else {
            _selectedSquare.value = null
            _legalMovesForSelected.value = emptyList()
        }
    }

    fun choosePromotionMove(move: ChessMove) {
        _pendingPromotionChoices.value = emptyList()
        executeMove(move)
    }

    fun dismissPromotionDialog() {
        _pendingPromotionChoices.value = emptyList()
    }

    private fun executeMove(move: ChessMove) {
        val prev = _boardState.value
        _undoStack.add(prev)

        val next = WarChessEngine.applyMove(prev, move)
        _boardState.value = next
        _selectedSquare.value = null
        _legalMovesForSelected.value = emptyList()
        _aiErrorBanner.value = null
        _combatEffect.value = CombatEffect(
            id = System.nanoTime(),
            from = move.from,
            to = move.to,
            attacker = move.piece,
            isCapture = move.captured != null || move.isEnPassant
        )

        if (_activeTimeControl.value != TimeControlMode.NO_LIMIT && next.outcome == GameOutcome.ONGOING) {
            startClockIfNeeded()
        }

        if (_gameMode.value == GameMode.LOCAL_PVP && localStats.value.autoFlipInPvp && next.outcome == GameOutcome.ONGOING) {
            _boardFlipped.value = next.turn == PieceColor.OMEGA
        }

        if (next.outcome != GameOutcome.ONGOING) {
            clockJob?.cancel()
            handleMatchCompleted(next)
            return
        }

        if (_gameMode.value != GameMode.LOCAL_PVP && next.turn == PieceColor.OMEGA) {
            triggerAiTurn(next)
        }
    }

    fun retryGeminiTurn() {
        val current = _boardState.value
        if (current.outcome == GameOutcome.ONGOING && current.turn == PieceColor.OMEGA && !_aiThinking.value) {
            triggerAiTurn(current)
        }
    }

    private fun triggerAiTurn(state: GameBoardState) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _aiThinking.value = true
            _aiErrorBanner.value = null
            val difficulty = localStats.value.difficulty

            if (_gameMode.value == GameMode.OFFLINE_AI) {
                _aiStatusBanner.value = "موتور آفلاین در حال محاسبه تاکتیک..."
                delay(280)
                val chosen = withContext(Dispatchers.Default) {
                    OfflineTacticalAi.chooseBestMove(state, difficulty)
                }
                _aiThinking.value = false
                if (chosen != null) {
                    _aiStatusBanner.value = "حرکت آفلاین: ${chosen.toTacticalNotation()}"
                    executeMove(chosen)
                }
            } else if (_gameMode.value == GameMode.GEMINI_AI) {
                _aiStatusBanner.value = "فرمانده جمنای در حال تحلیل میدان نبرد..."
                val result = geminiRepo.chooseOpponentMove(state, difficulty)
                _aiThinking.value = false
                result.onSuccess { decision ->
                    _aiStatusBanner.value = "جمنای (${decision.modelUsed}): ${decision.tacticalReport}"
                    executeMove(decision.move)
                }.onFailure { err ->
                    Log.e(TAG, "Gemini AI move failed", err)
                    _aiStatusBanner.value = null
                    _aiErrorBanner.value = err.localizedMessage
                        ?: "خطا در ارتباط با هوش مصنوعی جمنای. می‌توانید دوباره تلاش کنید یا به حالت آفلاین بروید."
                }
            } else {
                _aiThinking.value = false
            }
        }
    }

    fun requestGeminiAdvice() {
        advisorJob?.cancel()
        advisorJob = viewModelScope.launch {
            geminiRepo.streamTacticalAdvice(_boardState.value).collect { state ->
                _advisorState.value = state
            }
        }
    }

    fun dismissAdvisor() {
        advisorJob?.cancel()
        _advisorState.value = AdvisorStreamState.Idle
    }

    private fun handleMatchCompleted(finalState: GameBoardState) {
        if (hasRecordedCurrentMatch) return
        hasRecordedCurrentMatch = true

        val outcomeCode = when (finalState.outcome) {
            GameOutcome.ALPHA_WIN -> "WIN"
            GameOutcome.OMEGA_WIN -> "LOSS"
            else -> "DRAW"
        }

        val timeMode = _activeTimeControl.value
        viewModelScope.launch {
            localPrefs.recordMatchResult(outcomeCode, timeMode)
            if (auth.currentUser != null) {
                val latest = localStats.value
                val commanderName = auth.currentUser?.displayName ?: "فرمانده آلفا"
                val pgn = finalState.moveHistory.joinToString(" ") { it.toUci() }
                val note = _aiStatusBanner.value ?: _timeoutBanner.value
                val syncProfile = cloudSync.syncProfileStats(
                    commanderName = commanderName,
                    wins = latest.wins,
                    losses = latest.losses,
                    draws = latest.draws,
                    rating = latest.rating
                )
                val saveMatch = cloudSync.saveBattleRecord(
                    mode = _gameMode.value,
                    outcome = outcomeCode,
                    difficulty = latest.difficulty,
                    moveCount = finalState.moveHistory.size,
                    pgnSummary = pgn,
                    aiNotes = note
                )
                if (syncProfile.isSuccess && saveMatch.isSuccess) {
                    _cloudSyncStatus.value = "نتیجه نبرد در فضای ابری فایربیس ذخیره شد."
                } else {
                    _cloudSyncStatus.value = "نتیجه به صورت محلی ذخیره شد (خطا در همگام‌سازی ابری)."
                }
            }
        }
    }

    fun signInWithGoogleOptional(context: Context) {
        val credentialManager = CredentialManager.create(context)
        _cloudSyncStatus.value = "در حال اتصال اختیاری به حساب گوگل..."
        onOptionalGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                viewModelScope.launch {
                    val latest = localStats.value
                    val name = auth.currentUser?.displayName ?: "فرمانده آلفا"
                    val res = cloudSync.syncProfileStats(
                        commanderName = name,
                        wins = latest.wins,
                        losses = latest.losses,
                        draws = latest.draws,
                        rating = latest.rating
                    )
                    _cloudSyncStatus.value = if (res.isSuccess) {
                        "اتصال به ابر فایربیس برقرار و آمار همگام‌سازی شد."
                    } else {
                        "ورود انجام شد اما همگام‌سازی ابری با خطا مواجه شد."
                    }
                }
            },
            onAuthError = { msg -> _cloudSyncStatus.value = msg },
            onAuthCancelled = { _cloudSyncStatus.value = "ورود لغو شد؛ بازی بدون ورود ادامه دارد." },
            scope = viewModelScope
        )
    }

    fun signOutCloud(context: Context) {
        val credentialManager = CredentialManager.create(context)
        signOutOptionalGoogle(credentialManager, viewModelScope) {
            _cloudSyncStatus.value = "از حساب ابری خارج شدید. داده‌های آفلاین محفوظ هستند."
        }
    }

    fun syncNowManually() {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            _cloudSyncStatus.value = "در حال همگام‌سازی با Firestore..."
            val latest = localStats.value
            val res = cloudSync.syncProfileStats(
                commanderName = user.displayName ?: "فرمانده آلفا",
                wins = latest.wins,
                losses = latest.losses,
                draws = latest.draws,
                rating = latest.rating
            )
            _cloudSyncStatus.value = if (res.isSuccess) {
                "همگام‌سازی ابری با موفقیت انجام شد."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "خطا در همگام‌سازی ابری."
            }
        }
    }

    fun checkPlayUpdates() {
        playUpdateManager.checkForLightweightUpdate(userInitiated = true)
    }

    fun launchPlayUpdate(
        info: com.google.android.play.core.appupdate.AppUpdateInfo,
        launcher: ActivityResultLauncher<IntentSenderRequest>
    ) {
        playUpdateManager.startFlexibleUpdate(info, launcher)
    }

    fun completePlayUpdate() {
        playUpdateManager.completeUpdate()
    }
}
