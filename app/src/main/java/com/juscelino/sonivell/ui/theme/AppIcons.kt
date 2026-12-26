package com.juscelino.sonivell.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.smart.SMART_EDITION

/**
 * Estilo dos ícones: o peso do traço do Phosphor (phosphoricons.com), que cada layout escolhe,
 * ou o Fluent UI System Icons, ligado em Aparência. Os nomes das constantes ficam os de antes
 * para a escolha salva continuar valendo.
 */
enum class IconStyle {
    /** Phosphor Light: traço fino. */
    FINO,

    /** Phosphor Bold: traço grosso. */
    ARREDONDADO,

    /** Phosphor Regular: o peso padrão. */
    TRACO,

    /** Fluent UI System Icons (Microsoft): Regular nas linhas, Filled nos estados ativos. */
    FLUENT,
}

/**
 * Ícones do app por função, não por desenho: as telas pedem `icons.pause`, e o estilo
 * escolhido decide qual vetor aparece. Os `*Active` são a versão do estado selecionado.
 */
@Immutable
class SonivellIcons(
    val back: ImageVector,
    val close: ImageVector,
    val check: ImageVector,
    val add: ImageVector,
    val remove: ImageVector,
    val search: ImageVector,
    val searchActive: ImageVector,
    val settings: ImageVector,
    val more: ImageVector,
    val moreHoriz: ImageVector,
    val collapse: ImageVector,
    val openMenu: ImageVector,
    val chevron: ImageVector,
    val play: ImageVector,
    val pause: ImageVector,
    val skipPrevious: ImageVector,
    val skipNext: ImageVector,
    val shuffle: ImageVector,
    val smart: ImageVector,
    /** Cheio: dentro de bloco e de quadradinho. */
    val smartFilled: ImageVector,
    val repeat: ImageVector,
    val repeatOne: ImageVector,
    val like: ImageVector,
    val liked: ImageVector,
    val queue: ImageVector,
    val playNext: ImageVector,
    val addToPlaylist: ImageVector,
    val removeItem: ImageVector,
    val dragHandle: ImageVector,
    val album: ImageVector,
    val artist: ImageVector,
    val genre: ImageVector,
    val folder: ImageVector,
    val folderOpen: ImageVector,
    val folderOpenFilled: ImageVector,
    val share: ImageVector,
    val edit: ImageVector,
    val delete: ImageVector,
    val export: ImageVector,
    val sleep: ImageVector,
    val timer: ImageVector,
    val timerOff: ImageVector,
    val musicNote: ImageVector,
    val lyrics: ImageVector,
    val lyricsFilled: ImageVector,
    /** Aspas: o atalho da letra no player. */
    val quotes: ImageVector,
    val nowPlaying: ImageVector,
    val device: ImageVector,
    val volumeUp: ImageVector,
    val volumeDown: ImageVector,
    val sort: ImageVector,
    val home: ImageVector,
    val homeActive: ImageVector,
    val library: ImageVector,
    val libraryActive: ImageVector,
    /** Biblioteca do visual novo: os livros. */
    val books: ImageVector,
    val booksActive: ImageVector,
    /** Aba Para você: a onda do Sonivell, igual em todos os estilos. */
    val forYou: ImageVector,
    val forYouActive: ImageVector,
    /** Alternar a Biblioteca entre grade e lista. */
    val grid: ImageVector,
    val list: ImageVector,
    /** Aba Perfil. */
    val profile: ImageVector,
    val profileActive: ImageVector,
    /** Coleções automáticas e atalhos do Para você. */
    val trendUp: ImageVector,
    val trendUpFilled: ImageVector,
    val trendDown: ImageVector,
    val fresh: ImageVector,
    val recent: ImageVector,
    val star: ImageVector,
    val starFilled: ImageVector,
    /** Menu da faixa e da coleção. */
    val image: ImageVector,
    val imageRemove: ImageVector,
    val ringtone: ImageVector,
    val block: ImageVector,
    val blockArtist: ImageVector,
    val rules: ImageVector,
    val save: ImageVector,
    /** Linhas da tela de Ajustes. */
    val appearance: ImageVector,
    val car: ImageVector,
    val playback: ImageVector,
    val transitions: ImageVector,
    val history: ImageVector,
    val backup: ImageVector,
    val info: ImageVector,
    /** Cheios: dentro de bloco, de quadradinho e de botão. */
    val tag: ImageVector,
    val tagFilled: ImageVector,
    val questionFilled: ImageVector,
    val lockFilled: ImageVector,
    val calendarFilled: ImageVector,
    val headphonesFilled: ImageVector,
    val stackFilled: ImageVector,
    val refreshFilled: ImageVector,
    val checkCircleFilled: ImageVector,
    val downloadFilled: ImageVector,
    val folderFilled: ImageVector,
    val appearanceFilled: ImageVector,
    val carFilled: ImageVector,
    val nowPlayingFilled: ImageVector,
    val equalizerFilled: ImageVector,
    val historyFilled: ImageVector,
    val saveFilled: ImageVector,
    val infoFilled: ImageVector,
    val quotesFilled: ImageVector,
    val sleepFilled: ImageVector,
    val settingsFilled: ImageVector,
    val shareFilled: ImageVector,
    val deleteFilled: ImageVector,
    val musicNoteFilled: ImageVector,
)

/** Peso do Phosphor de cada estilo e a espessura da onda que combina com ele. */
private enum class Weight(val wave: Float, val waveActive: Float) {
    LIGHT(1.3f, 2.1f),
    REGULAR(1.6f, 2.4f),
    BOLD(2.2f, 2.8f),
}

private fun PhosphorPath.at(w: Weight): String = when (w) {
    Weight.LIGHT -> light
    Weight.REGULAR -> regular
    Weight.BOLD -> bold
}

/** Monta um vetor a partir de um caminho do Phosphor (viewBox 0 0 256 256, área cheia). */
private fun vector(name: String, path: String, autoMirror: Boolean = false): ImageVector =
    ImageVector.Builder(
        name = "Phosphor.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 256f,
        viewportHeight = 256f,
        autoMirror = autoMirror,
    )
        .addPath(pathData = addPathNodes(path), fill = SolidColor(Color.Black))
        .build()

/**
 * O conjunto inteiro num peso. Estados ativos (aba atual, curtida, estrela marcada) e os
 * controles de reprodução usam o Fill do Phosphor, como num player: cheios leem melhor.
 */
private fun phosphorIcons(w: Weight): SonivellIcons {
    val P = Phosphor
    fun line(name: String, p: PhosphorPath, autoMirror: Boolean = false) = vector("${w.name}.$name", p.at(w), autoMirror)
    fun solid(name: String, p: PhosphorPath) = vector("Fill.$name", p.fill)
    return SonivellIcons(
        back = line("back", P.ArrowLeft, autoMirror = true),
        close = line("close", P.X),
        check = line("check", P.Check),
        add = line("add", P.Plus),
        remove = line("remove", P.Minus),
        search = line("search", P.MagnifyingGlass),
        searchActive = solid("search", P.MagnifyingGlass),
        settings = line("settings", P.Gear),
        more = line("more", P.DotsThreeVertical),
        moreHoriz = line("moreHoriz", P.DotsThree),
        collapse = line("collapse", P.CaretDown),
        openMenu = solid("openMenu", P.CaretDown),
        chevron = line("chevron", P.CaretRight, autoMirror = true),
        play = solid("play", P.Play),
        pause = solid("pause", P.Pause),
        skipPrevious = solid("skipPrevious", P.SkipBack),
        skipNext = solid("skipNext", P.SkipForward),
        shuffle = line("shuffle", P.Shuffle),
        // Na edição lite o brilho do SMART não aparece: as playlists por regras usam os controles.
        smart = line("smart", if (SMART_EDITION) P.Sparkle else P.SlidersHorizontal),
        smartFilled = solid("smart", if (SMART_EDITION) P.Sparkle else P.SlidersHorizontal),
        repeat = line("repeat", P.Repeat),
        repeatOne = line("repeatOne", P.RepeatOnce),
        like = line("like", P.Heart),
        liked = solid("liked", P.Heart),
        queue = line("queue", P.Queue),
        playNext = line("playNext", P.SkipForward),
        addToPlaylist = line("addToPlaylist", P.Playlist),
        removeItem = line("removeItem", P.MinusCircle),
        dragHandle = line("dragHandle", P.DotsSixVertical),
        album = line("album", P.Disc),
        artist = line("artist", P.User),
        genre = line("genre", P.Guitar),
        folder = line("folder", P.Folder),
        folderOpen = line("folderOpen", P.FolderOpen),
        folderOpenFilled = solid("folderOpen", P.FolderOpen),
        share = line("share", P.ShareNetwork),
        edit = line("edit", P.PencilSimple),
        delete = line("delete", P.Trash),
        export = line("export", P.Export),
        sleep = line("sleep", P.Moon),
        timer = line("timer", P.Timer),
        timerOff = line("timerOff", P.XCircle),
        musicNote = line("musicNote", P.MusicNote),
        lyrics = line("lyrics", P.MicrophoneStage),
        lyricsFilled = solid("lyrics", P.MicrophoneStage),
        quotes = line("quotes", P.Quotes),
        nowPlaying = line("nowPlaying", P.Waveform),
        device = line("device", P.DeviceMobile),
        volumeUp = line("volumeUp", P.SpeakerHigh),
        volumeDown = line("volumeDown", P.SpeakerLow),
        sort = line("sort", P.Sliders),
        home = line("home", P.House),
        homeActive = solid("home", P.House),
        library = line("library", P.MusicNotes),
        libraryActive = solid("library", P.MusicNotes),
        books = line("books", P.Books),
        booksActive = solid("books", P.Books),
        forYou = waveIcon("${w.name}.forYou", w.wave),
        forYouActive = waveIcon("${w.name}.forYouActive", w.waveActive),
        grid = line("grid", P.SquaresFour),
        list = line("list", P.List),
        profile = line("profile", P.UserCircle),
        profileActive = solid("profile", P.UserCircle),
        trendUp = line("trendUp", P.TrendUp),
        trendUpFilled = solid("trendUp", P.TrendUp),
        trendDown = line("trendDown", P.TrendDown),
        fresh = line("fresh", P.StarFour),
        recent = line("recent", P.Clock),
        star = line("star", P.Star),
        starFilled = solid("star", P.Star),
        image = line("image", P.Image),
        imageRemove = line("imageRemove", P.ImageBroken),
        ringtone = line("ringtone", P.Bell),
        block = line("block", P.Prohibit),
        blockArtist = line("blockArtist", P.UserMinus),
        rules = line("rules", P.SlidersHorizontal),
        save = line("save", P.FloppyDisk),
        appearance = line("appearance", P.Palette),
        car = line("car", P.Car),
        playback = line("playback", P.Headphones),
        transitions = line("transitions", P.Waveform),
        history = line("history", P.ClockCounterClockwise),
        backup = line("backup", P.FloppyDisk),
        info = line("info", P.Info),
        tag = line("tag", P.Tag),
        tagFilled = solid("tagFilled", P.Tag),
        questionFilled = solid("questionFilled", P.Question),
        lockFilled = solid("lockFilled", P.Lock),
        calendarFilled = solid("calendarFilled", P.Calendar),
        headphonesFilled = solid("headphonesFilled", P.Headphones),
        stackFilled = solid("stackFilled", P.Stack),
        refreshFilled = solid("refreshFilled", P.ArrowsClockwise),
        checkCircleFilled = solid("checkCircleFilled", P.CheckCircle),
        downloadFilled = solid("downloadFilled", P.DownloadSimple),
        folderFilled = solid("folderFilled", P.Folder),
        appearanceFilled = solid("appearanceFilled", P.Palette),
        carFilled = solid("carFilled", P.Car),
        nowPlayingFilled = solid("nowPlayingFilled", P.Waveform),
        equalizerFilled = solid("equalizerFilled", P.Equalizer),
        historyFilled = solid("historyFilled", P.ClockCounterClockwise),
        saveFilled = solid("saveFilled", P.FloppyDisk),
        infoFilled = solid("infoFilled", P.Info),
        quotesFilled = solid("quotesFilled", P.Quotes),
        sleepFilled = solid("sleepFilled", P.Moon),
        settingsFilled = solid("settingsFilled", P.Gear),
        shareFilled = solid("shareFilled", P.ShareNetwork),
        deleteFilled = solid("deleteFilled", P.Trash),
        musicNoteFilled = solid("musicNoteFilled", P.MusicNote),
    )
}

/** Monta um vetor a partir de um caminho do Fluent (viewBox 0 0 24 24). */
private fun fluentVector(name: String, path: String, autoMirror: Boolean = false): ImageVector =
    ImageVector.Builder(
        name = "Fluent.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    )
        .addPath(pathData = addPathNodes(path), fill = SolidColor(Color.Black))
        .build()

/**
 * O conjunto inteiro no Fluent, com a mesma regra do Phosphor: linhas no Regular; estados ativos e
 * controles de reprodução no Filled. A onda do Para você continua a do Sonivell, no traço do Fluent.
 */
private fun fluentIcons(): SonivellIcons {
    val F = Fluent
    fun line(name: String, p: FluentPath, autoMirror: Boolean = false) = fluentVector("Regular.$name", p.regular, autoMirror)
    fun solid(name: String, p: FluentPath) = fluentVector("Filled.$name", p.filled)
    return SonivellIcons(
        back = line("back", F.ArrowLeft, autoMirror = true),
        close = line("close", F.Dismiss),
        check = line("check", F.Checkmark),
        add = line("add", F.Add),
        remove = line("remove", F.Subtract),
        search = line("search", F.Search),
        searchActive = solid("search", F.Search),
        settings = line("settings", F.Settings),
        more = line("more", F.MoreVertical),
        moreHoriz = line("moreHoriz", F.MoreHorizontal),
        collapse = line("collapse", F.ChevronDown),
        openMenu = solid("openMenu", F.ChevronDown),
        chevron = line("chevron", F.ChevronRight, autoMirror = true),
        play = solid("play", F.Play),
        pause = solid("pause", F.Pause),
        skipPrevious = solid("skipPrevious", F.Previous),
        skipNext = solid("skipNext", F.Next),
        shuffle = line("shuffle", F.ArrowShuffle),
        // Na edição lite o brilho do SMART não aparece: as playlists por regras usam os controles.
        smart = line("smart", if (SMART_EDITION) F.Sparkle else F.Options),
        smartFilled = solid("smart", if (SMART_EDITION) F.Sparkle else F.Options),
        repeat = line("repeat", F.ArrowRepeatAll),
        repeatOne = line("repeatOne", F.ArrowRepeat1),
        like = line("like", F.Heart),
        liked = solid("liked", F.Heart),
        queue = line("queue", F.TextBulletListLtr, autoMirror = true),
        playNext = line("playNext", F.Next),
        addToPlaylist = line("addToPlaylist", F.TextBulletListAdd),
        removeItem = line("removeItem", F.SubtractCircle),
        dragHandle = line("dragHandle", F.ReOrderDotsVertical),
        album = line("album", F.Record),
        artist = line("artist", F.Person),
        genre = line("genre", F.Guitar),
        folder = line("folder", F.Folder),
        folderOpen = line("folderOpen", F.FolderOpen),
        folderOpenFilled = solid("folderOpen", F.FolderOpen),
        share = line("share", F.Share),
        edit = line("edit", F.Edit),
        delete = line("delete", F.Delete),
        export = line("export", F.ArrowExportLtr, autoMirror = true),
        sleep = line("sleep", F.WeatherMoon),
        timer = line("timer", F.Timer),
        timerOff = line("timerOff", F.TimerOff),
        musicNote = line("musicNote", F.MusicNote1),
        lyrics = line("lyrics", F.Mic),
        lyricsFilled = solid("lyrics", F.Mic),
        quotes = line("quotes", F.TextQuote),
        nowPlaying = line("nowPlaying", F.DataBarVertical),
        device = line("device", F.Phone),
        volumeUp = line("volumeUp", F.Speaker2),
        volumeDown = line("volumeDown", F.Speaker1),
        sort = line("sort", F.Options),
        home = line("home", F.Home),
        homeActive = solid("home", F.Home),
        library = line("library", F.MusicNote2),
        libraryActive = solid("library", F.MusicNote2),
        books = line("books", F.Library),
        booksActive = solid("books", F.Library),
        forYou = waveIcon("Fluent.forYou", 1.5f),
        forYouActive = waveIcon("Fluent.forYouActive", 2.3f),
        grid = line("grid", F.Grid),
        list = line("list", F.List),
        profile = line("profile", F.PersonCircle),
        profileActive = solid("profile", F.PersonCircle),
        trendUp = line("trendUp", F.ArrowTrending),
        trendUpFilled = solid("trendUp", F.ArrowTrending),
        trendDown = line("trendDown", F.ArrowTrendingDown),
        fresh = line("fresh", F.StarEmphasis),
        recent = line("recent", F.Clock),
        star = line("star", F.Star),
        starFilled = solid("star", F.Star),
        image = line("image", F.Image),
        imageRemove = line("imageRemove", F.ImageOff),
        ringtone = line("ringtone", F.AlertOn),
        block = line("block", F.Prohibited),
        blockArtist = line("blockArtist", F.PersonProhibited),
        rules = line("rules", F.Options),
        save = line("save", F.Save),
        appearance = line("appearance", F.Color),
        car = line("car", F.VehicleCar),
        playback = line("playback", F.PlayCircle),
        transitions = line("transitions", F.ArrowSwap),
        history = line("history", F.History),
        backup = line("backup", F.CloudArrowUp),
        info = line("info", F.Info),
        tag = line("tag", F.Tag),
        tagFilled = solid("tagFilled", F.Tag),
        questionFilled = solid("questionFilled", F.QuestionCircle),
        lockFilled = solid("lockFilled", F.LockClosed),
        calendarFilled = solid("calendarFilled", F.CalendarLtr),
        headphonesFilled = solid("headphonesFilled", F.Headphones),
        stackFilled = solid("stackFilled", F.Layer),
        refreshFilled = solid("refreshFilled", F.ArrowSync),
        checkCircleFilled = solid("checkCircleFilled", F.CheckmarkCircle),
        downloadFilled = solid("downloadFilled", F.ArrowDownload),
        folderFilled = solid("folderFilled", F.Folder),
        appearanceFilled = solid("appearanceFilled", F.Color),
        carFilled = solid("carFilled", F.VehicleCar),
        nowPlayingFilled = solid("nowPlayingFilled", F.DataBarVertical),
        equalizerFilled = solid("equalizerFilled", F.DataBarVertical),
        historyFilled = solid("historyFilled", F.History),
        saveFilled = solid("saveFilled", F.Save),
        infoFilled = solid("infoFilled", F.Info),
        quotesFilled = solid("quotesFilled", F.TextQuote),
        sleepFilled = solid("sleepFilled", F.WeatherMoon),
        settingsFilled = solid("settingsFilled", F.Settings),
        shareFilled = solid("shareFilled", F.Share),
        deleteFilled = solid("deleteFilled", F.Delete),
        musicNoteFilled = solid("musicNoteFilled", F.MusicNote1),
    )
}

/** Cada conjunto é montado só quando usado pela primeira vez. */
private val LightIcons: SonivellIcons by lazy { phosphorIcons(Weight.LIGHT) }
private val RegularIcons: SonivellIcons by lazy { phosphorIcons(Weight.REGULAR) }
private val BoldIcons: SonivellIcons by lazy { phosphorIcons(Weight.BOLD) }
private val FluentIconSet: SonivellIcons by lazy { fluentIcons() }

fun IconStyle.icons(): SonivellIcons = when (this) {
    IconStyle.FINO -> LightIcons
    IconStyle.ARREDONDADO -> BoldIcons
    IconStyle.TRACO -> RegularIcons
    IconStyle.FLUENT -> FluentIconSet
}

val LocalSonivellIcons = staticCompositionLocalOf { IconStyle.TRACO.icons() }
