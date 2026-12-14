package es.ahorra.core

import java.time.LocalDate

/** Las 8 categorías visibles de la Colección (Project Prestige). Agrupan las categorías internas del catálogo. */
/** Las seis categorías visibles de la colección. */
enum class TrophyCategory { FIRST_STEPS, CONSISTENCY, GOALS, MILESTONES, DISCIPLINE, LONG_TERM }

/** Acabado metálico del trofeo. Se deriva de la rareza; no se guarda en los datos del usuario. */
enum class Metal { GRAPHITE, SILVER, GOLD, PLATINUM }

object Trophies {
    /** Los seis trofeos insignia, en orden de presentación. */
    val flagships: List<String> = listOf("first_milestone", "discipline", "achievement", "growth", "consistency", "prestige")

    fun metal(rarity: AchievementRarity): Metal = when (rarity) {
        AchievementRarity.COMMON -> Metal.GRAPHITE
        AchievementRarity.UNCOMMON -> Metal.SILVER
        AchievementRarity.RARE -> Metal.GOLD
        AchievementRarity.EPIC, AchievementRarity.LEGENDARY -> Metal.PLATINUM
    }

    fun metal(def: AchievementDef): Metal = metal(def.rarity)

    fun category(def: AchievementDef): TrophyCategory = when (def.id) {
        "growth" -> TrophyCategory.MILESTONES
        "prestige" -> TrophyCategory.LONG_TERM
        else -> when (def.category) {
            AchievementCategory.FIRST_STEPS -> TrophyCategory.FIRST_STEPS
            AchievementCategory.CONSISTENCY -> TrophyCategory.CONSISTENCY
            AchievementCategory.DISCIPLINE, AchievementCategory.SPECIAL_CHALLENGES -> TrophyCategory.DISCIPLINE
            AchievementCategory.BIG_GOALS -> TrophyCategory.GOALS
            AchievementCategory.SMALL_WINS, AchievementCategory.PERSONAL_MILESTONES -> TrophyCategory.MILESTONES
            AchievementCategory.EXPLORATION, AchievementCategory.SECRET -> TrophyCategory.LONG_TERM
        }
    }

    fun inCategory(category: TrophyCategory): List<AchievementDef> = AchievementCatalog.all.filter { category(it) == category }

    /**
     * Registra hitos y trofeos nuevos (con su fecha). Es idempotente y monótono: nunca quita nada ya conseguido,
     * así que borrar un objetivo o una aportación no hace perder un trofeo.
     */
    fun sync(state: AppState, today: LocalDate): AppState {
        val known = state.rewards.milestones.map { it.goalId to it.bps }.toSet()
        val newMilestones = state.goals.flatMap { g ->
            Milestones.reached(state, g)
                .filter { (g.id to it) !in known }
                .map { MilestoneRecord(g.id, it, Milestones.dateReached(state, g, it, today)) }
        }
        val withMilestones = if (newMilestones.isEmpty()) state else
            state.copy(rewards = state.rewards.copy(milestones = state.rewards.milestones + newMilestones))
        val have = withMilestones.rewards.achievements.map { it.id }.toSet()
        val fresh = AchievementCatalog.satisfied(withMilestones, today).filter { it !in have }.sorted().map { AchievementRecord(it, today) }
        return if (fresh.isEmpty()) withMilestones else
            withMilestones.copy(rewards = withMilestones.rewards.copy(achievements = withMilestones.rewards.achievements + fresh))
    }

    /** Validación estricta de [RewardState] para importaciones: false si algo no cuadra. */
    fun validate(r: RewardState, today: LocalDate): Boolean {
        if (r.achievements.size > AchievementCatalog.all.size) return false
        if (r.achievements.map { it.id }.toSet().size != r.achievements.size) return false
        if (r.achievements.any { !AchievementCatalog.isKnown(it.id) || it.date.isAfter(today) || it.date.isBefore(Limits.MIN_DATE) }) return false
        if (r.milestones.size > Limits.MAX_GOALS * (Limits.MAX_MILESTONES + 1)) return false
        if (r.milestones.map { it.goalId to it.bps }.toSet().size != r.milestones.size) return false
        if (r.milestones.any { it.bps !in 1..Milestones.COMPLETE || it.goalId.length > 64 || it.date.isAfter(today) }) return false
        return true
    }
}
