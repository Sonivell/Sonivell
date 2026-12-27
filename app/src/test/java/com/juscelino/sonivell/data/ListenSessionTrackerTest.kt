package com.juscelino.sonivell.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListenSessionTrackerTest {
    private val duracao = 200_000L

    /** Toca a faixa de [de] até [ate], um segundo por vez. */
    private fun ListenSessionTracker.toca(id: Long, de: Long, ate: Long) {
        for (p in de..ate step 1_000L) assertNull(observe(id, p, duracao, true, p))
    }

    @Test
    fun ouvirInteiraConta() {
        val t = ListenSessionTracker()
        t.toca(1, 0, 199_000)
        val e = t.observe(2, 0, duracao, true, 200_000)!!
        assertTrue(e.completed)
        assertFalse(e.skipped)
    }

    @Test
    fun repetirContaDeNovo() {
        val t = ListenSessionTracker()
        t.toca(1, 0, 199_000)
        assertNotNull(t.observe(1, 0, duracao, true, 200_000))
        t.toca(1, 1_000, 199_000)
        val e = t.observe(2, 0, duracao, true, 400_000)!!
        assertEquals(1L, e.trackId)
        assertTrue(e.completed)
    }

    @Test
    fun retomarPertoDoFimNaoEPulo() {
        val t = ListenSessionTracker()
        t.toca(1, 180_000, 199_000)
        val e = t.observe(2, 0, duracao, true, 200_000)!!
        assertFalse(e.completed)
        assertFalse(e.skipped)
    }

    @Test
    fun trocarCedoEPulo() {
        val t = ListenSessionTracker()
        t.toca(1, 0, 10_000)
        assertTrue(t.observe(2, 0, duracao, true, 11_000)!!.skipped)
    }
}
