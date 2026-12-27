package com.juscelino.sonivell.ui.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.juscelino.sonivell.CollectionSort
import com.juscelino.sonivell.CollectionSortPref
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.CapaComNome
import com.juscelino.sonivell.ui.components.IconesDoSistemaEscuros
import com.juscelino.sonivell.ui.components.Lado
import com.juscelino.sonivell.ui.components.SortMenuButton
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.components.TrackRow
import com.juscelino.sonivell.ui.components.corDaCapa
import com.juscelino.sonivell.ui.components.tempoLongo
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import kotlin.math.roundToInt

/** O desenho do cabeçalho de cada coleção. */
sealed interface TipoColecao {
    data object Album : TipoColecao
    data object Artista : TipoColecao

    /** Playlist, gênero ou pasta: três capas lado a lado. */
    data class Capas(val rotulo: String?) : TipoColecao

    /** Coleção sem capa própria (Curtidas, Mais ouvidas…): um ícone grande numa cor fixa. */
    data class Simbolo(val icone: ImageVector, val cor: Color?, val rotulo: String? = null) : TipoColecao
}

data class CollectionActions(
    val onBack: () -> Unit,
    val onPlay: (index: Int) -> Unit,
    val onShuffle: () -> Unit,
    val onTrackMenu: (track: Track, index: Int) -> Unit,
    /** Menu da coleção (ex.: renomear/exportar/excluir playlist); null esconde o botão. */
    val onMore: (() -> Unit)? = null,
    /** Reordenar faixas (só playlists); null desliga o arrasto. */
    val onMove: ((from: Int, to: Int) -> Unit)? = null,
    /** Ordem escolhida; null esconde o botão "Ordenar por". */
    val sort: CollectionSortPref? = null,
    val onSort: (CollectionSort) -> Unit = {},
    val onToggleReversed: () -> Unit = {},
    val onOpenAlbum: (Long) -> Unit = {},
)

/** Uma coleção de músicas. O topo leva a cor da capa até a barra de status; embaixo, as músicas. */
@Composable
fun CollectionScreen(
    title: String,
    tipo: TipoColecao,
    tracks: List<Track>,
    currentId: Long?,
    contentPadding: PaddingValues,
    actions: CollectionActions,
    emptyText: String? = null,
) {
    val c = LocalBlocos.current
    val lista = rememberLazyListState()
    val noTopo by remember { derivedStateOf { lista.firstVisibleItemIndex == 0 } }
    if (noTopo) IconesDoSistemaEscuros()

    var rowPx by remember { mutableIntStateOf(1) }
    var dragging by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val lastIndex by rememberUpdatedState(tracks.lastIndex)
    // Chave estável por faixa (com contador para repetidas): o arrasto não reinicia a cada troca.
    val keyed = remember(tracks) {
        val seen = HashMap<Long, Int>()
        tracks.map { t ->
            val n = (seen[t.id] ?: 0) + 1
            seen[t.id] = n
            "${t.id}#$n" to t
        }
    }
    val largura = Modifier.widthIn(max = Medidas.larguraMaxima)
    val ordem = actions.sort

    Box(Modifier.fillMaxSize().background(c.fundo)) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = lista,
            contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "cabecalho") { Cabecalho(title, tipo, tracks, contentPadding, actions) }

            if (tipo is TipoColecao.Artista) {
                item(key = "albuns-titulo") { TituloSecao(stringResource(R.string.tab_albums), largura.then(Lado).padding(top = 16.dp)) }
                item(key = "albuns") { AlbunsDoArtista(tracks, actions.onOpenAlbum, largura.padding(top = 16.dp)) }
                item(key = "musicas-titulo") { TituloSecao(stringResource(R.string.tab_songs), largura.then(Lado).padding(top = 16.dp)) }
            }
            if (ordem != null && tracks.size > 1) {
                item(key = "ordem") {
                    val arrasta = emptyText != null
                    Row(largura.then(Lado).padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(if (!arrasta) R.string.sort_menu_title else if (ordem.isDefault) R.string.playlist_drag_hint else R.string.sort_drag_hint),
                            Modifier.weight(1f),
                            color = if (arrasta) c.apoio else c.texto,
                            style = if (arrasta) Textos.filtro else Textos.sincronia,
                        )
                        SortMenuButton(CollectionSort.entries, ordem.order, { it.label }, ordem.reversed, actions.onSort, actions.onToggleReversed)
                    }
                }
            }
            if (tracks.isEmpty() && emptyText != null) {
                item(key = "empty") { Text(emptyText, largura.then(Lado).padding(top = 24.dp).fillMaxWidth(), color = c.apoio, style = Textos.corpo) }
            }
            item(key = "folga") { Box(Modifier.height(if (ordem != null && tracks.size > 1) 16.dp else 12.dp)) }
            itemsIndexed(keyed, key = { _, k -> k.first }) { index, (itemKey, track) ->
                val latestIndex by rememberUpdatedState(index)
                val isDragging = dragging == index
                val reorder = actions.onMove
                Box(
                    largura
                        .zIndex(if (isDragging) 1f else 0f)
                        .offset { IntOffset(0, if (isDragging) dragOffset.roundToInt() else 0) }
                        .onSizeChanged { if (it.height > 0) rowPx = it.height }
                        .background(if (isDragging) c.cartao else Color.Transparent),
                ) {
                    val albumArtista = if (tipo is TipoColecao.Album) track.albumArtist ?: tracks.first().artist else null
                    TrackRow(
                        track,
                        onClick = { actions.onPlay(index) },
                        modifier = Lado,
                        highlighted = track.id == currentId,
                        onMore = { actions.onTrackMenu(track, index) },
                        // No álbum, o artista só aparece quando não é o do álbum.
                        apoio = if (albumArtista != null && albumArtista.equals(track.artist, ignoreCase = true)) "" else track.artist,
                        numero = if (tipo is TipoColecao.Album) index + 1 else null,
                        trailing = if (reorder == null) null else {
                            {
                                val dragLabel = stringResource(R.string.cd_drag_reorder, track.title)
                                val moveUpLabel = stringResource(R.string.cd_move_up)
                                val moveDownLabel = stringResource(R.string.cd_move_down)
                                val canMoveUp = index > 0
                                val canMoveDown = index < lastIndex
                                Box(
                                    Modifier
                                        .size(Medidas.toque)
                                        .semantics {
                                            contentDescription = dragLabel
                                            customActions = buildList {
                                                if (canMoveUp) add(CustomAccessibilityAction(moveUpLabel) { reorder(latestIndex, latestIndex - 1); true })
                                                if (canMoveDown) add(CustomAccessibilityAction(moveDownLabel) { reorder(latestIndex, latestIndex + 1); true })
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
                                                    if (dragOffset > step * 0.6f && from < lastIndex) {
                                                        reorder(from, from + 1); dragging = from + 1; dragOffset -= step
                                                    } else if (dragOffset < -step * 0.6f && from > 0) {
                                                        reorder(from, from - 1); dragging = from - 1; dragOffset += step
                                                    }
                                                },
                                                onDragEnd = { dragging = null; dragOffset = 0f },
                                                onDragCancel = { dragging = null; dragOffset = 0f },
                                            )
                                        },
                                    contentAlignment = Alignment.Center,
                                ) { Icon(SonivellTheme.icons.dragHandle, null, Modifier.size(22.dp), tint = c.apoio) }
                            }
                        },
                    )
                }
            }
        }
        // Rolando, a lista não passa por baixo dos ícones do sistema.
        if (!noTopo) Box(Modifier.fillMaxWidth().height(contentPadding.calculateTopPadding()).background(c.fundo))
    }
}

@Composable
private fun Cabecalho(title: String, tipo: TipoColecao, tracks: List<Track>, contentPadding: PaddingValues, actions: CollectionActions) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    val primeira = tracks.firstOrNull()
    val cor = when {
        tipo is TipoColecao.Simbolo -> tipo.cor ?: c.destaque
        primeira != null -> corDaCapa(primeira)
        else -> Bloco.Lilas
    }
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = Medidas.cantoCabecalho, bottomEnd = Medidas.cantoCabecalho)).background(cor),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier.widthIn(max = Medidas.larguraMaxima).fillMaxWidth()
                .padding(start = Medidas.margem, end = Medidas.margem, top = contentPadding.calculateTopPadding() + 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BotaoIcone(icons.back, stringResource(R.string.cd_back), actions.onBack, fundo = Bloco.VeuTinta, tinta = Bloco.Tinta)
                actions.onMore?.let { BotaoIcone(icons.moreHoriz, stringResource(R.string.cd_more_options), it, fundo = Bloco.VeuTinta, tinta = Bloco.Tinta) }
            }
            when (tipo) {
                TipoColecao.Album -> AlbumArt(primeira, Modifier.size(210.dp), corner = Medidas.cantoDestaque, sobreBloco = true)
                TipoColecao.Artista -> AlbumArt(primeira, Modifier.size(150.dp), corner = 75.dp, sobreBloco = true)
                is TipoColecao.Capas -> TresCapas(tracks)
                is TipoColecao.Simbolo -> Icon(tipo.icone, null, Modifier.size(92.dp), tint = Bloco.Tinta)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Titulo(title, if (title.length <= 24) Titulos.colecao else Titulos.bloco, cor = Bloco.Tinta)
                Text(resumo(tipo, tracks), color = Bloco.Tinta, style = Textos.resumo)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Botao(
                    stringResource(R.string.cd_play), { actions.onPlay(0) }, Modifier.weight(1f), TipoBotao.SobreBloco, icons.play,
                    altura = 58.dp, corDoTexto = c.destaque, margem = 10.dp, ativo = tracks.isNotEmpty(),
                )
                Botao(
                    stringResource(R.string.shuffle), actions.onShuffle, Modifier.weight(1f), TipoBotao.DiscretoNoBloco, icons.shuffle,
                    altura = 58.dp, margem = 10.dp, ativo = tracks.isNotEmpty(),
                )
            }
        }
    }
}

/** "Lina Prado · 2021 · 7 músicas · 26 min", com o que cada tipo de coleção tem a dizer. */
@Composable
private fun resumo(tipo: TipoColecao, tracks: List<Track>): String {
    val musicas = pluralStringResource(R.plurals.songs_count, tracks.size, tracks.size)
    val tempo = tempoLongo(tracks.sumOf { it.durationMs })
    val partes = when (tipo) {
        TipoColecao.Album -> listOf(tracks.firstOrNull()?.let { it.albumArtist ?: it.artist }, tracks.firstNotNullOfOrNull { it.year }?.toString(), musicas, tempo)
        TipoColecao.Artista -> {
            val albuns = tracks.distinctBy { it.albumId }.size
            listOf(pluralStringResource(R.plurals.albums_count, albuns, albuns), musicas)
        }
        is TipoColecao.Capas -> listOf(tipo.rotulo, musicas, tempo)
        is TipoColecao.Simbolo -> listOf(tipo.rotulo, musicas, tempo)
    }
    return partes.filterNot { it.isNullOrBlank() }.joinToString(" · ")
}

@Composable
private fun TresCapas(tracks: List<Track>) {
    val capas = remember(tracks) { tracks.distinctBy { it.albumId }.take(3) }
    Row(Modifier.widthIn(max = 308.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        capas.forEachIndexed { i, t -> AlbumArt(t, Modifier.weight(1f, fill = false).size(96.dp), corner = Medidas.cantoCartao, sobreBloco = i == 0) }
        if (capas.isEmpty()) AlbumArt(null, Modifier.size(96.dp), corner = Medidas.cantoCartao, sobreBloco = true)
    }
}

@Composable
private fun AlbunsDoArtista(tracks: List<Track>, onAbrir: (Long) -> Unit, modifier: Modifier) {
    val albuns = remember(tracks) { tracks.groupBy { it.albumId }.values.sortedByDescending { a -> a.firstNotNullOfOrNull { it.year } ?: 0 } }
    LazyRow(modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = Medidas.margem), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(albuns, key = { it.first().albumId }) { a ->
            val musicas = pluralStringResource(R.plurals.songs_count, a.size, a.size)
            val ano = a.firstNotNullOfOrNull { it.year }
            CapaComNome(a.first(), a.first().album, if (ano != null) "$ano · $musicas" else musicas, lado = 144.dp) { onAbrir(a.first().albumId) }
        }
    }
}
