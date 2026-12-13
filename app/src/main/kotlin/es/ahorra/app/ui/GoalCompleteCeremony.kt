package es.ahorra.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import es.ahorra.app.R
import es.ahorra.app.ui.theme.Champagne
import es.ahorra.app.ui.theme.Ink
import es.ahorra.app.ui.theme.InkRaised
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Pantalla de cierre de un objetivo conseguido. Pantalla completa sobre tinta, con un
 * anillo que se traza una sola vez alrededor del trofeo
 * y el resumen real del objetivo (nombre y cantidad ahorrada). Una sola entrada animada y después queda quieta.
 */
@Composable
fun GoalCompleteCeremony(
    goalName: String,
    savedText: String,
    onDismiss: () -> Unit,
) {
    val completed = true
    val accent = Champagne
    val ring = remember { Animatable(0f) }
    val pop = remember { Animatable(0.55f) }
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        coroutineScope {
            launch { ring.animateTo(1f, tween(1300, easing = EmphasizedDecelerate)) }
            launch { pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)) }
            launch {
                kotlinx.coroutines.delay(650)
                reveal.animateTo(1f, tween(800, easing = EmphasizedDecelerate))
            }
        }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize().background(Ink)) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height * 0.30f)
                drawCircle(
                    Brush.radialGradient(listOf(accent.copy(alpha = 0.26f * ring.value), Color.Transparent), c, size.width),
                    radius = size.width,
                    center = c,
                )
            }
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(Modifier.size(250.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = 2.dp.toPx()
                        val inset = stroke * 2f
                        val d = size.minDimension - inset * 2f
                        drawCircle(Champagne.copy(alpha = 0.10f), radius = d / 2f, style = Stroke(stroke))
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = 360f * ring.value,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(d, d),
                            style = Stroke(stroke * 1.4f, cap = StrokeCap.Round),
                        )
                        // Doce marcas finas que aparecen con el anillo.
                        val c = Offset(size.width / 2f, size.height / 2f)
                        for (i in 0 until 12) {
                            val a = Math.toRadians(i * 30.0 - 90.0)
                            val r0 = d / 2f + stroke * 3f
                            val r1 = r0 + stroke * (if (i % 3 == 0) 5f else 2.5f)
                            drawLine(
                                Champagne.copy(alpha = 0.55f * ring.value),
                                Offset(c.x + (r0 * Math.cos(a)).toFloat(), c.y + (r0 * Math.sin(a)).toFloat()),
                                Offset(c.x + (r1 * Math.cos(a)).toFloat(), c.y + (r1 * Math.sin(a)).toFloat()),
                                strokeWidth = stroke * 0.6f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                    Box(Modifier.scale(pop.value)) { TrophyImage("goal_done", true, Modifier.size(176.dp)) }
                }
                Spacer(Modifier.height(22.dp))
                Column(
                    Modifier.graphicsLayer {
                        alpha = reveal.value
                        translationY = (1f - reveal.value) * 20.dp.toPx()
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        stringResource(R.string.final_kicker).uppercase(),
                        color = accent,
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 3.sp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Spacer(Modifier.height(22.dp))
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(InkRaised)
                            .border(BorderStroke(0.8.dp, Champagne.copy(alpha = 0.22f)), RoundedCornerShape(20.dp))
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            stringResource(if (completed) R.string.final_goal_done else R.string.final_goal_progress).uppercase(),
                            color = Champagne.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            goalName,
                            color = Champagne,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(10.dp))
                        HairlineDivider(accent, width = 96.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            stringResource(R.string.final_saved, savedText),
                            color = Champagne.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.height(28.dp))
                    PremiumButton(text = stringResource(R.string.final_continue), onClick = onDismiss)
                }
            }
        }
    }
}
