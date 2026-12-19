package com.vanta.sharedreality.core

import org.junit.Assert.*
import org.junit.Test

class MatchEngineTest {
    private fun engine(): MatchEngine = MatchEngine(
        MatchState(
            matchId = "test-match",
            phase = MatchPhase.READY,
            players = mapOf(
                PlayerId.HOST to PlayerState(PlayerId.HOST, "Host"),
                PlayerId.CLIENT to PlayerState(PlayerId.CLIENT, "Client")
            ),
            targets = mapOf("orb-1" to EnergyTarget("orb-1", 25))
        )
    )

    @Test fun awardsTargetPointsOnHostRuleEngine() {
        val engine = engine()
        assertTrue(engine.start() is MatchResult.Accepted)
        val result = engine.collectTarget(PlayerId.HOST, "orb-1", "evt-1")
        assertTrue(result is MatchResult.Accepted)
        assertEquals(25, engine.state.players.getValue(PlayerId.HOST).score)
        assertFalse(engine.state.targets.getValue("orb-1").active)
    }

    @Test fun rejectsDuplicateEventsAndSecondCollection() {
        val engine = engine()
        engine.start()
        assertTrue(engine.collectTarget(PlayerId.HOST, "orb-1", "evt-1") is MatchResult.Accepted)
        assertTrue(engine.collectTarget(PlayerId.CLIENT, "orb-1", "evt-2") is MatchResult.Rejected)
        assertTrue(engine.collectTarget(PlayerId.HOST, "orb-1", "evt-1") is MatchResult.Rejected)
    }

    @Test fun timerFinishesAtZeroAndRejectsLargeDeltas() {
        val engine = engine()
        engine.start()
        assertTrue(engine.tick(5_001) is MatchResult.Rejected)
        assertTrue(engine.tick(5_000) is MatchResult.Accepted)
        repeat(35) { engine.tick(5_000) }
        assertEquals(MatchPhase.FINISHED, engine.state.phase)
        assertEquals(0L, engine.state.remainingMillis)
    }

    @Test fun cannotStartBeforeCalibration() {
        val initial = engine().state.copy(phase = MatchPhase.WAITING)
        val engine = MatchEngine(initial)
        assertTrue(engine.start() is MatchResult.Rejected)
    }
}
