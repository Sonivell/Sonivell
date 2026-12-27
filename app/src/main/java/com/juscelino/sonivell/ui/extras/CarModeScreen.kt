package com.juscelino.sonivell.ui.extras

import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.IconesDoSistemaEscuros
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

/**
 * Modo carro: a tela inteira no destaque e botões enormes, para usar de relance. O de pausar ocupa todo o
 * espaço que sobra, e a tela fica acesa enquanto ele está aberto.
 */
@Composable
fun CarModeScreen(
    track: Track?,
    isPlaying: Boolean,
    liked: Boolean,
    onPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onLike: () -> Unit,
    onMixNow: () -> Unit,
    onExit: () -> Unit,
) {
    val icons = SonivellTheme.icons
    val destaque = LocalBlocos.current.destaque
    val activity = LocalActivity.current
    IconesDoSistemaEscuros()
    DisposableEffect(activity) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
    val topo = @Composable {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.car_mode), Modifier.weight(1f), color = Bloco.Tinta, style = Textos.destaque)
            Botao(stringResource(R.string.car_mode_exit), onExit, tipo = TipoBotao.DiscretoNoBloco, altura = 52.dp)
        }
    }
    val faixa = @Composable { capa: Dp ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
            AlbumArt(track, Modifier.size(capa), corner = Medidas.cantoDestaque)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Titulo(track?.title ?: stringResource(R.string.app_name), Titulos.resultado, cor = Bloco.Tinta, maxLinhas = 2)
                Text(track?.artist.orEmpty(), color = Bloco.Tinta, style = Textos.artistaGrande, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    val tocar = @Composable { m: Modifier ->
        Grande(
            if (isPlaying) icons.pause else icons.play, stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
            Bloco.Tinta, destaque, 150.dp, 64.dp, m, onTogglePlay,
        )
    }
    val pular = @Composable { altura: Dp ->
        Row(Modifier.height(altura), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Grande(icons.skipPrevious, stringResource(R.string.cd_previous), Bloco.VeuTinta, Bloco.Tinta, 68.dp, 44.dp, Modifier.weight(1f).fillMaxHeight(), onPrevious)
            Grande(icons.skipNext, stringResource(R.string.cd_next), Bloco.VeuTinta, Bloco.Tinta, 68.dp, 44.dp, Modifier.weight(1f).fillMaxHeight(), onNext)
        }
    }
    val extras = @Composable { altura: Dp ->
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Medio(if (liked) icons.liked else icons.like, stringResource(if (liked) R.string.car_liked else R.string.cd_like), altura, Modifier.weight(1f), onLike)
            Medio(icons.smartFilled, stringResource(R.string.shortcut_mix_now), altura, Modifier.weight(1f), onMixNow)
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(destaque).safeDrawingPadding().padding(PaddingValues(start = Medidas.margem, end = Medidas.margem, top = 16.dp, bottom = 16.dp))) {
        if (maxWidth > maxHeight) {
            // Deitado, como costuma ficar no suporte: pausar à esquerda e o resto à direita (rola em telas baixas).
            val baixa = maxHeight < 400.dp
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                tocar(Modifier.weight(1f).fillMaxHeight())
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(if (baixa) 8.dp else 12.dp, Alignment.CenterVertically),
                ) {
                    topo()
                    faixa(if (baixa) 64.dp else 88.dp)
                    pular(if (baixa) 68.dp else 84.dp)
                    extras(if (baixa) 52.dp else 60.dp)
                }
            }
        } else {
            val baixa = maxHeight < 700.dp
            Column(verticalArrangement = Arrangement.spacedBy(if (baixa) 12.dp else 16.dp)) {
                topo()
                faixa(if (baixa || LocalDensity.current.fontScale > 1.3f) 88.dp else 120.dp)
                tocar(Modifier.weight(1f).fillMaxWidth())
                pular(if (baixa) 96.dp else 136.dp)
                extras(if (baixa) 64.dp else 84.dp)
            }
        }
    }
}

@Composable
private fun Grande(icone: ImageVector, nome: String, fundo: Color, tinta: Color, lado: Dp, canto: Dp, modifier: Modifier, onClick: () -> Unit) {
    BoxWithConstraints(
        modifier.clip(RoundedCornerShape(canto)).background(fundo).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = nome },
        contentAlignment = Alignment.Center,
    ) { Icon(icone, null, Modifier.size(minOf(lado, maxHeight * 0.7f, maxWidth * 0.7f)), tint = tinta) }
}

@Composable
private fun Medio(icone: ImageVector, nome: String, altura: Dp, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(altura).clip(RoundedCornerShape(Medidas.cantoDestaque)).background(Bloco.VeuTinta).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Com a letra grande o nome vale mais que o desenho.
        val grande = LocalDensity.current.fontScale > 1.3f
        if (!grande) Icon(icone, null, Modifier.size(20.dp), tint = Bloco.Tinta)
        Text(nome, color = Bloco.Tinta, style = if (grande) Textos.nome else Textos.nomeDaFila, maxLines = if (grande) 2 else 1, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}
