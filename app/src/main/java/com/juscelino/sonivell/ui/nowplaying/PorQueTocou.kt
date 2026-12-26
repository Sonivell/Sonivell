package com.juscelino.sonivell.ui.nowplaying

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.OndaGrossa
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import androidx.compose.foundation.layout.PaddingValues


/** Por que a faixa atual está tocando ("Por que tocou", no menu de opções). */
sealed interface PlayReason {
    /** Escolhida pelo Smart por soar parecido com [seed]. */
    data class Smart(
        val seed: Track,
        /** Subiu na fila pelo gosto aprendido: período do dia (0 madrugada … 3 noite), -1 = gosto geral, null = não. */
        val taste: Int? = null,
    ) : PlayReason

    /** É a faixa de onde o mix Smart partiu. */
    data object MixStart : PlayReason
    data object Shuffle : PlayReason
    data object Chosen : PlayReason
}

/** No menu do player: a frase curta do porquê e o caminho para os detalhes. Só na edição Smart. */
@Composable
fun BlocoPorQue(reason: PlayReason, sourceLabel: String, onDetalhes: () -> Unit) {
    BlocoCor(Bloco.Lilas, canto = Medidas.cantoFaixa, padding = PaddingValues(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 4.dp), espaco = 2.dp, onClick = onDetalhes) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(SonivellTheme.icons.smartFilled, null, Modifier.size(22.dp), tint = Bloco.Tinta)
            Text(
                if (reason is PlayReason.Smart) stringResource(R.string.why_line_smart, reason.seed.title) else motivo(reason, sourceLabel),
                Modifier.weight(1f), color = Bloco.Tinta, style = Textos.origem,
            )
        }
        Box(Modifier.heightIn(min = 44.dp), contentAlignment = Alignment.CenterStart) {
            Text(stringResource(R.string.why_details), color = Bloco.Tinta, style = Textos.rotulo.copy(textDecoration = TextDecoration.Underline))
        }
    }
}

@Composable
private fun motivo(reason: PlayReason, sourceLabel: String): String = when (reason) {
    is PlayReason.Smart -> stringResource(R.string.why_smart, reason.seed.title, reason.seed.artist)
    PlayReason.MixStart -> stringResource(R.string.why_seed)
    PlayReason.Shuffle -> stringResource(R.string.why_shuffle, sourceLabel)
    PlayReason.Chosen -> stringResource(R.string.why_source, sourceLabel)
}

/** A folha "Por que tocou": a música de onde veio, a onda no meio e a que está tocando. */
@Composable
fun PorQueTocou(track: Track, reason: PlayReason, sourceLabel: String, onFechar: () -> Unit) {
    val c = LocalBlocos.current
    Titulo(stringResource(R.string.tab_why), Titulos.folha)
    if (reason is PlayReason.Smart) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AlbumArt(reason.seed, Modifier.size(92.dp), corner = Medidas.cantoCartao)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                OndaGrossa(Modifier.widthIn(max = 120.dp).fillMaxWidth().height(44.dp), voltas = 2, traco = 10.dp, cor = c.texto)
            }
            AlbumArt(track, Modifier.size(92.dp), corner = Medidas.cantoCartao)
        }
    }
    Text(motivo(reason, sourceLabel), color = c.texto, style = Textos.destaque)
    (reason as? PlayReason.Smart)?.taste?.let { parte ->
        Text(
            stringResource(
                when (parte) {
                    0 -> R.string.why_taste_0
                    1 -> R.string.why_taste_1
                    2 -> R.string.why_taste_2
                    3 -> R.string.why_taste_3
                    else -> R.string.why_taste_any
                },
            ),
            color = c.apoio, style = Textos.corpo,
        )
    }
    if (reason is PlayReason.Smart || reason == PlayReason.MixStart) {
        BlocoCor(Bloco.Lilas, canto = Medidas.cantoFaixa, padding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)) {
            Text(stringResource(R.string.why_smart_hint), color = Bloco.Tinta, style = Textos.sobreBloco)
        }
    }
    Botao(stringResource(R.string.close), onFechar, Modifier.fillMaxWidth(), TipoBotao.Neutro, fundoProprio = c.alto)
}
