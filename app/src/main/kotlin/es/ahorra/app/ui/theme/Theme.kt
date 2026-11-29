package es.ahorra.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

/** Tinta cálida: texto y trazos sobre las superficies con degradado champán (contraste alto). */
val OnBrand = Color(0xFF17130C)

/** Tinta profunda de las superficies oscuras (tarjeta principal, pantalla de carga, eclosión). */
val Ink = Color(0xFF0D1016)
val InkRaised = Color(0xFF1B212C)

/** Champán claro y latón: los dos extremos del degradado de marca. */
val Champagne = Color(0xFFF0DFB6)
val Brass = Color(0xFFC79F52)

/** Degradado de marca para superficies destacadas y pantallas de bienvenida. [accentText] sirve para texto de énfasis sobre el fondo normal. */
@Immutable
class AhorraBrand(val gradientStart: Color, val gradientEnd: Color, val accentText: Color) {
    val gradient: Brush get() = Brush.linearGradient(listOf(gradientStart, gradientEnd))
}

val LocalBrand = staticCompositionLocalOf { AhorraBrand(Champagne, Brass, Color(0xFF7A5A1E)) }

private val Primary = Color(0xFF1E2330)
private val PrimaryDark = Color(0xFFDDBB72)

private fun lightScheme(): ColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color(0xFFF6EFDD),
    primaryContainer = Color(0xFFF1E5C6),
    onPrimaryContainer = Color(0xFF2E2208),
    secondary = Color(0xFF5A4A28),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFECE6D6),
    onSecondaryContainer = Color(0xFF2A2417),
    tertiary = Color(0xFF7A5A1E),
    background = Color(0xFFF8F6F1),
    onBackground = Color(0xFF16181F),
    surface = Color(0xFFF8F6F1),
    onSurface = Color(0xFF16181F),
    surfaceVariant = Color(0xFFEBE7DC),
    onSurfaceVariant = Color(0xFF5B5A54),
    outline = Color(0xFF9B9786),
    outlineVariant = Color(0xFFE0DBCC),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF3F0E8),
    surfaceContainer = Color(0xFFEEEAE0),
    surfaceContainerHigh = Color(0xFFE8E4D8),
    surfaceContainerHighest = Color(0xFFE1DDCF),
)

private fun darkScheme(): ColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnBrand,
    primaryContainer = Color(0xFF47381A),
    onPrimaryContainer = Color(0xFFF3E6C4),
    secondary = Color(0xFFCDBB8C),
    onSecondary = OnBrand,
    secondaryContainer = Color(0xFF2E2A1F),
    onSecondaryContainer = Color(0xFFEFE4C7),
    tertiary = Color(0xFFE3C98A),
    background = Color(0xFF0E1015),
    onBackground = Color(0xFFEDEAE2),
    surface = Color(0xFF0E1015),
    onSurface = Color(0xFFEDEAE2),
    surfaceVariant = Color(0xFF262B35),
    onSurfaceVariant = Color(0xFFB4B1A7),
    outline = Color(0xFF70747F),
    outlineVariant = Color(0xFF2D333F),
    surfaceContainerLowest = Color(0xFF151921),
    surfaceContainerLow = Color(0xFF191E27),
    surfaceContainer = Color(0xFF1E232D),
    surfaceContainerHigh = Color(0xFF252B36),
    surfaceContainerHighest = Color(0xFF2D3441),
)

/**
 * Tipografía editorial: títulos y cifras en serif (carácter de revista financiera), texto de lectura en sans.
 * Se usan las familias del sistema para no añadir fuentes ni recursos de red.
 */
private val AhorraTypography: Typography = Typography().let { base ->
    val serif = FontFamily.Serif
    base.copy(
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
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val brand = AhorraBrand(Champagne, Brass, if (darkTheme) Color(0xFFE3C98A) else Color(0xFF7A5A1E))
    CompositionLocalProvider(LocalBrand provides brand) {
        MaterialTheme(
            colorScheme = if (darkTheme) darkScheme() else lightScheme(),
            typography = AhorraTypography,
            shapes = AhorraShapes,
            content = content,
        )
    }
}
