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
val OnBrand = Color(0xFF0B1A16)

/** Tinta profunda de las superficies oscuras (tarjeta principal, pantalla de carga, eclosión). */
val Ink = Color(0xFF101C19)
val InkRaised = Color(0xFF1A2A26)

/** Champán claro y latón: los dos extremos del degradado de marca. */
val Champagne = Color(0xFFBFE6D6)
val Brass = Color(0xFF3FB08B)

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
    primary = PrimaryDark,
    onPrimary = OnBrand,
    primaryContainer = Color(0xFF14463A),
    onPrimaryContainer = Color(0xFFCDEEE1),
    secondary = Color(0xFFAAB5B0),
    onSecondary = OnBrand,
    secondaryContainer = Color(0xFF22302C),
    onSecondaryContainer = Color(0xFFDDE8E2),
    tertiary = Color(0xFF6FD1B0),
    background = Color(0xFF0C1614),
    onBackground = Color(0xFFE6ECE8),
    surface = Color(0xFF0C1614),
    onSurface = Color(0xFFE6ECE8),
    surfaceVariant = Color(0xFF22302C),
    onSurfaceVariant = Color(0xFFAAB5B0),
    outline = Color(0xFF6B7873),
    outlineVariant = Color(0xFF2A3A35),
    surfaceContainerLowest = Color(0xFF111C19),
    surfaceContainerLow = Color(0xFF15211E),
    surfaceContainer = Color(0xFF192622),
    surfaceContainerHigh = Color(0xFF1F2D29),
    surfaceContainerHighest = Color(0xFF263631),
)

/**
 * Tipografía: sans geométrica del sistema (Manrope/Inter no se incluyen para no añadir recursos).
 * Se usan las familias del sistema para no añadir fuentes ni recursos de red.
 */
private val AhorraTypography: Typography = Typography().let { base ->
    val serif = FontFamily.SansSerif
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
    val brand = AhorraBrand(Champagne, Brass, if (darkTheme) Color(0xFF6FD1B0) else Color(0xFF0F6B53))
    CompositionLocalProvider(LocalBrand provides brand) {
        MaterialTheme(
            colorScheme = if (darkTheme) darkScheme() else lightScheme(),
            typography = AhorraTypography,
            shapes = AhorraShapes,
            content = content,
        )
    }
}
