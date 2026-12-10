package es.ahorra.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import es.ahorra.app.R
import es.ahorra.app.ui.theme.TabularNumbers
import es.ahorra.core.AppState
import es.ahorra.core.GoalStatus
import es.ahorra.core.Insights
import es.ahorra.core.Trend
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

/**
 * Pestaña "Análisis". Todo sale de lo que la persona registró: no hay estimaciones presentadas como hechos y cada
 * moneda se muestra por separado, sin conversión.
 */
@Composable
fun InsightsScreen(data: AppState) {
    val today = remember { LocalDate.now() }
    val currencies = remember(data) { Insights.currencies(data) }
    var selected by rememberSaveable { mutableStateOf("") }
    val currency = if (selected in currencies) selected else currencies.firstOrNull().orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Text(stringResource(R.string.insights_title), style = MaterialTheme.typography.headlineMedium) }
        if (currency.isEmpty() || data.contributions.isEmpty()) {
            item { Text(stringResource(R.string.insights_empty), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            return@LazyColumn
        }
        if (currencies.size > 1) {
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    currencies.forEach { c ->
                        FilterChip(selected = c == currency, onClick = { selected = c }, label = { Text(c) })
                    }
                }
            }
        }
        val monthly = Insights.monthly(data, currency, YearMonth.from(today), 6)
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.insights_monthly), style = MaterialTheme.typography.titleMedium)
                    MonthlyBars(monthly.map { it.contributedMinor }, monthly.map { it.plannedMinor })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        monthly.forEach {
                            Text(
                                it.month.month.getDisplayName(TextStyle.SHORT, androidx.compose.ui.text.intl.Locale.current.platformLocale),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        stringResource(trendRes(Insights.trend(Insights.monthly(data, currency, YearMonth.from(today), 6)))),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        val yearly = Insights.yearly(data, currency)
        if (yearly.isNotEmpty()) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.insights_yearly), style = MaterialTheme.typography.titleMedium)
                        yearly.forEach { y ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(y.year.toString())
                                Text(money(y.contributedMinor, currency), style = TabularNumbers)
                            }
                        }
                    }
                }
            }
        }
        val goals = data.goals.filter { it.currencyCode == currency && it.status == GoalStatus.ACTIVE && !it.archived }
        if (goals.isNotEmpty()) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(stringResource(R.string.insights_plan_vs_actual), style = MaterialTheme.typography.titleMedium)
                        goals.forEach { g ->
                            val p = Insights.planVsActual(data, g, today)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(g.name, style = MaterialTheme.typography.titleSmall)
                                Text(stringResource(R.string.insights_planned, money(p.plannedToDateMinor, currency)), style = TabularNumbers)
                                Text(stringResource(R.string.insights_actual, money(p.actualMinor, currency)), style = TabularNumbers)
                                Text(
                                    when {
                                        p.deltaMinor > 0 -> stringResource(R.string.insights_ahead, money(p.deltaMinor, currency))
                                        p.deltaMinor < 0 -> stringResource(R.string.insights_behind, money(-p.deltaMinor, currency))
                                        else -> stringResource(R.string.insights_on_plan)
                                    },
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
        val milestones = Insights.historicMilestones(data).take(8)
        if (milestones.isNotEmpty()) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.insights_milestones), style = MaterialTheme.typography.titleMedium)
                        milestones.forEach { m ->
                            val name = data.goals.firstOrNull { it.id == m.goalId }?.name.orEmpty()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (name.isEmpty()) "${m.bps / 100}" else "$name · ${m.bps / 100}")
                                Text(m.date.pretty(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text(
                stringResource(R.string.insights_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun trendRes(t: Trend): Int = when (t) {
    Trend.UP -> R.string.insights_trend_up
    Trend.FLAT -> R.string.insights_trend_flat
    Trend.DOWN -> R.string.insights_trend_down
    Trend.NONE -> R.string.insights_trend_none
}

/** Barras por mes: lo registrado (relleno) sobre lo previsto (fondo tenue). Escala común para ambas series. */
@Composable
private fun MonthlyBars(contributed: List<Long>, planned: List<Long>) {
    val bar = MaterialTheme.colorScheme.primary
    val plan = MaterialTheme.colorScheme.outlineVariant
    val max = (contributed + planned).maxOrNull()?.coerceAtLeast(1L) ?: 1L
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(120.dp),
    ) {
        val n = contributed.size.coerceAtLeast(1)
        val slot = size.width / n
        val w = slot * 0.5f
        for (i in 0 until n) {
            val x = i * slot + (slot - w) / 2f
            val ph = size.height * (planned.getOrElse(i) { 0L }.toFloat() / max)
            val ch = size.height * (contributed.getOrElse(i) { 0L }.toFloat() / max)
            drawRect(plan, Offset(x, size.height - ph), Size(w, ph))
            drawRect(bar, Offset(x, size.height - ch), Size(w, ch))
        }
    }
}
