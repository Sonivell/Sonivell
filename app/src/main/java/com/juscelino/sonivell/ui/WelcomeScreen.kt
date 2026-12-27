package com.juscelino.sonivell.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.smart.SmartProgress
import com.juscelino.sonivell.ui.components.BarrasDaAnalise
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.IconesDoSistemaEscuros
import com.juscelino.sonivell.ui.components.LadrilhoIcone
import com.juscelino.sonivell.ui.components.Linha
import com.juscelino.sonivell.ui.components.ListaCarregando
import com.juscelino.sonivell.ui.components.OndaGrossa
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

/** Tela de abertura: enche a altura quando cabe, com o botão no pé, e rola em tela baixa ou letra grande. */
@Composable
private fun Abertura(fundo: Color, espaco: Dp, botao: @Composable () -> Unit, conteudo: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(fundo).safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = Medidas.larguraMaxima).verticalScroll(rememberScrollState()).heightIn(min = maxHeight).fillMaxWidth()
                .padding(start = Medidas.margem, end = Medidas.margem, top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(espaco), content = conteudo)
            Box(Modifier.padding(top = espaco)) { botao() }
        }
    }
}

/** Primeira tela, antes do acesso aos arquivos: o que o Sonivell lê e que nada sai do aparelho. */
@Composable
internal fun PermissionScreen(
    permanentlyDenied: Boolean = false,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit = onRequest,
) {
    val icons = SonivellTheme.icons
    IconesDoSistemaEscuros()
    Abertura(
        LocalBlocos.current.destaque,
        18.dp,
        {
            if (permanentlyDenied) {
                Botao(stringResource(R.string.permission_open_settings), onOpenSettings, Modifier.fillMaxWidth(), TipoBotao.SobreBloco, altura = 62.dp)
            } else {
                Botao(stringResource(R.string.permission_allow), onRequest, Modifier.fillMaxWidth(), TipoBotao.SobreBloco, altura = 62.dp)
            }
        },
    ) {
        OndaGrossa(Modifier.padding(top = 26.dp).fillMaxWidth().height(170.dp), voltas = 2, traco = 36.dp)
        Titulo(stringResource(R.string.permission_title), Titulos.abertura, Modifier.padding(top = 12.dp), cor = Bloco.Tinta)
        Text(
            stringResource(if (permanentlyDenied) R.string.permission_denied_settings else R.string.permission_message),
            color = Bloco.Tinta, style = Textos.aviso,
        )
        Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Ponto(icons.libraryActive, stringResource(R.string.permission_point_audio), stringResource(R.string.permission_point_audio_text))
            Ponto(icons.lockFilled, stringResource(R.string.welcome_point_private), stringResource(R.string.welcome_point_private_text))
        }
    }
}

@Composable
private fun Ponto(icone: ImageVector, titulo: String, texto: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(46.dp).clip(RoundedCornerShape(Medidas.cantoChip)).background(Bloco.Tinta), contentAlignment = Alignment.Center) {
            Icon(icone, null, Modifier.size(24.dp), tint = LocalBlocos.current.destaque)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(titulo, color = Bloco.Tinta, style = Textos.nomeMaior)
            Text(texto, color = Bloco.Tinta, style = Textos.apoioMaior)
        }
    }
}

/**
 * Primeira abertura: conta quantas músicas foram achadas, mostra o Smart analisando e deixa claro que o
 * app já funciona enquanto isso (e que nada sai do aparelho).
 */
@Composable
internal fun WelcomeScreen(trackCount: Int, loading: Boolean, smartAvailable: Boolean, progress: SmartProgress, onDone: () -> Unit) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    BackHandler(onBack = onDone)
    Abertura(c.fundo, 20.dp, { Botao(stringResource(R.string.welcome_start), onDone, Modifier.fillMaxWidth(), altura = 62.dp) }) {
        Titulo(stringResource(if (loading) R.string.welcome_title_loading else R.string.welcome_title), Titulos.aviso, Modifier.padding(top = 34.dp))
        Text(
            if (loading) stringResource(R.string.welcome_sub_loading)
            else pluralStringResource(if (smartAvailable) R.plurals.welcome_sub_smart else R.plurals.welcome_sub, trackCount, trackCount),
            color = c.apoio, style = Textos.aviso,
        )
        if (loading) {
            ListaCarregando(3)
        } else if (smartAvailable && progress.total > 0) {
            BlocoCor(Bloco.Lilas) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icons.smartFilled, null, Modifier.size(24.dp), tint = Bloco.Tinta)
                    Text(stringResource(R.string.welcome_smart_listening), color = Bloco.Tinta, style = Textos.botao)
                }
                BarrasDaAnalise(progress.analysed.toFloat() / progress.total, altura = 96.dp)
                Text(stringResource(R.string.welcome_smart_progress, progress.analysed, progress.total), color = Bloco.Tinta, style = Textos.contagem)
                Text(stringResource(R.string.welcome_smart_background), color = Bloco.Tinta, style = Textos.apoioMaior)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Linha(
                stringResource(R.string.welcome_point_now), stringResource(if (smartAvailable) R.string.welcome_point_now_text_smart else R.string.welcome_point_now_text), null,
                arte = { LadrilhoIcone(icons.checkCircleFilled, c.destaque) },
            )
            if (smartAvailable) Linha(
                stringResource(R.string.welcome_point_better), stringResource(R.string.welcome_point_better_text), null,
                arte = { LadrilhoIcone(icons.trendUpFilled, Bloco.Pessego) },
            )
            Linha(
                stringResource(R.string.welcome_point_private), stringResource(R.string.welcome_point_private_text), null,
                arte = { LadrilhoIcone(icons.lockFilled, c.neutro) },
            )
        }
    }
}
