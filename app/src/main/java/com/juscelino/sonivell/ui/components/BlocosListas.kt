package com.juscelino.sonivell.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.data.formatDuration
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

/** Margem lateral das telas. */
internal val Lado = Modifier.padding(horizontal = Medidas.margem)

/** Tela que rola em lista: fundo do tema, conteúdo no centro em tela larga e espaço para as barras. */
@Composable
fun TelaLista(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    estado: LazyListState = rememberLazyListState(),
    topo: Dp = 16.dp,
    conteudo: LazyListScope.() -> Unit,
) {
    Box(modifier.fillMaxSize().background(LocalBlocos.current.fundo), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = Medidas.larguraMaxima).fillMaxSize(),
            state = estado,
            contentPadding = PaddingValues(top = contentPadding.calculateTopPadding() + topo, bottom = contentPadding.calculateBottomPadding() + 24.dp),
            content = conteudo,
        )
    }
}

/** Uma parte da [TelaLista], com o espaço de cima e a margem. [solta] tira a margem, para o que rola de lado. */
fun LazyListScope.parte(chave: String, topo: Dp = Medidas.entreBlocos, solta: Boolean = false, conteudo: @Composable () -> Unit) {
    item(key = chave) {
        Box((if (solta) Modifier else Lado).padding(top = topo).fillMaxWidth()) { conteudo() }
    }
}

/** Espaço entre o título de uma parte e a primeira linha da lista dela. */
fun LazyListScope.respiro(chave: String) = item(key = "respiro-$chave") { Box(Modifier.height(14.dp)) }

/** Tela de formulário ou de ajustes, que rola inteira. */
@Composable
fun TelaColuna(contentPadding: PaddingValues, espaco: Dp = Medidas.entreBlocos, conteudo: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(LocalBlocos.current.fundo).imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = Medidas.larguraMaxima)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = Medidas.margem, end = Medidas.margem,
                    top = contentPadding.calculateTopPadding() + 16.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(espaco),
            content = conteudo,
        )
    }
}

/** Voltar, os botões da direita e, embaixo, o título da tela. */
@Composable
fun Cabecalho(titulo: String, onBack: () -> Unit, apoio: String? = null, estilo: TextStyle = Titulos.telaInterna, fim: @Composable RowScope.() -> Unit = {}) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            BotaoIcone(SonivellTheme.icons.back, stringResource(R.string.cd_back), onBack)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, content = fim)
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Titulo(titulo, estilo)
            if (apoio != null) Text(apoio, color = LocalBlocos.current.apoio, style = Textos.explicacao)
        }
    }
}

/** Título de grupo dentro dos Ajustes, um degrau abaixo do [TituloSecao]. */
@Composable
fun TituloGrupo(texto: String) = Titulo(texto, Titulos.grupo, Modifier.padding(top = 6.dp))

/** Risco entre as linhas de um [Cartao]. */
@Composable
fun Risco() = Box(Modifier.fillMaxWidth().height(1.dp).background(LocalBlocos.current.linha))

/** Ajuda o compilador a ver que a lambda é uma peça de tela, em listas montadas com map. */
internal fun peca(conteudo: @Composable () -> Unit): @Composable () -> Unit = conteudo

/** Linhas dentro de um [Cartao], com um risco entre elas. */
@Composable
fun CartaoDeLinhas(itens: List<@Composable () -> Unit>, modifier: Modifier = Modifier) {
    if (itens.isEmpty()) return
    Cartao(modifier) {
        itens.forEachIndexed { i, item ->
            if (i > 0) Risco()
            item()
        }
    }
}

/** Linha que abre outra tela: quadradinho com ícone, nome, apoio e a seta. */
@Composable
fun LinhaQueAbre(titulo: String, apoio: String?, onClick: () -> Unit, arte: (@Composable () -> Unit)? = null) {
    val c = LocalBlocos.current
    Linha(titulo, apoio, onClick, Modifier.heightIn(min = 68.dp), arte = arte) { Icon(SonivellTheme.icons.chevron, null, Modifier.size(18.dp), tint = c.apoio) }
}

/** Linha com interruptor; a linha inteira liga e desliga. */
@Composable
fun LinhaLiga(titulo: String, apoio: String?, ligado: Boolean, onMudar: (Boolean) -> Unit) {
    val c = LocalBlocos.current
    Row(
        Modifier
            .fillMaxWidth()
            .toggleavel(ligado, onMudar)
            .heightIn(min = 64.dp)
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titulo, color = c.texto, style = Textos.nome)
            if (!apoio.isNullOrEmpty()) Text(apoio, color = c.apoio, style = Textos.apoio)
        }
        Interruptor(ligado, null)
    }
}

/** Música numa lista: capa, nome, artista, duração e o menu. A que está tocando troca a duração pela onda. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrackRow(
    track: Track,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    /** Abre o menu da faixa (botão ⋮ e toque longo). */
    onMore: (() -> Unit)? = null,
    apoio: String = track.artist,
    /** Dentro de um álbum, o número entra no lugar da capa. */
    numero: Int? = null,
    /** Entra no lugar da duração e do menu (arrastar, editar…). */
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    val agora = stringResource(R.string.now_playing)
    Row(
        modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onMore)
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(13.dp), verticalAlignment = Alignment.CenterVertically) {
            when {
                numero == null -> AlbumArt(track, Modifier.size(52.dp), corner = 12.dp)
                highlighted -> Box(Modifier.width(34.dp), contentAlignment = Alignment.Center) { Icon(icons.nowPlaying, null, Modifier.size(24.dp), tint = c.texto) }
                else -> Text("$numero", Modifier.width(34.dp), color = c.apoio, style = Textos.numero, textAlign = TextAlign.Center, maxLines = 1)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(track.title, color = c.texto, style = Textos.nome, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val linha = if (numero != null && highlighted) agora else apoio
                if (linha.isNotBlank()) Text(linha, color = c.apoio, style = Textos.apoio, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (trailing != null) {
            trailing()
        } else {
            if (highlighted && numero == null) Icon(icons.nowPlaying, agora, Modifier.size(22.dp), tint = c.texto)
            else Text(formatDuration(track.durationMs), color = c.apoio, style = Textos.duracao, maxLines = 1)
            if (onMore != null) BotaoMenu(stringResource(R.string.cd_track_options, track.title), onMore)
        }
    }
}

/** Os três pontinhos das linhas. */
@Composable
fun BotaoMenu(descricao: String, onClick: () -> Unit) =
    BotaoIcone(SonivellTheme.icons.more, descricao, onClick, lado = 44.dp, fundo = Color.Transparent, tinta = LocalBlocos.current.apoio)

/** Capa quadrada com nome e uma linha de apoio. Sem [lado], ocupa a largura que receber. */
@Composable
fun CapaComNome(track: Track?, nome: String, apoio: String, modifier: Modifier = Modifier, lado: Dp? = null, descricao: String? = null, onClick: () -> Unit) {
    val c = LocalBlocos.current
    Column(
        modifier
            .then(if (lado != null) Modifier.width(lado) else Modifier)
            .clip(RoundedCornerShape(topStart = Medidas.cantoCartao, topEnd = Medidas.cantoCartao))
            .clickable(role = Role.Button, onClickLabel = descricao, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        AlbumArt(track, if (lado != null) Modifier.size(lado) else Modifier.fillMaxWidth().aspectRatio(1f), corner = Medidas.cantoCartao)
        Column {
            Text(nome, color = c.texto, style = Textos.item, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(apoio, color = c.apoio, style = Textos.apoio, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Artista: a capa em círculo e o nome no meio. */
@Composable
fun ArtistaRedondo(track: Track?, nome: String, apoio: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = LocalBlocos.current
    Column(
        modifier.clip(RoundedCornerShape(Medidas.cantoCartao)).clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AlbumArt(track, Modifier.widthIn(max = 160.dp).fillMaxWidth().aspectRatio(1f), corner = 999.dp)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(nome, color = c.texto, style = Textos.rotulo, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(apoio, color = c.apoio, style = Textos.apoio, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Escolha entre poucas opções, lado a lado. Rola de lado quando a letra do Android é grande. */
@Composable
fun Segmentos(opcoes: List<String>, atual: Int, onEscolher: (Int) -> Unit, modifier: Modifier = Modifier, fundo: Color = LocalBlocos.current.cartao) {
    val c = LocalBlocos.current
    // Muitas opções numa tela estreita também não cabem.
    val rola = LocalDensity.current.fontScale > 1.3f || (opcoes.size > 4 && LocalConfiguration.current.screenWidthDp < 390)
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Medidas.cantoCampo))
            .background(fundo)
            .then(if (rola) Modifier.horizontalScroll(rememberScrollState()) else Modifier)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        opcoes.forEachIndexed { i, texto ->
            val ligada = i == atual
            Box(
                Modifier
                    // Cada uma ganha o espaço do próprio texto: "Sem informação" fica maior que "Ano".
                    .then(if (rola) Modifier else Modifier.weight(texto.length.coerceIn(4, 14).toFloat() + 4f))
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(Medidas.cantoSegmento))
                    .background(if (ligada) c.destaque else Color.Transparent)
                    .selectable(selected = ligada, role = Role.Tab, onClick = { onEscolher(i) })
                    .padding(horizontal = if (rola) 16.dp else 4.dp),
                contentAlignment = Alignment.Center,
            ) { Text(texto, color = if (ligada) Bloco.Tinta else c.texto, style = Textos.filtro, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

/** Campo de texto com o nome em cima e, se precisar, um aviso ao lado do nome. */
@Composable
fun Campo(
    valor: String,
    onMudar: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
    aviso: String? = null,
    fundo: Color = LocalBlocos.current.cartao,
    teclado: KeyboardOptions = KeyboardOptions.Default,
    acoes: KeyboardActions = KeyboardActions.Default,
    campo: Modifier = Modifier,
    mostrarRotulo: Boolean = true,
) {
    val c = LocalBlocos.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        if (mostrarRotulo) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(rotulo, Modifier.weight(1f), color = c.texto, style = Textos.rotulo)
            if (aviso != null) Etiqueta(aviso, Bloco.Pessego)
        }
        Box(
            Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(Medidas.cantoCampo)).background(fundo).padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                valor, onMudar,
                campo.fillMaxWidth().semantics { contentDescription = rotulo },
                singleLine = true,
                textStyle = Textos.campo.copy(color = c.texto),
                cursorBrush = SolidColor(c.texto),
                keyboardOptions = teclado,
                keyboardActions = acoes,
            )
        }
    }
}

/** Campo de busca do Explorar e dos Ajustes. */
@Composable
fun CampoBusca(valor: String, onMudar: (String) -> Unit, dica: String, descricao: String, modifier: Modifier = Modifier) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(Medidas.cantoBotao)).background(c.cartao).padding(start = 16.dp, end = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icons.search, null, Modifier.size(22.dp), tint = c.texto)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (valor.isEmpty()) Text(dica, color = c.apoio, style = Textos.campo, maxLines = 1, overflow = TextOverflow.Ellipsis)
            BasicTextField(
                valor, onMudar,
                modifier.fillMaxWidth().semantics { contentDescription = descricao },
                singleLine = true,
                textStyle = Textos.campo.copy(color = c.texto),
                cursorBrush = SolidColor(c.texto),
            )
        }
        if (valor.isNotEmpty()) BotaoIcone(icons.close, stringResource(R.string.cd_clear_search), { onMudar("") }, fundo = Color.Transparent)
    }
}

/** "8 h 12 min" ou "26 min", para o total de uma coleção e o tempo ouvido. */
@Composable
fun tempoLongo(ms: Long): String {
    val minutos = (ms / 60_000).toInt()
    return if (minutos >= 60) stringResource(R.string.tempo_h_min, minutos / 60, minutos % 60) else stringResource(R.string.browse_minutes, minutos)
}
