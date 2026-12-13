package es.ahorra.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * GOMV Financial — paleta "Dark Premium" (fase 2 del rediseño). Tokens con nombre propio:
 * Obsidian #080D14 · Midnight #101925 · Slate #192536 · Emerald #35C99A · Mint #8CE8C4 · White #F4F7FA · Steel #91A0B1 · Danger #F07178.
 * El esmeralda se reserva para progreso y acciones positivas.
 */
val Obsidian = Color(0xFF080D14)
val Midnight = Color(0xFF101925)
val Slate = Color(0xFF192536)
val Emerald = Color(0xFF35C99A)
val Mint = Color(0xFF8CE8C4)
val SoftWhite = Color(0xFFF4F7FA)
val Steel = Color(0xFF91A0B1)
val Danger = Color(0xFFF07178)

/** Espaciado: múltiplos de 4 dp. */
object Space {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

/** Números tabulares para indicadores financieros (las cifras no "bailan" al cambiar). */
val TabularNumbers = TextStyle(fontFeatureSettings = "tnum")

/** Tinta cálida: texto y trazos sobre las superficies con degradado champán (contraste alto). */
val OnBrand = Color(0xFF080D14)

/** Tinta profunda de las superficies oscuras (tarjeta principal, pantalla de carga). */
val Ink = Color(0xFF101925)
val InkRaised = Color(0xFF192536)

/** Champán claro y latón: los dos extremos del degradado de marca. */
val Champagne = Color(0xFF8CE8C4)
val Brass = Color(0xFF35C99A)

/** Degradado de marca para superficies destacadas y pantallas de bienvenida. [accentText] sirve para texto de énfasis sobre el fondo normal. */
@Immutable
class AhorraBrand(val gradientStart: Color, val gradientEnd: Color, val accentText: Color) {
    val gradient: Brush get() = Brush.linearGradient(listOf(gradientStart, gradientEnd))
}

val LocalBrand = staticCompositionLocalOf { AhorraBrand(Champagne, Brass, Color(0xFF0F6B53)) }

private val Primary = Color(0xFF127A5E)
private val PrimaryDark = Color(0xFF5FCBA6)

private fun lightScheme(): ColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color(0xFFF4F6F2),
    primaryContainer = Color(0xFFD5EEE4),
    onPrimaryContainer = Color(0xFF0B2E24),
    secondary = Color(0xFF4A5A54),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3EAE6),
    onSecondaryContainer = Color(0xFF16221E),
    tertiary = Color(0xFF0F6B53),
    background = Color(0xFFF4F6F2),
    onBackground = Color(0xFF101C19),
    surface = Color(0xFFF4F6F2),
    onSurface = Color(0xFF101C19),
    surfaceVariant = Color(0xFFE6EBE7),
    onSurfaceVariant = Color(0xFF55615C),
    outline = Color(0xFF8E9A95),
    outlineVariant = Color(0xFFD8DFDA),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F3EE),
    surfaceContainer = Color(0xFFEAEEE9),
    surfaceContainerHigh = Color(0xFFE4E9E4),
    surfaceContainerHighest = Color(0xFFDDE3DE),
)

private fun darkScheme(): ColorScheme = darkColorScheme(
    primary = Emerald,
    onPrimary = Obsidian,
    primaryContainer = Color(0xFF123C34),
    onPrimaryContainer = Mint,
    secondary = Steel,
    onSecondary = Obsidian,
    secondaryContainer = Slate,
    onSecondaryContainer = SoftWhite,
    tertiary = Mint,
    onTertiary = Obsidian,
    error = Danger,
    onError = Obsidian,
    background = Obsidian,
    onBackground = SoftWhite,
    surface = Obsidian,
    onSurface = SoftWhite,
    surfaceVariant = Slate,
    onSurfaceVariant = Steel,
    outline = Color(0xFF5E6E80),
    outlineVariant = Color(0xFF243246),
    surfaceContainerLowest = Midnight,
    surfaceContainerLow = Color(0xFF141F2E),
    surfaceContainer = Color(0xFF172233),
    surfaceContainerHigh = Slate,
    surfaceContainerHighest = Color(0xFF223147),
)

/**
 * Tipografía: sans geométrica del sistema (Manrope/Inter no se incluyen para no añadir recursos).
 * Se usan las familias del sistema para no añadir fuentes ni recursos de red.
 */
private val AhorraTypography: Typography = Typography().let { base ->
    val serif = FontFamily.SansSerif
    val t = base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = serif, fontWeight = FontWeight.Medium),
        displayMedium = base.displayMedium.copy(fontFamily = serif, fontWeight = FontWeight.Medium),
        displaySmall = base.displaySmall.copy(fontFamily = serif, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
        headlineLarge = base.headlineLarge.copy(fontFamily = serif, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp),
        headlineMedium = base.headlineMedium.copy(fontFamily = serif, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        headlineSmall = base.headlineSmall.copy(fontFamily = serif, fontWeight = FontWeight.SemiBold),
        titleLarge = base.titleLarge.copy(fontFamily = serif, fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp),
        labelMedium = base.labelMedium.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp),
        bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    )
    // Cifras tabulares en TODOS los estilos: importes, porcentajes y contadores no se desplazan al cambiar de valor.
    fun TextStyle.tnum() = copy(fontFeatureSettings = "tnum")
    t.copy(
        displayLarge = t.displayLarge.tnum(), displayMedium = t.displayMedium.tnum(), displaySmall = t.displaySmall.tnum(),
        headlineLarge = t.headlineLarge.tnum(), headlineMedium = t.headlineMedium.tnum(), headlineSmall = t.headlineSmall.tnum(),
        titleLarge = t.titleLarge.tnum(), titleMedium = t.titleMedium.tnum(), titleSmall = t.titleSmall.tnum(),
        bodyLarge = t.bodyLarge.tnum(), bodyMedium = t.bodyMedium.tnum(), bodySmall = t.bodySmall.tnum(),
        labelLarge = t.labelLarge.tnum(), labelMedium = t.labelMedium.tnum(), labelSmall = t.labelSmall.tnum(),
    )
}

private val AhorraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Tema claro/oscuro del sistema: marfil o tinta con acentos champán y latón. */
@Composable
fun AhorraTheme(
    // GOMV Financial es "Dark Premium": el oscuro es el aspecto por defecto. El claro se conserva para una opción futura de apariencia.
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val brand = AhorraBrand(Champagne, Brass, if (darkTheme) Mint else Color(0xFF0F6B53))
    CompositionLocalProvider(LocalBrand provides brand) {
        MaterialTheme(
            colorScheme = if (darkTheme) darkScheme() else lightScheme(),
            typography = AhorraTypography,
            shapes = AhorraShapes,
            content = content,
        )
    }
}
