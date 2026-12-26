package org.example.chesshost.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Prüft, wie die Engine-Optionen aus der `uci`-Antwort gelesen werden und
 * welche Befehle daraus für Standard und Schach960 entstehen. Echte Ausgaben
 * von Stockfish 17.1 und Fairy-Stockfish.
 */
class StockfishEngineOptionsTest {

    private val stockfish = listOf(
        "id name Stockfish 17.1",
        "option name Threads type spin default 1 min 1 max 1024",
        "option name Hash type spin default 16 min 1 max 33554432",
        "option name Skill Level type spin default 20 min 0 max 20",
        "option name UCI_Chess960 type check default false",
        "option name EvalFile type string default nn-1111cefa1111.nnue",
        "uciok",
    )

    private val fairyStockfish = listOf(
        "id name Fairy-Stockfish 14",
        "option name Threads type spin default 1 min 1 max 2048",
        "option name UCI_Variant type combo default chess var chess var fischerandom var nocastle var crazyhouse var atomic",
        "option name UCI_Chess960 type check default false",
        "uciok",
    )

    @Test
    fun `stockfish bietet nur den chess960 schalter an`() {
        val options = parseVariantOptions(stockfish)
        assertFalse(options.supportsVariantCombo)
        assertTrue(options.supportsChess960Switch)
        assertEquals(
            listOf("setoption name UCI_Chess960 value true"),
            variantCommands(options, "chess960"),
        )
        assertEquals(
            listOf("setoption name UCI_Chess960 value false"),
            variantCommands(options, "standard"),
        )
    }

    @Test
    fun `fairy-stockfish bekommt uci_variant und den chess960 schalter`() {
        val options = parseVariantOptions(fairyStockfish)
        assertTrue(options.supportsVariantCombo)
        assertEquals(listOf("chess", "fischerandom", "nocastle", "crazyhouse", "atomic"), options.variantValues)
        assertTrue(options.supportsChess960Switch)
        assertEquals(
            listOf(
                "setoption name UCI_Variant value fischerandom",
                "setoption name UCI_Chess960 value true",
            ),
            variantCommands(options, "chess960"),
        )
        assertEquals(
            listOf(
                "setoption name UCI_Variant value chess",
                "setoption name UCI_Chess960 value false",
            ),
            variantCommands(options, "standard"),
        )
    }

    @Test
    fun `wert chess960 wird fischerandom vorgezogen`() {
        val options = parseVariantOptions(
            listOf(
                "option name UCI_Variant type combo default chess var chess var chess960 var fischerandom",
                "option name UCI_Chess960 type check default false",
                "uciok",
            ),
        )
        assertEquals(
            listOf(
                "setoption name UCI_Variant value chess960",
                "setoption name UCI_Chess960 value true",
            ),
            variantCommands(options, "chess960"),
        )
    }

    @Test
    fun `schreibweise des werts bleibt wie in der uci-antwort`() {
        val options = parseVariantOptions(
            listOf(
                "option name UCI_Variant type combo default Chess var Chess var Chess960",
                "uciok",
            ),
        )
        assertEquals(
            listOf("setoption name UCI_Variant value Chess960"),
            variantCommands(options, "chess960"),
        )
        assertEquals(
            listOf("setoption name UCI_Variant value Chess"),
            variantCommands(options, "standard"),
        )
    }

    @Test
    fun `engine ohne varianten-optionen bekommt bei chess960 den alten schalter`() {
        val options = parseVariantOptions(
            listOf(
                "id name Ethereal 14",
                "option name Hash type spin default 16 min 1 max 131072",
                "uciok",
            ),
        )
        assertFalse(options.supportsVariantCombo)
        assertFalse(options.supportsChess960Switch)
        assertEquals(
            listOf("setoption name UCI_Chess960 value true"),
            variantCommands(options, "chess960"),
        )
        assertTrue(variantCommands(options, "standard").isEmpty())
    }

    @Test
    fun `combo ohne chess960-wert sendet nur den schalter`() {
        val options = parseVariantOptions(
            listOf(
                "option name UCI_Variant type combo default chess var chess var crazyhouse",
                "option name UCI_Chess960 type check default false",
                "uciok",
            ),
        )
        assertEquals(
            listOf("setoption name UCI_Chess960 value true"),
            variantCommands(options, "chess960"),
        )
        assertEquals(
            listOf(
                "setoption name UCI_Variant value chess",
                "setoption name UCI_Chess960 value false",
            ),
            variantCommands(options, "standard"),
        )
    }
}
