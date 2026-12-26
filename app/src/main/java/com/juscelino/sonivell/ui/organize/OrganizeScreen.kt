package com.juscelino.sonivell.ui.organize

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.DuplicateGroup
import com.juscelino.sonivell.data.MetadataIssues
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.Cabecalho
import com.juscelino.sonivell.ui.components.Cartao
import com.juscelino.sonivell.ui.components.Etiqueta
import com.juscelino.sonivell.ui.components.Lado
import com.juscelino.sonivell.ui.components.LadrilhoIcone
import com.juscelino.sonivell.ui.components.Linha
import com.juscelino.sonivell.ui.components.ListaVazia
import com.juscelino.sonivell.ui.components.Segmentos
import com.juscelino.sonivell.ui.components.TelaLista
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.components.parte
import com.juscelino.sonivell.ui.components.respiro
import com.juscelino.sonivell.ui.sonivell.count
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import java.util.Locale

data class OrganizeActions(
    val onBack: () -> Unit,
    /** Apaga as outras cópias do grupo (o Android pede confirmação). */
    val onDeleteCopies: (List<Track>) -> Unit,
    val onNotDuplicate: (DuplicateGroup) -> Unit,
    val onPlay: (Track) -> Unit,
    val onResetIgnored: () -> Unit,
    val onEdit: (Track) -> Unit = {},
)

/** Organizar biblioteca: as músicas repetidas e as que estão sem alguma informação. */
@Composable
fun OrganizeScreen(
    duplicates: List<DuplicateGroup>,
    issues: MetadataIssues,
    canDelete: Boolean,
    contentPadding: PaddingValues,
    actions: OrganizeActions,
    abaInicial: Int = 0,
) {
    val c = LocalBlocos.current
    var tab by rememberSaveable { mutableIntStateOf(abaInicial) }
    val grupos = listOf(
        R.string.missing_genre to issues.noGenre,
        R.string.missing_year to issues.noYear,
        R.string.missing_album to issues.noAlbum,
        R.string.missing_artist to issues.noArtist,
        R.string.missing_title to issues.noTitle,
    )
    var aberto by rememberSaveable { mutableIntStateOf(-1) }
    // Abre já no menor grupo que tem música: é o mais rápido de resolver.
    val mostrado = if (aberto >= 0) aberto else grupos.withIndex().filter { it.value.second.isNotEmpty() }.minByOrNull { it.value.second.size }?.index ?: 0

    TelaLista(contentPadding) {
        parte("titulo", topo = 0.dp) { Cabecalho(stringResource(R.string.organize), actions.onBack) }
        parte("abas") { Segmentos(listOf(stringResource(R.string.duplicates), stringResource(R.string.missing_tags)), tab, { tab = it }) }
        if (tab == 0) {
            if (duplicates.isEmpty()) {
                parte("sem-duplicatas") { ListaVazia(stringResource(R.string.duplicates_none_title), stringResource(R.string.duplicates_none), null) {} }
            } else {
                parte("dica") { Text(stringResource(R.string.duplicates_hint), color = c.apoio, style = Textos.explicacao) }
            }
            items(duplicates, key = { it.key + it.tracks.first().id }) { g -> Column(Lado.padding(top = 16.dp)) { Duplicata(g, canDelete, actions) } }
            if (duplicates.isNotEmpty() && canDelete) {
                parte("aviso") { Text(stringResource(R.string.duplicates_confirm), Modifier.fillMaxWidth(), color = c.apoio, style = Textos.apoioMaior, textAlign = TextAlign.Center) }
            }
            parte("rever", topo = 8.dp) {
                Botao(stringResource(R.string.duplicates_reset), actions.onResetIgnored, Modifier.fillMaxWidth(), TipoBotao.Neutro, fundoProprio = Color.Transparent)
            }
        } else {
            if (issues.total == 0) {
                parte("tudo-certo") { ListaVazia(stringResource(R.string.missing_none_title), stringResource(R.string.missing_none), null) {} }
                return@TelaLista
            }
            parte("numeros", topo = 18.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
                    // "Sem título" quase nunca acontece: só entra quando existe.
                    grupos.filterIndexed { i, g -> i < 4 || g.second.isNotEmpty() }.withIndex().chunked(2).forEach { par ->
                        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
                            par.forEach { (i, g) ->
                                NumeroDoGrupo(count(g.second.size), stringResource(g.first), listOf(Bloco.Pessego, Bloco.Lilas).getOrNull(i), i == mostrado, Modifier.weight(1f).fillMaxHeight()) { aberto = i }
                            }
                        }
                    }
                }
            }
            val (nome, faixas) = grupos[mostrado]
            parte("lista-titulo", topo = 18.dp) { TituloSecao(stringResource(nome)) }
            respiro("info")
            items(faixas.take(100), key = { "g$mostrado-${it.id}" }) { t ->
                Linha(
                    t.title, t.folder.trimEnd('/').substringAfterLast('/').ifBlank { t.artist }, { actions.onPlay(t) }, Lado,
                    arte = { LadrilhoIcone(SonivellTheme.icons.questionFilled, lado = 52.dp) },
                ) { Botao(stringResource(R.string.edit), { actions.onEdit(t) }, tipo = TipoBotao.Neutro, altura = 44.dp, estilo = Textos.botaoMenor, margem = 14.dp) }
            }
        }
    }
}

@Composable
private fun NumeroDoGrupo(valor: String, nome: String, cor: Color?, aberto: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalBlocos.current
    Column(
        modifier
            .clip(RoundedCornerShape(Medidas.cantoCartao))
            .background(cor ?: c.cartao)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { selected = aberto }
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Titulo(valor, Titulos.tela, cor = if (cor != null) Bloco.Tinta else c.texto)
        Text(nome, color = if (cor != null) Bloco.Tinta else c.apoio, style = Textos.sobreBloco)
    }
}

@Composable
private fun Duplicata(g: DuplicateGroup, canDelete: Boolean, actions: OrganizeActions) {
    val c = LocalBlocos.current
    Cartao {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Titulo(g.keep.title, Titulos.secao, maxLinhas = 2)
                Text(g.keep.artist, color = c.apoio, style = Textos.apoioMaior)
            }
            g.tracks.forEach { t ->
                val tamanho = t.sizeBytes?.let { String.format(Locale.getDefault(), "%.1f MB", it / 1_048_576f) }
                Linha(
                    t.formatLabel ?: t.fileName.orEmpty(),
                    listOfNotNull(t.folder.trimEnd('/').substringAfterLast('/').ifBlank { null }, tamanho).joinToString(" · "),
                    { actions.onPlay(t) },
                    arte = { AlbumArt(t, Modifier.size(48.dp), corner = 12.dp) },
                ) { if (t.id == g.keep.id) Etiqueta(stringResource(R.string.keep), c.destaque) }
            }
            Row(Modifier.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (canDelete) Botao(
                    stringResource(R.string.delete_others), { actions.onDeleteCopies(g.tracks.filter { it.id != g.keep.id }) }, Modifier.weight(1f), TipoBotao.Perigo,
                    altura = 48.dp, estilo = Textos.botaoMenor, margem = 8.dp, fundoProprio = c.alto,
                )
                Botao(
                    stringResource(R.string.not_duplicates), { actions.onNotDuplicate(g) }, Modifier.weight(1f), TipoBotao.Neutro,
                    altura = 48.dp, estilo = Textos.botaoMenor, margem = 8.dp, fundoProprio = Color.Transparent,
                )
            }
        }
    }
}
