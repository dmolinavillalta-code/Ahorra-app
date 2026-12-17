package es.ahorra.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import es.ahorra.app.R
import es.ahorra.core.AppState
import es.ahorra.core.Evolution
import es.ahorra.core.EvolutionCalc
import es.ahorra.core.EvolutionRange
import java.time.LocalDate

private fun rangeLabel(r: EvolutionRange): Int = when (r) {
    EvolutionRange.WEEK -> R.string.evo_week
    EvolutionRange.MONTH -> R.string.evo_month
    EvolutionRange.SIX_MONTHS -> R.string.evo_6m
    EvolutionRange.YEAR -> R.string.evo_year
    EvolutionRange.ALL -> R.string.evo_all
}

/**
 * Evolución del ahorro REGISTRADO (importes anotados por la persona). Cinco periodos, tocar o arrastrar para consultar
 * cada tramo. Sin datos no dibuja nada inventado: invita a registrar la primera aportación.
 */
@Composable
fun EvolutionCard(data: AppState, currencies: List<String>, modifier: Modifier = Modifier) {
    val today = remember { LocalDate.now() }
    var range by rememberSaveable { mutableStateOf(EvolutionRange.MONTH.name) }
    var chosen by rememberSaveable { mutableStateOf("") }
    val currency = if (chosen in currencies) chosen else currencies.firstOrNull() ?: return
    val r = EvolutionRange.valueOf(range)
    val evo = remember(data.contributions, data.goals, currency, r) { EvolutionCalc.build(data, currency, r, today) }
    var selected by remember(currency, r) { mutableStateOf<Int?>(null) }

    GlassCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.evo_title), style = MaterialTheme.typography.titleMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EvolutionRange.entries.forEach { e ->
                    FilterChip(selected = e == r, onClick = { range = e.name }, label = { Text(stringResource(rangeLabel(e))) })
                }
            }
            if (currencies.size > 1) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    currencies.forEach { c -> FilterChip(selected = c == currency, onClick = { chosen = c }, label = { Text(c) }) }
                }
            }
            if (!evo.hasData) {
                Text(stringResource(R.string.evo_empty_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.evo_empty_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                EvolutionHeader(evo, selected)
                EvolutionChart(evo, selected, onSelect = { selected = it })
                Text(stringResource(R.string.evo_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EvolutionHeader(evo: Evolution, selected: Int?) {
    val p = selected?.let { evo.points.getOrNull(it) }
    if (p != null) {
        Text(money(p.cumulativeMinor, evo.currencyCode), style = MaterialTheme.typography.headlineSmall)
        val span = if (p.start == p.end) p.end.pretty() else p.start.pretty() + " – " + p.end.pretty()
        Text(span, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.evo_in_period, money(p.contributedMinor, evo.currencyCode)), style = MaterialTheme.typography.bodyMedium)
    } else {
        Text(money(evo.totalMinor, evo.currencyCode), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.evo_in_range, money(evo.periodMinor, evo.currencyCode)), style = MaterialTheme.typography.bodyMedium)
        evo.previousPeriodMinor?.let { prev ->
            val diff = evo.periodMinor - prev
            Text(
                when {
                    prev == 0L && evo.periodMinor == 0L -> stringResource(R.string.evo_no_change)
                    diff > 0 -> stringResource(R.string.evo_vs_up, money(diff, evo.currencyCode))
                    diff < 0 -> stringResource(R.string.evo_vs_down, money(-diff, evo.currencyCode))
                    else -> stringResource(R.string.evo_vs_same)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EvolutionChart(evo: Evolution, selected: Int?, onSelect: (Int?) -> Unit) {
    // Contraste: el latón claro sobre fondo claro da 2,1:1; el primario del tema da ≥ 5:1 (claro) y 8:1 (oscuro).
    val line = MaterialTheme.colorScheme.primary
    val area = Brush.verticalGradient(listOf(line.copy(alpha = 0.28f), Color.Transparent))
    val grid = MaterialTheme.colorScheme.outlineVariant
    val view = LocalView.current
    val reveal = remember(evo.range, evo.currencyCode) { Animatable(if (Feedback.reducedMotion) 1f else 0f) }
    LaunchedEffect(evo.range, evo.currencyCode) { if (!Feedback.reducedMotion) reveal.animateTo(1f, tween(520)) }
    val n = evo.points.size
    val desc = stringResource(R.string.evo_chart_desc, money(evo.totalMinor, evo.currencyCode), money(evo.periodMinor, evo.currencyCode))
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(150.dp)
            .semantics { contentDescription = desc }
            .pointerInput(n) {
                fun idx(x: Float) = if (n <= 1) 0 else Math.round((x / size.width) * (n - 1)).coerceIn(0, n - 1)
                detectTapGestures(onTap = { onSelect(idx(it.x).takeIf { i -> i != selected }); Feedback.tick(view) })
            }
            .pointerInput(n) {
                var last = -1
                detectDragGestures(
                    onDragStart = { last = -1 },
                    onDragEnd = { },
                    onDragCancel = { },
                ) { change, _ ->
                    change.consume()
                    val i = if (n <= 1) 0 else Math.round((change.position.x / size.width) * (n - 1)).coerceIn(0, n - 1)
                    if (i != last) { last = i; onSelect(i); Feedback.tick(view) }
                }
            },
    ) {
        val maxV = evo.points.maxOf { it.cumulativeMinor }.coerceAtLeast(1L).toFloat()
        val minV = evo.points.minOf { it.cumulativeMinor }.toFloat().coerceAtMost(maxV - 1f)
        val pad = 8f
        fun x(i: Int) = if (n <= 1) size.width / 2 else size.width * i / (n - 1)
        fun y(v: Long) = size.height - pad - (size.height - 2 * pad) * ((v - minV) / (maxV - minV).coerceAtLeast(1f))
        for (g in 0..2) drawLine(grid, Offset(0f, size.height * g / 2f), Offset(size.width, size.height * g / 2f), 1f)
        val path = Path()
        evo.points.forEachIndexed { i, p -> if (i == 0) path.moveTo(x(i), y(p.cumulativeMinor)) else path.lineTo(x(i), y(p.cumulativeMinor)) }
        clipRect(right = size.width * reveal.value) {
            if (n > 1) {
                val fill = Path().apply { addPath(path); lineTo(x(n - 1), size.height); lineTo(x(0), size.height); close() }
                drawPath(fill, area)
                drawPath(path, line, style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            // Barras finas con lo aportado en cada tramo (ayuda a ver las aportaciones, no solo la tendencia).
            val maxC = evo.points.maxOf { it.contributedMinor }.coerceAtLeast(1L).toFloat()
            evo.points.forEachIndexed { i, p ->
                if (p.contributedMinor > 0) {
                    val h = (size.height * 0.28f) * (p.contributedMinor / maxC)
                    drawLine(line.copy(alpha = 0.45f), Offset(x(i), size.height), Offset(x(i), size.height - h), strokeWidth = 4f, cap = StrokeCap.Round)
                }
            }
        }
        val sel = selected ?: (n - 1)
        val c = Offset(x(sel), y(evo.points[sel].cumulativeMinor))
        if (selected != null) drawLine(line.copy(alpha = 0.5f), Offset(c.x, 0f), Offset(c.x, size.height), 1.5f)
        drawCircle(line, 7f, c)
        drawCircle(Color.White.copy(alpha = 0.9f), 3f, c)
    }
}
