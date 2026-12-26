package com.juscelino.sonivell.ui.sonivell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.smart.SmartProgress
import com.juscelino.sonivell.ui.components.BarrasDaAnalise
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Cabecalho
import com.juscelino.sonivell.ui.components.LadrilhoIcone
import com.juscelino.sonivell.ui.components.Linha
import com.juscelino.sonivell.ui.components.TelaColuna
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

/** Análise do som: o progresso real do Smart ouvindo a biblioteca, tudo no aparelho. */
@Composable
fun SvAnalysisScreen(progress: SmartProgress, contentPadding: PaddingValues, onBack: () -> Unit) {
    val icons = SonivellTheme.icons
    val fracao = if (progress.total > 0) (progress.analysed.toFloat() / progress.total).coerceIn(0f, 1f) else 0f
    TelaColuna(contentPadding, espaco = 20.dp) {
        Cabecalho(stringResource(R.string.sv_analysis_title), onBack, apoio = stringResource(R.string.sv_analysis_sub))
        BlocoCor(Bloco.Lilas, canto = Medidas.cantoDestaque) {
            Titulo("${(fracao * 100).toInt()}%", Titulos.numeroGigante, cor = Bloco.Tinta, maxLinhas = 1)
            Text(stringResource(R.string.sv_analysis_done), color = Bloco.Tinta, style = Textos.nomeDaFila)
            BarrasDaAnalise(fracao)
            Text(stringResource(R.string.sv_analysis_count, progress.analysed, progress.total), color = Bloco.Tinta, style = Textos.botao)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Linha(
                stringResource(R.string.analysis_works), stringResource(R.string.analysis_works_hint), null,
                arte = { LadrilhoIcone(icons.smartFilled, LocalBlocos.current.destaque) },
            )
            Linha(
                stringResource(R.string.analysis_private), stringResource(R.string.analysis_private_hint), null,
                arte = { LadrilhoIcone(icons.lockFilled, LocalBlocos.current.neutro) },
            )
        }
    }
}
