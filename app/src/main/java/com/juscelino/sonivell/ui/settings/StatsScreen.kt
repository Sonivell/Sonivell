package com.juscelino.sonivell.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.StatsPeriod
import com.juscelino.sonivell.data.StatsState
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Cabecalho
import com.juscelino.sonivell.ui.components.Grafico
import com.juscelino.sonivell.ui.components.Linha
import com.juscelino.sonivell.ui.components.ListaVazia
import com.juscelino.sonivell.ui.components.Segmentos
import com.juscelino.sonivell.ui.components.TelaColuna
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.components.tempoLongo
import com.juscelino.sonivell.ui.sonivell.Numero
import com.juscelino.sonivell.ui.sonivell.count
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import java.text.DateFormatSymbols

private val Periodos = listOf(
    StatsPeriod.Semana to R.string.period_week,
    StatsPeriod.Mes to R.string.period_month,
    StatsPeriod.Ano to R.string.period_year,
    StatsPeriod.Tudo to R.string.period_all,
)

/** Seu perfil sonoro: o tempo ouvido em destaque, os números, os mais ouvidos e os gráficos. */
@Composable
fun StatsScreen(
    stats: StatsState,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onPeriod: (StatsPeriod) -> Unit,
    onPlayTrack: (Track) -> Unit,
    onRetro: () -> Unit,
    /** Uma música do artista ou do gênero, para a capa da lista. */
    capaDoArtista: (String) -> Track?,
    capaDoGenero: (String) -> Track?,
) {
    TelaColuna(contentPadding) {
        Cabecalho(stringResource(R.string.sv_row_profile), onBack)
        Segmentos(Periodos.map { stringResource(it.second) }, Periodos.indexOfFirst { it.first == stats.period }, { onPeriod(Periodos[it].first) })

        if (stats.isEmpty) {
            ListaVazia(stringResource(R.string.stats_empty_title), stringResource(R.string.stats_empty), null) {}
            return@TelaColuna
        }

        BlocoCor(Bloco.Pessego, canto = Medidas.cantoDestaque) {
            Text(stringResource(R.string.stats_listened_time), color = Bloco.Tinta, style = Textos.ladrilho)
            Titulo(tempoLongo(stats.listenedMs), Titulos.capa, cor = Bloco.Tinta)
            comparison(stats)?.let { Text(it, color = Bloco.Tinta, style = Textos.sobreBloco) }
        }

        val numeros = listOf(
            count(stats.plays) to pluralStringResource(R.plurals.stats_plays_name, stats.plays),
            count(stats.distinctTracks) to stringResource(R.string.stats_distinct),
            count(stats.firstListens) to stringResource(R.string.stats_first),
        )
        // Com a letra grande, um embaixo do outro.
        if (LocalDensity.current.fontScale > 1.3f) {
            numeros.forEach { (n, nome) -> Numero(n, nome, Modifier.fillMaxWidth(), menor = true) }
        } else {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
                numeros.forEach { (n, nome) -> Numero(n, nome, Modifier.weight(1f).fillMaxHeight(), menor = true) }
            }
        }

        FaixaDoMes(onRetro)

        if (stats.topTracks.isNotEmpty()) Ranking(R.string.stats_top_tracks) {
            stats.topTracks.forEachIndexed { i, r ->
                Posicao(i + 1, r.item.title, pluralStringResource(R.plurals.times_count, r.plays, r.plays), r.item, redondo = false) { onPlayTrack(r.item) }
            }
        }
        if (stats.topArtists.isNotEmpty()) Ranking(R.string.stats_top_artists) {
            stats.topArtists.forEachIndexed { i, r -> Posicao(i + 1, r.item, tempoLongo(r.listenedMs), capaDoArtista(r.item), redondo = true) }
        }
        if (stats.topAlbums.isNotEmpty()) Ranking(R.string.stats_top_albums) {
            stats.topAlbums.forEachIndexed { i, r -> Posicao(i + 1, r.item.album, tempoLongo(r.listenedMs), r.item, redondo = false) }
        }
        if (stats.topGenres.isNotEmpty()) Ranking(R.string.stats_top_genres) {
            stats.topGenres.forEachIndexed { i, r -> Posicao(i + 1, r.item, tempoLongo(r.listenedMs), capaDoGenero(r.item), redondo = false) }
        }

        val minutos = stringResource(R.string.stats_minutes_label)
        TituloSecao(stringResource(R.string.stats_by_hour)) { Text(minutos, color = LocalBlocos.current.apoio, style = Textos.apoio) }
        // De três em três horas: 24 barras finas não dão para ler no celular.
        Grafico(stats.byHour.chunked(3).map { it.sum() }, (0 until 24 step 3).map { "${it}h" }, minutos)

        TituloSecao(stringResource(R.string.stats_by_weekday)) { Text(minutos, color = LocalBlocos.current.apoio, style = Textos.apoio) }
        val dias = remember { DateFormatSymbols.getInstance().shortWeekdays.drop(1).map { it.trimEnd('.') } } // índice 0 = domingo
        // A semana começa na segunda.
        val ordem = listOf(1, 2, 3, 4, 5, 6, 0)
        Grafico(ordem.map { stats.byWeekday.getOrElse(it) { 0L } }, ordem.map { dias.getOrElse(it) { "" } }, minutos)
    }
}

/** "Seu mês em música", no destaque: leva para a retrospectiva. */
@Composable
private fun FaixaDoMes(onRetro: () -> Unit) {
    val icons = SonivellTheme.icons
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Medidas.cantoCartao))
            .background(LocalBlocos.current.destaque)
            .clickable(role = Role.Button, onClick = onRetro)
            .padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icons.calendarFilled, null, Modifier.size(30.dp), tint = Bloco.Tinta)
        Column(Modifier.weight(1f)) {
            Titulo(stringResource(R.string.retro_title), Titulos.secao, cor = Bloco.Tinta)
            Text(stringResource(R.string.retro_hint), color = Bloco.Tinta, style = Textos.artista)
        }
        Icon(icons.chevron, null, Modifier.size(20.dp), tint = Bloco.Tinta)
    }
}

@Composable
private fun Ranking(titulo: Int, linhas: @Composable () -> Unit) {
    Column {
        TituloSecao(stringResource(titulo), Modifier.padding(bottom = 7.dp))
        linhas()
    }
}

@Composable
private fun Posicao(numero: Int, nome: String, apoio: String, capa: Track?, redondo: Boolean, onClick: (() -> Unit)? = null) {
    Linha(nome, apoio, onClick, arte = {
        Row(horizontalArrangement = Arrangement.spacedBy(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("$numero", Modifier.widthIn(min = 28.dp), color = LocalBlocos.current.texto, style = Titulos.cartao, maxLines = 1)
            AlbumArt(capa, Modifier.size(48.dp), corner = if (redondo) 24.dp else 12.dp)
        }
    })
}

/** "Mais/menos que no período anterior", quando dá para comparar. */
@Composable
private fun comparison(stats: StatsState): String? {
    val prev = stats.previousListenedMs ?: return null
    if (prev <= 0) return null
    val change = ((stats.listenedMs - prev) * 100 / prev).toInt()
    return if (change >= 0) stringResource(R.string.stats_more, change) else stringResource(R.string.stats_less, -change)
}
