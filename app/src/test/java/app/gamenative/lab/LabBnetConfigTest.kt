package app.gamenative.lab

import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** V3: nur zwei Einträge in `Battle.net.config`, Rest der Datei unberührt, Inhalt nie im Protokoll. Alle Namen und Werte frei erfunden. */
class LabBnetConfigTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val account = "Zyxwv-Probekonto-Beispiel"

    private val sample = """{
    "Client": {
        "AutoLogin": "true",
        "HardwareAcceleration": "true",
        "GameLaunchWindowBehavior": "2",
        "SavedAccountNames": "$account",
        "Sound": { "Enabled": "true" }
    },
    "User": {
        "LastLoginRegion": "EU",
        "LastLoginAddress": "eu.example.invalid"
    }
}
"""

    private fun patched(text: String): LabBnetConfig.Outcome.Patched = LabBnetConfig.patch(text) as LabBnetConfig.Outcome.Patched

    // --- Der Textaustausch ---

    @Test
    fun setsExactlyTheTwoValuesAndKeepsEveryOtherCharacter() {
        val out = patched(sample)
        assertEquals(
            sample.replace("\"HardwareAcceleration\": \"true\"", "\"HardwareAcceleration\": \"false\"")
                .replace("\"GameLaunchWindowBehavior\": \"2\"", "\"GameLaunchWindowBehavior\": \"0\""),
            out.text,
        )
        assertEquals(
            listOf(
                LabBnetConfig.Change("Client.HardwareAcceleration", "true", "false"),
                LabBnetConfig.Change("Client.GameLaunchWindowBehavior", "2", "0"),
            ),
            out.changes,
        )
    }

    @Test
    fun noOtherEntryChangesNotTheRegionNorTheAccount() {
        val before = JSONObject(sample)
        val after = JSONObject(patched(sample).text)
        assertEquals("EU", after.getJSONObject("User").getString("LastLoginRegion"))
        assertEquals("eu.example.invalid", after.getJSONObject("User").getString("LastLoginAddress"))
        assertEquals(account, after.getJSONObject("Client").getString("SavedAccountNames"))
        for (obj in listOf(before, after)) obj.getJSONObject("Client").run { remove("HardwareAcceleration"); remove("GameLaunchWindowBehavior") }
        assertEquals(before.toString(), after.toString())
    }

    @Test
    fun alreadyAsWantedChangesNothing() {
        val done = patched(sample).text
        assertEquals(LabBnetConfig.Outcome.AlreadySet, LabBnetConfig.patch(done))
    }

    @Test
    fun keepsTheTypeOfExistingValues() {
        val text = """{"Client":{"HardwareAcceleration":true,"GameLaunchWindowBehavior":2}}"""
        assertEquals("""{"Client":{"HardwareAcceleration":false,"GameLaunchWindowBehavior":0}}""", patched(text).text)
        assertEquals(LabBnetConfig.Outcome.AlreadySet, LabBnetConfig.patch("""{"Client":{"HardwareAcceleration":false,"GameLaunchWindowBehavior":0}}"""))
        assertEquals(LabBnetConfig.Outcome.AlreadySet, LabBnetConfig.patch("""{"Client":{"HardwareAcceleration":"False","GameLaunchWindowBehavior":"0"}}"""))
    }

    @Test
    fun addsMissingEntriesInsideTheExistingClientSection() {
        val text = "{\n    \"Client\": {\n        \"AutoLogin\": \"true\"\n    },\n    \"User\": {}\n}\n"
        val out = patched(text)
        assertEquals(
            "{\n    \"Client\": {\n        \"AutoLogin\": \"true\",\n        \"HardwareAcceleration\": \"false\",\n        \"GameLaunchWindowBehavior\": \"0\"\n    },\n    \"User\": {}\n}\n",
            out.text,
        )
        assertEquals(listOf(null, null), out.changes.map { it.old })
        assertEquals("false", JSONObject(out.text).getJSONObject("Client").getString("HardwareAcceleration"))
    }

    @Test
    fun addsIntoAnEmptyOrOneLineClientSection() {
        for (text in listOf("""{"Client":{}}""", """{"Client":{"A":"b"}}""", "{ \"Client\" : { } }")) {
            val client = JSONObject(patched(text).text).getJSONObject("Client")
            assertEquals(text, "false", client.getString("HardwareAcceleration"))
            assertEquals(text, "0", client.getString("GameLaunchWindowBehavior"))
        }
    }

    @Test
    fun aStringWithBracesAndEscapesDoesNotConfuseTheScan() {
        val text = """{"Client":{"Note":"a } \" { b","HardwareAcceleration":"true"},"Other":{"HardwareAcceleration":"true"}}"""
        val out = JSONObject(patched(text).text)
        assertEquals("false", out.getJSONObject("Client").getString("HardwareAcceleration"))
        // Ein gleichnamiger Eintrag in einem anderen Abschnitt bleibt.
        assertEquals("true", out.getJSONObject("Other").getString("HardwareAcceleration"))
        assertEquals("a } \" { b", out.getJSONObject("Client").getString("Note"))
    }

    @Test
    fun invalidOrIncompleteFilesAreLeftAlone() {
        assertTrue(LabBnetConfig.patch("") is LabBnetConfig.Outcome.Skipped)
        assertTrue(LabBnetConfig.patch("{ not json") is LabBnetConfig.Outcome.Skipped)
        assertTrue(LabBnetConfig.patch("[1,2]") is LabBnetConfig.Outcome.Skipped)
        assertTrue(LabBnetConfig.patch("""{"User":{"A":"b"}}""") is LabBnetConfig.Outcome.Skipped)
        assertTrue(LabBnetConfig.patch("""{"Client":"text"}""") is LabBnetConfig.Outcome.Skipped)
    }

    @Test
    fun oddOldValuesAreNotPrintedInTheLog() {
        val text = """{"Client":{"HardwareAcceleration":"$account","GameLaunchWindowBehavior":"2"}}"""
        val lines = LabBnetConfig.changeLines(patched(text).changes)
        assertEquals("Battle.net settings: set Client.HardwareAcceleration (other) -> false", lines[0])
        assertFalse(lines.joinToString("\n").contains("Zyxwv"))
    }

    // --- Dateien im Prefix ---

    private fun driveC(): File = tmp.newFolder("drive_c")

    private fun configIn(driveC: File, text: String?): File {
        val dir = File(driveC, "users/xuser/AppData/Roaming/Battle.net").apply { mkdirs() }
        return File(dir, LabBnetConfig.FILE_NAME).also { if (text != null) it.writeText(text) }
    }

    @Test
    fun theLogNeverContainsTheFileContent() {
        val c = driveC()
        configIn(c, sample)
        val log = LabBnetConfig.apply(c).joinToString("\n")
        assertTrue(log, log.contains("Client.HardwareAcceleration true -> false"))
        assertTrue(log, log.contains("Client.GameLaunchWindowBehavior 2 -> 0"))
        for (secret in listOf("Zyxwv", "beispiel.invalid", "eu.example", "EU", "AutoLogin", "SavedAccountNames", "LastLogin")) {
            assertFalse("log shows $secret", log.contains(secret))
        }
        // Auch die Kopf- und Skip-Zeilen enthalten nichts davon.
        assertFalse(LabBnetConfig.headerLine(true).contains("Zyxwv"))
    }

    @Test
    fun writesTheChangeAndOneBackupOnly() {
        val c = driveC()
        val file = configIn(c, sample)
        LabBnetConfig.apply(c)
        val backup = File(file.parentFile, LabBnetConfig.BACKUP_NAME)
        assertEquals(sample, backup.readText())
        assertEquals("false", JSONObject(file.readText()).getJSONObject("Client").getString("HardwareAcceleration"))
        // Ein späterer Lauf ändert die Datei wieder (Battle.net hat sie überschrieben), die Sicherung bleibt die erste.
        file.writeText(sample.replace("Zyxwv", "Abcde"))
        LabBnetConfig.apply(c)
        assertEquals(sample, backup.readText())
        assertEquals(setOf(LabBnetConfig.FILE_NAME, LabBnetConfig.BACKUP_NAME), file.parentFile.list()!!.toSet())
    }

    @Test
    fun aSecondRunWithTheSameValuesChangesNothing() {
        val c = driveC()
        val file = configIn(c, sample)
        LabBnetConfig.apply(c)
        val once = file.readText()
        val lines = LabBnetConfig.apply(c)
        assertEquals(once, file.readText())
        assertEquals(listOf("Battle.net settings: already as wanted (2 entries)"), lines)
    }

    @Test
    fun missingFileIsNotCreated() {
        val c = driveC()
        File(c, "users/xuser/AppData/Roaming/Battle.net").mkdirs()
        val lines = LabBnetConfig.apply(c)
        assertEquals(listOf("Battle.net settings: skipped (Battle.net.config not found, nothing created)"), lines)
        assertTrue(File(c, "users/xuser/AppData/Roaming/Battle.net").list()!!.isEmpty())
        assertTrue(LabBnetConfig.apply(File(tmp.root, "gibt-es-nicht")).first().contains("not found"))
    }

    @Test
    fun invalidFileIsNeitherChangedNorBackedUp() {
        val c = driveC()
        val file = configIn(c, "{ \"Client\": { broken")
        val lines = LabBnetConfig.apply(c)
        assertEquals("{ \"Client\": { broken", file.readText())
        assertFalse(File(file.parentFile, LabBnetConfig.BACKUP_NAME).exists())
        assertTrue(lines.single().contains("not valid JSON"))
    }

    @Test
    fun noBackupMeansNoChange() {
        val c = driveC()
        val file = configIn(c, sample)
        // Ein Ordner gleichen Namens verhindert die Sicherung: die Datei darf dann nicht geändert werden.
        File(file.parentFile, LabBnetConfig.BACKUP_NAME).mkdirs()
        val lines = LabBnetConfig.apply(c)
        assertEquals(sample, file.readText())
        assertTrue(lines.single().contains("skipped"))
    }

    @Test
    fun settingsDefaultsAndRoundTrip() {
        assertTrue(LabSettings().adjustBnetConfig)
        assertFalse(LabSettings().closeBattleNet)
        val s = LabSettings(closeBattleNet = true, adjustBnetConfig = false)
        val back = LabSettings.fromJson(s.toJson())
        assertTrue(back.closeBattleNet)
        assertFalse(back.adjustBnetConfig)
        assertFalse(LabSettings.fromJson(null).closeBattleNet)
        assertTrue(LabSettings.fromJson("{}").adjustBnetConfig)
    }

    @Test
    fun headerLines() {
        assertEquals("Battle.net settings: adjust on", LabBnetConfig.headerLine(true))
        assertEquals("Battle.net settings: adjust off", LabBnetConfig.headerLine(false))
    }
}
