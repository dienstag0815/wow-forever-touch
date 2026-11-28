package app.gamenative.ui.screen.wow.auth

import app.gamenative.ui.screen.wow.BattleNetSignIn
import app.gamenative.ui.screen.wow.LoginGuard
import app.gamenative.ui.screen.wow.LoginLevel
import app.gamenative.ui.screen.wow.prepareLoginFile
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Der dritte Anmeldeweg: Stufe x Schalter x Container, Sperre im Labor, fehlender Helfer. Reine Logik, ohne Gerät. */
class BrowserLoginChoiceTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @After
    fun resetGuard() {
        LoginGuard.setBrowserLogin(false)
        LoginGuard.setActiveContainer(null)
    }

    private val game = "wow_forever"
    private val lab = "bnetlab"

    private fun decide(level: LoginLevel, switchOn: Boolean, container: String?, helper: Boolean = true, labActive: Boolean = false) =
        BrowserLoginChoice.decide(level, switchOn, helper, container, labActive)

    // --- Schalter aus: alles wie heute ---

    @Test
    fun switchOffChangesNothingInAnyLevelOrContainer() {
        for (level in LoginLevel.entries) {
            for (container in listOf(game, lab, null, "other")) {
                for (helper in listOf(true, false)) {
                    for (labActive in listOf(false, true)) {
                        val d = decide(level, switchOn = false, container = container, helper = helper, labActive = labActive)
                        val where = "$level $container helper=$helper lab=$labActive"
                        assertEquals(where, LoginWay.PASSWORD, d.way)
                        assertFalse(where, d.startsBrowser)
                        assertFalse(where, d.removesLoginFile)
                        // wie vor dem dritten Weg: nur "Selbst anmelden" schreibt, nie während eines Labor-Versuchs
                        assertEquals(where, level == LoginLevel.SELF && !labActive, d.writesLoginFile)
                        assertEquals(where, LoginGuard.mayType(container, labActive), d.mayType)
                    }
                }
            }
        }
    }

    // --- Schalter an, Spiel-Container, Helfer da: Browser-Anmeldung ---

    @Test
    fun switchOnInTheGameContainerStartsTheBrowserLoginInEveryLevel() {
        for (level in LoginLevel.entries) {
            val d = decide(level, switchOn = true, container = game)
            assertEquals("$level", LoginWay.BROWSER, d.way)
            assertTrue("$level", d.startsBrowser)
            assertFalse("$level: keine Anmeldedatei, auch nicht in Selbst anmelden", d.writesLoginFile)
            assertTrue("$level: eine liegende Datei wird entfernt", d.removesLoginFile)
            assertFalse("$level: kein Passwortfeld, also kein Tippen (auch nicht in Ausfüllen)", d.mayType)
        }
    }

    @Test
    fun theWholeTableForTheGameContainer() {
        // Stufe x Schalter -> (Weg, schreibt Datei, tippt)
        val expected = mapOf(
            Triple(LoginLevel.OFF, false, game) to Triple(LoginWay.PASSWORD, false, true),
            Triple(LoginLevel.FILL, false, game) to Triple(LoginWay.PASSWORD, false, true),
            Triple(LoginLevel.SELF, false, game) to Triple(LoginWay.PASSWORD, true, true),
            Triple(LoginLevel.OFF, true, game) to Triple(LoginWay.BROWSER, false, false),
            Triple(LoginLevel.FILL, true, game) to Triple(LoginWay.BROWSER, false, false),
            Triple(LoginLevel.SELF, true, game) to Triple(LoginWay.BROWSER, false, false),
            // Labor-Container: der Schalter ist ohne Wirkung, das Labor bleibt wie es war
            Triple(LoginLevel.OFF, false, lab) to Triple(LoginWay.PASSWORD, false, false),
            Triple(LoginLevel.FILL, false, lab) to Triple(LoginWay.PASSWORD, false, false),
            Triple(LoginLevel.SELF, false, lab) to Triple(LoginWay.PASSWORD, true, false),
            Triple(LoginLevel.OFF, true, lab) to Triple(LoginWay.PASSWORD, false, false),
            Triple(LoginLevel.FILL, true, lab) to Triple(LoginWay.PASSWORD, false, false),
            Triple(LoginLevel.SELF, true, lab) to Triple(LoginWay.PASSWORD, true, false),
        )
        for ((input, out) in expected) {
            val (level, switchOn, container) = input
            val d = decide(level, switchOn, container)
            assertEquals("$input", out, Triple(d.way, d.writesLoginFile, d.mayType))
        }
        assertEquals(12, expected.size)
    }

    // --- Labor ---

    @Test
    fun theLabNeverRunsTheBrowserLogin() {
        assertFalse(LoginGuard.mayBrowserLogin(lab, labActive = false))
        assertFalse(LoginGuard.mayBrowserLogin(lab, labActive = true))
        assertFalse(LoginGuard.mayBrowserLogin(game, labActive = true))
        assertFalse(LoginGuard.mayBrowserLogin(null, labActive = true))
        assertTrue(LoginGuard.mayBrowserLogin(game, labActive = false))
        assertTrue(LoginGuard.mayBrowserLogin(null, labActive = false))
        for (level in LoginLevel.entries) {
            assertFalse("$level im Labor-Container", decide(level, true, lab).startsBrowser)
            assertFalse("$level während eines Labor-Versuchs", decide(level, true, game, labActive = true).startsBrowser)
            assertFalse("$level im Labor und während eines Versuchs", decide(level, true, lab, labActive = true).startsBrowser)
        }
    }

    // --- Helfer fehlt ---

    @Test
    fun withoutTheHelperNothingStartsAndTheSwitchIsLocked() {
        for (level in LoginLevel.entries) {
            val d = decide(level, switchOn = true, container = game, helper = false)
            assertEquals(LoginWay.PASSWORD, d.way)
            assertFalse(d.startsBrowser)
            assertFalse(d.removesLoginFile)
            assertEquals(level == LoginLevel.SELF, d.writesLoginFile)
        }
        val missing = BrowserLoginChoice.switchState(stored = true, helperPresent = false)
        assertFalse("auch ein gespeichertes An zeigt ohne Helfer aus", missing.checked)
        assertFalse(missing.enabled)
        assertTrue(missing.missingHelper)
        val present = BrowserLoginChoice.switchState(stored = false, helperPresent = true)
        assertFalse(present.checked)
        assertTrue(present.enabled)
        assertFalse(present.missingHelper)
        assertTrue(BrowserLoginChoice.switchState(stored = true, helperPresent = true).checked)
    }

    @Test
    fun helperPresenceIsReadFromTheAssetNames() {
        assertFalse(BrowserHelper.isPresent(null as Array<String>?))
        assertFalse(BrowserHelper.isPresent(emptyArray()))
        assertFalse(BrowserHelper.isPresent(arrayOf("LICENSE.scuffle", "wow-session-bridge.exe.bak")))
        assertTrue(BrowserHelper.isPresent(arrayOf("LICENSE.scuffle", "wow-session-bridge.exe")))
        assertEquals("wow-session-bridge.exe", BrowserHelper.ASSET)
    }

    // --- Wirkung auf den Spielstart ---

    private fun loginFile() = File(File(tmp.root, "_forever_"), "login.txt")

    private fun putLoginFile() {
        loginFile().apply { parentFile!!.mkdirs(); writeText("x") }
    }

    @Test
    fun withBrowserLoginNoLevelWritesAFileAndALeftoverIsRemoved() {
        val login = BattleNetSignIn.Login("someone@example.org", "secret-password")
        for (level in LoginLevel.entries) {
            putLoginFile()
            var loaded = false
            var watched = 0
            prepareLoginFile(level, tmp.root, load = { loaded = true; login }, watch = { watched++ }, mayWrite = { true }, browserLogin = true)
            assertFalse("$level: liegende Datei bleibt nicht", loginFile().exists())
            assertFalse("$level: Daten werden nicht einmal geladen", loaded)
            assertEquals("$level: keine Überwachung", 0, watched)
        }
    }

    @Test
    fun withoutBrowserLoginPrepareLoginFileBehavesAsBefore() {
        val login = BattleNetSignIn.Login("someone@example.org", "secret-password")
        var watched = 0
        prepareLoginFile(LoginLevel.SELF, tmp.root, load = { login }, watch = { watched++ }, mayWrite = { true })
        assertTrue(loginFile().exists())
        assertEquals(1, watched)
        prepareLoginFile(LoginLevel.SELF, tmp.root, load = { login }, watch = { watched++ }, mayWrite = { true }, browserLogin = false)
        assertEquals(2, watched)
    }

    // --- Sperre des Tippens ---

    @Test
    fun typingIsRefusedWhileTheStartRunsThroughTheBrowserLogin() {
        LoginGuard.setActiveContainer(game)
        assertTrue(LoginGuard.mayType())
        assertTrue(LoginGuard.mayType(game))
        LoginGuard.setBrowserLogin(true)
        assertFalse(LoginGuard.mayType())
        assertFalse(LoginGuard.mayType(game))
        LoginGuard.setBrowserLogin(false)
        assertTrue(LoginGuard.mayType())
    }

    @Test
    fun theWayIsOnlyAKeyWord() {
        assertEquals("password", LoginWay.PASSWORD.key)
        assertEquals("browser", LoginWay.BROWSER.key)
        assertNull(LoginWay.entries.firstOrNull { !it.key.matches(Regex("[a-z]+")) })
    }
}
