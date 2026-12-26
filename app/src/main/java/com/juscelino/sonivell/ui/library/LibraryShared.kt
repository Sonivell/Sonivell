package com.juscelino.sonivell.ui.library

import com.juscelino.sonivell.LibraryTab
import com.juscelino.sonivell.data.Track

/** As três abas que usam a tela da biblioteca. */
enum class LibraryMode { Inicio, Buscar, Biblioteca }

data class LibraryActions(
    val onQuery: (String) -> Unit,
    val onTab: (LibraryTab) -> Unit,
    val onSort: () -> Unit,
    /** Escolha direta da ordem (menu "Ordenar por" do tema Sonivell). */
    val onSetSort: (com.juscelino.sonivell.SortOrder) -> Unit = {},
    val onSetGroupSort: (com.juscelino.sonivell.SortTarget, com.juscelino.sonivell.GroupSort) -> Unit = { _, _ -> },
    val onToggleSortReversed: (com.juscelino.sonivell.SortTarget) -> Unit = {},
    val onSetPlaylistSort: (com.juscelino.sonivell.PlaylistSort) -> Unit = {},
    val onRefresh: () -> Unit,
    val onPlay: (tracks: List<Track>, index: Int, source: String) -> Unit,
    val onShuffleAll: () -> Unit,
    val onPlayMix: (Track) -> Unit = {},
    /** Mixes por clima; null quando o SMART não está disponível (a seção some). */
    val onPlayMood: ((com.juscelino.sonivell.data.Mood) -> Unit)? = null,
    /** Toca a faixa a partir do trecho da letra encontrado. */
    val onPlayLyric: (com.juscelino.sonivell.data.LyricHit) -> Unit = {},
    val onTrackMenu: (Track) -> Unit = {},
    val onOpenAlbum: (Long) -> Unit = {},
    val onOpenArtist: (String) -> Unit = {},
    val onOpenGenre: (String) -> Unit = {},
    val onOpenFolder: (String) -> Unit = {},
    val onOpenPlaylist: (Long) -> Unit = {},
    val onNewPlaylist: () -> Unit = {},
    /** O "+" da Biblioteca: playlist comum, inteligente ou importada. */
    val onCreate: () -> Unit = {},
    val onPlaylistMenu: (com.juscelino.sonivell.data.Playlist) -> Unit = {},
    val onSmartPlaylistMenu: (com.juscelino.sonivell.data.SmartPlaylist) -> Unit = {},
    /** "Ver todos os gêneros": abre a Biblioteca no filtro Gêneros. */
    val onOpenGenres: () -> Unit = {},
    val onImportPlaylist: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    /** Playlists automáticas: chave como "mais-ouvidas" ou "decada-1990". */
    val onOpenAuto: (String) -> Unit = {},
    val onOpenSmartPlaylist: (Long) -> Unit = {},
    val onNewSmartPlaylist: () -> Unit = {},
    /** "Continuar ouvindo": toca a faixa a partir de onde parou. */
    val onResume: (Track, Long) -> Unit = { _, _ -> },
    val onOpenSearch: () -> Unit = {},
    /** Abre "Organizar biblioteca" (tags faltando ou genéricas). */
    val onOpenOrganize: () -> Unit = {},
    val onRemoveRecentSearch: (String) -> Unit = {},
    val onDismissTagBanner: () -> Unit = {},
)
