package es.ahorra.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import es.ahorra.app.R
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.ahorra.core.GoalSeries
import java.time.LocalDate
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlin.math.roundToInt
import es.ahorra.core.SeriesPoint
import kotlin.math.sin
import kotlin.random.Random
import es.ahorra.app.ui.theme.OnBrand

/** Anillo de progreso con degradado que se dibuja con una animación suave. */
@Composable
fun ProgressRing(
    fraction: Float,
    modifier: Modifier = Modifier,
    diameter: Dp = 160.dp,
    strokeWidth: Dp = 14.dp,
    trackColor: Color = OnBrand.copy(alpha = 0.22f),
    startColor: Color = OnBrand.copy(alpha = 0.75f),
    endColor: Color = OnBrand,
    durationMillis: Int = 1100,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
        label = "ring",
    )
    Box(modifier.size(diameter).ambientGlow(endColor, 0.10f + 0.22f * animated, radiusScale = 0.95f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (animated > 0.001f) {
                rotate(degrees = -90f) {
                    drawArc(
                        brush = Brush.sweepGradient(listOf(startColor, endColor)),
                        startAngle = 0f,
                        sweepAngle = 360f * animated,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
            }
        }
        content()
    }
}

/** Barra de progreso redondeada, animada, sin "punto final" ni sorpresas visuales. */
@Composable
fun ProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    description: String,
    trackColor: Color,
    barBrush: Brush,
    thickness: Dp = 10.dp,
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "bar",
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(thickness)
            .clip(CircleShape)
            .background(trackColor)
            .semantics { contentDescription = description },
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(CircleShape)
                .background(barBrush),
        )
    }
}

/** Importe animado: delega en [AnimatedRollingAmount] (odómetro por dígito, cifras tabulares). */
@Composable
fun AnimatedMoney(
    minor: Long,
    currencyCode: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) = AnimatedRollingAmount(minor, currencyCode, style, modifier, color)

/**
 * Emblema compacto de GOMV: la G y la O entrelazadas sobre una placa con degradado y un filete interior.
 * Es el mismo dibujo que el icono de la app. [animateGrowth] encadena los anillos al aparecer.
 */
@Composable
fun BrandMark(
    diameter: Dp,
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier,
    animateGrowth: Boolean = true,
    glyphColor: Color = OnBrand,
) {
    val grow = remember { Animatable(if (animateGrowth) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animateGrowth) grow.animateTo(1f, tween(1200, delayMillis = 250, easing = EmphasizedDecelerate))
    }
    Box(modifier.size(diameter)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            drawRoundRect(
                brush = Brush.linearGradient(listOf(startColor, endColor), Offset.Zero, Offset(w, w)),
                cornerRadius = CornerRadius(w * 0.30f),
            )
            // Filete interior, muy fino.
            val inset = w * 0.05f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.35f),
                topLeft = Offset(inset, inset),
                size = Size(w - 2 * inset, w - 2 * inset),
                cornerRadius = CornerRadius(w * 0.26f),
                style = Stroke(width = (w * 0.008f).coerceAtLeast(1f)),
            )
        }
        GomvMarkCanvas(
            modifier = Modifier.fillMaxSize().padding(horizontal = diameter * 0.16f, vertical = diameter * 0.3f),
            brush = SolidColor(glyphColor),
            wordmark = false,
            progress = grow.value,
        )
    }
}

/** Rotulo "GOMV": serif con mucho espaciado entre letras, como un membrete. */
@Composable
fun GomvWordmark(
    color: Color,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.TextUnit = 40.sp,
) {
    Text(
        text = stringResource(R.string.app_name),
        color = color,
        modifier = modifier,
        style = TextStyle(
            fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = size,
            letterSpacing = size * 0.22f,
        ),
    )
}

/** Filete fino con un rombo central: separador de membrete. */
@Composable
fun HairlineDivider(color: Color, modifier: Modifier = Modifier, width: Dp = 120.dp) {
    Canvas(modifier.size(width, 10.dp)) {
        val y = size.height / 2f
        val mid = size.width / 2f
        val gap = 9.dp.toPx()
        val sw = 1.dp.toPx()
        drawLine(Brush.horizontalGradient(listOf(Color.Transparent, color), 0f, mid - gap), Offset(0f, y), Offset(mid - gap, y), strokeWidth = sw)
        drawLine(Brush.horizontalGradient(listOf(color, Color.Transparent), mid + gap, size.width), Offset(mid + gap, y), Offset(size.width, y), strokeWidth = sw)
        val d = 3.dp.toPx()
        val diamond = Path().apply {
            moveTo(mid, y - d); lineTo(mid + d, y); lineTo(mid, y + d); lineTo(mid - d, y); close()
        }
        drawPath(diamond, color)
    }
}

/** Fondo con degradado y destellos que se mueven despacio. */
@Composable
fun AnimatedBackdrop(
    start: Color,
    end: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "backdrop")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
    Box(modifier.background(Brush.linearGradient(listOf(start, end)))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            fun glow(cx: Float, cy: Float, radius: Float, alpha: Float) {
                val center = Offset(cx, cy)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White.copy(alpha = alpha), Color.Transparent), center, radius),
                    radius = radius,
                    center = center,
                )
            }
            glow(w * (0.15f + 0.20f * drift), h * (0.18f + 0.06f * drift), w * 0.60f, 0.20f)
            glow(w * (0.90f - 0.25f * drift), h * (0.55f - 0.10f * drift), w * 0.70f, 0.14f)
            glow(w * (0.30f + 0.30f * drift), h * (0.95f - 0.08f * drift), w * 0.65f, 0.16f)
        }
        content()
    }
}

private class Particle(
    val x: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val width: Float,
    val height: Float,
    val spin: Float,
    val phase: Float,
)

private val ConfettiColors = listOf(
    Color(0xFFBFE6D6), Color(0xFFFFFFFF), Color(0xFF3FB08B),
    Color(0xFFEAF8F2), Color(0xFF6FD1B0), Color(0xFF168568),
)
private const val CONFETTI_SECONDS = 3.2f

/** Lluvia de confeti breve. Cada vez que [trigger] sube, se lanza otra. No captura toques. */
@Composable
fun ConfettiBurst(trigger: Int, modifier: Modifier = Modifier) {
    var t by remember { mutableFloatStateOf(-1f) }
    val particles = remember(trigger) {
        val random = Random(trigger)
        List(120) {
            Particle(
                x = random.nextFloat(),
                vx = (random.nextFloat() - 0.5f) * 0.30f,
                vy = 0.20f + random.nextFloat() * 0.35f,
                color = ConfettiColors[random.nextInt(ConfettiColors.size)],
                width = 6f + random.nextFloat() * 8f,
                height = 10f + random.nextFloat() * 10f,
                spin = (random.nextFloat() - 0.5f) * 3f,
                phase = random.nextFloat() * 6.28f,
            )
        }
    }
    LaunchedEffect(trigger) {
        if (trigger <= 0) {
            t = -1f
            return@LaunchedEffect
        }
        val start = withFrameNanos { it }
        while (true) {
            val seconds = (withFrameNanos { it } - start) / 1_000_000_000f
            t = seconds
            if (seconds >= CONFETTI_SECONDS) break
        }
        t = -1f
    }
    if (t >= 0f) {
        Canvas(modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val fade = 1f - ((t / CONFETTI_SECONDS - 0.70f) / 0.30f).coerceIn(0f, 1f)
            particles.forEach { p ->
                val y = (-0.06f + p.vy * t + 0.35f * t * t * 0.18f) * h
                val x = (p.x + p.vx * t) * w + sin(t * 3f + p.phase) * 14f
                if (y in -40f..(h + 40f)) {
                    rotate(degrees = p.spin * t * 360f, pivot = Offset(x, y)) {
                        drawRect(
                            color = p.color.copy(alpha = fade),
                            topLeft = Offset(x - p.width / 2f, y - p.height / 2f),
                            size = Size(p.width, p.height),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Evolución real frente al plan: curva suave (Bézier) de grosor creciente con relleno degradado, plan punteado y un
 * selector táctil: al tocar o arrastrar se ve el importe exacto de ese día. Se revela de izquierda a derecha al aparecer.
 */
@Composable
fun ProgressChart(
    series: GoalSeries,
    targetMinor: Long,
    description: String,
    lineColor: Color,
    planColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier,
    currencyCode: String = "EUR",
) {
    val points = series.actual + series.plan
    if (points.size < 2 || series.actual.isEmpty()) return
    val minDay = points.minOf { it.date.toEpochDay() }
    val maxDay = points.maxOf { it.date.toEpochDay() }.coerceAtLeast(minDay + 1)
    val maxValue = maxOf(targetMinor, points.maxOf { it.savedMinor }).coerceAtLeast(1L)
    val reveal = remember(series) { Animatable(if (Feedback.reducedMotion) 1f else 0f) }
    LaunchedEffect(series) { if (!Feedback.reducedMotion) reveal.animateTo(1f, tween(1300, easing = FastOutSlowInEasing)) }
    var touchX by remember { mutableStateOf<Float?>(null) }
    var widthPx by remember { mutableStateOf(1f) }
    val view = LocalView.current
    val density = LocalDensity.current

    fun dayAt(x: Float): Long = minDay + ((x / widthPx).coerceIn(0f, 1f) * (maxDay - minDay)).toLong()
    // Valor real del día tocado: el último punto registrado hasta esa fecha.
    fun actualAt(day: Long): SeriesPoint =
        series.actual.lastOrNull { it.date.toEpochDay() <= day } ?: series.actual.first()

    Box(modifier) {
        Canvas(
            Modifier
                .matchParentSize()
                .semantics { contentDescription = description }
                .pointerInput(series) {
                    detectDragGestures(
                        onDragStart = { touchX = it.x; Feedback.tick(view) },
                        onDragEnd = { touchX = null },
                        onDragCancel = { touchX = null },
                    ) { change, _ ->
                        val before = touchX?.let { actualAt(dayAt(it)) }
                        touchX = change.position.x
                        if (before != actualAt(dayAt(change.position.x))) Feedback.drag(view)
                    }
                },
        ) {
            val w = this.size.width
            val h = this.size.height
            widthPx = w
            val padTop = 8.dp.toPx()
            val padBottom = 6.dp.toPx()
            fun px(date: LocalDate): Float = (date.toEpochDay() - minDay).toFloat() / (maxDay - minDay) * w
            fun py(value: Long): Float = padTop + (1f - value.toFloat() / maxValue) * (h - padTop - padBottom)

            listOf(0f, 0.5f, 1f).forEach { f ->
                val y = padTop + (1f - f) * (h - padTop - padBottom)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }

            if (series.plan.size >= 2) {
                val plan = Path()
                series.plan.forEachIndexed { i, p ->
                    if (i == 0) plan.moveTo(px(p.date), py(p.savedMinor)) else plan.lineTo(px(p.date), py(p.savedMinor))
                }
                drawPath(
                    plan,
                    color = planColor,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))),
                )
            }

            val pts = series.actual.map { Offset(px(it.date), py(it.savedMinor)) }
            clipRect(right = w * reveal.value) {
                // Curva suave: cada tramo es una cúbica con tangentes horizontales (no se sale del rango de los datos).
                fun Path.segment(a: Offset, b: Offset) {
                    val mx = (a.x + b.x) / 2f
                    cubicTo(mx, a.y, mx, b.y, b.x, b.y)
                }
                val area = Path().apply {
                    moveTo(pts.first().x, h - padBottom)
                    lineTo(pts.first().x, pts.first().y)
                    for (i in 1 until pts.size) segment(pts[i - 1], pts[i])
                    lineTo(pts.last().x, h - padBottom)
                    close()
                }
                drawPath(area, brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.34f), Color.Transparent), 0f, h))
                // Grosor variable: el trazo engorda hacia el presente.
                for (i in 1 until pts.size) {
                    val t = i.toFloat() / (pts.size - 1)
                    val seg = Path().apply { moveTo(pts[i - 1].x, pts[i - 1].y); segment(pts[i - 1], pts[i]) }
                    drawPath(seg, color = lineColor, style = Stroke(width = (2.2f + 2.2f * t).dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }

            val marker = touchX
            if (marker != null) {
                val sel = actualAt(dayAt(marker))
                val x = marker.coerceIn(0f, w)
                drawLine(lineColor.copy(alpha = 0.5f), Offset(x, padTop), Offset(x, h - padBottom), strokeWidth = 1.5.dp.toPx())
                drawCircle(lineColor, radius = 6.dp.toPx(), center = Offset(x, py(sel.savedMinor)))
                drawCircle(Color.White, radius = 2.5.dp.toPx(), center = Offset(x, py(sel.savedMinor)))
            } else if (reveal.value > 0.98f) {
                val last = pts.last()
                drawCircle(lineColor, radius = 5.dp.toPx(), center = last)
                drawCircle(Color.White, radius = 2.dp.toPx(), center = last)
            }
        }
        touchX?.let { x ->
            val sel = actualAt(dayAt(x))
            val label = sel.date.pretty() + " · " + money(sel.savedMinor, currencyCode)
            val tipWidth = 170.dp
            val maxOffset = with(density) { (widthPx - tipWidth.toPx()).coerceAtLeast(0f) }
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset { IntOffset((x - with(density) { tipWidth.toPx() } / 2f).coerceIn(0f, maxOffset).roundToInt(), 0) }
                    .width(tipWidth)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}
