package app.gamenative.lab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Verbrauchsmessung (V2): Erkennung der Prozesse, Lesen von `/proc`, Mittel und Spitze je Abschnitt; im Bericht nur Zahlen. */
class LabUsageTest {
    private fun nul(vararg words: String) = words.joinToString("\u0000", postfix = "\u0000")

    // --- Erkennung ---

    @Test
    fun kindsFromCommandLines() {
        assertEquals(LabProcKind.BATTLE_NET, LabProcNames.kindOf(nul("C:\\Program Files (x86)\\Battle.net\\Battle.net.exe", "--type=renderer")))
        assertEquals(LabProcKind.BATTLE_NET, LabProcNames.kindOf(nul("/x/wine64-preloader", "C:\\Battle.net\\battle.net.EXE")))
        assertEquals(LabProcKind.AGENT, LabProcNames.kindOf(nul("C:\\ProgramData\\Battle.net\\Agent\\Agent.exe", "--port=1")))
        assertEquals(LabProcKind.WOW, LabProcNames.kindOf(nul("G:\\Wow-arm64.exe", "-launcherlogin")))
        assertEquals(LabProcKind.WOW, LabProcNames.kindOf(nul("Wow.exe")))
    }

    @Test
    fun spaceJoinedCommandLineWithPathSpaces() {
        assertEquals(LabProcKind.BATTLE_NET, LabProcNames.kindOf("C:\\Program Files (x86)\\Battle.net\\Battle.net.exe --disable-gpu"))
        assertEquals("Battle.net.exe", LabProcNames.exeName("\"C:\\Program Files\\Battle.net\\Battle.net.exe\" --x"))
    }

    @Test
    fun theDesktopProcessThatOnlyNamesTheProgramIsNotBattleNet() {
        // `wine explorer /desktop=... "...\Battle.net.exe"` ist der Desktop, der das Fenster hält: ihn zu beenden würde alles schließen.
        assertEquals(LabProcKind.OTHER, LabProcNames.kindOf(nul("wine", "explorer", "/desktop=shell,1440x900", "C:\\Battle.net\\Battle.net.exe")))
        assertEquals(LabProcKind.OTHER, LabProcNames.kindOf(nul("/x/wine64", "explorer", "/desktop=shell", "Z:\\Agent.exe")))
        assertEquals(LabProcKind.OTHER, LabProcNames.kindOf(nul("C:\\windows\\system32\\services.exe")))
        assertEquals(LabProcKind.OTHER, LabProcNames.kindOf(""))
        assertEquals(LabProcKind.OTHER, LabProcNames.kindOf(nul("C:\\x\\Battle.net Launcher.exe")))
        assertEquals(LabProcKind.OTHER, LabProcNames.kindOf(nul("C:\\x\\Battle.net.exe.bak")))
        assertNull(LabProcNames.exeName(nul("wine")))
    }

    // --- /proc ---

    @Test
    fun cpuTicksFromStatWithOddName() {
        val stat = "1234 (Battle.net.exe) (x) S 1 1234 1234 0 -1 4194560 100 0 0 0 250 50 0 0 20 0 5 0 99 1000 200 18446744073709551615"
        assertEquals(300L, LabProcParse.cpuTicks(stat))
        assertNull(LabProcParse.cpuTicks("garbage"))
        assertNull(LabProcParse.cpuTicks("1 (a) S 1 2"))
    }

    @Test
    fun rssFromStatus() {
        assertEquals(204800L, LabProcParse.rssKb("Name:\tx\nVmRSS:\t  204800 kB\nThreads:\t3\n"))
        assertNull(LabProcParse.rssKb("Name:\tx\n"))
    }

    // --- Mittel und Spitze ---

    private fun read(pid: Int, kind: LabProcKind, ticks: Long, rssMb: Long) = LabProcRead(pid, kind, ticks, rssMb * 1024)

    @Test
    fun averageAndPeakPerPhaseAndKind() {
        val t = LabUsageTracker()
        // Messung 1 (keine CPU-Angabe, kein Vorgänger), 2: +100 Takte in 5 s = 20 %, 3: +300 Takte = 60 %.
        t.add(0, listOf(read(1, LabProcKind.BATTLE_NET, 1000, 400), read(2, LabProcKind.AGENT, 10, 50)), LabUsagePhase.BEFORE_GAME)
        t.add(5_000, listOf(read(1, LabProcKind.BATTLE_NET, 1100, 500), read(2, LabProcKind.AGENT, 10, 50)), LabUsagePhase.BEFORE_GAME)
        t.add(10_000, listOf(read(1, LabProcKind.BATTLE_NET, 1400, 600), read(2, LabProcKind.AGENT, 10, 50)), LabUsagePhase.BEFORE_GAME)
        val text = t.lines(5, null).joinToString("\n")
        assertTrue(text, text.contains("before the game window: 3 measurements"))
        val bnet = text.lines().first { it.trim().startsWith("Battle.net.exe") }
        assertTrue(bnet, bnet.contains("cpu avg 40.0 peak 60.0 %"))
        assertTrue(bnet, bnet.contains("rss avg 500 peak 600 MB"))
        val agent = text.lines().first { it.trim().startsWith("Agent.exe") }
        assertTrue(agent, agent.contains("cpu avg 0.0 peak 0.0 %"))
        val total = text.lines().first { it.trim().startsWith("total") }
        assertTrue(total, total.contains("cpu avg 40.0 peak 60.0 %"))
        assertTrue(total, total.contains("rss avg 550 peak 650 MB"))
    }

    @Test
    fun phasesAreSeparatedAndUnreachedOnesSaySo() {
        val t = LabUsageTracker()
        t.add(0, listOf(read(1, LabProcKind.BATTLE_NET, 0, 300)), LabUsagePhase.BEFORE_GAME)
        t.add(5_000, listOf(read(1, LabProcKind.BATTLE_NET, 500, 300), read(3, LabProcKind.WOW, 200, 2000)), LabUsagePhase.GAME_OPEN)
        val text = t.lines(5, null).joinToString("\n")
        assertTrue(text.contains("game window open, Battle.net not yet closed: 1 measurement\n"))
        assertTrue(text.contains("after Battle.net was closed: 0 measurements (not reached)"))
        val wow = text.lines().first { it.trim().startsWith("Wow*.exe") }
        assertTrue(wow, wow.contains("rss avg 2000 peak 2000 MB"))
    }

    @Test
    fun aReusedPidDoesNotGoNegative() {
        val t = LabUsageTracker()
        t.add(0, listOf(read(1, LabProcKind.WOW, 5000, 100)), LabUsagePhase.GAME_OPEN)
        // Pid 1 beginnt von vorn (neu vergeben): 50 Takte in 5 s = 10 %, nie negativ.
        t.add(5_000, listOf(read(1, LabProcKind.WOW, 50, 100)), LabUsagePhase.GAME_OPEN)
        val wow = t.lines(5, null).first { it.trim().startsWith("Wow*.exe") }
        assertTrue(wow, wow.contains("peak 10.0 %"))
    }

    @Test
    fun emptyReportAndNote() {
        val lines = LabUsageTracker().lines(5, "-- note")
        assertTrue(lines.contains("(no measurement)"))
        assertEquals("-- note", lines.last())
        assertEquals(0, LabUsageTracker().samples)
    }

    @Test
    fun reportHoldsNumbersOnly() {
        val t = LabUsageTracker()
        t.add(0, listOf(read(7, LabProcKind.BATTLE_NET, 1, 1), read(8, LabProcKind.OTHER, 1, 1)), LabUsagePhase.BEFORE_GAME)
        val text = t.lines(5, null).joinToString("\n")
        assertFalse(text.contains("C:\\"))
        assertFalse(text.contains("pid"))
        assertFalse(text.contains("\u0000"))
    }
}
