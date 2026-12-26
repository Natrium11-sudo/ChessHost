package org.example.chesshost.ui.i18n

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Stellt sicher, dass kein fester UI-Text ohne englische Fassung bleibt.
 * Durchsucht die UI-Quellen nach Text-Bausteinen und vergleicht sie mit der
 * Tabelle in [Translations]. Texte mit `$` oder `%` sind Platzhalter und
 * werden hier nicht geprüft.
 */
class LocalizationTest {

    /** Technische Kürzel und Eigennamen, die in jeder Sprache gleich bleiben. */
    private val allowed = setOf(
        "OK", "PGN", "FEN", "ChessHost", "Website", "GitHub", "Editor", "Standard", "https://…/engines.json",
    )

    private val patterns = listOf(
        Regex("""Text\(\s*"([^"]*)""""),
        Regex("""trNow\(\s*"([^"]*)""""),
        Regex("""\btr\(\s*"([^"]*)""""),
        Regex("""text\s*=\s*"([^"]*)""""),
        Regex("""label\s*=\s*"([^"]*)""""),
        Regex("""title\s*=\s*"([^"]*)""""),
        Regex("""description\s*=\s*"([^"]*)""""),
        Regex("""message\s*=\s*"([^"]*)""""),
        Regex("""contentDescription\s*=\s*"([^"]*)""""),
    )

    @Test
    fun `jeder ui-text hat eine englische fassung`() {
        val uiDir = File("src/main/java/org/example/chesshost/ui")
        assertTrue("UI-Ordner nicht gefunden: ${uiDir.absolutePath}", uiDir.isDirectory)

        val missing = mutableListOf<String>()
        uiDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.name != "Localization.kt" }
            .forEach { file ->
                // Kommentare entfernen (Beispiele in KDoc sind kein UI-Text);
                // `//` in URLs wie https:// bleibt stehen.
                val source = file.readText()
                    .replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")
                    .replace(Regex("(?<!:)//[^\\n]*"), "")
                    // Zusammengesetzte Texte ("a" + "b") vor dem Prüfen verbinden.
                    .replace(Regex("\"\\s*\\+\\s*\\n?\\s*\""), "")
                for (pattern in patterns) {
                    for (match in pattern.findAll(source)) {
                        val text = match.groupValues[1]
                        if (text.length < 2) continue
                        if (text in allowed || text in Translations.english) continue
                        if ('$' in text || text.startsWith("%") || text.none { it.isLetter() }) continue
                        missing += "${file.name}: \"$text\""
                    }
                }
            }

        assertTrue(
            "UI-Texte ohne englische Übersetzung:\n" + missing.distinct().joinToString("\n"),
            missing.isEmpty(),
        )
    }
}
