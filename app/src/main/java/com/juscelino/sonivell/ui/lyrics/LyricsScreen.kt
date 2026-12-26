package com.juscelino.sonivell.ui.lyrics

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Lyrics
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.BotaoPlay
import com.juscelino.sonivell.ui.components.IconesDoSistemaEscuros
import com.juscelino.sonivell.ui.components.OndaProgresso
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.corDaCapa
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import com.juscelino.sonivell.ui.theme.tomApagado
import java.util.Locale

/** Estado da letra da faixa atual. */
sealed interface LyricsState {
    data object Loading : LyricsState
    data object None : LyricsState
    data class Loaded(val lyrics: Lyrics) : LyricsState
}

data class LyricsActions(
    val onClose: () -> Unit,
    val onTogglePlay: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onSeek: (Long) -> Unit,
    /** Muda o ajuste de sincronia em [deltaMs]. */
    val onOffset: (deltaMs: Long) -> Unit,
    val onPickFolder: () -> Unit,
)

/** A letra na cor da capa, com o verso da vez maior. Sem letra, a tela fica escura e aponta a pasta de .lrc. */
@Composable
fun LyricsScreen(
    track: Track,
    state: LyricsState,
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    offsetMs: Long,
    hasFolder: Boolean,
    actions: LyricsActions,
) {
    if (state == LyricsState.None) {
        SemLetra(track, hasFolder, actions)
        return
    }
    IconesDoSistemaEscuros()
    val fundo = corDaCapa(track)
    val apagado = remember(fundo) { tomApagado(fundo) }
    val letra = (state as? LyricsState.Loaded)?.lyrics
    val topo = @Composable {
        Topo(track, Bloco.Tinta, Bloco.Tinta, Bloco.VeuTinta, actions.onClose) {
            BotaoIcone(SonivellTheme.icons.folderOpen, stringResource(R.string.lyrics_pick_folder), actions.onPickFolder, fundo = Bloco.VeuTinta, tinta = Bloco.Tinta)
        }
    }
    val versos = @Composable { m: Modifier ->
        when {
            letra == null -> Box(m.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Bloco.Tinta) }
            letra.synced -> SyncedLyrics(letra, positionMs - offsetMs, apagado, m) { lineTime ->
                actions.onSeek((lineTime + offsetMs).coerceAtLeast(0))
            }
            else -> PlainLyrics(letra, m)
        }
    }
    val controles = @Composable {
        if (letra?.synced == true) OffsetBar(offsetMs, actions.onOffset)
        OndaProgresso(positionMs, durationMs, actions.onSeek, stringResource(R.string.cd_seek), altura = 44.dp, traco = 9.dp)
        Controles(isPlaying, actions)
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(fundo).safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        val folga = Modifier.fillMaxSize().padding(start = Medidas.margem, end = Medidas.margem, top = 6.dp, bottom = 16.dp)
        if (maxWidth > maxHeight) {
            // Deitado: a letra fica com a altura toda, e o resto vai para o lado.
            Row(folga, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                versos(Modifier.weight(1.2f).fillMaxHeight())
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                ) {
                    topo()
                    controles()
                }
            }
        } else {
            Column(Modifier.widthIn(max = Medidas.larguraMaxima).then(folga), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                topo()
                versos(Modifier.weight(1f))
                controles()
            }
        }
    }
}

@Composable
private fun Topo(track: Track, nome: Color, artista: Color, botao: Color, onClose: () -> Unit, fim: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        BotaoIcone(SonivellTheme.icons.collapse, stringResource(R.string.cd_close_lyrics), onClose, fundo = botao, tinta = artista)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(track.title, color = nome, style = Textos.origem, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = artista, style = Textos.artista, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        fim()
    }
}

@Composable
private fun Controles(isPlaying: Boolean, actions: LyricsActions) {
    val icons = SonivellTheme.icons
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
        BotaoIcone(icons.skipPrevious, stringResource(R.string.cd_previous), actions.onPrevious, lado = 56.dp, icon = 30.dp, fundo = Color.Transparent, tinta = Bloco.Tinta)
        BotaoPlay(
            if (isPlaying) icons.pause else icons.play,
            stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
            actions.onTogglePlay,
            lado = 72.dp,
        )
        BotaoIcone(icons.skipNext, stringResource(R.string.cd_next), actions.onNext, lado = 56.dp, icon = 30.dp, fundo = Color.Transparent, tinta = Bloco.Tinta)
    }
}

@Composable
private fun SyncedLyrics(lyrics: Lyrics, positionMs: Long, apagado: Color, modifier: Modifier, onLine: (Long) -> Unit) {
    val list = rememberLazyListState()
    val current = lyrics.lineAt(positionMs)
    val tocarDaqui = stringResource(R.string.lyrics_play_from_here)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val meio = maxHeight * 0.38f
        val meioPx = with(LocalDensity.current) { meio.roundToPx() }
        // O verso da vez para um pouco acima do meio. A folga de cima já põe o primeiro nesse ponto.
        LaunchedEffect(current, meioPx) {
            if (current >= 0) list.animateScrollToItem(current)
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            state = list,
            contentPadding = PaddingValues(top = meio, bottom = maxHeight - meio),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            itemsIndexed(lyrics.lines) { index, line ->
                val active = index == current
                val color by animateColorAsState(if (active) Bloco.Tinta else apagado, label = "verso")
                Text(
                    line.text.ifBlank { "♪" },
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClickLabel = tocarDaqui) { onLine(line.timeMs) }
                        .padding(vertical = 6.dp),
                    color = color,
                    style = if (active) Titulos.verso else Titulos.versoApagado,
                )
            }
        }
    }
}

@Composable
private fun PlainLyrics(lyrics: Lyrics, modifier: Modifier) {
    LazyColumn(modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 16.dp)) {
        itemsIndexed(lyrics.lines) { _, line ->
            Text(line.text, Modifier.padding(vertical = 3.dp), color = Bloco.Tinta, style = Titulos.cartao)
        }
        item {
            Text(stringResource(R.string.lyrics_unsynced_note), Modifier.padding(top = 24.dp), color = Bloco.Tinta, style = Textos.explicacao)
        }
    }
}

/** Ajuste manual: letra adiantada ou atrasada em passos de meio segundo. Tocar no valor zera. */
@Composable
private fun OffsetBar(offsetMs: Long, onOffset: (Long) -> Unit) {
    val antes = stringResource(R.string.lyrics_earlier)
    val depois = stringResource(R.string.lyrics_later)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.lyrics_sync), Modifier.weight(1f), color = Bloco.Tinta, style = Textos.sincronia, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Botao("−", { onOffset(-500) }, Modifier.semantics { contentDescription = antes }, TipoBotao.DiscretoNoBloco, altura = Medidas.toque)
        Box(
            Modifier
                .heightIn(min = Medidas.toque)
                .clip(RoundedCornerShape(Medidas.cantoChip))
                .clickable(enabled = offsetMs != 0L) { onOffset(-offsetMs) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (offsetMs == 0L) stringResource(R.string.lyrics_sync_none) else String.format(Locale.getDefault(), "%+.1f s", offsetMs / 1000f),
                color = Bloco.Tinta, style = Textos.sincronia, maxLines = 1,
            )
        }
        Botao("+", { onOffset(500) }, Modifier.semantics { contentDescription = depois }, TipoBotao.DiscretoNoBloco, altura = Medidas.toque)
    }
}

/** Explica por que não há letra e leva para a pasta de .lrc. Escura nos dois modos, como no mockup. */
@Composable
private fun SemLetra(track: Track, hasFolder: Boolean, actions: LyricsActions) {
    IconesDoSistemaEscuros(false)
    val destaque = LocalBlocos.current.destaque
    val icons = SonivellTheme.icons
    Box(Modifier.fillMaxSize().background(Bloco.Grafite).safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = Medidas.larguraMaxima).fillMaxSize().padding(start = Medidas.margem, end = Medidas.margem, top = 6.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Topo(track, destaque, Color.White, Bloco.GrafiteAlto, actions.onClose) { Spacer(Modifier.size(Medidas.toque)) }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
            ) {
                Icon(icons.lyricsFilled, null, Modifier.size(84.dp), tint = destaque)
                Titulo(stringResource(R.string.lyrics_none), Titulos.aviso, cor = Color.White, maxLinhas = 4)
                Text(
                    stringResource(if (hasFolder) R.string.lyrics_none_hint_folder else R.string.lyrics_none_hint),
                    color = Bloco.GrafiteApoio, style = Textos.aviso,
                )
            }
            Botao(stringResource(R.string.lyrics_pick_folder), actions.onPickFolder, Modifier.fillMaxWidth(), icone = icons.folderOpenFilled, altura = 60.dp)
        }
    }
}
