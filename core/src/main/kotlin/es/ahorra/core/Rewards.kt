package es.ahorra.core

import java.time.LocalDate

enum class RewardSlot { THEME, FRAME, SCENE, EFFECT, ACCESSORY }

/** Elemento cosmético de la tienda. Nunca da ventaja financiera, de logros ni de evolución. */
data class RewardItem(val id: String, val slot: RewardSlot, val cost: Int)

object RewardCatalog {
    val items: List<RewardItem> = listOf(
        RewardItem("theme_aurora", RewardSlot.THEME, 120),
        RewardItem("theme_graphite", RewardSlot.THEME, 120),
        RewardItem("theme_dusk", RewardSlot.THEME, 200),
        RewardItem("frame_thin", RewardSlot.FRAME, 60),
        RewardItem("frame_double", RewardSlot.FRAME, 100),
        RewardItem("frame_emerald", RewardSlot.FRAME, 150),
        RewardItem("frame_halo", RewardSlot.FRAME, 300),
        RewardItem("scene_meadow", RewardSlot.SCENE, 150),
        RewardItem("scene_night", RewardSlot.SCENE, 150),
        RewardItem("scene_dunes", RewardSlot.SCENE, 200),
        RewardItem("scene_reef", RewardSlot.SCENE, 250),
        RewardItem("scene_peak", RewardSlot.SCENE, 300),
        RewardItem("scene_aurora", RewardSlot.SCENE, 400),
        RewardItem("fx_soft_confetti", RewardSlot.EFFECT, 100),
        RewardItem("fx_sparkle", RewardSlot.EFFECT, 200),
        RewardItem("fx_glow", RewardSlot.EFFECT, 300),
        RewardItem("acc_scarf", RewardSlot.ACCESSORY, 80),
        RewardItem("acc_glasses", RewardSlot.ACCESSORY, 80),
        RewardItem("acc_hat", RewardSlot.ACCESSORY, 120),
        RewardItem("acc_cape", RewardSlot.ACCESSORY, 250),
        RewardItem("acc_crown", RewardSlot.ACCESSORY, 500),
    )
    private val byId = items.associateBy { it.id }
    fun item(id: String): RewardItem? = byId[id]
}

/**
 * Economía virtual interna ("Reward Studio"). Reglas:
 *  - Los puntos NO son dinero: no se retiran, no se convierten, no se compran con dinero real.
 *  - Sin azar, sin cajas de botín, sin compras. Ningún logro esencial depende de la tienda.
 *  - [sync] es idempotente y monótono: ejecutarlo dos veces no cambia nada y los puntos ganados nunca bajan.
 *  - Un canje se identifica por [Purchase.transactionId]: reintentos y dobles toques no duplican ni cobran dos veces.
 */
object Rewards {
    const val POINTS_PER_ACTIVE_DAY = 3
    const val POINTS_PER_MILESTONE = 10
    const val POINTS_PER_GOAL_COMPLETED = 100
    const val POINTS_PER_STREAK_MONTH = 10
    const val POINTS_PER_CHALLENGE = 25
    const val POINTS_PER_FORM_DISCOVERED = 8

    /** Puntos que corresponden al estado actual, sin tener en cuenta la marca de agua. */
    fun derivedPoints(state: AppState): Long {
        val r = state.rewards
        val days = state.contributions.map { it.date }.toSet().size.toLong() * POINTS_PER_ACTIVE_DAY
        val milestones = r.milestones.size.toLong() * POINTS_PER_MILESTONE
        val completed = r.milestones.count { it.bps == Milestones.COMPLETE }.toLong() * POINTS_PER_GOAL_COMPLETED
        val challenges = Challenges.completedCount(state).toLong() * POINTS_PER_CHALLENGE
        val forms = state.collection.toSet().size.toLong() * POINTS_PER_FORM_DISCOVERED
        val ach = r.achievements.sumOf { AchievementCatalog.def(it.id)?.rarity?.points ?: 0 }.toLong()
        return days + milestones + completed + challenges + forms + ach
    }

    fun spent(state: AppState): Long = state.rewards.purchases.sumOf { it.cost.toLong() }

    /** Saldo disponible (nunca negativo). */
    fun balance(state: AppState): Long = (state.rewards.pointsEarned - spent(state)).coerceAtLeast(0L)

    /**
     * Registra hitos y logros nuevos (con su fecha) y sube la marca de agua de puntos. No quita nada.
     * Los puntos por racha se añaden aquí porque dependen de la fecha de hoy.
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
        val newAchievements = AchievementCatalog.satisfied(withMilestones, today)
            .filter { it !in have }
            .sorted()
            .map { AchievementRecord(it, today) }
        val withAchievements = if (newAchievements.isEmpty()) withMilestones else
            withMilestones.copy(rewards = withMilestones.rewards.copy(achievements = withMilestones.rewards.achievements + newAchievements))

        val streakPoints = Gamification.streak(withAchievements, today).best.toLong() * POINTS_PER_STREAK_MONTH
        val points = derivedPoints(withAchievements) + streakPoints
        val earned = maxOf(withAchievements.rewards.pointsEarned, points)
        return if (earned == withAchievements.rewards.pointsEarned) withAchievements else
            withAchievements.copy(rewards = withAchievements.rewards.copy(pointsEarned = earned))
    }

    /** Canjea un elemento con puntos. Idempotente por [transactionId]; no permite tener dos veces el mismo elemento. */
    fun redeem(state: AppState, itemId: String, transactionId: String, today: LocalDate): LedgerResult {
        val item = RewardCatalog.item(itemId) ?: return LedgerResult.Rejected(Reason.UNKNOWN_ITEM)
        if (transactionId.isBlank() || transactionId.length > Limits.MAX_PROFILE_ID) return LedgerResult.Rejected(Reason.INVALID_AMOUNT)
        val synced = sync(state, today)
        val r = synced.rewards
        if (r.purchases.any { it.transactionId == transactionId }) return LedgerResult.Ok(state, changed = false)
        if (r.purchases.any { it.itemId == itemId }) return LedgerResult.Rejected(Reason.ALREADY_OWNED)
        if (r.purchases.size >= Limits.MAX_PURCHASES) return LedgerResult.Rejected(Reason.LIMIT_REACHED)
        if (balance(synced) < item.cost) return LedgerResult.Rejected(Reason.INSUFFICIENT_POINTS)
        val purchase = Purchase(transactionId, itemId, item.cost, today)
        return LedgerResult.Ok(synced.copy(rewards = r.copy(purchases = r.purchases + purchase)))
    }

    fun owns(state: AppState, itemId: String): Boolean = state.rewards.purchases.any { it.itemId == itemId }

    /** Equipa un elemento ya comprado (uno por tipo: sustituye al anterior del mismo tipo). */
    fun equip(state: AppState, itemId: String): LedgerResult {
        val item = RewardCatalog.item(itemId) ?: return LedgerResult.Rejected(Reason.UNKNOWN_ITEM)
        if (!owns(state, itemId)) return LedgerResult.Rejected(Reason.NOT_OWNED)
        val r = state.rewards
        if (itemId in r.equipped) return LedgerResult.Ok(state, changed = false)
        val kept = r.equipped.filter { RewardCatalog.item(it)?.slot != item.slot }
        return LedgerResult.Ok(state.copy(rewards = r.copy(equipped = kept + itemId)))
    }

    fun unequip(state: AppState, itemId: String): LedgerResult {
        val r = state.rewards
        if (itemId !in r.equipped) return LedgerResult.Ok(state, changed = false)
        return LedgerResult.Ok(state.copy(rewards = r.copy(equipped = r.equipped - itemId)))
    }

    /** Validación estricta de [RewardState] para importaciones: false si algo no cuadra. */
    fun validate(r: RewardState, today: LocalDate): Boolean {
        if (r.pointsEarned < 0 || r.pointsEarned > 1_000_000_000L) return false
        if (r.purchases.size > Limits.MAX_PURCHASES) return false
        if (r.purchases.map { it.transactionId }.toSet().size != r.purchases.size) return false
        if (r.purchases.map { it.itemId }.toSet().size != r.purchases.size) return false
        for (p in r.purchases) {
            val item = RewardCatalog.item(p.itemId) ?: return false
            if (p.cost != item.cost || p.date.isAfter(today) || p.date.isBefore(Limits.MIN_DATE)) return false
        }
        val owned = r.purchases.map { it.itemId }.toSet()
        if (r.equipped.any { it !in owned } || r.equipped.toSet().size != r.equipped.size) return false
        if (r.purchases.sumOf { it.cost.toLong() } > r.pointsEarned) return false
        if (r.achievements.size > AchievementCatalog.all.size) return false
        if (r.achievements.map { it.id }.toSet().size != r.achievements.size) return false
        if (r.achievements.any { !AchievementCatalog.isKnown(it.id) || it.date.isAfter(today) || it.date.isBefore(Limits.MIN_DATE) }) return false
        if (r.milestones.size > Limits.MAX_GOALS * (Limits.MAX_MILESTONES + 1)) return false
        if (r.milestones.map { it.goalId to it.bps }.toSet().size != r.milestones.size) return false
        if (r.milestones.any { it.bps !in 1..Milestones.COMPLETE || it.goalId.length > 64 || it.date.isAfter(today) }) return false
        return true
    }
}
