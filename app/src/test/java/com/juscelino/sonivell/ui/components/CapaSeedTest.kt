package com.juscelino.sonivell.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Capa gerada: a mesma música tem sempre a mesma capa, e as cinco formas aparecem. */
class CapaSeedTest {
    @Test
    fun mesmaMusicaMesmaCapa() {
        assertEquals(CapaSeed.cor("Pink Floyd"), CapaSeed.cor("  pink floyd "))
        assertEquals(CapaSeed.forma("The Wall"), CapaSeed.forma("THE WALL"))
    }

    @Test
    fun todasAsFormasEAsCoresAparecem() {
        val nomes = (1..200).map { "nome $it" }
        assertEquals(Forma.entries.toSet(), nomes.map(CapaSeed::forma).toSet())
        assertEquals((0 until CapaSeed.CORES).toSet(), nomes.map(CapaSeed::cor).toSet())
    }

    @Test
    fun textoVazioNaoQuebra() {
        assertTrue(CapaSeed.cor("") in 0 until CapaSeed.CORES)
        assertTrue(CapaSeed.forma("") in Forma.entries)
    }
}
