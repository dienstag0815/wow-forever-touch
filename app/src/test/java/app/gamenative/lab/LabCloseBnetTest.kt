package app.gamenative.lab

import app.gamenative.lab.LabCloseBnet.Action
import app.gamenative.lab.LabCloseBnet.Phase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** "Battle.net nach dem Spielstart beenden" (V1): alle Zeitfenster und Abbruchfälle der Entscheidung, ohne Uhr und ohne Prozesse. */
class LabCloseBnetTest {
    private fun read(pid: Int, kind: LabProcKind) = LabProcRead(pid, kind, 0, 0)

    /** Läuft die Entscheidung sekundenweise; [window] und [bnet] liefern den Stand je Zeit `t` (ms). */
    private class Sim(enabled: Boolean = true, val window: (Long) -> Boolean, val bnet: (Long) -> Boolean) {
        var state = LabCloseBnet.initial(enabled)
        val actions = ArrayList<Pair<Long, Action>>()

        fun run(fromMs: Long, toMs: Long) {
            var t = fromMs
            while (t <= toMs) {
                val step = LabCloseBnet.onTick(state, t, window(t), bnet(t))
                state = step.state
                if (step.action != Action.None) actions += t to step.action
                t += 1000
            }
        }
    }

    @Test
    fun offDoesNothingEver() {
        val s = Sim(enabled = false, window = { true }, bnet = { true })
        s.run(0, 200_000)
        assertTrue(s.actions.isEmpty())
        assertEquals(Phase.OFF, s.state.phase)
    }

    @Test
    fun noWindowNoAction() {
        val s = Sim(window = { false }, bnet = { true })
        s.run(0, 300_000)
        assertTrue(s.actions.isEmpty())
        assertEquals(Phase.WAITING_FOR_WINDOW, s.state.phase)
    }

    @Test
    fun windowSeenSchedulesThenTerminatesAfterSixtySeconds() {
        // Fenster ab t=10 s, Battle.net ist ab 71 s weg (ein Versuch bei 70 s genügt): fertig nach 61 s.
        val s = Sim(window = { it >= 10_000 }, bnet = { it < 71_000 })
        s.run(0, 80_000)
        assertEquals(10_000L to Action.Schedule, s.actions[0])
        assertEquals(70_000L to Action.Terminate(1, force = false), s.actions[1])
        assertEquals(71_000L to Action.Done(61_000), s.actions[2])
        assertEquals(Phase.DONE, s.state.phase)
        assertEquals(3, s.actions.size)
    }

    @Test
    fun noActionBeforeTheWaitIsOver() {
        val s = Sim(window = { it >= 5_000 }, bnet = { true })
        s.run(0, 64_000)
        assertEquals(listOf<Action>(Action.Schedule), s.actions.map { it.second })
    }

    @Test
    fun windowGoneForThreeSecondsBeforeTheDeadlineSkips() {
        val s = Sim(window = { it in 0..30_000 }, bnet = { true })
        s.run(0, 120_000)
        assertEquals(Action.Schedule, s.actions[0].second)
        val skip = s.actions[1]
        assertEquals(34_000L, skip.first) // erstmals weg bei 31 s, 3 s später gilt es als verschwunden
        assertTrue((skip.second as Action.Skip).reason.contains("game window gone"))
        assertEquals(Phase.SKIPPED, s.state.phase)
        assertEquals(2, s.actions.size)
    }

    @Test
    fun shortBlinkOfTheWindowIsTolerated() {
        // Das Fenster fehlt 2 s (Neuöffnen beim Start) und ist wieder da: kein Abbruch, Versuch zum Termin.
        val s = Sim(window = { it !in 20_000..21_000 }, bnet = { true })
        s.run(0, 62_000)
        assertEquals(Action.Schedule, s.actions[0].second)
        assertEquals(60_000L to Action.Terminate(1, false), s.actions[1].let { it.first to it.second })
    }

    @Test
    fun windowAbsentAtTheDeadlineButBackWithinThreeSecondsStillActs() {
        val s = Sim(window = { it != 60_000L && it != 61_000L }, bnet = { true })
        s.run(0, 62_000)
        assertEquals(62_000L to Action.Terminate(1, false), s.actions.last())
    }

    @Test
    fun battleNetNotRunningAtTheDeadlineSkips() {
        val s = Sim(window = { true }, bnet = { false })
        s.run(0, 61_000)
        assertEquals(60_000L to Action.Skip("Battle.net.exe is not running"), s.actions.last())
    }

    @Test
    fun stubbornProcessGetsThreeAttemptsThenGivesUpAfterTenSeconds() {
        val s = Sim(window = { true }, bnet = { true })
        s.run(0, 100_000)
        val acts = s.actions
        assertEquals(60_000L to Action.Terminate(1, false), acts[1])
        assertEquals(63_000L to Action.Terminate(2, true), acts[2])
        assertEquals(66_000L to Action.Terminate(3, true), acts[3])
        val give = acts[4]
        assertEquals(70_000L, give.first)
        assertTrue((give.second as Action.Skip).reason.contains("still running after 3 attempts in 10 s"))
        assertEquals(5, acts.size)
    }

    @Test
    fun succeedsOnSecondAttempt() {
        val s = Sim(window = { true }, bnet = { it < 64_000 })
        s.run(0, 100_000)
        assertEquals(63_000L to Action.Terminate(2, true), s.actions[2])
        assertEquals(64_000L to Action.Done(64_000), s.actions.last())
    }

    @Test
    fun windowGoneDuringAttemptsStopsTheAttempts() {
        val s = Sim(window = { it < 61_000 }, bnet = { true })
        s.run(0, 100_000)
        val skip = s.actions.last()
        assertEquals(64_000L, skip.first)
        assertTrue((skip.second as Action.Skip).reason.contains("during the attempts"))
        // Der zweite Versuch (63 s) liegt noch vor Ablauf der 3 s Abwesenheit; danach kommt keiner mehr.
        assertEquals(2, s.actions.count { it.second is Action.Terminate })
    }

    @Test
    fun doneWinsOverAWindowThatVanishesAtTheSameTime() {
        // Battle.net und das Spielfenster fehlen im selben Augenblick: das Beenden gilt als gelungen.
        val s = Sim(window = { it < 62_000 }, bnet = { it < 62_000 })
        s.run(0, 70_000)
        assertTrue(s.actions.last().second is Action.Done)
    }

    @Test
    fun onlyOneDecisionPerRun() {
        val s = Sim(window = { true }, bnet = { it < 62_000 })
        s.run(0, 400_000)
        assertEquals(1, s.actions.count { it.second is Action.Done })
        assertEquals(0, s.actions.count { it.first > 62_000 })
    }

    // --- Wer beendet werden darf ---

    @Test
    fun onlyBattleNetProcessesAreChosen() {
        val reads = listOf(
            read(1, LabProcKind.BATTLE_NET), read(2, LabProcKind.AGENT), read(3, LabProcKind.WOW), read(4, LabProcKind.OTHER), read(5, LabProcKind.BATTLE_NET),
        )
        assertEquals(listOf(1, 5), LabCloseBnet.pidsToClose(reads))
        assertTrue(LabCloseBnet.pidsToClose(reads.filter { it.kind != LabProcKind.BATTLE_NET }).isEmpty())
    }

    // --- Protokolltexte ---

    @Test
    fun protocolLines() {
        assertEquals("Close Battle.net: on", LabCloseBnet.headerLine(true))
        assertEquals("Close Battle.net: off", LabCloseBnet.headerLine(false))
        assertEquals("-- Close Battle.net: done after 61.5 s", LabCloseBnet.doneLine(61_500))
        assertEquals("-- Close Battle.net: skipped (x)", LabCloseBnet.skippedLine("x"))
        assertTrue(LabCloseBnet.scheduledLine().startsWith("-- Close Battle.net: scheduled"))
        assertFalse(LabCloseBnet.attemptLine(1, false, 2).contains("kill"))
        assertTrue(LabCloseBnet.attemptLine(2, true, 1).contains("kill signal to 1 process named"))
    }
}
