package com.juscelino.sonivell.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.LibraryState
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Genre
import com.juscelino.sonivell.data.LyricHit
import com.juscelino.sonivell.data.Playlist
import com.juscelino.sonivell.data.Ranked
import com.juscelino.sonivell.data.Search
import com.juscelino.sonivell.data.SmartPlaylists
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.data.isGenericGenre
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.BotaoPlay
import com.juscelino.sonivell.ui.components.CampoBusca
import com.juscelino.sonivell.ui.components.Cartao
import com.juscelino.sonivell.ui.components.Etiqueta
import com.juscelino.sonivell.ui.components.Lado
import com.juscelino.sonivell.ui.components.LadrilhoIcone
import com.juscelino.sonivell.ui.components.Linha
import com.juscelino.sonivell.ui.components.LinhaQueAbre
import com.juscelino.sonivell.ui.components.ListaCarregando
import com.juscelino.sonivell.ui.components.TelaLista
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.components.TrackRow
import com.juscelino.sonivell.ui.components.corDaCapa
import com.juscelino.sonivell.ui.components.parte
import com.juscelino.sonivell.ui.components.respiro
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import java.util.concurrent.TimeUnit

/** Quantos gêneros aparecem no Explorar antes do "Ver todos" (fora o do bloco grande). */
private const val GENEROS_NO_EXPLORAR = 4

/** Quantas músicas a busca mostra antes do "Mostrar as N". */
private const val MUSICAS_NA_BUSCA = 4

/**
 * Explorar. Com a busca vazia: buscas recentes, o gênero do mês, os outros gêneros, as décadas e as tags
 * para arrumar. Digitando, vira o resultado: o melhor num bloco e o resto em listas.
 */
@Composable
fun ExplorarScreen(
    state: LibraryState,
    currentId: Long?,
    contentPadding: PaddingValues,
    actions: LibraryActions,
    playlists: List<Playlist>,
    semanticResults: List<Track>,
    lyricHits: List<LyricHit>,
    genreOfMonth: Ranked<String>?,
    recentSearches: List<String>,
    /** Veio do botão de busca: já abre com o teclado. */
    focar: Boolean = false,
    onFocado: () -> Unit = {},
) {
    val foco = remember { FocusRequester() }
    var todas by rememberSaveable(state.query) { mutableStateOf(false) }
    val origem = stringResource(R.string.source_search)
    val decadas = remember(state.allTracks) { SmartPlaylists.decades(state.allTracks).sorted() }
    val busca = remember(state.query) { Search.parse(state.query) }

    LaunchedEffect(focar) { if (focar) { runCatching { foco.requestFocus() }; onFocado() } }

    TelaLista(contentPadding) {
        parte("titulo", topo = 0.dp) { Titulo(stringResource(R.string.nav_explore), Titulos.tela) }
        parte("busca") {
            CampoBusca(state.query, actions.onQuery, stringResource(R.string.search_hint), stringResource(R.string.cd_search), Modifier.focusRequester(foco))
        }
        when {
            state.loading && state.allTracks.isEmpty() -> parte("lendo", topo = 24.dp) { ListaCarregando() }
            state.allTracks.isEmpty() -> parte("vazio") { Aviso(stringResource(R.string.library_empty)) }
            busca.isEmpty -> navegar(state, decadas, genreOfMonth, recentSearches, actions)
            else -> resultados(state, busca, currentId, actions, playlists, semanticResults, lyricHits, origem, todas) { todas = true }
        }
    }
}

@Composable
internal fun Aviso(texto: String) = Text(texto, color = LocalBlocos.current.apoio, style = Textos.corpo)

// ---- Busca vazia ----

private fun LazyListScope.navegar(state: LibraryState, decadas: List<Int>, doMes: Ranked<String>?, recentes: List<String>, actions: LibraryActions) {
    if (recentes.isNotEmpty()) {
        parte("recentes", topo = 24.dp) { Titulo(stringResource(R.string.search_recent), Titulos.grupo) }
        item(key = "recentes-lista") { BuscasRecentes(recentes, actions.onQuery, actions.onRemoveRecentSearch) }
    }
    parte("generos", topo = 18.dp) {
        val bons = remember(state.genres) { state.genres.filterNot { isGenericGenre(it.name) }.sortedByDescending { it.tracks.size } }
        val mes = doMes?.let { r -> bons.firstOrNull { it.name.equals(r.item, ignoreCase = true) } }
        val maior = mes ?: bons.firstOrNull()
        val outros = bons.filter { it !== maior }
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (maior == null) Aviso(stringResource(R.string.browse_no_genres))
            else GeneroDoMes(maior, mes != null, if (mes != null) doMes.listenedMs else 0L, { actions.onOpenGenre(maior.name) }) {
                actions.onPlay(maior.tracks.shuffled(), 0, maior.name)
            }
            if (outros.isNotEmpty()) {
                TituloSecao(stringResource(R.string.browse_genres)) {
                    Text(stringResource(R.string.browse_by_size), color = LocalBlocos.current.apoio, style = Textos.apoio)
                }
                GradeDeGeneros(outros.take(GENEROS_NO_EXPLORAR), listOf(120.dp, 92.dp), actions.onOpenGenre)
                if (outros.size > GENEROS_NO_EXPLORAR) {
                    Botao(stringResource(R.string.browse_show_all, bons.size), actions.onOpenGenres, Modifier.fillMaxWidth(), TipoBotao.Neutro)
                }
            }
        }
    }
    if (decadas.isNotEmpty()) {
        parte("decadas-titulo", topo = 18.dp) { TituloSecao(stringResource(R.string.browse_decades)) }
        parte("decadas") { Decadas(state, decadas, actions.onOpenAuto) }
    }
    parte("tags") {
        val total = remember(state.genres) { state.genres.filter { isGenericGenre(it.name) }.flatMap { it.tracks }.distinctBy { it.id }.size }
        if (total > 0) Cartao {
            Linha(
                stringResource(R.string.browse_tags_title), pluralStringResource(R.plurals.browse_tags_sub, total, total), actions.onOpenOrganize,
                arte = { LadrilhoIcone(SonivellTheme.icons.tagFilled, Bloco.Pessego) },
            ) { BotaoPequeno(stringResource(R.string.browse_review), actions.onOpenOrganize, noCartao = true) }
        }
    }
}

/** Botão baixo, para o fim de uma linha: "Revisar", "Editar". */
@Composable
internal fun BotaoPequeno(texto: String, onClick: () -> Unit, noCartao: Boolean = false) {
    Botao(texto, onClick, tipo = TipoBotao.Neutro, altura = Medidas.toque, estilo = Textos.botaoMenor, margem = 14.dp, fundoProprio = if (noCartao) LocalBlocos.current.alto else null)
}

@Composable
private fun BuscasRecentes(itens: List<String>, onBuscar: (String) -> Unit, onTirar: (String) -> Unit) {
    val c = LocalBlocos.current
    LazyRow(Modifier.padding(top = 8.dp), contentPadding = PaddingValues(horizontal = Medidas.margem), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(itens, key = { it }) { q ->
            Row(
                Modifier.heightIn(min = Medidas.toque).clip(RoundedCornerShape(Medidas.cantoChip)).background(c.cartao).clickable(role = Role.Button) { onBuscar(q) }.padding(start = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(q, color = c.texto, style = Textos.filtro, maxLines = 1)
                BotaoIcone(SonivellTheme.icons.close, stringResource(R.string.cd_remove_recent, q), { onTirar(q) }, lado = Medidas.toque, icon = 16.dp, fundo = Color.Transparent, tinta = c.apoio)
            }
        }
    }
}

@Composable
private fun GeneroDoMes(genero: Genre, doMes: Boolean, ouvidoMs: Long, onAbrir: () -> Unit, onTocar: () -> Unit) {
    val musicas = pluralStringResource(R.plurals.songs_count, genero.tracks.size, genero.tracks.size)
    val horas = TimeUnit.MILLISECONDS.toHours(ouvidoMs).toInt()
    val tempo = when {
        ouvidoMs <= 0L -> null
        horas >= 1 -> stringResource(R.string.browse_hours, horas)
        else -> stringResource(R.string.browse_minutes, TimeUnit.MILLISECONDS.toMinutes(ouvidoMs).coerceAtLeast(1).toInt())
    }
    val icons = SonivellTheme.icons
    BlocoCor(LocalBlocos.current.destaque, canto = Medidas.cantoDestaque, onClick = onAbrir) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(if (doMes) R.string.browse_month_genre else R.string.browse_top_genre), color = Bloco.Tinta, style = Textos.rotulo)
                // Nome comprido ("Música eletrônica") desce um tamanho para não quebrar no meio.
                Titulo(genero.name, if (genero.name.length <= 9) Titulos.destaque else Titulos.bloco, cor = Bloco.Tinta, maxLinhas = 2)
                Text(
                    if (tempo != null) "${stringResource(R.string.browse_listened, tempo)} · $musicas" else musicas,
                    color = Bloco.Tinta, style = Textos.sobreBloco,
                )
            }
            BotaoPlay(icons.play, stringResource(R.string.browse_play_genre, genero.name), onTocar, lado = 72.dp)
        }
    }
}

private val CoresDeGenero = listOf(Bloco.Pessego, Bloco.Lilas, Bloco.Ceu, Bloco.Menta)

/** Gêneros de dois em dois. Os quatro primeiros têm cor e os maiores são mais altos ([alturas]); o resto é neutro. */
@Composable
internal fun GradeDeGeneros(generos: List<Genre>, alturas: List<Dp>, onAbrir: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
        generos.chunked(2).forEachIndexed { linha, par -> ParDeGeneros(par, linha * 2, alturas, onAbrir) }
    }
}

@Composable
internal fun ParDeGeneros(par: List<Genre>, primeiro: Int, alturas: List<Dp>, onAbrir: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
        par.forEachIndexed { i, g ->
            BlocoGenero(g, CoresDeGenero.getOrNull(primeiro + i), alturas.getOrNull(primeiro / 2) ?: 84.dp, Modifier.weight(1f).fillMaxHeight()) { onAbrir(g.name) }
        }
        if (par.size == 1) Spacer(Modifier.weight(1f))
    }
}

@Composable
internal fun BlocoGenero(genero: Genre, cor: Color?, altura: Dp, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = LocalBlocos.current
    val tinta = if (cor != null) Bloco.Tinta else c.texto
    Column(
        modifier
            .heightIn(min = altura)
            .clip(RoundedCornerShape(Medidas.cantoCartao))
            .background(cor ?: c.cartao)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.Bottom,
    ) {
        Titulo(genero.name, Titulos.secao, cor = tinta, maxLinhas = 2)
        Text(pluralStringResource(R.plurals.songs_count, genero.tracks.size, genero.tracks.size), color = tinta, style = Textos.apoioForte)
    }
}

/** Uma barra por década, da altura da quantidade de músicas. Tocar abre a década. */
@Composable
private fun Decadas(state: LibraryState, decadas: List<Int>, onAbrir: (String) -> Unit) {
    val c = LocalBlocos.current
    val quantas = remember(state.allTracks) {
        state.allTracks.mapNotNull { it.year?.takeIf { y -> y in 1900..2100 }?.let { y -> y / 10 * 10 } }.groupingBy { it }.eachCount()
    }
    // Cabem oito barras largas; com mais décadas, ficam as mais recentes.
    val mostradas = decadas.takeLast(8)
    val maior = mostradas.maxOf { quantas[it] ?: 0 }.coerceAtLeast(1)
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(Medidas.cantoBloco)).background(c.cartao).padding(Medidas.dentroBloco)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
            mostradas.forEach { d ->
                val curto = if (d in 1900..1999) (d % 100).toString() else d.toString()
                val n = quantas[d] ?: 0
                val nome = stringResource(R.string.decade_label, curto) + ", " + pluralStringResource(R.plurals.songs_count, n, n)
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button) { onAbrir("decada-$d") }
                        .semantics(mergeDescendants = true) { contentDescription = nome },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(Modifier.fillMaxWidth().height((96.dp * (n.toFloat() / maior)).coerceAtLeast(8.dp)).clip(RoundedCornerShape(8.dp)).background(c.barra))
                    Text(curto, color = c.texto, style = Textos.aba, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

// ---- Resultado da busca ----

/** O que resume um resultado que não é música: artista, álbum ou playlist. */
private class Achado(val chave: String, val nome: String, val apoio: String, val capa: Track?, val redondo: Boolean, val abrir: () -> Unit)

private fun LazyListScope.resultados(
    state: LibraryState,
    busca: Search.Query,
    currentId: Long?,
    actions: LibraryActions,
    playlists: List<Playlist>,
    parecidas: List<Track>,
    naLetra: List<LyricHit>,
    origem: String,
    todas: Boolean,
    onTodas: () -> Unit,
) {
    val temPalavra = busca.words.isNotEmpty()
    val artistas = if (temPalavra) state.artists.filter { Search.matchesText(busca, it.name) }.take(5) else emptyList()
    val albuns = if (temPalavra) state.albums.filter { Search.matchesText(busca, it.title) }.take(6) else emptyList()
    val listas = if (temPalavra) playlists.filter { Search.matchesText(busca, it.name) } else emptyList()
    val palavraGenero = busca.words.firstOrNull { w -> state.genres.any { g -> Search.matchesText(Search.Query(listOf(w), null), g.name) } }
    val genero = palavraGenero?.let { w -> state.genres.first { g -> Search.matchesText(Search.Query(listOf(w), null), g.name) } }
    val musicas = state.tracks

    if (busca.years != null || genero != null) {
        parte("entendi") { Entendi(state.query, busca, genero, palavraGenero, actions.onQuery) }
    }

    val artista = artistas.firstOrNull()
    val album = albuns.firstOrNull()
    when {
        artista != null -> parte("melhor") {
            MelhorResultado(
                artista.name,
                stringResource(R.string.kind_artist) + " · " + pluralStringResource(R.plurals.songs_count, artista.tracks.size, artista.tracks.size),
                artista.tracks.first(), redondo = true, onAbrir = { actions.onOpenArtist(artista.name) },
            ) { actions.onPlay(artista.tracks, 0, artista.name) }
        }
        album != null -> parte("melhor") {
            MelhorResultado(album.title, stringResource(R.string.kind_album, album.artist), album.tracks.first(), redondo = false, onAbrir = { actions.onOpenAlbum(album.id) }) {
                actions.onPlay(album.tracks, 0, album.title)
            }
        }
        musicas.isNotEmpty() -> parte("melhor") {
            MelhorResultado(musicas.first().title, musicas.first().artist, musicas.first(), redondo = false, onAbrir = { actions.onPlay(musicas, 0, origem) }) {
                actions.onPlay(musicas, 0, origem)
            }
        }
    }

    if (musicas.isNotEmpty()) {
        parte("musicas") { TituloSecao(stringResource(R.string.tab_songs)) }
        respiro("musicas")
        val mostradas = if (todas) musicas else musicas.take(MUSICAS_NA_BUSCA)
        itemsIndexed(mostradas, key = { _, t -> "m-${t.id}" }) { i, t ->
            TrackRow(t, { actions.onPlay(musicas, i, origem) }, Lado, highlighted = t.id == currentId, onMore = { actions.onTrackMenu(t) })
        }
        if (!todas && musicas.size > MUSICAS_NA_BUSCA) {
            parte("mostrar-todas", topo = 8.dp) {
                Botao(stringResource(R.string.search_show_all, musicas.size), onTodas, Modifier.fillMaxWidth(), TipoBotao.Neutro, altura = 48.dp)
            }
        }
    }

    // O melhor resultado já está no bloco: aqui entram os outros.
    grupo("artistas", R.string.tab_artists, artistas.drop(1)) { a ->
        Achado(a.name, a.name, pluralStringResource(R.plurals.songs_count, a.tracks.size, a.tracks.size), a.tracks.firstOrNull(), true) { actions.onOpenArtist(a.name) }
    }
    grupo("albuns", R.string.tab_albums, if (artista == null) albuns.drop(1) else albuns) { a ->
        Achado("${a.id}", a.title, a.artist, a.tracks.firstOrNull(), false) { actions.onOpenAlbum(a.id) }
    }
    val porId = state.allTracks.associateBy { it.id }
    grupo("listas", R.string.tab_playlists, listas) { p ->
        val dentro = p.trackIds.mapNotNull(porId::get)
        Achado("${p.id}", p.name, pluralStringResource(R.plurals.songs_count, dentro.size, dentro.size), dentro.firstOrNull(), false) { actions.onOpenPlaylist(p.id) }
    }

    // Só na edição Smart: o que soa parecido com a descrição.
    val musicasIds = musicas.mapTo(HashSet(musicas.size)) { it.id }
    val extra = parecidas.filter { it.id !in musicasIds }.take(12)
    if (extra.isNotEmpty()) {
        parte("parecidas") { TituloSecao(stringResource(R.string.search_semantic)) { Etiqueta(stringResource(R.string.np_smart)) } }
        respiro("parecidas")
        itemsIndexed(extra, key = { _, t -> "p-${t.id}" }) { i, t ->
            TrackRow(t, { actions.onPlay(extra, i, origem) }, Lado, highlighted = t.id == currentId, onMore = { actions.onTrackMenu(t) })
        }
    }

    if (naLetra.isNotEmpty()) {
        parte("letra") { TituloSecao(stringResource(R.string.search_in_lyrics)) }
        respiro("letra")
        itemsIndexed(naLetra.take(6), key = { i, h -> "l-$i-${h.track.id}" }) { _, h ->
            TrackRow(h.track, { actions.onPlayLyric(h) }, Lado, highlighted = h.track.id == currentId, onMore = { actions.onTrackMenu(h.track) }, apoio = "“${h.line.trim()}”")
        }
    }

    if (musicas.isEmpty() && artistas.isEmpty() && albuns.isEmpty() && listas.isEmpty() && extra.isEmpty() && naLetra.isEmpty()) {
        parte("nada") { Aviso(stringResource(R.string.search_none)) }
    }
}

private fun <T> LazyListScope.grupo(chave: String, titulo: Int, itens: List<T>, monta: @Composable (T) -> Achado) {
    if (itens.isEmpty()) return
    parte(chave) {
        Column {
            TituloSecao(stringResource(titulo))
            itens.forEach { item ->
                val a = monta(item)
                LinhaQueAbre(a.nome, a.apoio, a.abrir) { AlbumArt(a.capa, Modifier.size(52.dp), corner = if (a.redondo) 26.dp else 12.dp) }
            }
        }
    }
}

/** O que o app entendeu do texto. Tocar num deles tira aquele pedaço da busca. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Entendi(texto: String, busca: Search.Query, genero: Genre?, palavraGenero: String?, onBuscar: (String) -> Unit) {
    val c = LocalBlocos.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.search_understood), Modifier.align(Alignment.CenterVertically), color = c.apoio, style = Textos.filtro)
        busca.years?.let { y ->
            Pedaco(if (y.first == y.last) y.first.toString() else stringResource(R.string.search_period, y.first, y.last), c.destaque) { onBuscar(texto.semPeriodo()) }
        }
        if (genero != null && palavraGenero != null) {
            Pedaco(stringResource(R.string.search_genre, genero.name), c.destaque) { onBuscar(texto.semPalavra(palavraGenero)) }
        }
        busca.words.filter { it != palavraGenero }.forEach { w -> Pedaco(w, Bloco.Gelo) { onBuscar(texto.semPalavra(w)) } }
    }
}

@Composable
private fun Pedaco(texto: String, cor: Color, onTirar: () -> Unit) {
    Box(
        Modifier.heightIn(min = Medidas.toque).clickable(role = Role.Button, onClickLabel = stringResource(R.string.cd_remove_filter, texto), onClick = onTirar),
        contentAlignment = Alignment.Center,
    ) { Etiqueta(texto, cor) }
}

private val PERIODO = Regex("""(?i)\b(?:anos|decada|década|years?|the)?\s*'?\d{2,4}s?(?:\s*[-–]\s*\d{2,4})?\b""")

private fun String.semPeriodo() = replace(PERIODO, " ").trim().replace(Regex("\\s+"), " ")

/** Tira a palavra do texto digitado. A busca ignora acentos, então a comparação também ignora. */
private fun String.semPalavra(palavra: String) =
    split(Regex("\\s+")).filterNot { Search.parse(it).words.contains(palavra) }.joinToString(" ")

@Composable
private fun MelhorResultado(nome: String, apoio: String, capa: Track, redondo: Boolean, onAbrir: () -> Unit, onTocar: () -> Unit) {
    BlocoCor(corDaCapa(capa), onClick = onAbrir) {
        Text(stringResource(R.string.search_best), color = Bloco.Tinta, style = Textos.tempo)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AlbumArt(capa, Modifier.size(84.dp), corner = if (redondo) 42.dp else Medidas.cantoCartao, sobreBloco = true)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Titulo(nome, if (nome.length <= 14) Titulos.folha else Titulos.cartao, cor = Bloco.Tinta, maxLinhas = 2)
                Text(apoio, color = Bloco.Tinta, style = Textos.sobreBloco, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            BotaoPlay(SonivellTheme.icons.play, stringResource(R.string.cd_play_item, nome), onTocar, lado = 60.dp)
        }
    }
}
