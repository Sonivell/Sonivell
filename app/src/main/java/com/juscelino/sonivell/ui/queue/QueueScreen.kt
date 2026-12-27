package com.juscelino.sonivell.ui.queue

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.BotaoPlay
import com.juscelino.sonivell.ui.components.Etiqueta
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.components.corDaCapa
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import kotlin.math.roundToInt

data class QueueActions(
    val onClose: () -> Unit,
    val onTogglePlay: () -> Unit,
    val onClear: () -> Unit,
    val onPlayAt: (Int) -> Unit,
    val onMove: (from: Int, to: Int) -> Unit,
    val onShuffle: () -> Unit,
    val onSavePlaylist: () -> Unit,
    /** Menu de uma faixa da fila (remover, tocar a seguir…): índice real na fila. */
    val onItemMenu: (track: Track, queueIndex: Int) -> Unit = { _, _ -> },
)

/** A fila: a música atual num bloco da cor da capa e as próximas para arrastar. [upNext] traz o índice real. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QueueScreen(
    current: Track?,
    upNext: List<IndexedValue<Track>>,
    shuffle: Boolean,
    smart: Boolean,
    isPlaying: Boolean,
    actions: QueueActions,
) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    var rowPx by remember { mutableIntStateOf(1) }
    var dragging by remember { mutableStateOf<Int?>(null) } // índice real na fila
    var dragOffset by remember { mutableFloatStateOf(0f) }

    // Chave estável por faixa (com contador para repetidas), para o arrasto não reiniciar a cada troca.
    val keyed = remember(upNext) {
        val seen = HashMap<Long, Int>()
        upNext.map { iv ->
            val n = (seen[iv.value.id] ?: 0) + 1
            seen[iv.value.id] = n
            "${iv.value.id}#$n" to iv
        }
    }
    val first by rememberUpdatedState(upNext.firstOrNull()?.index ?: 0)
    val last by rememberUpdatedState(upNext.lastOrNull()?.index ?: 0)

    Box(Modifier.fillMaxSize().background(c.fundo).safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = Medidas.larguraMaxima).fillMaxSize().padding(horizontal = Medidas.margem)) {
            Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BotaoIcone(icons.collapse, stringResource(R.string.cd_back_to_player), actions.onClose)
                if (upNext.isNotEmpty()) Botao(stringResource(R.string.queue_clear), actions.onClear, tipo = TipoBotao.Neutro, altura = Medidas.toque)
            }
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                item(key = "topo") {
                    Column(Modifier.padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Titulo(stringResource(R.string.queue_title), Titulos.colecao)
                            val minutos = (upNext.sumOf { it.value.durationMs } / 60_000).toInt()
                            Text(
                                stringResource(R.string.queue_summary, pluralStringResource(R.plurals.queue_tracks, upNext.size, upNext.size), minutos),
                                color = c.apoio, style = Textos.corpo,
                            )
                        }
                        if (current != null) TocandoAgora(current, isPlaying, actions.onTogglePlay)
                        TituloSecao(stringResource(R.string.up_next)) { if (smart) Etiqueta(stringResource(R.string.np_smart)) }
                        if (upNext.isEmpty()) Text(stringResource(R.string.queue_empty), color = c.apoio, style = Textos.corpo)
                    }
                }
                items(keyed, key = { it.first }) { (itemKey, iv) ->
                    val (queueIndex, track) = iv
                    val latestIndex by rememberUpdatedState(queueIndex)
                    val isDragging = dragging == queueIndex
                    val dragLabel = stringResource(R.string.cd_drag_reorder, track.title)
                    val moveUpLabel = stringResource(R.string.cd_move_up)
                    val moveDownLabel = stringResource(R.string.cd_move_down)
                    val canMoveUp = queueIndex > first
                    val canMoveDown = queueIndex < last
                    Row(
                        Modifier
                            .zIndex(if (isDragging) 1f else 0f)
                            .offset { IntOffset(0, if (isDragging) dragOffset.roundToInt() else 0) }
                            .fillMaxWidth()
                            .onSizeChanged { if (it.height > 0) rowPx = it.height }
                            .clip(RoundedCornerShape(Medidas.cantoChip))
                            .background(if (isDragging) c.cartao else c.fundo)
                            .combinedClickable(
                                onClick = { actions.onPlayAt(queueIndex) },
                                onLongClick = { actions.onItemMenu(track, queueIndex) },
                            )
                            .padding(vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AlbumArt(track, Modifier.size(52.dp), corner = Medidas.cantoChip)
                        Column(Modifier.weight(1f).padding(start = 5.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(track.title, color = c.texto, style = Textos.nome, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, color = c.apoio, style = Textos.apoio, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Box(
                            Modifier
                                .size(Medidas.toque)
                                .semantics {
                                    contentDescription = dragLabel
                                    customActions = buildList {
                                        if (canMoveUp) add(CustomAccessibilityAction(moveUpLabel) { actions.onMove(latestIndex, latestIndex - 1); true })
                                        if (canMoveDown) add(CustomAccessibilityAction(moveDownLabel) { actions.onMove(latestIndex, latestIndex + 1); true })
                                    }
                                }
                                .pointerInput(itemKey) {
                                    detectVerticalDragGestures(
                                        onDragStart = { dragging = latestIndex; dragOffset = 0f },
                                        onVerticalDrag = { change, amount ->
                                            change.consume()
                                            dragOffset += amount
                                            val from = dragging ?: return@detectVerticalDragGestures
                                            val step = rowPx.coerceAtLeast(1)
                                            if (dragOffset > step * 0.6f && from < last) {
                                                actions.onMove(from, from + 1)
                                                dragging = from + 1
                                                dragOffset -= step
                                            } else if (dragOffset < -step * 0.6f && from > first) {
                                                actions.onMove(from, from - 1)
                                                dragging = from - 1
                                                dragOffset += step
                                            }
                                        },
                                        onDragEnd = { dragging = null; dragOffset = 0f },
                                        onDragCancel = { dragging = null; dragOffset = 0f },
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) { Icon(icons.dragHandle, null, Modifier.size(22.dp), tint = c.apoio) }
                    }
                }
            }
            val embaralhar = @Composable { m: Modifier ->
                Botao(stringResource(R.string.shuffle), actions.onShuffle, m, if (shuffle) TipoBotao.Principal else TipoBotao.Neutro, icons.shuffle)
            }
            val salvar = @Composable { m: Modifier -> Botao(stringResource(R.string.save_playlist), actions.onSavePlaylist, m, TipoBotao.Neutro, icons.add) }
            // Com a letra do Android grande, os dois não cabem lado a lado.
            if (LocalDensity.current.fontScale > 1.15f) {
                Column(Modifier.padding(top = 12.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
                    embaralhar(Modifier.fillMaxWidth())
                    salvar(Modifier.fillMaxWidth())
                }
            } else {
                Row(Modifier.padding(top = 12.dp, bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
                    embaralhar(Modifier.weight(1f))
                    salvar(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TocandoAgora(track: Track, isPlaying: Boolean, onTogglePlay: () -> Unit) {
    val icons = SonivellTheme.icons
    BlocoCor(corDaCapa(track)) {
        Text(stringResource(R.string.now_playing), color = Bloco.Tinta, style = Textos.tempo)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            // Com letra grande, o nome da música precisa mais do espaço do que a capa.
            if (LocalDensity.current.fontScale <= 1.3f) AlbumArt(track, Modifier.size(64.dp), corner = 18.dp, sobreBloco = true)
            Column(Modifier.weight(1f)) {
                Text(track.title, color = Bloco.Tinta, style = Textos.nomeDaFila, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(track.artist, color = Bloco.Tinta, style = Textos.sobreBloco, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            BotaoPlay(
                if (isPlaying) icons.pause else icons.play,
                stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                onTogglePlay,
                lado = 52.dp,
            )
        }
    }
}
