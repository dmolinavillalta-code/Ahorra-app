package es.ahorra.core

import java.time.LocalDate
import java.time.YearMonth

/** Rareza de un trofeo (5 niveles); determina su acabado metálico (ver [Trophies.metal]). */
enum class AchievementRarity { COMMON, UNCOMMON, RARE, EPIC, LEGENDARY }

enum class AchievementCategory {
    FIRST_STEPS, CONSISTENCY, DISCIPLINE, BIG_GOALS, SMALL_WINS, EXPLORATION,
    SPECIAL_CHALLENGES, PERSONAL_MILESTONES, SECRET
}

/** Datos ya calculados del estado, compartidos por todas las condiciones. */
class AchievementContext(val state: AppState, val today: LocalDate) {
    val contributions: List<Contribution> = state.contributions
    val bestStreak: Int by lazy { Gamification.streak(state, today).best }
    val level: Int by lazy { Gamification.level(contributions.size).number }
    val activeDays: Int by lazy { contributions.map { it.date }.toSet().size }
    val completedGoals: Int by lazy { state.goals.count { it.status == GoalStatus.COMPLETED } }
    val challengesDone: Int by lazy { Challenges.completedCount(state) }
    val maxProgressBps: Int by lazy { state.goals.maxOfOrNull { Milestones.progressBps(state, it) } ?: 0 }
    val months: Set<YearMonth> by lazy { contributions.map { YearMonth.from(it.date) }.toSet() }
    /** Primera semana de constancia: aportaciones en al menos 3 días distintos dentro de una misma ventana de 7 días. */
    val hasActiveWeek: Boolean by lazy {
        val days = contributions.map { it.date }.toSortedSet().toList()
        days.indices.any { i -> days.count { !it.isBefore(days[i]) && it.isBefore(days[i].plusDays(7)) } >= 3 }
    }
}

/**
 * Un logro: [check] es una condición VERIFICABLE sobre el estado (sin azar). Ningún logro exige una cantidad
 * de dinero concreta ni penaliza los descansos; ninguno depende de una compra.
 */
class AchievementDef(
    val id: String,
    val category: AchievementCategory,
    val rarity: AchievementRarity,
    val secret: Boolean = false,
    val check: (AchievementContext) -> Boolean,
)

object AchievementCatalog {
    private fun a(
        id: String, category: AchievementCategory, rarity: AchievementRarity, secret: Boolean = false,
        check: (AchievementContext) -> Boolean,
    ) = AchievementDef(id, category, rarity, secret, check)

    private val C = AchievementCategory.entries.associateBy { it.name }
    private fun cat(name: String) = C.getValue(name)

    val all: List<AchievementDef> = listOf(
        // 1. Primeros pasos
        a("first_goal", cat("FIRST_STEPS"), AchievementRarity.COMMON) { it.state.goals.isNotEmpty() },
        a("first_contribution", cat("FIRST_STEPS"), AchievementRarity.COMMON) { it.contributions.isNotEmpty() },
        a("first_week", cat("CONSISTENCY"), AchievementRarity.COMMON) { it.hasActiveWeek },
        a("say_your_name", cat("FIRST_STEPS"), AchievementRarity.COMMON) { it.state.settings.displayName.isNotBlank() },
        // 2. Constancia (meses seguidos; las pausas no rompen la racha)
        a("streak_2", cat("CONSISTENCY"), AchievementRarity.COMMON) { it.bestStreak >= 2 },
        a("streak_3", cat("CONSISTENCY"), AchievementRarity.UNCOMMON) { it.bestStreak >= 3 },
        a("streak_6", cat("CONSISTENCY"), AchievementRarity.RARE) { it.bestStreak >= 6 },
        a("streak_12", cat("CONSISTENCY"), AchievementRarity.EPIC) { it.bestStreak >= 12 },
        a("streak_24", cat("CONSISTENCY"), AchievementRarity.LEGENDARY) { it.bestStreak >= 24 },
        // 3. Disciplina (número de registros, no importes)
        a("contribs_10", cat("DISCIPLINE"), AchievementRarity.COMMON) { it.contributions.size >= 10 },
        a("contribs_50", cat("DISCIPLINE"), AchievementRarity.UNCOMMON) { it.contributions.size >= 50 },
        a("contribs_100", cat("DISCIPLINE"), AchievementRarity.RARE) { it.contributions.size >= 100 },
        a("days_30", cat("DISCIPLINE"), AchievementRarity.EPIC) { it.activeDays >= 30 },
        // 4. Grandes objetivos
        a("goal_25", cat("BIG_GOALS"), AchievementRarity.COMMON) { it.maxProgressBps >= 2_500 },
        a("goal_50", cat("BIG_GOALS"), AchievementRarity.UNCOMMON) { it.maxProgressBps >= 5_000 },
        a("goal_75", cat("BIG_GOALS"), AchievementRarity.RARE) { it.maxProgressBps >= 7_500 },
        a("goal_done", cat("BIG_GOALS"), AchievementRarity.RARE) { it.completedGoals >= 1 },
        a("goals_done_3", cat("BIG_GOALS"), AchievementRarity.EPIC) { it.completedGoals >= 3 },
        a("goals_done_5", cat("BIG_GOALS"), AchievementRarity.LEGENDARY) { it.completedGoals >= 5 },
        // 5. Pequeñas victorias
        a("extra_contribution", cat("SMALL_WINS"), AchievementRarity.COMMON) { c -> c.contributions.any { it.kind == ContributionKind.EXTRA } },
        a("note_added", cat("SMALL_WINS"), AchievementRarity.COMMON) { c -> c.contributions.any { it.note.isNotBlank() } },
        a("early_bird", cat("SMALL_WINS"), AchievementRarity.COMMON) { c -> c.contributions.any { it.date.dayOfMonth <= 10 } },
        a("three_in_a_month", cat("SMALL_WINS"), AchievementRarity.UNCOMMON) { c ->
            c.contributions.groupBy { YearMonth.from(it.date) }.any { it.value.size >= 3 }
        },
        // 6. Exploración
        a("two_goals", cat("EXPLORATION"), AchievementRarity.COMMON) { it.state.goals.size >= 2 },
        a("own_icon", cat("EXPLORATION"), AchievementRarity.COMMON) { c -> c.state.goals.any { it.icon != GoalIcons.DEFAULT } },
        a("describe_goal", cat("EXPLORATION"), AchievementRarity.COMMON) { c -> c.state.goals.any { it.description.isNotBlank() } },
        a("three_categories", cat("EXPLORATION"), AchievementRarity.UNCOMMON) { c ->
            c.state.goals.map { it.category }.filter { it != GoalCategory.OTHER }.toSet().size >= 3
        },
        a("add_friend", cat("EXPLORATION"), AchievementRarity.UNCOMMON) { it.state.friends.isNotEmpty() },
        a("custom_milestones", cat("EXPLORATION"), AchievementRarity.UNCOMMON) { c -> c.state.goals.any { it.milestonesBps.isNotEmpty() } },
        // 7. Retos especiales (desafíos)
        a("challenge_accepted", cat("SPECIAL_CHALLENGES"), AchievementRarity.COMMON) { it.state.challenges.isNotEmpty() },
        a("challenge_done", cat("SPECIAL_CHALLENGES"), AchievementRarity.UNCOMMON) { it.challengesDone >= 1 },
        a("challenges_done_3", cat("SPECIAL_CHALLENGES"), AchievementRarity.RARE) { it.challengesDone >= 3 },
        a("challenges_done_10", cat("SPECIAL_CHALLENGES"), AchievementRarity.EPIC) { it.challengesDone >= 10 },
        // 10. Hitos personales (incluye descansar: pausar es una decisión legítima)
        a("level_3", cat("PERSONAL_MILESTONES"), AchievementRarity.COMMON) { it.level >= 3 },
        a("level_5", cat("PERSONAL_MILESTONES"), AchievementRarity.UNCOMMON) { it.level >= 5 },
        a("level_8", cat("PERSONAL_MILESTONES"), AchievementRarity.EPIC) { it.level >= 8 },
        a("rest_is_progress", cat("PERSONAL_MILESTONES"), AchievementRarity.UNCOMMON) { c ->
            c.state.goals.any { it.pausedMonths.isNotEmpty() || it.pausedSince != null }
        },
        a("year_together", cat("PERSONAL_MILESTONES"), AchievementRarity.RARE) { c ->
            val first = c.contributions.minOfOrNull { it.date }
            first != null && !first.plusYears(1).isAfter(c.today)
        },
        // 11. Secretos (no se muestran hasta desbloquearlos)
        a("leap_day", cat("SECRET"), AchievementRarity.EPIC, secret = true) { c ->
            c.contributions.any { it.date.monthValue == 2 && it.date.dayOfMonth == 29 }
        },
        a("new_year", cat("SECRET"), AchievementRarity.RARE, secret = true) { c ->
            c.contributions.any { it.date.monthValue == 1 && it.date.dayOfMonth == 1 }
        },
        a("comeback", cat("SECRET"), AchievementRarity.RARE, secret = true) { c ->
            val sorted = c.months.sorted()
            sorted.zipWithNext().any { (x, y) -> x.plusMonths(2).isBefore(y) || x.plusMonths(2) == y }
        },
        a("tidy_up", cat("SECRET"), AchievementRarity.UNCOMMON, secret = true) { c -> c.state.goals.any { it.archived } },
        // 11b. Planificación sostenible (hábitos financieros sanos; ninguno exige ahorrar más de lo planeado)
        a("emergency_fund", cat("EXPLORATION"), AchievementRarity.UNCOMMON) { c -> c.state.goals.any { it.category == GoalCategory.EMERGENCY } },
        a("long_term_plan", cat("EXPLORATION"), AchievementRarity.COMMON) { c -> c.state.goals.any { it.months >= 12 } },
        a("on_pace", cat("DISCIPLINE"), AchievementRarity.RARE) { c ->
            c.contributions.size >= 3 && c.state.goals.any { g ->
                val p = Insights.planVsActual(c.state, g, c.today)
                p.plannedToDateMinor > 0 && p.deltaMinor >= 0
            }
        },
        // 12. Trofeos insignia de Prestige (siempre alcanzables; ninguno exige un importe ni premia conductas de riesgo)
        a("first_milestone", cat("FIRST_STEPS"), AchievementRarity.COMMON) { it.maxProgressBps >= 500 },
        a("discipline", cat("DISCIPLINE"), AchievementRarity.UNCOMMON) { it.contributions.size >= 25 && it.months.size >= 3 },
        a("achievement", cat("BIG_GOALS"), AchievementRarity.RARE) { it.completedGoals >= 2 },
        a("growth", cat("PERSONAL_MILESTONES"), AchievementRarity.UNCOMMON) { it.months.size >= 6 },
        a("consistency", cat("CONSISTENCY"), AchievementRarity.RARE) { it.bestStreak >= 4 && it.contributions.size >= 12 },
        a("prestige", cat("PERSONAL_MILESTONES"), AchievementRarity.LEGENDARY) {
            it.level >= 8 && it.completedGoals >= 3 && it.bestStreak >= 12
        },
    )

    private val byId: Map<String, AchievementDef> = all.associateBy { it.id }
    fun isKnown(id: String): Boolean = id in byId
    fun def(id: String): AchievementDef? = byId[id]

    /** Ids de los logros cuya condición se cumple ahora mismo. */
    fun satisfied(state: AppState, today: LocalDate): Set<String> {
        val ctx = AchievementContext(state, today)
        return all.filter { it.check(ctx) }.map { it.id }.toSet()
    }
}
