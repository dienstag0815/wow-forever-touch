package app.gamenative.lab

import java.util.Locale

/** Art eines Wine-Prozesses für die Verbrauchsmessung. [OTHER] zählt nur in der Summe [TOTAL]. */
enum class LabProcKind(val label: String) {
    BATTLE_NET("Battle.net.exe"),
    AGENT("Agent.exe"),
    WOW("Wow*.exe"),
    OTHER("other"),
    TOTAL("total"),
}

/** Erkennt Prozesse an der Befehlszeile aus `/proc/<pid>/cmdline` (Wörter durch Nullbytes getrennt). Rein, ohne Android. */
object LabProcNames {
    /**
     * Name der `.exe` des Prozesses: Wort 0, bei einem Aufruf `wine…` Wort 1. Spätere Wörter zählen nie (der Prozess des Wine-Desktops
     * `wine explorer /desktop=… "…\Battle.net.exe"` trägt den Namen des Programms nur als Argument und ist kein Battle.net-Prozess).
     * Null, wenn keiner der beiden Kandidaten auf `.exe` endet.
     */
    fun exeName(cmdline: String): String? {
        val words = cmdline.split('\u0000').map { it.trim() }.filter { it.isNotEmpty() }
        val first = words.firstOrNull() ?: return null
        val candidate = if (baseOf(first).lowercase(Locale.ROOT).startsWith("wine") && !baseOf(first).endsWith(".exe", ignoreCase = true)) {
            words.getOrNull(1) ?: return null
        } else {
            first
        }
        return exeOf(candidate)
    }

    /** Der Dateiname bis einschließlich des ersten `.exe`, das am Wortende oder vor einem Leerzeichen steht (ohne Pfad); sonst null. */
    private fun exeOf(word: String): String? {
        val clean = word.trim('"', '\'')
        var from = 0
        while (true) {
            val at = clean.indexOf(".exe", from, ignoreCase = true)
            if (at < 0) return null
            val end = at + 4
            if (end == clean.length || clean[end].isWhitespace() || clean[end] == '"') {
                return baseOf(clean.substring(0, end)).takeIf { it.length > 4 }
            }
            from = at + 1
        }
    }

    private fun baseOf(path: String): String = path.substringAfterLast('\\').substringAfterLast('/')

    fun kindOf(cmdline: String): LabProcKind {
        val name = exeName(cmdline)?.lowercase(Locale.ROOT) ?: return LabProcKind.OTHER
        return when {
            name == "battle.net.exe" -> LabProcKind.BATTLE_NET
            name == "agent.exe" -> LabProcKind.AGENT
            name.startsWith("wow") && name.endsWith(".exe") -> LabProcKind.WOW
            else -> LabProcKind.OTHER
        }
    }
}

/** Was aus `/proc` für einen Prozess gelesen wurde: nur Zahlen. [cpuTicks] = utime + stime in Takten, [rssKb] in KiB. */
data class LabProcRead(val pid: Int, val kind: LabProcKind, val cpuTicks: Long, val rssKb: Long)

/** Liest die Zahlen aus den Dateien `/proc/<pid>/stat` und `/proc/<pid>/status` (Text kommt vom Aufrufer). Rein. */
object LabProcParse {
    /** utime + stime aus `stat`: nach der letzten `)` (der Name darf Klammern und Leerzeichen enthalten) sind Feld 14 und 15 die Wörter 11 und 12. Null bei Unlesbarem. */
    fun cpuTicks(stat: String): Long? {
        val close = stat.lastIndexOf(')')
        if (close < 0) return null
        val rest = stat.substring(close + 1).trim().split(' ').filter { it.isNotEmpty() }
        val user = rest.getOrNull(11)?.toLongOrNull() ?: return null
        val system = rest.getOrNull(12)?.toLongOrNull() ?: return null
        return user + system
    }

    /** `VmRSS:   12345 kB` aus `status`; null, wenn die Zeile fehlt (z. B. Kernel-Thread). */
    fun rssKb(status: String): Long? {
        val line = status.lineSequence().firstOrNull { it.startsWith("VmRSS:") } ?: return null
        return line.removePrefix("VmRSS:").trim().split(' ').firstOrNull { it.isNotEmpty() }?.toLongOrNull()
    }
}

/** Die drei Abschnitte eines Laufs, in denen gemittelt wird. */
enum class LabUsagePhase(val label: String) {
    BEFORE_GAME("before the game window"),
    GAME_OPEN("game window open, Battle.net not yet closed"),
    AFTER_CLOSE("after Battle.net was closed"),
}

/**
 * Sammelt die Messungen eines Laufs. Je Messung: pro Art die Summe der CPU-Zeit-Zunahme seit der letzten Messung (in Prozent eines Kerns)
 * und der Speicher (RSS, Summe der Prozesse der Art). Gehalten werden nur Summen je Abschnitt und Art, nie Einzelwerte oder Befehlszeilen.
 */
class LabUsageTracker(private val ticksPerSecond: Long = 100L) {
    private class Acc {
        var rssN = 0
        var cpuN = 0
        var sumCpu = 0.0
        var maxCpu = 0.0
        var sumRssKb = 0.0
        var maxRssKb = 0L
        var maxProcs = 0
    }

    private val acc = HashMap<Pair<LabUsagePhase, LabProcKind>, Acc>()
    private val samplesIn = HashMap<LabUsagePhase, Int>()
    private var lastAtMs: Long? = null
    private var lastTicks = HashMap<Int, Long>()

    /** Anzahl der Messungen insgesamt. */
    var samples = 0
        private set

    /** Nimmt eine Messung zur Zeit [atMs] (Uhr des Aufrufers) im Abschnitt [phase] auf. */
    fun add(atMs: Long, reads: List<LabProcRead>, phase: LabUsagePhase) {
        val dtSec = lastAtMs?.let { (atMs - it) / 1000.0 }?.takeIf { it > 0.0 }
        val cpuByKind = HashMap<LabProcKind, Double>()
        val rssByKind = HashMap<LabProcKind, Long>()
        val countByKind = HashMap<LabProcKind, Int>()
        val nowTicks = HashMap<Int, Long>()
        for (r in reads) {
            nowTicks[r.pid] = r.cpuTicks
            val previous = lastTicks[r.pid]
            // Ein neuer Prozess zählt mit seiner ganzen bisherigen CPU-Zeit (er ist höchstens ein Messabstand alt); ein Rückgang (Pid neu vergeben) zählt als neu.
            val delta = if (previous != null && r.cpuTicks >= previous) r.cpuTicks - previous else r.cpuTicks
            for (kind in listOf(r.kind, LabProcKind.TOTAL)) {
                cpuByKind[kind] = (cpuByKind[kind] ?: 0.0) + delta
                rssByKind[kind] = (rssByKind[kind] ?: 0L) + r.rssKb
                countByKind[kind] = (countByKind[kind] ?: 0) + 1
            }
        }
        for ((kind, ticks) in cpuByKind) {
            val a = acc.getOrPut(phase to kind) { Acc() }
            val rss = rssByKind[kind] ?: 0L
            a.rssN++
            a.sumRssKb += rss
            if (rss > a.maxRssKb) a.maxRssKb = rss
            val procs = countByKind[kind] ?: 0
            if (procs > a.maxProcs) a.maxProcs = procs
            if (dtSec != null) {
                val percent = ticks / ticksPerSecond / dtSec * 100.0
                a.cpuN++
                a.sumCpu += percent
                if (percent > a.maxCpu) a.maxCpu = percent
            }
        }
        samplesIn[phase] = (samplesIn[phase] ?: 0) + 1
        samples++
        lastAtMs = atMs
        lastTicks = nowTicks
    }

    /** Eine Zeile je Art in [phase]: nur Arten, die in dem Abschnitt vorkamen, in fester Reihenfolge (Gesamt zuletzt). */
    private fun phaseLines(phase: LabUsagePhase): List<String> {
        val n = samplesIn[phase] ?: 0
        val head = "${phase.label}: $n measurement${if (n == 1) "" else "s"}"
        if (n == 0) return listOf("$head (not reached)")
        val order = listOf(LabProcKind.BATTLE_NET, LabProcKind.AGENT, LabProcKind.WOW, LabProcKind.TOTAL)
        val rows = order.mapNotNull { kind ->
            val a = acc[phase to kind] ?: return@mapNotNull null
            val cpu = if (a.cpuN == 0) "cpu -" else "cpu avg ${f1(a.sumCpu / a.cpuN)} peak ${f1(a.maxCpu)} %"
            val rss = "rss avg ${mb(a.sumRssKb / a.rssN)} peak ${mb(a.maxRssKb.toDouble())} MB"
            "  ${kind.label.padEnd(15)} n=${a.rssN} procs<=${a.maxProcs}  $cpu  $rss"
        }
        return listOf(head) + if (rows.isEmpty()) listOf("  (no process of these kinds)") else rows
    }

    /**
     * Die Zeilen des Abschnitts `== Usage ==`. [closeNote] steht unter dem Titel (z. B. wann Battle.net beendet wurde). Nur Zahlen:
     * keine Befehlszeilen, keine Fenstertitel.
     */
    fun lines(intervalSec: Long, closeNote: String?): List<String> = buildList {
        add("CPU in percent of one core, memory (RSS) in MB, every $intervalSec s from /proc; numbers only, no command lines. Battle.net.exe and Agent.exe are all Wine processes of that name, Wow*.exe the game, total all Wine processes.")
        if (samples == 0) {
            add("(no measurement)")
        } else {
            LabUsagePhase.entries.forEach { addAll(phaseLines(it)) }
        }
        closeNote?.let { add(it) }
    }

    private fun f1(v: Double) = String.format(Locale.ROOT, "%.1f", v)
    private fun mb(kb: Double) = String.format(Locale.ROOT, "%.0f", kb / 1024.0)
}
