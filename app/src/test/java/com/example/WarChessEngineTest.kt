package com.example

import com.example.chess.AiDifficulty
import com.example.chess.GameOutcome
import com.example.chess.OfflineTacticalAi
import com.example.chess.PieceColor
import com.example.chess.TacticalTrainingCatalog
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

    @Test
    fun fenRoundTripAndTrainingCatalogAreValid() {
        val initial = WarChessEngine.createInitialState()
        val fen = WarChessEngine.toFen(initial)
        val parsed = WarChessEngine.fromFen(fen)
        assertEquals(fen, WarChessEngine.toFen(parsed))

        for (puzzle in TacticalTrainingCatalog.verifiedPuzzles) {
            val pState = WarChessEngine.fromFen(puzzle.fen)
            assertEquals("Puzzle ${puzzle.id} should be ongoing", GameOutcome.ONGOING, pState.outcome)
            val solMove = WarChessEngine.findMoveByUci(pState, puzzle.solutionUci)
            assertNotNull("Puzzle ${puzzle.id} solution ${puzzle.solutionUci} must be legal", solMove)
            val after = WarChessEngine.applyMove(pState, solMove!!)
            assertTrue(
                "Puzzle ${puzzle.id} solution should check, mate, or capture",
                after.outcome == GameOutcome.ALPHA_WIN || after.isInCheck || solMove.captured != null
            )
        }

        for (endgame in TacticalTrainingCatalog.endgames) {
            val eState = WarChessEngine.fromFen(endgame.fen)
            assertEquals("Endgame ${endgame.id} should be ongoing", GameOutcome.ONGOING, eState.outcome)
            assertTrue(WarChessEngine.getLegalMoves(eState).isNotEmpty())
        }
    }

    @Test
    fun armyCatalogFiltersAndDomainLocksWorkCorrectly() {
        val ww2Germany = com.example.chess.FactionCustomization(
            colorPreset = com.example.chess.FactionColorPreset.BLACK,
            mode = com.example.chess.ArmyMode.BY_WAR,
            war = com.example.chess.HistoricalWar.WWII,
            warFaction = com.example.chess.WarFaction.GERMANY,
            activeCategory = com.example.chess.UnitCategory.ARMORED
        )
        val germTanks = com.example.chess.MilitaryArsenalCatalog.filterUnits(ww2Germany)
        assertTrue(germTanks.isNotEmpty())
        assertTrue(germTanks.all { it.warFaction == com.example.chess.WarFaction.GERMANY })

        val codAircraft = com.example.chess.FactionCustomization(
            colorPreset = com.example.chess.FactionColorPreset.BLUE,
            mode = com.example.chess.ArmyMode.BY_GAME,
            game = com.example.chess.GameFranchise.CALL_OF_DUTY,
            activeCategory = com.example.chess.UnitCategory.AIRCRAFT
        )
        val codJets = com.example.chess.MilitaryArsenalCatalog.filterUnits(codAircraft)
        assertTrue(codJets.isNotEmpty())
        assertTrue(codJets.all { it.game == com.example.chess.GameFranchise.CALL_OF_DUTY })

        // Aircraft over Forest must lock to HIGH_ALTITUDE_AIR over FOREST
        val airOverForest = com.example.chess.MilitaryArsenalCatalog.resolveEnvironment(
            preferred = com.example.chess.BattleEnvironment.FOREST,
            alpha = codAircraft,
            omega = ww2Germany
        )
        assertEquals(com.example.chess.DomainLockState.HIGH_ALTITUDE_AIR, airOverForest.domainLock)
        assertEquals(com.example.chess.BattleEnvironment.FOREST, airOverForest.environment)

        // Ship on any side must lock to SEA
        val iranShip = com.example.chess.FactionCustomization(
            colorPreset = com.example.chess.FactionColorPreset.GREEN,
            mode = com.example.chess.ArmyMode.BY_COUNTRY,
            country = com.example.chess.ArmyCountry.IRAN,
            activeCategory = com.example.chess.UnitCategory.SHIP
        )
        val seaLocked = com.example.chess.MilitaryArsenalCatalog.resolveEnvironment(
            preferred = com.example.chess.BattleEnvironment.DESERT,
            alpha = iranShip,
            omega = ww2Germany
        )
        assertEquals(com.example.chess.DomainLockState.SEA_LOCKED, seaLocked.domainLock)
        assertEquals(com.example.chess.BattleEnvironment.SEA, seaLocked.environment)
    }
}
