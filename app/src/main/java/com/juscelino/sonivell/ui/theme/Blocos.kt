package com.juscelino.sonivell.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.UiStyle

/** Cores fixas dos blocos: iguais no escuro e no claro, sempre com [Tinta] por cima. */
object Bloco {
    val Tinta = Color(0xFF0E1116)
    val Lima = Color(0xFFC6F432)
    val Lilas = Color(0xFFD9CCFF)
    val LilasCapa = Color(0xFFC4B2FB)
    val Pessego = Color(0xFFFFD0BE)
    val Ceu = Color(0xFFA9D8FF)
    val Menta = Color(0xFFA8ECD0)
    val Gelo = Color(0xFFEEF0F4)

    /** Botão que apaga alguma coisa, com texto em Tinta. */
    val Vermelho = Color(0xFFFF9C9C)

    /** Escurece a tela atrás das folhas. */
    val Veu = Color(0xFF06080C).copy(alpha = 0.62f)

    /** Texto de apoio em cima da Tinta (bloco do Smart no player). */
    val TintaApoio = Color(0xFFC3C8D2)

    /** Tela sem letra: escura nos dois modos, com o botão um tom acima. */
    val Grafite = Color(0xFF20262F)
    val GrafiteAlto = Color(0xFF39424F)
    val GrafiteApoio = Color(0xFFD4D8E0)

    /** Botão discreto em cima de um bloco: tinta a 12%. */
    val VeuTinta = Tinta.copy(alpha = 0.12f)
}

/** Cores que mudam entre o escuro e o claro. */
@Immutable
data class BlocosColors(
    val fundo: Color,
    val cartao: Color,
    val alto: Color,
    val texto: Color,
    val apoio: Color,
    val linha: Color,
    val neutro: Color,
    val perigo: Color,
    /** Cor de destaque escolhida em Aparência; a padrão é a Lima. */
    val destaque: Color = Bloco.Lima,
    val escuro: Boolean = true,
) {
    /** Barra de gráfico: no claro a Lima não aparece, então vale a Tinta. */
    val barra: Color get() = if (escuro) destaque else Bloco.Tinta
}

fun blocosEscuro(destaque: Color = Bloco.Lima) = BlocosColors(
    fundo = Color(0xFF0E1116), cartao = Color(0xFF1A1E25), alto = Color(0xFF2A303A),
    texto = Color(0xFFFFFFFF), apoio = Color(0xFFAAB0BC), linha = Color(0xFF272C35),
    neutro = Bloco.Gelo, perigo = Color(0xFFFF9C9C), destaque = destaque,
)

fun blocosClaro(destaque: Color = Bloco.Lima) = BlocosColors(
    fundo = Color(0xFFEEF0F4), cartao = Color(0xFFFFFFFF), alto = Color(0xFFDDE1E8),
    texto = Color(0xFF0E1116), apoio = Color(0xFF535A67), linha = Color(0xFFE6E9EE),
    neutro = Color(0xFFFFFFFF), perigo = Color(0xFFB3261E), destaque = destaque, escuro = false,
)

/**
 * A paleta de cada estilo. As telas são as mesmas nos cinco; muda a cor de base, tirada da miniatura
 * de cada um em Aparência: verde no Ondas, cinza no Essencial, vinho no Contraste e grafite no Clássico.
 */
fun blocosDoEstilo(estilo: UiStyle, escuro: Boolean, destaque: Color = Bloco.Lima): BlocosColors {
    val base = if (escuro) blocosEscuro(destaque) else blocosClaro(destaque)
    return when (estilo) {
        UiStyle.SONIVELL -> base
        UiStyle.ONDAS ->
            if (escuro) base.copy(fundo = Color(0xFF0A1614), cartao = Color(0xFF122521), alto = Color(0xFF1D3833), apoio = Color(0xFFA5B8B3), linha = Color(0xFF1C322D))
            else base.copy(fundo = Color(0xFFE4F2EE), alto = Color(0xFFCFE5DF), apoio = Color(0xFF46605A), linha = Color(0xFFDDECE8))
        UiStyle.ESSENCIAL ->
            if (escuro) base.copy(fundo = Color(0xFF111111), cartao = Color(0xFF1C1C1D), alto = Color(0xFF2D2D2F), apoio = Color(0xFFB0B0B3), linha = Color(0xFF2A2A2C))
            else base.copy(fundo = Color(0xFFFFFFFF), cartao = Color(0xFFF2F3F5), alto = Color(0xFFE1E3E7), linha = Color(0xFFE3E5E9), neutro = Color(0xFFF2F3F5))
        UiStyle.CONTRASTE ->
            if (escuro) base.copy(fundo = Color(0xFF190A11), cartao = Color(0xFF2A131E), alto = Color(0xFF431F30), apoio = Color(0xFFC9B0BA), linha = Color(0xFF3A1B2A))
            else base.copy(fundo = Color(0xFFF7E9EE), alto = Color(0xFFEBD3DC), apoio = Color(0xFF6B4A57), linha = Color(0xFFF1E0E6))
        UiStyle.CLASSICA ->
            if (escuro) base.copy(fundo = Color(0xFF1B1D22), cartao = Color(0xFF282B32), alto = Color(0xFF3A3E47), apoio = Color(0xFFB6BAC3), linha = Color(0xFF363A43))
            else base.copy(fundo = Color(0xFFE6E7EA), alto = Color(0xFFD5D7DC), apoio = Color(0xFF4B505B), linha = Color(0xFFE0E2E6))
    }
}

val LocalBlocos = staticCompositionLocalOf { blocosEscuro() }

/**
 * Ponte para as telas que ainda leem [SonivellColors]. No claro, o destaque antigo vira Tinta: peças
 * velhas usam essa cor em texto, e Lima em fundo claro não dá para ler.
 */
fun BlocosColors.paraSonivell() = SonivellColors(
    background = fundo, surface = cartao, surfaceLow = cartao, surfaceHigh = alto,
    outline = linha, track = alto, textPrimary = texto, textSecondary = apoio, textTertiary = apoio,
    accent = if (escuro) destaque else Bloco.Tinta,
    onAccent = if (escuro) Bloco.Tinta else Color.White,
    miniPlayer = cartao, isDark = escuro,
)

/** Contraste entre duas cores, pela conta das WCAG (1 a 21). */
fun contraste(a: Color, b: Color): Float {
    val x = a.luminance()
    val y = b.luminance()
    return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
}

/**
 * Cor do player a partir da cor da capa: clareia aos poucos até o preto passar 9:1 em cima dela.
 * Capa escura ou cinza também vira um tom claro, então o player nunca precisa de texto branco.
 */
fun corDeBloco(capa: Color): Color {
    var cor = capa
    repeat(20) {
        if (contraste(Bloco.Tinta, cor) >= 9f) return cor
        cor = lerp(cor, Color.White, 0.12f)
    }
    return cor
}

/**
 * Os versos que não estão na vez: o mesmo tom do bloco, escurecido até dar para ler (4,8:1).
 * No lilás do mockup dá o roxo dele.
 */
fun tomApagado(bloco: Color): Color {
    val maior = maxOf(bloco.red, bloco.green, bloco.blue)
    val menor = minOf(bloco.red, bloco.green, bloco.blue)
    val d = maior - menor
    val matiz = when {
        d < 0.001f -> 0f
        maior == bloco.red -> 60f * (((bloco.green - bloco.blue) / d + 6f) % 6f)
        maior == bloco.green -> 60f * ((bloco.blue - bloco.red) / d + 2f)
        else -> 60f * ((bloco.red - bloco.green) / d + 4f)
    }
    val luz = (maior + menor) / 2f
    val saturacao = if (d < 0.001f) 0f else (d / (1f - kotlin.math.abs(2f * luz - 1f)).coerceAtLeast(0.001f)).coerceIn(0f, 0.3f)
    var l = 0.5f
    while (l > 0.1f) {
        val cor = Color.hsl(matiz.coerceIn(0f, 360f), saturacao, l)
        if (contraste(cor, bloco) >= 4.8f) return cor
        l -= 0.01f
    }
    return Bloco.Tinta
}

/** Medidas do guia. Nada de número solto nas telas: se faltar um, ele entra aqui. */
object Medidas {
    val margem = 20.dp
    val entreBlocos = 16.dp
    val entreLadrilhos = 10.dp
    val dentroBloco = 22.dp
    val dentroCartao = 16.dp
    val toque = 48.dp

    val cantoBloco = 28.dp
    val cantoDestaque = 32.dp
    val cantoCartao = 24.dp
    val cantoBotao = 20.dp
    val cantoChip = 16.dp
    val cantoCabecalho = 36.dp
    val cantoFaixa = 22.dp
    val cantoCapa = 36.dp
    val cantoCampo = 18.dp
    val cantoSegmento = 14.dp

    /** Player: a capa encolhe até aqui antes de a tela começar a rolar. */
    val capaMinima = 240.dp

    /** Tablet e celular deitado: o conteúdo para aqui e fica no centro. */
    val larguraMaxima = 600.dp
}

private val Bricolage = FontFamily(Font(R.font.bricolage_titulo, FontWeight.Bold))

/** Títulos e números grandes. O resto do app continua em Manrope. */
object Titulos {
    private fun t(tamanho: Int, linha: Float = 1.06f) = TextStyle(
        fontFamily = Bricolage,
        fontWeight = FontWeight.Bold,
        fontSize = tamanho.sp,
        lineHeight = (tamanho * linha).sp,
        letterSpacing = (-0.03).em,
        // Quebra equilibrada: "Seu Flow / de hoje", nunca uma palavra sozinha embaixo.
        lineBreak = LineBreak.Heading,
        // A altura de linha vale também na primeira e na última, senão o número gigante empurra o resto.
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )

    val cartaz = t(190, 0.79f).copy(letterSpacing = (-0.05).em)
    val numeroGigante = t(104).copy(letterSpacing = (-0.05).em)
    val unidade = t(60)
    val capa = t(54)
    val abertura = t(46)
    val colecao = t(44)
    val destaque = t(52)
    val aviso = t(42)
    val tela = t(40)
    val resultado = t(38)
    val verso = t(36)
    val versoApagado = t(29)
    val saudacao = t(36)
    val telaInterna = t(34)
    val bloco = t(32)
    val folha = t(30)
    val premio = t(26)
    val cartao = t(24)
    val secao = t(21)
    val grupo = t(18)
}

/** Textos em Manrope. Números de largura igual ([n]) só onde eles mudam ou ficam em coluna. */
object Textos {
    private fun m(tamanho: Double, peso: Int, linha: Int) = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight(peso),
        fontSize = tamanho.sp,
        lineHeight = linha.sp,
    )

    private fun n(tamanho: Double, peso: Int, linha: Int) = m(tamanho, peso, linha).copy(fontFeatureSettings = "tnum")

    val contagem = m(22.0, 800, 31)
    val artistaGrande = m(20.0, 700, 28)
    val destaque = m(17.0, 700, 24)
    val nomeDaFila = m(18.0, 800, 26)
    val aviso = m(16.5, 600, 23)
    val origem = m(15.0, 800, 21)
    val sobreBloco = m(14.5, 700, 21)
    val sincronia = n(14.5, 800, 21)
    val tempo = n(13.5, 800, 19)
    val artista = m(13.5, 700, 19)
    val corpo = m(15.0, 600, 21)
    val saudacao = m(15.0, 700, 21)
    val explicacao = m(14.5, 600, 21)
    val nome = m(15.0, 700, 20)
    val nomeMaior = m(16.0, 800, 21)
    val botao = m(15.5, 800, 20)
    val apoio = m(13.0, 600, 18)
    val duracao = n(13.0, 700, 18)
    val ladrilho = m(15.0, 800, 19)
    val item = m(14.5, 800, 20)
    val filtro = m(14.0, 700, 20)
    val aba = m(12.0, 700, 16)
    val etiqueta = m(12.0, 800, 16)
    val resumo = m(15.0, 700, 21)
    val rotulo = m(14.0, 800, 20)
    val apoioMaior = m(14.0, 600, 20)
    val apoioForte = n(13.0, 700, 18)
    val botaoMenor = m(14.0, 800, 20)
    val numero = m(15.0, 800, 20)
    val campo = m(15.5, 700, 22)
}
