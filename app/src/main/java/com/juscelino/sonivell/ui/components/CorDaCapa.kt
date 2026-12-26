package com.juscelino.sonivell.ui.components

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import com.juscelino.sonivell.ui.nowplaying.corPrincipal
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.corDeBloco

/**
 * A cor do player, da letra e do mini player: a principal da capa, clareada até o texto em tinta ficar
 * legível. Sem capa, vale a cor da capa gerada. Na troca de música muda em 400 ms e, enquanto a capa
 * nova não carrega, fica a da anterior.
 */
@Composable
fun corDaCapa(track: Track): Color {
    val context = LocalContext.current
    var cor by remember { mutableStateOf<Color?>(null) }
    LaunchedEffect(track.artUri, track.albumId) {
        cor = corDeBloco(corPrincipal(context, track.artUri) ?: corDaCapaGerada(track))
    }
    val animada by animateColorAsState(cor ?: corDeBloco(corDaCapaGerada(track)), tween(400), label = "cor da capa")
    return animada
}

/** Tela com bloco de cor até o topo: os ícones do sistema ficam escuros enquanto ela está aberta. */
@Composable
fun IconesDoSistemaEscuros() {
    val view = LocalView.current
    val escuro = LocalBlocos.current.escuro
    DisposableEffect(view, escuro) {
        val barras = (view.context as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        barras?.isAppearanceLightStatusBars = true
        onDispose { barras?.isAppearanceLightStatusBars = !escuro }
    }
}
