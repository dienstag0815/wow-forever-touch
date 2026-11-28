package app.gamenative.report

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Der Anmeldeweg im Anmeldejournal: nur das Kennzeichen `password` oder `browser`; alte Einträge ohne Feld gelten als `password`. */
class LoginJournalWayTest {
    private fun entry(way: String) = JournalEntry(
        startMs = 1_700_000_000_000L, appVersion = "9.42", level = "self", scope = "all", loginFileWritten = true, way = way,
    )

    private val browserLog = "11/28 10:00:00.000  [N][Connection] Client connection initialized\n" +
        "11/28 10:00:01.000  [N][Connection] Glue login started loginType=\"(enum)0\" launcherPortal=\"nullopt\" way=\"browser\"\n"

    @Test
    fun aBrowserEntryIsWrittenReadAndShownInTheReport() {
        val back = LoginJournal.parse(LoginJournal.serialize(listOf(entry("browser")))).single()
        assertEquals("browser", back.way)
        assertTrue(LoginJournal.readableLine(back).contains("| way browser | login attempts "))
        val attempt = LoginAttempts.parse(browserLog, way = back.way).single()
        assertEquals("browser", attempt.way)
        assertTrue(LoginAttempts.attemptLine(attempt).endsWith("| way browser"))
    }

    @Test
    fun aPasswordEntryRoundTripsAsPassword() {
        val back = LoginJournal.parse(LoginJournal.serialize(listOf(entry("password")))).single()
        assertEquals("password", back.way)
        assertFalse(LoginJournal.readableLine(back).contains("way "))
    }

    @Test
    fun anOldLineWithoutTheFieldReadsAsPassword() {
        val old = "start=1700000000000 v=9.42 level=self scope=all loginfile=1"
        assertEquals("password", LoginJournal.parse(old).single().way)
    }

    @Test
    fun anUnknownWayValueFallsBackToPassword() {
        val odd = "start=1700000000000 v=9.42 level=self scope=all loginfile=1 way=xyz"
        assertEquals("password", LoginJournal.parse(odd).single().way)
    }
}
