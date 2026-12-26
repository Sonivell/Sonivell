package com.juscelino.sonivell.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.theme.Bloco

/** As seis cores: o fundo, o desenho e o fundo quando a capa fica em cima de um bloco da mesma cor. */
private class CorDaCapa(val fundo: Color, val desenho: Color, val sobreBloco: Color)

private val Cores = listOf(
    CorDaCapa(Bloco.Lilas, Bloco.Tinta, Bloco.LilasCapa),
    CorDaCapa(Bloco.Ceu, Color(0xFF12355C), Color(0xFF8EC8F8)),
    CorDaCapa(Color(0xFF20262F), Bloco.Lima, Color(0xFF20262F)),
    CorDaCapa(Bloco.Pessego, Color(0xFFA03A18), lerp(Bloco.Pessego, Color(0xFFA03A18), 0.16f)),
    CorDaCapa(Bloco.Menta, Color(0xFF0D4B38), Color(0xFF7FDCB8)),
    CorDaCapa(Color(0xFFFF9F5A), Color(0xFF4A1D00), lerp(Color(0xFFFF9F5A), Color(0xFF4A1D00), 0.12f)),
)

/** As cinco formas, num quadro de 100 por 100: uma forma só, ocupando uns 70% dele. */
internal enum class Forma { ONDA, MAR, BARRAS, DISCO, SERRA }

/** Escolha estável: a cor sai do artista e a forma do álbum, então a mesma música tem sempre a mesma capa. */
internal object CapaSeed {
    const val CORES = 6

    fun cor(artista: String): Int = (OndaSeed.fnv1a(OndaSeed.normalizar(artista)) % CORES).toInt()

    fun forma(album: String): Forma = Forma.entries[(OndaSeed.fnv1a(OndaSeed.normalizar(album)) % Forma.entries.size).toInt()]
}

/** Nome do álbum e do artista usados na capa gerada de uma faixa. */
internal fun Track.chavesDaCapa(): Pair<String, String> =
    (rawAlbum?.takeIf { it.isNotBlank() } ?: title) to (albumArtist?.takeIf { it.isNotBlank() } ?: artist)

/** Cor de fundo da capa gerada desta faixa: vira a cor do player quando a música não tem capa. */
internal fun corDaCapaGerada(track: Track): Color = Cores[CapaSeed.cor(track.chavesDaCapa().second)].fundo

private fun forma(desenho: String) = PathParser().parsePathString(desenho).toPath()

private val Onda = forma("M14 62C26 22 38 22 50 50S74 78 86 38")
private val Mar = forma("M0 74q12.5-14 25 0t25 0t25 0t25 0V100H0z")
private val Barras = forma("M18 80V46M34 80V26M50 80V54M66 80V18M82 80V40")
private val Serra = forma("M12 78L36 26L52 60L64 40L88 78Z")

/** Capa de música sem arte: uma cor de fundo, uma forma e mais nada. */
@Composable
fun CapaGerada(album: String, artista: String, modifier: Modifier = Modifier, sobreBloco: Boolean = false) {
    val cor = Cores[CapaSeed.cor(artista)]
    val forma = CapaSeed.forma(album)
    val fundo = if (sobreBloco) cor.sobreBloco else cor.fundo
    Canvas(modifier.background(fundo)) {
        val lado = size.minDimension
        translate((size.width - lado) / 2f, (size.height - lado) / 2f) {
            scale(lado / 100f, Offset.Zero) { desenhar(forma, cor.desenho, fundo) }
        }
    }
}

/** A capa gerada como imagem, para o widget da tela inicial. */
internal fun capaGeradaEmImagem(album: String, artista: String, lado: Int): android.graphics.Bitmap {
    val cor = Cores[CapaSeed.cor(artista)]
    val imagem = ImageBitmap(lado, lado)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(imagem), Size(lado.toFloat(), lado.toFloat())) {
        drawRect(cor.sobreBloco)
        scale(lado / 100f, Offset.Zero) { desenhar(CapaSeed.forma(album), cor.desenho, cor.sobreBloco) }
    }
    return imagem.asAndroidBitmap()
}

/** Cor de fundo da capa gerada de um artista. */
internal fun corDaCapaGerada(artista: String): Color = Cores[CapaSeed.cor(artista)].fundo

private fun DrawScope.desenhar(forma: Forma, cor: Color, fundo: Color) {
    when (forma) {
        Forma.ONDA -> drawPath(Onda, cor, style = Stroke(13f, cap = StrokeCap.Round))
        Forma.MAR -> {
            drawCircle(cor, 17f, Offset(50f, 38f))
            drawPath(Mar, cor)
        }
        Forma.BARRAS -> drawPath(Barras, cor, style = Stroke(10f, cap = StrokeCap.Round))
        Forma.DISCO -> {
            drawCircle(cor, 30f, Offset(50f, 50f))
            drawCircle(fundo, 11f, Offset(50f, 50f))
        }
        Forma.SERRA -> {
            drawPath(Serra, cor)
            drawPath(Serra, cor, style = Stroke(6f, join = StrokeJoin.Round))
        }
    }
}
