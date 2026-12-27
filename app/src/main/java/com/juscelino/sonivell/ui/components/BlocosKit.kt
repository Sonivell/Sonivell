package com.juscelino.sonivell.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

/** Título em Bricolage. Todo título de tela e de seção passa por aqui. */
@Composable
fun Titulo(texto: String, estilo: TextStyle, modifier: Modifier = Modifier, cor: Color = LocalBlocos.current.texto, maxLinhas: Int = 3) {
    Text(texto, modifier.semantics { heading() }, color = cor, style = estilo, maxLines = maxLinhas, overflow = TextOverflow.Ellipsis)
}

/** Número de cartaz: ocupa só a altura de linha do [estilo], sem a folga que a fonte reserva em volta. */
@Composable
fun NumeroGigante(texto: String, estilo: TextStyle, cor: Color = Bloco.Tinta) {
    Text(
        texto,
        Modifier.semantics { heading() }.layout { medivel, limites ->
            val p = medivel.measure(limites)
            val altura = estilo.lineHeight.roundToPx()
            layout(p.width, altura) { p.place(0, (altura - p.height) / 2) }
        },
        color = cor, style = estilo, maxLines = 1, softWrap = false,
    )
}

/** Bloco de cor cheia. Texto e ícone em cima dele são sempre [Bloco.Tinta]. */
@Composable
fun BlocoCor(
    cor: Color,
    modifier: Modifier = Modifier,
    canto: Dp = Medidas.cantoBloco,
    padding: PaddingValues = PaddingValues(Medidas.dentroBloco),
    espaco: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(canto))
            .background(cor)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(espaco),
        content = conteudo,
    )
}

/** Ladrilho de cor: ícone em cima, nome e uma linha de apoio embaixo. No mínimo 118 dp de altura. */
@Composable
fun Ladrilho(icone: ImageVector, titulo: String, apoio: String, cor: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .heightIn(min = 118.dp)
            .clip(RoundedCornerShape(Medidas.cantoCartao))
            .background(cor)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icone, null, Modifier.size(24.dp), tint = Bloco.Tinta)
        Column(Modifier.padding(top = 8.dp)) {
            Text(titulo, color = Bloco.Tinta, style = Textos.ladrilho, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(apoio, color = Bloco.Tinta, style = Textos.apoio, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Título de seção, com um complemento à direita (etiqueta, "Ver todos"). */
@Composable
fun TituloSecao(texto: String, modifier: Modifier = Modifier, fim: @Composable RowScope.() -> Unit = {}) {
    Row(
        modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Titulo(texto, Titulos.secao, Modifier.weight(1f))
        fim()
    }
}

/** Cartão neutro, para listas e ajustes. Sem sombra e sem contorno. */
@Composable
fun Cartao(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Medidas.cantoCartao))
            .background(LocalBlocos.current.cartao)
            .padding(horizontal = Medidas.dentroCartao, vertical = 6.dp),
        content = conteudo,
    )
}

enum class TipoBotao { Principal, SobreBloco, DiscretoNoBloco, Neutro, Perigo }

/** Um só Principal por tela. Em cima de bloco, use SobreBloco (preto) ou DiscretoNoBloco. */
@Composable
fun Botao(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, tipo: TipoBotao = TipoBotao.Principal, icone: ImageVector? = null, altura: Dp = 54.dp, corDoTexto: Color? = null, estilo: TextStyle = Textos.botao, margem: Dp = 20.dp, fundoProprio: Color? = null, ativo: Boolean = true) {
    val c = LocalBlocos.current
    val (fundo, corTipo) = when (tipo) {
        TipoBotao.Principal -> c.destaque to Bloco.Tinta
        TipoBotao.SobreBloco -> Bloco.Tinta to Color.White
        TipoBotao.DiscretoNoBloco -> Bloco.VeuTinta to Bloco.Tinta
        TipoBotao.Neutro -> c.cartao to c.texto
        TipoBotao.Perigo -> c.cartao to c.perigo
    }
    val tinta = (corDoTexto ?: corTipo).let { if (ativo) it else it.copy(alpha = it.alpha * 0.5f) }
    Row(
        modifier
            .heightIn(min = altura)
            .clip(RoundedCornerShape(Medidas.cantoBotao))
            .background((fundoProprio ?: fundo).let { if (ativo) it else it.copy(alpha = it.alpha * 0.45f) })
            .clickable(enabled = ativo, role = Role.Button, onClick = onClick)
            .padding(horizontal = margem, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icone != null) Icon(icone, null, Modifier.size(20.dp), tint = tinta)
        Text(texto, color = tinta, style = estilo, textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** Botão só com ícone. Redondo por padrão; no play, o canto é 34% do lado. */
@Composable
fun BotaoIcone(
    icone: ImageVector,
    descricao: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    lado: Dp = Medidas.toque,
    icon: Dp = 22.dp,
    canto: Dp = lado / 2,
    fundo: Color = LocalBlocos.current.cartao,
    tinta: Color = LocalBlocos.current.texto,
) {
    Box(
        modifier
            .size(lado)
            .clip(RoundedCornerShape(canto))
            .background(fundo)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icone, descricao, Modifier.size(icon), tint = tinta) }
}

/** Play preto com ícone na cor de destaque: 84 no player, 72 no destaque do Início, 60 nos blocos. */
@Composable
fun BotaoPlay(icone: ImageVector, descricao: String, onClick: () -> Unit, modifier: Modifier = Modifier, lado: Dp = 84.dp) =
    BotaoIcone(icone, descricao, onClick, modifier, lado, lado * 0.42f, lado * 0.35f, Bloco.Tinta, LocalBlocos.current.destaque)

/** Quadradinho de ícone das linhas de ajuste. Com cor, o ícone é tinta; sem cor, segue o tema. */
@Composable
fun LadrilhoIcone(icone: ImageVector, cor: Color? = null, lado: Dp = 44.dp) {
    val c = LocalBlocos.current
    Box(
        Modifier.size(lado).clip(RoundedCornerShape(lado * 0.34f)).background(cor ?: c.alto),
        contentAlignment = Alignment.Center,
    ) { Icon(icone, null, Modifier.size(lado / 2), tint = if (cor != null) Bloco.Tinta else c.texto) }
}

/** Linha de lista: arte, título, apoio e um complemento. Altura mínima de 64 dp. */
@Composable
fun Linha(
    titulo: String,
    apoio: String?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    arte: (@Composable () -> Unit)? = null,
    linhasApoio: Int = 3,
    fim: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalBlocos.current
    Row(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = 64.dp)
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(13.dp), verticalAlignment = Alignment.CenterVertically) {
            arte?.invoke()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(titulo, color = c.texto, style = Textos.nome, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (!apoio.isNullOrEmpty()) Text(apoio, color = c.apoio, style = Textos.apoio, maxLines = linhasApoio, overflow = TextOverflow.Ellipsis)
            }
        }
        fim()
    }
}

/** Etiqueta curta: "Smart", "Manter", "faltando". Não é botão. */
@Composable
fun Etiqueta(texto: String, cor: Color = Bloco.Lilas) {
    Text(
        texto,
        Modifier.clip(RoundedCornerShape(10.dp)).background(cor).padding(horizontal = 9.dp, vertical = 4.dp),
        color = Bloco.Tinta,
        style = Textos.etiqueta,
        maxLines = 1,
    )
}

/** Filtro da Biblioteca e das predefinições. O ligado fica na cor de destaque. */
@Composable
fun Filtro(texto: String, ligado: Boolean, modifier: Modifier = Modifier, fundo: Color = LocalBlocos.current.cartao, onClick: () -> Unit) {
    val c = LocalBlocos.current
    Box(
        modifier
            .heightIn(min = Medidas.toque)
            .clip(RoundedCornerShape(Medidas.cantoChip))
            .background(if (ligado) c.destaque else fundo)
            .selectable(selected = ligado, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(texto, color = if (ligado) Bloco.Tinta else c.texto, style = Textos.filtro, maxLines = 1) }
}

/** Interruptor de 56 por 32, dentro de uma área de toque de 48. Sem [onMudar], quem liga é a linha em volta. */
@Composable
fun Interruptor(ligado: Boolean, onMudar: ((Boolean) -> Unit)?, modifier: Modifier = Modifier) {
    val c = LocalBlocos.current
    // A bolinha desliza em 150 ms; quem desligou as animações no Android vê a troca na hora.
    val lugar by androidx.compose.animation.core.animateDpAsState(if (ligado) 24.dp else 0.dp, androidx.compose.animation.core.tween(150), label = "interruptor")
    Box(
        modifier.size(56.dp, Medidas.toque).then(if (onMudar != null) Modifier.toggleavel(ligado, onMudar) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(56.dp, 32.dp).clip(RoundedCornerShape(16.dp)).background(if (ligado) c.destaque else c.alto).padding(4.dp)) {
            Box(Modifier.offset(x = lugar).size(24.dp).clip(RoundedCornerShape(12.dp)).background(if (ligado) Bloco.Tinta else c.apoio))
        }
    }
}

internal fun Modifier.toggleavel(ligado: Boolean, onMudar: (Boolean) -> Unit): Modifier =
    toggleable(ligado, role = Role.Switch, onValueChange = onMudar)

data class AbaBloco(val rota: String, val rotulo: String, val icone: ImageVector, val iconeAtivo: ImageVector)

/** Barra de baixo: a aba atual ganha uma pílula na cor de destaque, com o ícone cheio. */
@Composable
fun BarraAbas(atual: String?, abas: List<AbaBloco>, onAbrir: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalBlocos.current
    Row(modifier.fillMaxWidth().padding(top = 6.dp)) {
        abas.forEach { aba ->
            val ligada = aba.rota == atual
            Column(
                Modifier
                    .weight(1f)
                    .selectable(selected = ligada, role = Role.Tab, onClick = { onAbrir(aba.rota) })
                    .padding(top = 8.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    Modifier.size(60.dp, 32.dp).clip(RoundedCornerShape(16.dp)).background(if (ligada) c.destaque else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) { Icon(if (ligada) aba.iconeAtivo else aba.icone, null, Modifier.size(22.dp), tint = if (ligada) Bloco.Tinta else c.apoio) }
                // São quatro nomes lado a lado: a letra cresce com a do Android até onde ainda cabe inteira.
                val densidade = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(densidade.density, densidade.fontScale.coerceAtMost(1.25f))) { Text(
                    aba.rotulo,
                    color = if (ligada) c.texto else c.apoio,
                    style = Textos.aba.copy(fontWeight = if (ligada) FontWeight.ExtraBold else FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                ) }
            }
        }
    }
}

/** Barras dos gráficos: canto de 8 dp, e só a maior (ou as já analisadas) na cor forte. */
@Composable
fun Barras(valores: List<Float>, forte: (Int) -> Boolean, corForte: Color, corFraca: Color, modifier: Modifier = Modifier, altura: Dp = 100.dp) {
    val maior = valores.maxOrNull()?.takeIf { it > 0f } ?: 1f
    Row(modifier.fillMaxWidth().height(altura), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
        valores.forEachIndexed { i, v ->
            Box(
                Modifier
                    .weight(1f)
                    .height((altura * (v / maior)).coerceAtLeast(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (forte(i)) corForte else corFraca),
            )
        }
    }
}

/** Gráfico num cartão: a maior barra se destaca, e cada uma diz o valor ao leitor de tela. */
@Composable
fun Grafico(valores: List<Long>, nomes: List<String>, unidade: String, modifier: Modifier = Modifier, altura: Dp = 100.dp) {
    val c = LocalBlocos.current
    val maior = (valores.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val destacada = valores.indexOf(maior)
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(Medidas.cantoBloco)).background(c.cartao).padding(Medidas.dentroBloco),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        valores.forEachIndexed { i, v ->
            val nome = nomes.getOrElse(i) { "" }
            Column(
                Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = "$nome, $v $unidade" },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    Modifier.fillMaxWidth().height((altura * (v.toFloat() / maior)).coerceAtLeast(8.dp))
                        .clip(RoundedCornerShape(8.dp)).background(if (i == destacada) c.barra else c.alto),
                )
                Text(nome, color = c.texto, style = Textos.aba, maxLines = 1, softWrap = false)
            }
        }
    }
}

/** Barras de uma análise que anda: as cheias mostram quanto já foi. */
@Composable
fun BarrasDaAnalise(fracao: Float, modifier: Modifier = Modifier, altura: Dp = 130.dp) {
    val cheias = kotlin.math.round(fracao.coerceIn(0f, 1f) * FormaDaAnalise.size).toInt()
    Barras(FormaDaAnalise, { it < cheias }, Bloco.Tinta, Bloco.Tinta.copy(alpha = 0.16f), modifier, altura)
}

private val FormaDaAnalise = listOf(.33f, .6f, .87f, .47f, .8f, 1f, .67f, .93f, .53f, .73f, .4f)
