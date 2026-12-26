package com.juscelino.sonivell.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import android.os.Build
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.UiStyle

/** Paleta do mockup: grafite + um único acento. */
@Immutable
data class SonivellColors(
    val background: Color = Color(0xFF0E0F11),
    val surface: Color = Color(0xFF1A1C20),
    val surfaceLow: Color = Color(0xFF16181B),
    val surfaceHigh: Color = Color(0xFF24272C),
    val outline: Color = Color(0xFF2E3137),
    val track: Color = Color(0xFF2A2D33),
    val textPrimary: Color = Color(0xFFF2F3F5),
    val textSecondary: Color = Color(0xFF9BA1A9),
    val textTertiary: Color = Color(0xFFC9CDD3),
    val accent: Color = Accents.Lima,
    val onAccent: Color = Color(0xFF0E0F11),
    /** Fundo do mini player, um degrau acima da superfície. */
    val miniPlayer: Color = Color(0xFF1E2125),
    val isDark: Boolean = true,
)

enum class ThemeMode { AUTO, LIGHT, DARK }

/**
 * Cores de destaque. Cada uma tem a versão para o tema escuro (clara, vibrante) e para o
 * claro (mais escura), para que texto e ícones na cor de destaque sigam legíveis.
 */
enum class AccentChoice(val dark: Color, val light: Color) {
    Lima(Bloco.Lima, Color(0xFF4A7300)),
    Azul(Color(0xFF7CC4FF), Color(0xFF0B5FAA)),
    Laranja(Color(0xFFFF9F5A), Color(0xFFAD4A00)),
    Lilas(Color(0xFFE8A6FF), Color(0xFF8338A8)),
    Rosa(Color(0xFFFF8FB1), Color(0xFFB0305C)),
    Turquesa(Color(0xFF5FE3D0), Color(0xFF00756A)),
    /** Verde #1DB954 (RGB 29, 185, 84); no tema claro, um tom mais escuro para o texto passar 4,5:1. */
    Verde(Color(0xFF1DB954), Color(0xFF117A37)),
    /** Creme; no claro, um dourado escuro para o texto passar 4,5:1. */
    Creme(Color(0xFFEFE3CC), Color(0xFF7A5A1E)),
}

/** Estilo visual atual, para os componentes comuns ajustarem a assinatura (capa vazia, progresso…). */
val LocalUiStyle = staticCompositionLocalOf { UiStyle.SONIVELL }

object Accents {
    val Lima = Color(0xFFC8F04A)
    val Azul = Color(0xFF7CC4FF)
    val Laranja = Color(0xFFFF9F5A)
    val Lilas = Color(0xFFE8A6FF)
}

/** Tons das capas geradas quando a faixa não tem arte embutida. */
object ArtTones {
    val backgrounds = listOf(
        Color(0xFF1B2A26), Color(0xFF1D2433), Color(0xFF2E221A), Color(0xFF2A1D30),
    )
    val rings = listOf(
        Color(0xFF3B6457), Color(0xFF3A4A6B), Color(0xFF6B4A33), Color(0xFF5A3D66),
    )
    val cores = listOf(Accents.Lima, Accents.Azul, Accents.Laranja, Accents.Lilas)
}

@OptIn(ExperimentalTextApi::class)
private fun manrope(weight: Int) = Font(
    resId = R.font.manrope,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Manrope = FontFamily(
    manrope(400), manrope(500), manrope(600), manrope(700), manrope(800),
)

/** Números tabulares (tnum) em todo o app: contagens, durações e tempos alinham em coluna. */
private val SonivellTypography = Typography(
    displaySmall = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, letterSpacing = (-0.6).sp),
    headlineSmall = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, letterSpacing = (-0.5).sp),
    titleLarge = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold, fontSize = 15.sp),
    titleSmall = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.Medium, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.Medium, fontSize = 13.sp),
    labelLarge = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = Manrope, fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.4.sp),
)

val LocalSonivellColors = staticCompositionLocalOf { SonivellColors() }

object SonivellTheme {
    val colors: SonivellColors
        @Composable get() = LocalSonivellColors.current

    val icons: SonivellIcons
        @Composable get() = LocalSonivellIcons.current

    /** Cartões em vidro (em todos os temas); ver [glassSurface]. */
    val glass: Boolean
        @Composable get() = LocalGlass.current

    /** Estilo visual atual (Sonivell, Ondas, Essencial, Contraste, Clássico). */
    val style: UiStyle
        @Composable get() = LocalUiStyle.current
}

@Composable
fun SonivellTheme(
    accent: AccentChoice = AccentChoice.Lima,
    darkTheme: Boolean = true,
    iconStyle: IconStyle = IconStyle.FINO,
    /** Cor de destaque tirada do papel de parede (Material You, Android 12+). */
    systemColors: Boolean = false,
    /** Cartões em vidro: translúcidos, com sombra e brilho. Ligado em todos os temas. */
    glass: Boolean = true,
    /** Estilo visual: escolhe a paleta escura e a assinatura dos componentes comuns. */
    style: UiStyle = UiStyle.SONIVELL,
    /** Fundo das telas com a capa que está tocando, desfocada ([GlassMaterial.backdrop]). */
    artBackdrop: Boolean = true,
    /** Tudo sólido: sem fundo da capa, sem desfoque e sem cartões translúcidos. */
    reduceTransparency: Boolean = false,
    /** Economia de bateria ligada: o desfoque das barras para (o resto do vidro fica). */
    powerSave: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val dynamic = systemColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    // Nas peças novas o destaque é sempre fundo, então vale o tom claro nos dois modos.
    val destaque = if (dynamic) dynamicLightColorScheme(context).primaryContainer else accent.dark
    val blocos = blocosDoEstilo(style, darkTheme, destaque)
    val colors = blocos.paraSonivell()
    val scheme = (if (darkTheme) darkColorScheme() else lightColorScheme()).copy(
        primary = colors.accent,
        onPrimary = colors.onAccent,
        background = colors.background,
        onBackground = colors.textPrimary,
        surface = colors.background,
        onSurface = colors.textPrimary,
        surfaceVariant = colors.surface,
        onSurfaceVariant = colors.textSecondary,
        outline = colors.outline,
    )
    // Blocos de cor cheia em todos os estilos: sem fundo da capa e sem desfoque.
    val material = GlassMaterial(backdrop = false, blur = false, scrim = if (darkTheme) SCRIM_DARK else SCRIM_LIGHT)
    androidx.compose.runtime.CompositionLocalProvider(
        LocalSonivellColors provides colors,
        LocalBlocos provides blocos,
        LocalSonivellIcons provides iconStyle.icons(),
        LocalGlass provides false,
        LocalGlassMaterial provides material,
        LocalUiStyle provides style,
    ) {
        MaterialTheme(colorScheme = scheme, typography = SonivellTypography, content = content)
    }
}
