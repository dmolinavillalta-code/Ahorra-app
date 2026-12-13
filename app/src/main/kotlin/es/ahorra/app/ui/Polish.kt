package es.ahorra.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import es.ahorra.app.ui.theme.LocalBrand
import es.ahorra.app.ui.theme.OnBrand
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/** Muelle estándar de GOMV para tarjetas, modales y botones: elástico sin rebotes excesivos. */
fun <T> gomvSpring() = spring<T>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)

/**
 * Tarjeta de cristal: superficie profunda, filete de 1 dp con degradado de luz (reflejo superior) y compresión
 * táctil (0,96) con muelle al mantener pulsada. Si [onClick] es null no es interactiva.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, gomvSpring(), label = "cardPress")
    val outline = MaterialTheme.colorScheme.outlineVariant
    val rim = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f), outline, outline.copy(alpha = 0.45f)))
    Column(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .drawBehind {
                drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.07f), Color.Transparent), 0f, size.height * 0.55f))
            }
            .border(1.dp, rim, shape)
            .then(if (onClick != null) Modifier.clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick) else Modifier),
        content = content,
    )
}

/** Resplandor ambiental suave detrás de un elemento (balance, anillo de progreso). */
fun Modifier.ambientGlow(color: Color, alpha: Float, radiusScale: Float = 0.75f, center: Offset? = null): Modifier = drawBehind {
    if (alpha <= 0f) return@drawBehind
    val c = center ?: Offset(size.width / 2f, size.height / 2f)
    drawCircle(
        Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), c, size.minDimension * radiusScale),
        radius = size.minDimension * radiusScale,
        center = c,
    )
}

/** Barrido de brillo, una sola vez, al aparecer (hitos completados). Sin movimiento reducido no hace nada. */
@Composable
fun Modifier.shimmerOnce(enabled: Boolean): Modifier {
    if (!enabled || Feedback.reducedMotion) return this
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(250); sweep.animateTo(1f, tween(1100)) }
    return this.drawWithContent {
        drawContent()
        val p = sweep.value
        if (p in 0.01f..0.99f) {
            val x = -size.width * 0.4f + p * size.width * 1.8f
            drawRect(Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent), Offset(x, 0f), Offset(x + size.width * 0.4f, size.height)))
        }
    }
}

/** Entrada escalonada: cada elemento sube y aparece con un pequeño retraso, solo la primera vez que se ve. */
@Composable
fun Modifier.staggerIn(index: Int, stepMillis: Int = 45): Modifier {
    var seen by rememberSaveable { mutableStateOf(false) }
    val a = remember { Animatable(if (seen || Feedback.reducedMotion) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!seen && !Feedback.reducedMotion) {
            delay(index.coerceIn(0, 8) * stepMillis.toLong())
            a.animateTo(1f, gomvSpring())
        }
        seen = true
    }
    return this.graphicsLayer {
        alpha = a.value.coerceIn(0f, 1f)
        translationY = (1f - a.value) * 36.dp.toPx()
    }
}

/** Chip de estado ("Al día", "Aportación pendiente"). */
@Composable
fun StatusChip(text: String, positive: Boolean, modifier: Modifier = Modifier) {
    val color = if (positive) LocalBrand.current.accentText else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .border(0.8.dp, color.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

/**
 * Importe con efecto odómetro: cada dígito rueda en vertical al cambiar el saldo. Cifras tabulares para que nada se
 * desplace en horizontal. Con movimiento reducido se muestra el texto sin animar.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimatedRollingAmount(
    minor: Long,
    currencyCode: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) {
    val txt = money(minor, currencyCode)
    val tabular = style.copy(fontFeatureSettings = "tnum")
    if (Feedback.reducedMotion) {
        Text(txt, style = tabular, color = color, modifier = modifier)
        return
    }
    var last by remember { mutableLongStateOf(minor) }
    val dir = if (minor >= last) 1 else -1
    SideEffect { last = minor }
    Row(modifier.clipToBounds().clearAndSetSemantics { text = AnnotatedString(txt) }) {
        txt.forEachIndexed { i, ch ->
            key(txt.length - i) { // identidad por posición desde la derecha: las unidades siguen siendo "las unidades"
                AnimatedContent(
                    targetState = ch,
                    transitionSpec = {
                        (slideInVertically(gomvSpring()) { dir * it } + fadeIn(tween(160))) togetherWith
                            (slideOutVertically(gomvSpring()) { -dir * it } + fadeOut(tween(120))) using SizeTransform(clip = false)
                    },
                    label = "digit",
                ) { c -> Text(c.toString(), style = tabular, color = color, maxLines = 1) }
            }
        }
    }
}

/**
 * Inclinación 3D reactiva al dedo con reflejo especular que sigue el toque. Solo para piezas grandes (vitrina,
 * detalle de trofeo). Con movimiento reducido no se aplica.
 */
@Composable
fun Modifier.tiltCard(maxDegrees: Float = 14f): Modifier {
    if (Feedback.reducedMotion) return this
    val rx = remember { Animatable(0f) }
    val ry = remember { Animatable(0f) }
    val hx = remember { Animatable(0.35f) }
    val hy = remember { Animatable(0.25f) }
    val shine = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    fun release() {
        scope.launch { rx.animateTo(0f, gomvSpring()) }
        scope.launch { ry.animateTo(0f, gomvSpring()) }
        scope.launch { shine.animateTo(0f, tween(300)) }
    }
    return this
        .pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { scope.launch { shine.snapTo(1f) } },
                onDragEnd = { release() },
                onDragCancel = { release() },
            ) { change, _ ->
                val nx = (change.position.x / size.width).coerceIn(0f, 1f)
                val ny = (change.position.y / size.height).coerceIn(0f, 1f)
                scope.launch {
                    ry.snapTo((nx - 0.5f) * 2f * maxDegrees)
                    rx.snapTo(-(ny - 0.5f) * 2f * maxDegrees)
                    hx.snapTo(nx)
                    hy.snapTo(ny)
                }
            }
        }
        .graphicsLayer {
            rotationX = rx.value
            rotationY = ry.value
            cameraDistance = 14f * density
            compositingStrategy = CompositingStrategy.Offscreen
        }
        .drawWithContent {
            drawContent()
            val s = shine.value
            if (s > 0.01f) {
                drawRect(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.55f * s), Color.Transparent),
                        Offset(hx.value * size.width, hy.value * size.height),
                        size.minDimension * 0.65f,
                    ),
                    blendMode = BlendMode.SrcAtop, // el reflejo solo cae sobre el metal, no sobre el fondo transparente
                )
            }
        }
}

/**
 * Confirmar deslizando: la píldora avanza con resistencia progresiva, da un tick háptico/sonoro cada cuarto de
 * recorrido, se bloquea al llegar al final y confirma. El botón normal sigue disponible (accesibilidad: TalkBack
 * puede activar este control con un toque doble).
 */
@Composable
fun SwipeToConfirm(label: String, onConfirm: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val brand = LocalBrand.current
    var pos by remember { mutableFloatStateOf(0f) }
    var done by remember { mutableStateOf(false) }
    var lastStep by remember { mutableIntStateOf(0) }
    val shape = RoundedCornerShape(28.dp)
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .semantics(mergeDescendants = true) {
                contentDescription = label
                role = Role.Button
                if (enabled) onClick(label) { if (!done) { done = true; onConfirm() }; true }
            },
    ) {
        val thumb = 48.dp
        val trackPx = with(density) { (maxWidth - thumb - 8.dp).toPx() }.coerceAtLeast(1f)
        val fraction = (pos / trackPx).coerceIn(0f, 1f)
        Box(
            Modifier
                .fillMaxHeight()
                .width(with(density) { pos.toDp() } + thumb + 8.dp)
                .background(Brush.horizontalGradient(listOf(brand.gradientStart, brand.gradientEnd))),
        )
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Center).alpha(1f - fraction),
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset(pos.roundToInt() + 4.dp.roundToPx(), 0) }
                .size(thumb)
                .clip(CircleShape)
                .background(Color.White)
                .draggable(
                    orientation = Orientation.Horizontal,
                    enabled = enabled && !done,
                    state = rememberDraggableState { delta ->
                        val resist = 1f - 0.45f * (pos / trackPx).coerceIn(0f, 1f) // cada vez cuesta un poco más
                        pos = (pos + delta * resist).coerceIn(0f, trackPx)
                        val step = ((pos / trackPx) * 4f).toInt()
                        if (step > lastStep && step < 4) Feedback.drag(view)
                        lastStep = step
                    },
                    onDragStopped = {
                        if (pos >= trackPx * 0.92f && !done) {
                            done = true
                            pos = trackPx
                            Feedback.threshold(view)
                            onConfirm()
                            scope.launch {
                                delay(700) // si la pantalla sigue (p. ej. error de validación), el control vuelve
                                animate(pos, 0f, animationSpec = gomvSpring()) { v, _ -> pos = v }
                                done = false
                                lastStep = 0
                            }
                        } else {
                            scope.launch { animate(pos, 0f, animationSpec = gomvSpring()) { v, _ -> pos = v }; lastStep = 0 }
                        }
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(Glyph.Plus, size = 22.dp, tint = brand.gradientEnd)
        }
    }
}

/**
 * Aportación rápida deslizando una tarjeta a la derecha: según la distancia se elige +[steps] (con tick háptico al
 * cambiar de escalón); al soltar se llama a [onCommit]. Debajo se ve el importe elegido antes de soltar.
 */
@Composable
fun QuickAddSwipe(
    steps: List<Long>,
    currencyCode: String,
    enabled: Boolean,
    onCommit: (Long) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (!enabled || steps.isEmpty()) {
        Box(modifier) { content() }
        return
    }
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val deadPx = with(density) { 36.dp.toPx() }
    val stepPx = with(density) { 56.dp.toPx() }
    val maxPx = deadPx + stepPx * steps.size
    var pos by remember { mutableFloatStateOf(0f) }
    var level by remember { mutableIntStateOf(-1) }
    Box(modifier) {
        if (pos > 2f) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(22.dp))
                    .background(LocalBrand.current.accentText.copy(alpha = 0.16f)),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    if (level >= 0) "+ " + money(steps[level], currencyCode) else "",
                    style = MaterialTheme.typography.titleLarge,
                    color = LocalBrand.current.accentText,
                    modifier = Modifier.padding(start = 20.dp),
                )
            }
        }
        Box(
            Modifier
                .offset { IntOffset(pos.roundToInt(), 0) }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        val resist = 1f - 0.5f * (pos / maxPx).coerceIn(0f, 1f)
                        pos = (pos + delta * resist).coerceIn(0f, maxPx)
                        val newLevel = if (pos < deadPx) -1 else ((pos - deadPx) / stepPx).toInt().coerceAtMost(steps.lastIndex)
                        if (newLevel != level) {
                            if (newLevel >= 0) Feedback.threshold(view) else Feedback.tick(view)
                            level = newLevel
                        }
                    },
                    onDragStopped = {
                        val chosen = level
                        scope.launch { animate(pos, 0f, animationSpec = gomvSpring()) { v, _ -> pos = v }; level = -1 }
                        if (chosen >= 0) { Feedback.celebrate(view); onCommit(steps[chosen]) }
                    },
                ),
        ) { content() }
    }
}
