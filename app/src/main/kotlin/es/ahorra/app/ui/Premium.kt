package es.ahorra.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.ahorra.app.R
import es.ahorra.app.ui.theme.LocalBrand
import es.ahorra.app.ui.theme.OnBrand

/** Curva "enfática": arranca rápido y se asienta con suavidad. La usan todas las transiciones de pantalla. */
val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

/** Contenedor pulsable con respuesta táctil: se encoge un poco al pulsar y vuelve con un muelle. */
@Composable
fun PressableBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(20.dp),
    role: Role = Role.Button,
    pressedScale: Float = 0.95f,
    content: @Composable BoxScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "press",
    )
    Box(
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(modifier)
            .clip(shape)
            .clickable(interactionSource = source, indication = null, enabled = enabled, role = role, onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** Botón principal: píldora con degradado de marca, brillo superior y rebote al pulsar. */
@Composable
fun PremiumButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glyph: Glyph? = null,
) {
    val brand = LocalBrand.current
    val shape = RoundedCornerShape(26.dp)
    val fill = if (enabled) {
        Modifier.background(Brush.linearGradient(listOf(brand.gradientStart, brand.gradientEnd)))
    } else {
        Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
    }
    PressableBox(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .then(if (enabled) Modifier.shadow(10.dp, shape, ambientColor = brand.gradientEnd, spotColor = brand.gradientEnd) else Modifier)
            .clip(shape)
            .then(fill),
    ) {
        if (enabled) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.40f), Color.Transparent), 0f, size.height * 0.6f),
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val content = if (enabled) OnBrand else MaterialTheme.colorScheme.onSurfaceVariant
            if (glyph != null) AppIcon(glyph, size = 20.dp, tint = content, strokeWidth = 2.2f)
            Text(text, style = MaterialTheme.typography.titleMedium, color = content)
        }
    }
}

/** Botón secundario: contorno fino sobre fondo translúcido. */
@Composable
fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, glyph: Glyph? = null) {
    val shape = RoundedCornerShape(26.dp)
    PressableBox(
        onClick = onClick,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .border(BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant), shape),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (glyph != null) AppIcon(glyph, size = 18.dp, tint = MaterialTheme.colorScheme.onSurface)
            Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** Botón circular de cristal (cerrar, volver…) para colocar sobre superficies con degradado. */
@Composable
fun GlassIconButton(glyph: Glyph, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PressableBox(
        onClick = onClick,
        shape = CircleShape,
        modifier = modifier
            .size(44.dp)
            .background(Color.White.copy(alpha = 0.40f), CircleShape)
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)), CircleShape),
    ) {
        AppIcon(glyph, size = 22.dp, tint = OnBrand, description = description)
    }
}

// ---- Pantalla de carga ---------------------------------------------------------------------------------------

/** Pantalla de carga: marca con halo que respira, ondas suaves y el nombre apareciendo despacio. */
@Composable
fun BrandedSplash() {
    val brand = LocalBrand.current
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(900, easing = EmphasizedDecelerate)) }
    val transition = rememberInfiniteTransition(label = "splash")
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "wave",
    )
    val breathe by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe",
    )
    AnimatedBackdrop(brand.gradientStart, brand.gradientEnd, Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(220.dp)
                    .graphicsLayer {
                        alpha = appear.value
                        scaleX = 0.82f + 0.18f * appear.value
                        scaleY = 0.82f + 0.18f * appear.value
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val base = size.minDimension * 0.27f
                    // Tres ondas que nacen del logo y se desvanecen: da sensación de vida sin ser un spinner.
                    for (i in 0 until 3) {
                        val p = (wave + i / 3f) % 1f
                        drawCircle(
                            color = Color.White.copy(alpha = 0.50f * (1f - p)),
                            radius = base + (size.minDimension / 2f - base) * p,
                            center = c,
                            style = Stroke(width = 1.6.dp.toPx()),
                        )
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.55f + 0.2f * breathe), Color.Transparent),
                            c,
                            base * (1.9f + 0.15f * breathe),
                        ),
                        radius = base * 2.1f,
                        center = c,
                    )
                }
                BrandMark(
                    diameter = 104.dp,
                    startColor = Color.White,
                    endColor = brand.gradientStart,
                    modifier = Modifier.graphicsLayer {
                        scaleX = 1f + 0.03f * breathe
                        scaleY = 1f + 0.03f * breathe
                    },
                )
            }
            Text(
                stringResource(R.string.app_name),
                color = OnBrand,
                style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 4.sp),
                modifier = Modifier.graphicsLayer { alpha = appear.value },
            )
            Text(
                stringResource(R.string.splash_tagline),
                color = OnBrand.copy(alpha = 0.75f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .graphicsLayer { alpha = appear.value },
            )
        }
    }
}

// ---- Barra inferior flotante ---------------------------------------------------------------------------------

data class TabSpec(val glyph: Glyph, val labelRes: Int)

/**
 * Barra de pestañas flotante: la pestaña activa se ensancha, muestra su nombre y se rellena con el degradado de
 * marca; el resto solo enseña el icono. El ancho cambia con un muelle, sin saltos.
 */
@Composable
fun FloatingTabBar(tabs: List<TabSpec>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val brand = LocalBrand.current
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .shadow(14.dp, shape, ambientColor = Color.Black.copy(alpha = 0.25f), spotColor = Color.Black.copy(alpha = 0.25f))
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == selected
                val weight by animateFloatAsState(
                    targetValue = if (isSelected) 2.3f else 1f,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                    label = "tabWeight",
                )
                val fillAlpha by animateFloatAsState(if (isSelected) 1f else 0f, tween(260), label = "tabFill")
                val label = stringResource(tab.labelRes)
                PressableBox(
                    onClick = { onSelect(index) },
                    role = Role.Tab,
                    shape = RoundedCornerShape(24.dp),
                    pressedScale = 0.92f,
                    modifier = Modifier
                        .weight(weight)
                        .height(50.dp)
                        .semantics {
                            this.selected = isSelected
                            contentDescription = label
                        },
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = fillAlpha }
                            .background(Brush.linearGradient(listOf(brand.gradientStart, brand.gradientEnd))),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AppIcon(
                            tab.glyph,
                            size = 22.dp,
                            tint = if (isSelected) OnBrand else MaterialTheme.colorScheme.onSurfaceVariant,
                            strokeWidth = if (isSelected) 2.1f else 1.8f,
                        )
                        if (isSelected) {
                            Text(
                                label,
                                color = OnBrand,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                modifier = Modifier.graphicsLayer { alpha = fillAlpha },
                            )
                        }
                    }
                }
            }
        }
    }
}
