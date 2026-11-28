package app.gamenative.lab

import java.io.File

/**
 * Was während eines Labor-Laufs jede Sekunde geschieht: alle [USAGE_EVERY_MS] eine Verbrauchsmessung (V2) und, wenn der Schalter an ist, die
 * Entscheidung „Battle.net nach dem Spielstart beenden“ (V1, [LabCloseBnet]). Alle Zugriffe auf die Außenwelt (Uhr, Fensterliste, Prozesse,
 * Signale, Protokollzeile) kommen als Funktionen herein, damit der ganze Ablauf ohne Gerät getestet werden kann.
 */
class LabLiveRun(
    closeEnabled: Boolean,
    private val nowMs: () -> Long,
    private val gameWindow: () -> Boolean,
    private val readProcs: () -> List<LabProcRead>,
    /** Sendet das Signal an einen Prozess: [force] = hart (SIGKILL), sonst regulär (SIGTERM). */
    private val signal: (pid: Int, force: Boolean) -> Unit,
    private val writeLine: (String) -> Unit,
) {
    private val tracker = LabUsageTracker()
    private var close = LabCloseBnet.initial(closeEnabled)
    private val closeOn = closeEnabled
    private var gameSeen = false
    private var closedAtMs: Long? = null
    private var lastUsageMs: Long? = null

    /** Ein Schritt (der Aufrufer ruft ihn etwa jede Sekunde). Die Protokollzeilen gehen erst nach dem Verlassen der eigenen Sperre hinaus (sonst Verklemmung mit dem Ende des Laufs). */
    fun tick() {
        step().forEach { writeLine(it) }
    }

    @Synchronized
    private fun step(): List<String> {
        val out = ArrayList<String>()
        val now = nowMs()
        val window = runCatching { gameWindow() }.getOrDefault(false)
        if (window) gameSeen = true
        val usageDue = lastUsageMs?.let { now - it >= USAGE_EVERY_MS } ?: true
        val seenAt = close.windowSeenAtMs
        val closeNeedsProcs = close.phase == LabCloseBnet.Phase.ATTEMPTING ||
            (close.phase == LabCloseBnet.Phase.WAITING && seenAt != null && now - seenAt >= LabCloseBnet.WAIT_MS)
        val procs = if (usageDue || closeNeedsProcs) runCatching { readProcs() }.getOrNull() else null
        if (usageDue && procs != null) {
            lastUsageMs = now
            tracker.add(now, procs, phaseNow())
        }
        if (close.finished) return out
        val step = LabCloseBnet.onTick(close, now, window, bnetRunning = procs?.any { it.kind == LabProcKind.BATTLE_NET } ?: true)
        close = step.state
        when (val a = step.action) {
            LabCloseBnet.Action.None -> Unit
            LabCloseBnet.Action.Schedule -> out += LabCloseBnet.scheduledLine()
            is LabCloseBnet.Action.Terminate -> {
                val pids = LabCloseBnet.pidsToClose(procs.orEmpty())
                out += LabCloseBnet.attemptLine(a.attempt, a.force, pids.size)
                pids.forEach { pid -> runCatching { signal(pid, a.force) } }
            }
            is LabCloseBnet.Action.Done -> {
                closedAtMs = now
                out += LabCloseBnet.doneLine(a.afterMs)
            }
            is LabCloseBnet.Action.Skip -> out += LabCloseBnet.skippedLine(a.reason)
        }
        return out
    }

    private fun phaseNow(): LabUsagePhase = when {
        closedAtMs != null -> LabUsagePhase.AFTER_CLOSE
        gameSeen -> LabUsagePhase.GAME_OPEN
        else -> LabUsagePhase.BEFORE_GAME
    }

    /** Die Zeilen des Abschnitts `== Usage ==` am Ende des Laufs; dazu ein Satz, wenn der Schalter an war und nichts entschieden wurde. */
    @Synchronized
    fun usageLines(): List<String> = tracker.lines(USAGE_EVERY_MS / 1000, endNote())

    /** Ist der Schalter an und der Lauf endet vor einer Entscheidung, steht der Grund im Abschnitt (die Protokollzeile `skipped` fehlt dann sonst). */
    private fun endNote(): String? {
        if (!closeOn || close.finished) return null
        val reason = when (close.phase) {
            LabCloseBnet.Phase.WAITING_FOR_WINDOW -> "the game window was never seen"
            LabCloseBnet.Phase.WAITING -> "the run ended before the wait of ${LabCloseBnet.WAIT_MS / 1000} s was over"
            else -> "the run ended during the attempts"
        }
        return LabCloseBnet.skippedLine(reason)
    }

    companion object {
        const val USAGE_EVERY_MS = 5_000L
    }
}

/** Liest die Prozesse aus `/proc` und sendet Signale; die echte Seite von [LabLiveRun] (Android). */
object LabProcs {
    /** Alle Wine-Prozesse mit Art und Zahlen; Befehlszeilen werden nur zum Erkennen gelesen und nie behalten. */
    fun read(): List<LabProcRead> = com.winlator.core.ProcessHelper.listRunningWineProcesses().distinct().mapNotNull { pidText ->
        val pid = pidText.toIntOrNull() ?: return@mapNotNull null
        val dir = File("/proc/$pid")
        val cmd = runCatching { File(dir, "cmdline").readText() }.getOrDefault("")
        val ticks = runCatching { LabProcParse.cpuTicks(File(dir, "stat").readText()) }.getOrNull() ?: return@mapNotNull null
        val rss = runCatching { LabProcParse.rssKb(File(dir, "status").readText()) }.getOrNull() ?: 0L
        LabProcRead(pid, LabProcNames.kindOf(cmd), ticks, rss)
    }

    /** Das reguläre Beenden ist SIGTERM, das Nachfassen SIGKILL (wie der „Prozess beenden“-Knopf des Task-Managers der App). */
    fun signal(pid: Int, force: Boolean) {
        if (force) com.winlator.core.ProcessHelper.killProcess(pid) else com.winlator.core.ProcessHelper.terminateProcess(pid)
    }
}
