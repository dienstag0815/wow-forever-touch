package app.gamenative.ui.screen.wow

import app.gamenative.lab.LabIds
import app.gamenative.lab.LabRun

/**
 * Sperre der gespeicherten Zugangsdaten im Battle.net-Labor (Container `bnetlab`): dort tippt die App sie nie in ein Fenster und schreibt
 * nie eine Anmeldedatei. Die Entscheidung ist rein ([mayType], [mayWriteFile]); die Wege rufen sie an einer Stelle auf:
 * `LoginFill.start` (Knopf und Menüzeilen), der Knopf selbst, die Menüzeilen und `prepareLoginFile`.
 *
 * Dritter Weg: die Browser-Anmeldung ([mayBrowserLogin]) ist im Labor verboten (dort meldet man sich im echten Launcher an). Läuft ein
 * Spielstart über sie ([setBrowserLogin], gesetzt beim Vorbereiten des Starts), tippt die App nichts: es gibt kein Passwortfeld.
 *
 * [setActiveContainer] merkt sich, welcher Container gerade seinen Wine-Prozess aufbaut (gesetzt von `XServerScreen` bei jedem Start,
 * für jeden Container). Ohne Angabe (kein Start gesehen) gilt der Container nicht als Labor; zusätzlich sperrt ein laufender Labor-Versuch
 * ([LabRun.isActive]) auf jeden Fall.
 */
object LoginGuard {
    @Volatile
    private var activeContainerId: String? = null

    @Volatile
    private var browserActive: Boolean = false

    fun setActiveContainer(containerId: String?) {
        activeContainerId = containerId
    }

    /** Vom Vorbereiten des Spielstarts gesetzt: läuft dieser Start über die Browser-Anmeldung? */
    fun setBrowserLogin(active: Boolean) {
        browserActive = active
    }

    /** Lesender Zugriff für das Anmeldejournal: lief der zuletzt vorbereitete Start über die Browser-Anmeldung? */
    fun browserLoginActive(): Boolean = browserActive

    /** Rein: darf die Browser-Anmeldung laufen? Nie im Labor-Container und nie während eines Labor-Versuchs. */
    fun mayBrowserLogin(containerId: String?, labActive: Boolean): Boolean = !labActive && containerId != LabIds.CONTAINER_ID

    /** Für die Einhängestellen, die den Container kennen. */
    fun mayBrowserLogin(containerId: String?): Boolean = mayBrowserLogin(containerId, LabRun.isActive())

    /** Rein: darf in diesem Container (und bei diesem Stand des Labors) ein Zugangsdatum getippt werden? */
    fun mayType(containerId: String?, labActive: Boolean): Boolean = !labActive && containerId != LabIds.CONTAINER_ID

    /** Rein: darf eine Anmeldedatei geschrieben werden? Nie während eines Labor-Versuchs. */
    fun mayWriteFile(labActive: Boolean): Boolean = !labActive

    /** Für den Knopf und die Menüzeilen, die den Container des Bildschirms kennen. */
    fun mayType(containerId: String?): Boolean =
        mayType(containerId, LabRun.isActive()) && mayType(activeContainerId, false) && !browserActive

    /** Für `LoginFill.start`: der zuletzt gestartete Container. */
    fun mayType(): Boolean = mayType(activeContainerId, LabRun.isActive()) && !browserActive

    fun mayWriteFile(): Boolean = mayWriteFile(LabRun.isActive())
}
