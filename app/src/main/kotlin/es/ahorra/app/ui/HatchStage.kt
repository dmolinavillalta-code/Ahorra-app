package es.ahorra.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.ahorra.app.R
import es.ahorra.app.ui.theme.Brass
import es.ahorra.app.ui.theme.Champagne
import es.ahorra.app.ui.theme.Ink
import es.ahorra.core.Species
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Escena que acompaña a la pulsación larga: la pantalla se oscurece hasta la tinta, unos rayos finísimos giran despacio,
 * un bisel de 60 marcas se ilumina con el avance (como el de un reloj) y el huevo tiembla cada vez más. Una pista
 * discreta late en la parte inferior mientras dura la pulsación.
 */
@Composable
fun HatchHoldStage(progress: Float) {
    val t = rememberInfiniteTransition(label = "holdStage")
    val time by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing)),
        label = "time",
    )
    val hint by t.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hint",
    )
    val veil = (progress * 3f).coerceIn(0f, 1f)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.46f)
            drawRect(Ink.copy(alpha = 0.94f * veil))
            drawCircle(
                Brush.radialGradient(
                    listOf(Brass.copy(alpha = (0.18f + 0.40f * progress) * veil), Color.Transparent),
                    center,
                    size.maxDimension * (0.35f + 0.35f * progress),
                ),
                radius = size.maxDimension,
                center = center,
            )
            // Rayos finísimos que giran muy despacio.
            val rays = 36
            val len = size.maxDimension
            val rayBrush = Brush.radialGradient(
                listOf(Champagne.copy(alpha = 0.30f * progress), Color.Transparent),
                center,
                len * 0.6f,
            )
            repeat(rays) { i ->
                val a = (i.toFloat() / rays + time) * 2f * PI.toFloat()
                val half = if (i % 3 == 0) 0.020f else 0.010f
                val ray = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(center.x + cos(a - half) * len, center.y + sin(a - half) * len)
                    lineTo(center.x + cos(a + half) * len, center.y + sin(a + half) * len)
                    close()
                }
                drawPath(ray, rayBrush)
            }
            // Motas de luz que suben despacio.
            repeat(18) { i ->
                val seed = (i * 0.6180339f) % 1f
                val rise = (seed + time * (24f + (i % 4) * 6f)) % 1f
                val x = size.width * (0.10f + 0.80f * ((seed * 7.3f) % 1f)) + sin((rise + seed) * 10f) * 8f * density
                val y = size.height * (1.02f - rise * 1.04f)
                drawCircle(Champagne.copy(alpha = 0.75f * progress * (1f - rise)), radius = (1f + (i % 3) * 0.5f) * density, center = Offset(x, y))
            }
            // Bisel: 60 marcas; las recorridas se encienden en champán.
            val ringR = 132.dp.toPx() * (0.94f + 0.06f * progress)
            val ticks = 60
            val lit = (ticks * progress).toInt()
            repeat(ticks) { i ->
                val a = (i.toFloat() / ticks) * 2f * PI.toFloat() - PI.toFloat() / 2f
                val major = i % 5 == 0
                val r0 = ringR
                val r1 = ringR + (if (major) 9.dp.toPx() else 5.dp.toPx())
                val on = i < lit
                drawLine(
                    color = if (on) Champagne else Champagne.copy(alpha = 0.16f),
                    start = Offset(center.x + cos(a) * r0, center.y + sin(a) * r0),
                    end = Offset(center.x + cos(a) * r1, center.y + sin(a) * r1),
                    strokeWidth = (if (major) 1.6.dp else 1.dp).toPx(),
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(Champagne.copy(alpha = 0.10f), radius = ringR - 6.dp.toPx(), center = center, style = Stroke(width = 0.8.dp.toPx()))
        }
        Box(Modifier.scale(0.78f + 0.24f * progress)) { EggView(intensity = progress) }
        Text(
            stringResource(R.string.hatch_keep_holding).uppercase(),
            color = Champagne.copy(alpha = 0.8f * hint * veil),
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 3.sp),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 120.dp),
        )
    }
}

/**
 * Revelado de la mascota sobre fondo de tinta: la eclosión, y después una "ficha" sobria con la rareza como
 * acento (filete y etiqueta), el nombre en serif, el elemento y un único botón para continuar.
 */
@Composable
fun HatchCeremony(
    species: Species,
    petName: String,
    stage: Int,
    onShown: () -> Unit,
    onDone: () -> Unit,
) {
    val accent = species.rarity.color()
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(stage >= 2) {
        if (stage >= 2) reveal.animateTo(1f, tween(900, easing = EmphasizedDecelerate))
    }
    Box(Modifier.fillMaxSize().background(Ink)) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height * 0.34f)
            drawCircle(
                Brush.radialGradient(listOf(accent.copy(alpha = 0.22f), Color.Transparent), c, size.width * 0.9f),
                radius = size.width * 0.9f,
                center = c,
            )
        }
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            HatchBurst(species, onShown = onShown)
            Spacer(Modifier.height(8.dp))
            if (stage >= 2) {
                Column(
                    Modifier.graphicsLayer {
                        alpha = reveal.value
                        translationY = (1f - reveal.value) * 18.dp.toPx()
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HairlineDivider(accent, width = 140.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.hatch_born).uppercase(),
                        color = Champagne.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 3.sp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        petName.ifBlank { species.stageName(0) },
                        color = Champagne,
                        style = MaterialTheme.typography.displaySmall,
                        textAlign = TextAlign.Center,
                    )
                    if (petName.isNotBlank()) {
                        Text(species.stageName(0), color = Champagne.copy(alpha = 0.65f), style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StageChip(stringResource(species.rarity.labelRes()), accent)
                        StageChip(stringResource(species.element.labelRes()), Champagne.copy(alpha = 0.75f))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(R.string.hatch_evolves),
                        color = Champagne.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(24.dp))
                    PremiumButton(text = stringResource(R.string.hatch_go), onClick = onDone)
                }
            }
        }
    }
}

/** Etiqueta de contorno fino para fondos oscuros. */
@Composable
private fun StageChip(text: String, color: Color) {
    Box(
        Modifier
            .clip(CircleShape)
            .border(BorderStroke(0.9.dp, color), CircleShape)
            .padding(horizontal = 14.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelMedium)
    }
}
