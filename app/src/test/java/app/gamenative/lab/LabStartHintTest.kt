package app.gamenative.lab

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** touch9.41: Hinweis zur Startzeit (V6) im Schritt "Spielen" und die Texte der beiden neuen Schalter, de und en. */
class LabStartHintTest {
    private fun load(dir: String): Map<String, String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/$dir/strings_lab.xml"))
        val nodes = document.getElementsByTagName("string")
        return (0 until nodes.length).associate { i -> nodes.item(i).attributes.getNamedItem("name").nodeValue to nodes.item(i).textContent }
    }

    private val en = load("values")
    private val de = load("values-de")

    @Test
    fun startTimeHintNamesAboutTwoMinutesAndMarksItAsSomeoneElsesExperience() {
        val textEn = en.getValue("lab_guide_step7_hint")
        val textDe = de.getValue("lab_guide_step7_hint")
        assertTrue(textEn, textEn.contains("2 minutes") && textEn.contains("Experience of another user"))
        assertTrue(textDe, textDe.contains("2 Minuten") && textDe.contains("Erfahrungswert eines anderen Nutzers"))
        assertTrue(textDe.contains("über Battle.net"))
    }

    @Test
    fun closeSwitchTextsAsAgreed() {
        assertEquals("Close Battle.net after the game has started", en.getValue("lab_close_bnet"))
        assertEquals("Battle.net nach dem Spielstart beenden", de.getValue("lab_close_bnet"))
        // Ein Satz Erklärung: spart Leistung; bricht die Verbindung ab, ausschalten.
        assertTrue(en.getValue("lab_close_bnet_desc").contains("turn this off"))
        assertTrue(de.getValue("lab_close_bnet_desc").contains("schalte es aus"))
    }

    @Test
    fun newTextsNameNoPersonOrCompanyOrAddress() {
        val keys = listOf("lab_guide_step7_hint", "lab_close_bnet", "lab_close_bnet_desc", "lab_bnet_config", "lab_bnet_config_desc")
        for (key in keys) for (text in listOf(en.getValue(key), de.getValue(key))) {
            assertFalse(key, text.contains("http", ignoreCase = true) || text.contains("@") || text.contains("Teslalgm", ignoreCase = true))
        }
    }
}
