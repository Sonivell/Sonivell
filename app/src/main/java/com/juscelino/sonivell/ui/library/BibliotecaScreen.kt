package com.juscelino.sonivell.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.LibraryState
import com.juscelino.sonivell.LibraryTab
import com.juscelino.sonivell.R
import com.juscelino.sonivell.SortOrder
import com.juscelino.sonivell.data.Artist
import com.juscelino.sonivell.data.Folder
import com.juscelino.sonivell.data.Genre
import com.juscelino.sonivell.data.Playlist
import com.juscelino.sonivell.data.SmartPlaylist
import com.juscelino.sonivell.data.indexLetter
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.ArtistaRedondo
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.BotaoMenu
import com.juscelino.sonivell.ui.components.CapaComNome
import com.juscelino.sonivell.ui.components.CartaoDeLinhas
import com.juscelino.sonivell.ui.components.FastScroller
import com.juscelino.sonivell.ui.components.Filtro
import com.juscelino.sonivell.ui.components.Lado
import com.juscelino.sonivell.ui.components.Ladrilho
import com.juscelino.sonivell.ui.components.LadrilhoIcone
import com.juscelino.sonivell.ui.components.Linha
import com.juscelino.sonivell.ui.components.LinhaQueAbre
import com.juscelino.sonivell.ui.components.ListaCarregando
import com.juscelino.sonivell.ui.components.ListaVazia
import com.juscelino.sonivell.ui.components.TelaLista
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.components.TrackRow
import com.juscelino.sonivell.ui.components.parte
import com.juscelino.sonivell.ui.components.respiro
import com.juscelino.sonivell.ui.components.peca
import com.juscelino.sonivell.ui.sonivell.Ladrilhos
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

/** Filtros da Biblioteca, na ordem da tela. */
object AbaBiblioteca {
    const val TUDO = 0
    const val MUSICAS = 1
    const val ALBUNS = 2
    const val ARTISTAS = 3
    const val GENEROS = 4
    const val PASTAS = 5
}

private val Abas = listOf(LibraryTab.Tudo, LibraryTab.Musicas, LibraryTab.Albuns, LibraryTab.Artistas, LibraryTab.Generos, LibraryTab.Pastas)

/** Coleções que o app monta sozinho e não têm ladrilho. */
private val Automaticas = listOf(
    "ouvidas-recentemente" to R.string.auto_recent_played,
    "menos-ouvidas" to R.string.auto_least,
    "nunca-tocadas" to R.string.auto_never,
    "bem-avaliadas" to R.string.auto_top_rated,
)

/** Sua biblioteca: os filtros no topo e, embaixo, tudo junto ou só o que o filtro pede. */
@Composable
fun BibliotecaScreen(
    state: LibraryState,
    favorites: Set<Long>,
    currentId: Long?,
    playlists: List<Playlist>,
    smartPlaylists: List<SmartPlaylist>,
    contentPadding: PaddingValues,
    actions: LibraryActions,
    tab: Int,
    onTab: (Int) -> Unit,
) {
    val icons = SonivellTheme.icons
    val aba = Abas[tab.coerceIn(Abas.indices)]
    val origem = stringResource(R.string.nav_library)
    val lista = rememberLazyListState()
    val porId = remember(state.allTracks) { state.allTracks.associateBy { it.id } }
    // Letras do índice lateral: uma por linha da lista, só na ordem alfabética.
    val letras = remember(aba, state) {
        if (!state.alphabetical(aba)) emptyList() else when (aba) {
            LibraryTab.Musicas -> when (state.sort) {
                SortOrder.Artista -> state.tracks.map { indexLetter(it.artist) }
                SortOrder.Album -> state.tracks.map { indexLetter(it.album) }
                else -> state.tracks.map { indexLetter(it.title) }
            }
            LibraryTab.Albuns -> state.albums.chunked(2).map { indexLetter(it.first().title) }
            LibraryTab.Artistas -> state.artists.chunked(3).map { indexLetter(it.first().name) }
            else -> emptyList()
        }
    }

    Box(Modifier.fillMaxSize()) {
        TelaLista(contentPadding, estado = lista) {
            parte("titulo", topo = 0.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Titulo(stringResource(R.string.sv_library_title), Titulos.saudacao, Modifier.weight(1f))
                    BotaoIcone(icons.search, stringResource(R.string.cd_search_library), actions.onOpenSearch)
                    BotaoIcone(icons.add, stringResource(R.string.cd_new_playlist), actions.onCreate, fundo = LocalBlocos.current.destaque, tinta = Bloco.Tinta)
                }
            }
            parte("filtros", solta = true) { Filtros(tab, onTab) }
            when {
                state.loading && state.allTracks.isEmpty() -> parte("lendo", topo = 24.dp) { ListaCarregando() }
                state.allTracks.isEmpty() -> parte("vazio") { Aviso(stringResource(R.string.library_empty)) }
                aba == LibraryTab.Tudo -> tudo(state, porId, favorites, playlists, smartPlaylists, actions, onTab)
                aba == LibraryTab.Musicas -> {
                    parte("aleatorio") {
                        Botao(stringResource(R.string.shuffle_all), actions.onShuffleAll, Modifier.fillMaxWidth(), icone = icons.shuffle)
                    }
                    contagem(state, aba, actions) { pluralStringResource(R.plurals.songs_count, state.tracks.size, state.tracks.size) }
                    respiro("musicas")
                    itemsIndexed(state.tracks, key = { _, t -> t.id }) { i, t ->
                        TrackRow(t, { actions.onPlay(state.tracks, i, origem) }, Lado, highlighted = t.id == currentId, onMore = { actions.onTrackMenu(t) })
                    }
                }
                aba == LibraryTab.Albuns -> {
                    contagem(state, aba, actions) { pluralStringResource(R.plurals.albums_count, state.albums.size, state.albums.size) }
                    itemsIndexed(state.albums.chunked(2), key = { _, par -> "al-${par.first().id}" }) { i, par ->
                        Row(Lado.padding(top = if (i == 0) 16.dp else 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            par.forEach { a -> CapaComNome(a.tracks.firstOrNull(), a.title, a.artist, Modifier.weight(1f)) { actions.onOpenAlbum(a.id) } }
                            if (par.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                aba == LibraryTab.Artistas -> {
                    contagem(state, aba, actions) { pluralStringResource(R.plurals.artists_count, state.artists.size, state.artists.size) }
                    items(state.artists.chunked(3), key = { "ar-" + it.first().name }) { tres -> FilaDeArtistas(tres, 18.dp, Lado.padding(top = 18.dp), actions.onOpenArtist) }
                }
                aba == LibraryTab.Generos -> {
                    contagem(state, aba, actions, topo = 12.dp) { pluralStringResource(R.plurals.genres_count, state.genres.size, state.genres.size) }
                    generos(state.genres, actions.onOpenGenre)
                }
                else -> {
                    contagem(state, aba, actions) { pluralStringResource(R.plurals.folders_count, state.folders.size, state.folders.size) }
                    parte("pastas") { Pastas(state.folders, actions.onOpenFolder) }
                }
            }
        }
        FastScroller(
            lista, letras,
            Modifier.align(Alignment.CenterEnd).padding(top = contentPadding.calculateTopPadding() + 150.dp, bottom = contentPadding.calculateBottomPadding() + 16.dp),
        )
    }
}

@Composable
private fun Filtros(atual: Int, onTab: (Int) -> Unit) {
    val fila = rememberLazyListState()
    // O filtro escolhido entra inteiro na tela, mesmo vindo de um "Ver todos".
    LaunchedEffect(atual) {
        val vistos = fila.layoutInfo.visibleItemsInfo
        val inteiro = vistos.any { it.index == atual && it.offset >= 0 && it.offset + it.size <= fila.layoutInfo.viewportEndOffset }
        if (!inteiro) fila.animateScrollToItem((atual - 1).coerceAtLeast(0))
    }
    LazyRow(state = fila, contentPadding = PaddingValues(horizontal = Medidas.margem), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(Abas) { i, aba -> Filtro(stringResource(aba.label), i == atual) { onTab(i) } }
    }
}

/** Quantos são, à esquerda, e a ordem, à direita. */
private fun LazyListScope.contagem(state: LibraryState, aba: LibraryTab, actions: LibraryActions, topo: androidx.compose.ui.unit.Dp = 16.dp, texto: @Composable () -> String) {
    parte("contagem", topo = topo) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(texto(), Modifier.weight(1f), color = LocalBlocos.current.texto, style = Textos.sincronia)
            LibrarySortButton(state, aba, actions)
        }
    }
}

@Composable
private fun VerTodos(onClick: () -> Unit) {
    Box(Modifier.heightIn(min = Medidas.toque).clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.sv_see_all), color = LocalBlocos.current.texto, style = Textos.rotulo.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline))
    }
}

private fun LazyListScope.tudo(
    state: LibraryState,
    porId: Map<Long, com.juscelino.sonivell.data.Track>,
    favorites: Set<Long>,
    playlists: List<Playlist>,
    smartPlaylists: List<SmartPlaylist>,
    actions: LibraryActions,
    onTab: (Int) -> Unit,
) {
    parte("ladrilhos") {
        val icons = SonivellTheme.icons
        val neutro = LocalBlocos.current.neutro
        // Só as que ainda estão na biblioteca, como a lista que abre: música apagada ou de pasta ignorada não conta.
        val quantas = remember(favorites, state.allTracks) { state.allTracks.count { it.id in favorites } }
        val curtidas = pluralStringResource(R.plurals.songs_count, quantas, quantas)
        Ladrilhos(
            listOf<@Composable (Modifier) -> Unit>(
                { m -> Ladrilho(icons.liked, stringResource(R.string.source_liked), curtidas, Bloco.Pessego, { actions.onOpenAuto("curtidas") }, m) },
                { m -> Ladrilho(icons.trendUpFilled, stringResource(R.string.auto_most), stringResource(R.string.sv_most_sub), Bloco.Lilas, { actions.onOpenAuto("mais-ouvidas") }, m) },
                { m -> Ladrilho(icons.add, stringResource(R.string.sv_new), stringResource(R.string.sv_new_days), neutro, { actions.onOpenAuto("recentes") }, m) },
            ),
        )
    }

    parte("playlists-titulo") {
        TituloSecao(stringResource(R.string.lib_your_playlists)) {
            // Com poucas, a ordem não faz falta.
            if (playlists.size + smartPlaylists.size > 5) LibrarySortButton(state, LibraryTab.Playlists, actions)
        }
    }
    if (playlists.isEmpty() && smartPlaylists.isEmpty()) {
        parte("sem-playlists", topo = 8.dp) {
            ListaVazia(stringResource(R.string.playlists_none), stringResource(R.string.playlists_none_hint), stringResource(R.string.new_playlist), actions.onNewPlaylist)
        }
    }
    respiro("playlists")
    items(sortPlaylists(playlists, state.sorts), key = { "pl-${it.id}" }) { p ->
        val faixas = remember(p, state.allTracks) { p.trackIds.mapNotNull(porId::get) }
        Linha(
            p.name, stringResource(R.string.kind_playlist, pluralStringResource(R.plurals.songs_count, faixas.size, faixas.size)),
            { actions.onOpenPlaylist(p.id) }, Lado,
            arte = { AlbumArt(faixas.firstOrNull(), Modifier.size(52.dp), corner = 12.dp) },
        ) { BotaoMenu(stringResource(R.string.cd_track_options, p.name)) { actions.onPlaylistMenu(p) } }
    }
    items(sortSmartPlaylists(smartPlaylists, state.sorts), key = { "sp-${it.id}" }) { p ->
        Linha(
            p.name, stringResource(R.string.kind_smart), { actions.onOpenSmartPlaylist(p.id) }, Lado,
            arte = { LadrilhoIcone(SonivellTheme.icons.smartFilled, Bloco.Lilas, lado = 52.dp) },
        ) { BotaoMenu(stringResource(R.string.cd_track_options, p.name)) { actions.onSmartPlaylistMenu(p) } }
    }

    if (state.artists.isNotEmpty()) {
        parte("artistas-titulo") { TituloSecao(stringResource(R.string.tab_artists)) { VerTodos { onTab(AbaBiblioteca.ARTISTAS) } } }
        // Os três com mais músicas: numa biblioteca grande, os primeiros do alfabeto não dizem nada.
        parte("artistas") {
            val tres = remember(state.artists) { state.artists.sortedByDescending { it.tracks.size }.take(3) }
            FilaDeArtistas(tres, 10.dp, Modifier, actions.onOpenArtist)
        }
    }
    val albuns = state.recentAlbums.ifEmpty { state.albums.take(12) }
    if (albuns.isNotEmpty()) {
        parte("albuns-titulo") { TituloSecao(stringResource(R.string.tab_albums)) { VerTodos { onTab(AbaBiblioteca.ALBUNS) } } }
        parte("albuns", solta = true) {
            LazyRow(contentPadding = PaddingValues(horizontal = Medidas.margem), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(albuns, key = { it.id }) { a -> CapaComNome(a.tracks.firstOrNull(), a.title, a.artist, lado = 144.dp) { actions.onOpenAlbum(a.id) } }
            }
        }
    }
    parte("automaticas-titulo") { TituloSecao(stringResource(R.string.auto_playlists)) }
    parte("automaticas") {
        val icons = SonivellTheme.icons
        CartaoDeLinhas(
            Automaticas.map { (chave, nome) ->
                peca {
                    LinhaQueAbre(stringResource(nome), null, { actions.onOpenAuto(chave) }) {
                        LadrilhoIcone(
                            when (chave) {
                                "ouvidas-recentemente" -> icons.historyFilled
                                "menos-ouvidas" -> icons.trendDown
                                "nunca-tocadas" -> icons.musicNoteFilled
                                else -> icons.starFilled
                            },
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun FilaDeArtistas(artistas: List<Artist>, vao: androidx.compose.ui.unit.Dp, modifier: Modifier, onAbrir: (String) -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(vao)) {
        artistas.forEach { a ->
            ArtistaRedondo(a.tracks.firstOrNull(), a.name, pluralStringResource(R.plurals.songs_count, a.tracks.size, a.tracks.size), Modifier.weight(1f)) { onAbrir(a.name) }
        }
        repeat(3 - artistas.size) { Spacer(Modifier.weight(1f)) }
    }
}

/** O primeiro ocupa a linha toda; os quatro seguintes têm cor; o resto é neutro e mais baixo. */
private fun LazyListScope.generos(generos: List<Genre>, onAbrir: (String) -> Unit) {
    val primeiro = generos.firstOrNull()
    if (primeiro == null) {
        parte("sem-generos") { Aviso(stringResource(R.string.genres_empty)) }
        return
    }
    parte("g-primeiro", topo = 12.dp) {
        BlocoGenero(primeiro, LocalBlocos.current.destaque, 150.dp, Modifier.fillMaxWidth()) { onAbrir(primeiro.name) }
    }
    itemsIndexed(generos.drop(1).chunked(2), key = { _, par -> "g-" + par.first().name }) { i, par ->
        Column(Lado.padding(top = if (i == 0 || i == 2) 12.dp else 10.dp)) { ParDeGeneros(par, i * 2, listOf(130.dp, 104.dp), onAbrir) }
    }
}

/** A pasta com mais músicas fica na cor de destaque. */
@Composable
private fun Pastas(pastas: List<Folder>, onAbrir: (String) -> Unit) {
    val icons = SonivellTheme.icons
    val destaque = LocalBlocos.current.destaque
    val maior = pastas.maxByOrNull { it.tracks.size }
    CartaoDeLinhas(
        pastas.map { p ->
            peca {
                LinhaQueAbre(p.name, pluralStringResource(R.plurals.songs_count, p.tracks.size, p.tracks.size), { onAbrir(p.path) }) {
                    LadrilhoIcone(icons.folderFilled, if (p === maior && pastas.size > 1) destaque else null)
                }
            }
        },
    )
}
