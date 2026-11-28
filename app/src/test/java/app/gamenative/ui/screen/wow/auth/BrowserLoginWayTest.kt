package app.gamenative.ui.screen.wow.auth

import app.gamenative.report.AttemptResult
import app.gamenative.report.LoginAttempt
import app.gamenative.report.LoginAttempts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Der Weg der Anmeldung steht im Anmeldeprotokoll nur als Kennzeichen (`password` oder `browser`), nie als freier Text. */
class BrowserLoginWayTest {
    private fun attempt() = LoginAttempt(
        time = "11/28 10:00:00", run = 1, connectionId = 1, usedToken = true, authenticatorRequired = false,
        result = AttemptResult.Success, durationMs = 1200L,
    )

    @Test
    fun theWayIsUnknownUntilTheCallerSetsIt() {
        assertNull(attempt().way)
        assertFalse(LoginAttempts.attemptLine(attempt()).contains("way "))
        assertFalse(LoginAttempts.attemptShort(attempt()).contains("way "))
    }

    @Test
    fun onlyTheTwoKeywordsAreAccepted() {
        assertEquals(setOf("password", "browser"), LoginAttempts.WAYS)
        assertEquals("browser", LoginAttempts.withWay(listOf(attempt()), "browser").single().way)
        assertEquals("password", LoginAttempts.withWay(listOf(attempt()), "password").single().way)
        assertNull(LoginAttempts.withWay(listOf(attempt()), "https://example.org/?ST=abc").single().way)
        assertNull(LoginAttempts.withWay(listOf(attempt()), null).single().way)
        // dieselben Kennzeichen wie der Weg der Entscheidung
        assertEquals(LoginAttempts.WAYS, LoginWay.entries.map { it.key }.toSet())
    }

    @Test
    fun theWayAppearsAsAShortColumnInBothLines() {
        val browser = LoginAttempts.withWay(listOf(attempt()), LoginWay.BROWSER.key).single()
        assertTrue(LoginAttempts.attemptLine(browser).endsWith("| way browser"))
        assertTrue(LoginAttempts.attemptShort(browser).endsWith("| way browser"))
        // der Anfang der Zeile bleibt, wie er war
        assertEquals(LoginAttempts.attemptLine(attempt()) + " | way browser", LoginAttempts.attemptLine(browser))
    }

    @Test
    fun parseTakesTheWayWithoutReadingItFromTheLog() {
        val log = "11/28 10:00:00.000  [N][Connection] Client connection initialized\n" +
            "11/28 10:00:01.000  [N][Connection] Glue login started loginType=\"(enum)0\" launcherPortal=\"nullopt\" way=\"browser\"\n"
        assertNull(LoginAttempts.parse(log).single().way)
        assertEquals("browser", LoginAttempts.parse(log, way = "browser").single().way)
    }
}
