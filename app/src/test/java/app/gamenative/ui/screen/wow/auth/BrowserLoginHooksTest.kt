package app.gamenative.ui.screen.wow.auth

import android.app.Application
import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Die Einhängestellen der Browser-Anmeldung stehen im Quelltext (die Tests laufen im Modulordner, wie die anderen Quelltext-Prüfungen),
 * der Schalter ist ab Werk aus, und der Startweg des Spiels ist gegenüber dem Stand vor dem dritten Weg nicht verändert.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
class BrowserLoginHooksTest {
    private fun text(path: String) = File("src/main/java/app/gamenative/$path").readText().replace("\r\n", "\n")

    @Test
    fun theSwitchIsOffByDefault() {
        val context = RuntimeEnvironment.getApplication()
        assertFalse(BattleNetBrowserLogin.enabled(context))
        BattleNetBrowserLogin.setEnabled(context, true)
        assertTrue(BattleNetBrowserLogin.enabled(context))
        BattleNetBrowserLogin.setEnabled(context, false)
        assertFalse(BattleNetBrowserLogin.enabled(context))
    }

    @Test
    fun theGameStartAsksTheChoiceBeforeItStartsTheHelper() {
        val screen = text("ui/screen/xserver/XServerScreen.kt")
        val ask = screen.indexOf("if (BrowserLoginChoice.active(context, container.id)) {")
        val start = screen.indexOf("BattleNetBrowserLogin.start(context, container)")
        assertTrue(ask > 0)
        assertTrue("der Helfer startet nur hinter der Entscheidung", start > ask)
        // nur diese eine Stelle startet den Weg
        assertEquals(1, Regex("BattleNetBrowserLogin\\.start\\(").findAll(screen).count())
        assertTrue(screen.contains("val launchCommand = browserLogin?.command ?: directCommand"))
        assertTrue(screen.contains("browserLogin?.onExit?.invoke(status)"))
        // Schalter aus: der alte Startbefehl bleibt der Befehl
        assertTrue(screen.contains("val directCommand = getWineStartCommand(context, appId, container, envVars, guestProgramLauncherComponent) +"))
    }

    @Test
    fun onlyTheXServerScreenStartsTheHelperAndOnlyBehindTheChoice() {
        val callers = File("src/main/java").walkTopDown().filter { it.isFile && it.extension == "kt" }
            .filter { it.readText().contains("BattleNetBrowserLogin.start(") }.map { it.name }.toSet()
        assertEquals(setOf("XServerScreen.kt"), callers)
    }

    @Test
    fun theStartPreparationPassesTheChoiceToTheGuardAndTheLoginFile() {
        val screen = text("ui/screen/wow/WoWForeverScreen.kt")
        val choice = screen.indexOf("val browserLogin = BrowserLoginChoice.active(context, CONTAINER_ID)")
        val guard = screen.indexOf("LoginGuard.setBrowserLogin(browserLogin)")
        val prepare = screen.indexOf("prepareLoginFile(level, gameRoot, load = { BattleNetSignIn.load(context) }, browserLogin = browserLogin)")
        assertTrue(choice > 0)
        assertTrue(guard > choice)
        assertTrue(prepare > guard)
    }

    @Test
    fun theStartPathOfTheGameIsUnchanged() {
        // Von "fun startLaunch(" bis "fun launchGame()": Zeile für Zeile wie vor der Browser-Anmeldung (Stand a5807aeb, 63 Zeilen).
        val screen = text("ui/screen/wow/WoWForeverScreen.kt")
        val from = screen.indexOf("    fun startLaunch(")
        val endMark = "    fun launchGame() = startLaunch(ignoreFold = false)"
        val to = screen.indexOf(endMark) + endMark.length
        assertTrue(from in 0 until to)
        val region = screen.substring(from, to)
        assertEquals(63, region.lines().size)
        val hash = MessageDigest.getInstance("SHA-256").digest(region.toByteArray()).joinToString("") { "%02x".format(it) }
        assertEquals("a65b58743a7e3b7ec44d0b9f8b49e75c0d4dc39d89985ccb5b40a977110539bd", hash)
    }

    @Test
    fun cancelAndExitHooksAndTheHostAreInThePluviaMain() {
        val main = text("ui/PluviaMain.kt")
        assertEquals(2, Regex("BattleNetBrowserLogin\\.cancel\\(preserveFailure = true\\)").findAll(main).count())
        assertEquals(1, Regex("BattleNetBrowserLogin\\.cancel\\(\\)").findAll(main).count())
        assertEquals(1, Regex("BattleNetBrowserLoginHost\\(\\)").findAll(main).count())
    }

    @Test
    fun forgettingTheLoginSignsOutOfThePageToo() {
        val screen = text("ui/screen/wow/WoWForeverScreen.kt")
        val forget = screen.indexOf("LoginLevelStore.forget(context, File(gamePath))")
        val signOut = screen.indexOf("BrowserSignOut.afterForget(context)", forget)
        assertTrue(forget > 0)
        assertTrue("direkt nach dem Vergessen der Daten", signOut > forget && signOut - forget < 300)
        // die Funktion des Upstream löscht Cookies und Webspeicher
        val login = text("ui/screen/wow/auth/BattleNetBrowserLogin.kt")
        assertTrue(login.contains("removeAllCookies(null)"))
        assertTrue(login.contains("WebStorage.getInstance().deleteAllData()"))
    }

    @Test
    fun theSettingsPageShowsTheSwitchInCardAndDetail() {
        val page = text("ui/screen/wow/launcher/FilesPage.kt")
        assertEquals(1, Regex("BrowserLoginCardRows\\(").findAll(page).count())
        assertEquals(1, Regex("BrowserLoginDetailRows\\(").findAll(page).count())
        val rows = text("ui/screen/wow/auth/BrowserLoginRows.kt")
        assertTrue(rows.contains("CardSwitchRow("))
        // Vorgabe aus: die Zeile liest nur die gespeicherte Wahl, sie setzt nie selbst auf An
        assertFalse(Regex("setEnabled\\(context, true\\)").containsMatchIn(rows))
    }
}
