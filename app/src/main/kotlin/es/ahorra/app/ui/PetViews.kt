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
import androidx.compose.ui.graphics.graphicsLayer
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

private val EggIvory = Color(0xFFFFFCF4)
private val EggGold = Color(0xFFD9B66B)
private val EggGoldDeep = Color(0xFF168568)

private fun eggPath(w: Float, h: Float): Path = Path().apply {
    // Silueta de huevo: más ancha abajo que arriba.
    moveTo(w * 0.5f, 0f)
    cubicTo(w * 0.86f, 0f, w * 1.0f, h * 0.62f, w * 0.5f, h)
    cubicTo(w * 0.0f, h * 0.62f, w * 0.14f, 0f, w * 0.5f, h * 0.0f)
    close()
}

/**
 * Huevo de porcelana marfil con dos bandas y un meridiano finos en oro, como una pieza de orfebrería. Con
 * [crack] > 0 aparecen grietas finas por las que se escapa luz dorada.
 */
private fun DrawScope.drawEggBody(w: Float, h: Float, crack: Float) {
    val path = eggPath(w, h)
    drawPath(
        path,
        Brush.radialGradient(
            listOf(EggIvory, Color(0xFFF3EAD2), Color(0xFFDCCDA8), Color(0xFFB9A676)),
            center = Offset(w * 0.38f, h * 0.30f),
            radius = h * 0.95f,
        ),
    )
    val hair = (w * 0.008f).coerceAtLeast(1f)
    clipPath(path) {
        // Bandas y meridiano dorados.
        fun band(y: Float, bow: Float) {
            val b = Path().apply {
                moveTo(0f, h * y)
                quadraticTo(w * 0.5f, h * (y + bow), w, h * y)
            }
            drawPath(b, EggGold, style = Stroke(width = hair * 3.4f))
            drawPath(b, EggGoldDeep.copy(alpha = 0.7f), style = Stroke(width = hair * 0.9f))
        }
        band(0.34f, 0.07f)
        band(0.66f, 0.09f)
        val meridian = Path().apply {
            moveTo(w * 0.5f, 0f)
            cubicTo(w * 0.62f, h * 0.35f, w * 0.62f, h * 0.65f, w * 0.5f, h)
        }
        drawPath(meridian, EggGold.copy(alpha = 0.85f), style = Stroke(width = hair * 1.4f))
        // Rombo central entre las bandas.
        val cx = w * 0.57f
        val cy = h * 0.52f
        val d = w * 0.045f
        val diamond = Path().apply { moveTo(cx, cy - d * 1.3f); lineTo(cx + d, cy); lineTo(cx, cy + d * 1.3f); lineTo(cx - d, cy); close() }
        drawPath(diamond, EggGoldDeep)
        // Sombra de borde: refuerza el volumen.
        drawRect(
            Brush.radialGradient(
                listOf(Color.Transparent, Color(0xFF5E4A1E).copy(alpha = 0.30f)),
                center = Offset(w * 0.40f, h * 0.38f),
                radius = h * 0.78f,
            ),
        )
        // Luz de rebote inferior.
        drawCircle(
            Brush.radialGradient(listOf(Color.White.copy(alpha = 0.26f), Color.Transparent), Offset(w * 0.5f, h * 1.02f), w * 0.5f),
            radius = w * 0.5f,
            center = Offset(w * 0.5f, h * 1.02f),
        )
    }
    // Brillo especular, estrecho: la porcelana brilla en una franja, no en una mancha.
    rotate(-24f, Offset(w * 0.34f, h * 0.24f)) {
        drawOval(
            Brush.radialGradient(listOf(Color.White.copy(alpha = 0.80f), Color.Transparent), Offset(w * 0.34f, h * 0.24f), w * 0.14f),
            topLeft = Offset(w * 0.23f, h * 0.15f),
            size = Size(w * 0.22f, h * 0.15f),
        )
    }
    drawPath(path, EggGoldDeep.copy(alpha = 0.55f), style = Stroke(width = hair * 1.2f, join = StrokeJoin.Round))
    if (crack > 0f) {
        val zig = listOf(0.08f to 0.50f, 0.28f to 0.44f, 0.40f to 0.57f, 0.54f to 0.42f, 0.68f to 0.56f, 0.82f to 0.46f, 0.94f to 0.52f)
        val visible = (zig.size * crack.coerceIn(0f, 1f)).toInt().coerceAtLeast(2)
        val line = Path()
        zig.take(visible).forEachIndexed { i, (x, y) -> if (i == 0) line.moveTo(w * x, h * y) else line.lineTo(w * x, h * y) }
        val k = crack.coerceIn(0f, 1f)
        clipPath(path) {
            // Luz que se cuela: halo suave y núcleo fino casi blanco.
            drawPath(line, Color(0xFFBFE6D6).copy(alpha = 0.50f * k), style = Stroke(width = hair * 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(line, Color(0xFF6FD1B0).copy(alpha = 0.95f), style = Stroke(width = hair * 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(line, Color(0xFFFFFBEF), style = Stroke(width = hair * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            if (k > 0.6f) {
                val branch = Path().apply {
                    moveTo(w * 0.40f, h * 0.57f); lineTo(w * 0.34f, h * 0.70f); lineTo(w * 0.42f, h * 0.80f)
                    moveTo(w * 0.68f, h * 0.56f); lineTo(w * 0.74f, h * 0.66f); lineTo(w * 0.66f, h * 0.76f)
                }
                drawPath(branch, Color(0xFF6FD1B0).copy(alpha = 0.8f), style = Stroke(width = hair * 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(branch, Color(0xFFFFFBEF), style = Stroke(width = hair * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}

/** Huevo que tiembla (más cuanto mayor es [intensity]), se agrieta, late con un halo y emite motas de luz en órbita. */
@Composable
fun EggView(intensity: Float, modifier: Modifier = Modifier, width: Dp = 150.dp) {
    val t = rememberInfiniteTransition(label = "egg")
    val phase by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(210, easing = LinearEasing), RepeatMode.Reverse),
        label = "wobble",
    )
    val orbit by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing)),
        label = "orbit",
    )
    val pulse by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    val angle = (phase * 2f - 1f) * 9f * intensity * intensity
    Canvas(modifier.size(width * 1.7f, width * 1.28f * 1.3f)) {
        val eggW = width.toPx()
        val eggH = eggW * 1.28f
        val cx = size.width / 2f
        val cy = size.height / 2f
        // Halo champán que crece con la intensidad y late.
        val auraR = eggW * (0.75f + 0.55f * intensity + 0.04f * pulse)
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFFBFE6D6).copy(alpha = 0.18f + 0.50f * intensity), Color.Transparent), Offset(cx, cy), auraR),
            radius = auraR,
            center = Offset(cx, cy),
        )
        // Motas de luz en órbita, pocas y pequeñas.
        if (intensity > 0.05f) {
            repeat(6) { i ->
                val a = (orbit + i / 6f) * 2f * PI.toFloat()
                val rx = eggW * (0.74f + 0.08f * sin(a * 2f + i))
                val ry = eggH * 0.52f
                val p = Offset(cx + cos(a) * rx, cy + sin(a) * ry)
                drawCircle(Color(0xFFFFFBEF).copy(alpha = 0.9f * intensity), radius = (1.2f + (i % 2) * 0.6f) * density, center = p)
                drawCircle(Color(0xFF6FD1B0).copy(alpha = 0.22f * intensity), radius = 4.5f * density, center = p)
            }
        }
        // Sombra de contacto.
        drawOval(
            Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(cx - eggW * 0.42f, cy + eggH / 2f - eggW * 0.05f),
            size = Size(eggW * 0.84f, eggW * 0.14f),
        )
        translate(cx - eggW / 2f, cy - eggH / 2f) {
            rotate(angle, Offset(eggW / 2f, eggH)) {
                drawEggBody(eggW, eggH, crack = if (intensity > 0.30f) (intensity - 0.30f) / 0.70f else 0f)
            }
        }
    }
}

/**
 * El huevo se abre en dos mitades con un destello breve, un anillo de luz finísimo y rayos delgados; la mascota
 * aparece con un asentamiento suave (sin rebotes de dibujo animado).
 */
@Composable
fun HatchBurst(species: Species, onShown: () -> Unit, modifier: Modifier = Modifier) {
    val open = remember { Animatable(0f) }
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        open.animateTo(1f, tween(900, easing = EmphasizedDecelerate))
        pop.animateTo(1f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessVeryLow))
        onShown()
    }
    val accent = species.rarity.color()
    Box(modifier.size(300.dp, 320.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val o = open.value
            if (o > 0f) {
                val fade = (1f - o).coerceIn(0f, 1f)
                // Destello: muy breve, al principio de la apertura.
                val flash = (1f - (o / 0.25f)).coerceIn(0f, 1f)
                drawCircle(Color(0xFFFFFBEF).copy(alpha = 0.85f * flash), radius = size.minDimension * 0.55f, center = c)
                // Dos anillos de luz de un píxel y medio.
                for (i in 0 until 2) {
                    val k = (o - i * 0.12f).coerceIn(0f, 1f)
                    drawCircle(
                        Color(0xFFBFE6D6).copy(alpha = 0.7f * (1f - k)),
                        radius = size.minDimension * (0.12f + 0.52f * k),
                        center = c,
                        style = Stroke(width = 1.4f * density),
                    )
                }
                // Rayos delgados que se alargan y se apagan.
                val rays = 28
                val rayBrush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.55f * fade), Color.Transparent),
                    c,
                    size.minDimension * 0.62f,
                )
                repeat(rays) { i ->
                    val a = i * (2f * PI.toFloat() / rays) + o * 0.35f
                    val half = if (i % 2 == 0) 0.016f else 0.009f
                    val len = size.minDimension * (0.20f + 0.42f * o) * (if (i % 2 == 0) 1f else 0.7f)
                    val ray = Path().apply {
                        moveTo(c.x, c.y)
                        lineTo(c.x + cos(a - half) * len, c.y + sin(a - half) * len)
                        lineTo(c.x + cos(a + half) * len, c.y + sin(a + half) * len)
                        close()
                    }
                    drawPath(ray, rayBrush)
                }
            }
        }
        if (pop.value > 0f) {
            Box(
                Modifier
                    .scale(0.65f + 0.35f * pop.value)
                    .graphicsLayer { alpha = pop.value.coerceIn(0f, 1f) },
            ) { PetAvatar(species, 200.dp, stage = 0) }
        }
        if (open.value < 1f) {
            val o = open.value
            Canvas(
                Modifier
                    .size(150.dp, 192.dp)
                    .graphicsLayer { alpha = (1f - ((o - 0.6f) / 0.4f)).coerceIn(0f, 1f) },
            ) {
                val split = size.height * 0.52f
                clipRect(bottom = split) {
                    translate(left = -26f * o * density, top = -46f * o * density) {
                        rotate(-16f * o, Offset(size.width / 2f, split)) { drawEggBody(size.width, size.height, 1f) }
                    }
                }
                clipRect(top = split) {
                    translate(left = 22f * o * density, top = 40f * o * density) {
                        rotate(13f * o, Offset(size.width / 2f, split)) { drawEggBody(size.width, size.height, 1f) }
                    }
                }
            }
        }
    }
}
