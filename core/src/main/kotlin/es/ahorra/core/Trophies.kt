package es.ahorra.core

/** Las 8 categorías visibles de la Colección (Project Prestige). Agrupan las categorías internas del catálogo. */
enum class TrophyCategory { FIRST_STEPS, CONSISTENCY, DISCIPLINE, GOALS, GROWTH, PLANNING, SPECIAL_COLLECTIONS, MONTHLY_CHALLENGES }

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
        "growth" -> TrophyCategory.GROWTH
        "prestige" -> TrophyCategory.SPECIAL_COLLECTIONS
        else -> when (def.category) {
            AchievementCategory.FIRST_STEPS -> TrophyCategory.FIRST_STEPS
            AchievementCategory.CONSISTENCY -> TrophyCategory.CONSISTENCY
            AchievementCategory.DISCIPLINE -> TrophyCategory.DISCIPLINE
            AchievementCategory.BIG_GOALS -> TrophyCategory.GOALS
            AchievementCategory.SMALL_WINS, AchievementCategory.PERSONAL_MILESTONES -> TrophyCategory.GROWTH
            AchievementCategory.EXPLORATION -> TrophyCategory.PLANNING
            AchievementCategory.COLLECTING, AchievementCategory.EVOLUTION, AchievementCategory.SECRET -> TrophyCategory.SPECIAL_COLLECTIONS
            AchievementCategory.SPECIAL_CHALLENGES -> TrophyCategory.MONTHLY_CHALLENGES
        }
    }

    fun inCategory(category: TrophyCategory): List<AchievementDef> = AchievementCatalog.all.filter { category(it) == category }

    /** Experiencia total: los puntos ganados (marca máxima, nunca baja). Ya no se gastan: la tienda se retiró de la interfaz. */
    fun xp(state: AppState): Int = state.rewards.pointsEarned.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
}
