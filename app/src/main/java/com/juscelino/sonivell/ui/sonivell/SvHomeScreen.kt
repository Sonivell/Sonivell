package com.juscelino.sonivell.ui.sonivell

import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.data.Mood
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.LibraryState
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.data.formatDuration
import com.juscelino.sonivell.smart.SmartProgress
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.BlocoFlow
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.CapaComNome
import com.juscelino.sonivell.ui.components.Cartao
import com.juscelino.sonivell.ui.components.Etiqueta
import com.juscelino.sonivell.ui.components.LadrilhoIcone
import com.juscelino.sonivell.ui.components.Ladrilho
import com.juscelino.sonivell.ui.components.Linha
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import java.util.Calendar

/**
 * Para você: o Flow é o maior bloco da tela. Embaixo, três ladrilhos (Curtidas, Mais ouvidas e Novas),
 * "Continuar ouvindo" quando há algo pela metade, os mixes do Smart, os álbuns que chegaram há pouco e
 * a análise do som enquanto ela não termina.
 */
@Composable
fun SvHomeScreen(
    contentPadding: PaddingValues,
    state: LibraryState,
    favoritesCount: Int,
    mixSeeds: List<Track>,
    smartAvailable: Boolean,
    smartProgress: SmartProgress,
    /** Coleção automática por chave ("curtidas", "mais-ouvidas", "recentes"). */
    onOpenAuto: (String) -> Unit,
    onPlayMix: (Track) -> Unit,
    onOpenFlow: () -> Unit,
    onOpenAnalysis: () -> Unit,
    /** Faixa que ficou pela metade e onde ela parou: o "Continuar ouvindo". */
    continueTrack: Track? = null,
    continueAtMs: Long = 0L,
    onResume: (Track, Long) -> Unit = { _, _ -> },
    /** Faixa tocando agora: o "Continuar ouvindo" some quando seria ela mesma. */
    currentId: Long? = null,
    onOpenAlbum: (Long) -> Unit = {},
    /** "Para o momento": mixes por clima do Smart; null esconde a parte. */
    onPlayMood: ((Mood) -> Unit)? = null,
) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    // Adicionadas nos últimos 30 dias: a mesma regra da coleção automática "recentes".
    val newCount = remember(state.allTracks) {
        val since = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        state.allTracks.count { it.dateAdded * 1000 >= since }
    }
    val lado = Modifier.padding(horizontal = Medidas.margem)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = Medidas.larguraMaxima)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = contentPadding.calculateTopPadding() + 16.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(lado, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(greeting()), color = c.apoio, style = Textos.saudacao)
                Titulo(stringResource(R.string.sv_home_title), Titulos.saudacao)
            }

            Box(lado) {
                BlocoFlow(
                    stringResource(R.string.sv_flow_title),
                    stringResource(R.string.sv_flow_sub),
                    stringResource(R.string.sv_flow_play),
                    onOpenFlow,
                )
            }

            val songs = pluralStringResource(R.plurals.songs_count, favoritesCount, favoritesCount)
            val top = stringResource(R.string.sv_most_sub)
            val recent = stringResource(R.string.sv_new_sub, newCount)
            val liked = stringResource(R.string.source_liked)
            val most = stringResource(R.string.auto_most)
            val new = stringResource(R.string.sv_new)
            Ladrilhos(
                listOf<@Composable (Modifier) -> Unit>(
                    { m -> Ladrilho(icons.liked, liked, songs, Bloco.Pessego, { onOpenAuto("curtidas") }, m) },
                    { m -> Ladrilho(icons.trendUpFilled, most, top, Bloco.Lilas, { onOpenAuto("mais-ouvidas") }, m) },
                    { m -> Ladrilho(icons.add, new, recent, c.neutro, { onOpenAuto("recentes") }, m) },
                ),
                lado,
            )

            // Só quando não é a faixa que já está no mini player.
            continueTrack?.takeIf { it.id != currentId }?.let { t ->
                TituloSecao(stringResource(R.string.fy_continue), lado)
                Cartao(lado) {
                    LinhaContinuar(t, continueAtMs, onResume, capa = 58.dp, botao = 48.dp)
                    val fraction = if (t.durationMs > 0) (continueAtMs.toFloat() / t.durationMs).coerceIn(0f, 1f) else 0f
                    Box(Modifier.padding(bottom = 12.dp).fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(c.alto)) {
                        Box(Modifier.fillMaxWidth(fraction).height(6.dp).clip(RoundedCornerShape(3.dp)).background(c.texto))
                    }
                }
            }

            // Mixes pelo som (edição Smart): a capa é a da música de onde o mix parte.
            if (smartAvailable && mixSeeds.isNotEmpty()) {
                TituloSecao(stringResource(R.string.fy_mixes), lado) { Etiqueta(stringResource(R.string.np_smart)) }
                LazyRow(contentPadding = PaddingValues(horizontal = Medidas.margem), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(mixSeeds, key = { "mix-" + it.id }) { seed ->
                        CapaComNome(seed, seed.artist, stringResource(R.string.fy_sounds_like, seed.title), lado = 144.dp, descricao = stringResource(R.string.fy_mix_of, seed.artist)) { onPlayMix(seed) }
                    }
                }
            }

            if (smartAvailable && onPlayMood != null) {
                TituloSecao(stringResource(R.string.mood_title), lado) { Etiqueta(stringResource(R.string.np_smart)) }
                LazyRow(contentPadding = PaddingValues(horizontal = Medidas.margem), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Mood.entries) { clima ->
                        Botao(
                            stringResource(clima.label), { onPlayMood(clima) }, tipo = TipoBotao.Neutro,
                            fundoProprio = CoresDoClima[clima.ordinal % CoresDoClima.size] ?: c.destaque, corDoTexto = Bloco.Tinta,
                        )
                    }
                }
            }

            if (state.recentAlbums.isNotEmpty()) {
                TituloSecao(stringResource(R.string.sv_recent_albums), lado)
                LazyRow(contentPadding = PaddingValues(horizontal = Medidas.margem), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.recentAlbums, key = { "album-" + it.id }) { album ->
                        CapaComNome(album.tracks.firstOrNull(), album.title, album.artist, lado = 112.dp) { onOpenAlbum(album.id) }
                    }
                }
            }

            if (smartAvailable && (smartProgress.running || smartProgress.analysed < smartProgress.total)) {
                Cartao(lado) {
                    Linha(
                        stringResource(R.string.sv_analysis_title),
                        stringResource(R.string.sv_analysis_count, smartProgress.analysed, smartProgress.total),
                        onOpenAnalysis,
                        arte = { LadrilhoIcone(icons.smartFilled, Bloco.Lilas) },
                    ) { Icon(icons.chevron, null, Modifier.size(18.dp), tint = c.apoio) }
                }
            }
        }
    }
}

/** As cores dos climas; null é a cor de destaque. */
private val CoresDoClima = listOf(Bloco.Ceu, null, Bloco.Menta, Bloco.Pessego, Bloco.Lilas)

/** Três ladrilhos lado a lado. Em tela estreita ou com letra muito grande, dois por linha. */
@Composable
internal fun Ladrilhos(itens: List<@Composable (Modifier) -> Unit>, modifier: Modifier = Modifier) {
    val letra = LocalDensity.current.fontScale
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val porLinha = if (maxWidth < 300.dp || letra > 1.4f) 2 else 3
        Column(verticalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
            itens.chunked(porLinha).forEach { linha ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
                    linha.forEach { it(Modifier.weight(1f).fillMaxHeight()) }
                    repeat(porLinha - linha.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** Música que ficou pela metade: quanto falta e o play para voltar de onde parou. */
@Composable
internal fun LinhaContinuar(track: Track, atMs: Long, onResume: (Track, Long) -> Unit, capa: Dp, botao: Dp) {
    val c = LocalBlocos.current
    Linha(
        track.title,
        stringResource(R.string.fy_time_left, track.artist, formatDuration((track.durationMs - atMs).coerceAtLeast(0L))),
        { onResume(track, atMs) },
        arte = { AlbumArt(track, Modifier.size(capa), corner = capa * 0.24f) },
    ) {
        BotaoIcone(
            SonivellTheme.icons.play, stringResource(R.string.cd_play_item, track.title), { onResume(track, atMs) },
            lado = botao, icon = 18.dp, canto = botao * 0.34f, fundo = c.alto, tinta = c.texto,
        )
    }
}

private fun greeting(): Int = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 5..11 -> R.string.greeting_morning
    in 12..17 -> R.string.greeting_afternoon
    else -> R.string.greeting_evening
}
