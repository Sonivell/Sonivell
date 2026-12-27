package com.juscelino.sonivell.ui

import com.juscelino.sonivell.ui.components.corDaCapa
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import com.juscelino.sonivell.R
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.res.pluralStringResource
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.juscelino.sonivell.data.Playlist
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.update.BlocoDeAtualizacao
import com.juscelino.sonivell.ui.collection.CollectionActions
import android.os.Build
import androidx.activity.result.IntentSenderRequest
import com.juscelino.sonivell.data.RuleField
import com.juscelino.sonivell.data.RuleOp
import com.juscelino.sonivell.data.SmartPlaylist
import com.juscelino.sonivell.data.SmartPlaylists
import com.juscelino.sonivell.data.SmartRule
import com.juscelino.sonivell.ui.organize.OrganizeActions
import com.juscelino.sonivell.ui.organize.OrganizeScreen
import com.juscelino.sonivell.ui.smartlist.SmartEditorActions
import com.juscelino.sonivell.ui.smartlist.SmartPlaylistEditor
import com.juscelino.sonivell.ui.lyrics.LyricsActions
import com.juscelino.sonivell.ui.lyrics.LyricsScreen
import com.juscelino.sonivell.ui.settings.EqualizerActions
import com.juscelino.sonivell.ui.settings.EqualizerScreen
import com.juscelino.sonivell.ui.settings.SettingsActions
import com.juscelino.sonivell.ui.settings.SettingsScreen
import com.juscelino.sonivell.ui.settings.StatsScreen
import com.juscelino.sonivell.ui.collection.CollectionScreen
import com.juscelino.sonivell.ui.components.AddToPlaylistSheet
import com.juscelino.sonivell.ui.components.ConfirmDialog
import com.juscelino.sonivell.ui.components.MenuOption
import com.juscelino.sonivell.ui.components.NameDialog
import com.juscelino.sonivell.ui.components.OptionsSheet
import com.juscelino.sonivell.ui.components.TrackHeader
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.juscelino.sonivell.MainViewModel
import com.juscelino.sonivell.ShuffleMode
import com.juscelino.sonivell.playback.toTrack
import com.juscelino.sonivell.ui.sonivell.MiniPlayerSonivell
import com.juscelino.sonivell.ui.sonivell.SvAnalysisScreen
import com.juscelino.sonivell.ui.sonivell.SvFlowScreen
import com.juscelino.sonivell.ui.sonivell.SvHomeScreen
import com.juscelino.sonivell.ui.sonivell.SvProfileScreen
import com.juscelino.sonivell.ui.library.LibraryActions
import com.juscelino.sonivell.ui.library.LibraryMode
import com.juscelino.sonivell.ui.library.AbaBiblioteca
import com.juscelino.sonivell.ui.library.BibliotecaScreen
import com.juscelino.sonivell.ui.library.ExplorarScreen
import com.juscelino.sonivell.ui.collection.TipoColecao
import com.juscelino.sonivell.ui.components.AvisoRapido
import com.juscelino.sonivell.ui.components.Folha
import com.juscelino.sonivell.ui.components.MenuDaFolha
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.theme.Titulos
import com.juscelino.sonivell.ui.components.FolhaTemporizador
import com.juscelino.sonivell.ui.nowplaying.BlocoPorQue
import com.juscelino.sonivell.ui.nowplaying.PorQueTocou
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.smart.SMART_EDITION
import com.juscelino.sonivell.system.AppShortcuts
import com.juscelino.sonivell.ui.extras.CarModeScreen
import com.juscelino.sonivell.ui.extras.RetroScreen
import com.juscelino.sonivell.ui.extras.TagEditorScreen
import com.juscelino.sonivell.system.Backup
import com.juscelino.sonivell.data.CustomCovers
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.juscelino.sonivell.system.Ringtones
import com.juscelino.sonivell.ui.components.miniPlayerGestures
import com.juscelino.sonivell.ui.components.AbaBloco
import com.juscelino.sonivell.ui.components.BarraAbas
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.nowplaying.NowPlayingActions
import com.juscelino.sonivell.ui.nowplaying.NowPlayingScreenVidro
import com.juscelino.sonivell.ui.nowplaying.rememberSpatialLabel
import com.juscelino.sonivell.ui.nowplaying.PlayReason
import com.juscelino.sonivell.data.formatDuration
import com.juscelino.sonivell.data.sortKey
import com.juscelino.sonivell.ui.queue.QueueActions
import com.juscelino.sonivell.ui.queue.QueueScreen
import com.juscelino.sonivell.ui.theme.SonivellTheme
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "inicio"
    const val SEARCH = "buscar"
    const val LIBRARY = "biblioteca"
    const val PLAYER = "player"
    const val QUEUE = "fila"
    const val ALBUM = "album/{id}"
    const val ARTIST = "artista/{name}"
    const val GENRE = "genero/{name}"
    const val FOLDER = "pasta/{path}"
    const val PLAYLIST = "playlist/{id}"
    const val SETTINGS = "ajustes"
    const val EQUALIZER = "equalizador"
    const val STATS = "estatisticas"
    const val LYRICS = "letra"
    const val AUTO = "auto/{key}"
    const val SMARTLIST = "inteligente/{id}"
    const val SMART_EDIT = "inteligente-editar/{id}"
    const val ORGANIZE = "organizar"
    const val CAR = "carro"
    const val TAGS = "tags/{id}"
    const val RETRO = "retrospectiva"
    // Tema Sonivell
    const val PROFILE = "perfil"
    const val SV_FLOW = "sv-flow"
    const val SV_ANALYSIS = "sv-analise"
    fun tags(id: Long) = "tags/$id"
    fun auto(key: String) = "auto/$key"
    fun smartlist(id: Long) = "inteligente/$id"
    fun smartEdit(id: Long) = "inteligente-editar/$id"
    /** Telas de coleção: mostram o mini player e a barra de navegação. */
    val COLLECTIONS = setOf(ALBUM, ARTIST, GENRE, FOLDER, PLAYLIST, AUTO, SMARTLIST, SMART_EDIT, ORGANIZE)

    fun album(id: Long) = "album/$id"
    fun artist(name: String) = "artista/" + Uri.encode(name)
    fun genre(name: String) = "genero/" + Uri.encode(name)
    fun folder(path: String) = "pasta/" + Uri.encode(path)
    fun playlist(id: Long) = "playlist/$id"
}

/** As quatro abas, na ordem da barra. */
private val abas = listOf(Routes.HOME, Routes.SEARCH, Routes.LIBRARY, Routes.PROFILE)

private fun audioPermission() =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO
    else Manifest.permission.READ_EXTERNAL_STORAGE

@Composable
fun SonivellApp(vm: MainViewModel) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission()) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permanentlyDenied by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val ok = result[audioPermission()] == true
        granted = ok
        if (!ok) {
            val activity = context as? android.app.Activity
            permanentlyDenied = activity != null && !activity.shouldShowRequestPermissionRationale(audioPermission())
        }
    }
    val requestPermissions = {
        val perms = buildList {
            add(audioPermission())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        launcher.launch(perms.toTypedArray())
    }
    val openAppSettings = {
        runCatching {
            context.startActivity(
                Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            )
        }
        Unit
    }

    // Quem libera a permissão nas configurações volta para cá: o Android não avisa, então confere de novo.
    LifecycleResumeEffect(Unit) {
        if (!granted) granted = ContextCompat.checkSelfPermission(context, audioPermission()) == PackageManager.PERMISSION_GRANTED
        onPauseOrDispose { }
    }

    LaunchedEffect(granted) {
        if (granted) {
            permanentlyDenied = false
            vm.onPermissionGranted()
        }
    }

    if (!granted) {
        PermissionScreen(
            permanentlyDenied = permanentlyDenied,
            onRequest = requestPermissions,
            onOpenSettings = openAppSettings,
        )
    } else {
        val showWelcome by vm.showWelcome.collectAsStateWithLifecycle()
        Box(Modifier.fillMaxSize()) {
            MainContent(vm)
            if (showWelcome) {
                val library by vm.library.collectAsStateWithLifecycle()
                val smartProgress by vm.smartProgress.collectAsStateWithLifecycle()
                WelcomeScreen(
                    trackCount = library.allTracks.size,
                    loading = library.loading,
                    smartAvailable = SMART_EDITION,
                    progress = smartProgress,
                    onDone = vm::dismissWelcome,
                )
            }
        }
    }
}

/** De onde o menu de uma faixa foi aberto: muda as opções (remover da fila, da playlist…). */
private sealed interface MenuContext {
    data object None : MenuContext
    data class Queue(val index: Int) : MenuContext
    data class InPlaylist(val playlistId: Long, val storeIndex: Int) : MenuContext
}

/** O que a tela de uma coleção mostra. */
private data class CollectionData(
    val title: String,
    /** "Playlist", "Gênero"…: o começo da linha embaixo do nome. */
    val subtitle: String?,
    val tracks: List<Track>,
    /** Só playlists: índice de cada faixa exibida na lista salva (faixas sumidas ficam de fora). */
    val storeIndices: List<Int>? = null,
    val playlist: Playlist? = null,
    /** Playlist inteligente (regras), quando for o caso. */
    val smart: SmartPlaylist? = null,
    /** Automática (sem edição): oferece "Salvar como playlist". */
    val automatic: Boolean = false,
    /** Tipo para a ordem salva: "playlist", "smart", "auto", "album", "artist", "genre", "folder". */
    val kind: String = "album",
    /** Coleção sem capa própria: o ícone e a cor do cabeçalho. */
    val auto: String? = null,
)

/** O cabeçalho de cada coleção. */
@Composable
private fun CollectionData.tipo(): TipoColecao {
    val icons = SonivellTheme.icons
    return when (kind) {
        "album" -> TipoColecao.Album
        "artist" -> TipoColecao.Artista
        "smart" -> TipoColecao.Simbolo(icons.smartFilled, Bloco.Lilas, subtitle)
        "folder" -> TipoColecao.Simbolo(icons.folderFilled, Bloco.Ceu, subtitle)
        "auto" -> when (auto) {
            "curtidas" -> TipoColecao.Simbolo(icons.liked, Bloco.Pessego)
            "mais-ouvidas" -> TipoColecao.Simbolo(icons.trendUpFilled, Bloco.Lilas)
            "recentes" -> TipoColecao.Simbolo(icons.add, Bloco.Gelo)
            "menos-ouvidas" -> TipoColecao.Simbolo(icons.trendDown, Bloco.Ceu)
            "nunca-tocadas" -> TipoColecao.Simbolo(icons.musicNoteFilled, Bloco.Menta)
            "bem-avaliadas" -> TipoColecao.Simbolo(icons.starFilled, null)
            "ouvidas-recentemente" -> TipoColecao.Simbolo(icons.historyFilled, Bloco.Ceu)
            else -> TipoColecao.Simbolo(icons.calendarFilled, null)
        }
        else -> TipoColecao.Capas(subtitle)
    }
}

/** "Fundo com a capa": puxa o fundo das telas para a cor da música que está tocando; os cartões ficam como são. */
@Composable
private fun ComFundoDaCapa(track: Track?, ligado: Boolean, conteudo: @Composable () -> Unit) {
    val c = LocalBlocos.current
    val fundo = if (ligado && track != null) lerp(c.fundo, corDaCapa(track, animar = false), if (c.escuro) 0.14f else 0.22f) else c.fundo
    CompositionLocalProvider(LocalBlocos provides if (fundo == c.fundo) c else c.copy(fundo = fundo), content = conteudo)
}

@Composable
private fun MainContent(vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val tocando by vm.currentTrack.collectAsStateWithLifecycle()
    ComFundoDaCapa(tocando, settings.artBackdrop) { Telas(vm) }
}

@Composable
private fun Telas(vm: MainViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    // library = resultados do Explorar (com a busca); browse = a biblioteca inteira, para o resto do app.
    val library by vm.library.collectAsStateWithLifecycle()
    val browse by vm.browse.collectAsStateWithLifecycle()
    val collectionSorts by vm.collectionSorts.collectAsStateWithLifecycle()
    val player by vm.playerState.collectAsStateWithLifecycle()
    val current by vm.currentTrack.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val shuffleMode by vm.shuffleMode.collectAsStateWithLifecycle()
    val smartProgress by vm.smartProgress.collectAsStateWithLifecycle()
    val forYou by vm.forYou.collectAsStateWithLifecycle()
    val genreOfMonth by vm.genreOfMonth.collectAsStateWithLifecycle()
    val recentSearches by vm.recentSearches.collectAsStateWithLifecycle()
    val scannedFolders by vm.scannedFolders.collectAsStateWithLifecycle()
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    val playlistsLoaded by vm.playlistsLoaded.collectAsStateWithLifecycle()
    val sleepTimer by vm.sleepTimer.collectAsStateWithLifecycle()

    val defaultSource = stringResource(R.string.nav_library)
    var source by rememberSaveable { mutableStateOf(defaultSource) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val res = context.resources
    fun toast(text: String) { scope.launch { snackbar.showSnackbar(text) } }
    val shuffleSource = stringResource(R.string.source_shuffle)

    // ---- Estado dos menus e diálogos ----
    var menuFor by remember { mutableStateOf<Pair<Track, MenuContext>?>(null) }
    var addToPlaylist by remember { mutableStateOf<List<Track>?>(null) }
    var newPlaylistWith by remember { mutableStateOf<List<Track>?>(null) }
    var collectionMenu by remember { mutableStateOf<CollectionData?>(null) }
    var renaming by remember { mutableStateOf<Playlist?>(null) }
    var deleting by remember { mutableStateOf<Playlist?>(null) }
    var playerMenu by remember { mutableStateOf(false) }
    var timerSheet by remember { mutableStateOf(false) }
    var saveQueue by remember { mutableStateOf(false) }
    var importUri by remember { mutableStateOf<Uri?>(null) }
    var importName by remember { mutableStateOf("") }
    var exportId by remember { mutableStateOf<Long?>(null) }
    var confirmClearHistory by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    val settings by vm.settings.collectAsStateWithLifecycle()
    val smartSeeds by vm.smartSeeds.collectAsStateWithLifecycle()
    val tasteStatus by vm.tasteStatus.collectAsStateWithLifecycle()
    val tasteBoosts by vm.tasteBoosts.collectAsStateWithLifecycle()
    // Por que a faixa atual está tocando: linha "por que" do Ondas e "Por que tocou" no menu do player.
    val playReason = remember(current, smartSeeds, tasteBoosts, shuffleMode, library.allTracks) {
        val t = current
        val seed = t?.let { smartSeeds[it.id] }?.let { id -> library.allTracks.firstOrNull { it.id == id } }
        when {
            t == null -> PlayReason.Chosen
            seed != null && seed.id != t.id -> PlayReason.Smart(seed, tasteBoosts[t.id])
            smartSeeds.values.contains(t.id) -> PlayReason.MixStart
            shuffleMode == ShuffleMode.ON -> PlayReason.Shuffle
            else -> PlayReason.Chosen
        }
    }
    var whySheet by remember { mutableStateOf(false) }
    // As quatro abas no formato da barra do Sonivell (usada também pelo Ondas e pelo Essencial).
    val icons = SonivellTheme.icons
    // Aba da biblioteca aberta por um cartão do Início (0 Todas, 1 Músicas, 2 Álbuns, 3 Artistas, 4 Gêneros, 5 Pastas).
    var svLibraryTab by rememberSaveable { mutableIntStateOf(0) }
    var focarBusca by remember { mutableStateOf(false) }
    var criando by remember { mutableStateOf(false) }
    var restoringBackup by remember { mutableStateOf(false) }
    val equalizer by vm.equalizer.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val monthStats by vm.monthStats.collectAsStateWithLifecycle()
    val ratings by vm.ratings.collectAsStateWithLifecycle()
    var confirmRestore by remember { mutableStateOf<Uri?>(null) }
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) scope.launch {
            toast(res.getString(if (vm.exportBackup(uri)) R.string.backup_done else R.string.backup_failed))
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) confirmRestore = uri
    }
    var coverFor by remember { mutableStateOf<Long?>(null) }
    val coverLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val albumId = coverFor
        if (uri != null && albumId != null) scope.launch {
            val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { CustomCovers.set(context, albumId, uri) }
            toast(res.getString(if (ok) R.string.cover_changed else R.string.cover_failed))
        }
        coverFor = null
    }
    val historyExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            toast(res.getString(if (vm.exportHistory(uri)) R.string.history_exported else R.string.export_failed))
        }
    }
    val smartPlaylists by vm.smartPlaylists.collectAsStateWithLifecycle()
    val smartPlaylistsLoaded by vm.smartPlaylistsLoaded.collectAsStateWithLifecycle()
    val semanticResults by vm.semanticResults.collectAsStateWithLifecycle()
    val lyricHits by vm.lyricHits.collectAsStateWithLifecycle()
    val duplicates by vm.duplicates.collectAsStateWithLifecycle()
    val metadataIssues by vm.metadataIssues.collectAsStateWithLifecycle()
    val playStats by vm.playStats.collectAsStateWithLifecycle()
    val blockedTracks by vm.recommendations.blockedTracks.collectAsStateWithLifecycle()
    val blockedArtists by vm.recommendations.blockedArtists.collectAsStateWithLifecycle()
    var deletingSmart by remember { mutableStateOf<SmartPlaylist?>(null) }
    val deleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            vm.refresh()
            toast(res.getString(R.string.copies_deleted))
        }
    }
    val lyricsState by vm.lyrics.collectAsStateWithLifecycle()
    val lyricsOffset by vm.lyricsOffset.collectAsStateWithLifecycle()
    val lyricsFolderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setLyricsFolder(uri)
    }
    val versionName = remember {
        // "1.2.0", sem o "-smart" da edição: a versão é uma só para tudo.
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty().removeSuffix("-smart")
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/x-mpegurl")) { uri ->
        val id = exportId
        if (uri != null && id != null) scope.launch {
            toast(res.getString(if (vm.exportPlaylist(id, uri)) R.string.exported else R.string.export_failed))
        }
        exportId = null
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            importName = displayName(context, uri)?.substringBeforeLast('.').orEmpty()
            importUri = uri
        }
    }

    fun openAlbum(id: Long) = nav.navigate(Routes.album(id))
    fun openArtist(name: String) = nav.navigate(Routes.artist(name))
    fun share(track: Track) {
        val send = Intent(Intent.ACTION_SEND)
            .setType(track.mimeType ?: "audio/*")
            .putExtra(Intent.EXTRA_STREAM, track.uri)
            .putExtra(Intent.EXTRA_TITLE, "${track.artist} - ${track.title}")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { context.startActivity(Intent.createChooser(send, res.getString(R.string.share_chooser))) }
    }

    // Uma busca que levou a algo (tocar, abrir) vira "busca recente".
    val commitSearch: () -> Unit = { if (route == Routes.SEARCH && library.query.isNotBlank()) vm.addRecentSearch(library.query) }
    val libraryActions = LibraryActions(
        onQuery = vm::setQuery,
        onTab = vm::setTab,
        onSort = vm::cycleSort,
        onSetSort = vm::setSort,
        onSetGroupSort = vm::setGroupSort,
        onToggleSortReversed = vm::toggleSortReversed,
        onSetPlaylistSort = vm::setPlaylistSort,
        onRefresh = vm::refresh,
        onPlay = { tracks, index, src ->
            commitSearch()
            // "Tocando de" mostra a origem real (coleção, álbum, Seu Flow de hoje), nunca o motor.
            source = src
            vm.playFrom(tracks, index)
        },
        onPlayMix = { seed ->
            source = res.getString(R.string.fy_mix_of, seed.artist)
            vm.playMix(seed)
        },
        onPlayMood = if (!vm.smart.isAvailable) null else { mood ->
            scope.launch {
                val tracks = vm.moodTracks(mood)
                if (tracks.isEmpty()) toast(res.getString(R.string.mood_empty))
                else {
                    source = res.getString(mood.label)
                    vm.playMood(tracks)
                }
            }
        },
        onShuffleAll = {
            source = shuffleSource
            vm.playAllShuffled()
        },
        onTrackMenu = { menuFor = it to MenuContext.None },
        onOpenAlbum = { commitSearch(); openAlbum(it) },
        onOpenArtist = { commitSearch(); openArtist(it) },
        onOpenGenre = { commitSearch(); nav.navigate(Routes.genre(it)) },
        onOpenFolder = { nav.navigate(Routes.folder(it)) },
        onOpenPlaylist = { commitSearch(); nav.navigate(Routes.playlist(it)) },
        onNewPlaylist = { newPlaylistWith = emptyList() },
        onCreate = { criando = true },
        onPlaylistMenu = { p ->
            val porId = library.allTracks.associateBy { it.id }
            collectionMenu = CollectionData(p.name, null, p.trackIds.mapNotNull(porId::get), playlist = p, kind = "playlist")
        },
        onSmartPlaylistMenu = { p ->
            collectionMenu = CollectionData(p.name, null, SmartPlaylists.evaluate(p, library.allTracks, playStats, favorites), smart = p, kind = "smart")
        },
        onImportPlaylist = { importLauncher.launch(arrayOf("*/*")) },
        onOpenSettings = { nav.navigate(Routes.SETTINGS) },
        onOpenAuto = { nav.navigate(Routes.auto(it)) },
        onOpenSmartPlaylist = { nav.navigate(Routes.smartlist(it)) },
        onNewSmartPlaylist = { nav.navigate(Routes.smartEdit(0)) },
        onResume = { t, pos ->
            source = res.getString(R.string.nav_home)
            vm.playFrom(listOf(t), 0, startPositionMs = pos)
        },
        onOpenSearch = {
            focarBusca = true
            nav.navigate(Routes.SEARCH) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        onOpenOrganize = { nav.navigate(Routes.ORGANIZE) },
        onRemoveRecentSearch = vm::removeRecentSearch,
        onPlayLyric = { hit ->
            commitSearch()
            source = res.getString(R.string.search_in_lyrics)
            vm.playFrom(listOf(hit.track), 0, startPositionMs = ((hit.timeMs ?: 0L) - 1_500L).coerceAtLeast(0L))
        },
        onDismissTagBanner = vm::dismissTagBanner,
    )

    // Atalhos do ícone: esperam a biblioteca carregar e então fazem a ação.
    val pendingShortcut by vm.pendingShortcut.collectAsStateWithLifecycle()
    LaunchedEffect(pendingShortcut, library.loading) {
        val action = pendingShortcut ?: return@LaunchedEffect
        if (library.loading) return@LaunchedEffect
        when (action) {
            AppShortcuts.ACTION_MIX_NOW -> {
                val mix = forYou.thisHour
                if (mix.isNotEmpty()) {
                    source = res.getString(R.string.shortcut_mix_now)
                    vm.playFrom(mix, 0)
                } else libraryActions.onShuffleAll()
            }
            AppShortcuts.ACTION_SHUFFLE -> libraryActions.onShuffleAll()
            AppShortcuts.ACTION_LIKED -> nav.navigate(Routes.auto("curtidas"))
            AppShortcuts.ACTION_SEARCH -> libraryActions.onOpenSearch()
            AppShortcuts.ACTION_CAR -> nav.navigate(Routes.CAR)
        }
        vm.consumeShortcut()
    }

    val chromeRoutes = remember {
        abas.toSet() + Routes.COLLECTIONS +
            setOf(Routes.SETTINGS, Routes.EQUALIZER, Routes.STATS, Routes.PROFILE, Routes.SV_FLOW, Routes.SV_ANALYSIS)
    }
    // No visual novo o Flow ocupa a tela toda, sem a barra de baixo.
    val showChrome = route in chromeRoutes && route != Routes.SV_FLOW
    val tabRoutes = remember { abas.toSet() }
    var lastTab by rememberSaveable { mutableStateOf(Routes.HOME) }
    LaunchedEffect(route) { if (route != null && route in tabRoutes) lastTab = route }
    val goToTab: (String) -> Unit = { r ->
        nav.navigate(r) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val fullScreenRoutes = remember { setOf(Routes.PLAYER, Routes.QUEUE, Routes.LYRICS, Routes.CAR) }
    // Telas que cuidam do próprio topo: as que tocam a cor até a barra de status e as de tela cheia.
    val topoProprio = remember {
        fullScreenRoutes + setOf(Routes.SV_FLOW, Routes.ALBUM, Routes.ARTIST, Routes.GENRE, Routes.FOLDER, Routes.PLAYLIST, Routes.AUTO, Routes.SMARTLIST, Routes.RETRO)
    }

    Scaffold(
        containerColor = LocalBlocos.current.fundo,
        snackbarHost = { SnackbarHost(snackbar) { AvisoRapido(it.visuals.message) } },
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            if (showChrome) {
                // Em telas internas (coleção, Ajustes…) a aba de origem continua acesa.
                val abaAtual = if (route in tabRoutes) route else lastTab
                BarraDeBaixo(
                    faixa = current?.let { t ->
                        {
                            Box(Modifier.miniPlayerGestures(onNext = { vm.player.next() }, onPrevious = { vm.player.previous() }, onOpen = { nav.navigate(Routes.PLAYER) })) {
                                val posMs by vm.positionMs.collectAsStateWithLifecycle()
                                MiniPlayerSonivell(
                                    track = t,
                                    isPlaying = player.isPlaying,
                                    progress = if (player.durationMs > 0) posMs.toFloat() / player.durationMs else 0f,
                                    onOpen = { nav.navigate(Routes.PLAYER) },
                                    onTogglePlay = vm.player::togglePlay,
                                    onNext = { vm.player.next() },
                                )
                            }
                        }
                    },
                    abaAtual = abaAtual,
                    onAbrir = goToTab,
                )
            }
        },
    ) { padding ->
        val listPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding())

        @Composable
        fun Collection(data: CollectionData?) {
            if (data == null) {
                LaunchedEffect(Unit) { nav.popBackStack() }
                return
            }
            val playlist = data.playlist
            // Ordem escolhida para este tipo de coleção; [order] leva cada posição exibida à original.
            // Álbum e artista têm a ordem do disco; só as outras deixam escolher.
            val ordena = data.kind != "album" && data.kind != "artist"
            val sortPref = collectionSorts[data.kind]?.takeIf { ordena } ?: com.juscelino.sonivell.CollectionSortPref()
            val order = remember(data.tracks, sortPref) { com.juscelino.sonivell.collectionOrder(data.tracks, sortPref) }
            val shown = remember(data.tracks, order) { order.map { data.tracks[it] } }
            CollectionScreen(
                title = data.title,
                tipo = data.tipo(),
                tracks = shown,
                currentId = current?.id,
                contentPadding = listPadding,
                emptyText = if (playlist != null) stringResource(R.string.playlist_empty) else null,
                actions = CollectionActions(
                    onBack = { nav.popBackStack() },
                    onPlay = { index ->
                        source = data.title
                        vm.playFrom(shown, index)
                    },
                    onShuffle = {
                        source = data.title
                        vm.playShuffled(shown)
                    },
                    onTrackMenu = { track, index ->
                        val ctx = if (playlist != null && data.storeIndices != null) {
                            MenuContext.InPlaylist(playlist.id, data.storeIndices[order[index]])
                        } else MenuContext.None
                        menuFor = track to ctx
                    },
                    onMore = { collectionMenu = data.copy(tracks = shown) },
                    // Arrastar só faz sentido na ordem da própria playlist.
                    onMove = if (playlist == null || data.storeIndices == null || !sortPref.isDefault) null else { from, to ->
                        vm.movePlaylistItem(playlist.id, data.storeIndices[from], data.storeIndices[to])
                    },
                    sort = sortPref.takeIf { ordena },
                    onOpenAlbum = { openAlbum(it) },
                    onSort = { vm.setCollectionSort(data.kind, it) },
                    onToggleReversed = { vm.toggleCollectionReversed(data.kind) },
                ),
            )
        }

        Box(Modifier.fillMaxSize()) {
            NavHost(
                navController = nav,
                startDestination = Routes.HOME,
                modifier = Modifier.fillMaxSize(),
                enterTransition = { fadeIn(tween(180)) },
                exitTransition = { fadeOut(tween(180)) },
            ) {
                listOf(
                    Routes.HOME to LibraryMode.Inicio,
                    Routes.SEARCH to LibraryMode.Buscar,
                    Routes.LIBRARY to LibraryMode.Biblioteca,
                ).forEach { (r, mode) ->
                    composable(r) {
                        // Só o Explorar tem campo de busca; Início e Biblioteca mostram tudo.
                        val modeState = if (mode == LibraryMode.Buscar) library else browse
                        when (mode) {
                            LibraryMode.Inicio -> {
                                SvHomeScreen(
                                    contentPadding = listPadding,
                                    state = modeState,
                                    favoritesCount = remember(favorites, library.allTracks) { library.allTracks.count { it.id in favorites } },
                                    mixSeeds = forYou.mixSeeds,
                                    smartAvailable = SMART_EDITION,
                                    smartProgress = smartProgress,
                                    onOpenAuto = libraryActions.onOpenAuto,
                                    onPlayMix = libraryActions.onPlayMix,
                                    onOpenFlow = { nav.navigate(Routes.SV_FLOW) },
                                    onOpenAnalysis = { nav.navigate(Routes.SV_ANALYSIS) },
                                    continueTrack = forYou.unfinished.firstOrNull(),
                                    continueAtMs = forYou.unfinished.firstOrNull()?.let { forYou.resumeAtMs[it.id] } ?: 0L,
                                    onResume = libraryActions.onResume,
                                    currentId = current?.id,
                                    onOpenAlbum = libraryActions.onOpenAlbum,
                                    onPlayMood = libraryActions.onPlayMood,
                                )
                            }
                            LibraryMode.Buscar -> ExplorarScreen(
                                state = modeState, currentId = current?.id, contentPadding = listPadding,
                                actions = libraryActions.copy(onOpenGenres = { svLibraryTab = AbaBiblioteca.GENEROS; goToTab(Routes.LIBRARY) }),
                                playlists = playlists, semanticResults = semanticResults, lyricHits = lyricHits,
                                genreOfMonth = genreOfMonth, recentSearches = recentSearches,
                                focar = focarBusca, onFocado = { focarBusca = false },
                            )
                            LibraryMode.Biblioteca -> BibliotecaScreen(
                                state = modeState, favorites = favorites, currentId = current?.id, playlists = playlists, smartPlaylists = smartPlaylists,
                                contentPadding = listPadding, actions = libraryActions,
                                tab = svLibraryTab, onTab = { svLibraryTab = it },
                            )
                        }
                    }
                }

                // Perfil: a mesma aba em todos os estilos, com Ajustes como último item.
                composable(Routes.PROFILE) {
                    SvProfileScreen(
                        trackCount = library.allTracks.size,
                        artistCount = browse.artists.size,
                        monthListenedMs = monthStats.listenedMs,
                        smartAvailable = SMART_EDITION,
                        analysed = smartProgress.analysed,
                        analysisTotal = smartProgress.total,
                        contentPadding = listPadding,
                        onStats = { nav.navigate(Routes.STATS) },
                        onRetro = { nav.navigate(Routes.RETRO) },
                        onSettings = { nav.navigate(Routes.SETTINGS) },
                        onAnalysis = { nav.navigate(Routes.SV_ANALYSIS) },
                    )
                }
                composable(Routes.SV_FLOW) {
                    SvFlowScreen(
                        forYou = forYou,
                        allTracks = library.allTracks,
                        contentPadding = listPadding,
                        onBack = { nav.popBackStack() },
                        onPlay = { tracks, index -> libraryActions.onPlay(tracks, index, res.getString(R.string.sv_flow_title)) },
                        onResume = libraryActions.onResume,
                        onTrackMenu = libraryActions.onTrackMenu,
                        onCustomize = { nav.navigate(Routes.SETTINGS) },
                    )
                }
                if (SMART_EDITION) composable(Routes.SV_ANALYSIS) {
                    SvAnalysisScreen(
                        progress = smartProgress,
                        contentPadding = listPadding,
                        onBack = { nav.popBackStack() },
                    )
                }

                composable(Routes.ALBUM, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id")
                    val tracks = remember(library.allTracks, id) {
                        library.allTracks.filter { it.albumId == id }
                            .sortedWith(compareBy({ it.discNumber ?: 0 }, { it.trackNumber ?: 0 }, { sortKey(it.title) }))
                    }
                    Collection(tracks.firstOrNull()?.let { CollectionData(it.album, null, tracks, kind = "album") })
                }
                composable(Routes.ARTIST) { entry ->
                    val name = entry.arguments?.getString("name")
                    val tracks = remember(library.allTracks, name) {
                        library.allTracks.filter { it.artist == name }
                            .sortedWith(compareBy({ sortKey(it.album) }, { it.discNumber ?: 0 }, { it.trackNumber ?: 0 }))
                    }
                    Collection(if (name == null || tracks.isEmpty()) null else CollectionData(name, null, tracks, kind = "artist"))
                }
                composable(Routes.GENRE) { entry ->
                    val name = entry.arguments?.getString("name")
                    val genre = browse.genres.firstOrNull { it.name.equals(name, ignoreCase = true) }
                    Collection(genre?.let { CollectionData(it.name, stringResource(R.string.kind_genre_label), it.tracks, kind = "genre") })
                }
                composable(Routes.FOLDER) { entry ->
                    val path = entry.arguments?.getString("path")
                    val folder = browse.folders.firstOrNull { it.path == path }
                    Collection(folder?.let { CollectionData(it.name, null, it.tracks, kind = "folder") })
                }
                composable(Routes.PLAYLIST, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id")
                    val playlist = playlists.firstOrNull { it.id == id }
                    val byId = remember(library.allTracks) { library.allTracks.associateBy { it.id } }
                    val data = playlist?.let { p ->
                        val shown = p.trackIds.withIndex().mapNotNull { (i, tid) -> byId[tid]?.let { i to it } }
                        CollectionData(
                            title = p.name,
                            subtitle = stringResource(R.string.kind_playlist_label),
                            tracks = shown.map { it.second },
                            storeIndices = shown.map { it.first },
                            playlist = p,
                            kind = "playlist",
                        )
                    }
                    // Enquanto as playlists carregam, não volta da tela.
                    if (data == null && !playlistsLoaded) return@composable
                    Collection(data)
                }

                composable(Routes.AUTO) { entry ->
                    val key = entry.arguments?.getString("key").orEmpty()
                    val all = library.allTracks
                    val (title, tracks) = when {
                        key.startsWith("decada-") -> {
                            val start = key.removePrefix("decada-").toIntOrNull() ?: 0
                            val label = if (start in 1900..1999) (start % 100).toString() else start.toString()
                            stringResource(R.string.decade_label, label) to SmartPlaylists.decade(all, start)
                        }
                        key == "bem-avaliadas" -> stringResource(R.string.auto_top_rated) to all
                            .filter { (ratings[it.id] ?: 0) >= 4 }
                            .sortedByDescending { ratings[it.id] ?: 0 }
                        else -> {
                            val kind = when (key) {
                                "mais-ouvidas" -> SmartPlaylists.Builtin.MaisOuvidas to R.string.auto_most
                                "menos-ouvidas" -> SmartPlaylists.Builtin.MenosOuvidas to R.string.auto_least
                                "nunca-tocadas" -> SmartPlaylists.Builtin.NuncaTocadas to R.string.auto_never
                                "recentes" -> SmartPlaylists.Builtin.Recentes to R.string.auto_recent_added
                                "ouvidas-recentemente" -> SmartPlaylists.Builtin.OuvidasRecentemente to R.string.auto_recent_played
                                else -> SmartPlaylists.Builtin.Curtidas to R.string.source_liked
                            }
                            stringResource(kind.second) to SmartPlaylists.builtin(kind.first, all, playStats, favorites)
                        }
                    }
                    Collection(CollectionData(title, null, tracks, automatic = true, kind = "auto", auto = key))
                }
                composable(Routes.SMARTLIST, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id")
                    val sp = smartPlaylists.firstOrNull { it.id == id }
                    if (sp == null && !smartPlaylistsLoaded) return@composable
                    Collection(sp?.let {
                        CollectionData(it.name, stringResource(R.string.kind_smart_label), SmartPlaylists.evaluate(it, library.allTracks, playStats, favorites), smart = it, kind = "smart")
                    })
                }
                composable(Routes.SMART_EDIT, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    // Editando uma que já existe: espera carregar, senão o rascunho começaria vazio.
                    if (id > 0 && !smartPlaylistsLoaded) return@composable
                    val existing = smartPlaylists.firstOrNull { it.id == id }
                    val previa = remember(library.allTracks, playStats, favorites) {
                        { p: SmartPlaylist -> SmartPlaylists.evaluate(p, library.allTracks, playStats, favorites).size }
                    }
                    val initial = existing ?: SmartPlaylist(0, "", listOf(SmartRule(RuleField.Genero, RuleOp.Contem)))
                    SmartPlaylistEditor(
                        initial = initial,
                        contentPadding = listPadding,
                        actions = SmartEditorActions(
                            onBack = { nav.popBackStack() },
                            onSave = { p ->
                                vm.saveSmartPlaylist(p) { newId ->
                                    nav.popBackStack()
                                    if (existing == null) nav.navigate(Routes.smartlist(newId))
                                }
                            },
                            onDelete = existing?.let { e -> { deletingSmart = e } },
                            preview = previa,
                        ),
                    )
                }
                composable(Routes.CAR) {
                    val t = current
                    CarModeScreen(
                        track = t,
                        isPlaying = player.isPlaying,
                        liked = t != null && t.id in favorites,
                        onPrevious = { vm.player.previous() },
                        onTogglePlay = vm.player::togglePlay,
                        onNext = { vm.player.next() },
                        onLike = { t?.let { vm.toggleFavorite(it.id) } },
                        onMixNow = { vm.requestShortcut(AppShortcuts.ACTION_MIX_NOW) },
                        onExit = { nav.popBackStack() },
                    )
                }
                composable(Routes.TAGS, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    val original = remember(id) { vm.originalTrack(id) }
                    if (original == null) {
                        LaunchedEffect(Unit) { nav.popBackStack() }
                    } else {
                        TagEditorScreen(
                            original = original,
                            current = remember(id) { vm.tagEditOf(id) },
                            contentPadding = listPadding,
                            onSave = { edit ->
                                vm.saveTags(id, edit)
                                toast(res.getString(if (edit.isEmpty) R.string.tags_restored else R.string.tags_saved))
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }
                }
                composable(Routes.RETRO) {
                    RetroScreen(
                        stats = monthStats,
                        contentPadding = listPadding,
                        onBack = { nav.popBackStack() },
                        onPlayTop = {
                            val top = monthStats.topTracks.map { it.item }
                            if (top.isNotEmpty()) {
                                source = res.getString(R.string.retro_title)
                                vm.playFrom(top, 0)
                            }
                        },
                    )
                }
                composable(Routes.ORGANIZE) {
                    OrganizeScreen(
                        duplicates = duplicates,
                        issues = metadataIssues,
                        canDelete = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R,
                        contentPadding = listPadding,
                        actions = OrganizeActions(
                            onBack = { nav.popBackStack() },
                            onDeleteCopies = { copies ->
                                vm.deleteRequest(copies)?.let { deleteLauncher.launch(IntentSenderRequest.Builder(it).build()) }
                            },
                            onNotDuplicate = { vm.recommendations.markNotDuplicate(it.key) },
                            onPlay = { t -> vm.playFrom(listOf(t), 0) },
                            onResetIgnored = vm.recommendations::clearNotDuplicates,
                            onEdit = { t -> nav.navigate(Routes.tags(t.id)) },
                        ),
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        smartAvailable = SMART_EDITION,
                        versionName = versionName,
                        contentPadding = listPadding,
                        actions = SettingsActions(
                            onBack = { nav.popBackStack() },
                            onUpdate = vm::updateSettings,
                            onOpenEqualizer = { nav.navigate(Routes.EQUALIZER) },
                            onRefreshLibrary = vm::refresh,
                            onClearHistory = { confirmClearHistory = true },
                            onExportHistory = { historyExportLauncher.launch("sonivell-historico.csv") },
                            onReset = { confirmReset = true },
                            onPickLyricsFolder = { lyricsFolderLauncher.launch(null) },
                            onOpenOrganize = { nav.navigate(Routes.ORGANIZE) },
                            onOpenCarMode = { nav.navigate(Routes.CAR) },
                            onBackup = { backupLauncher.launch("sonivell-backup.zip") },
                            onRestore = { restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                            onUnblockTrack = { vm.recommendations.blockTrack(it, false) },
                            onUnblockArtist = { vm.recommendations.blockArtist(it, false) },
                            onRetrainTaste = { vm.maybeTrainTaste(force = true) },
                            onForgetTaste = vm::forgetTaste,
                        ),
                        tasteStatus = tasteStatus,
                        blockedTracks = library.allTracks.filter { it.id in blockedTracks },
                        blockedArtists = blockedArtists.sorted(),
                        folders = scannedFolders,
                        folderCounts = remember(library.allTracks) { library.allTracks.groupingBy { it.folder }.eachCount() },
                        monthPlays = monthStats.plays,
                        atualizacao = {
                            val estado by vm.atualizador.estado.collectAsStateWithLifecycle()
                            BlocoDeAtualizacao(estado, vm.atualizador::buscar, vm.atualizador::baixar, vm.atualizador::instalar, vm.atualizador::cancelar)
                        },
                    )
                }
                composable(Routes.EQUALIZER) {
                    LaunchedEffect(Unit) { vm.refreshEqualizer() }
                    EqualizerScreen(
                        state = equalizer,
                        contentPadding = listPadding,
                        actions = EqualizerActions(
                            onBack = { nav.popBackStack() },
                            onEnabled = { vm.setEqualizer(enabled = it) },
                            onLevels = { levels, preset ->
                                // Mexer numa banda liga o equalizador: o efeito aparece na hora.
                                vm.setEqualizer(enabled = true, levels = levels, preset = preset, customLevels = preset == null)
                            },
                            onBass = { vm.setEqualizer(enabled = true, bass = it) },
                        ),
                    )
                }
                composable(Routes.STATS) {
                    StatsScreen(
                        stats = stats,
                        contentPadding = listPadding,
                        onBack = { nav.popBackStack() },
                        onPeriod = vm::setStatsPeriod,
                        onRetro = { nav.navigate(Routes.RETRO) },
                        capaDoArtista = { nome -> library.allTracks.firstOrNull { it.artist == nome } },
                        capaDoGenero = { nome -> browse.genres.firstOrNull { it.name.equals(nome, ignoreCase = true) }?.tracks?.firstOrNull() },
                        onPlayTrack = { t ->
                            source = res.getString(R.string.stats)
                            vm.playFrom(listOf(t), 0)
                        },
                    )
                }

                composable(
                    Routes.PLAYER,
                    enterTransition = { slideInVertically(tween(280)) { it } },
                    popExitTransition = { slideOutVertically(tween(250)) { it } },
                ) {
                    val t = current
                    if (t == null) {
                        LaunchedEffect(Unit) { nav.popBackStack() }
                    } else {
                        val npActions = NowPlayingActions(
                            onClose = { nav.popBackStack() },
                            onMore = { playerMenu = true },
                            onTogglePlay = vm.player::togglePlay,
                            onNext = { vm.player.next() },
                            onPrevious = { vm.player.previous() },
                            onSeek = vm.player::seekTo,
                            onShuffle = vm::cycleShuffle,
                            onRepeat = vm.player::cycleRepeat,
                            onFavorite = { vm.toggleFavorite(t.id) },
                            onLyrics = { nav.navigate(Routes.LYRICS) },
                            onQueue = { nav.navigate(Routes.QUEUE) },
                            onSleepTimer = { timerSheet = true },
                            onSetShuffle = vm::setShuffleMode,
                        )
                        val posMs by vm.positionMs.collectAsStateWithLifecycle()
                        val spatialLabel = rememberSpatialLabel(player.audio, settings.spatial, settings.systemSpatial)
                        NowPlayingScreenVidro(
                            track = t, state = player.copy(positionMs = posMs), shuffleMode = shuffleMode, smartAvailable = SMART_EDITION,
                            isFavorite = t.id in favorites, sourceLabel = source, actions = npActions,
                            visualizer = settings.visualizer, spatialLabel = spatialLabel,
                        )
                    }
                }

                composable(
                    Routes.LYRICS,
                    enterTransition = { slideInVertically(tween(280)) { it } },
                    popExitTransition = { slideOutVertically(tween(250)) { it } },
                ) {
                    val t = current
                    if (t == null) {
                        LaunchedEffect(Unit) { nav.popBackStack() }
                    } else {
                        val posMs by vm.positionMs.collectAsStateWithLifecycle()
                        LyricsScreen(
                            track = t,
                            state = lyricsState,
                            positionMs = posMs,
                            offsetMs = lyricsOffset,
                            hasFolder = vm.hasLyricsFolder,
                            durationMs = player.durationMs.takeIf { it > 0 } ?: t.durationMs,
                            isPlaying = player.isPlaying,
                            actions = LyricsActions(
                                onTogglePlay = vm.player::togglePlay,
                                onNext = { vm.player.next() },
                                onPrevious = { vm.player.previous() },
                                onClose = { nav.popBackStack() },
                                onSeek = vm.player::seekTo,
                                onOffset = vm::shiftLyrics,
                                onPickFolder = { lyricsFolderLauncher.launch(null) },
                            ),
                        )
                    }
                }

                composable(
                    Routes.QUEUE,
                    enterTransition = { slideInVertically(tween(280)) { it } },
                    popExitTransition = { slideOutVertically(tween(250)) { it } },
                ) {
                    val byId = remember(library.allTracks) { library.allTracks.associateBy { it.id } }
                    val upNext = player.upNext.map { iv ->
                        IndexedValue(iv.index, byId[iv.value.mediaId.toLongOrNull()] ?: iv.value.toTrack(context))
                    }
                    QueueScreen(
                        current = current,
                        upNext = upNext,
                        shuffle = shuffleMode == ShuffleMode.ON,
                        smart = SMART_EDITION && shuffleMode == ShuffleMode.SMART,
                        isPlaying = player.isPlaying,
                        actions = QueueActions(
                            onClose = { nav.popBackStack() },
                            onTogglePlay = vm.player::togglePlay,
                            onClear = vm.player::clearUpNext,
                            onPlayAt = vm.player::playAt,
                            onMove = vm.player::moveItem,
                            onShuffle = vm::cycleShuffle,
                            onSavePlaylist = { saveQueue = true },
                            onItemMenu = { track, index -> menuFor = track to MenuContext.Queue(index) },
                        ),
                    )
                }
            }
        }

        // As listas começam abaixo da barra de status (listPadding), mas ao rolar passavam por baixo
        // dela, com os ícones do sistema por cima de capas e títulos. Uma faixa em vidro no tom do tema
        // cobre essa área em todas as telas que rolam; o player, a fila, a letra e o modo carro cuidam
        // da própria área de cima e ficam de fora.
        if (route != null && route !in topoProprio) {
            Box(
                Modifier.fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(LocalBlocos.current.fundo),
            )
        }
    }

    // ---- Menus ----

    menuFor?.let { (track, ctx) ->
        val liked = track.id in favorites
        val options = buildList {
            add(MenuOption(SonivellTheme.icons.playNext, stringResource(R.string.play_next)) {
                vm.playNext(listOf(track)); toast(res.getString(R.string.added_next))
            })
            add(MenuOption(SonivellTheme.icons.queue, stringResource(R.string.add_to_queue)) {
                vm.addToQueue(listOf(track)); toast(res.getString(R.string.added_to_queue))
            })
            add(MenuOption(SonivellTheme.icons.addToPlaylist, stringResource(R.string.add_to_playlist), abre = true) {
                addToPlaylist = listOf(track)
            })
            when (ctx) {
                is MenuContext.Queue -> add(MenuOption(SonivellTheme.icons.removeItem, stringResource(R.string.remove_from_queue)) {
                    vm.removeFromQueue(ctx.index)
                })
                is MenuContext.InPlaylist -> add(MenuOption(SonivellTheme.icons.removeItem, stringResource(R.string.remove_from_playlist)) {
                    vm.removeFromPlaylist(ctx.playlistId, ctx.storeIndex)
                })
                MenuContext.None -> Unit
            }
            add(MenuOption(SonivellTheme.icons.album, stringResource(R.string.go_to_album), abre = true) { openAlbum(track.albumId) })
            add(MenuOption(SonivellTheme.icons.artist, stringResource(R.string.go_to_artist), abre = true) { openArtist(track.artist) })
            add(MenuOption(SonivellTheme.icons.share, stringResource(R.string.share)) { share(track) })
            add(MenuOption(SonivellTheme.icons.tag, stringResource(R.string.tags_edit), abre = true) { nav.navigate(Routes.tags(track.id)) })
            add(MenuOption(SonivellTheme.icons.image, stringResource(R.string.cover_change)) {
                coverFor = track.albumId
                coverLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            })
            if (CustomCovers.has(track.albumId)) {
                add(MenuOption(SonivellTheme.icons.imageRemove, stringResource(R.string.cover_remove)) {
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        CustomCovers.clear(track.albumId)
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            toast(res.getString(R.string.cover_removed))
                        }
                    }
                })
            }
            add(MenuOption(SonivellTheme.icons.ringtone, stringResource(R.string.set_ringtone)) {
                if (Ringtones.canWrite(context)) {
                    scope.launch {
                        val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Ringtones.setAsRingtone(context, track) }
                        toast(res.getString(if (ok) R.string.ringtone_set else R.string.ringtone_failed))
                    }
                } else {
                    toast(res.getString(R.string.ringtone_permission))
                    runCatching { context.startActivity(Ringtones.permissionIntent(context)) }
                }
            })
            val trackBlocked = track.id in blockedTracks
            add(MenuOption(SonivellTheme.icons.block, stringResource(if (trackBlocked) R.string.recommend_again else R.string.dont_recommend)) {
                vm.recommendations.blockTrack(track.id, !trackBlocked)
            })
            if (track.rawArtist != null && track.artist !in blockedArtists) {
                add(MenuOption(SonivellTheme.icons.blockArtist, stringResource(R.string.dont_recommend_artist, track.artist)) {
                    vm.recommendations.blockArtist(track.artist, true)
                })
            }
        }
        OptionsSheet(options, onDismiss = { menuFor = null }, header = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TrackHeader(track, liked = liked) { vm.toggleFavorite(track.id) }
                StarRow(ratings[track.id] ?: 0) { vm.rate(track.id, it) }
            }
        })
    }

    collectionMenu?.let { data ->
        val playlist = data.playlist
        val options = buildList {
            add(MenuOption(SonivellTheme.icons.playNext, stringResource(R.string.play_next)) {
                vm.playNext(data.tracks); toast(res.getString(R.string.added_next))
            })
            add(MenuOption(SonivellTheme.icons.queue, stringResource(R.string.add_to_queue)) {
                vm.addToQueue(data.tracks); toast(res.getString(R.string.added_to_queue))
            })
            val smart = data.smart
            if (smart != null) {
                add(MenuOption(SonivellTheme.icons.rules, stringResource(R.string.edit_rules)) { nav.navigate(Routes.smartEdit(smart.id)) })
            }
            if (smart != null || data.automatic) {
                add(MenuOption(SonivellTheme.icons.save, stringResource(R.string.save_as_playlist)) { newPlaylistWith = data.tracks })
            }
            if (smart != null) {
                add(MenuOption(SonivellTheme.icons.delete, stringResource(R.string.delete)) { deletingSmart = smart })
            }
            if (playlist == null) {
                add(MenuOption(SonivellTheme.icons.addToPlaylist, stringResource(R.string.add_to_playlist), abre = true) {
                    addToPlaylist = data.tracks
                })
            } else {
                add(MenuOption(SonivellTheme.icons.edit, stringResource(R.string.rename)) { renaming = playlist })
                add(MenuOption(SonivellTheme.icons.export, stringResource(R.string.export_playlist)) {
                    exportId = playlist.id
                    exportLauncher.launch("${playlist.name}.m3u")
                })
                add(MenuOption(SonivellTheme.icons.delete, stringResource(R.string.delete)) { deleting = playlist })
            }
        }
        OptionsSheet(options, onDismiss = { collectionMenu = null })
    }

    if (playerMenu) {
        val playing = current
        if (playing == null) LaunchedEffect(Unit) { playerMenu = false }
        playing?.let { track ->
            // Temporizador com o estado à direita; "Por que tocou" saiu do rodapé do player para cá.
            val timerState = when {
                sleepTimer.endOfTrack -> stringResource(R.string.timer_end_of_track_short)
                sleepTimer.endsAtMs != null -> formatDuration((sleepTimer.endsAtMs!! - System.currentTimeMillis()).coerceAtLeast(0L))
                else -> stringResource(R.string.timer_state_off)
            }
            val options = listOfNotNull(
                MenuOption(SonivellTheme.icons.sleep, stringResource(R.string.sleep_timer), value = timerState, abre = true) { timerSheet = true },
                MenuOption(SonivellTheme.icons.addToPlaylist, stringResource(R.string.add_to_playlist), abre = true) { addToPlaylist = listOf(track) },
                MenuOption(SonivellTheme.icons.album, stringResource(R.string.go_to_album), abre = true) { openAlbum(track.albumId) },
                MenuOption(SonivellTheme.icons.artist, stringResource(R.string.go_to_artist), abre = true) { openArtist(track.artist) },
                MenuOption(SonivellTheme.icons.share, stringResource(R.string.share)) { share(track) },
            )
            Folha({ playerMenu = false }) {
                MenuDaFolha(options, { playerMenu = false }) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        TrackHeader(track, album = false)
                        // Explica as escolhas do Smart: só na edição que tem o motor.
                        if (SMART_EDITION) BlocoPorQue(playReason, source) { playerMenu = false; whySheet = true }
                    }
                }
            }
        }
    }

    if (SMART_EDITION && whySheet) {
        val playing = current
        if (playing == null) LaunchedEffect(Unit) { whySheet = false }
        else Folha({ whySheet = false }) { PorQueTocou(playing, playReason, source) { whySheet = false } }
    }

    if (timerSheet) {
        val resta = sleepTimer.endsAtMs?.let { (it - System.currentTimeMillis()).coerceAtLeast(0L) }
        // Qual dos quatro tempos foi o escolhido: o menor em que ainda cabe o que falta.
        val escolhido = resta?.let { r -> listOf(15, 30, 45, 60).firstOrNull { r <= it * 60_000L } }
        FolhaTemporizador(
            estado = resta?.let { stringResource(R.string.timer_left, formatDuration(it)) },
            minutos = escolhido,
            aoFim = sleepTimer.endOfTrack,
            onMinutos = vm::setSleepTimer,
            onAoFim = vm::sleepAtEndOfTrack,
            onDesligar = vm::cancelSleepTimer,
            onDismiss = { timerSheet = false },
        )
    }

    if (criando) {
        OptionsSheet(
            listOf(
                MenuOption(SonivellTheme.icons.addToPlaylist, stringResource(R.string.new_playlist)) { newPlaylistWith = emptyList() },
                MenuOption(SonivellTheme.icons.smart, stringResource(R.string.new_smart_playlist), abre = true) { nav.navigate(Routes.smartEdit(0)) },
                MenuOption(SonivellTheme.icons.folderOpen, stringResource(R.string.import_playlist), abre = true) { importLauncher.launch(arrayOf("*/*")) },
            ),
            onDismiss = { criando = false },
            header = { Titulo(stringResource(R.string.create_title), Titulos.folha) },
        )
    }

    addToPlaylist?.let { tracks ->
        val porId = remember(library.allTracks) { library.allTracks.associateBy { it.id } }
        AddToPlaylistSheet(
            faixas = tracks,
            playlists = playlists,
            capa = { p -> p.trackIds.firstNotNullOfOrNull(porId::get) },
            onPick = { p ->
                vm.addToPlaylist(p.id, tracks)
                toast(res.getString(R.string.added_to_playlist, p.name))
            },
            onNew = { newPlaylistWith = tracks },
            onDismiss = { addToPlaylist = null },
        )
    }

    // ---- Diálogos ----

    newPlaylistWith?.let { tracks ->
        NameDialog(
            title = stringResource(R.string.new_playlist),
            confirmLabel = stringResource(R.string.create),
            onConfirm = { name ->
                vm.createPlaylist(name, tracks)
                toast(res.getString(R.string.playlist_created, name))
            },
            onDismiss = { newPlaylistWith = null },
        )
    }

    if (saveQueue) {
        NameDialog(
            title = stringResource(R.string.save_queue_title),
            confirmLabel = stringResource(R.string.create),
            onConfirm = { name ->
                vm.saveQueueAsPlaylist(name)
                toast(res.getString(R.string.playlist_created, name))
            },
            onDismiss = { saveQueue = false },
        )
    }

    renaming?.let { p ->
        NameDialog(
            title = stringResource(R.string.rename),
            initial = p.name,
            onConfirm = { vm.renamePlaylist(p.id, it) },
            onDismiss = { renaming = null },
        )
    }

    deleting?.let { p ->
        ConfirmDialog(
            title = stringResource(R.string.delete_playlist_title),
            message = stringResource(R.string.delete_playlist_message, p.name),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = {
                vm.deletePlaylist(p.id)
                if (route == Routes.PLAYLIST) nav.popBackStack()
            },
            onDismiss = { deleting = null },
        )
    }

    deletingSmart?.let { sp ->
        ConfirmDialog(
            title = stringResource(R.string.delete_playlist_title),
            message = stringResource(R.string.delete_playlist_message, sp.name),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = {
                vm.deleteSmartPlaylist(sp.id)
                if (route == Routes.SMARTLIST || route == Routes.SMART_EDIT) nav.popBackStack()
            },
            onDismiss = { deletingSmart = null },
        )
    }

    if (confirmClearHistory) {
        ConfirmDialog(
            title = stringResource(R.string.clear_history_title),
            message = stringResource(R.string.clear_history_message),
            confirmLabel = stringResource(R.string.clear),
            onConfirm = { vm.clearHistory(); toast(res.getString(R.string.history_cleared)) },
            onDismiss = { confirmClearHistory = false },
        )
    }

    confirmRestore?.let { uri ->
        ConfirmDialog(
            title = stringResource(R.string.backup_restore),
            message = stringResource(R.string.backup_restore_confirm),
            confirmLabel = stringResource(R.string.restore),
            onConfirm = {
                if (restoringBackup) return@ConfirmDialog
                restoringBackup = true
                toast(res.getString(R.string.backup_restoring))
                scope.launch {
                    val ok = vm.restoreBackup(uri)
                    restoringBackup = false
                    if (ok) Backup.restart(context)
                    else toast(res.getString(R.string.backup_invalid))
                }
            },
            onDismiss = { confirmRestore = null },
        )
    }

    if (confirmReset) {
        ConfirmDialog(
            title = stringResource(R.string.reset_title),
            message = stringResource(R.string.reset_message),
            confirmLabel = stringResource(R.string.restore),
            onConfirm = vm::resetSettings,
            onDismiss = { confirmReset = false },
        )
    }

    importUri?.let { uri ->
        NameDialog(
            title = stringResource(R.string.import_playlist),
            initial = importName,
            confirmLabel = stringResource(R.string.create),
            onConfirm = { name ->
                scope.launch {
                    val count = vm.importPlaylist(uri, name)
                    toast(
                        when {
                            count < 0 -> res.getString(R.string.import_failed)
                            count == 0 -> res.getString(R.string.import_none)
                            else -> res.getQuantityString(R.plurals.imported_count, count, count)
                        }
                    )
                }
            },
            onDismiss = { importUri = null },
        )
    }
}

/** Nome do arquivo escolhido pelo usuário (para sugerir o nome da playlist importada). */
private fun displayName(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    }
}.getOrNull()

/** Navegação do layout Clássica (1.0): aba ativa na cor de destaque. */
/**
 * Barra de baixo do visual novo: o mini player na cor da capa e as quatro abas direto no fundo, sem
 * cartão, vidro ou sombra.
 */
@Composable
private fun BarraDeBaixo(faixa: (@Composable () -> Unit)?, abaAtual: String?, onAbrir: (String) -> Unit) {
    val icons = SonivellTheme.icons
    val abas = listOf(
        AbaBloco(Routes.HOME, stringResource(R.string.nav_home), icons.home, icons.homeActive),
        // A lupa é sempre em traço.
        AbaBloco(Routes.SEARCH, stringResource(R.string.nav_explore), icons.search, icons.search),
        AbaBloco(Routes.LIBRARY, stringResource(R.string.nav_library), icons.books, icons.booksActive),
        AbaBloco(Routes.PROFILE, stringResource(R.string.nav_profile), icons.profile, icons.profileActive),
    )
    Column(
        Modifier
            .fillMaxWidth()
            .background(LocalBlocos.current.fundo)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = Medidas.larguraMaxima).padding(horizontal = 12.dp)) {
            faixa?.let { Box(Modifier.padding(top = 8.dp)) { it() } }
            BarraAbas(abaAtual, abas, onAbrir)
        }
    }
}

/** Nota de 1 a 5 estrelas; tocar na estrela marcada apaga a nota. */
@Composable
private fun StarRow(stars: Int, onRate: (Int) -> Unit) {
    val c = SonivellTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        (1..5).forEach { n ->
            val on = n <= stars
            val label = pluralStringResource(R.plurals.rating_stars, n, n)
            Box(
                Modifier
                    .size(Medidas.toque)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClickLabel = label) { onRate(n) }
                    .semantics {
                        contentDescription = label
                        selected = on
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (on) SonivellTheme.icons.starFilled else SonivellTheme.icons.star, null, Modifier.size(26.dp), tint = if (on) c.textPrimary else c.textSecondary)
            }
        }
    }
}
