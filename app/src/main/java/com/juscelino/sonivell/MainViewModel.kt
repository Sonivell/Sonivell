package com.juscelino.sonivell

import androidx.annotation.StringRes
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.juscelino.sonivell.update.Atualizador
import com.juscelino.sonivell.data.Album
import com.juscelino.sonivell.data.albumArtistOf
import com.juscelino.sonivell.data.Artist
import com.juscelino.sonivell.data.Folder
import com.juscelino.sonivell.data.AppSettings
import com.juscelino.sonivell.data.SettingsStore
import com.juscelino.sonivell.data.Ranked
import com.juscelino.sonivell.data.Stats
import com.juscelino.sonivell.data.TagEdit
import com.juscelino.sonivell.data.TagOverrides
import com.juscelino.sonivell.data.sortKey
import com.juscelino.sonivell.data.StatsPeriod
import com.juscelino.sonivell.data.StatsState
import com.juscelino.sonivell.data.historyCsv
import com.juscelino.sonivell.playback.AudioEffects
import com.juscelino.sonivell.playback.EqualizerInfo
import com.juscelino.sonivell.data.Genre
import com.juscelino.sonivell.data.M3u
import com.juscelino.sonivell.data.Playlist
import com.juscelino.sonivell.data.PlaylistStore
import com.juscelino.sonivell.data.SessionStore
import android.net.Uri
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import com.juscelino.sonivell.data.ListenEvent
import com.juscelino.sonivell.data.TasteModel
import com.juscelino.sonivell.data.ListeningHistory
import com.juscelino.sonivell.data.MusicRepository
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.playback.PlayerConnection
import com.juscelino.sonivell.playback.PlayerState
import com.juscelino.sonivell.playback.SleepTimerPrefs
import com.juscelino.sonivell.playback.AppUi
import com.juscelino.sonivell.data.visibleLibrary
import com.juscelino.sonivell.data.BoundedRead
import com.juscelino.sonivell.playback.toTrack
import com.juscelino.sonivell.smart.SmartEngine
import com.juscelino.sonivell.smart.SmartProgress
import com.juscelino.sonivell.smart.createSmartEngine
import com.juscelino.sonivell.data.ForYou
import com.juscelino.sonivell.data.ForYouState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import com.juscelino.sonivell.system.PlaylistPublisher
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.distinctUntilChanged
import android.os.Looper
import android.os.Handler
import android.database.ContentObserver
import kotlinx.coroutines.Job
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import com.juscelino.sonivell.data.DuplicateGroup
import com.juscelino.sonivell.data.MetadataIssues
import com.juscelino.sonivell.data.Organize
import com.juscelino.sonivell.data.PlayStats
import com.juscelino.sonivell.data.RecommendationPrefs
import com.juscelino.sonivell.data.Search
import com.juscelino.sonivell.data.SortKeys
import com.juscelino.sonivell.data.SmartPlaylist
import com.juscelino.sonivell.data.SmartPlaylistStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.transformLatest
import com.juscelino.sonivell.data.LyricsRepository
import com.juscelino.sonivell.ui.lyrics.LyricsState
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock

enum class LibraryTab(@StringRes val label: Int) {
    Tudo(R.string.tab_all),
    Musicas(R.string.tab_songs),
    Playlists(R.string.tab_playlists),
    Albuns(R.string.tab_albums),
    Artistas(R.string.tab_artists),
    Generos(R.string.tab_genres),
    Pastas(R.string.tab_folders),
}
enum class SortOrder(@StringRes val label: Int) {
    Titulo(R.string.sort_title),
    Artista(R.string.sort_artist),
    Album(R.string.sort_album),
    Duracao(R.string.sort_duration),
    Ano(R.string.sort_year),
    Recentes(R.string.sort_recent),
}

/** Ordem das listas agrupadas (álbuns, artistas, pastas). Nem toda opção vale para toda lista. */
enum class GroupSort(@StringRes val label: Int) {
    Nome(R.string.sort_name),
    Artista(R.string.sort_artist),
    Ano(R.string.sort_year),
    Recentes(R.string.sort_recent_added),
    Faixas(R.string.sort_track_count),
}

/** Opções válidas de cada lista agrupada, na ordem do menu. */
val ALBUM_SORTS = listOf(GroupSort.Nome, GroupSort.Artista, GroupSort.Ano, GroupSort.Recentes, GroupSort.Faixas)
val ARTIST_SORTS = listOf(GroupSort.Nome, GroupSort.Recentes, GroupSort.Faixas)
val FOLDER_SORTS = listOf(GroupSort.Nome, GroupSort.Recentes, GroupSort.Faixas)
val GENRE_SORTS = listOf(GroupSort.Nome, GroupSort.Recentes, GroupSort.Faixas)

/** Ordem da lista de playlists (aba Todas). [Padrao] é a ordem em que foram criadas. */
enum class PlaylistSort(@StringRes val label: Int) {
    Padrao(R.string.sort_default),
    Nome(R.string.sort_name),
    Criadas(R.string.sort_created),
    Atualizadas(R.string.sort_updated),
    Faixas(R.string.sort_track_count),
}

/**
 * Ordem das faixas dentro de uma coleção (playlist, álbum, artista, gênero, pasta, automática).
 * [Padrao] é a ordem própria da coleção: a da playlist, a das faixas do disco etc.
 */
enum class CollectionSort(@StringRes val label: Int) {
    Padrao(R.string.sort_default),
    Titulo(R.string.sort_title),
    Artista(R.string.sort_artist),
    Album(R.string.sort_album),
    Duracao(R.string.sort_duration),
    Ano(R.string.sort_year),
    Recentes(R.string.sort_recent_added),
}

data class CollectionSortPref(val order: CollectionSort = CollectionSort.Padrao, val reversed: Boolean = false) {
    val isDefault: Boolean get() = order == CollectionSort.Padrao && !reversed
}

/** Lista cuja ordem o usuário escolhe na biblioteca. */
enum class SortTarget { Musicas, Albuns, Artistas, Pastas, Generos, Playlists }

/**
 * Ordens das listas agrupadas e a "ordem inversa" de cada lista. A ordem natural de cada opção é a
 * esperada (nomes de A a Z; recentes, ano, duração e nº de músicas do maior para o menor).
 */
data class LibrarySorts(
    val albums: GroupSort = GroupSort.Nome,
    val artists: GroupSort = GroupSort.Nome,
    val folders: GroupSort = GroupSort.Nome,
    /** Do gênero com mais músicas para o com menos: os blocos coloridos e maiores ficam com os principais. */
    val genres: GroupSort = GroupSort.Faixas,
    val playlists: PlaylistSort = PlaylistSort.Padrao,
    val reversed: Set<SortTarget> = emptySet(),
)

/** O que a tela do equalizador mostra. Níveis em milibéis; [preset] null = ajuste próprio. */
data class EqualizerState(
    val info: EqualizerInfo? = null,
    val enabled: Boolean = false,
    val levels: List<Int> = emptyList(),
    val bass: Int = 0,
    val preset: String? = null,
)

/** Temporizador para parar a música: num horário ([endsAtMs]) ou ao fim da faixa atual. */
data class SleepTimer(val endsAtMs: Long? = null, val endOfTrack: Boolean = false) {
    val active: Boolean get() = endsAtMs != null || endOfTrack
}

/** Estado do botão de aleatório: desligado, aleatório comum ou SMART (só na edição smart). */
enum class ShuffleMode { OFF, ON, SMART }

data class LibraryState(
    val loading: Boolean = true,
    val allTracks: List<Track> = emptyList(),
    val tracks: List<Track> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val folders: List<Folder> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val recentAlbums: List<Album> = emptyList(),
    val query: String = "",
    val tab: LibraryTab = LibraryTab.Tudo,
    val sort: SortOrder = SortOrder.Titulo,
    val sorts: LibrarySorts = LibrarySorts(),
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    /** "Vários artistas", para as coletâneas sem a tag de artista do álbum. */
    private val variousArtists: String = app.getString(R.string.various_artists)


    private val repository = MusicRepository(app)
    val player = PlayerConnection(app, viewModelScope)

    /** Busca e baixa versões novas do próprio app, só quando a pessoa pede. */
    val atualizador = Atualizador(app, viewModelScope)
    val playerState: StateFlow<PlayerState> = player.state
    val positionMs: StateFlow<Long> = player.positionMs

    private val _smartSeeds = MutableStateFlow<Map<Long, Long>>(emptyMap())

    /** Faixa escolhida pelo SMART → a faixa a partir da qual o motor a escolheu ("Por que tocou"). */
    val smartSeeds: StateFlow<Map<Long, Long>> = _smartSeeds

    private val prefs = app.getSharedPreferences("sonivell", Context.MODE_PRIVATE)

    /** Motor SMART: o do LatentJam na edição smart, um "nada" na lite. */
    val smart: SmartEngine = createSmartEngine(app)
    val smartProgress: StateFlow<SmartProgress> = smart.progress
    private val smartMode = MutableStateFlow(smart.isAvailable && prefs.getBoolean("smart_mode", false))
    private var planningJob: Job? = null
    /** Última faixa a partir da qual o SMART não achou continuação: evita pedir de novo em loop. */
    private var exhaustedSeedId: Long? = null

    /**
     * Histórico de escuta local: alimenta o SMART e a tela Para você. Quem registra as escutas é o
     * serviço de reprodução (PlaybackKeeper), que segue vivo com a tela fechada; aqui só se lê e reage.
     */
    val history = ListeningHistory.get(app)

    /** O que o SMART e o Para você não devem sugerir; grupos marcados como "não são duplicatas". */
    val recommendations = RecommendationPrefs(prefs)
    val smartPlaylistStore = SmartPlaylistStore(app)

    /** Sessão salva (pelo serviço de reprodução): ao abrir o app, a fila e a posição voltam como estavam. */
    private val sessionStore = SessionStore(prefs)

    val playlistStore = PlaylistStore(app)
    val playlists: StateFlow<List<Playlist>> = playlistStore.playlists
    val playlistsLoaded: StateFlow<Boolean> = playlistStore.loadedFlow

    /** Ajustes do app (tema, cor, comportamento). */
    private val settingsStore = SettingsStore(prefs)
    val settings: StateFlow<AppSettings> = settingsStore.settings

    /** O gosto aprendido no celular (edição smart): perfil + previsor de pulo. */
    private val taste = TasteModel(java.io.File(app.filesDir, "gosto.bin"))
    val tasteStatus: StateFlow<TasteModel.Status> = taste.status
    private var trainJob: Job? = null

    private val _tasteBoosts = MutableStateFlow<Map<Long, Int>>(emptyMap())

    /** Faixas que subiram na fila por combinarem com o seu gosto → período do dia (0 madrugada … 3 noite). */
    val tasteBoosts: StateFlow<Map<Long, Int>> = _tasteBoosts

    private val vectorLock = kotlinx.coroutines.sync.Mutex()
    private val vectorCache = object : LinkedHashMap<Long, FloatArray>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, FloatArray>?) = size > 1500
    }

    /** Vetores de som, com cache (o motor só devolve os das faixas já analisadas). */
    private suspend fun vectorsFor(ids: List<Long>): Map<Long, FloatArray> {
        val missing = vectorLock.withLock { ids.filter { it !in vectorCache } }
        val fetched = if (missing.isEmpty()) emptyMap() else smart.embeddings(missing)
        return vectorLock.withLock {
            vectorCache.putAll(fetched)
            ids.mapNotNull { id -> vectorCache[id]?.let { id to it } }.toMap()
        }
    }

    /** Treina de novo quando há escutas novas o bastante (ou quando [force]). Roda em segundo plano. */
    fun maybeTrainTaste(force: Boolean = false) {
        if (!smart.isAvailable || !settings.value.learnTaste) return
        if (trainJob?.isActive == true) return
        trainJob = viewModelScope.launch(Dispatchers.Default) {
            val events = history.recent()
            val fresh = events.size - taste.examplesSeen
            val due = force || (!taste.status.value.trained && events.size >= 10) || fresh >= RETRAIN_EVERY ||
                System.currentTimeMillis() - taste.status.value.trainedAtMs > RETRAIN_AFTER_MS && fresh > 0
            if (due) runCatching { taste.train(events, _favorites.value, ::vectorsFor) }
        }
    }

    fun forgetTaste() {
        trainJob?.cancel()
        taste.forget()
        _tasteBoosts.value = emptyMap()
    }

    /** Reordena uma fila do SMART pelo gosto aprendido (sem mexer se ainda não há modelo). */
    private suspend fun personalize(planned: List<Track>, prev: Track?): List<Track> {
        if (planned.size < 2 || !settings.value.learnTaste || !taste.status.value.trained) return planned
        val vectors = vectorsFor(planned.map { it.id } + listOfNotNull(prev?.id))
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val (ordered, boosted) = taste.rerank(planned, vectors, prev?.let { vectors[it.id] }, hour)
        if (boosted.isNotEmpty()) {
            val part = TasteModel.daypart(hour)
            _tasteBoosts.update { old ->
                val next = LinkedHashMap(old)
                boosted.forEach { id -> if (vectors[id]?.let { taste.matchesDaypart(it, hour) } == true) next[id] = part else next[id] = -1 }
                if (next.size > 600) next.keys.take(next.size - 600).forEach(next::remove)
                next
            }
        }
        return ordered
    }

    /** O temporizador vive nas preferências; quem pausa é o serviço (funciona com a tela fechada). */
    private val _sleepTimer = MutableStateFlow(SleepTimerPrefs.read(prefs))
    val sleepTimer: StateFlow<SleepTimer> = _sleepTimer.asStateFlow()

    /** Acompanha o temporizador (o serviço o limpa ao pausar). Referência forte: o Android guarda fraca. */
    private val sleepListener = SharedPreferences.OnSharedPreferenceChangeListener { p, key ->
        if (key == SleepTimerPrefs.KEY_ENDS_AT || key == SleepTimerPrefs.KEY_TRACK || key == null) {
            _sleepTimer.value = SleepTimerPrefs.read(p)
        }
    }

    private val allTracks = MutableStateFlow<List<Track>?>(null)
    private val query = MutableStateFlow("")
    private val tab = MutableStateFlow(LibraryTab.Tudo)
    private val sort = MutableStateFlow(
        SortOrder.entries.getOrElse(prefs.getInt("sort", 0)) { SortOrder.Titulo }
    )
    private val sorts = MutableStateFlow(
        LibrarySorts(
            albums = GroupSort.entries.getOrElse(prefs.getInt("sort_albums", 0)) { GroupSort.Nome },
            artists = GroupSort.entries.getOrElse(prefs.getInt("sort_artists", 0)) { GroupSort.Nome },
            folders = GroupSort.entries.getOrElse(prefs.getInt("sort_folders", 0)) { GroupSort.Nome },
            genres = GroupSort.entries.getOrElse(prefs.getInt("sort_genres", GroupSort.Faixas.ordinal)) { GroupSort.Faixas },
            playlists = PlaylistSort.entries.getOrElse(prefs.getInt("sort_playlists", 0)) { PlaylistSort.Padrao },
            reversed = prefs.getStringSet("sort_reversed", emptySet()).orEmpty()
                .mapNotNull { n -> SortTarget.entries.firstOrNull { it.name == n } }.toSet(),
        )
    )

    private val _favorites = MutableStateFlow(
        prefs.getStringSet("favorites", emptySet()).orEmpty().mapNotNull { it.toLongOrNull() }.toSet()
    )
    val favorites: StateFlow<Set<Long>> = _favorites.asStateFlow()

    /** Índice de busca (campos já normalizados), refeito só quando a biblioteca muda, não a cada tecla. */
    @Volatile private var searchIndex: Pair<List<Track>, List<Search.Indexed>>? = null

    private fun searchIndexOf(all: List<Track>): List<Search.Indexed> =
        searchIndex?.takeIf { it.first === all }?.second ?: all.map(Search::index).also { searchIndex = all to it }

    /**
     * A parte pesada da biblioteca (busca, ordenação e agrupamentos) roda fora da thread principal,
     * com a busca esperando a digitação acalmar. Antes rodava na thread principal a cada tecla,
     * normalizando os textos a cada comparação (auditoria PERF-01).
     */
    private fun computeLibrary(all: List<Track>?, q: String, t: LibraryTab, s: SortOrder, gs: LibrarySorts): LibraryState {
        if (all == null) return LibraryState(loading = true, query = q, tab = t, sort = s, sorts = gs)
        val keys = SortKeys()
        // Busca tolerante (sem acentos, fora de ordem, pequenos erros, anos/décadas).
        val parsed = Search.parse(q)
        val scored = if (parsed.isEmpty) null else {
            val index = searchIndexOf(all)
            all.indices.mapNotNull { i -> Search.score(parsed, index[i]).takeIf { it > 0 }?.let { all[i] to it } }
        }
        val filtered = scored?.map { it.first } ?: all
        val sorted = if (scored != null) scored.sortedByDescending { it.second }.map { it.first } else when (s) {
            SortOrder.Titulo -> filtered.sortedBy { keys.of(it.title) }
            SortOrder.Artista -> filtered.sortedWith(compareBy({ keys.of(it.artist) }, { keys.of(it.album) }))
            SortOrder.Album -> filtered.sortedWith(
                compareBy({ keys.of(it.album) }, { it.discNumber ?: 0 }, { it.trackNumber ?: 0 }, { keys.of(it.title) })
            )
            SortOrder.Duracao -> filtered.sortedByDescending { it.durationMs }
            SortOrder.Ano -> filtered.sortedWith(compareByDescending<Track> { it.year ?: 0 }.thenBy { keys.of(it.album) })
            SortOrder.Recentes -> filtered.sortedByDescending { it.dateAdded }
        }.let { if (scored == null && SortTarget.Musicas in gs.reversed) it.asReversed() else it }
        // Artista de cada álbum pela biblioteca inteira (não só pelas faixas que a busca achou).
        val allByAlbum = all.groupBy { it.albumId }
        val albums = filtered.groupBy { it.albumId }.map { (id, ts) ->
            Album(id, ts.first().album, albumArtistOf(allByAlbum[id] ?: ts, variousArtists), ts)
        }
        return LibraryState(
            loading = false,
            allTracks = all,
            tracks = sorted,
            albums = sortGroups(albums, gs.albums, SortTarget.Albuns in gs.reversed, { keys.of(it.title) }, { keys.of(it.artist) }, { it.tracks }),
            artists = sortGroups(
                filtered.groupBy { it.artist }.map { (n, ts) -> Artist(n, ts) },
                gs.artists, SortTarget.Artistas in gs.reversed, { keys.of(it.name) }, { keys.of(it.name) }, { it.tracks },
            ),
            folders = sortGroups(
                filtered.groupBy { it.folder }.map { (p, ts) -> Folder(p, ts) },
                gs.folders, SortTarget.Pastas in gs.reversed, { keys.of(it.name) }, { keys.of(it.name) }, { it.tracks },
            ),
            // Uma faixa pode ter vários gêneros na mesma tag ("Rock; Indie").
            genres = sortGroups(
                filtered
                    .flatMap { t -> t.genre.orEmpty().split(';', '/', ',').map { it.trim() }.filter { it.isNotEmpty() }.map { it to t } }
                    .groupBy({ it.first.lowercase() }, { it })
                    .map { (_, pairs) -> Genre(pairs.first().first, pairs.map { it.second }.distinctBy { it.id }) },
                gs.genres, SortTarget.Generos in gs.reversed, { keys.of(it.name) }, { keys.of(it.name) }, { it.tracks },
            ),
            recentAlbums = all.sortedByDescending { it.dateAdded }
                .distinctBy { it.albumId }
                .take(6)
                .map { t ->
                    val ts = allByAlbum[t.albumId].orEmpty()
                    Album(t.albumId, t.album, albumArtistOf(ts, variousArtists), ts)
                },
            query = q,
            tab = t,
            sort = s,
            sorts = gs,
        )
    }

    /**
     * A biblioteca inteira, sem a busca: é o que Início, Biblioteca e as telas de pasta, gênero etc.
     * mostram. Antes todas liam o estado filtrado pela busca do Explorar, que continuava valendo sem
     * campo visível: depois de buscar e tocar algo, a Biblioteca ficava só com aquilo até forçar a parada.
     */
    private val browseComputed = combine(allTracks, tab, sort, sorts) { all, t, s, gs -> computeLibrary(all, "", t, s, gs) }
        .flowOn(Dispatchers.Default)

    val browse: StateFlow<LibraryState> = browseComputed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryState())

    /** Resultados do Explorar: com a busca vazia, é a própria [browse] (sem refazer as contas). */
    @OptIn(kotlinx.coroutines.FlowPreview::class)
    private val libraryComputed = combine(browseComputed, query.debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MS }) { b, q ->
        if (q.isBlank() || b.loading) b.copy(query = q) else computeLibrary(b.allTracks, q, b.tab, b.sort, b.sorts)
    }.flowOn(Dispatchers.Default)

    /** O texto digitado entra na hora (o campo de busca o lê daqui); o resultado chega logo depois. */
    val library: StateFlow<LibraryState> = combine(libraryComputed, query) { lib, q -> lib.copy(query = q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryState())

    /**
     * Faixa atual com dados completos (da biblioteca, quando disponível). Só recalcula quando a
     * faixa muda, não a cada atualização de posição (500 ms) do player (auditoria PERF-02).
     */
    val currentTrack: StateFlow<Track?> = combine(playerState.map { it.current }.distinctUntilChanged(), allTracks) { current, all ->
        val item = current ?: return@combine null
        val id = item.mediaId.toLongOrNull()
        all?.firstOrNull { it.id == id } ?: item.toTrack(getApplication<Application>())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Tela Para você: recalculada a cada escuta registrada, curtida ou mudança na biblioteca. */
    val forYou: StateFlow<ForYouState> = combine(
        allTracks, _favorites, history.revision, recommendations.blockedTracks, recommendations.blockedArtists,
    ) { all, favs, _, _, _ ->
        if (all == null) ForYouState()
        else ForYou.compute(all.filterNot(recommendations::isBlocked), history.recent(), favs, withMixes = smart.isAvailable)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ForYouState())

    val shuffleMode: StateFlow<ShuffleMode> = combine(playerState, smartMode) { st, isSmart ->
        when {
            isSmart -> ShuffleMode.SMART
            st.shuffle -> ShuffleMode.ON
            else -> ShuffleMode.OFF
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ShuffleMode.OFF)

    init {
        viewModelScope.launch { playlistStore.load() }
        viewModelScope.launch { smartPlaylistStore.load() }
        smart.setArtistVariety(settings.value.artistVariety)

        // Restaura a sessão quando o player conectar e a biblioteca carregar (uma vez só).
        viewModelScope.launch {
            combine(player.connected, allTracks) { connected, all -> if (connected) all else null }
                .first { it != null }
                ?.let(::restoreSession)
        }

        prefs.registerOnSharedPreferenceChangeListener(sleepListener)
        // Com a tela viva, quem abastece a fila SMART é o app; sem ela, o serviço (SmartQueueFiller).
        AppUi.opened()

        // Cada escuta encerrada (registrada pelo serviço): treina o gosto e, se foi um pulo, replaneja.
        viewModelScope.launch {
            history.finished.collect { event -> onListenFinished(event, playerState.value) }
        }

        // Fila SMART "infinita": quando faltam poucas faixas, o motor planeja mais.
        viewModelScope.launch {
            playerState.collect { st ->
                if (smartMode.value && st.hasMedia && st.upNext.size < SMART_TOP_UP_BELOW &&
                    planningJob?.isActive != true
                ) {
                    topUpSmartQueue(st)
                }
            }
        }
    }

    // ---- Sessão ----

    private fun restoreSession(all: List<Track>) {
        val saved = sessionStore.load() ?: return
        val byId = all.associateBy { it.id }
        val tracks = saved.queueIds.mapNotNull(byId::get)
        if (tracks.isEmpty()) return
        // Se alguma faixa sumiu do aparelho, a atual pode ter mudado de posição.
        val currentId = saved.queueIds.getOrNull(saved.index)
        val foundIndex = tracks.indexOfFirst { it.id == currentId }
        val index = if (foundIndex >= 0) foundIndex else 0
        player.restore(tracks, index, if (foundIndex >= 0) saved.positionMs else 0L, saved.shuffle, saved.repeatMode)
    }

    // ---- Ajustes ----

    fun updateSettings(change: (AppSettings) -> AppSettings) {
        val before = settings.value.artistVariety
        settingsStore.update(change)
        if (settings.value.artistVariety != before) smart.setArtistVariety(settings.value.artistVariety)
    }

    fun resetSettings() {
        settingsStore.reset()
        smart.setArtistVariety(settings.value.artistVariety)
    }

    fun clearHistory() { viewModelScope.launch { history.clear() } }

    /** Exporta o histórico de escuta como CSV. */
    suspend fun exportHistory(target: Uri): Boolean {
        val csv = historyCsv(history.recent(), allTracks.value.orEmpty())
        return withContext(Dispatchers.IO) {
            runCatching {
                getApplication<Application>().contentResolver.openOutputStream(target, "wt")!!.use { it.write(csv.toByteArray()) }
            }.isSuccess
        }
    }

    // ---- Equalizador (aplicado pelo serviço de reprodução) ----

    private val _eq = MutableStateFlow(readEq())
    val equalizer: StateFlow<EqualizerState> = _eq.asStateFlow()

    private fun readEq() = EqualizerState(
        info = AudioEffects.readInfo(prefs),
        enabled = prefs.getBoolean(AudioEffects.KEY_ENABLED, false),
        levels = AudioEffects.parseLevels(prefs.getString(AudioEffects.KEY_LEVELS, null)),
        bass = prefs.getInt(AudioEffects.KEY_BASS, 0),
        preset = prefs.getString(AudioEffects.KEY_PRESET, null),
    )

    fun refreshEqualizer() { _eq.value = readEq() }

    fun setEqualizer(enabled: Boolean? = null, levels: List<Int>? = null, bass: Int? = null, preset: String? = null, customLevels: Boolean = false) {
        val e = prefs.edit()
        enabled?.let { e.putBoolean(AudioEffects.KEY_ENABLED, it) }
        levels?.let { e.putString(AudioEffects.KEY_LEVELS, it.joinToString(",")) }
        bass?.let { e.putInt(AudioEffects.KEY_BASS, it) }
        when {
            preset != null -> e.putString(AudioEffects.KEY_PRESET, preset)
            customLevels -> e.remove(AudioEffects.KEY_PRESET)
        }
        e.apply()
        _eq.value = readEq()
    }

    // ---- Letras ----

    val lyricsRepo = LyricsRepository(app, prefs)
    private val lyricsVersion = MutableStateFlow(0)
    private val offsetVersion = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val lyrics: StateFlow<LyricsState> = combine(currentTrack, lyricsVersion) { t, _ -> t }
        .transformLatest { t ->
            if (t == null) { emit(LyricsState.None); return@transformLatest }
            emit(LyricsState.Loading)
            emit(lyricsRepo.load(t)?.let { LyricsState.Loaded(it) } ?: LyricsState.None)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LyricsState.None)

    val lyricsOffset: StateFlow<Long> = combine(currentTrack, offsetVersion) { t, _ ->
        t?.let { lyricsRepo.offsetFor(it.id) } ?: 0L
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val hasLyricsFolder: Boolean get() = lyricsRepo.lrcFolder != null

    fun setLyricsFolder(uri: Uri) {
        runCatching {
            getApplication<Application>().contentResolver.takePersistableUriPermission(
                uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        lyricsRepo.setLrcFolder(uri)
        lyricsVersion.value++
    }

    fun shiftLyrics(deltaMs: Long) {
        val id = currentTrack.value?.id ?: return
        lyricsRepo.setOffset(id, lyricsRepo.offsetFor(id) + deltaMs)
        offsetVersion.value++
    }

    // ---- Estatísticas ----

    private val statsPeriod = MutableStateFlow(StatsPeriod.Mes)
    val stats: StateFlow<StatsState> = combine(allTracks, history.revision, statsPeriod) { all, _, period ->
        Stats.compute(all.orEmpty(), history.recent(), period)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsState())

    fun setStatsPeriod(period: StatsPeriod) { statsPeriod.value = period }

    /** Gênero mais ouvido nos últimos 30 dias: o destaque da busca vazia. Null sem histórico. */
    val genreOfMonth: StateFlow<Ranked<String>?> = combine(allTracks, history.revision) { all, _ ->
        if (all.isNullOrEmpty()) null
        else Stats.compute(all, history.recent(), StatsPeriod.Mes).topGenres.firstOrNull()
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Retrospectiva: sempre os últimos 30 dias, independente do período escolhido nas estatísticas. */
    val monthStats: StateFlow<StatsState> = combine(allTracks, history.revision) { all, _ ->
        Stats.compute(all.orEmpty(), history.recent(), StatsPeriod.Mes)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsState())

    // ---- Backup ----

    suspend fun exportBackup(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        prefs.edit().commit()
        com.juscelino.sonivell.system.Backup.export(getApplication<Application>(), uri)
    }

    suspend fun restoreBackup(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        com.juscelino.sonivell.system.Backup.restore(getApplication<Application>(), uri)
    }

    // ---- Fila ----

    /** Toca uma coleção (álbum, playlist…) em ordem aleatória. */
    fun playShuffled(tracks: List<Track>) {
        if (tracks.isEmpty()) return
        if (smartMode.value) setSmartMode(false)
        player.play(tracks, tracks.indices.random(), shuffle = true)
    }

    /**
     * Toca um mix "Para o momento" sem mexer no modo escolhido: a lista já vem ordenada pelo
     * SMART (mais parecidas primeiro). Só embaralha se o aleatório comum já estiver ligado.
     */
    fun playMood(tracks: List<Track>) {
        if (tracks.isEmpty()) return
        val shuffle = shuffleMode.value == ShuffleMode.ON
        planningJob?.cancel()
        player.play(tracks, if (shuffle) tracks.indices.random() else 0, shuffle = shuffle)
    }

    fun playNext(tracks: List<Track>) = player.playNext(tracks)
    fun addToQueue(tracks: List<Track>) = player.append(tracks)
    fun removeFromQueue(index: Int) = player.removeItem(index)

    // ---- Playlists ----

    fun tracksOf(playlist: Playlist): List<Track> {
        val byId = allTracks.value.orEmpty().associateBy { it.id }
        return playlist.trackIds.mapNotNull(byId::get)
    }

    fun createPlaylist(name: String, tracks: List<Track> = emptyList(), then: (Long) -> Unit = {}) {
        viewModelScope.launch { then(playlistStore.create(name, tracks.map { it.id })) }
    }

    fun renamePlaylist(id: Long, name: String) { viewModelScope.launch { playlistStore.rename(id, name) } }
    fun deletePlaylist(id: Long) { viewModelScope.launch { playlistStore.delete(id) } }
    fun addToPlaylist(id: Long, tracks: List<Track>) {
        viewModelScope.launch { playlistStore.addTracks(id, tracks.map { it.id }) }
    }
    fun removeFromPlaylist(id: Long, index: Int) { viewModelScope.launch { playlistStore.removeAt(id, index) } }
    fun movePlaylistItem(id: Long, from: Int, to: Int) { viewModelScope.launch { playlistStore.move(id, from, to) } }

    /** A fila atual (inclusive a faixa que está tocando) vira uma playlist. */
    fun saveQueueAsPlaylist(name: String) {
        val byId = allTracks.value.orEmpty().associateBy { it.id }
        val tracks = playerState.value.queue.mapNotNull { it.mediaId.toLongOrNull()?.let(byId::get) }
        createPlaylist(name, tracks)
    }

    /** Exporta como M3U para o arquivo escolhido pelo usuário. Devolve false se não deu. */
    suspend fun exportPlaylist(id: Long, target: Uri): Boolean {
        val playlist = playlists.value.firstOrNull { it.id == id } ?: return false
        val text = M3u.export(tracksOf(playlist))
        return withContext(Dispatchers.IO) {
            runCatching {
                getApplication<Application>().contentResolver.openOutputStream(target, "wt")!!.use {
                    it.write(text.toByteArray())
                }
            }.isSuccess
        }
    }

    /** Importa um M3U; devolve quantas faixas foram encontradas no aparelho (-1 se o arquivo não abriu). */
    suspend fun importPlaylist(source: Uri, name: String): Int {
        val text = withContext(Dispatchers.IO) {
            runCatching {
                getApplication<Application>().contentResolver.openInputStream(source)!!.use {
                    // Com limite: um arquivo enorme não é uma playlist (e levaria à falta de memória).
                    BoundedRead.bytes(it, BoundedRead.PLAYLIST_MAX)?.decodeToString()
                }
            }.getOrNull()
        } ?: return -1
        val ids = M3u.import(text, allTracks.value.orEmpty())
        if (ids.isNotEmpty()) playlistStore.create(name, ids)
        return ids.size
    }

    // ---- Temporizador ----

    fun setSleepTimer(minutes: Int) {
        SleepTimerPrefs.setEndsAt(prefs, System.currentTimeMillis() + minutes * 60_000L)
    }

    fun sleepAtEndOfTrack() {
        val current = playerState.value.current?.mediaId ?: return
        SleepTimerPrefs.setEndOfTrack(prefs, current)
    }

    fun cancelSleepTimer() {
        SleepTimerPrefs.clear(prefs)
    }

    fun onPermissionGranted() {
        player.connect()
        refresh()
    }

    fun refresh() = reload(train = true)

    /** Relê o MediaStore; [train] = treinar o gosto depois (não a cada atualização automática). */
    private fun reload(train: Boolean) {
        viewModelScope.launch {
            // MediaStore fora do ar: fica a lista de antes (antes virava uma biblioteca vazia).
            scanned = repository.loadTracks() ?: if (allTracks.value == null) emptyList() else return@launch
            exhaustedSeedId = null
            _scannedFolders.value = scanned.map { it.folder }.distinct().sortedBy { sortKey(it.substringAfterLast('/')) }
            val tracks = applyLibraryFilter()
            if (smart.isAvailable) {
                smart.analyse(tracks)
                if (train) {
                    // Dá tempo de o motor carregar os vetores já salvos antes de treinar.
                    delay(8_000)
                    maybeTrainTaste()
                }
            }
        }
    }

    // ---- Filtro da biblioteca: áudios curtos e pastas ignoradas ----

    private var scanned: List<Track> = emptyList()
    private val tagOverrides = TagOverrides(app)

    /** Tags como vieram do arquivo (para o editor mostrar e restaurar). */
    fun originalTrack(id: Long): Track? = scanned.firstOrNull { it.id == id }

    fun tagEditOf(id: Long): TagEdit? = tagOverrides.get(id)

    /** Salva a correção de tags (vazia = volta ao original) e atualiza a biblioteca na hora. */
    fun saveTags(id: Long, edit: TagEdit) {
        tagOverrides.put(id, edit)
        applyLibraryFilter()
        // A gravação no disco sai da thread principal (antes travava a tela durante o I/O).
        viewModelScope.launch(Dispatchers.IO) { tagOverrides.save() }
    }

    // ---- Notas (estrelas) ----

    private val _ratings = MutableStateFlow(
        prefs.getString(KEY_RATINGS, null).orEmpty().split(',').mapNotNull { p ->
            val (id, stars) = p.split(':').takeIf { it.size == 2 } ?: return@mapNotNull null
            (id.toLongOrNull() ?: return@mapNotNull null) to (stars.toIntOrNull()?.coerceIn(1, 5) ?: return@mapNotNull null)
        }.toMap()
    )
    val ratings: StateFlow<Map<Long, Int>> = _ratings

    /** 0 apaga a nota. Tocar na mesma estrela de novo também apaga. */
    fun rate(id: Long, stars: Int) {
        val current = _ratings.value[id]
        val next = if (stars <= 0 || stars == current) _ratings.value - id else _ratings.value + (id to stars.coerceIn(1, 5))
        _ratings.value = next
        prefs.edit().putString(KEY_RATINGS, next.entries.joinToString(",") { "${it.key}:${it.value}" }).apply()
    }
    private val _scannedFolders = MutableStateFlow<List<String>>(emptyList())

    /** Todas as pastas com áudio, inclusive as ignoradas (para a lista dos ajustes). */
    val scannedFolders: StateFlow<List<String>> = _scannedFolders

    private fun applyLibraryFilter(): List<Track> {
        // A mesma regra que o serviço usa para abastecer a fila SMART com o app fechado.
        val tracks = visibleLibrary(scanned, tagOverrides, settings.value)
        allTracks.value = tracks
        return tracks
    }

    // ---- Atualização automática: o MediaStore avisa quando algo muda ----

    private var refreshJob: Job? = null
    private val mediaObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            if (!settings.value.autoRefresh || allTracks.value == null) return
            refreshJob?.cancel()
            // Um download ou cópia gera vários avisos seguidos: espera acalmar.
            refreshJob = viewModelScope.launch {
                delay(AUTO_REFRESH_DEBOUNCE_MS)
                reload(train = false)
            }
        }
    }

    fun setQuery(q: String) { query.value = q }
    fun setTab(t: LibraryTab) { tab.value = t }
    fun setSort(order: SortOrder) {
        sort.value = order
        prefs.edit().putInt("sort", order.ordinal).apply()
    }

    fun setGroupSort(target: SortTarget, order: GroupSort) {
        sorts.update {
            when (target) {
                SortTarget.Albuns -> it.copy(albums = order)
                SortTarget.Artistas -> it.copy(artists = order)
                SortTarget.Pastas -> it.copy(folders = order)
                SortTarget.Generos -> it.copy(genres = order)
                SortTarget.Musicas, SortTarget.Playlists -> it
            }
        }
        val key = when (target) {
            SortTarget.Albuns -> "sort_albums"
            SortTarget.Artistas -> "sort_artists"
            SortTarget.Pastas -> "sort_folders"
            SortTarget.Generos -> "sort_genres"
            SortTarget.Musicas, SortTarget.Playlists -> return
        }
        prefs.edit().putInt(key, order.ordinal).apply()
    }

    fun setPlaylistSort(order: PlaylistSort) {
        sorts.update { it.copy(playlists = order) }
        prefs.edit().putInt("sort_playlists", order.ordinal).apply()
    }

    /** Ordem escolhida dentro de cada tipo de coleção ("playlist", "album", "artist"…), salva por tipo. */
    private val _collectionSorts = MutableStateFlow(
        COLLECTION_KINDS.associateWith { kind ->
            val raw = prefs.getString("csort_$kind", null).orEmpty().split(':')
            CollectionSortPref(
                order = CollectionSort.entries.firstOrNull { it.name == raw.getOrNull(0) } ?: CollectionSort.Padrao,
                reversed = raw.getOrNull(1) == "1",
            )
        }
    )
    val collectionSorts: StateFlow<Map<String, CollectionSortPref>> = _collectionSorts.asStateFlow()

    fun setCollectionSort(kind: String, order: CollectionSort) = updateCollectionSort(kind) { it.copy(order = order) }
    fun toggleCollectionReversed(kind: String) = updateCollectionSort(kind) { it.copy(reversed = !it.reversed) }

    private fun updateCollectionSort(kind: String, change: (CollectionSortPref) -> CollectionSortPref) {
        _collectionSorts.update { it + (kind to change(it[kind] ?: CollectionSortPref())) }
        val p = _collectionSorts.value.getValue(kind)
        prefs.edit().putString("csort_$kind", "${p.order.name}:${if (p.reversed) 1 else 0}").apply()
    }

    fun toggleSortReversed(target: SortTarget) {
        sorts.update { it.copy(reversed = if (target in it.reversed) it.reversed - target else it.reversed + target) }
        prefs.edit().putStringSet("sort_reversed", sorts.value.reversed.map { it.name }.toSet()).apply()
    }

    fun cycleSort() {
        sort.update { SortOrder.entries[(it.ordinal + 1) % SortOrder.entries.size] }
        prefs.edit().putInt("sort", sort.value.ordinal).apply()
    }

    fun toggleFavorite(id: Long) {
        _favorites.update { if (id in it) it - id else it + id }
        prefs.edit().putStringSet("favorites", _favorites.value.map { it.toString() }.toSet()).apply()
    }

    fun playAllShuffled() {
        val all = allTracks.value.orEmpty()
        if (all.isEmpty()) return
        if (smartMode.value) playFrom(all, all.indices.random())
        else player.play(all, all.indices.random(), shuffle = true)
    }

    /**
     * Toca [tracks] a partir de [index]. No modo SMART, só a faixa escolhida vem da lista:
     * o resto da fila é montado pelo motor, com músicas que soam parecidas.
     */
    fun playFrom(tracks: List<Track>, index: Int, startPositionMs: Long = 0L) {
        if (!smartMode.value) {
            player.play(tracks, index, startPositionMs = startPositionMs)
            return
        }
        val seed = tracks.getOrNull(index) ?: return
        player.play(listOf(seed), 0, startPositionMs = startPositionMs)
        planningJob?.cancel()
        planningJob = viewModelScope.launch {
            val planned = planSmart(seed, excluding = setOf(seed.id))
            // Se o SMART ainda não tiver dados, segue a lista normal em vez de parar a música.
            player.append(planned.ifEmpty { tracks.drop(index + 1) })
        }
    }

    /** Mix pelo som: fila SMART a partir de [seed], mesmo com o aleatório SMART desligado. */
    fun playMix(seed: Track) {
        player.play(listOf(seed), 0)
        planningJob?.cancel()
        planningJob = viewModelScope.launch {
            player.append(planSmart(seed, excluding = setOf(seed.id)))
        }
    }

    /** Desligado → aleatório → SMART (edição smart) → desligado. */
    fun cycleShuffle() {
        when (shuffleMode.value) {
            ShuffleMode.OFF -> player.setShuffle(true)
            ShuffleMode.ON -> if (smart.isAvailable) {
                player.setShuffle(false)
                setSmartMode(true)
                replanFromCurrent()
            } else {
                player.setShuffle(false)
            }
            ShuffleMode.SMART -> setSmartMode(false)
        }
    }

    /** Botões separados do layout Ondas: liga/desliga o SMART ou o aleatório comum. */
    fun setShuffleMode(mode: ShuffleMode) {
        if (mode == shuffleMode.value) return
        when (mode) {
            ShuffleMode.OFF -> {
                player.setShuffle(false)
                setSmartMode(false)
            }
            ShuffleMode.ON -> {
                setSmartMode(false)
                player.setShuffle(true)
            }
            ShuffleMode.SMART -> if (smart.isAvailable) {
                player.setShuffle(false)
                setSmartMode(true)
                replanFromCurrent()
            }
        }
    }

    private fun setSmartMode(on: Boolean) {
        smartMode.value = on
        prefs.edit().putBoolean("smart_mode", on).apply()
        if (!on) planningJob?.cancel()
    }

    /** Ao ligar o SMART no meio da música, refaz o "a seguir" a partir da faixa atual. */
    private fun replanFromCurrent() {
        val current = currentTrack.value ?: return
        planningJob?.cancel()
        planningJob = viewModelScope.launch {
            val planned = planSmart(current, excluding = setOf(current.id))
            if (planned.isNotEmpty()) player.replaceUpNext(planned)
        }
    }

    private fun onListenFinished(event: ListenEvent, st: PlayerState) {
        // O serviço já gravou a escuta (se o histórico não está pausado); aqui só o treino do gosto.
        if (!settings.value.historyPaused) maybeTrainTaste()
        // Pulou no modo SMART: o motor refaz o "a seguir" levando o pulo em conta, como no
        // LatentJam. (Se uma fila nova já está sendo montada, ela ganha.)
        if (smartMode.value && event.skipped && planningJob?.isActive != true) replanAfterSkip(st)
    }

    private fun replanAfterSkip(st: PlayerState) {
        val queueIds = st.queue.mapNotNull { it.mediaId.toLongOrNull() }
        val currentIndex = st.currentIndex.takeIf { it in queueIds.indices } ?: return
        val byId = allTracks.value.orEmpty().associateBy { it.id }
        val seed = byId[queueIds[currentIndex]] ?: return
        val playedOrCurrent = queueIds.take(currentIndex + 1).toSet()
        planningJob = viewModelScope.launch {
            val ids = smart.continueQueue(
                seed = seed,
                library = recommendable().filter { it.id !in playedOrCurrent },
                length = SMART_PLAN_LENGTH,
                preceding = queueIds.take(currentIndex).takeLast(SMART_PLAN_LENGTH),
                history = history.recent(SMART_HISTORY_LIMIT),
            )
            val planned = personalize(ids.mapNotNull(byId::get), seed)
            noteSmartSeed(planned, seed)
            if (planned.isNotEmpty()) player.replaceUpNext(planned)
        }
    }

    private fun topUpSmartQueue(st: PlayerState) {
        val queueIds = st.queue.mapNotNull { it.mediaId.toLongOrNull() }
        val lastId = queueIds.lastOrNull() ?: return
        val byId = allTracks.value.orEmpty().associateBy { it.id }
        val seed = byId[lastId] ?: return
        if (lastId == exhaustedSeedId) return
        planningJob = viewModelScope.launch {
            val queued = queueIds.toSet()
            val ids = smart.continueQueue(
                seed = seed,
                library = recommendable().filter { it.id !in queued },
                length = SMART_PLAN_LENGTH,
                preceding = queueIds.dropLast(1).takeLast(SMART_PLAN_LENGTH),
                history = history.recent(SMART_HISTORY_LIMIT),
            )
            val more = personalize(ids.mapNotNull(byId::get), seed)
            noteSmartSeed(more, seed)
            if (more.isEmpty()) exhaustedSeedId = lastId
            player.append(more)
        }
    }

    /** Biblioteca sem o que o usuário pediu para não recomendar. */
    private fun recommendable(): List<Track> = allTracks.value.orEmpty().filterNot(recommendations::isBlocked)

    // ---- Playlists inteligentes ----

    val playStats: StateFlow<PlayStats> = history.revision
        .map { PlayStats.from(history.recent()) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlayStats(emptyMap(), emptyMap()))

    val smartPlaylists: StateFlow<List<SmartPlaylist>> = smartPlaylistStore.items
    val smartPlaylistsLoaded: StateFlow<Boolean> = smartPlaylistStore.loadedFlow

    fun saveSmartPlaylist(p: SmartPlaylist, then: (Long) -> Unit = {}) {
        viewModelScope.launch { then(smartPlaylistStore.save(p)) }
    }

    fun deleteSmartPlaylist(id: Long) { viewModelScope.launch { smartPlaylistStore.delete(id) } }

    // ---- Busca pelo estilo (SMART) ----

    @OptIn(kotlinx.coroutines.FlowPreview::class, ExperimentalCoroutinesApi::class)
    val semanticResults: StateFlow<List<Track>> = query
        .debounce(350)
        .mapLatest { q ->
            if (!smart.isAvailable || q.trim().length < 3) emptyList()
            else {
                val byId = allTracks.value.orEmpty().associateBy { it.id }
                smart.semanticSearch(q.trim(), 30).mapNotNull(byId::get)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Faixas de um mix por clima (busca por descrição no SMART), já sem as bloqueadas. */
    suspend fun moodTracks(mood: com.juscelino.sonivell.data.Mood): List<Track> = queryTracks(mood.query)

    /** Faixas que combinam com uma descrição em texto (busca pelo sentido do SMART), sem as bloqueadas. */
    suspend fun queryTracks(query: String): List<Track> {
        if (!smart.isAvailable) return emptyList()
        val byId = allTracks.value.orEmpty().associateBy { it.id }
        val blocked = recommendations.blockedTracks.value
        return smart.semanticSearch(query, 60).filter { it !in blocked }.mapNotNull(byId::get).take(40)
    }

    /** Busca nas letras (pasta de letras e letras embutidas já abertas). */
    @OptIn(kotlinx.coroutines.FlowPreview::class, ExperimentalCoroutinesApi::class)
    val lyricHits: StateFlow<List<com.juscelino.sonivell.data.LyricHit>> = query
        .debounce(400)
        .mapLatest { q ->
            if (q.trim().length < 3) emptyList()
            else lyricsRepo.search(q, allTracks.value.orEmpty())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---- Organizar: duplicatas e metadados ----

    val duplicates: StateFlow<List<DuplicateGroup>> = combine(allTracks, recommendations.notDuplicates) { all, ignored ->
        Organize.duplicates(all.orEmpty(), ignored)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val metadataIssues: StateFlow<MetadataIssues> = allTracks
        .map { Organize.issues(it.orEmpty()) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MetadataIssues())

    // ---- Aviso "tags para arrumar" na Biblioteca ----

    /** Quantas faixas tinham problema quando o aviso foi dispensado; ele volta se aumentar. */
    private val tagBannerDismissedAt = MutableStateFlow(prefs.getInt(KEY_TAG_BANNER_DISMISSED, 0))

    /** Faixas com tags para arrumar, ou 0 quando o aviso não deve aparecer. */
    val tagBannerCount: StateFlow<Int> = combine(metadataIssues, tagBannerDismissedAt) { issues, dismissed ->
        issues.total.takeIf { it > dismissed } ?: 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun dismissTagBanner() {
        val total = metadataIssues.value.total
        tagBannerDismissedAt.value = total
        prefs.edit().putInt(KEY_TAG_BANNER_DISMISSED, total).apply()
    }

    // ---- Boas-vindas (primeiro uso) ----

    private val _showWelcome = MutableStateFlow(false)

    /** Mostra a tela de boas-vindas uma vez, na primeira abertura (quem já ouviu algo não vê). */
    val showWelcome: StateFlow<Boolean> = _showWelcome

    init {
        if (!prefs.getBoolean(KEY_WELCOME_SEEN, false)) {
            viewModelScope.launch(Dispatchers.IO) {
                if (history.recent(1).isNotEmpty()) dismissWelcome() else _showWelcome.value = true
            }
        }
    }

    init {
        runCatching {
            getApplication<Application>().contentResolver.registerContentObserver(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, true, mediaObserver,
            )
        }
        // Mudou o mínimo de duração ou as pastas ignoradas: refaz o filtro sem reler o aparelho.
        viewModelScope.launch {
            settings.map { it.minDurationSec to it.ignoredFolders }.distinctUntilChanged().drop(1).collect {
                if (allTracks.value != null) {
                    val tracks = applyLibraryFilter()
                    if (smart.isAvailable) smart.analyse(tracks)
                }
            }
        }
    }

    // ---- Playlists publicadas para outros apps ----

    init {
        viewModelScope.launch(Dispatchers.IO) {
            combine(settings.map { it.publishPlaylists }.distinctUntilChanged(), playlists, allTracks) { on, lists, all -> Triple(on, lists, all) }
                .collectLatest { (on, lists, all) ->
                    if (all == null) return@collectLatest
                    delay(PUBLISH_DEBOUNCE_MS)
                    val app = getApplication<Application>()
                    if (on) PlaylistPublisher.publish(app, lists, ::tracksOf) else PlaylistPublisher.unpublishAll(app)
                }
        }
    }

    fun dismissWelcome() {
        _showWelcome.value = false
        prefs.edit().putBoolean(KEY_WELCOME_SEEN, true).apply()
    }

    // ---- Atalhos do ícone ----

    private val _pendingShortcut = MutableStateFlow<String?>(null)

    /** Ação pedida por um atalho do ícone, esperando a biblioteca carregar para ser feita. */
    val pendingShortcut: StateFlow<String?> = _pendingShortcut

    fun requestShortcut(action: String) { _pendingShortcut.value = action }
    fun consumeShortcut() { _pendingShortcut.value = null }

    // ---- Buscas recentes ----

    private val _recentSearches = MutableStateFlow(
        prefs.getString(KEY_RECENT_SEARCHES, null)?.split('\n')?.filter { it.isNotBlank() }.orEmpty()
    )
    val recentSearches: StateFlow<List<String>> = _recentSearches

    /** Guarda a busca quando ela levou a algo (tocar, abrir um álbum, um artista…). */
    fun addRecentSearch(query: String) {
        val q = query.trim().replace(Regex("\\s+"), " ")
        if (q.length < 2) return
        val next = (listOf(q) + _recentSearches.value.filterNot { it.equals(q, ignoreCase = true) }).take(MAX_RECENT_SEARCHES)
        _recentSearches.value = next
        prefs.edit().putString(KEY_RECENT_SEARCHES, next.joinToString("\n")).apply()
    }

    fun removeRecentSearch(query: String) {
        val next = _recentSearches.value.filterNot { it == query }
        _recentSearches.value = next
        prefs.edit().putString(KEY_RECENT_SEARCHES, next.joinToString("\n")).apply()
    }

    /**
     * Pede ao Android para apagar os arquivos (o sistema mostra a confirmação).
     * Devolve null quando o aparelho (Android 10 ou anterior) não oferece esse pedido.
     */
    fun deleteRequest(tracks: List<Track>): android.content.IntentSender? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || tracks.isEmpty()) return null
        return MediaStore.createDeleteRequest(getApplication<Application>().contentResolver, tracks.map { it.uri }).intentSender
    }

    private suspend fun planSmart(seed: Track, excluding: Set<Long>): List<Track> {
        val all = allTracks.value.orEmpty()
        val byId = all.associateBy { it.id }
        return smart.startQueue(seed, recommendable(), SMART_PLAN_LENGTH, history.recent(SMART_HISTORY_LIMIT))
            .filter { it !in excluding }
            .mapNotNull(byId::get)
            .let { personalize(it, seed) }
            .also { noteSmartSeed(it, seed) }
    }

    private fun noteSmartSeed(planned: List<Track>, seed: Track) {
        if (planned.isEmpty()) return
        _smartSeeds.update { old ->
            val next = LinkedHashMap(old)
            planned.forEach { next.remove(it.id); next[it.id] = seed.id }
            // Guarda só as mais recentes: o bastante para a fila atual.
            if (next.size > 600) next.keys.take(next.size - 600).forEach(next::remove)
            next
        }
    }

    private companion object {
        const val SMART_PLAN_LENGTH = 25
        const val RETRAIN_EVERY = 15
        const val RETRAIN_AFTER_MS = 24L * 60 * 60 * 1000
        const val SMART_TOP_UP_BELOW = 5
        const val SMART_HISTORY_LIMIT = 2_000
        const val KEY_RECENT_SEARCHES = "recent_searches"
        const val KEY_TAG_BANNER_DISMISSED = "tag_banner_dismissed"
        const val MAX_RECENT_SEARCHES = 8
        const val KEY_WELCOME_SEEN = "welcome_seen"
        const val AUTO_REFRESH_DEBOUNCE_MS = 3_000L
        const val PUBLISH_DEBOUNCE_MS = 2_000L
        const val SEARCH_DEBOUNCE_MS = 150L
        const val KEY_RATINGS = "ratings"
    }

    override fun onCleared() {
        AppUi.closed()
        prefs.unregisterOnSharedPreferenceChangeListener(sleepListener)
        runCatching { getApplication<Application>().contentResolver.unregisterContentObserver(mediaObserver) }
        player.release()
        super.onCleared()
    }
}

/**
 * Ordena álbuns, artistas ou pastas. "Recentes" usa a faixa adicionada por último do grupo; "Ano",
 * o ano mais novo; empates caem no nome. [artist] só conta para álbuns.
 */
private fun <T> sortGroups(
    items: List<T>,
    order: GroupSort,
    reversed: Boolean,
    name: (T) -> String,
    artist: (T) -> String,
    tracks: (T) -> List<Track>,
): List<T> {
    val byName = compareBy(name)
    val cmp: Comparator<T> = when (order) {
        GroupSort.Nome -> byName
        GroupSort.Artista -> compareBy(artist).then(compareByDescending<T> { tracks(it).maxOf { t -> t.year ?: 0 } }).then(byName)
        GroupSort.Ano -> compareByDescending<T> { tracks(it).maxOf { t -> t.year ?: 0 } }.then(byName)
        GroupSort.Recentes -> compareByDescending<T> { tracks(it).maxOf { t -> t.dateAdded } }.then(byName)
        GroupSort.Faixas -> compareByDescending<T> { tracks(it).size }.then(byName)
    }
    return items.sortedWith(if (reversed) cmp.reversed() else cmp)
}

/** Tipos de coleção com ordem própria salva. */
val COLLECTION_KINDS = listOf("playlist", "smart", "auto", "album", "artist", "genre", "folder")

/**
 * Posições (na lista original) das faixas de uma coleção na ordem escolhida. Com [CollectionSort.Padrao]
 * é a ordem da própria coleção; "Ordem inversa" vira qualquer uma de cabeça para baixo.
 */
fun collectionOrder(tracks: List<Track>, pref: CollectionSortPref): List<Int> {
    val keys = com.juscelino.sonivell.data.SortKeys()
    val idx = tracks.indices.toList()
    val sorted = when (pref.order) {
        CollectionSort.Padrao -> idx
        CollectionSort.Titulo -> idx.sortedBy { keys.of(tracks[it].title) }
        CollectionSort.Artista -> idx.sortedWith(compareBy({ keys.of(tracks[it].artist) }, { keys.of(tracks[it].album) }, { tracks[it].discNumber ?: 0 }, { tracks[it].trackNumber ?: 0 }))
        CollectionSort.Album -> idx.sortedWith(compareBy({ keys.of(tracks[it].album) }, { tracks[it].discNumber ?: 0 }, { tracks[it].trackNumber ?: 0 }, { keys.of(tracks[it].title) }))
        CollectionSort.Duracao -> idx.sortedByDescending { tracks[it].durationMs }
        CollectionSort.Ano -> idx.sortedWith(compareByDescending<Int> { tracks[it].year ?: 0 }.thenBy { keys.of(tracks[it].album) })
        CollectionSort.Recentes -> idx.sortedByDescending { tracks[it].dateAdded }
    }
    return if (pref.reversed) sorted.asReversed() else sorted
}
