package com.juscelino.sonivell.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos

/** Botão com a ordem atual; abre a folha "Ordenar por" com as opções da lista e a ordem inversa. */
@Composable
fun <T> SortMenuButton(
    options: List<T>,
    selected: T,
    label: (T) -> Int,
    reversed: Boolean,
    onSelect: (T) -> Unit,
    onToggleReversed: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val current = stringResource(label(selected))
    val descricao = stringResource(R.string.cd_sort_by, current)
    Botao(
        current, { open = true }, Modifier.semantics { contentDescription = descricao },
        TipoBotao.Neutro, SonivellTheme.icons.sort, altura = 44.dp, estilo = Textos.botaoMenor, margem = 14.dp,
    )
    if (open) {
        FolhaDeOrdem(options.map { stringResource(label(it)) }, options.indexOf(selected), reversed, { onSelect(options[it]) }, onToggleReversed) { open = false }
    }
}
