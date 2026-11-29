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
import es.ahorra.core.AppState
import es.ahorra.core.CurrencySummary
import es.ahorra.core.Gamification
import es.ahorra.core.Goal
import es.ahorra.core.GoalStatus
import es.ahorra.core.Ledger
import es.ahorra.core.PlanCalculator
import es.ahorra.core.Pets
import es.ahorra.core.Species
import es.ahorra.core.Summary
import java.time.LocalDate
import es.ahorra.app.ui.theme.OnBrand

/** Pestaña "Hoy": resumen con degradado, nivel y racha, y los objetivos como tarjetas. */
@Composable
fun HomeScreen(
    data: AppState,
    onOpenGoal: (String) -> Unit,
    onNewGoal: () -> Unit,
) {
    val today = remember { LocalDate.now() }
    val streak = remember(data) { Gamification.streak(data, today) }
    val level = remember(data) { Gamification.level(data.contributions.size) }
    val summaries = remember(data) { Summary.byCurrency(data) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            PremiumButton(
                text = stringResource(R.string.home_new_goal),
                onClick = onNewGoal,
                glyph = Glyph.Plus,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .width(220.dp),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                HeroCard(
                    name = data.settings.displayName,
                    summaries = summaries,
                    levelNumber = level.number,
                    streakMonths = streak.current,
                )
            }
            if (data.goals.isEmpty()) {
                item { EmptyState() }
            }
            items(data.goals, key = { it.id }) { goal ->
                GoalCard(goal, Ledger.savedMinor(data, goal.id), Pets.companionOf(data, goal), Pets.stageOf(data, goal), today) { onOpenGoal(goal.id) }
            }
        }
    }
}

/**
 * Tarjeta principal: superficie de tinta con un resplandor latón en la esquina, filete fino de champán y el
 * monograma como marca de agua. Es lo primero que se ve, así que lleva el mayor cuidado tipográfico.
 */
@Composable
private fun HeroCard(name: String, summaries: List<CurrencySummary>, levelNumber: Int, streakMonths: Int) {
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
            drawCircle(
                Brush.radialGradient(listOf(Brass.copy(alpha = 0.28f), Color.Transparent), Offset(size.width, 0f), size.width * 0.75f),
                radius = size.width * 0.75f,
                center = Offset(size.width, 0f),
            )
        }
        BrandMark(
            diameter = 64.dp,
            startColor = Champagne.copy(alpha = 0.10f),
            endColor = Brass.copy(alpha = 0.10f),
            glyphColor = Champagne.copy(alpha = 0.22f),
            animateGrowth = false,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(18.dp),
        )
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GomvWordmark(color = Brass, size = 13.sp)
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
                    Text(
                        stringResource(R.string.home_of_target, money(summary.targetMinor, summary.currencyCode)),
                        color = text.copy(alpha = 0.7f),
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
private fun EmptyState() {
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
        }
    }
}

/** Tarjeta de un objetivo: icono, nombre, anillo de progreso y estado del plan. */
@Composable
fun GoalCard(goal: Goal, saved: Long, pet: Species, petStage: Int, today: LocalDate, onClick: () -> Unit) {
    val basisPoints = PlanCalculator.progressBasisPoints(saved, goal.targetMinor)
    val percentText = stringResource(R.string.home_progress, basisPoints / 100)
    val next = remember(goal, saved, today) { PlanCalculator.nextPayment(goal, saved, today) }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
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
            ) { CreatureImage(pet, petStage, 46.dp) }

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
