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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import kotlin.math.acos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Logotipo de GOMV. La G y la O son dos anillos entrelazados: la barra de la G pasa por encima de la O y la O pasa por
 * encima del arco inferior de la G, como dos eslabones. La M y la V se trazan con el mismo grosor de línea.
 *
 * Geometría en unidades de radio (R = 1), idéntica a la del icono vectorial y a los SVG de docs/brand/.
 */
private const val STROKE = 0.16f      // grosor de línea
private const val SPACING = 1.5f      // distancia entre los centros de la G y la O
private const val WORD_RIGHT = 6.7f   // borde derecho de la V (centro de la línea)

private val gapAlpha = acos((1f - (SPACING / 2f) * (SPACING / 2f)) - (SPACING / 2f) * (SPACING / 2f))
private val crossingDeg = Math.toDegrees(acos((SPACING / 2f).toDouble())).toFloat()
private val halfGapG = Math.toDegrees(((STROKE / sin(gapAlpha) + 0.7f * STROKE) / 2f).toDouble()).toFloat()
private val halfGapBar = Math.toDegrees(((STROKE + 0.7f * STROKE) / 2f).toDouble()).toFloat()

/** Proporción ancho/alto del logotipo completo o solo del emblema (G y O). */
internal fun logoAspect(wordmark: Boolean): Float {
    val right = if (wordmark) WORD_RIGHT else SPACING + 1f
    return (right + 1f + STROKE) / (2f + STROKE)
}

/** Dibuja el logotipo centrado en el área. [progress] (0..1) lo va trazando letra a letra. */
@Composable
internal fun GomvMarkCanvas(modifier: Modifier, brush: Brush, wordmark: Boolean, progress: Float) {
    Canvas(modifier) {
        val minX = -1f - STROKE / 2f
        val right = if (wordmark) WORD_RIGHT else SPACING + 1f
        val extW = right + 1f + STROKE
        val extH = 2f + STROKE
        val k = minOf(size.width / extW, size.height / extH)
        val ox = (size.width - extW * k) / 2f - minX * k
        val oy = size.height / 2f
        fun x(u: Float) = ox + u * k
        fun y(u: Float) = oy + u * k
        val butt = Stroke(width = STROKE * k, cap = StrokeCap.Butt)
        val round = Stroke(width = STROKE * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun alphaOf(index: Int) = (progress * 1.8f - index * 0.25f).coerceIn(0f, 1f)

        // G: dos tramos de arco (el hueco deja pasar la O por encima) y la barra, que pasa por encima de la O.
        val aG = alphaOf(0)
        if (aG > 0f) {
            val topLeft = Offset(x(-1f), y(-1f))
            val box = Size(2f * k, 2f * k)
            drawArc(brush, 0f, crossingDeg - halfGapG, false, topLeft, box, alpha = aG, style = butt)
            drawArc(brush, crossingDeg + halfGapG, 300f - crossingDeg - halfGapG, false, topLeft, box, alpha = aG, style = butt)
            drawLine(brush, Offset(x(0.12f), y(0f)), Offset(x(1f + STROKE / 2f), y(0f)), strokeWidth = STROKE * k, alpha = aG)
        }
        // O: circunferencia con un hueco donde pasa la barra de la G.
        val aO = alphaOf(1)
        if (aO > 0f) {
            drawArc(
                brush, 180f + halfGapBar, 360f - 2f * halfGapBar, false,
                Offset(x(SPACING - 1f), y(-1f)), Size(2f * k, 2f * k), alpha = aO, style = butt,
            )
        }
        if (wordmark) {
            val aM = alphaOf(2)
            if (aM > 0f) {
                val m = Path().apply {
                    moveTo(x(2.95f), y(1f)); lineTo(x(2.95f), y(-1f)); lineTo(x(3.75f), y(0.2f))
                    lineTo(x(4.55f), y(-1f)); lineTo(x(4.55f), y(1f))
                }
                drawPath(m, brush, alpha = aM, style = round)
            }
            val aV = alphaOf(3)
            if (aV > 0f) {
                val v = Path().apply { moveTo(x(5.1f), y(-1f)); lineTo(x(5.9f), y(1f)); lineTo(x(WORD_RIGHT), y(-1f)) }
                drawPath(v, brush, alpha = aV, style = round)
            }
        }
    }
}

/**
 * Logotipo horizontal "GOMV" o, con [letters] = false, solo el emblema de los dos anillos (G y O).
 * [animate] lo traza al aparecer.
 */
@Composable
fun GomvLogo(
    width: Dp,
    color: Color,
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
