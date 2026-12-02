package es.ahorra.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/**
 * Logotipo oficial de GOMV: una G de línea fina (círculo con barra), el emblema central de la M y la V (un chevrón
 * con la muesca de la M arriba y la punta de la V abajo) y una O. Todo con el mismo grosor de línea, sin relleno.
 *
 * Geometría medida sobre el archivo oficial (lienzo de 1024 × 1024) y ajustada por comparación de píxeles; es la misma
 * que usan el icono vectorial y los SVG de docs/brand/. No se deforma: solo se escala.
 */
private const val SW = 15.5f
private const val R = 131.5f
private const val CY = 512f
private const val GX = 298f
private const val OX = 725.5f
private const val BAR_X = 280.25f
private const val CX = 511.5f
private const val PEAK_L = 386f
private const val PEAK_R = 637f
private const val PEAK_Y = 390.5f
private const val VALLEY_Y = 463.5f
private const val TIP_Y = 635.25f

// Caja que ocupa el logotipo (borde exterior de los trazos).
private const val MIN_X = GX - R - SW / 2f
private const val MAX_X = OX + R + SW / 2f
private const val MIN_Y = CY - R - SW / 2f
private const val MAX_Y = CY + R + SW / 2f

/** Proporción ancho/alto del logotipo. [wordmark] se conserva por compatibilidad: el logotipo oficial es uno solo. */
@Suppress("UNUSED_PARAMETER")
internal fun logoAspect(wordmark: Boolean): Float = (MAX_X - MIN_X) / (MAX_Y - MIN_Y)

/** Dibuja el logotipo centrado en el área. [progress] (0..1) lo va apareciendo por partes: G, centro y O. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun GomvMarkCanvas(modifier: Modifier, brush: Brush, wordmark: Boolean, progress: Float) {
    Canvas(modifier) {
        val extW = MAX_X - MIN_X
        val extH = MAX_Y - MIN_Y
        val k = minOf(size.width / extW, size.height / extH)
        val ox = (size.width - extW * k) / 2f - MIN_X * k
        val oy = (size.height - extH * k) / 2f - MIN_Y * k
        fun x(u: Float) = ox + u * k
        fun y(u: Float) = oy + u * k
        fun alphaOf(index: Int) = (progress * 1.8f - index * 0.3f).coerceIn(0f, 1f)

        val line = Stroke(width = SW * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val miter = Stroke(width = SW * k, cap = StrokeCap.Butt, join = StrokeJoin.Miter, miter = 10f)

        // G: círculo y barra.
        val aG = alphaOf(0)
        if (aG > 0f) {
            drawCircle(brush, radius = R * k, center = Offset(x(GX), y(CY)), alpha = aG, style = line)
            val bar = Path().apply {
                moveTo(x(BAR_X), y(CY))
                lineTo(x(GX + R), y(CY))
            }
            drawPath(bar, brush, alpha = aG, style = line)
        }
        // Centro: chevrón cerrado (muesca de la M y punta de la V).
        val aC = alphaOf(1)
        if (aC > 0f) {
            val kite = Path().apply {
                moveTo(x(CX), y(TIP_Y))
                lineTo(x(PEAK_L), y(PEAK_Y))
                lineTo(x(CX), y(VALLEY_Y))
                lineTo(x(PEAK_R), y(PEAK_Y))
                close()
            }
            drawPath(kite, brush, alpha = aC, style = miter)
        }
        // O.
        val aO = alphaOf(2)
        if (aO > 0f) {
            drawCircle(brush, radius = R * k, center = Offset(x(OX), y(CY)), alpha = aO, style = line)
        }
    }
}

/** Logotipo de GOMV con la animación de entrada. [letters] se ignora: solo existe la versión completa. */
@Composable
fun GomvLogo(
    width: Dp,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    brush: Brush? = null,
    letters: Boolean = true,
    animate: Boolean = true,
) {
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animate) progress.animateTo(1f, tween(1400, delayMillis = 200, easing = EmphasizedDecelerate))
    }
    GomvMarkCanvas(
        modifier = modifier.width(width).aspectRatio(logoAspect(letters)),
        brush = brush ?: SolidColor(color),
        wordmark = letters,
        progress = progress.value,
    )
}
