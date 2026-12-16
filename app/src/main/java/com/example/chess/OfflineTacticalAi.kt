package com.example.chess

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object OfflineTacticalAi {

    fun chooseBestMove(state: GameBoardState, difficulty: AiDifficulty): ChessMove? {
        val legalMoves = WarChessEngine.getLegalMoves(state)
        if (legalMoves.isEmpty()) return null
        if (legalMoves.size == 1) return legalMoves.first()

        val ordered = orderMoves(legalMoves)
        val depth = difficulty.searchDepth
        val maximizing = state.turn == PieceColor.ALPHA

        var bestMoves = mutableListOf<ChessMove>()
        var bestScore = if (maximizing) Int.MIN_VALUE else Int.MAX_VALUE

        for (move in ordered) {
            val next = WarChessEngine.applyMove(state, move)
            val score = alphaBeta(
                state = next,
                depth = depth - 1,
                alpha = Int.MIN_VALUE / 2,
                beta = Int.MAX_VALUE / 2,
                maximizing = !maximizing
            )
            if (maximizing) {
                if (score > bestScore) {
                    bestScore = score
                    bestMoves = mutableListOf(move)
                } else if (score == bestScore) {
                    bestMoves.add(move)
                }
            } else {
                if (score < bestScore) {
                    bestScore = score
                    bestMoves = mutableListOf(move)
                } else if (score == bestScore) {
                    bestMoves.add(move)
                }
            }
        }

        // On RECRUIT difficulty, occasionally pick from top 3 candidate moves for approachable play.
        if (difficulty == AiDifficulty.RECRUIT && ordered.size > 2 && Random.nextFloat() < 0.3f) {
            return ordered.take(3).random()
        }
        return bestMoves.randomOrNull() ?: ordered.first()
    }

    private fun alphaBeta(
        state: GameBoardState,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizing: Boolean
    ): Int {
        if (state.outcome != GameOutcome.ONGOING) {
            return when (state.outcome) {
                GameOutcome.ALPHA_WIN -> 100_000 + depth * 100
                GameOutcome.OMEGA_WIN -> -100_000 - depth * 100
                else -> 0
            }
        }
        if (depth <= 0) {
            return evaluateBoard(state)
        }

        val moves = orderMoves(WarChessEngine.getLegalMoves(state))
        if (moves.isEmpty()) return evaluateBoard(state)

        var a = alpha
        var b = beta

        return if (maximizing) {
            var value = Int.MIN_VALUE / 2
            for (move in moves) {
                val next = WarChessEngine.applyMove(state, move)
                value = max(value, alphaBeta(next, depth - 1, a, b, false))
                a = max(a, value)
                if (a >= b) break
            }
            value
        } else {
            var value = Int.MAX_VALUE / 2
            for (move in moves) {
                val next = WarChessEngine.applyMove(state, move)
                value = min(value, alphaBeta(next, depth - 1, a, b, true))
                b = min(b, value)
                if (b <= a) break
            }
            value
        }
    }

    private fun orderMoves(moves: List<ChessMove>): List<ChessMove> {
        return moves.sortedByDescending { move ->
            var score = 0
            if (move.captured != null) {
                score += 10 * move.captured.type.baseValue - move.piece.type.baseValue
            }
            if (move.promotion != null) {
                score += move.promotion.baseValue
            }
            if (move.isCastleKingSide || move.isCastleQueenSide) {
                score += 60
            }
            // Slight bonus for central squares
            if (move.to.row in 2..5 && move.to.col in 2..5) {
                score += 15
            }
            score
        }
    }

    fun evaluateBoard(state: GameBoardState): Int {
        var score = 0
        for (idx in 0 until 64) {
            val piece = state.board[idx] ?: continue
            val row = idx / 8
            val col = idx % 8
            val pstRow = if (piece.color == PieceColor.ALPHA) row else 7 - row
            val positional = when (piece.type) {
                PieceType.PAWN -> PAWN_PST[pstRow * 8 + col]
                PieceType.KNIGHT -> KNIGHT_PST[pstRow * 8 + col]
                PieceType.BISHOP -> BISHOP_PST[pstRow * 8 + col]
                PieceType.ROOK -> ROOK_PST[pstRow * 8 + col]
                PieceType.QUEEN -> QUEEN_PST[pstRow * 8 + col]
                PieceType.KING -> KING_PST[pstRow * 8 + col]
            }
            val total = piece.type.baseValue + positional
            if (piece.color == PieceColor.ALPHA) score += total else score -= total
        }
        if (state.isInCheck) {
            score += if (state.turn == PieceColor.OMEGA) 35 else -35
        }
        return score
    }

    private val PAWN_PST = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
        5, 5, 10, 27, 27, 10, 5, 5,
        0, 0, 0, 24, 24, 0, 0, 0,
        5, -5, -10, 0, 0, -10, -5, 5,
        5, 10, 10, -20, -20, 10, 10, 5,
        0, 0, 0, 0, 0, 0, 0, 0
    )

    private val KNIGHT_PST = intArrayOf(
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -30, 0, 10, 15, 15, 10, 0, -30,
        -30, 5, 15, 20, 20, 15, 5, -30,
        -30, 0, 15, 20, 20, 15, 0, -30,
        -30, 5, 10, 15, 15, 10, 5, -30,
        -40, -20, 0, 5, 5, 0, -20, -40,
        -50, -40, -30, -30, -30, -30, -40, -50
    )

    private val BISHOP_PST = intArrayOf(
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 5, 10, 10, 5, 0, -10,
        -10, 5, 5, 10, 10, 5, 5, -10,
        -10, 0, 10, 10, 10, 10, 0, -10,
        -10, 10, 10, 10, 10, 10, 10, -10,
        -10, 5, 0, 0, 0, 0, 5, -10,
        -20, -10, -10, -10, -10, -10, -10, -20
    )

    private val ROOK_PST = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        5, 10, 10, 10, 10, 10, 10, 5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        0, 0, 0, 5, 5, 0, 0, 0
    )

    private val QUEEN_PST = intArrayOf(
        -20, -10, -10, -5, -5, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 5, 5, 5, 5, 0, -10,
        -5, 0, 5, 5, 5, 5, 0, -5,
        0, 0, 5, 5, 5, 5, 0, -5,
        -10, 5, 5, 5, 5, 5, 0, -10,
        -10, 0, 5, 0, 0, 0, 0, -10,
        -20, -10, -10, -5, -5, -10, -10, -20
    )

    private val KING_PST = intArrayOf(
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -20, -30, -30, -40, -40, -30, -30, -20,
        -10, -20, -20, -20, -20, -20, -20, -10,
        20, 20, 0, 0, 0, 0, 20, 20,
        20, 30, 10, 0, 0, 10, 30, 20
    )
}
