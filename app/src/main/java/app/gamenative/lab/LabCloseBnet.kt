package app.gamenative.lab

/**
 * „Battle.net nach dem Spielstart beenden“ (Schalter in „Erweitert“, Vorgabe aus). Die Entscheidung ist rein: sie bekommt jede Sekunde den Stand
 * (Spielfenster da? `Battle.net.exe` läuft?) und sagt, was zu tun ist. Beendet wird **nur** `Battle.net.exe`, nie der Agent und nie das Spiel,
 * und nie wird etwas neu gestartet. Die Ausführung (Prozesse lesen, Signal senden, Zeile schreiben) steht in `LabLiveTick`.
 */
object LabCloseBnet {
    /** So lange nach dem ersten Auftauchen des Spielfensters wird gewartet (das Spiel meldet sich erst nach einigen Sekunden an). */
    const val WAIT_MS = 60_000L

    /** Ein Abstand zwischen Nachfassen. Höchstens [MAX_ATTEMPTS] Versuche, nach [GIVE_UP_MS] seit dem ersten wird aufgegeben. */
    const val RETRY_EVERY_MS = 3_000L
    const val MAX_ATTEMPTS = 3
    const val GIVE_UP_MS = 10_000L

    /** So lange darf das Spielfenster fehlen, bevor es als verschwunden gilt (es öffnet sich beim Start kurz mehrfach neu, wie bei der Spielsteuerung). */
    const val GONE_AFTER_MS = LabGameControlsLogic.GONE_AFTER_MS

    enum class Phase { OFF, WAITING_FOR_WINDOW, WAITING, ATTEMPTING, DONE, SKIPPED }

    /**
     * [windowSeenAtMs]: Zeit, zu der das Spielfenster zuerst gesehen wurde; [absentSinceMs]: seit wann es fehlt; [firstAttemptMs] und
     * [lastAttemptMs]: Zeiten der Versuche; [attempts]: Zahl der Versuche; [doneAfterMs]: Dauer seit dem ersten Spielfenster bis zum Ergebnis.
     */
    data class State(
        val phase: Phase,
        val windowSeenAtMs: Long? = null,
        val absentSinceMs: Long? = null,
        val firstAttemptMs: Long? = null,
        val lastAttemptMs: Long? = null,
        val attempts: Int = 0,
        val doneAfterMs: Long? = null,
        val skipReason: String? = null,
    ) {
        val finished: Boolean get() = phase == Phase.OFF || phase == Phase.DONE || phase == Phase.SKIPPED
    }

    sealed class Action {
        object None : Action()

        /** Das Spielfenster wurde zuerst gesehen: in [WAIT_MS] wird entschieden. */
        object Schedule : Action()

        /** Versuch [attempt] (1 bis [MAX_ATTEMPTS]): der erste ist die reguläre Beendigung (SIGTERM), das Nachfassen ist hart ([force]). */
        data class Terminate(val attempt: Int, val force: Boolean) : Action()

        data class Done(val afterMs: Long) : Action()
        data class Skip(val reason: String) : Action()
    }

    data class Step(val state: State, val action: Action = Action.None)

    fun initial(enabled: Boolean): State = State(if (enabled) Phase.WAITING_FOR_WINDOW else Phase.OFF)

    private fun skip(state: State, reason: String) = Step(state.copy(phase = Phase.SKIPPED, skipReason = reason), Action.Skip(reason))

    /** Ein Schritt zur Zeit [nowMs]. [gameWindow]: im Schnappschuss der Fensterliste steht das Spielfenster; [bnetRunning]: es läuft mindestens ein `Battle.net.exe`. */
    fun onTick(state: State, nowMs: Long, gameWindow: Boolean, bnetRunning: Boolean): Step {
        if (state.finished) return Step(state)
        if (state.phase == Phase.WAITING_FOR_WINDOW) {
            if (!gameWindow) return Step(state)
            return Step(state.copy(phase = Phase.WAITING, windowSeenAtMs = nowMs, absentSinceMs = null), Action.Schedule)
        }
        val seenAt = state.windowSeenAtMs ?: nowMs
        val since = if (gameWindow) null else (state.absentSinceMs ?: nowMs)
        val tracked = state.copy(absentSinceMs = since)
        // Ist Battle.net nach einem Versuch weg, ist es gelungen, auch wenn das Spielfenster im selben Augenblick fehlt.
        if (state.phase == Phase.ATTEMPTING && !bnetRunning) {
            return Step(tracked.copy(phase = Phase.DONE, doneAfterMs = nowMs - seenAt), Action.Done(nowMs - seenAt))
        }
        if (since != null && nowMs - since >= GONE_AFTER_MS) {
            val where = if (state.phase == Phase.WAITING) "before the wait of ${WAIT_MS / 1000} s was over" else "during the attempts"
            return skip(tracked, "game window gone $where")
        }
        if (state.phase == Phase.WAITING) {
            if (nowMs - seenAt < WAIT_MS || !gameWindow) return Step(tracked)
            if (!bnetRunning) return skip(tracked, "Battle.net.exe is not running")
            val first = tracked.copy(phase = Phase.ATTEMPTING, firstAttemptMs = nowMs, lastAttemptMs = nowMs, attempts = 1)
            return Step(first, Action.Terminate(1, force = false))
        }
        // ATTEMPTING
        val firstAt = state.firstAttemptMs ?: nowMs
        if (nowMs - firstAt >= GIVE_UP_MS) {
            return skip(tracked, "Battle.net.exe still running after ${state.attempts} attempt${if (state.attempts == 1) "" else "s"} in ${GIVE_UP_MS / 1000} s")
        }
        val lastAt = state.lastAttemptMs ?: nowMs
        if (state.attempts < MAX_ATTEMPTS && nowMs - lastAt >= RETRY_EVERY_MS) {
            val next = state.attempts + 1
            return Step(tracked.copy(attempts = next, lastAttemptMs = nowMs), Action.Terminate(next, force = true))
        }
        return Step(tracked)
    }

    /** Die Prozesse, die beendet werden dürfen: genau die der Art `Battle.net.exe`, nie `Agent.exe`, ein `Wow*.exe` oder etwas anderes. */
    fun pidsToClose(reads: List<LabProcRead>): List<Int> = reads.filter { it.kind == LabProcKind.BATTLE_NET }.map { it.pid }

    fun headerLine(on: Boolean): String = "Close Battle.net: ${if (on) "on" else "off"}"

    fun scheduledLine(): String = "-- Close Battle.net: scheduled (${WAIT_MS / 1000} s after the game window was first seen)"

    fun attemptLine(attempt: Int, force: Boolean, pids: Int): String =
        "-- Close Battle.net: attempt $attempt of $MAX_ATTEMPTS (${if (force) "kill" else "terminate"} signal to $pids process${if (pids == 1) "" else "es"} named Battle.net.exe)"

    fun doneLine(afterMs: Long): String = "-- Close Battle.net: done after ${seconds(afterMs)} s"

    fun skippedLine(reason: String): String = "-- Close Battle.net: skipped ($reason)"

    private fun seconds(ms: Long): String = "%d.%d".format(java.util.Locale.ROOT, ms / 1000, (ms % 1000) / 100)
}
