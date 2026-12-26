package com.juscelino.sonivell.ui.components

import java.util.Locale

/**
 * Escolha estável da capa Onda: a cor sai do artista e o formato da onda do álbum.
 * FNV-1a de 32 bits sobre o texto em UTF-8 (sem String.hashCode), para o resultado ser sempre
 * o mesmo.
 */
object OndaSeed {
    const val CORES = 5
    const val ONDAS = 4

    fun fnv1a(texto: String): Long {
        var h = 0x811c9dc5L
        for (b in texto.toByteArray(Charsets.UTF_8)) {
            h = h xor (b.toLong() and 0xff)
            h = (h * 0x01000193L) and 0xffffffffL
        }
        return h
    }

    fun normalizar(texto: String): String = texto.trim().lowercase(Locale.ROOT)

    /** Índice da cor (0..4) para o artista do álbum. */
    fun cor(artista: String): Int = (fnv1a(normalizar(artista)) % CORES).toInt()

    /** Índice do formato da onda (0..3) para o álbum. */
    fun onda(album: String): Int = (fnv1a(normalizar(album)) % ONDAS).toInt()
}
