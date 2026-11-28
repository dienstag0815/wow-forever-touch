package app.gamenative.ui.screen.wow.auth

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.gamenative.R
import app.gamenative.ui.screen.wow.SettingActionRow
import app.gamenative.ui.screen.wow.SettingRow
import app.gamenative.ui.screen.wow.SettingSwitchRow
import app.gamenative.ui.screen.wow.launcher.CardActionRow
import app.gamenative.ui.screen.wow.launcher.CardSwitchRow
import app.gamenative.ui.screen.wow.launcher.CardText
import app.gamenative.ui.util.SnackbarManager

/** Zustand des Schalters für die Oberfläche: gespeicherte Wahl (Vorgabe aus) und Helfer im Bau. */
private class BrowserSwitchUi(private val context: Context) {
    val helperPresent = BrowserHelper.isPresent(context)
    var stored by mutableStateOf(BattleNetBrowserLogin.enabled(context))
        private set
    val state get() = BrowserLoginChoice.switchState(stored, helperPresent)

    fun set(on: Boolean) {
        stored = on
        BattleNetBrowserLogin.setEnabled(context, on)
    }
}

@Composable
private fun rememberBrowserSwitch(): BrowserSwitchUi {
    val context = LocalContext.current
    return remember { BrowserSwitchUi(context) }
}

/**
 * Die Zeilen der Browser-Anmeldung in der Karte "Battle.net-Anmeldung" (Übersicht der Seite Spieldateien): Schalter (Vorgabe aus), zwei
 * Sätze Erklärung und, solange der Weg an ist, der Hinweis zum gespeicherten Passwort oder, ohne gespeichertes Passwort, die Zeile
 * zum Abmelden (sonst gäbe es keinen Weg, die Battle.net-Seite abzumelden). [onForget] ist die Funktion "Anmeldung vergessen".
 */
@Composable
internal fun BrowserLoginCardRows(enabled: Boolean, hasSavedLogin: Boolean, onForget: () -> Unit) {
    val ui = rememberBrowserSwitch()
    val sw = ui.state
    CardSwitchRow(
        title = stringResource(R.string.browserlogin_title),
        checked = sw.checked,
        enabled = enabled && sw.enabled,
        onChange = ui::set,
    )
    CardText(stringResource(if (sw.missingHelper) R.string.browserlogin_missing else R.string.browserlogin_desc), 5)
    if (sw.checked && hasSavedLogin) CardText(stringResource(R.string.browserlogin_saved_password), 3)
    if (sw.checked && !hasSavedLogin) {
        CardActionRow(
            stringResource(R.string.launcher_files_forget_login), stringResource(R.string.launcher_action_forget),
            enabled = enabled, danger = true, onClick = onForget,
        )
    }
}

/** Dieselben Zeilen in der Detailansicht der Karte (Einstellungszeilen mit Beschreibung). */
@Composable
internal fun BrowserLoginDetailRows(enabled: Boolean, hasSavedLogin: Boolean, onForget: () -> Unit) {
    val ui = rememberBrowserSwitch()
    val sw = ui.state
    SettingSwitchRow(
        title = stringResource(R.string.browserlogin_title),
        checked = sw.checked,
        description = stringResource(if (sw.missingHelper) R.string.browserlogin_missing else R.string.browserlogin_desc),
        enabled = enabled && sw.enabled,
        onChange = ui::set,
    )
    if (sw.checked && hasSavedLogin) SettingRow(title = stringResource(R.string.browserlogin_saved_password))
    if (sw.checked && !hasSavedLogin) {
        SettingActionRow(
            title = stringResource(R.string.launcher_files_forget_login),
            description = stringResource(R.string.browserlogin_forget_desc),
            actionText = stringResource(R.string.launcher_action_forget),
            danger = true,
            enabled = enabled,
            onClick = onForget,
        )
    }
}

/** "Anmeldung vergessen" meldet auch die Battle.net-Seite des Anmeldefensters ab (Cookies und Speicher; nie ein Fehler nach außen). */
internal object BrowserSignOut {
    fun afterForget(context: Context) {
        val wasOn = BattleNetBrowserLogin.enabled(context)
        runCatching { BattleNetBrowserLogin.signOut() }
        if (wasOn) SnackbarManager.show(context.getString(R.string.browserlogin_signed_out))
    }
}
