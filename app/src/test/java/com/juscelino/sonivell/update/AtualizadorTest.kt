package com.juscelino.sonivell.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AtualizadorTest {
    @Test
    fun comparaNumeroANumero() {
        assertTrue(Atualizador.maisNova("1.10.0", "1.9.9"))
        assertTrue(Atualizador.maisNova("2.0.0", "1.6.0"))
        assertFalse(Atualizador.maisNova("1.6.0", "1.6.0"))
        assertFalse(Atualizador.maisNova("1.5.9", "1.6.0"))
        assertEquals(false, Atualizador.maisNova("1.6", "1.6.0"))
        assertFalse(Atualizador.maisNova("1.7.0-beta", "1.6.0"))
        assertFalse(Atualizador.maisNova("2.0.0-rc1", "1.6.0"))
    }
}
