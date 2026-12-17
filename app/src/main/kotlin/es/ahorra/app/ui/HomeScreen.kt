package es.ahorra.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import es.ahorra.app.ui.theme.Brass
import es.ahorra.app.ui.theme.Champagne
import es.ahorra.app.ui.theme.Ink
import es.ahorra.app.ui.theme.InkRaised
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.ahorra.app.R
import es.ahorra.app.ui.theme.LocalBrand
import androidx.compose.foundation.clickable
import es.ahorra.core.AchievementCatalog
import es.ahorra.core.AppState
import es.ahorra.core.NextPayment
import es.ahorra.core.CurrencySummary
import es.ahorra.core.Gamification
import es.ahorra.core.Goal
import es.ahorra.core.GoalStatus
import es.ahorra.core.Evolution
import es.ahorra.core.EvolutionCalc
import es.ahorra.core.EvolutionRange
import es.ahorra.core.Ledger
import es.ahorra.core.PlanCalculator
import es.ahorra.core.Summary
import java.time.LocalDate
import es.ahorra.app.ui.theme.OnBrand

/** Pestaña "Hoy": resumen con degradado, nivel y racha, y los objetivos como tarjetas. */
@Composable
fun HomeScreen(
    data: AppState,
    onOpenGoal: (String) -> Unit,
    onNewGoal: () -> Unit,
    onOpenCollection: () -> Unit = {},
    onQuickAdd: ((Goal, Long) -> Unit)? = null,
    onOpenAccounts: () -> Unit = {},
    onOpenImpact: () -> Unit = {},
) {
    val today = remember { LocalDate.now() }
    val streak = remember(data) { Gamification.streak(data, today) }
    val level = remember(data) { Gamification.level(data.contributions.size) }
    val summaries = remember(data) { Summary.byCurrency(data) }
    val monthLine = remember(data) {
        summaries.firstOrNull()?.let { EvolutionCalc.build(data, it.currencyCode, EvolutionRange.MONTH, today) }
            ?.takeIf { it.hasData }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "hero") {
                HeroCard(
                    name = data.settings.displayName,
                    summaries = summaries,
                    levelNumber = level.number,
                    streakMonths = streak.current,
                    monthLine = monthLine,
                )
            }
            if (data.goals.isEmpty()) {
                // Sin objetivos, la invitación (con su única acción) va justo debajo del resumen, no al final de la lista.
                item(key = "empty") { EmptyState(onNewGoal) }
            }
            if (summaries.isNotEmpty()) {
                item(key = "evolution") { EvolutionCard(data, summaries.map { it.currencyCode }, Modifier.staggerIn(1)) }
                item(key = "accounts") { AccountsHomeSection(data, onOpenAccounts, Modifier.staggerIn(2)) }
            }
            item(key = "impact") { ImpactCard(onOpenImpact, Modifier.staggerIn(2)) }
            if (data.contributions.isNotEmpty()) {
                item(key = "activity") { RecentActivityCard(data, Modifier.staggerIn(3)) }
            }
            val upcoming = data.goals
                .filter { it.status == GoalStatus.ACTIVE && !it.archived }
                .mapNotNull { g -> PlanCalculator.nextPayment(g, Ledger.savedMinor(data, g.id), today)?.let { g to it } }
                .sortedBy { it.second.installment.dueDate }
                .take(3)
            if (upcoming.isNotEmpty()) {
                item(key = "upcoming") { UpcomingCard(upcoming, Modifier.staggerIn(1)) }
            }
            item(key = "trophies") {
                TrophyAccessCard(data.rewards.achievements.size, AchievementCatalog.all.size, onOpenCollection, Modifier.staggerIn(2))
            }
            if (data.goals.isNotEmpty()) item(key = "goals_header") {
                GoalsHeader(onNewGoal, Modifier.padding(top = 6.dp))
            }
            itemsIndexed(data.goals, key = { _, g -> g.id }) { index, goal ->
                val digits = remember(goal.currencyCode) { runCatching { java.util.Currency.getInstance(goal.currencyCode).defaultFractionDigits }.getOrDefault(2).coerceAtLeast(0) }
                val unit = remember(digits) { generateSequence(1L) { it * 10 }.elementAt(digits) }
                QuickAddSwipe(
                    steps = listOf(5L * unit, 10L * unit, 20L * unit),
                    currencyCode = goal.currencyCode,
                    enabled = onQuickAdd != null && goal.status == GoalStatus.ACTIVE,
                    onCommit = { amount -> onQuickAdd?.invoke(goal, amount) },
                    modifier = Modifier.staggerIn(index + 3),
                ) {
                    GoalCard(goal, Ledger.savedMinor(data, goal.id), today) { onOpenGoal(goal.id) }
                }
            }
        }
    }
}

/** Título de la lista de objetivos con la ÚNICA acción «Nuevo objetivo» de Inicio (sin botón flotante que tape contenido). */
@Composable
internal fun GoalsHeader(onNewGoal: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.home_goals_header), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        PremiumButton(text = stringResource(R.string.home_new_goal), onClick = onNewGoal, glyph = Glyph.Plus)
    }
}

/**
 * Tarjeta principal: superficie de tinta con un resplandor latón en la esquina, filete fino de champán y el
 * monograma como marca de agua. Es lo primero que se ve, así que lleva el mayor cuidado tipográfico.
 */
@Composable
private fun HeroCard(name: String, summaries: List<CurrencySummary>, levelNumber: Int, streakMonths: Int, monthLine: Evolution?) {
    val shape = RoundedCornerShape(24.dp)
    val text = Champagne
    Box(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .clip(shape)
            .background(Brush.linearGradient(listOf(InkRaised, Ink)))
            .border(BorderStroke(0.8.dp, Brass.copy(alpha = 0.55f)), shape),
    ) {
        Canvas(Modifier.matchParentSize()) {
            // El resplandor gana intensidad con el nivel de prestigio (de 0,22 a 0,45).
            val glow = (0.22f + 0.03f * levelNumber).coerceAtMost(0.45f)
            drawCircle(
                Brush.radialGradient(listOf(Brass.copy(alpha = glow), Color.Transparent), Offset(size.width, 0f), size.width * 0.75f),
                radius = size.width * 0.75f,
                center = Offset(size.width, 0f),
            )
            // Segundo resplandor, tenue, detrás del saldo.
            drawCircle(
                Brush.radialGradient(listOf(Champagne.copy(alpha = 0.10f), Color.Transparent), Offset(size.width * 0.25f, size.height * 0.55f), size.width * 0.6f),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.25f, size.height * 0.55f),
            )
        }
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GomvLogo(width = 96.dp, color = Brass, letters = false, animate = false)
            Spacer(Modifier.height(4.dp))
            Text(
                if (name.isBlank()) stringResource(greetingRes()) else stringResource(greetingRes()) + ", " + name,
                color = text.copy(alpha = 0.85f),
                style = MaterialTheme.typography.titleMedium,
            )
            if (summaries.isEmpty()) {
                Text(stringResource(R.string.hero_empty), color = text, style = MaterialTheme.typography.headlineSmall)
            } else {
                Text(
                    stringResource(R.string.hero_saved_label).uppercase(),
                    color = text.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                )
                summaries.forEachIndexed { index, summary ->
                    AnimatedMoney(
                        minor = summary.savedMinor,
                        currencyCode = summary.currencyCode,
                        style = if (index == 0) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineSmall,
                        color = text,
                    )
                    if (index == 0) {
                        Text(
                            stringResource(R.string.hero_manual_tag),
                            color = Brass,
                            style = MaterialTheme.typography.labelSmall,
                        )
                        monthLine?.let { m ->
                            Text(
                                stringResource(R.string.hero_month_line, money(m.periodMinor, m.currencyCode)) +
                                    (m.previousPeriodMinor?.let { " · " + stringResource(R.string.hero_prev_month, money(it, m.currencyCode)) } ?: ""),
                                color = text.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    Text(
                        stringResource(R.string.home_of_target, money(summary.targetMinor, summary.currencyCode)),
                        color = text.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        stringResource(R.string.home_pending, money((summary.targetMinor - summary.savedMinor).coerceAtLeast(0L), summary.currencyCode)),
                        color = text.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    val fraction = if (summary.targetMinor > 0) summary.savedMinor.toFloat() / summary.targetMinor else 0f
                    ProgressBar(
                        fraction = fraction,
                        description = stringResource(R.string.home_progress, (fraction * 100).toInt().coerceIn(0, 100)),
                        trackColor = text.copy(alpha = 0.14f),
                        barBrush = Brush.horizontalGradient(listOf(Champagne, Brass)),
                        thickness = 5.dp,
                    )
                    if (summary.monthlyMinor > 0) {
                        Text(
                            stringResource(R.string.hero_monthly, money(summary.monthlyMinor, summary.currencyCode)),
                            color = text.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.hero_disclaimer),
                color = text.copy(alpha = 0.6f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(
                Modifier
                    .padding(top = 12.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroPill(stringResource(R.string.level_label, levelNumber), Glyph.Star)
                HeroPill(stringResource(R.string.streak_label, streakMonths), Glyph.Flame)
            }
        }
    }
}

@Composable
private fun HeroPill(text: String, glyph: Glyph) {
    Row(
        Modifier
            .clip(CircleShape)
            .border(BorderStroke(0.8.dp, Brass.copy(alpha = 0.6f)), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AppIcon(glyph, size = 15.dp, tint = Brass)
        Text(text, color = Champagne, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun EmptyState(onNewGoal: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GlyphBadge(Glyph.Sprout, size = 76.dp)
            Text(
                stringResource(R.string.home_empty_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.home_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            PremiumButton(text = stringResource(R.string.home_new_goal), onClick = onNewGoal, glyph = Glyph.Plus)
        }
    }
}

/** Últimas operaciones registradas (más recientes primero), con goal, fecha, tipo y cantidad. */
@Composable
private fun RecentActivityCard(data: AppState, modifier: Modifier = Modifier) {
    val names = remember(data) { data.goals.associate { it.id to it } }
    val last = remember(data) {
        data.contributions.sortedWith(compareByDescending<es.ahorra.core.Contribution> { it.date }.thenByDescending { it.id }).take(5)
    }
    GlassCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.activity_title), style = MaterialTheme.typography.titleMedium)
            last.forEach { c ->
                val g = names[c.goalId]
                MovementRow(g?.name.orEmpty(), c.date.pretty(), money(c.amountMinor, g?.currencyCode ?: "EUR"), c.kind == es.ahorra.core.ContributionKind.EXTRA)
            }
        }
    }
}

/** Tarjeta de un objetivo: icono, nombre, anillo de progreso y estado del plan. */
@Composable
fun GoalCard(goal: Goal, saved: Long, today: LocalDate, onClick: () -> Unit) {
    val basisPoints = PlanCalculator.progressBasisPoints(saved, goal.targetMinor)
    val percentText = stringResource(R.string.home_progress, basisPoints / 100)
    val next = remember(goal, saved, today) { PlanCalculator.nextPayment(goal, saved, today) }

    GlassCard(Modifier.fillMaxWidth().shimmerOnce(goal.status == GoalStatus.COMPLETED), onClick = onClick) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ProgressRing(
                fraction = basisPoints / 10_000f,
                diameter = 72.dp,
                strokeWidth = 7.dp,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                startColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                endColor = MaterialTheme.colorScheme.primary,
            ) { AppIcon(goalGlyph(goal.icon), size = 30.dp, tint = LocalBrand.current.accentText) }

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppIcon(goalGlyph(goal.icon), size = 18.dp, tint = LocalBrand.current.accentText)
                    Text(goal.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                }
                Text(
                    money(saved, goal.currencyCode) + " " + stringResource(R.string.home_of_target, money(goal.targetMinor, goal.currencyCode)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(percentText, style = MaterialTheme.typography.labelLarge, color = LocalBrand.current.accentText)
                if (goal.status == GoalStatus.ACTIVE) {
                    Row(Modifier.padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (next != null) StatusChip(stringResource(if (next.overdue) R.string.home_chip_pending else R.string.home_chip_on_track), positive = !next.overdue)
                        Text(
                            stringResource(R.string.home_projection, goal.startDate.plusMonths(goal.months.toLong()).pretty()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                when (goal.status) {
                    GoalStatus.COMPLETED -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppIcon(Glyph.Trophy, size = 16.dp, tint = LocalBrand.current.accentText)
                        Text(stringResource(R.string.home_status_completed), style = MaterialTheme.typography.labelLarge)
                    }
                    GoalStatus.PAUSED -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppIcon(Glyph.Pause, size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(R.string.home_status_paused), style = MaterialTheme.typography.labelLarge)
                    }
                    GoalStatus.ACTIVE -> if (next != null) {
                        val amount = money(next.outstandingMinor, goal.currencyCode)
                        val date = next.installment.dueDate.pretty()
                        Text(
                            if (next.overdue) stringResource(R.string.home_overdue, amount, date)
                            else stringResource(R.string.home_next_payment, amount, date),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (next.overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** Próximas aportaciones del plan (las tres más cercanas). Importes registrados por la persona, no saldo bancario. */
@Composable
private fun UpcomingCard(items: List<Pair<Goal, NextPayment>>, modifier: Modifier = Modifier) {
    GlassCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.home_upcoming_title), style = MaterialTheme.typography.titleMedium)
            items.forEach { (goal, next) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(goal.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                        Text(
                            stringResource(if (next.overdue) R.string.home_upcoming_overdue else R.string.home_upcoming_due, next.installment.dueDate.pretty()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(money(next.outstandingMinor, goal.currencyCode), style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

/** Acceso a la colección de trofeos desde Inicio. */
@Composable
private fun TrophyAccessCard(unlocked: Int, total: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            TrophyImage("goal_done", unlocked > 0, Modifier.width(52.dp).height(52.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.home_trophies_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.collection_progress, unlocked, total),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
