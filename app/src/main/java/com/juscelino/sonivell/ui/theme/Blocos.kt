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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.juscelino.sonivell.R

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
)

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

/** Ponte contrária: as peças novas, usadas nos outros estilos, com o fundo de cada um. */
fun SonivellColors.paraBlocos(destaque: Color) = (if (isDark) blocosEscuro(destaque) else blocosClaro(destaque)).copy(
    fundo = background, cartao = surface, alto = surfaceHigh,
    texto = textPrimary, apoio = textSecondary, linha = outline,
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
    )

    val cartaz = t(190, 0.79f)
    val numeroGigante = t(104)
    val capa = t(54)
    val colecao = t(44)
    val tela = t(40)
    val saudacao = t(36)
    val telaInterna = t(34)
    val bloco = t(32)
    val folha = t(30)
    val cartao = t(24)
    val secao = t(21)
    val grupo = t(18)
}

/** Textos em Manrope, com números de largura igual. Os títulos ficam em [Titulos]. */
object Textos {
    private fun m(tamanho: Double, peso: Int, linha: Int) = TextStyle(
        fontFamily = Manrope,
        fontFeatureSettings = "tnum",
        fontWeight = FontWeight(peso),
        fontSize = tamanho.sp,
        lineHeight = linha.sp,
    )

    val destaque = m(17.0, 700, 24)
    val corpo = m(15.0, 600, 21)
    val saudacao = m(15.0, 700, 21)
    val explicacao = m(14.5, 600, 21)
    val nome = m(15.0, 700, 20)
    val botao = m(15.5, 800, 20)
    val apoio = m(13.0, 600, 18)
    val duracao = m(13.0, 700, 18)
    val ladrilho = m(15.0, 800, 19)
    val item = m(14.5, 800, 20)
    val filtro = m(14.0, 700, 20)
    val aba = m(12.0, 700, 16)
    val etiqueta = m(12.0, 800, 16)
}
