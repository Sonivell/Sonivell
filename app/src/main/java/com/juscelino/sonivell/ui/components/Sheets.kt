package com.juscelino.sonivell.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Playlist
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

/**
 * Uma opção de menu: ícone, texto e ação. [value] mostra o estado atual à direita (ex.: Temporizador
 * "Desligado"); [abre] põe a seta em quem leva para outra tela ou folha.
 */
data class MenuOption(val icon: ImageVector, val label: String, val value: String? = null, val abre: Boolean = false, val onClick: () -> Unit)

/** Folha que sobe de baixo: canto 32 só em cima, fundo de cartão e a tela escurecida atrás. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Folha(onDismiss: () -> Unit, conteudo: @Composable ColumnScope.() -> Unit) {
    val c = LocalBlocos.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = Medidas.larguraMaxima,
        shape = RoundedCornerShape(topStart = Medidas.cantoDestaque, topEnd = Medidas.cantoDestaque),
        containerColor = c.cartao,
        contentColor = c.texto,
        tonalElevation = 0.dp,
        scrimColor = Bloco.Veu,
        dragHandle = null,
    ) { FolhaConteudo(conteudo) }
}

/** O miolo da folha, separado para dar para ver sem a janela por cima. */
@Composable
internal fun FolhaConteudo(conteudo: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(LocalBlocos.current.cartao)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = Medidas.margem, end = Medidas.margem, top = 26.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = conteudo,
    )
}

/** Menu em folha. [header] aparece no topo, por exemplo a faixa escolhida. Cada opção fecha o menu antes de agir. */
@Composable
fun OptionsSheet(options: List<MenuOption>, onDismiss: () -> Unit, header: (@Composable () -> Unit)? = null) {
    Folha(onDismiss) { MenuDaFolha(options, onDismiss, header) }
}

@Composable
internal fun MenuDaFolha(options: List<MenuOption>, onDismiss: () -> Unit, header: (@Composable () -> Unit)?) {
    header?.invoke()
    if (options.isNotEmpty()) Column { options.forEach { LinhaDeMenu(it, onDismiss) } }
}

@Composable
private fun LinhaDeMenu(option: MenuOption, onDismiss: () -> Unit) {
    val c = LocalBlocos.current
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(role = Role.Button) {
                onDismiss()
                option.onClick()
            }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(option.icon, null, Modifier.size(24.dp), tint = c.texto)
        Text(option.label, Modifier.weight(1f), color = c.texto, style = Textos.nome)
        if (option.value != null) Text(option.value, color = c.apoio, style = Textos.duracao, maxLines = 1)
        if (option.abre) Icon(SonivellTheme.icons.chevron, null, Modifier.size(18.dp), tint = c.apoio)
    }
}

/** Cabeçalho do menu de uma faixa: capa, título e artista. Com [onLike], o coração fica à direita. */
@Composable
fun TrackHeader(track: Track, album: Boolean = true, liked: Boolean = false, onLike: (() -> Unit)? = null) {
    val icons = SonivellTheme.icons
    CabecalhoDaFolha(
        track,
        track.title,
        if (album) listOf(track.artist, track.album).filter { it.isNotBlank() }.distinct().joinToString(" · ") else track.artist,
    ) {
        if (onLike != null) {
            BotaoIcone(
                if (liked) icons.liked else icons.like,
                stringResource(if (liked) R.string.cd_unlike else R.string.cd_like),
                onLike,
                fundo = if (liked) Bloco.Pessego else LocalBlocos.current.alto,
                tinta = if (liked) Bloco.Tinta else LocalBlocos.current.texto,
            )
        }
    }
}

@Composable
private fun CabecalhoDaFolha(capa: Track?, titulo: String, apoio: String, lado: androidx.compose.ui.unit.Dp = 60.dp, fim: @Composable () -> Unit = {}) {
    val c = LocalBlocos.current
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (capa != null) AlbumArt(capa, Modifier.size(lado), corner = 14.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Titulo(titulo, Titulos.cartao, maxLinhas = 2)
            Text(apoio, color = c.apoio, style = Textos.apoioMaior, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        fim()
    }
}

/** Escolher a playlist de destino (ou criar uma nova) para a(s) [faixas]. */
@Composable
fun AddToPlaylistSheet(faixas: List<Track>, playlists: List<Playlist>, capa: (Playlist) -> Track?, onPick: (Playlist) -> Unit, onNew: () -> Unit, onDismiss: () -> Unit) {
    Folha(onDismiss) {
        val uma = faixas.singleOrNull()
        CabecalhoDaFolha(
            faixas.firstOrNull(), stringResource(R.string.add_to_playlist),
            if (uma != null) "${uma.title} · ${uma.artist}" else pluralStringResource(R.plurals.songs_count, faixas.size, faixas.size),
            lado = 52.dp,
        )
        Botao(stringResource(R.string.new_playlist), { onDismiss(); onNew() }, Modifier.fillMaxWidth(), icone = SonivellTheme.icons.add)
        Column {
            playlists.forEachIndexed { i, p ->
                if (i > 0) Risco()
                Linha(
                    p.name, pluralStringResource(R.plurals.songs_count, p.trackIds.size, p.trackIds.size), { onDismiss(); onPick(p) },
                    arte = { AlbumArt(capa(p), Modifier.size(52.dp), corner = 12.dp) },
                )
            }
        }
    }
}

/** "Ordenar por": as opções da lista, com um certo na atual, e a ordem inversa no fim. */
@Composable
fun FolhaDeOrdem(opcoes: List<String>, atual: Int, invertida: Boolean, onEscolher: (Int) -> Unit, onInverter: () -> Unit, onDismiss: () -> Unit) {
    Folha(onDismiss) {
        Titulo(stringResource(R.string.sort_menu_title), Titulos.folha)
        Column {
            opcoes.forEachIndexed { i, o -> LinhaMarcada(o, i == atual) { onDismiss(); if (i != atual) onEscolher(i) } }
            Risco()
            LinhaMarcada(stringResource(R.string.sort_reverse), invertida) { onDismiss(); onInverter() }
        }
    }
}

@Composable
internal fun LinhaMarcada(texto: String, marcada: Boolean, onClick: () -> Unit) {
    val c = LocalBlocos.current
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { selected = marcada }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(texto, Modifier.weight(1f), color = c.texto, style = Textos.nome)
        if (marcada) Icon(SonivellTheme.icons.check, null, Modifier.size(22.dp), tint = c.texto)
    }
}

/** Temporizador: quatro tempos grandes, "Ao fim desta música" e desligar. [minutos] é o que está valendo. */
@Composable
fun FolhaTemporizador(estado: String?, minutos: Int?, aoFim: Boolean, onMinutos: (Int) -> Unit, onAoFim: () -> Unit, onDesligar: () -> Unit, onDismiss: () -> Unit) {
    Folha(onDismiss) { TemporizadorConteudo(estado, minutos, aoFim, { onDismiss(); onMinutos(it) }, { onDismiss(); onAoFim() }, { onDismiss(); onDesligar() }) }
}

@Composable
internal fun TemporizadorConteudo(estado: String?, minutos: Int?, aoFim: Boolean, onMinutos: (Int) -> Unit, onAoFim: () -> Unit, onDesligar: () -> Unit) {
    val c = LocalBlocos.current
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(SonivellTheme.icons.sleepFilled, null, Modifier.size(30.dp), tint = c.texto)
        Titulo(stringResource(R.string.sleep_timer), Titulos.folha)
    }
    Text(estado ?: stringResource(R.string.timer_desc), color = c.apoio, style = Textos.corpo)
    listOf(15, 30, 45, 60).chunked(2).forEach { par ->
        Row(horizontalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
            par.forEach { m ->
                val ligado = m == minutos
                val nome = pluralStringResource(R.plurals.timer_minutes, m, m)
                Column(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 92.dp)
                        .clip(RoundedCornerShape(Medidas.cantoCartao))
                        .background(if (ligado) c.destaque else c.alto)
                        .clickable(role = Role.Button) { onMinutos(m) }
                        .semantics(mergeDescendants = true) { contentDescription = nome }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    val tinta = if (ligado) Bloco.Tinta else c.texto
                    Text("$m", color = tinta, style = Titulos.bloco)
                    Text(stringResource(R.string.timer_unit), color = tinta, style = Textos.artista)
                }
            }
        }
    }
    Botao(
        stringResource(R.string.timer_end_of_track), onAoFim, Modifier.fillMaxWidth(), TipoBotao.Neutro, altura = 58.dp,
        fundoProprio = if (aoFim) c.destaque else c.alto, corDoTexto = if (aoFim) Bloco.Tinta else null,
    )
    if (minutos != null || aoFim || estado != null) {
        Botao(stringResource(R.string.timer_off), onDesligar, Modifier.fillMaxWidth(), TipoBotao.Perigo, fundoProprio = androidx.compose.ui.graphics.Color.Transparent)
    }
}

/** Janela de confirmação e de nome: canto 28, título, texto e dois botões. */
@Composable
private fun Janela(onDismiss: () -> Unit, conteudo: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss) { JanelaConteudo(conteudo) }
}

@Composable
internal fun JanelaConteudo(conteudo: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(Medidas.cantoBloco))
            .background(LocalBlocos.current.cartao)
            .verticalScroll(rememberScrollState())
            .padding(Medidas.dentroBloco),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = conteudo,
    )
}

/** Cancelar à esquerda e a ação à direita; com a letra grande, um embaixo do outro. */
@Composable
internal fun DoisBotoes(confirmar: String, onConfirmar: () -> Unit, onCancelar: () -> Unit, perigo: Boolean, ativo: Boolean = true) {
    val c = LocalBlocos.current
    val acao = @Composable { m: Modifier ->
        Botao(confirmar, onConfirmar, m, margem = 12.dp, fundoProprio = if (perigo) Bloco.Vermelho else null, corDoTexto = Bloco.Tinta, ativo = ativo)
    }
    val cancelar = @Composable { m: Modifier -> Botao(stringResource(R.string.cancel), onCancelar, m, TipoBotao.Neutro, margem = 12.dp, fundoProprio = c.alto) }
    if (LocalDensity.current.fontScale > 1.3f || confirmar.length > 14) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            acao(Modifier.fillMaxWidth())
            cancelar(Modifier.fillMaxWidth())
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            cancelar(Modifier.weight(1f))
            acao(Modifier.weight(1f))
        }
    }
}

/** Caixa para digitar um nome (nova playlist, renomear). */
@Composable
fun NameDialog(
    title: String,
    initial: String = "",
    confirmLabel: String = stringResource(R.string.save),
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val valid = text.isNotBlank()
    fun salvar() {
        if (valid) {
            onConfirm(text.trim())
            onDismiss()
        }
    }
    Janela(onDismiss) {
        Titulo(title, Titulos.cartao)
        Campo(
            text, { text = it }, stringResource(R.string.name), fundo = LocalBlocos.current.fundo, campo = Modifier.focusRequester(focus),
            teclado = KeyboardOptions(imeAction = ImeAction.Done), acoes = KeyboardActions(onDone = { salvar() }),
        )
        DoisBotoes(confirmLabel, ::salvar, onDismiss, perigo = false, ativo = valid)
    }
}

/** Confirmação de uma ação sem volta: diz o que some e o que fica, e o botão diz a ação. */
@Composable
fun ConfirmDialog(title: String, message: String, confirmLabel: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    Janela(onDismiss) {
        Titulo(title, Titulos.cartao)
        Text(message, color = LocalBlocos.current.apoio, style = Textos.corpo)
        DoisBotoes(confirmLabel, { onConfirm(); onDismiss() }, onDismiss, perigo = true)
    }
}

/** Lista sem nada: a onda apagada, uma frase e um caminho. */
@Composable
fun ListaVazia(titulo: String, texto: String, acao: String?, onAcao: () -> Unit) {
    val c = LocalBlocos.current
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OndaGrossa(Modifier.size(width = 150.dp, height = 64.dp), voltas = 2, traco = 16.dp, cor = c.alto)
        Text(titulo, color = c.texto, style = Titulos.cartao, textAlign = TextAlign.Center)
        Text(texto, Modifier.widthIn(max = 280.dp), color = c.apoio, style = Textos.corpo, textAlign = TextAlign.Center)
        if (acao != null) Botao(acao, onAcao, icone = SonivellTheme.icons.add)
    }
}

/** Lista carregando: blocos parados no lugar das linhas, sem piscar. */
@Composable
fun ListaCarregando(linhas: Int = 5) {
    val c = LocalBlocos.current
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        repeat(linhas) {
            Row(horizontalArrangement = Arrangement.spacedBy(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(c.cartao))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(160.dp, 13.dp).clip(RoundedCornerShape(6.dp)).background(c.alto))
                    Box(Modifier.size(100.dp, 11.dp).clip(RoundedCornerShape(6.dp)).background(c.cartao))
                }
            }
        }
    }
}

/** Aviso rápido no pé da tela: um bloco claro, com texto em tinta. */
@Composable
fun AvisoRapido(texto: String) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            texto,
            Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .widthIn(max = Medidas.larguraMaxima)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Medidas.cantoChip))
                .background(if (LocalBlocos.current.escuro) Bloco.Gelo else Bloco.Tinta)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            color = if (LocalBlocos.current.escuro) Bloco.Tinta else androidx.compose.ui.graphics.Color.White,
            style = Textos.nome,
        )
    }
}
