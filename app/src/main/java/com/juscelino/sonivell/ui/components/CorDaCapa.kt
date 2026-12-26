package com.juscelino.sonivell.ui.components

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.graphics.Color as AColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.corDeBloco

/**
 * A cor do player, da letra e do mini player: a principal da capa, clareada até o texto em tinta ficar
 * legível. Sem capa, vale a cor da capa gerada. Na troca de música muda em 400 ms e, enquanto a capa
 * nova não carrega, fica a da anterior.
 */
@Composable
fun corDaCapa(track: Track, animar: Boolean = true): Color {
    val context = LocalContext.current
    var cor by remember { mutableStateOf<Color?>(null) }
    LaunchedEffect(track.artUri, track.albumId) {
        cor = corDeBloco(corPrincipal(context, track.artUri) ?: corDaCapaGerada(track))
    }
    val animada by animateColorAsState(cor ?: corDeBloco(corDaCapaGerada(track)), if (animar) tween(400) else snap(), label = "cor da capa")
    return animada
}

/** Pedidos das telas abertas. Na troca de tela as duas existem por um instante, e vale a última. */
private val pedidosDeIcones = mutableListOf<Pair<Any, Boolean>>()

/** Tela com cor própria até o topo: diz se os ícones do sistema ficam escuros enquanto ela está aberta. */
@Composable
fun IconesDoSistemaEscuros(escuros: Boolean = true) {
    val view = LocalView.current
    val temaEscuro = LocalBlocos.current.escuro
    DisposableEffect(view, temaEscuro, escuros) {
        val barras = (view.context as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        val pedido = Any() to escuros
        pedidosDeIcones += pedido
        barras?.isAppearanceLightStatusBars = escuros
        onDispose {
            pedidosDeIcones.removeAll { it.first === pedido.first }
            barras?.isAppearanceLightStatusBars = pedidosDeIcones.lastOrNull()?.second ?: !temaEscuro
        }
    }
}

/** Cor dominante da capa em [arte], ou null se a música não tem capa. */
internal suspend fun corPrincipal(context: android.content.Context, arte: Any?): Color? {
    val request = ImageRequest.Builder(context)
        .data(arte)
        .size(48)
        .allowHardware(false)
        .build()
    val result = context.imageLoader.execute(request) as? SuccessResult ?: return null
    return withContext(Dispatchers.Default) {
        runCatching { dominant(result.drawable.toBitmap(48, 48, Bitmap.Config.ARGB_8888)) }.getOrNull()
    }
}

/** Média dos pixels com peso maior para os mais saturados e claros (evita um cinza lavado). */
internal fun dominant(bitmap: Bitmap): Color {
    val hsv = FloatArray(3)
    var r = 0.0
    var g = 0.0
    var b = 0.0
    var total = 0.0
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    for (p in pixels) {
        if (AColor.alpha(p) < 128) continue
        AColor.colorToHSV(p, hsv)
        val w = 0.05 + hsv[1] * hsv[2]
        r += AColor.red(p) * w
        g += AColor.green(p) * w
        b += AColor.blue(p) * w
        total += w
    }
    if (total == 0.0) return Color(0xFF2A2626)
    return Color((r / total).toInt(), (g / total).toInt(), (b / total).toInt())
}
