package com.juscelino.sonivell.ui.theme

import androidx.compose.ui.graphics.Color
import com.juscelino.sonivell.data.UiStyle
import org.junit.Assert.assertTrue
import org.junit.Test

/** O guia pede 4,5:1 em todo texto. Se alguém mexer numa cor e o texto apagar, este teste avisa. */
class BlocosTest {
    private fun confere(nome: String, texto: Color, fundo: Color) =
        assertTrue("$nome: ${contraste(texto, fundo)}", contraste(texto, fundo) >= 4.5f)

    @Test
    fun textoNosBlocos() {
        listOf(Bloco.Lima, Bloco.Lilas, Bloco.LilasCapa, Bloco.Pessego, Bloco.Ceu, Bloco.Menta, Bloco.Gelo)
            .forEach { confere("tinta em $it", Bloco.Tinta, it) }
        AccentChoice.entries.forEach { confere("tinta em ${it.name}", Bloco.Tinta, it.dark) }
    }

    @Test
    fun textoEmTodosOsEstilosNosDoisModos() {
        UiStyle.entries.flatMap { listOf(blocosDoEstilo(it, true), blocosDoEstilo(it, false)) }.forEach { c ->
            listOf(c.fundo, c.cartao).forEach { f ->
                confere("texto", c.texto, f)
                confere("apoio", c.apoio, f)
                confere("perigo", c.perigo, f)
            }
            confere("texto no alto", c.texto, c.alto)
            confere("apoio no alto", c.apoio, c.alto)
        }
    }

    @Test
    fun playerSempreLegivel() {
        listOf(0xFF000000, 0xFF20262F, 0xFF7A1F3D, 0xFF12355C, 0xFF808080, 0xFFFF0000, 0xFFFFFFFF)
            .forEach { confere("player $it", Bloco.Tinta, corDeBloco(Color(it))) }
    }

    @Test
    fun versosApagadosAindaDaoParaLer() {
        listOf(0xFFD9CCFF, 0xFFC6F432, 0xFFFFD0BE, 0xFFA9D8FF, 0xFFA8ECD0, 0xFF808080, 0xFF7A1F3D, 0xFF000000)
            .map { corDeBloco(Color(it)) }
            .forEach { confere("verso em $it", tomApagado(it), it) }
    }
}
