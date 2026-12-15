package es.ahorra.core

import java.time.LocalDate
import java.time.YearMonth

enum class EvolutionRange { WEEK, MONTH, SIX_MONTHS, YEAR, ALL }

/** Un tramo del gráfico: lo aportado dentro de él y el acumulado registrado al final de él. */
data class EvolutionPoint(
    val start: LocalDate,
    val end: LocalDate,
    val contributedMinor: Long,
    val cumulativeMinor: Long,
)

data class Evolution(
    val range: EvolutionRange,
    val currencyCode: String,
    val points: List<EvolutionPoint>,
    /** Acumulado registrado al final del periodo (== al total ahorrado de esa moneda a día de hoy). */
    val totalMinor: Long,
    /** Aportado dentro del periodo mostrado. */
    val periodMinor: Long,
    /** Aportado en el periodo anterior de igual duración; null en "histórico" (no hay con qué comparar). */
    val previousPeriodMinor: Long?,
    /** false = no hay ninguna aportación registrada (estado vacío): el gráfico no inventa nada. */
    val hasData: Boolean,
)

/**
 * Evolución del ahorro REGISTRADO, calculada solo con las aportaciones que la persona anotó (nada de estimaciones).
 * Cada moneda por separado. Semana/mes: puntos diarios; 6 meses: semanales; año e histórico: mensuales.
 */
object EvolutionCalc {

    fun build(state: AppState, currencyCode: String, range: EvolutionRange, today: LocalDate): Evolution {
        val goalIds = state.goals.filter { it.currencyCode == currencyCode }.map { it.id }.toSet()
        val mine = state.contributions.filter { it.goalId in goalIds && !it.date.isAfter(today) }
        val total = mine.sumOf { it.amountMinor }
        if (mine.isEmpty()) return Evolution(range, currencyCode, emptyList(), 0, 0, if (range == EvolutionRange.ALL) null else 0L, false)

        val buckets: List<Pair<LocalDate, LocalDate>> = when (range) {
            EvolutionRange.WEEK -> daily(today, 7)
            EvolutionRange.MONTH -> daily(today, 30)
            EvolutionRange.SIX_MONTHS -> weekly(today, 26)
            EvolutionRange.YEAR -> monthly(YearMonth.from(today).minusMonths(11), YearMonth.from(today), today)
            EvolutionRange.ALL -> monthly(YearMonth.from(mine.minOf { it.date }), YearMonth.from(today), today)
        }
        val windowStart = buckets.first().first
        var running = mine.filter { it.date.isBefore(windowStart) }.sumOf { it.amountMinor }
        val points = buckets.map { (s, e) ->
            val inBucket = mine.filter { !it.date.isBefore(s) && !it.date.isAfter(e) }.sumOf { it.amountMinor }
            running += inBucket
            EvolutionPoint(s, e, inBucket, running)
        }
        val period = points.sumOf { it.contributedMinor }
        val previous = if (range == EvolutionRange.ALL) null else {
            val days = java.time.temporal.ChronoUnit.DAYS.between(windowStart, today.plusDays(1))
            val prevStart = windowStart.minusDays(days)
            mine.filter { !it.date.isBefore(prevStart) && it.date.isBefore(windowStart) }.sumOf { it.amountMinor }
        }
        return Evolution(range, currencyCode, points, total, period, previous, true)
    }

    private fun daily(today: LocalDate, n: Int) = (n - 1 downTo 0).map { today.minusDays(it.toLong()).let { d -> d to d } }

    private fun weekly(today: LocalDate, n: Int) = (n - 1 downTo 0).map {
        val end = today.minusDays(7L * it)
        end.minusDays(6) to end
    }

    private fun monthly(from: YearMonth, to: YearMonth, today: LocalDate): List<Pair<LocalDate, LocalDate>> {
        val out = ArrayList<Pair<LocalDate, LocalDate>>()
        var m = from
        while (!m.isAfter(to)) {
            out += m.atDay(1) to minOf(m.atEndOfMonth(), today)
            m = m.plusMonths(1)
        }
        return out
    }
}
