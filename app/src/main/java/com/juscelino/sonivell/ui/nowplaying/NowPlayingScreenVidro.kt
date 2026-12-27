package com.juscelino.sonivell.ui.nowplaying

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.playback.PlayerState
import com.juscelino.sonivell.R
import com.juscelino.sonivell.playback.RepeatMode
import com.juscelino.sonivell.ShuffleMode
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.data.formatDuration
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.BotaoPlay
import com.juscelino.sonivell.ui.components.IconesDoSistemaEscuros
import com.juscelino.sonivell.ui.components.Interruptor
import com.juscelino.sonivell.ui.components.OndaProgresso
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.corDaCapa
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import kotlin.math.max

/**
 * O player, igual nos cinco estilos: a tela inteira na cor da capa, com tudo em tinta por cima.
 * Em tela baixa a capa encolhe antes de qualquer outra coisa; deitado, ela vai para a esquerda.
 */
@Composable
fun NowPlayingScreenVidro(
    track: Track,
    state: PlayerState,
    shuffleMode: ShuffleMode,
    smartAvailable: Boolean,
    isFavorite: Boolean,
    sourceLabel: String,
    actions: NowPlayingActions,
    spatialLabel: String? = null,
    visualizer: Boolean = false,
) {
    IconesDoSistemaEscuros()
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(corDaCapa(track))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = Medidas.margem, end = Medidas.margem, top = 6.dp, bottom = 8.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        val altura = maxHeight
        val topo = @Composable { Topo(sourceLabel, actions) }
        val capa = @Composable { m: Modifier -> Capa(track, state.isPlaying && visualizer, visualizer, m) }
        val controles = @Composable { largura: Dp, emScroll: Boolean ->
            Controles(track, state, shuffleMode, smartAvailable, isFavorite, spatialLabel, actions, estreito = largura < 300.dp, emScroll = emScroll)
        }
        if (maxWidth > maxHeight) {
            val lado = minOf(altura, maxWidth * 0.45f)
            val resto = maxWidth - lado - 24.dp
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                capa(Modifier.size(lado))
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                ) {
                    topo()
                    controles(minOf(resto, 299.dp), true) // deitado, o play menor deixa mais controles à vista
                }
            }
        } else {
            Empilhado(
                Modifier.widthIn(max = Medidas.larguraMaxima).fillMaxWidth().verticalScroll(rememberScrollState()),
                alturaDaTela = altura,
                topo = topo,
                capa = { capa(Modifier.fillMaxSize()) },
                controles = { controles(maxWidth, false) },
            )
        }
    }
}

/**
 * Topo, capa e controles, um embaixo do outro. Mede os controles primeiro e deixa para a capa o que
 * sobra, entre [Medidas.capaMinima] e a largura toda. O que ainda sobrar vai para antes do rodapé.
 */
@Composable
private fun Empilhado(
    modifier: Modifier,
    alturaDaTela: Dp,
    topo: @Composable () -> Unit,
    capa: @Composable () -> Unit,
    controles: @Composable () -> Unit,
) {
    Layout(
        content = {
            Box { topo() }
            Box { capa() }
            Box(propagateMinConstraints = true) { controles() }
        },
        modifier = modifier,
    ) { (mTopo, mCapa, mControles), limites ->
        val largura = limites.maxWidth
        val vao = 18.dp.roundToPx()
        val tela = alturaDaTela.roundToPx()
        val pTopo = mTopo.measure(Constraints(minWidth = largura, maxWidth = largura))
        val minimo = mControles.maxIntrinsicHeight(largura)
        val livre = tela - pTopo.height - minimo - 2 * vao
        val lado = livre.coerceIn(minOf(Medidas.capaMinima.roundToPx(), largura), largura)
        val pCapa = mCapa.measure(Constraints.fixed(lado, lado))
        val pControles = mControles.measure(Constraints.fixed(largura, max(minimo, tela - pTopo.height - lado - 2 * vao)))
        layout(largura, pTopo.height + lado + pControles.height + 2 * vao) {
            pTopo.placeRelative(0, 0)
            pCapa.placeRelative((largura - lado) / 2, pTopo.height + vao)
            pControles.placeRelative(0, pTopo.height + lado + 2 * vao)
        }
    }
}

@Composable
private fun Topo(origem: String, actions: NowPlayingActions) {
    val icons = SonivellTheme.icons
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        BotaoIcone(icons.collapse, stringResource(R.string.cd_close_player), actions.onClose, fundo = Bloco.VeuTinta, tinta = Bloco.Tinta)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.playing_from), color = Bloco.Tinta, style = Textos.duracao, maxLines = 1)
            Text(origem, color = Bloco.Tinta, style = Textos.origem, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        BotaoIcone(icons.moreHoriz, stringResource(R.string.cd_more_options), actions.onMore, fundo = Bloco.VeuTinta, tinta = Bloco.Tinta)
    }
}

@Composable
private fun Capa(track: Track, mexendo: Boolean, barras: Boolean, modifier: Modifier) {
    Box(modifier.aspectRatio(1f)) {
        AlbumArt(track, Modifier.fillMaxSize(), corner = Medidas.cantoCapa, sobreBloco = true)
        // Visualizador (opção dos Ajustes): barras em cima da capa.
        if (barras) {
            AudioBars(
                playing = mexendo,
                color = LocalBlocos.current.destaque,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.32f).padding(horizontal = 24.dp, vertical = 20.dp),
            )
        }
    }
}

@Composable
private fun Controles(
    track: Track,
    state: PlayerState,
    shuffleMode: ShuffleMode,
    smartAvailable: Boolean,
    isFavorite: Boolean,
    spatialLabel: String?,
    actions: NowPlayingActions,
    estreito: Boolean,
    emScroll: Boolean = false,
) {
    val icons = SonivellTheme.icons
    val duracao = state.durationMs.takeIf { it > 0 } ?: track.durationMs
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Titulo(track.title, Titulos.telaInterna, cor = Bloco.Tinta, maxLinhas = 2)
                Text(track.artist, color = Bloco.Tinta, style = Textos.destaque, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            BotaoIcone(
                if (isFavorite) icons.liked else icons.like,
                stringResource(if (isFavorite) R.string.cd_unlike else R.string.cd_like),
                actions.onFavorite,
                icon = 30.dp, fundo = Color.Transparent, tinta = Bloco.Tinta,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OndaProgresso(state.positionMs, duracao, actions.onSeek, stringResource(R.string.cd_seek))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(formatDuration(state.positionMs), color = Bloco.Tinta, style = Textos.tempo, maxLines = 1)
                Text(
                    listOfNotNull(track.formatLabel, spatialLabel).joinToString(" · "),
                    Modifier.weight(1f), color = Bloco.Tinta, style = Textos.duracao, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(remainingLabel(state.positionMs, duracao), color = Bloco.Tinta, style = Textos.tempo, maxLines = 1)
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Modo(icons.shuffle, stringResource(R.string.mode_shuffle), shuffleMode == ShuffleMode.ON) {
                actions.onSetShuffle(if (shuffleMode == ShuffleMode.ON) ShuffleMode.OFF else ShuffleMode.ON)
            }
            BotaoIcone(icons.skipPrevious, stringResource(R.string.cd_previous), actions.onPrevious, lado = 56.dp, icon = 32.dp, fundo = Color.Transparent, tinta = Bloco.Tinta)
            BotaoPlay(
                if (state.isPlaying) icons.pause else icons.play,
                stringResource(if (state.isPlaying) R.string.cd_pause else R.string.cd_play),
                actions.onTogglePlay,
                lado = if (estreito) 68.dp else 84.dp,
            )
            BotaoIcone(icons.skipNext, stringResource(R.string.cd_next), actions.onNext, lado = 56.dp, icon = 32.dp, fundo = Color.Transparent, tinta = Bloco.Tinta)
            Modo(
                if (state.repeat == RepeatMode.ONE) icons.repeatOne else icons.repeat,
                stringResource(if (state.repeat == RepeatMode.ONE) R.string.mode_repeat_one else R.string.mode_repeat),
                state.repeat != RepeatMode.OFF,
                actions.onRepeat,
            )
        }

        if (smartAvailable) {
            BlocoSmart(shuffleMode == ShuffleMode.SMART) { on -> actions.onSetShuffle(if (on) ShuffleMode.SMART else ShuffleMode.OFF) }
        }

        Box(if (emScroll) Modifier.fillMaxWidth() else Modifier.weight(1f), contentAlignment = Alignment.BottomCenter) { Rodape(actions) }
    }
}

/** Aleatório e repetir: ligado em tinta com um ponto embaixo; desligado, a 45%. */
@Composable
private fun Modo(icone: ImageVector, nome: String, ligado: Boolean, onMudar: () -> Unit) {
    Box(
        Modifier
            .size(Medidas.toque)
            .clip(CircleShape)
            .toggleable(ligado, role = Role.Switch, onValueChange = { onMudar() })
            .semantics { contentDescription = nome },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icone, null, Modifier.size(24.dp), tint = if (ligado) Bloco.Tinta else Bloco.Tinta.copy(alpha = 0.45f))
        if (ligado) Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp).size(5.dp).clip(CircleShape).background(Bloco.Tinta))
    }
}

@Composable
private fun BlocoSmart(ligado: Boolean, onMudar: (Boolean) -> Unit) {
    val nome = stringResource(R.string.np_smart)
    val apoio = stringResource(R.string.np_queue_by_sound)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Medidas.cantoCartao)).background(Bloco.Tinta).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(SonivellTheme.icons.smartFilled, null, Modifier.size(24.dp), tint = LocalBlocos.current.destaque)
        Column(Modifier.weight(1f)) {
            Text(nome, color = Color.White, style = Textos.ladrilho, maxLines = 1)
            Text(apoio, color = Bloco.TintaApoio, style = Textos.apoio, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Interruptor(ligado, onMudar, Modifier.semantics { contentDescription = "$nome, $apoio" })
    }
}

@Composable
private fun Rodape(actions: NowPlayingActions) {
    val icons = SonivellTheme.icons
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth()) {
        ItemDoRodape(icons.device, stringResource(R.string.this_phone), Modifier.weight(1f)) { openOutputSwitcher(context) }
        ItemDoRodape(icons.quotes, stringResource(R.string.lyrics_label), Modifier.weight(1f), actions.onLyrics)
        ItemDoRodape(icons.queue, stringResource(R.string.np_queue), Modifier.weight(1f), actions.onQueue)
    }
}

@Composable
private fun ItemDoRodape(icone: ImageVector, nome: String, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(Medidas.cantoChip))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icone, null, Modifier.size(20.dp), tint = Bloco.Tinta)
        Text(nome, Modifier.weight(1f, fill = false), color = Bloco.Tinta, style = Textos.tempo, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
