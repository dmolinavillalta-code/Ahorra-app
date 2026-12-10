package es.ahorra.core

import java.time.LocalDate
import java.time.YearMonth

enum class Reason {
    INVALID_NAME, INVALID_TARGET, INVALID_MONTHS, INVALID_DAY, INVALID_CURRENCY,
    INVALID_AMOUNT, INVALID_DATE, INVALID_SETTINGS, UNKNOWN_GOAL, GOAL_COMPLETED,
    LIMIT_REACHED, NOT_READY, STORAGE_ERROR, INVALID_ICON, INVALID_CHALLENGE, INVALID_PET_NAME, INVALID_FRIEND,
    UNKNOWN_ITEM, ALREADY_OWNED, NOT_OWNED, INSUFFICIENT_POINTS, INVALID_MILESTONES, INVALID_DETAILS,
}

sealed interface LedgerResult {
    /** [changed] = false cuando la operación ya estaba aplicada (idempotencia: doble toque, reintentos). */
    data class Ok(val state: AppState, val changed: Boolean = true) : LedgerResult
    data class Rejected(val reason: Reason) : LedgerResult
}

/**
 * Reglas de negocio puras (sin Android, sin E/S): cada operación recibe un estado y devuelve otro.
 * Nada aquí mueve dinero; solo registra lo que la persona confirma.
 */
object Ledger {

    fun savedMinor(state: AppState, goalId: String): Long =
        state.contributions.asSequence().filter { it.goalId == goalId }.sumOf { it.amountMinor }

    fun createGoal(state: AppState, goal: Goal, today: LocalDate = LocalDate.now()): LedgerResult {
        if (state.goals.any { it.id == goal.id }) return LedgerResult.Ok(state, changed = false)
        if (state.goals.size >= Limits.MAX_GOALS) return LedgerResult.Rejected(Reason.LIMIT_REACHED)
        validateGoalFields(goal.name, goal.targetMinor, goal.currencyCode, goal.months, goal.paymentDay)
            ?.let { return LedgerResult.Rejected(it) }
        if (!GoalIcons.isValid(goal.icon)) return LedgerResult.Rejected(Reason.INVALID_ICON)
        if (!validPetName(goal.petName)) return LedgerResult.Rejected(Reason.INVALID_PET_NAME)
        if (!validDetails(goal.description, goal.notes)) return LedgerResult.Rejected(Reason.INVALID_DETAILS)
        if (!Milestones.isValid(goal.milestonesBps)) return LedgerResult.Rejected(Reason.INVALID_MILESTONES)
        val clean = goal.copy(
            name = goal.name.trim(),
            petName = goal.petName.trim(),
            petSpecies = Pets.speciesForNewGoal(state).id,
            petStage = 0,
            planBaseSavedMinor = 0,
            status = GoalStatus.ACTIVE,
            pausedSince = null,
            pausedMonths = emptyList(),
            description = goal.description.trim(),
            notes = goal.notes.trim(),
            archived = false,
            milestonesBps = goal.milestonesBps.sorted(),
        )
        return LedgerResult.Ok(Rewards.sync(Pets.discover(state.copy(goals = state.goals + clean)), today))
    }

    fun addContribution(state: AppState, contribution: Contribution, today: LocalDate): LedgerResult {
        if (state.contributions.any { it.id == contribution.id }) return LedgerResult.Ok(state, changed = false)
        val goal = state.goals.firstOrNull { it.id == contribution.goalId }
            ?: return LedgerResult.Rejected(Reason.UNKNOWN_GOAL)
        if (goal.status == GoalStatus.COMPLETED) return LedgerResult.Rejected(Reason.GOAL_COMPLETED)
        if (contribution.amountMinor <= 0 || contribution.amountMinor > Limits.MAX_CONTRIBUTION_MINOR) {
            return LedgerResult.Rejected(Reason.INVALID_AMOUNT)
        }
        // Dinero "ahorrado" = ya ocurrido: no se admiten fechas futuras.
        if (contribution.date.isAfter(today) || contribution.date.isBefore(Limits.MIN_DATE)) {
            return LedgerResult.Rejected(Reason.INVALID_DATE)
        }
        if (state.contributions.size >= Limits.MAX_CONTRIBUTIONS) return LedgerResult.Rejected(Reason.LIMIT_REACHED)
        val stored = contribution.copy(note = contribution.note.trim().take(Limits.MAX_NOTE))
        val next = Pets.discover(refreshStatus(state.copy(contributions = state.contributions + stored), goal.id))
        return LedgerResult.Ok(Rewards.sync(next, today))
    }

    fun removeContribution(state: AppState, contributionId: String, today: LocalDate = LocalDate.now()): LedgerResult {
        val existing = state.contributions.firstOrNull { it.id == contributionId }
            ?: return LedgerResult.Ok(state, changed = false)
        // Se registran antes los hitos, logros y puntos ya ganados: borrar una aportación nunca los quita.
        val synced = Rewards.sync(state, today)
        val next = synced.copy(contributions = synced.contributions.filterNot { it.id == contributionId })
        return LedgerResult.Ok(refreshStatus(next, existing.goalId))
    }

    /** Cambia objetivo, plazo o día: el plan se recalcula desde hoy sobre lo que falta. */
    fun updatePlan(
        state: AppState,
        goalId: String,
        name: String,
        targetMinor: Long,
        months: Int,
        paymentDay: Int,
        today: LocalDate,
        icon: String? = null,
    ): LedgerResult {
        val goal = state.goals.firstOrNull { it.id == goalId } ?: return LedgerResult.Rejected(Reason.UNKNOWN_GOAL)
        validateGoalFields(name, targetMinor, goal.currencyCode, months, paymentDay)
            ?.let { return LedgerResult.Rejected(it) }
        if (icon != null && !GoalIcons.isValid(icon)) return LedgerResult.Rejected(Reason.INVALID_ICON)
        val saved = savedMinor(state, goalId)
        val updated = goal.copy(
            name = name.trim(),
            icon = icon ?: goal.icon,
            targetMinor = targetMinor,
            months = months,
            paymentDay = paymentDay,
            startDate = today,
            planBaseSavedMinor = saved,
            status = when {
                saved >= targetMinor -> GoalStatus.COMPLETED
                goal.status == GoalStatus.PAUSED -> GoalStatus.PAUSED
                else -> GoalStatus.ACTIVE
            },
        )
        return LedgerResult.Ok(replaceGoal(state, updated))
    }

    fun pauseGoal(state: AppState, goalId: String, today: LocalDate): LedgerResult {
        val goal = state.goals.firstOrNull { it.id == goalId } ?: return LedgerResult.Rejected(Reason.UNKNOWN_GOAL)
        return when (goal.status) {
            GoalStatus.PAUSED -> LedgerResult.Ok(state, changed = false)
            GoalStatus.COMPLETED -> LedgerResult.Rejected(Reason.GOAL_COMPLETED)
            GoalStatus.ACTIVE -> LedgerResult.Ok(
                replaceGoal(state, goal.copy(status = GoalStatus.PAUSED, pausedSince = today)),
            )
        }
    }

    /** Al reanudar, las cuotas aún sin cubrir se reparten desde hoy: el plazo se desplaza, no se castiga. */
    fun resumeGoal(state: AppState, goalId: String, today: LocalDate): LedgerResult {
        val goal = state.goals.firstOrNull { it.id == goalId } ?: return LedgerResult.Rejected(Reason.UNKNOWN_GOAL)
        if (goal.status == GoalStatus.COMPLETED) return LedgerResult.Rejected(Reason.GOAL_COMPLETED)
        if (goal.status == GoalStatus.ACTIVE) return LedgerResult.Ok(state, changed = false)
        val saved = savedMinor(state, goalId)
        val since = goal.pausedSince ?: today
        val newPaused = (goal.pausedMonths + monthsBetween(YearMonth.from(since), YearMonth.from(today)))
            .distinct().sorted()
        val remainingInstallments = PlanCalculator.unpaidInstallments(goal, saved).coerceAtLeast(1)
        val resumed = goal.copy(
            status = GoalStatus.ACTIVE,
            pausedSince = null,
            pausedMonths = newPaused,
            startDate = today,
            planBaseSavedMinor = saved,
            months = remainingInstallments,
        )
        return LedgerResult.Ok(replaceGoal(state, resumed))
    }

    fun deleteGoal(state: AppState, goalId: String, today: LocalDate = LocalDate.now()): LedgerResult {
        if (state.goals.none { it.id == goalId }) return LedgerResult.Ok(state, changed = false)
        // Lo ganado (puntos, logros, hitos) se registra antes de borrar: eliminar un objetivo no quita recompensas.
        val synced = Rewards.sync(state, today)
        return LedgerResult.Ok(
            synced.copy(
                goals = synced.goals.filterNot { it.id == goalId },
                contributions = synced.contributions.filterNot { it.goalId == goalId },
            ),
        )
    }

    /**
     * Cambia los datos descriptivos de un objetivo (v2). NO toca importe, fechas, plan ni aportaciones:
     * el historial queda exactamente igual.
     */
    fun updateDetails(
        state: AppState,
        goalId: String,
        category: GoalCategory,
        priority: GoalPriority,
        description: String,
        notes: String,
        milestonesBps: List<Int>,
        today: LocalDate = LocalDate.now(),
    ): LedgerResult {
        val goal = state.goals.firstOrNull { it.id == goalId } ?: return LedgerResult.Rejected(Reason.UNKNOWN_GOAL)
        if (!validDetails(description, notes)) return LedgerResult.Rejected(Reason.INVALID_DETAILS)
        if (!Milestones.isValid(milestonesBps)) return LedgerResult.Rejected(Reason.INVALID_MILESTONES)
        val updated = goal.copy(
            category = category, priority = priority, description = description.trim(), notes = notes.trim(),
            milestonesBps = milestonesBps.sorted(),
        )
        if (updated == goal) return LedgerResult.Ok(state, changed = false)
        return LedgerResult.Ok(Rewards.sync(replaceGoal(state, updated), today))
    }

    /** Archiva o desarchiva un objetivo: solo cambia la visibilidad. Aportaciones, criatura e historial se conservan. */
    fun setArchived(state: AppState, goalId: String, archived: Boolean, today: LocalDate = LocalDate.now()): LedgerResult {
        val goal = state.goals.firstOrNull { it.id == goalId } ?: return LedgerResult.Rejected(Reason.UNKNOWN_GOAL)
        if (goal.archived == archived) return LedgerResult.Ok(state, changed = false)
        return LedgerResult.Ok(Rewards.sync(replaceGoal(state, goal.copy(archived = archived)), today))
    }

    private fun validDetails(description: String, notes: String): Boolean =
        description.trim().length <= Limits.MAX_DESCRIPTION && notes.trim().length <= Limits.MAX_GOAL_NOTES &&
            description.none { it.isISOControl() && it != '\n' } && notes.none { it.isISOControl() && it != '\n' }

    fun renamePet(state: AppState, goalId: String, petName: String): LedgerResult {
        val goal = state.goals.firstOrNull { it.id == goalId } ?: return LedgerResult.Rejected(Reason.UNKNOWN_GOAL)
        if (!validPetName(petName)) return LedgerResult.Rejected(Reason.INVALID_PET_NAME)
        if (goal.petName == petName.trim()) return LedgerResult.Ok(state, changed = false)
        return LedgerResult.Ok(replaceGoal(state, goal.copy(petName = petName.trim())))
    }

    /** Guarda (o actualiza) la tarjeta de un amigo. La misma persona (mismo profileId) nunca se duplica. */
    fun addFriend(state: AppState, card: FriendCard, today: LocalDate): LedgerResult {
        val clean = Friends.sanitize(card, today) ?: return LedgerResult.Rejected(Reason.INVALID_FRIEND)
        if (clean.profileId == state.settings.profileId) return LedgerResult.Rejected(Reason.INVALID_FRIEND)
        val others = state.friends.filterNot { it.profileId == clean.profileId }
        if (others.size >= Limits.MAX_FRIENDS) return LedgerResult.Rejected(Reason.LIMIT_REACHED)
        if (state.friends.any { it == clean }) return LedgerResult.Ok(state, changed = false)
        return LedgerResult.Ok(state.copy(friends = others + clean))
    }

    fun removeFriend(state: AppState, profileId: String): LedgerResult {
        if (state.friends.none { it.profileId == profileId }) return LedgerResult.Ok(state, changed = false)
        return LedgerResult.Ok(state.copy(friends = state.friends.filterNot { it.profileId == profileId }))
    }

    private fun validPetName(name: String): Boolean =
        name.trim().length <= Limits.MAX_PET_NAME && name.none { it.isISOControl() }

    fun updateSettings(state: AppState, requested: Settings): LedgerResult {
        val settings = requested.copy(displayName = requested.displayName.trim())
        if (settings == state.settings) return LedgerResult.Ok(state, changed = false)
        val level = Gamification.level(state.contributions.size).number
        if (settings.reminderHour !in 0..23 ||
            settings.accent.unlockLevel > level ||
            settings.displayName.length > Limits.MAX_DISPLAY_NAME ||
            settings.profileId.length > Limits.MAX_PROFILE_ID
        ) {
            return LedgerResult.Rejected(Reason.INVALID_SETTINGS)
        }
        return LedgerResult.Ok(state.copy(settings = settings))
    }

    /** Acepta un reto voluntario para el mes de [today]. Aceptarlo dos veces no hace nada. */
    fun acceptChallenge(state: AppState, challengeId: String, today: LocalDate): LedgerResult {
        if (ChallengeType.fromId(challengeId) == null) return LedgerResult.Rejected(Reason.INVALID_CHALLENGE)
        val entry = ActiveChallenge(challengeId, YearMonth.from(today).toString())
        if (entry in state.challenges) return LedgerResult.Ok(state, changed = false)
        if (state.challenges.size >= Limits.MAX_CHALLENGES) return LedgerResult.Rejected(Reason.LIMIT_REACHED)
        return LedgerResult.Ok(state.copy(challenges = state.challenges + entry))
    }

    /** Abandona un reto sin ninguna consecuencia. */
    fun dismissChallenge(state: AppState, challengeId: String, month: String): LedgerResult {
        val entry = ActiveChallenge(challengeId, month)
        if (entry !in state.challenges) return LedgerResult.Ok(state, changed = false)
        return LedgerResult.Ok(state.copy(challenges = state.challenges - entry))
    }

    /**
     * Valida un estado importado desde un archivo (que puede venir de otra app, estar corrupto o manipulado).
     * Devuelve null si algo no cuadra; nunca "arregla" datos en silencio.
     */
    fun sanitizeImport(rawCandidate: AppState, today: LocalDate): AppState? {
        // Copias de formato anterior se actualizan con migraciones versionadas; versiones futuras o inválidas se rechazan.
        val candidate = Migrations.upgrade(rawCandidate, today, sync = false) ?: return null
        if (candidate.goals.size > Limits.MAX_GOALS || candidate.contributions.size > Limits.MAX_CONTRIBUTIONS) return null
        if (candidate.goals.map { it.id }.toSet().size != candidate.goals.size) return null
        if (candidate.contributions.map { it.id }.toSet().size != candidate.contributions.size) return null
        for (g in candidate.goals) {
            if (g.id.isBlank() || g.id.length > 64) return null
            if (validateGoalFields(g.name, g.targetMinor, g.currencyCode, g.months, g.paymentDay) != null) return null
            if (g.planBaseSavedMinor < 0 || g.planBaseSavedMinor > Limits.MAX_TARGET_MINOR) return null
            if (!GoalIcons.isValid(g.icon)) return null
            if (!validPetName(g.petName)) return null
            if (!validDetails(g.description, g.notes) || !Milestones.isValid(g.milestonesBps)) return null
        }
        val goalIds = candidate.goals.map { it.id }.toSet()
        for (c in candidate.contributions) {
            if (c.id.isBlank() || c.id.length > 64) return null
            if (c.goalId !in goalIds) return null
            if (c.amountMinor <= 0 || c.amountMinor > Limits.MAX_CONTRIBUTION_MINOR) return null
            if (c.date.isAfter(today) || c.date.isBefore(Limits.MIN_DATE)) return null
            if (c.note.length > Limits.MAX_NOTE) return null
        }
        if (candidate.settings.reminderHour !in 0..23) return null
        if (candidate.settings.displayName.length > Limits.MAX_DISPLAY_NAME) return null
        if (candidate.challenges.size > Limits.MAX_CHALLENGES || candidate.challenges.toSet().size != candidate.challenges.size) return null
        for (ch in candidate.challenges) {
            if (ChallengeType.fromId(ch.challengeId) == null) return null
            if (runCatching { YearMonth.parse(ch.month) }.isFailure) return null
        }
        if (candidate.settings.profileId.length > Limits.MAX_PROFILE_ID) return null
        if (!Rewards.validate(candidate.rewards, today)) return null
        // Copias de versiones anteriores traen las 45 especies antiguas: pasan a la familia equivalente y la colección se recalcula.
        if (candidate.collection.size > Pets.allForms.size + 64) return null
        if (candidate.friends.size > Limits.MAX_FRIENDS) return null
        val friends = candidate.friends.map { Friends.sanitize(Friends.migrate(it), today) ?: return null }
        if (friends.map { it.profileId }.toSet().size != friends.size) return null
        // El estado de cada objetivo se recalcula a partir de sus aportaciones, no se confía en el archivo.
        val migrated = candidate.copy(
            collection = candidate.collection.mapNotNull(Pets::migrateCollectionId).distinct(),
            goals = candidate.goals.map { g ->
                g.copy(
                    petSpecies = if (g.petSpecies.isEmpty()) "" else Pets.migrateSpeciesId(g.petSpecies) ?: "",
                    petStage = g.petStage.coerceIn(0, Pets.STAGES - 1),
                )
            },
        )
        val discovered = Pets.discover(migrated.copy(friends = friends).let { c -> c.goals.fold(c) { acc, g -> refreshStatus(acc, g.id) } })
        return Rewards.sync(discovered, today)
    }

    private fun validateGoalFields(name: String, targetMinor: Long, currency: String, months: Int, day: Int): Reason? =
        when {
            name.trim().isEmpty() || name.trim().length > Limits.MAX_NAME -> Reason.INVALID_NAME
            targetMinor <= 0 || targetMinor > Limits.MAX_TARGET_MINOR -> Reason.INVALID_TARGET
            !MoneyMath.isValidCurrency(currency) -> Reason.INVALID_CURRENCY
            months !in 1..Limits.MAX_MONTHS -> Reason.INVALID_MONTHS
            day !in 1..31 -> Reason.INVALID_DAY
            else -> null
        }

    private fun replaceGoal(state: AppState, goal: Goal): AppState =
        state.copy(goals = state.goals.map { if (it.id == goal.id) goal else it })

    private fun refreshStatus(state: AppState, goalId: String): AppState {
        val goal = state.goals.firstOrNull { it.id == goalId } ?: return state
        val saved = savedMinor(state, goalId)
        val status = when {
            saved >= goal.targetMinor -> GoalStatus.COMPLETED
            goal.status == GoalStatus.COMPLETED -> GoalStatus.ACTIVE
            else -> goal.status
        }
        return if (status == goal.status) state else replaceGoal(state, goal.copy(status = status))
    }

    private fun monthsBetween(from: YearMonth, to: YearMonth): List<String> {
        val result = mutableListOf<String>()
        var m = from
        while (!m.isAfter(to)) {
            result.add(m.toString())
            m = m.plusMonths(1)
        }
        return result
    }
}
