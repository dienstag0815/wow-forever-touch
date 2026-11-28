package app.gamenative.lab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Der ganze Ablauf von V1 und V2 mit erfundener Uhr, Fensterliste und Prozessen: wer ein Signal bekommt, was ins Protokoll kommt. */
class LabLiveRunTest {
    private class Fake(closeEnabled: Boolean) {
        var now = 0L
        var window = false
        var bnetAlive = true
        var bnetDiesOnSignal = true
        val lines = ArrayList<String>()
        val signals = ArrayList<Pair<Int, Boolean>>()
        var cpu = 0L

        val run = LabLiveRun(
            closeEnabled = closeEnabled,
            nowMs = { now },
            gameWindow = { window },
            readProcs = {
                cpu += 100
                buildList {
                    if (bnetAlive) {
                        add(LabProcRead(10, LabProcKind.BATTLE_NET, cpu, 300 * 1024))
                        add(LabProcRead(11, LabProcKind.BATTLE_NET, cpu, 100 * 1024))
                    }
                    add(LabProcRead(20, LabProcKind.AGENT, 5, 50 * 1024))
                    if (window) add(LabProcRead(30, LabProcKind.WOW, cpu, 2000 * 1024))
                    add(LabProcRead(40, LabProcKind.OTHER, 1, 10 * 1024))
                }
            },
            signal = { pid, force ->
                signals += pid to force
                if (bnetDiesOnSignal && (pid == 10 || pid == 11)) bnetAlive = false
            },
            writeLine = { lines += it },
        )

        fun advance(toMs: Long) {
            while (now < toMs) {
                now += 1000
                run.tick()
            }
        }
    }

    @Test
    fun switchOffMeasuresButNeverSignals() {
        val f = Fake(closeEnabled = false)
        f.window = true
        f.advance(200_000)
        assertTrue(f.signals.isEmpty())
        assertTrue(f.lines.isEmpty())
        val text = f.run.usageLines().joinToString("\n")
        assertTrue(text, text.contains("game window open, Battle.net not yet closed"))
        assertFalse(text, text.contains("Close Battle.net"))
    }

    @Test
    fun closesOnlyBattleNetAfterSixtySecondsAndMeasuresThreePhases() {
        val f = Fake(closeEnabled = true)
        f.advance(20_000)
        f.window = true
        f.advance(100_000)
        // Genau die beiden Battle.net-Prozesse, einmal regulär (nicht hart); Agent (20), Spiel (30) und Sonstiges (40) nie.
        assertEquals(listOf(10 to false, 11 to false), f.signals)
        assertTrue(f.lines.first().startsWith("-- Close Battle.net: scheduled"))
        assertTrue(f.lines.any { it.contains("attempt 1 of 3 (terminate signal to 2 processes") })
        assertTrue(f.lines.last().startsWith("-- Close Battle.net: done after 61"))
        val text = f.run.usageLines().joinToString("\n")
        assertTrue(text, text.contains("before the game window: "))
        assertFalse(text, text.contains("before the game window: 0"))
        assertFalse(text, text.contains("game window open, Battle.net not yet closed: 0"))
        assertFalse(text, text.contains("after Battle.net was closed: 0"))
        // Nach dem Beenden gibt es in der Phase keine Battle.net-Zeile mehr.
        val after = text.substringAfter("after Battle.net was closed")
        assertFalse(after, after.contains("Battle.net.exe"))
        assertTrue(after, after.contains("Agent.exe"))
    }

    @Test
    fun stubbornBattleNetGetsKillSignalsAndTheRunGivesUp() {
        val f = Fake(closeEnabled = true)
        f.bnetDiesOnSignal = false
        f.window = true
        f.advance(100_000)
        val firstPids = f.signals.map { it.first }.toSet()
        assertEquals(setOf(10, 11), firstPids)
        assertEquals(listOf(false, false, true, true, true, true), f.signals.map { it.second })
        assertTrue(f.lines.last().contains("skipped (Battle.net.exe still running after 3 attempts in 10 s)"))
        assertEquals(1, f.lines.count { it.contains("skipped") })
    }

    @Test
    fun gameWindowNeverSeenIsNotedAtTheEnd() {
        val f = Fake(closeEnabled = true)
        f.advance(120_000)
        assertTrue(f.signals.isEmpty())
        assertTrue(f.run.usageLines().last().contains("skipped (the game window was never seen)"))
    }

    @Test
    fun runEndingDuringTheWaitIsNoted() {
        val f = Fake(closeEnabled = true)
        f.window = true
        f.advance(30_000)
        assertTrue(f.signals.isEmpty())
        assertTrue(f.run.usageLines().last().contains("the run ended before the wait of 60 s was over"))
    }

    @Test
    fun measuresEveryFiveSecondsAndKeepsNoCommandLines() {
        val f = Fake(closeEnabled = false)
        f.advance(30_000)
        val text = f.run.usageLines().joinToString("\n")
        assertTrue(text, text.contains("before the game window: 6 measurements"))
        assertFalse(text.contains("exe\u0000"))
    }

    @Test
    fun aFailingSignalDoesNotStopTheLoop() {
        val lines = ArrayList<String>()
        var now = 0L
        val run = LabLiveRun(
            closeEnabled = true,
            nowMs = { now },
            gameWindow = { true },
            readProcs = { listOf(LabProcRead(1, LabProcKind.BATTLE_NET, 0, 0)) },
            signal = { _, _ -> throw IllegalStateException("denied") },
            writeLine = { lines += it },
        )
        repeat(75) { now += 1000; run.tick() }
        assertTrue(lines.any { it.contains("attempt 3 of 3") })
        assertTrue(lines.last().contains("skipped"))
    }

    @Test
    fun aFailingProcessReadIsSurvived() {
        val lines = ArrayList<String>()
        var now = 0L
        val run = LabLiveRun(
            closeEnabled = true,
            nowMs = { now },
            gameWindow = { true },
            readProcs = { throw IllegalStateException("no proc") },
            signal = { _, _ -> },
            writeLine = { lines += it },
        )
        repeat(75) { now += 1000; run.tick() }
        // Ohne lesbare Prozesse wird der Termin nicht als „Battle.net läuft nicht“ gewertet, aber auch nichts beendet; kein Absturz.
        assertTrue(run.usageLines().contains("(no measurement)"))
    }
}
