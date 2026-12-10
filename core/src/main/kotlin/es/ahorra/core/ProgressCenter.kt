package es.ahorra.core

import java.time.LocalDate
import java.time.temporal.IsoFields

/** A. Progreso financiero: lo que la persona ha REGISTRADO (no es un saldo bancario verificado). */
data class FinancialProgress(
    val byCurrency: List<CurrencySummary>,
    val completedGoals: Int,
    val milestonesReached: Int,
)

/** B. Constancia. */
data class ConsistencyProgress(
    val activeDays: Int,
    val weeksTracked: Int,
    val monthsTracked: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val challengesCompleted: Int,
)

/** C. Progreso personal. */
data class PersonalProgress(
    val goalsFinished: Int,
    val categoriesExplored: Int,
    val achievementsUnlocked: Int,
    val achievementsTotal: Int,
)

/** D. Colección. */
data class CollectionProgress(
    val discoveredForms: Int,
    val totalForms: Int,
    val completeFamilies: Int,
    val totalFamilies: Int,
    val evolvedForms: Int,
    val epicOrLegendaryForms: Int,
)

/**
 * Centro de progreso. Los puntos virtuales (Reward Studio) se exponen aparte de los indicadores financieros
 * y no se suman nunca a ellos.
 */
data class ProgressCenterData(
    val level: Level,
    val levelFraction: Float,
    val financial: FinancialProgress,
    val consistency: ConsistencyProgress,
    val personal: PersonalProgress,
    val collection: CollectionProgress,
    val virtualPoints: Long,
)

object ProgressCenter {
    fun of(state: AppState, today: LocalDate): ProgressCenterData {
        val streak = Gamification.streak(state, today)
        val forms = state.collection.toSet()
        val families = Pets.all
        return ProgressCenterData(
            level = Gamification.level(state.contributions.size),
            levelFraction = Gamification.levelFraction(state.contributions.size),
            financial = FinancialProgress(
                byCurrency = Summary.byCurrency(state),
                completedGoals = state.goals.count { it.status == GoalStatus.COMPLETED },
                milestonesReached = state.rewards.milestones.size,
            ),
            consistency = ConsistencyProgress(
                activeDays = state.contributions.map { it.date }.toSet().size,
                weeksTracked = state.contributions.map {
                    it.date.get(IsoFields.WEEK_BASED_YEAR) to it.date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                }.toSet().size,
                monthsTracked = state.contributions.map { java.time.YearMonth.from(it.date) }.toSet().size,
                currentStreak = streak.current,
                bestStreak = streak.best,
                challengesCompleted = Challenges.completedCount(state),
            ),
            personal = PersonalProgress(
                goalsFinished = state.goals.count { it.status == GoalStatus.COMPLETED },
                categoriesExplored = state.goals.map { it.category }.filter { it != GoalCategory.OTHER }.toSet().size,
                achievementsUnlocked = state.rewards.achievements.size,
                achievementsTotal = AchievementCatalog.all.size,
            ),
            collection = CollectionProgress(
                discoveredForms = forms.size,
                totalForms = Pets.allForms.size,
                completeFamilies = families.count { sp -> sp.forms.all { it.id in forms } },
                totalFamilies = families.size,
                evolvedForms = forms.count { it.endsWith("-2") || it.endsWith("-3") },
                epicOrLegendaryForms = forms.count { id ->
                    Pets.form(id)?.rarity.let { it == Rarity.EPIC || it == Rarity.LEGENDARY }
                },
            ),
            virtualPoints = Rewards.balance(state),
        )
    }
}
