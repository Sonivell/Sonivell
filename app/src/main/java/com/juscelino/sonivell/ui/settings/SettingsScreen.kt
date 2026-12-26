package com.juscelino.sonivell.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.AppSettings
import com.juscelino.sonivell.data.CROSSFADE_STEPS
import com.juscelino.sonivell.data.MIN_DURATION_STEPS
import com.juscelino.sonivell.data.SPEED_STEPS
import com.juscelino.sonivell.data.TasteModel
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.data.UiStyle
import com.juscelino.sonivell.playback.SpatialAudio
import com.juscelino.sonivell.system.PlaylistPublisher
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.Cabecalho
import com.juscelino.sonivell.ui.components.CampoBusca
import com.juscelino.sonivell.ui.components.CapaGerada
import com.juscelino.sonivell.ui.components.CartaoDeLinhas
import com.juscelino.sonivell.ui.components.Filtro
import com.juscelino.sonivell.ui.components.LadrilhoIcone
import com.juscelino.sonivell.ui.components.Linha
import com.juscelino.sonivell.ui.components.LinhaLiga
import com.juscelino.sonivell.ui.components.LinhaQueAbre
import com.juscelino.sonivell.ui.components.Segmentos
import com.juscelino.sonivell.ui.components.TelaColuna
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloGrupo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.components.peca
import com.juscelino.sonivell.ui.theme.AccentChoice
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.ThemeMode
import com.juscelino.sonivell.ui.theme.Titulos

data class SettingsActions(
    val onBack: () -> Unit,
    val onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    val onOpenEqualizer: () -> Unit,
    val onRefreshLibrary: () -> Unit,
    val onClearHistory: () -> Unit,
    val onExportHistory: () -> Unit,
    val onReset: () -> Unit,
    val onPickLyricsFolder: () -> Unit = {},
    val onOpenOrganize: () -> Unit = {},
    val onUnblockTrack: (Long) -> Unit = {},
    val onUnblockArtist: (String) -> Unit = {},
    val onRetrainTaste: () -> Unit = {},
    val onForgetTaste: () -> Unit = {},
    val onOpenCarMode: () -> Unit = {},
    val onBackup: () -> Unit = {},
    val onRestore: () -> Unit = {},
)

/** Páginas dos ajustes: o índice e uma página por assunto. */
internal enum class SettingsPage { Index, Aparencia, Reproducao, Transicoes, Smart, Biblioteca, Historico, Dados, Sobre }

/** Ajustes: o índice mostra cada assunto com o valor atual, e cada página tem só as opções dele. */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    smartAvailable: Boolean,
    versionName: String,
    contentPadding: PaddingValues,
    actions: SettingsActions,
    blockedTracks: List<Track> = emptyList(),
    blockedArtists: List<String> = emptyList(),
    tasteStatus: TasteModel.Status = TasteModel.Status(),
    /** Todas as pastas com áudio (inclusive as ignoradas) e quantas músicas cada uma tem na biblioteca. */
    folders: List<String> = emptyList(),
    folderCounts: Map<String, Int> = emptyMap(),
    /** Reproduções dos últimos 30 dias, para a página do Histórico. */
    monthPlays: Int = 0,
    /** Bloco de atualização do Sobre. */
    atualizacao: @Composable () -> Unit = {},
) {
    var pageName by rememberSaveable { mutableStateOf(SettingsPage.Index.name) }
    val page = SettingsPage.valueOf(pageName)
    fun open(p: SettingsPage) { pageName = p.name }
    BackHandler(enabled = page != SettingsPage.Index) { open(SettingsPage.Index) }
    PaginaDeAjustes(page, settings, smartAvailable, versionName, contentPadding, actions, blockedTracks, blockedArtists, tasteStatus, folders, folderCounts, monthPlays, atualizacao, ::open)
}

@Composable
internal fun PaginaDeAjustes(
    page: SettingsPage,
    settings: AppSettings,
    smartAvailable: Boolean,
    versionName: String,
    contentPadding: PaddingValues,
    actions: SettingsActions,
    blockedTracks: List<Track>,
    blockedArtists: List<String>,
    tasteStatus: TasteModel.Status,
    folders: List<String>,
    folderCounts: Map<String, Int>,
    monthPlays: Int,
    atualizacao: @Composable () -> Unit,
    open: (SettingsPage) -> Unit,
) {
    // Cada página guarda a própria rolagem.
    key(page) {
        TelaColuna(contentPadding, espaco = if (page == SettingsPage.Index || page == SettingsPage.Reproducao) 12.dp else Medidas.entreBlocos) {
            Cabecalho(
                stringResource(pageTitle(page)),
                { if (page == SettingsPage.Index) actions.onBack() else open(SettingsPage.Index) },
                estilo = if (page == SettingsPage.Index) Titulos.tela else Titulos.telaInterna,
            )
            when (page) {
                SettingsPage.Index -> IndexPage(settings, smartAvailable, versionName, actions, open)
                SettingsPage.Aparencia -> AppearancePage(settings, actions)
                SettingsPage.Reproducao -> PlaybackPage(settings, actions)
                SettingsPage.Transicoes -> TransitionsPage(settings, smartAvailable, actions)
                SettingsPage.Smart -> SmartPage(settings, smartAvailable, tasteStatus, blockedTracks, blockedArtists, actions)
                SettingsPage.Biblioteca -> LibraryPage(settings, folders, folderCounts, actions)
                SettingsPage.Historico -> HistoryPage(settings, monthPlays, actions)
                SettingsPage.Dados -> DataPage(actions)
                SettingsPage.Sobre -> AboutPage(versionName, smartAvailable, actions, atualizacao)
            }
        }
    }
}

private fun pageTitle(p: SettingsPage): Int = when (p) {
    SettingsPage.Index -> R.string.settings
    SettingsPage.Aparencia -> R.string.settings_appearance
    SettingsPage.Reproducao -> R.string.settings_playback
    SettingsPage.Transicoes -> R.string.settings_transitions
    SettingsPage.Smart -> R.string.settings_smart_page
    SettingsPage.Biblioteca -> R.string.nav_library
    SettingsPage.Historico -> R.string.settings_history_page
    SettingsPage.Dados -> R.string.backup_section
    SettingsPage.Sobre -> R.string.settings_about
}

// ---- Índice ----

@Composable
private fun ColumnScope.IndexPage(settings: AppSettings, smartAvailable: Boolean, versionName: String, actions: SettingsActions, open: (SettingsPage) -> Unit) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    var query by rememberSaveable { mutableStateOf("") }
    val dica = stringResource(R.string.settings_search)
    CampoBusca(query, { query = it }, dica, dica)

    if (query.isNotBlank()) {
        val q = fold(query)
        val hits = searchEntries(smartAvailable).filter { fold(it.title).contains(q) || fold(it.hint).contains(q) }
        if (hits.isEmpty()) Text(stringResource(R.string.settings_search_none), color = c.apoio, style = Textos.corpo)
        else CartaoDeLinhas(
            hits.map { e ->
                peca {
                    LinhaQueAbre(e.title, if (e.page == SettingsPage.Index) e.hint else stringResource(pageTitle(e.page)), {
                        if (e.page == SettingsPage.Index) e.direct?.invoke(actions) else open(e.page)
                    })
                }
            },
        )
        return
    }

    val tema = stringResource(
        when (settings.theme) {
            ThemeMode.AUTO -> R.string.theme_auto
            ThemeMode.LIGHT -> R.string.theme_light
            ThemeMode.DARK -> R.string.theme_dark
        },
    )
    val cor = if (settings.systemColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) stringResource(R.string.settings_system_colors)
    else stringResource(accentNames[settings.accent.ordinal])
    val estilo = stringResource(estilos.first { it.first == settings.uiStyle }.second)

    TituloGrupo(stringResource(R.string.settings_group_general))
    CartaoDeLinhas(
        listOf(
            Atalho(icons.appearanceFilled, c.destaque, R.string.settings_appearance, "$estilo · $tema · $cor") { open(SettingsPage.Aparencia) },
            Atalho(icons.carFilled, null, R.string.car_mode, stringResource(R.string.sum_car), actions.onOpenCarMode),
        ),
    )
    TituloGrupo(stringResource(R.string.settings_group_sound))
    CartaoDeLinhas(
        listOf(
            Atalho(icons.headphonesFilled, null, R.string.settings_playback, stringResource(R.string.sum_playback, speedLabel(settings.playbackSpeed))) { open(SettingsPage.Reproducao) },
            Atalho(
                icons.nowPlaying, null, R.string.settings_transitions,
                when {
                    !settings.crossfade -> stringResource(R.string.sum_crossfade_off)
                    smartAvailable && settings.crossfadeSmart -> stringResource(R.string.sum_crossfade_smart, settings.crossfadeSeconds)
                    else -> stringResource(R.string.sum_crossfade, settings.crossfadeSeconds)
                },
            ) { open(SettingsPage.Transicoes) },
            Atalho(icons.equalizerFilled, null, R.string.equalizer, stringResource(R.string.equalizer_hint), actions.onOpenEqualizer),
        ),
    )
    TituloGrupo(stringResource(R.string.settings_group_smart_library))
    CartaoDeLinhas(
        listOf(
            if (smartAvailable) Atalho(
                icons.smartFilled, Bloco.Lilas, R.string.settings_smart_page,
                stringResource(
                    R.string.sum_smart,
                    stringResource(varietyNames[settings.artistVariety.coerceIn(0, varietyNames.lastIndex)]),
                    stringResource(if (settings.learnTaste) R.string.sum_taste_on else R.string.sum_taste_off),
                ),
            ) { open(SettingsPage.Smart) }
            else Atalho(icons.block, null, R.string.settings_smart_page, stringResource(R.string.not_recommended)) { open(SettingsPage.Smart) },
            Atalho(icons.booksActive, null, R.string.nav_library, stringResource(if (settings.autoRefresh) R.string.sum_library_auto else R.string.sum_library)) { open(SettingsPage.Biblioteca) },
        ),
    )
    TituloGrupo(stringResource(R.string.settings_group_data))
    CartaoDeLinhas(
        listOf(
            Atalho(icons.historyFilled, null, R.string.settings_history_page, stringResource(R.string.sum_history)) { open(SettingsPage.Historico) },
            Atalho(icons.saveFilled, null, R.string.backup_section, stringResource(R.string.sum_data)) { open(SettingsPage.Dados) },
            Atalho(icons.infoFilled, null, R.string.settings_about, stringResource(R.string.sum_about, versionName)) { open(SettingsPage.Sobre) },
        ),
    )
}

@Suppress("ComposableNaming")
private fun Atalho(icone: ImageVector, cor: Color?, nome: Int, apoio: String, onClick: () -> Unit): @Composable () -> Unit = peca {
    LinhaQueAbre(stringResource(nome), apoio, onClick) { LadrilhoIcone(icone, cor) }
}

/** Um ajuste que a busca encontra: abre a página dele (ou a tela, quando é um atalho). */
private class SearchEntry(val title: String, val hint: String, val page: SettingsPage, val direct: ((SettingsActions) -> Unit)? = null)

@Composable
private fun searchEntries(smartAvailable: Boolean): List<SearchEntry> {
    @Composable fun e(title: Int, hint: Int?, page: SettingsPage) = SearchEntry(stringResource(title), hint?.let { stringResource(it) }.orEmpty(), page)
    return buildList {
        add(e(R.string.settings_layout, null, SettingsPage.Aparencia))
        add(e(R.string.settings_theme, null, SettingsPage.Aparencia))
        add(e(R.string.settings_accent, null, SettingsPage.Aparencia))
        add(e(R.string.settings_icon_style, null, SettingsPage.Aparencia))
        add(e(R.string.settings_pause_unplug, R.string.settings_pause_unplug_hint, SettingsPage.Reproducao))
        add(e(R.string.settings_resume_connect, R.string.settings_resume_connect_hint, SettingsPage.Reproducao))
        add(e(R.string.settings_eq_per_output, R.string.settings_eq_per_output_hint, SettingsPage.Reproducao))
        add(e(R.string.settings_normalize, R.string.settings_normalize_hint, SettingsPage.Reproducao))
        add(e(R.string.settings_speed, null, SettingsPage.Reproducao))
        add(e(R.string.settings_skip_silence, R.string.settings_skip_silence_hint, SettingsPage.Reproducao))
        add(e(R.string.settings_spatial, R.string.settings_spatial_hint, SettingsPage.Reproducao))
        add(e(R.string.settings_system_spatial, R.string.settings_system_spatial_on, SettingsPage.Reproducao))
        add(e(R.string.settings_visualizer, R.string.settings_visualizer_hint, SettingsPage.Reproducao))
        add(e(R.string.settings_crossfade, R.string.settings_crossfade_hint, SettingsPage.Transicoes))
        add(e(R.string.settings_crossfade_albums, R.string.settings_crossfade_albums_hint, SettingsPage.Transicoes))
        if (smartAvailable) {
            add(e(R.string.settings_crossfade_smart, R.string.settings_crossfade_smart_hint, SettingsPage.Transicoes))
            add(e(R.string.settings_artist_variety, R.string.settings_artist_variety_hint, SettingsPage.Smart))
            add(e(R.string.taste_learn, R.string.taste_learn_hint, SettingsPage.Smart))
        }
        add(e(R.string.not_recommended, R.string.not_recommended_hint, SettingsPage.Smart))
        add(e(R.string.settings_auto_refresh, R.string.settings_auto_refresh_hint, SettingsPage.Biblioteca))
        add(e(R.string.settings_min_duration, R.string.settings_min_duration_hint, SettingsPage.Biblioteca))
        add(e(R.string.settings_ignored_folders, null, SettingsPage.Biblioteca))
        add(e(R.string.settings_publish_playlists, R.string.settings_publish_playlists_hint, SettingsPage.Biblioteca))
        add(e(R.string.lyrics_pick_folder, R.string.lyrics_folder_hint, SettingsPage.Biblioteca))
        add(e(R.string.organize, R.string.organize_hint, SettingsPage.Biblioteca))
        add(e(R.string.settings_history_pause, R.string.settings_history_pause_hint, SettingsPage.Historico))
        add(e(R.string.settings_history_export, null, SettingsPage.Historico))
        add(e(R.string.settings_history_clear, null, SettingsPage.Historico))
        add(e(R.string.backup_export, R.string.backup_hint, SettingsPage.Dados))
        add(e(R.string.backup_restore, R.string.backup_restore_hint, SettingsPage.Dados))
        if (smartAvailable) add(e(R.string.thanks_title, null, SettingsPage.Sobre))
        add(e(R.string.update_check, R.string.update_hint, SettingsPage.Sobre))
        add(e(R.string.settings_reset, null, SettingsPage.Sobre))
        add(SearchEntry(stringResource(R.string.equalizer), stringResource(R.string.equalizer_hint), SettingsPage.Index) { it.onOpenEqualizer() })
        add(SearchEntry(stringResource(R.string.car_mode), stringResource(R.string.car_mode_hint), SettingsPage.Index) { it.onOpenCarMode() })
    }
}

private val DIACRITICS = Regex("\\p{Mn}+")
private fun fold(s: String) = java.text.Normalizer.normalize(s.trim().lowercase(), java.text.Normalizer.Form.NFD).replace(DIACRITICS, "")

// ---- Páginas ----

private val estilos = listOf(
    Triple(UiStyle.SONIVELL, R.string.layout_sonivell, R.string.layout_sonivell_hint),
    Triple(UiStyle.ONDAS, R.string.layout_ondas, R.string.layout_ondas_hint),
    Triple(UiStyle.ESSENCIAL, R.string.layout_essencial, R.string.layout_essencial_hint),
    Triple(UiStyle.CONTRASTE, R.string.layout_contrast, R.string.layout_contrast_hint),
    Triple(UiStyle.CLASSICA, R.string.layout_classic, R.string.layout_classic_hint),
)

@Composable
private fun ColumnScope.AppearancePage(settings: AppSettings, actions: SettingsActions) {
    TituloSecao(stringResource(R.string.settings_layout))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        estilos.forEach { (estilo, nome, dica) ->
            OpcaoDeEstilo(estilo, stringResource(nome), stringResource(dica), settings.uiStyle == estilo) { actions.onUpdate { it.copy(uiStyle = estilo) } }
        }
    }

    TituloSecao(stringResource(R.string.settings_theme))
    val temas = listOf(ThemeMode.DARK to R.string.theme_dark, ThemeMode.LIGHT to R.string.theme_light, ThemeMode.AUTO to R.string.theme_auto)
    Segmentos(temas.map { stringResource(it.second) }, temas.indexOfFirst { it.first == settings.theme }, { i -> actions.onUpdate { it.copy(theme = temas[i].first) } })

    val temCoresDoAndroid = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val doAndroid = temCoresDoAndroid && settings.systemColors
    TituloSecao(stringResource(R.string.settings_accent))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AccentChoice.entries.chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                fila.forEach { cor ->
                    val escolhida = !doAndroid && settings.accent == cor
                    val nome = stringResource(accentNames[cor.ordinal])
                    Box(
                        Modifier
                            .weight(1f)
                            .height(84.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(cor.dark)
                            .selectable(escolhida, role = Role.RadioButton) { actions.onUpdate { it.copy(accent = cor, systemColors = false) } }
                            .semantics { contentDescription = nome },
                        contentAlignment = Alignment.Center,
                    ) { if (escolhida) Icon(SonivellTheme.icons.check, null, Modifier.size(30.dp), tint = Bloco.Tinta) }
                }
            }
        }
    }

    TituloSecao(stringResource(R.string.settings_icon_style))
    Segmentos(listOf(stringResource(R.string.icon_set_phosphor), stringResource(R.string.icon_set_fluent)), if (settings.fluentIcons) 1 else 0, { i -> actions.onUpdate { it.copy(fluentIcons = i == 1) } })

    CartaoDeLinhas(
        listOfNotNull(
            if (!temCoresDoAndroid) null else peca {
                LinhaLiga(stringResource(R.string.settings_system_colors), stringResource(R.string.settings_system_colors_hint), doAndroid) { on -> actions.onUpdate { it.copy(systemColors = on) } }
            },
            peca {
                LinhaLiga(stringResource(R.string.settings_art_backdrop), stringResource(R.string.settings_art_backdrop_hint), settings.artBackdrop) { on -> actions.onUpdate { it.copy(artBackdrop = on) } }
            },
        ),
    )
}

/** Um estilo com a miniatura das cores dele; o escolhido fica no destaque, com um certo. */
@Composable
private fun OpcaoDeEstilo(estilo: UiStyle, nome: String, dica: String, escolhido: Boolean, onClick: () -> Unit) {
    val c = LocalBlocos.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Medidas.cantoCartao))
            .background(if (escolhido) c.destaque else c.cartao)
            .selectable(escolhido, role = Role.RadioButton, onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val (fundo, frente, canto) = when (estilo) {
            UiStyle.SONIVELL -> Triple(Bloco.Tinta, c.destaque, 8.dp)
            UiStyle.ONDAS -> Triple(Color(0xFF0D3B36), Color(0xFF5FE3D0), 12.dp)
            UiStyle.ESSENCIAL -> Triple(Color(0xFFDFE3EA), Color(0xFF6B7280), 4.dp)
            UiStyle.CONTRASTE -> Triple(Color(0xFF7A1F3D), Color.White, 8.dp)
            UiStyle.CLASSICA -> Triple(Color(0xFF2B2E36), Color(0xFFA0A4AD), 2.dp)
        }
        Column(
            Modifier.size(52.dp, 60.dp).clip(RoundedCornerShape(14.dp)).background(fundo).padding(7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.Bottom),
        ) {
            Box(Modifier.fillMaxWidth().height(24.dp).clip(RoundedCornerShape(canto)).background(frente))
            Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(frente.copy(alpha = 0.55f)))
        }
        Column(Modifier.weight(1f)) {
            Text(nome, color = if (escolhido) Bloco.Tinta else c.texto, style = Textos.nomeMaior)
            Text(dica, color = if (escolhido) Bloco.Tinta else c.apoio, style = Textos.apoio)
        }
        if (escolhido) Icon(SonivellTheme.icons.checkCircleFilled, null, Modifier.size(26.dp), tint = Bloco.Tinta)
    }
}

/** Escolha entre poucas opções dentro de um cartão: nome, explicação e a fila de opções. */
@Composable
private fun LinhaDeOpcoes(nome: String, dica: String?, opcoes: List<String>, atual: Int, onEscolher: (Int) -> Unit) {
    val c = LocalBlocos.current
    Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(nome, color = c.texto, style = Textos.nome)
        if (dica != null) Text(dica, color = c.apoio, style = Textos.apoio)
        Segmentos(opcoes, atual, onEscolher, fundo = c.fundo)
    }
}

@Composable
private fun ColumnScope.PlaybackPage(settings: AppSettings, actions: SettingsActions) {
    TituloGrupo(stringResource(R.string.group_headset))
    CartaoDeLinhas(
        listOf(
            peca { LinhaLiga(stringResource(R.string.settings_pause_unplug), stringResource(R.string.settings_pause_unplug_hint), settings.pauseOnUnplug) { on -> actions.onUpdate { it.copy(pauseOnUnplug = on) } } },
            peca { LinhaLiga(stringResource(R.string.settings_resume_connect), stringResource(R.string.settings_resume_connect_hint), settings.resumeOnConnect) { on -> actions.onUpdate { it.copy(resumeOnConnect = on) } } },
            peca { LinhaLiga(stringResource(R.string.settings_eq_per_output), stringResource(R.string.settings_eq_per_output_hint), settings.eqPerOutput) { on -> actions.onUpdate { it.copy(eqPerOutput = on) } } },
        ),
    )
    TituloGrupo(stringResource(R.string.group_sound))
    CartaoDeLinhas(
        listOf(
            peca { LinhaLiga(stringResource(R.string.settings_normalize), stringResource(R.string.settings_normalize_hint), settings.normalize) { on -> actions.onUpdate { it.copy(normalize = on) } } },
            peca {
                LinhaDeOpcoes(
                    stringResource(R.string.settings_speed), stringResource(R.string.settings_speed_hint), SPEED_STEPS.map(::speedLabel),
                    SPEED_STEPS.indexOfFirst { kotlin.math.abs(settings.playbackSpeed - it) < 0.01f },
                ) { i -> actions.onUpdate { it.copy(playbackSpeed = SPEED_STEPS[i]) } }
            },
            peca { LinhaLiga(stringResource(R.string.settings_skip_silence), stringResource(R.string.settings_skip_silence_hint), settings.skipSilence) { on -> actions.onUpdate { it.copy(skipSilence = on) } } },
        ),
    )
    TituloGrupo(stringResource(R.string.group_spatial))
    val context = LocalContext.current
    val status = remember { SpatialAudio.systemStatus(context) }
    CartaoDeLinhas(
        listOf(
            peca { LinhaLiga(stringResource(R.string.settings_spatial), stringResource(R.string.settings_spatial_hint), settings.spatial) { on -> actions.onUpdate { it.copy(spatial = on) } } },
            peca { LinhaLiga(stringResource(R.string.settings_system_spatial), stringResource(systemSpatialHint(status)), settings.systemSpatial) { on -> actions.onUpdate { it.copy(systemSpatial = on) } } },
        ),
    )
    TituloGrupo(stringResource(R.string.group_screen))
    CartaoDeLinhas(listOf(peca { Visualizador(settings.visualizer) { on -> actions.onUpdate { it.copy(visualizer = on) } } }))
}

@Composable
private fun ColumnScope.TransitionsPage(settings: AppSettings, smartAvailable: Boolean, actions: SettingsActions) {
    BlocoCor(Bloco.Lilas, canto = Medidas.cantoDestaque) {
        val descricao = stringResource(R.string.transitions_drawing)
        val destaque = LocalBlocos.current.destaque
        // Uma música some enquanto a outra entra: dois blocos que se cruzam na diagonal.
        Canvas(Modifier.fillMaxWidth().aspectRatio(328f / 110f).semantics { contentDescription = descricao }) {
            scale(size.width / 328f, androidx.compose.ui.geometry.Offset.Zero) {
                drawPath(meioBloco(false), Bloco.Tinta)
                drawPath(meioBloco(true), if (settings.crossfade) destaque else Bloco.VeuTinta)
            }
        }
        Titulo(
            if (settings.crossfade) pluralStringResource(R.plurals.transition_seconds, settings.crossfadeSeconds, settings.crossfadeSeconds) else stringResource(R.string.transition_none),
            Titulos.telaInterna, cor = Bloco.Tinta,
        )
        Text(stringResource(if (settings.crossfade) R.string.transition_on_hint else R.string.transition_off_hint), color = Bloco.Tinta, style = Textos.sobreBloco)
    }
    CartaoDeLinhas(
        listOfNotNull(
            peca { LinhaLiga(stringResource(R.string.settings_crossfade), stringResource(R.string.settings_crossfade_hint), settings.crossfade) { on -> actions.onUpdate { it.copy(crossfade = on) } } },
            if (!settings.crossfade) null else peca {
                LinhaDeOpcoes(
                    stringResource(R.string.settings_crossfade_duration),
                    if (smartAvailable && settings.crossfadeSmart) stringResource(R.string.settings_crossfade_length_smart) else null,
                    CROSSFADE_STEPS.map { stringResource(R.string.seconds_short, it) }, CROSSFADE_STEPS.indexOf(settings.crossfadeSeconds),
                ) { i -> actions.onUpdate { it.copy(crossfadeSeconds = CROSSFADE_STEPS[i]) } }
            },
        ),
    )
    if (settings.crossfade) CartaoDeLinhas(
        listOfNotNull(
            if (!smartAvailable) null else peca { LinhaLiga(stringResource(R.string.settings_crossfade_smart), stringResource(R.string.settings_crossfade_smart_hint), settings.crossfadeSmart) { on -> actions.onUpdate { it.copy(crossfadeSmart = on) } } },
            peca { LinhaLiga(stringResource(R.string.settings_crossfade_albums), stringResource(R.string.settings_crossfade_albums_hint), settings.crossfadeKeepAlbums) { on -> actions.onUpdate { it.copy(crossfadeKeepAlbums = on) } } },
        ),
    )
}

/** Metade do desenho das Transições, num quadro de 328 por 110; a segunda é a primeira espelhada. */
private fun meioBloco(direita: Boolean): Path {
    fun x(v: Float) = if (direita) 328f - v else v
    return Path().apply {
        moveTo(x(18f), 0f)
        // A da direita cruza por cima da esquerda, com o corte para o outro lado.
        lineTo(x(if (direita) 108f else 170f), 0f)
        lineTo(x(if (direita) 170f else 232f), 110f)
        lineTo(x(18f), 110f)
        quadraticTo(x(0f), 110f, x(0f), 92f)
        lineTo(x(0f), 18f)
        quadraticTo(x(0f), 0f, x(18f), 0f)
        close()
    }
}

@Composable
private fun ColumnScope.SmartPage(
    settings: AppSettings,
    smartAvailable: Boolean,
    tasteStatus: TasteModel.Status,
    blockedTracks: List<Track>,
    blockedArtists: List<String>,
    actions: SettingsActions,
) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    if (smartAvailable) {
        OQueAprendeu(tasteStatus)
        CartaoDeLinhas(
            listOfNotNull(
                peca { LinhaLiga(stringResource(R.string.taste_learn), stringResource(R.string.taste_learn_hint), settings.learnTaste) { on -> actions.onUpdate { it.copy(learnTaste = on) } } },
                if (!settings.learnTaste) null else peca { LinhaQueAbre(stringResource(R.string.taste_train_now), stringResource(R.string.taste_train_now_hint), actions.onRetrainTaste) },
            ),
        )
        CartaoDeLinhas(
            listOf(
                peca {
                    Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(stringResource(R.string.settings_artist_variety), color = c.texto, style = Textos.nome)
                        Text(stringResource(R.string.settings_artist_variety_hint), color = c.apoio, style = Textos.apoio)
                        varietyNames.withIndex().chunked(3).forEach { fila ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                fila.forEach { (i, nome) -> Filtro(stringResource(nome), settings.artistVariety == i, Modifier.weight(1f), fundo = c.alto) { actions.onUpdate { it.copy(artistVariety = i) } } }
                                repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                },
            ),
        )
    }
    TituloSecao(stringResource(R.string.not_recommended))
    val nada = blockedTracks.isEmpty() && blockedArtists.isEmpty()
    Text(stringResource(if (nada) R.string.not_recommended_none else R.string.not_recommended_hint), color = c.apoio, style = Textos.apoioMaior)
    if (!nada) Column {
        blockedArtists.forEach { nome ->
            // A mesma capa gerada do artista, em círculo.
            LinhaDeBloqueio(nome, stringResource(R.string.kind_artist), { CapaGerada(nome, nome, Modifier.size(52.dp).clip(RoundedCornerShape(26.dp))) }) { actions.onUnblockArtist(nome) }
        }
        blockedTracks.forEach { t ->
            LinhaDeBloqueio(t.title, t.artist, { AlbumArt(t, Modifier.size(52.dp), corner = 12.dp) }) { actions.onUnblockTrack(t.id) }
        }
    }
    if (smartAvailable && tasteStatus.trained) {
        Botao(stringResource(R.string.taste_forget), actions.onForgetTaste, Modifier.fillMaxWidth(), TipoBotao.Perigo)
    }
}

@Composable
private fun LinhaDeBloqueio(nome: String, apoio: String, arte: @Composable () -> Unit, onTirar: () -> Unit) {
    Linha(nome, apoio, null, arte = arte) {
        BotaoIcone(SonivellTheme.icons.close, stringResource(R.string.allow_again, nome), onTirar, fundo = Color.Transparent, tinta = LocalBlocos.current.apoio)
    }
}

/** O que o Smart aprendeu: quanto ele acerta, ou o que falta para começar. */
@Composable
private fun OQueAprendeu(st: TasteModel.Status) {
    BlocoCor(Bloco.Lilas, canto = Medidas.cantoDestaque) {
        Text(stringResource(R.string.taste_section), color = Bloco.Tinta, style = Textos.ladrilho)
        val precisao = st.accuracy
        Titulo(
            when {
                !st.trained -> stringResource(R.string.taste_learning)
                precisao != null && !st.profileOnly -> stringResource(R.string.taste_accuracy, (precisao * 100).toInt())
                else -> stringResource(R.string.taste_knows)
            },
            Titulos.resultado, cor = Bloco.Tinta,
        )
        Text(
            if (!st.trained) stringResource(R.string.taste_not_yet)
            else stringResource(
                R.string.taste_trained, st.examples,
                DateUtils.getRelativeTimeSpanString(st.trainedAtMs, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString().replaceFirstChar { it.lowercase() },
            ) + if (st.profileOnly) " · " + stringResource(R.string.taste_profile_only) else "",
            color = Bloco.Tinta, style = Textos.sobreBloco,
        )
    }
}

@Composable
private fun ColumnScope.LibraryPage(settings: AppSettings, folders: List<String>, folderCounts: Map<String, Int>, actions: SettingsActions) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    CartaoDeLinhas(
        listOfNotNull(
            peca { LinhaLiga(stringResource(R.string.settings_auto_refresh), stringResource(R.string.settings_auto_refresh_hint), settings.autoRefresh) { on -> actions.onUpdate { it.copy(autoRefresh = on) } } },
            peca {
                LinhaDeOpcoes(
                    stringResource(R.string.settings_min_duration), stringResource(R.string.settings_min_duration_hint),
                    MIN_DURATION_STEPS.map { if (it == 0) stringResource(R.string.settings_min_duration_off) else stringResource(R.string.seconds_short, it) },
                    MIN_DURATION_STEPS.indexOf(settings.minDurationSec),
                ) { i -> actions.onUpdate { it.copy(minDurationSec = MIN_DURATION_STEPS[i]) } }
            },
            if (!PlaylistPublisher.supported) null else peca {
                LinhaLiga(stringResource(R.string.settings_publish_playlists), stringResource(R.string.settings_publish_playlists_hint), settings.publishPlaylists) { on -> actions.onUpdate { it.copy(publishPlaylists = on) } }
            },
        ),
    )
    val fora = settings.ignoredFolders.size
    TituloSecao(stringResource(R.string.settings_ignored_folders)) {
        Text(if (fora == 0) stringResource(R.string.settings_ignored_folders_none) else pluralStringResource(R.plurals.settings_ignored_folders_count, fora, fora), color = c.apoio, style = Textos.apoio)
    }
    if (folders.isEmpty()) Text(stringResource(R.string.settings_ignored_folders_empty), color = c.apoio, style = Textos.corpo)
    else CartaoDeLinhas(
        folders.map { pasta ->
            peca {
                val dentro = pasta !in settings.ignoredFolders
                val n = folderCounts[pasta] ?: 0
                // Ligado: a pasta entra na biblioteca.
                LinhaLiga(
                    pasta.trimEnd('/').substringAfterLast('/').ifBlank { pasta },
                    if (dentro) pluralStringResource(R.plurals.songs_count, n, n) else stringResource(R.string.folder_out),
                    dentro,
                ) { on -> actions.onUpdate { s -> s.copy(ignoredFolders = if (on) s.ignoredFolders - pasta else s.ignoredFolders + pasta) } }
            }
        },
    )
    CartaoDeLinhas(
        listOf(
            Atalho(icons.quotesFilled, null, R.string.lyrics_pick_folder, stringResource(R.string.lyrics_folder_short), actions.onPickLyricsFolder),
            Atalho(icons.stackFilled, Bloco.Pessego, R.string.organize, stringResource(R.string.organize_hint), actions.onOpenOrganize),
            Atalho(icons.refreshFilled, null, R.string.cd_refresh, stringResource(R.string.settings_refresh_hint), actions.onRefreshLibrary),
        ),
    )
}

@Composable
private fun ColumnScope.HistoryPage(settings: AppSettings, monthPlays: Int, actions: SettingsActions) {
    BlocoCor(Bloco.Pessego, canto = Medidas.cantoDestaque) {
        Text(stringResource(R.string.history_last_30), color = Bloco.Tinta, style = Textos.ladrilho)
        Titulo(pluralStringResource(R.plurals.history_plays, monthPlays, monthPlays), Titulos.colecao, cor = Bloco.Tinta)
        Text(stringResource(R.string.history_private), color = Bloco.Tinta, style = Textos.sobreBloco)
    }
    CartaoDeLinhas(
        listOf(peca { LinhaLiga(stringResource(R.string.settings_history_pause), stringResource(R.string.settings_history_pause_hint), settings.historyPaused) { on -> actions.onUpdate { it.copy(historyPaused = on) } } }),
    )
    Botao(stringResource(R.string.settings_history_export), actions.onExportHistory, Modifier.fillMaxWidth(), TipoBotao.Neutro, SonivellTheme.icons.export)
    Botao(stringResource(R.string.settings_history_clear), actions.onClearHistory, Modifier.fillMaxWidth(), TipoBotao.Perigo, SonivellTheme.icons.deleteFilled)
}

@Composable
private fun ColumnScope.DataPage(actions: SettingsActions) {
    BlocoCor(Bloco.Menta, canto = Medidas.cantoDestaque, espaco = 14.dp) {
        Icon(SonivellTheme.icons.saveFilled, null, Modifier.size(56.dp), tint = Bloco.Tinta)
        Titulo(stringResource(R.string.backup_title), Titulos.resultado, cor = Bloco.Tinta)
        Text(stringResource(R.string.backup_hint), color = Bloco.Tinta, style = Textos.resumo)
    }
    Botao(stringResource(R.string.backup_export), actions.onBackup, Modifier.fillMaxWidth(), altura = 62.dp)
    Botao(stringResource(R.string.backup_restore), actions.onRestore, Modifier.fillMaxWidth(), TipoBotao.Neutro, altura = 58.dp)
    Text(stringResource(R.string.backup_restore_hint), Modifier.fillMaxWidth(), color = LocalBlocos.current.apoio, style = Textos.apoioMaior, textAlign = TextAlign.Center)
}

@Composable
private fun ColumnScope.AboutPage(versionName: String, smartAvailable: Boolean, actions: SettingsActions, atualizacao: @Composable () -> Unit) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    val abrir = LocalUriHandler.current
    BlocoCor(c.destaque, canto = Medidas.cantoDestaque) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(84.dp).clip(RoundedCornerShape(26.dp)).background(Bloco.Tinta), contentAlignment = Alignment.Center) {
                // O ícone do app: o arquivo tem 108 dp e mostra os 72 do meio.
                Image(painterResource(R.mipmap.ic_launcher_foreground), null, Modifier.requiredSize(126.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Titulo(stringResource(R.string.layout_sonivell), Titulos.saudacao, cor = Bloco.Tinta)
                Text(stringResource(R.string.about_version, versionName, if (smartAvailable) "Smart" else "LITE"), color = Bloco.Tinta, style = Textos.resumo)
            }
        }
    }
    Text(stringResource(R.string.settings_privacy), color = c.texto, style = Textos.campo)
    atualizacao()

    TituloSecao(stringResource(R.string.thanks_title))
    val motor = stringResource(R.string.thanks_url)
    CartaoDeLinhas(
        listOfNotNull(
            // O agradecimento é ao motor do Smart: na edição LITE não aparece.
            if (!smartAvailable) null else peca {
                Linha("LatentJam", stringResource(R.string.thanks_message), { runCatching { abrir.openUri(motor) } }, arte = { LadrilhoIcone(icons.smartFilled, Bloco.Lilas) }, linhasApoio = 5)
            },
            peca { Linha("Phosphor", stringResource(R.string.thanks_icons), { runCatching { abrir.openUri("https://phosphoricons.com") } }, arte = { LadrilhoIcone(icons.liked) }) },
        ),
    )
    CartaoDeLinhas(
        listOf(
            peca { Linha(stringResource(R.string.about_author), "github.com/bezkyn", { runCatching { abrir.openUri("https://github.com/bezkyn") } }, arte = { MarcaBezkyn() }) },
        ),
    )
    Botao(stringResource(R.string.settings_reset), actions.onReset, Modifier.fillMaxWidth(), TipoBotao.Perigo)
}

/** A marca do bezkyn, no desenho do perfil do GitHub. */
@Composable
private fun MarcaBezkyn() {
    Canvas(Modifier.size(44.dp).clip(RoundedCornerShape(11.4.dp)).background(Color(0xFF1D1F27))) {
        val e = size.width / 112f * 0.78f
        val m = size.width / 112f * 12.5f
        fun x(v: Float) = m + v * e
        val p = Path().apply {
            moveTo(x(28f), x(34f)); lineTo(x(46f), x(49f)); lineTo(x(28f), x(64f))
            moveTo(x(84f), x(34f)); lineTo(x(84f), x(64f))
            moveTo(x(34f), x(84f)); quadraticTo(x(56f), x(102f), x(78f), x(84f))
        }
        drawPath(p, Color(0xFFFFC93C), style = Stroke(14f * e, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private val varietyNames = listOf(R.string.variety_0, R.string.variety_1, R.string.variety_2, R.string.variety_3, R.string.variety_4)

/** Nomes das cores de destaque, na ordem de [AccentChoice]. */
private val accentNames = listOf(
    R.string.accent_lime, R.string.accent_blue, R.string.accent_orange, R.string.accent_lilac,
    R.string.accent_pink, R.string.accent_teal, R.string.accent_green, R.string.accent_cream,
)

private fun speedLabel(speed: Float): String =
    (if (speed % 1f == 0f) speed.toInt().toString() else "%.2f".format(speed).trimEnd('0').replace('.', ',')) + "×"

/** Liga o visualizador; antes pede a permissão de microfone, que o Android exige para ler o som. */
@Composable
private fun Visualizador(on: Boolean, onChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (granted) onChange(true) }
    LinhaLiga(stringResource(R.string.settings_visualizer), stringResource(R.string.settings_visualizer_hint), on) { enable ->
        when {
            !enable -> onChange(false)
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED -> onChange(true)
            else -> launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
}

/** Como está o áudio espacial do aparelho, em uma linha. */
private fun systemSpatialHint(status: SpatialAudio.SystemStatus): Int = when (status) {
    SpatialAudio.SystemStatus.Unsupported -> R.string.settings_system_spatial_unsupported
    SpatialAudio.SystemStatus.None -> R.string.settings_system_spatial_none
    SpatialAudio.SystemStatus.Off -> R.string.settings_system_spatial_off
    SpatialAudio.SystemStatus.On -> R.string.settings_system_spatial_on
    SpatialAudio.SystemStatus.OnHeadTracking -> R.string.settings_system_spatial_head
}
