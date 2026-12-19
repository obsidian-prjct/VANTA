package com.vanta.sharedreality.core

enum class PlayerId { HOST, CLIENT }
enum class MatchPhase { WAITING, CALIBRATING, READY, RUNNING, FINISHED }

data class PlayerState(
    val id: PlayerId,
    val displayName: String,
    val shield: Int = 100,
    val score: Int = 0,
    val connected: Boolean = true
)

data class EnergyTarget(
    val id: String,
    val points: Int,
    val active: Boolean = true
)

data class MatchState(
    val matchId: String,
    val phase: MatchPhase = MatchPhase.WAITING,
    val remainingMillis: Long = 180_000,
    val players: Map<PlayerId, PlayerState>,
    val targets: Map<String, EnergyTarget> = emptyMap(),
    val acceptedEventIds: Set<String> = emptySet(),
    val revision: Long = 0
) {
    init {
        require(matchId.isNotBlank())
        require(remainingMillis in 0..180_000)
        require(players.keys.containsAll(PlayerId.entries))
        require(players.values.all { it.shield in 0..100 && it.score >= 0 })
        require(revision >= 0)
    }
}

sealed interface MatchResult {
    data class Accepted(val state: MatchState, val awardedPoints: Int) : MatchResult
    data class Rejected(val reason: String) : MatchResult
}

/** Pure deterministic match rules. Only the host should own an instance during a live match. */
class MatchEngine(initial: MatchState) {
    var state: MatchState = initial
        private set

    fun beginCalibration(): MatchResult = transition(MatchPhase.WAITING, MatchPhase.CALIBRATING)
    fun calibrationPassed(): MatchResult = transition(MatchPhase.CALIBRATING, MatchPhase.READY)

    fun start(): MatchResult {
        if (state.phase != MatchPhase.READY) return MatchResult.Rejected("Match is not calibrated and ready")
        state = state.copy(phase = MatchPhase.RUNNING, revision = state.revision + 1)
        return MatchResult.Accepted(state, 0)
    }

    fun collectTarget(player: PlayerId, targetId: String, eventId: String): MatchResult {
        if (state.phase != MatchPhase.RUNNING) return MatchResult.Rejected("Match is not running")
        if (eventId.isBlank() || eventId.length > 80) return MatchResult.Rejected("Invalid event identifier")
        if (eventId in state.acceptedEventIds) return MatchResult.Rejected("Duplicate event")
        val target = state.targets[targetId] ?: return MatchResult.Rejected("Unknown target")
        if (!target.active) return MatchResult.Rejected("Target already collected")
        val currentPlayer = state.players[player] ?: return MatchResult.Rejected("Unknown player")
        if (!currentPlayer.connected) return MatchResult.Rejected("Player is disconnected")
        val updatedPlayer = currentPlayer.copy(score = currentPlayer.score + target.points)
        state = state.copy(
            players = state.players + (player to updatedPlayer),
            targets = state.targets + (targetId to target.copy(active = false)),
            acceptedEventIds = state.acceptedEventIds + eventId,
            revision = state.revision + 1
        )
        return MatchResult.Accepted(state, target.points)
    }

    fun tick(elapsedMillis: Long): MatchResult {
        if (state.phase != MatchPhase.RUNNING) return MatchResult.Rejected("Match is not running")
        if (elapsedMillis !in 1..5_000) return MatchResult.Rejected("Invalid timer delta")
        val left = (state.remainingMillis - elapsedMillis).coerceAtLeast(0)
        state = state.copy(
            remainingMillis = left,
            phase = if (left == 0L) MatchPhase.FINISHED else MatchPhase.RUNNING,
            revision = state.revision + 1
        )
        return MatchResult.Accepted(state, 0)
    }

    fun setConnected(player: PlayerId, connected: Boolean): MatchResult {
        val current = state.players[player] ?: return MatchResult.Rejected("Unknown player")
        if (state.phase == MatchPhase.FINISHED) return MatchResult.Rejected("Match has finished")
        state = state.copy(
            players = state.players + (player to current.copy(connected = connected)),
            revision = state.revision + 1
        )
        return MatchResult.Accepted(state, 0)
    }

    private fun transition(from: MatchPhase, to: MatchPhase): MatchResult {
        if (state.phase != from) return MatchResult.Rejected("Invalid transition: ${state.phase} -> $to")
        state = state.copy(phase = to, revision = state.revision + 1)
        return MatchResult.Accepted(state, 0)
    }
}
