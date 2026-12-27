package com.juscelino.sonivell.update

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos

/** O botão de atualização do Sobre: um só, que muda de texto conforme o passo. */
@Composable
fun BlocoDeAtualizacao(estado: EstadoDaAtualizacao, onBuscar: () -> Unit, onBaixar: (VersaoNova) -> Unit, onInstalar: () -> Unit, onCancelar: () -> Unit) {
    val context = LocalContext.current
    val icons = SonivellTheme.icons
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (estado) {
            is EstadoDaAtualizacao.Disponivel -> Botao(
                stringResource(R.string.update_download, estado.versao.nome, Formatter.formatShortFileSize(context, estado.versao.bytes)),
                { onBaixar(estado.versao) }, Modifier.fillMaxWidth(), icone = icons.downloadFilled,
            )
            is EstadoDaAtualizacao.Baixando -> Botao(
                stringResource(R.string.update_downloading, (estado.fracao * 100).toInt()), onCancelar, Modifier.fillMaxWidth(), TipoBotao.Neutro, icons.close,
            )
            is EstadoDaAtualizacao.Pronto -> Botao(stringResource(R.string.update_install, estado.versao.nome), onInstalar, Modifier.fillMaxWidth(), icone = icons.downloadFilled)
            EstadoDaAtualizacao.Procurando -> Botao(stringResource(R.string.update_checking), {}, Modifier.fillMaxWidth(), TipoBotao.Neutro, icons.refreshFilled, ativo = false)
            else -> Botao(stringResource(R.string.update_check), onBuscar, Modifier.fillMaxWidth(), TipoBotao.Neutro, icons.refreshFilled)
        }
        val aviso = when (estado) {
            EstadoDaAtualizacao.EmDia -> R.string.update_current
            EstadoDaAtualizacao.SemConexao -> R.string.update_offline
            EstadoDaAtualizacao.Falhou -> R.string.update_failed
            is EstadoDaAtualizacao.Pronto -> if (estado.erroInstalador) R.string.update_install_error else R.string.update_install_hint
            else -> null
        }
        if (aviso != null) Text(stringResource(aviso), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = LocalBlocos.current.apoio, style = Textos.apoioMaior)
    }
}
