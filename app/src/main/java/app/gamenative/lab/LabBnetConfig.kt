package app.gamenative.lab

import org.json.JSONObject
import java.io.File

/**
 * Battle.net-Einstellungen vor dem Labor-Start (V3). Gesetzt werden nur die zwei Einträge, die der Bericht `teslalgm_2026-11-17.md` (C6) belegt,
 * in der **vorhandenen** `Battle.net.config` des Labor-Prefix:
 *  - `Client.HardwareAcceleration` auf aus (Battle.net rechnet sonst mit einer Grafikkarte, die es unter Wine nicht gibt),
 *  - `Client.GameLaunchWindowBehavior` auf 0 (der Launcher bleibt beim Spielstart offen).
 * Nichts sonst wird angefasst: keine Anmelderegion, keine Konten, keine anderen Einträge. Die Änderung ist ein gezielter Textaustausch der
 * beiden Werte (der Rest der Datei bleibt Zeichen für Zeichen gleich) und wird danach gegengeprüft. Fehlt die Datei, wird nichts angelegt; ist sie
 * kein gültiges JSON oder hat keinen Abschnitt `Client`, bleibt sie unberührt. Der Inhalt der Datei kommt nie in Protokoll, Bericht oder logcat:
 * ausgegeben werden nur die Namen der beiden Einträge und deren alte und neue Werte.
 */
object LabBnetConfig {
    const val FILE_NAME = "Battle.net.config"
    const val BACKUP_NAME = "Battle.net.config.bak"
    const val SECTION = "Client"

    /** Ein Eintrag, den das Labor setzt: Name, Wert im Text (so, wie Battle.net ihn schreibt) und der gemeinte Wert als Wahrheitswert oder Zahl. */
    data class Entry(val name: String, val text: String, val bool: Boolean? = null, val number: Int? = null)

    val ENTRIES = listOf(
        Entry("HardwareAcceleration", "false", bool = false),
        Entry("GameLaunchWindowBehavior", "0", number = 0),
    )

    /** Eine Änderung: voller Name, alter Wert (null = fehlte) und neuer Wert, beide als kurzer Text. */
    data class Change(val name: String, val old: String?, val new: String)

    sealed class Outcome {
        /** Die Datei hat schon die gewünschten Werte. */
        object AlreadySet : Outcome()
        data class Patched(val text: String, val changes: List<Change>) : Outcome()
        data class Skipped(val reason: String) : Outcome()
    }

    private class Member(val keyStart: Int, val key: String, val valueStart: Int, val valueEnd: Int)

    /** Berechnet den neuen Text, ohne etwas zu schreiben. Rein. */
    fun patch(text: String): Outcome {
        val root = runCatching { JSONObject(text) }.getOrNull() ?: return Outcome.Skipped("$FILE_NAME is not valid JSON, not changed")
        val client = root.optJSONObject(SECTION) ?: return Outcome.Skipped("no $SECTION section in $FILE_NAME, not changed")
        val clientMember = runCatching { members(text, text.indexOf('{')) }.getOrNull()?.find { it.key == SECTION && text[it.valueStart] == '{' }
            ?: return Outcome.Skipped("$SECTION section not found in the text, not changed")
        val edits = ArrayList<Triple<Int, Int, String>>() // von, bis, neuer Text
        val changes = ArrayList<Change>()
        val inner = runCatching { members(text, clientMember.valueStart) }.getOrNull()
            ?: return Outcome.Skipped("the $SECTION section could not be read, not changed")
        val adds = ArrayList<String>()
        for (e in ENTRIES) {
            val existing = if (client.has(e.name)) client.opt(e.name) else null
            if (existing != null && matches(existing, e)) continue
            val member = inner.find { it.key == e.name }
            val rendered = if (existing == null || existing is String) "\"${e.text}\"" else if (e.bool != null) e.bool.toString() else e.number.toString()
            changes += Change("$SECTION.${e.name}", existing?.let { shown(it) }, e.text)
            if (member != null) edits += Triple(member.valueStart, member.valueEnd, rendered) else adds += "\"${e.name}\": $rendered"
        }
        if (changes.isEmpty()) return Outcome.AlreadySet
        if (adds.isNotEmpty()) {
            // Neue Einträge hinter den letzten Eintrag (oder hinter die öffnende Klammer), mit der Einrückung des ersten Eintrags, wenn die Datei mehrzeilig ist.
            val indent = inner.firstOrNull()?.let { m ->
                val nl = text.lastIndexOf('\n', m.keyStart)
                if (nl >= clientMember.valueStart) text.substring(nl + 1, m.keyStart).takeIf { it.isBlank() } else null
            }
            val lead = if (indent != null) "\n$indent" else " "
            val at = inner.lastOrNull()?.valueEnd ?: (clientMember.valueStart + 1)
            val inserted = (if (inner.isEmpty()) "" else ",") + lead + adds.joinToString(",$lead")
            edits += Triple(at, at, inserted)
        }
        val patched = StringBuilder(text)
        for ((from, to, with) in edits.sortedByDescending { it.first }) patched.replace(from, to, with)
        val result = patched.toString()
        verify(root, result)?.let { return Outcome.Skipped(it) }
        return Outcome.Patched(result, changes)
    }

    private fun matches(existing: Any, e: Entry): Boolean = when (existing) {
        is Boolean -> e.bool != null && existing == e.bool
        is Number -> e.number != null && existing.toInt() == e.number
        is String -> existing.trim().equals(e.text, ignoreCase = true)
        else -> false
    }

    /** Kurzer, harmloser Text eines alten Werts fürs Protokoll: nur kurze Wörter aus Buchstaben, Ziffern, Punkt, Strich; sonst ein Platzhalter. */
    private fun shown(value: Any): String {
        val s = value.toString()
        return if (s.length <= 16 && s.all { it.isLetterOrDigit() || it == '.' || it == '-' || it == '_' }) s else "(other)"
    }

    /** Gegenprobe: gültiges JSON, und außer den beiden Einträgen ist nichts anders als vorher. Gibt einen Grund zurück, wenn nicht. */
    private fun verify(before: JSONObject, patchedText: String): String? {
        val after = runCatching { JSONObject(patchedText) }.getOrNull() ?: return "the changed text would not be valid JSON, not changed"
        val a = JSONObject(before.toString())
        val b = JSONObject(after.toString())
        for (obj in listOf(a, b)) {
            val c = obj.optJSONObject(SECTION) ?: return "the $SECTION section would be lost, not changed"
            ENTRIES.forEach { c.remove(it.name) }
        }
        return if (a.toString() == b.toString()) null else "the check found another change, not changed"
    }

    /**
     * Die Einträge des Objekts, das bei [open] mit `{` beginnt: Schlüssel, Beginn des Schlüssels und Beginn und Ende (ausschließlich) des Werts im Text.
     * Der Wert eines Eintrags `{…}` endet hinter seiner schließenden Klammer; wirft bei Unlesbarem (der Aufrufer fängt das).
     */
    private fun members(text: String, open: Int): List<Member> {
        require(open >= 0 && text[open] == '{')
        val out = ArrayList<Member>()
        var i = open + 1
        while (true) {
            while (i < text.length && (text[i].isWhitespace() || text[i] == ',')) i++
            if (i >= text.length) error("unterminated")
            if (text[i] == '}') return out
            if (text[i] != '"') error("key expected")
            val keyEnd = stringEnd(text, i)
            val key = text.substring(i + 1, keyEnd - 1)
            val keyStart = i
            i = keyEnd
            while (i < text.length && text[i].isWhitespace()) i++
            if (i >= text.length || text[i] != ':') error("colon expected")
            i++
            while (i < text.length && text[i].isWhitespace()) i++
            val valueStart = i
            i = when (text[i]) {
                '"' -> stringEnd(text, i)
                '{', '[' -> bracketEnd(text, i)
                else -> {
                    var j = i
                    while (j < text.length && text[j] !in ",}] \t\r\n") j++
                    j
                }
            }
            out += Member(keyStart, key, valueStart, i)
        }
    }

    private fun stringEnd(text: String, start: Int): Int {
        var i = start + 1
        while (i < text.length) {
            when (text[i]) {
                '\\' -> i++
                '"' -> return i + 1
            }
            i++
        }
        error("unterminated string")
    }

    private fun bracketEnd(text: String, start: Int): Int {
        var depth = 0
        var i = start
        while (i < text.length) {
            when (text[i]) {
                '"' -> { i = stringEnd(text, i); continue }
                '{', '[' -> depth++
                '}', ']' -> { depth--; if (depth == 0) return i + 1 }
            }
            i++
        }
        error("unterminated bracket")
    }

    // --- Dateien ---

    /** Zeilen für den Kopf des Protokolls; [on] = Schalter. Ohne Schalter nur die Kopfzeile (die Datei wird nie angefasst). */
    fun headerLine(on: Boolean): String = "Battle.net settings: ${if (on) "adjust on" else "adjust off"}"

    fun changeLines(changes: List<Change>): List<String> =
        changes.map { "Battle.net settings: set ${it.name} ${it.old ?: "(missing)"} -> ${it.new}" }

    /** Die Pfade der `Battle.net.config` im Prefix ([driveC]): in den Ordnern `Battle.net` unter `users/<Name>/AppData/<Zweig>`; nur vorhandene Dateien. */
    fun findFiles(driveC: File): List<File> =
        LabReportSelect.battleNetRoots(driveC).map { File(it, FILE_NAME) }.filter { it.isFile }

    /**
     * Wendet die Änderung auf die Dateien im Prefix an und gibt die Protokollzeilen zurück. Legt nie eine Datei an. Vor der ersten Änderung entsteht
     * einmalig `Battle.net.config.bak` daneben (gelingt das nicht, wird nichts geändert). Fehler werden zu einer Zeile, nie zu einer Ausnahme.
     */
    fun apply(driveC: File): List<String> {
        val files = runCatching { findFiles(driveC) }.getOrDefault(emptyList())
        if (files.isEmpty()) return listOf("Battle.net settings: skipped ($FILE_NAME not found, nothing created)")
        return files.flatMap { file -> runCatching { applyTo(file) }.getOrElse { listOf("Battle.net settings: skipped (error ${it.javaClass.simpleName})") } }
    }

    private fun applyTo(file: File): List<String> {
        val text = file.readText(Charsets.UTF_8)
        return when (val outcome = patch(text)) {
            Outcome.AlreadySet -> listOf("Battle.net settings: already as wanted (${ENTRIES.size} entries)")
            is Outcome.Skipped -> listOf("Battle.net settings: skipped (${outcome.reason})")
            is Outcome.Patched -> {
                val backup = File(file.parentFile, BACKUP_NAME)
                if (!backup.isFile) {
                    val copied = runCatching { file.copyTo(backup, overwrite = false) }.isSuccess
                    if (!copied) return listOf("Battle.net settings: skipped (backup $BACKUP_NAME could not be written, not changed)")
                }
                val tmp = File(file.parentFile, "$FILE_NAME.tmp")
                tmp.writeText(outcome.text, Charsets.UTF_8)
                if (!tmp.renameTo(file)) {
                    file.writeText(outcome.text, Charsets.UTF_8)
                    tmp.delete()
                }
                changeLines(outcome.changes)
            }
        }
    }
}
