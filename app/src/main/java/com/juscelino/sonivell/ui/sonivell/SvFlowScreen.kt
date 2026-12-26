package com.juscelino.sonivell.ui.sonivell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.ForYouState
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.data.formatDuration
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.IconesDoSistemaEscuros
import com.juscelino.sonivell.ui.components.Linha
import com.juscelino.sonivell.ui.components.OndaGrossa
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

/**
 * Seu Flow de hoje: a tela abre na cor de destaque, com a onda e um botão principal só. O que ficou
 * pela metade e as favoritas esquecidas sobem numa folha, por cima.
 */
@Composable
fun SvFlowScreen(
    forYou: ForYouState,
    allTracks: List<Track>,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onPlay: (List<Track>, Int) -> Unit,
    onResume: (Track, Long) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onCustomize: () -> Unit,
) {
    IconesDoSistemaEscuros()
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    val flow = forYou.thisHour.ifEmpty { listOfNotNull(forYou.pick) }.ifEmpty { allTracks.take(30) }
    val temFolha = forYou.unfinished.isNotEmpty() || forYou.forgottenFavorites.isNotEmpty()
    val coluna = Modifier.widthIn(max = Medidas.larguraMaxima).fillMaxWidth()
    Column(
        Modifier.fillMaxSize().background(if (temFolha) c.fundo else c.destaque).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().background(c.destaque), contentAlignment = Alignment.TopCenter) {
            Column(
                coluna.padding(start = Medidas.margem, top = contentPadding.calculateTopPadding() + 16.dp, end = Medidas.margem, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(Medidas.entreBlocos),
            ) {
                BotaoIcone(icons.back, stringResource(R.string.cd_back), onBack, fundo = Bloco.VeuTinta, tinta = Bloco.Tinta)
                Titulo(stringResource(R.string.sv_flow_title), Titulos.capa, cor = Bloco.Tinta)
                Text(stringResource(R.string.sv_flow_sub), color = Bloco.Tinta, style = Textos.destaque)
                OndaGrossa(Modifier.fillMaxWidth().height(150.dp), voltas = 2, traco = 34.dp)
                Text(stringResource(R.string.sv_flow_desc), color = Bloco.Tinta, style = Textos.explicacao)
                Botao(
                    stringResource(R.string.sv_play_now), { if (flow.isNotEmpty()) onPlay(flow, 0) }, Modifier.fillMaxWidth(),
                    tipo = TipoBotao.SobreBloco, icone = icons.play, altura = 62.dp, corDoTexto = c.destaque,
                )
                Botao(stringResource(R.string.sv_customize), onCustomize, Modifier.fillMaxWidth(), tipo = TipoBotao.DiscretoNoBloco, icone = icons.rules)
            }
        }
        if (temFolha) Box(Modifier.fillMaxWidth().background(c.destaque)) {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = Medidas.cantoDestaque, topEnd = Medidas.cantoDestaque)).background(c.fundo),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    coluna.navigationBarsPadding().padding(start = Medidas.margem, top = 24.dp, end = Medidas.margem, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (forYou.unfinished.isNotEmpty()) {
                        TituloSecao(stringResource(R.string.fy_continue))
                        forYou.unfinished.take(4).forEach { t ->
                            LinhaContinuar(t, forYou.resumeAtMs[t.id] ?: 0L, onResume, capa = 52.dp, botao = 44.dp)
                        }
                    }
                    if (forYou.forgottenFavorites.isNotEmpty()) {
                        TituloSecao(stringResource(R.string.fy_forgotten))
                        forYou.forgottenFavorites.take(4).forEachIndexed { i, t ->
                            Linha(t.title, t.artist, { onPlay(forYou.forgottenFavorites, i) }, arte = { AlbumArt(t, Modifier.size(52.dp), corner = 12.dp) }) {
                                Text(formatDuration(t.durationMs), color = c.apoio, style = Textos.duracao)
                                BotaoIcone(icons.more, stringResource(R.string.cd_track_options, t.title), { onTrackMenu(t) }, lado = 44.dp, fundo = Color.Transparent, tinta = c.apoio)
                            }
                        }
                    }
                }
            }
        } else Box(Modifier.navigationBarsPadding())
    }
}
