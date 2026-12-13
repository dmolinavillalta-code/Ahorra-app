package es.ahorra.core

import java.time.LocalDate
import java.time.YearMonth

data class StreakInfo(val current: Int, val best: Int)

/** [contributionsToNext] es null en el nivel máximo. */
data class Level(val number: Int, val contributionsToNext: Int?)

/**
 * Motivación por progreso y constancia, sin presión: la racha cuenta meses con al menos una aportación,
 * el nivel depende del número de aportaciones (no de su importe) y romper una racha no quita nada.
 */
object Gamification {

    private val levelThresholds = listOf(0, 1, 3, 6, 12, 24, 48, 96)

    /** Avance (0..1) dentro del nivel actual hacia el siguiente; 1 en el nivel máximo. */
    fun levelFraction(confirmedContributions: Int): Float {
        val index = levelThresholds.indexOfLast { confirmedContributions >= it }
        val next = levelThresholds.getOrNull(index + 1) ?: return 1f
        return (confirmedContributions - levelThresholds[index]).toFloat() / (next - levelThresholds[index])
    }

    fun level(confirmedContributions: Int): Level {
        val number = levelThresholds.indexOfLast { confirmedContributions >= it } + 1
        val next = levelThresholds.getOrNull(number)?.minus(confirmedContributions)
        return Level(number, next)
    }

    fun streak(state: AppState, today: LocalDate): StreakInfo {
        val done: Set<YearMonth> = state.contributions.map { YearMonth.from(it.date) }.toSet()
        val neutral = neutralMonths(state, today)
        val thisMonth = YearMonth.from(today)

        // El mes en curso aún está abierto: si todavía no hay aportación, la racha se cuenta desde el mes anterior.
        var cursor = if (thisMonth in done || thisMonth in neutral) thisMonth else thisMonth.minusMonths(1)
        var current = 0
        while (cursor in done || cursor in neutral) {
            if (cursor in done) current++
            cursor = cursor.minusMonths(1)
        }

        var best = 0
        var run = 0
        var previous: YearMonth? = null
        for (month in (done + neutral).toSortedSet()) {
            val p = previous
            if (p == null || p.plusMonths(1) != month) run = 0
            if (month in done) run++
            if (run > best) best = run
            previous = month
        }
        return StreakInfo(current = current, best = best)
    }


    /** Meses "neutros": todos los objetivos abiertos estaban en pausa. No suman ni rompen la racha. */
    private fun neutralMonths(state: AppState, today: LocalDate): Set<YearMonth> {
        val open = state.goals.filter { it.status != GoalStatus.COMPLETED }
        if (open.isEmpty()) return emptySet()
        val perGoal: List<Set<YearMonth>> = open.map { goal ->
            val months = goal.pausedMonths
                .mapNotNull { runCatching { YearMonth.parse(it) }.getOrNull() }
                .toMutableSet()
            goal.pausedSince?.let { since ->
                var m = YearMonth.from(since)
                val end = YearMonth.from(today)
                while (!m.isAfter(end)) {
                    months.add(m)
                    m = m.plusMonths(1)
                }
            }
            months
        }
        return perGoal.reduce { a, b -> a intersect b }
    }
}
