package es.ahorra.core

import java.time.LocalDate

/** Resumen de un espacio. [account] es null para el espacio virtual "Ahorro general" (objetivos sin espacio). */
data class AccountSummary(
    val account: Account?,
    val currencyCode: String,
    val savedMinor: Long,
    /** Objetivo del espacio: el propio si lo tiene; si no, la suma de los objetivos que contiene (null si no hay ninguno). */
    val targetMinor: Long?,
    val goalIds: List<String>,
) {
    val progressBasisPoints: Int? get() = targetMinor?.takeIf { it > 0 }?.let { PlanCalculator.progressBasisPoints(savedMinor, it) }
}

data class AccountMovement(val contribution: Contribution, val goalName: String)

/**
 * GOMV Accounts: espacios VIRTUALES de organización. Regla de oro: un objetivo pertenece a un único espacio y un espacio
 * no guarda dinero, así que la suma de los espacios == el total registrado (por moneda), sin duplicar ni perder nada.
 */
object Accounts {

    fun validate(state: AppState): Boolean {
        if (state.accounts.size > Limits.MAX_ACCOUNTS) return false
        if (state.accounts.map { it.id }.toSet().size != state.accounts.size) return false
        for (a in state.accounts) {
            if (a.id.isBlank() || a.id.length > 64) return false
            if (a.name.trim().isEmpty() || a.name.trim().length > Limits.MAX_NAME) return false
            if (!GoalIcons.isValid(a.icon)) return false
            if (!MoneyMath.isValidCurrency(a.currencyCode)) return false
            if (a.targetMinor != null && (a.targetMinor <= 0 || a.targetMinor > Limits.MAX_TARGET_MINOR)) return false
        }
        val byId = state.accounts.associateBy { it.id }
        return state.goals.all { g -> g.accountId == null || byId[g.accountId]?.currencyCode == g.currencyCode }
    }

    fun create(state: AppState, account: Account): LedgerResult {
        if (state.accounts.any { it.id == account.id }) return LedgerResult.Ok(state, changed = false)
        if (state.accounts.size >= Limits.MAX_ACCOUNTS) return LedgerResult.Rejected(Reason.LIMIT_REACHED)
        val clean = account.copy(name = account.name.trim())
        if (clean.name.isEmpty() || clean.name.length > Limits.MAX_NAME) return LedgerResult.Rejected(Reason.INVALID_NAME)
        if (!GoalIcons.isValid(clean.icon)) return LedgerResult.Rejected(Reason.INVALID_ICON)
        if (!MoneyMath.isValidCurrency(clean.currencyCode)) return LedgerResult.Rejected(Reason.INVALID_CURRENCY)
        if (clean.targetMinor != null && (clean.targetMinor <= 0 || clean.targetMinor > Limits.MAX_TARGET_MINOR)) {
            return LedgerResult.Rejected(Reason.INVALID_TARGET)
        }
        return LedgerResult.Ok(state.copy(accounts = state.accounts + clean))
    }

    /** Cambia nombre, icono y objetivo opcional. La moneda no cambia (los objetivos ya asignados dependen de ella). */
    fun update(state: AppState, id: String, name: String, icon: String, targetMinor: Long?): LedgerResult {
        val acc = state.accounts.firstOrNull { it.id == id } ?: return LedgerResult.Rejected(Reason.UNKNOWN_ACCOUNT)
        val n = name.trim()
        if (n.isEmpty() || n.length > Limits.MAX_NAME) return LedgerResult.Rejected(Reason.INVALID_NAME)
        if (!GoalIcons.isValid(icon)) return LedgerResult.Rejected(Reason.INVALID_ICON)
        if (targetMinor != null && (targetMinor <= 0 || targetMinor > Limits.MAX_TARGET_MINOR)) return LedgerResult.Rejected(Reason.INVALID_TARGET)
        val next = acc.copy(name = n, icon = icon, targetMinor = targetMinor)
        if (next == acc) return LedgerResult.Ok(state, changed = false)
        return LedgerResult.Ok(state.copy(accounts = state.accounts.map { if (it.id == id) next else it }))
    }

    /**
     * Eliminación segura: el espacio desaparece, sus objetivos vuelven a "Ahorro general" y NO se toca ninguna aportación.
     * Por eso borrar un espacio nunca cambia el total ahorrado.
     */
    fun delete(state: AppState, id: String): LedgerResult {
        if (state.accounts.none { it.id == id }) return LedgerResult.Ok(state, changed = false)
        return LedgerResult.Ok(
            state.copy(
                accounts = state.accounts.filterNot { it.id == id },
                goals = state.goals.map { if (it.accountId == id) it.copy(accountId = null) else it },
            ),
        )
    }

    /** Asigna un objetivo a un espacio (o a "Ahorro general" con null). Solo si la moneda coincide. */
    fun assignGoal(state: AppState, goalId: String, accountId: String?): LedgerResult {
        val goal = state.goals.firstOrNull { it.id == goalId } ?: return LedgerResult.Rejected(Reason.UNKNOWN_GOAL)
        if (goal.accountId == accountId) return LedgerResult.Ok(state, changed = false)
        if (accountId != null) {
            val acc = state.accounts.firstOrNull { it.id == accountId } ?: return LedgerResult.Rejected(Reason.UNKNOWN_ACCOUNT)
            if (acc.currencyCode != goal.currencyCode) return LedgerResult.Rejected(Reason.CURRENCY_MISMATCH)
        }
        return LedgerResult.Ok(state.copy(goals = state.goals.map { if (it.id == goalId) it.copy(accountId = accountId) else it }))
    }

    /**
     * Espacios con su importe, por moneda. Incluye un "Ahorro general" virtual por cada moneda que tenga objetivos sin
     * espacio. Los objetivos archivados cuentan igual (su dinero sigue registrado), así que la suma cuadra con [Summary].
     */
    fun summaries(state: AppState): List<AccountSummary> {
        val explicit = state.accounts.map { a ->
            val goals = state.goals.filter { it.accountId == a.id }
            AccountSummary(
                a, a.currencyCode, goals.sumOf { Ledger.savedMinor(state, it.id) },
                a.targetMinor ?: goals.sumOf { it.targetMinor }.takeIf { goals.isNotEmpty() }, goals.map { it.id },
            )
        }
        val general = state.goals.filter { it.accountId == null }.groupBy { it.currencyCode }.map { (code, goals) ->
            AccountSummary(null, code, goals.sumOf { Ledger.savedMinor(state, it.id) }, goals.sumOf { it.targetMinor }, goals.map { it.id })
        }
        return general + explicit
    }

    /** Movimientos (aportaciones) de los objetivos de un espacio, del más reciente al más antiguo. */
    fun movements(state: AppState, goalIds: Collection<String>, limit: Int = Int.MAX_VALUE): List<AccountMovement> {
        val names = state.goals.associate { it.id to it.name }
        return state.contributions.filter { it.goalId in goalIds }
            .sortedWith(compareByDescending<Contribution> { it.date }.thenByDescending { it.id })
            .take(limit).map { AccountMovement(it, names[it.goalId].orEmpty()) }
    }
}
