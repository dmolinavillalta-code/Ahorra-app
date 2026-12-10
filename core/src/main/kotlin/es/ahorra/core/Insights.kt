package es.ahorra.core

import java.time.LocalDate
import java.time.YearMonth

/** Aportado y previsto en un mes (una sola moneda: nunca se mezclan monedas ni se convierten). */
data class MonthPoint(val month: YearMonth, val contributedMinor: Long, val plannedMinor: Long)

data class YearPoint(val year: Int, val contributedMinor: Long)

/** Plan frente a realidad de un objetivo, a fecha de hoy. Los importes son los registrados por la persona. */
data class PlanVsActual(
    val plannedToDateMinor: Long,
    val actualMinor: Long,
    /** Positivo = por delante del plan. No es un juicio: solo la diferencia. */
    val deltaMinor: Long,
)

enum class Trend { NONE, UP, FLAT, DOWN }

/**
 * Estadísticas derivadas exclusivamente de lo que la persona ha registrado. No se estiman ni se inventan datos.
 * Limitación documentada: el plan de un objetivo se recalcula al editarlo o reanudarlo, por lo que "previsto"
 * refleja el plan VIGENTE, no planes anteriores.
 */
object Insights {

    /** Monedas presentes, en el orden en que aparecen. */
    fun currencies(state: AppState): List<String> = state.goals.map { it.currencyCode }.distinct()

    private fun goalIds(state: AppState, currency: String): Set<String> =
        state.goals.filter { it.currencyCode == currency }.map { it.id }.toSet()

    /** Los [count] meses que terminan en [end] (incluido), del más antiguo al más reciente. */
    fun monthly(state: AppState, currency: String, end: YearMonth, count: Int): List<MonthPoint> {
        require(count in 1..120) { "count en 1..120" }
        val ids = goalIds(state, currency)
        val byMonth = state.contributions.filter { it.goalId in ids }
            .groupBy { YearMonth.from(it.date) }.mapValues { e -> e.value.sumOf { it.amountMinor } }
        val planned = state.goals.filter { it.currencyCode == currency && it.status == GoalStatus.ACTIVE && !it.archived }
            .flatMap { PlanCalculator.schedule(it) }
            .groupBy { YearMonth.from(it.dueDate) }.mapValues { e -> e.value.sumOf { it.amountMinor } }
        return (count - 1 downTo 0).map { back ->
            val m = end.minusMonths(back.toLong())
            MonthPoint(m, byMonth[m] ?: 0L, planned[m] ?: 0L)
        }
    }

    fun yearly(state: AppState, currency: String): List<YearPoint> {
        val ids = goalIds(state, currency)
        return state.contributions.filter { it.goalId in ids }
            .groupBy { it.date.year }.map { (y, list) -> YearPoint(y, list.sumOf { it.amountMinor }) }
            .sortedBy { it.year }
    }

    fun planVsActual(state: AppState, goal: Goal, today: LocalDate): PlanVsActual {
        val planned = PlanCalculator.schedule(goal).lastOrNull { !it.dueDate.isAfter(today) }?.cumulativeMinor ?: 0L
        val actual = (Ledger.savedMinor(state, goal.id) - goal.planBaseSavedMinor).coerceAtLeast(0L)
        return PlanVsActual(planned, actual, actual - planned)
    }

    /** Ahorro registrado por categoría (solo [currency]). */
    fun byCategory(state: AppState, currency: String): Map<GoalCategory, Long> =
        state.goals.filter { it.currencyCode == currency }
            .groupBy { it.category }.mapValues { e -> e.value.sumOf { Ledger.savedMinor(state, it.id) } }

    /**
     * Tendencia: media de los últimos 3 meses frente a los 3 anteriores. NONE si no hay datos en ambos tramos.
     * Margen del 10 % para considerar "estable".
     */
    fun trend(monthly: List<MonthPoint>): Trend {
        if (monthly.size < 6) return Trend.NONE
        val recent = monthly.takeLast(3).sumOf { it.contributedMinor }
        val before = monthly.dropLast(3).takeLast(3).sumOf { it.contributedMinor }
        if (recent == 0L || before == 0L) return Trend.NONE
        return when {
            recent * 10 > before * 11 -> Trend.UP
            recent * 11 < before * 10 -> Trend.DOWN
            else -> Trend.FLAT
        }
    }

    /** Hitos históricos registrados (más recientes primero). */
    fun historicMilestones(state: AppState): List<MilestoneRecord> =
        state.rewards.milestones.sortedWith(compareByDescending<MilestoneRecord> { it.date }.thenByDescending { it.bps })
}
