package com.example

import com.example.chess.AiDifficulty
import com.example.chess.GameOutcome
import com.example.chess.OfflineTacticalAi
import com.example.chess.PieceColor
import com.example.chess.WarChessEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WarChessEngineTest {

    @Test
    fun initialPositionHasTwentyLegalMoves() {
        val initial = WarChessEngine.createInitialState()
        val moves = WarChessEngine.getLegalMoves(initial)
        assertEquals(20, moves.size)
        assertEquals(PieceColor.ALPHA, initial.turn)
    }

    @Test
    fun foolsMateDetectsOmegaWin() {
        var state = WarChessEngine.createInitialState()
        val sequence = listOf("f2f3", "e7e5", "g2g4", "d8h4")
        for (uci in sequence) {
            val move = WarChessEngine.findMoveByUci(state, uci)
            assertNotNull("Expected legal move $uci", move)
            state = WarChessEngine.applyMove(state, move!!)
        }
        assertTrue(state.isInCheck)
        assertEquals(GameOutcome.OMEGA_WIN, state.outcome)
    }

    @Test
    fun offlineAiProducesLegalMove() {
        var state = WarChessEngine.createInitialState()
        val opening = WarChessEngine.findMoveByUci(state, "e2e4")!!
        state = WarChessEngine.applyMove(state, opening)
        val reply = OfflineTacticalAi.chooseBestMove(state, AiDifficulty.TACTICAL)
        assertNotNull(reply)
        assertTrue(WarChessEngine.getLegalMoves(state).contains(reply))
    }
}
