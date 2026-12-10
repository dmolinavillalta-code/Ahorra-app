package es.ahorra.core

import java.time.LocalDate

/**
 * Hitos de progreso de un objetivo (5 %, 10 %, 25 %…). Se calculan con enteros (centésimas de porcentaje)
 * a partir de las aportaciones reales: nunca se "regalan" hitos ni se estiman.
 */
object Milestones {
    /** Hitos estándar: 5, 10, 25, 50, 75, 90 y 100 %. */
    val DEFAULT: List<Int> = listOf(500, 1_000, 2_500, 5_000, 7_500, 9_000, 10_000)
    const val COMPLETE = 10_000

    /** Una lista personalizada es válida si tiene entre 0 y [Limits.MAX_MILESTONES] valores distintos en 1..10000. */
    fun isValid(bps: List<Int>): Boolean =
        bps.size <= Limits.MAX_MILESTONES && bps.all { it in 1..COMPLETE } && bps.toSet().size == bps.size

    /** Hitos que cuentan para [goal]: los suyos (o los estándar) más el 100 %, sin repetir y ordenados. */
    fun effective(goal: Goal): List<Int> =
        ((if (goal.milestonesBps.isEmpty()) DEFAULT else goal.milestonesBps) + COMPLETE).distinct().sorted()

    fun progressBps(state: AppState, goal: Goal): Int =
        PlanCalculator.progressBasisPoints(Ledger.savedMinor(state, goal.id), goal.targetMinor)

    /** Hitos alcanzados ahora mismo según lo ahorrado. */
    fun reached(state: AppState, goal: Goal): List<Int> {
        val now = progressBps(state, goal)
        return effective(goal).filter { it <= now }
    }

    /** Siguiente hito por alcanzar, o null si ya están todos. */
    fun next(state: AppState, goal: Goal): Int? {
        val now = progressBps(state, goal)
        return effective(goal).firstOrNull { it > now }
    }

    /** Hitos que se alcanzan al pasar de [before] a [after] en el objetivo [goalId] (para mostrar la celebración). */
    fun newlyReached(before: AppState, after: AppState, goalId: String): List<Int> {
        val a = after.goals.firstOrNull { it.id == goalId } ?: return emptyList()
        val previous = before.goals.firstOrNull { it.id == goalId }?.let { reached(before, it) }.orEmpty().toSet()
        return reached(after, a).filter { it !in previous }
    }

    /** Fecha en la que se cruzó el hito: la de la aportación que lo alcanzó (o [fallback] si no se puede saber). */
    fun dateReached(state: AppState, goal: Goal, bps: Int, fallback: LocalDate): LocalDate {
        var running = 0L
        for (c in state.contributions.filter { it.goalId == goal.id }.sortedWith(compareBy({ it.date }, { it.id }))) {
            running += c.amountMinor
            if (PlanCalculator.progressBasisPoints(running, goal.targetMinor) >= bps) return c.date
        }
        return fallback
    }
}
