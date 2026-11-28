package app.gamenative.ui.screen.wow.auth

import android.content.Context
import java.io.InputStream

/**
 * Der Windows-Helfer der Browser-Anmeldung (`wow-session-bridge.exe`). Er wird nie eingecheckt, sondern mit
 * `tools/build_session_bridge.ps1` gebaut und landet in den Assets; ein Bau ohne Werkzeugkette hat ihn nicht.
 * Ohne Helfer ist der Schalter gesperrt und es gibt keinen Startversuch.
 */
internal object BrowserHelper {
    /** Name der Datei in den Assets (derselbe wie in [BattleNetBrowserLogin]). */
    const val ASSET = "wow-session-bridge.exe"

    /** Rein: liegt der Helfer in der Liste der Asset-Namen? Eine fehlende Liste (Fehler beim Lesen) gilt als "nicht enthalten". */
    fun isPresent(assetNames: Array<String>?): Boolean = assetNames?.contains(ASSET) == true

    /** Ob dieser Bau den Helfer enthält. Fehler beim Lesen der Assets zählen als "nicht enthalten", nie als Absturz. */
    fun isPresent(context: Context): Boolean = runCatching { isPresent(context.assets.list("")) }.getOrDefault(false)

    /** Prüfstelle für Tests: wie der Helfer geöffnet wird. Im Betrieb immer die Asset-Datei. */
    @Volatile
    internal var opener: (Context) -> InputStream = { it.assets.open(ASSET) }

    fun open(context: Context): InputStream = opener(context)

    internal fun reset() {
        opener = { it.assets.open(ASSET) }
    }
}
