package es.ahorra.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.ahorra.app.R
import es.ahorra.app.ui.theme.OnBrand
import es.ahorra.core.Rarity
import es.ahorra.core.Species
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Color de la rareza. Nunca se usa solo: siempre va acompañado del nombre de la rareza. */
fun Rarity.color(): Color = when (this) {
    Rarity.COMMON -> Color(0xFFD8BFA8)
    Rarity.RARE -> Color(0xFF7FB6E8)
    Rarity.EPIC -> Color(0xFFB58BEA)
    Rarity.LEGENDARY -> Color(0xFFF2C14E)
}

/** Movimiento suave de la mascota (respiración y destellos). Sin animar no crea ninguna transición infinita. */
@Composable
private fun rememberPetMotion(animate: Boolean): Pair<Float, Float> {
    if (!animate) return 0f to 0f
    val transition = rememberInfiniteTransition(label = "pet")
    val bob by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )
    val spin by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing)),
        label = "spin",
    )
    return bob to spin
}

/**
 * Mascota sobre un medallón con el aura de su rareza. [stage] es la fase evolutiva (0 cría, 1 joven, 2 adulta);
 * si no está [discovered], se ve como una silueta.
 */
@Composable
fun PetAvatar(
    species: Species,
    size: Dp,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    discovered: Boolean = true,
    stage: Int = 2,
) {
    val aura = species.rarity.color()
    val (bob, spin) = rememberPetMotion(animate && discovered)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(listOf(aura.copy(alpha = if (discovered) 0.85f else 0.35f), aura.copy(alpha = 0.0f)), c, r),
                radius = r,
                center = c,
            )
            // Medallón de cristal con aro del color de la rareza.
            drawCircle(Color.White.copy(alpha = if (discovered) 0.30f else 0.16f), radius = r * 0.66f, center = c)
            drawCircle(
                brush = Brush.sweepGradient(listOf(aura, Color.White.copy(alpha = 0.9f), aura, Color.White.copy(alpha = 0.5f), aura), c),
                radius = r * 0.66f,
                center = c,
                style = Stroke(width = 2.dp.toPx()),
            )
            if (species.rarity == Rarity.LEGENDARY && discovered && animate) {
                rotate(spin, c) {
                    repeat(12) { i ->
                        val a = (i * 30f) * (PI.toFloat() / 180f)
                        drawLine(
                            aura.copy(alpha = 0.55f),
                            Offset(c.x + cos(a) * r * 0.74f, c.y + sin(a) * r * 0.74f),
                            Offset(c.x + cos(a) * r * 0.97f, c.y + sin(a) * r * 0.97f),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
        CreatureImage(
            species = species,
            stage = stage,
            size = size * 0.86f,
            modifier = Modifier.offset(y = (if (animate && discovered) -4f * bob else 0f).dp),
            silhouette = !discovered,
        )
    }
}

/** Etiqueta del elemento de una especie. */
@Composable
fun ElementChip(element: es.ahorra.core.Element, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(element.labelRes()),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun RarityChip(rarity: Rarity, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(CircleShape)
            .background(rarity.color().copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(rarity.labelRes()),
            color = OnBrand,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

// ---- Huevo ---------------------------------------------------------------------------------------------------

private fun eggPath(w: Float, h: Float): Path = Path().apply {
    // Silueta de huevo: más ancha abajo que arriba.
    moveTo(w * 0.5f, 0f)
    cubicTo(w * 0.86f, 0f, w * 1.0f, h * 0.62f, w * 0.5f, h)
    cubicTo(w * 0.0f, h * 0.62f, w * 0.14f, 0f, w * 0.5f, 0f)
    close()
}

/**
 * Huevo con volumen: degradado radial (luz arriba a la izquierda), sombreado en el borde, moteado, brillo especular
 * y, con [crack] > 0, grietas por las que se escapa luz.
 */
private fun DrawScope.drawEggBody(w: Float, h: Float, crack: Float) {
    val path = eggPath(w, h)
    drawPath(
        path,
        Brush.radialGradient(
            listOf(Color(0xFFFFFAF3), Color(0xFFFFE6CF), Color(0xFFF7BE94), Color(0xFFE29A68)),
            center = Offset(w * 0.38f, h * 0.30f),
            radius = h * 0.95f,
        ),
    )
    clipPath(path) {
        // Moteado.
        listOf(
            Triple(0.34f, 0.40f, 0.040f), Triple(0.64f, 0.30f, 0.030f), Triple(0.56f, 0.62f, 0.045f),
            Triple(0.28f, 0.70f, 0.030f), Triple(0.72f, 0.74f, 0.026f), Triple(0.48f, 0.82f, 0.022f),
            Triple(0.42f, 0.22f, 0.020f), Triple(0.76f, 0.50f, 0.024f),
        ).forEach { (x, y, r) -> drawCircle(Color(0xFFD9763E).copy(alpha = 0.40f), r * w, Offset(w * x, h * y)) }
        // Sombra de borde: refuerza la forma y la sensación de volumen.
        drawRect(
            Brush.radialGradient(
                listOf(Color.Transparent, Color(0xFF8A4520).copy(alpha = 0.30f)),
                center = Offset(w * 0.40f, h * 0.38f),
                radius = h * 0.78f,
            ),
        )
        // Luz de rebote inferior.
        drawCircle(
            Brush.radialGradient(listOf(Color.White.copy(alpha = 0.30f), Color.Transparent), Offset(w * 0.5f, h * 1.02f), w * 0.5f),
            radius = w * 0.5f,
            center = Offset(w * 0.5f, h * 1.02f),
        )
    }
    // Brillo especular.
    rotate(-24f, Offset(w * 0.34f, h * 0.24f)) {
        drawOval(
            Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), Color.Transparent), Offset(w * 0.34f, h * 0.24f), w * 0.16f),
            topLeft = Offset(w * 0.22f, h * 0.15f),
            size = Size(w * 0.24f, h * 0.18f),
        )
    }
    drawPath(path, OnBrand.copy(alpha = 0.28f), style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))
    if (crack > 0f) {
        val zig = listOf(0.08f to 0.50f, 0.28f to 0.44f, 0.40f to 0.57f, 0.54f to 0.42f, 0.68f to 0.56f, 0.82f to 0.46f, 0.94f to 0.52f)
        val visible = (zig.size * crack.coerceIn(0f, 1f)).toInt().coerceAtLeast(2)
        val line = Path()
        zig.take(visible).forEachIndexed { i, (x, y) -> if (i == 0) line.moveTo(w * x, h * y) else line.lineTo(w * x, h * y) }
        val k = crack.coerceIn(0f, 1f)
        clipPath(path) {
            // Luz que se cuela: halo ancho, luz cálida y núcleo casi blanco.
            drawPath(line, Color(0xFFFFE3B0).copy(alpha = 0.55f * k), style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(line, Color(0xFFFFC27A).copy(alpha = 0.9f), style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(line, Color(0xFFFFFBEF), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            if (k > 0.6f) {
                val branch = Path().apply {
                    moveTo(w * 0.40f, h * 0.57f); lineTo(w * 0.34f, h * 0.70f); lineTo(w * 0.42f, h * 0.80f)
                    moveTo(w * 0.68f, h * 0.56f); lineTo(w * 0.74f, h * 0.66f); lineTo(w * 0.66f, h * 0.76f)
                }
                drawPath(branch, Color(0xFFFFE3B0).copy(alpha = 0.8f), style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(branch, Color(0xFFFFFBEF), style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}

/** Huevo que se agita (más cuanto mayor es [intensity]), se agrieta, late con un aura y emite chispas en órbita. */
@Composable
fun EggView(intensity: Float, modifier: Modifier = Modifier, width: Dp = 150.dp) {
    val t = rememberInfiniteTransition(label = "egg")
    val phase by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(240, easing = LinearEasing), RepeatMode.Reverse),
        label = "wobble",
    )
    val orbit by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "orbit",
    )
    val angle = (phase * 2f - 1f) * 12f * intensity * intensity
    Canvas(modifier.size(width * 1.7f, width * 1.28f * 1.3f)) {
        val eggW = width.toPx()
        val eggH = eggW * 1.28f
        val cx = size.width / 2f
        val cy = size.height / 2f
        // Aura que crece con la intensidad.
        val auraR = eggW * (0.75f + 0.55f * intensity)
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFFFFE9C8).copy(alpha = 0.35f + 0.55f * intensity), Color.Transparent), Offset(cx, cy), auraR),
            radius = auraR,
            center = Offset(cx, cy),
        )
        // Chispas en órbita (solo cuando hay energía).
        if (intensity > 0.05f) {
            repeat(7) { i ->
                val a = (orbit + i / 7f) * 2f * PI.toFloat()
                val rx = eggW * (0.72f + 0.10f * sin(a * 2f + i))
                val ry = eggH * 0.52f
                val p = Offset(cx + cos(a) * rx, cy + sin(a) * ry)
                drawCircle(Color.White.copy(alpha = 0.9f * intensity), radius = (2f + (i % 3)) * density, center = p)
                drawCircle(Color(0xFFFFD39A).copy(alpha = 0.35f * intensity), radius = (5f + (i % 3) * 2f) * density, center = p)
            }
        }
        // Sombra de contacto.
        drawOval(
            Color(0xFF5A2E12).copy(alpha = 0.22f),
            topLeft = Offset(cx - eggW * 0.42f, cy + eggH / 2f - eggW * 0.05f),
            size = Size(eggW * 0.84f, eggW * 0.16f),
        )
        translate(cx - eggW / 2f, cy - eggH / 2f) {
            rotate(angle, Offset(eggW / 2f, eggH)) {
                drawEggBody(eggW, eggH, crack = if (intensity > 0.30f) (intensity - 0.30f) / 0.70f else 0f)
            }
        }
    }
}

/** El huevo se parte en dos mitades que se separan con un destello y una onda de luz; la mascota aparece con un salto. */
@Composable
fun HatchBurst(species: Species, onShown: () -> Unit, modifier: Modifier = Modifier) {
    val open = remember { Animatable(0f) }
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        open.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
        onShown()
    }
    Box(modifier.size(260.dp, 290.dp), contentAlignment = Alignment.Center) {
        // Onda de luz y rayos: nacen al abrirse el huevo y se desvanecen.
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val o = open.value
            if (o > 0f) {
                val fade = 1f - o
                drawCircle(Color.White.copy(alpha = 0.55f * fade), radius = size.minDimension * (0.15f + 0.45f * o), center = c)
                drawCircle(
                    Color.White.copy(alpha = 0.9f * fade),
                    radius = size.minDimension * (0.20f + 0.34f * o),
                    center = c,
                    style = Stroke(width = (3f + 6f * fade) * density),
                )
                repeat(12) { i ->
                    val a = i * (2f * PI.toFloat() / 12f)
                    val r0 = size.minDimension * (0.18f + 0.25f * o)
                    val r1 = r0 + size.minDimension * 0.16f * fade
                    drawLine(
                        Color.White.copy(alpha = 0.8f * fade),
                        Offset(c.x + cos(a) * r0, c.y + sin(a) * r0),
                        Offset(c.x + cos(a) * r1, c.y + sin(a) * r1),
                        strokeWidth = 3f * density,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        if (pop.value > 0f) {
            Box(Modifier.scale(0.3f + 0.7f * pop.value)) { PetAvatar(species, 190.dp, stage = 0) }
        }
        if (open.value < 1f) {
            val o = open.value
            Canvas(Modifier.size(150.dp, 192.dp)) {
                val split = size.height * 0.52f
                clipRect(bottom = split) {
                    translate(left = -40f * o * density, top = -70f * o * density) {
                        rotate(-28f * o, Offset(size.width / 2f, split)) { drawEggBody(size.width, size.height, 1f) }
                    }
                }
                clipRect(top = split) {
                    translate(left = 36f * o * density, top = 60f * o * density) {
                        rotate(24f * o, Offset(size.width / 2f, split)) { drawEggBody(size.width, size.height, 1f) }
                    }
                }
            }
        }
    }
}
