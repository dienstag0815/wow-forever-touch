package app.gamenative.ui.screen.wow.auth

import android.content.Context
import app.gamenative.lab.LabRun
import app.gamenative.ui.screen.wow.LoginGuard
import app.gamenative.ui.screen.wow.LoginLevel
import app.gamenative.ui.screen.wow.LoginLevels

/** Der Weg einer Anmeldung. [key] ist nur ein Kennzeichen (nie ein Wert aus der Anmeldung). */
internal enum class LoginWay(val key: String) {
    /** Wie bisher: Stufe "Aus", "Ausfüllen" oder "Selbst anmelden" (Anmeldedatei oder Tippen im Spiel). */
    PASSWORD("password"),

    /** Dritter Weg, Schalter "Browser-Anmeldung (experimentell)": Anmeldung auf der Battle.net-Seite in einem Fenster der App. */
    BROWSER("browser"),
}

/** Was ein Spielstart wegen des Wegs tut. Alle Felder folgen aus [BrowserLoginChoice.decide]. */
internal data class LoginDecision(
    val way: LoginWay,
    /** Der Startbefehl geht über den Helfer ([BattleNetBrowserLogin.start]). */
    val startsBrowser: Boolean,
    /** Der Start schreibt eine login.txt (nur "Selbst anmelden" im Weg [LoginWay.PASSWORD]). */
    val writesLoginFile: Boolean,
    /** Eine noch liegende login.txt wird vor dem Start entfernt (der Helfer verweigert sich bei vorhandener Datei). */
    val removesLoginFile: Boolean,
    /** Die App darf gespeicherte Daten ins Anmeldefenster des Spiels tippen ("Ausfüllen"); mit Browser-Anmeldung gibt es dort kein Passwortfeld. */
    val mayType: Boolean,
)

/** Zustand des Schalters in den Einstellungen. */
internal data class BrowserSwitch(val checked: Boolean, val enabled: Boolean, val missingHelper: Boolean)

/**
 * Entscheidung über den dritten Anmeldeweg (rein, ohne Android, per JUnit getestet).
 *
 * Regeln: Die Browser-Anmeldung läuft nur bei eingeschaltetem Schalter, vorhandenem Helfer und außerhalb des Battle.net-Labors
 * (Container `bnetlab`, laufender Labor-Versuch): dort meldet man sich im echten Launcher an. Läuft sie, schreibt keine Stufe eine
 * Anmeldedatei und "Ausfüllen" tippt nicht. Läuft sie nicht, gilt alles wie vor dieser Funktion: der Schalter ändert dann nichts.
 */
internal object BrowserLoginChoice {
    /** Der Container, in dem das Spiel läuft; die Entscheidung gilt für ihn. Das Labor hat `LabIds.CONTAINER_ID`. */
    fun decide(
        level: LoginLevel,
        switchOn: Boolean,
        helperPresent: Boolean,
        containerId: String?,
        labActive: Boolean = false,
    ): LoginDecision {
        val browser = switchOn && helperPresent && LoginGuard.mayBrowserLogin(containerId, labActive)
        val passwordWritesFile = LoginLevels.writesLoginFile(level) && LoginGuard.mayWriteFile(labActive)
        return LoginDecision(
            way = if (browser) LoginWay.BROWSER else LoginWay.PASSWORD,
            startsBrowser = browser,
            writesLoginFile = !browser && passwordWritesFile,
            // Mit Browser-Anmeldung wird immer aufgeräumt; ohne sie bleibt es bei prepareLoginFile (im Labor-Versuch tut es nichts).
            removesLoginFile = browser,
            mayType = !browser && LoginGuard.mayType(containerId, labActive),
        )
    }

    /** Der Schalter in den Einstellungen: ohne Helfer sichtbar, aber gesperrt und aus ("in diesem Bau nicht enthalten"). */
    fun switchState(stored: Boolean, helperPresent: Boolean): BrowserSwitch =
        BrowserSwitch(checked = stored && helperPresent, enabled = helperPresent, missingHelper = !helperPresent)

    /** Ob der Spielstart im Container [containerId] jetzt über die Browser-Anmeldung läuft (liest Schalter, Helfer und Labor). */
    fun active(context: Context, containerId: String?): Boolean = decide(
        level = LoginLevel.OFF,
        switchOn = BattleNetBrowserLogin.enabled(context),
        helperPresent = BrowserHelper.isPresent(context),
        containerId = containerId,
        labActive = LabRun.isActive(),
    ).startsBrowser
}
