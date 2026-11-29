package es.ahorra.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Logotipo de GOMV: cuatro anillos entrelazados, uno por letra (G, O, M, V). Cada pareja contigua se cruza en dos
 * puntos y en uno pasa un anillo por encima y en el otro por debajo, como los eslabones de una cadena.
 *
 * La geometría (radio 1, separación [SPACING]) es la misma que la del icono vectorial y la de los SVG de docs/brand.
 */
internal enum class RingLayout { Row, Square }

private const val SPACING = 1.7f

private fun centers(layout: RingLayout): List<Pair<Float, Float>> = when (layout) {
    RingLayout.Row -> List(4) { it * SPACING to 0f }
    // Orden de lectura: G O / M V.
    RingLayout.Square -> listOf(0f to 0f, SPACING to 0f, 0f to SPACING, SPACING to SPACING)
}

/** Parejas (i, j): el anillo i pasa por encima en el cruce "superior" (a la derecha de i→j en pantalla) y j en el otro. */
private fun pairs(layout: RingLayout): List<Pair<Int, Int>> = when (layout) {
    RingLayout.Row -> listOf(0 to 1, 1 to 2, 2 to 3)
    RingLayout.Square -> listOf(0 to 1, 1 to 3, 2 to 3, 0 to 2)
}

/** Proporción ancho/alto del logotipo, para dimensionarlo sin deformarlo. */
internal fun ringsAspect(layout: RingLayout, strokeRatio: Float): Float {
    val c = centers(layout)
    val w = c.maxOf { it.first } - c.minOf { it.first } + 2f + strokeRatio
    val h = c.maxOf { it.second } - c.minOf { it.second } + 2f + strokeRatio
    return w / h
}

private class Gap(val center: Float, val half: Float)

private fun computeGaps(layout: RingLayout, strokeRatio: Float): List<List<Gap>> {
    val c = centers(layout)
    val gaps = List(c.size) { mutableListOf<Gap>() }
    for ((i, j) in pairs(layout)) {
        val dx = c[j].first - c[i].first
        val dy = c[j].second - c[i].second
        val d = hypot(dx, dy)
        val h = sqrt(1f - (d / 2f) * (d / 2f))
        val mx = (c[i].first + c[j].first) / 2f
        val my = (c[i].second + c[j].second) / 2f
        val nx = -dy / d
        val ny = dx / d
        val alpha = acos((h * h - (d / 2f) * (d / 2f)))
        val half = Math.toDegrees(((strokeRatio / sin(alpha) + 0.7f * strokeRatio) / 2f).toDouble()).toFloat()
        for (sgn in intArrayOf(1, -1)) {
            val px = mx + nx * h * sgn
            val py = my + ny * h * sgn
            // sgn = +1: pasa j por encima (hueco en i); sgn = -1: pasa i por encima (hueco en j).
            val ring = if (sgn > 0) i else j
            val ang = Math.toDegrees(atan2(py - c[ring].second, px - c[ring].first).toDouble()).toFloat()
            gaps[ring] += Gap(((ang % 360f) + 360f) % 360f, half)
        }
    }
    return gaps
}

/**
 * Dibuja el logotipo centrado en el área actual. [progress] (0..1) hace aparecer los anillos uno tras otro.
 * Con [letters] se dibuja la letra de cada anillo en su centro.
 */
@Composable
internal fun GomvRingsCanvas(
    modifier: Modifier,
    layout: RingLayout,
    brush: Brush,
    strokeRatio: Float,
    letters: Boolean,
    letterBrushColor: Color,
    progress: Float,
) {
    val measurer = rememberTextMeasurer()
    val gaps = remember(layout, strokeRatio) { computeGaps(layout, strokeRatio) }
    Canvas(modifier) {
        val c = centers(layout)
        val minX = c.minOf { it.first }
        val maxX = c.maxOf { it.first }
        val minY = c.minOf { it.second }
        val maxY = c.maxOf { it.second }
        val extW = maxX - minX + 2f + strokeRatio
        val extH = maxY - minY + 2f + strokeRatio
        val k = minOf(size.width / extW, size.height / extH)
        val ox = (size.width - extW * k) / 2f + (1f + strokeRatio / 2f) * k - minX * k
        val oy = (size.height - extH * k) / 2f + (1f + strokeRatio / 2f) * k - minY * k
        val stroke = Stroke(width = strokeRatio * k, cap = StrokeCap.Butt)
        for (r in c.indices) {
            val a = (progress * 1.7f - r * 0.22f).coerceIn(0f, 1f)
            if (a <= 0f) continue
            val cx = ox + c[r].first * k
            val cy = oy + c[r].second * k
            val g = gaps[r].sortedBy { it.center }
            if (g.isEmpty()) {
                drawCircle(brush, radius = k, center = Offset(cx, cy), alpha = a, style = stroke)
            } else {
                for (n in g.indices) {
                    val cur = g[n]
                    val next = g[(n + 1) % g.size]
                    val start = (cur.center + cur.half) % 360f
                    val end = (next.center - next.half + 360f) % 360f
                    val sweep = ((end - start) % 360f + 360f) % 360f
                    drawArc(
                        brush = brush,
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(cx - k, cy - k),
                        size = Size(2f * k, 2f * k),
                        alpha = a,
                        style = stroke,
                    )
                }
            }
            if (letters) {
                val style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Normal,
                    fontSize = (k * 0.95f).toSp(),
                )
                val layoutResult = measurer.measure("GOMV"[r].toString(), style)
                drawText(
                    layoutResult,
                    color = letterBrushColor.copy(alpha = letterBrushColor.alpha * a),
                    topLeft = Offset(cx - layoutResult.size.width / 2f, cy - layoutResult.size.height / 2f),
                )
            }
        }
    }
}

/**
 * Logotipo horizontal "G O M V" (cuatro anillos entrelazados con su letra) o, con [letters] = false, solo los anillos.
 * [animate] hace que los anillos se encadenen al aparecer.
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
    val stroke = 0.14f
    GomvRingsCanvas(
        modifier = modifier.width(width).aspectRatio(ringsAspect(RingLayout.Row, stroke)),
        layout = RingLayout.Row,
        brush = brush ?: SolidColor(color),
        strokeRatio = stroke,
        letters = letters,
        letterBrushColor = color,
        progress = progress.value,
    )
}
