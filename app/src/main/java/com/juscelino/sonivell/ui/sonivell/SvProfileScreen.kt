package com.juscelino.sonivell.ui.sonivell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.CartaoDeLinhas
import com.juscelino.sonivell.ui.components.LadrilhoIcone
import com.juscelino.sonivell.ui.components.LinhaQueAbre
import com.juscelino.sonivell.ui.components.OndaGrossa
import com.juscelino.sonivell.ui.components.TelaColuna
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.peca
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

/** Perfil: o tempo ouvido no mês num bloco grande, os números da biblioteca e os atalhos. */
@Composable
fun SvProfileScreen(
    trackCount: Int,
    artistCount: Int,
    monthListenedMs: Long,
    smartAvailable: Boolean,
    /** Músicas já analisadas pelo motor e o total da biblioteca. */
    analysed: Int,
    analysisTotal: Int,
    contentPadding: PaddingValues,
    onStats: () -> Unit,
    onRetro: () -> Unit,
    onSettings: () -> Unit,
    onAnalysis: () -> Unit,
) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    TelaColuna(contentPadding, espaco = 20.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Titulo(stringResource(R.string.nav_profile), Titulos.tela)
                Text(stringResource(R.string.sv_profile_sub), color = c.apoio, style = Textos.corpo)
            }
            BotaoIcone(icons.settingsFilled, stringResource(R.string.sv_row_settings), onSettings)
        }

        BlocoCor(Bloco.Pessego, canto = Medidas.cantoDestaque) {
            Text(stringResource(R.string.profile_month), color = Bloco.Tinta, style = Textos.ladrilho)
            Titulo(tempoDeMusica(monthListenedMs), Titulos.destaque, cor = Bloco.Tinta)
            OndaGrossa(Modifier.fillMaxWidth().height(70.dp), voltas = 3, traco = 18.dp)
            Botao(stringResource(R.string.retro_title), onRetro, Modifier.padding(top = 6.dp).fillMaxWidth(), TipoBotao.SobreBloco)
        }

        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
            Numero(count(trackCount), stringResource(R.string.sv_stat_songs), Modifier.weight(1f).fillMaxHeight())
            Numero(count(artistCount), stringResource(R.string.sv_stat_artists), Modifier.weight(1f).fillMaxHeight())
        }

        CartaoDeLinhas(
            listOfNotNull(
                peca {
                    LinhaQueAbre(stringResource(R.string.sv_row_profile), stringResource(R.string.sv_row_profile_hint), onStats) {
                        LadrilhoIcone(icons.trendUpFilled, c.destaque)
                    }
                },
                if (!smartAvailable) null else peca {
                    LinhaQueAbre(stringResource(R.string.sv_analysis_title), stringResource(R.string.sv_analysis_count, analysed, analysisTotal), onAnalysis) {
                        LadrilhoIcone(icons.smartFilled, Bloco.Lilas)
                    }
                },
            ),
        )
    }
}

/** "26 horas de música"; antes da primeira hora, em minutos. */
@Composable
private fun tempoDeMusica(ms: Long): String {
    val minutos = (ms / 60_000L).toInt()
    val horas = minutos / 60
    return if (horas > 0) pluralStringResource(R.plurals.profile_hours, horas, horas) else pluralStringResource(R.plurals.profile_minutes, minutos, minutos)
}

/** Um número grande com o que ele conta embaixo. */
@Composable
internal fun Numero(valor: String, nome: String, modifier: Modifier = Modifier, menor: Boolean = false) {
    val c = LocalBlocos.current
    Column(
        modifier.clip(RoundedCornerShape(Medidas.cantoCartao)).background(c.cartao)
            .padding(horizontal = if (menor) 14.dp else 18.dp, vertical = if (menor) 16.dp else 18.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Titulo(valor, if (menor) Titulos.folha else Titulos.bloco, maxLinhas = 1)
        Text(nome, color = c.apoio, style = if (menor) Textos.apoio else Textos.apoioMaior)
    }
}

/** Contagem com separador de milhar ("1.990"). */
internal fun count(n: Int): String = String.format(java.util.Locale.getDefault(), "%,d", n)
