package es.ahorra.core

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Rc3AccountsEvolutionTest {

    private fun base(): AppState {
        var s = AppState(goals = listOf(goal("g1", 100_000), goal("g2", 50_000), goal("g3", 20_000, currency = "USD")))
        s = Ledger.addContribution(s, contribution("c1", 10_000, TODAY.minusDays(1), "g1"), TODAY).okState()
        s = Ledger.addContribution(s, contribution("c2", 5_000, TODAY, "g2"), TODAY).okState()
        s = Ledger.addContribution(s, contribution("c3", 700, TODAY, "g3"), TODAY).okState()
        return s
    }

    private fun totalsByCurrency(s: AppState) = Accounts.summaries(s).groupBy { it.currencyCode }.mapValues { (_, v) -> v.sumOf { it.savedMinor } }
    private fun general(s: AppState) = Summary.byCurrency(s).associate { it.currencyCode to it.savedMinor }

    @Test
    fun withoutAccountsEverythingIsGeneralAndMatchesSummary() {
        val s = base()
        assertEquals(general(s), totalsByCurrency(s))
        assertTrue(Accounts.summaries(s).all { it.account == null })
    }

    @Test
    fun assigningGoalsNeverDuplicatesOrLosesMoney() {
        var s = base()
        s = Accounts.create(s, Account("a1", "Viajes", "EUR", "plane")).okState()
        s = Accounts.assignGoal(s, "g1", "a1").okState()
        assertEquals(general(s), totalsByCurrency(s))
        val a1 = Accounts.summaries(s).first { it.account?.id == "a1" }
        assertEquals(10_000, a1.savedMinor)
        assertEquals(100_000, a1.targetMinor)
        assertEquals(1000, a1.progressBasisPoints)
        val gen = Accounts.summaries(s).first { it.account == null && it.currencyCode == "EUR" }
        assertEquals(5_000, gen.savedMinor)
        // Una contribución nueva se refleja en el espacio sin tocar nada más.
        s = Ledger.addContribution(s, contribution("c4", 250, TODAY, "g1"), TODAY).okState()
        assertEquals(general(s), totalsByCurrency(s))
        assertEquals(10_250, Accounts.summaries(s).first { it.account?.id == "a1" }.savedMinor)
    }

    @Test
    fun ownTargetOverridesGoalSumAndEmptyAccountHasNoProgress() {
        var s = Accounts.create(base(), Account("a1", "Emergencias", "EUR", targetMinor = 40_000)).okState()
        s = Accounts.create(s, Account("a2", "Vacío", "EUR")).okState()
        s = Accounts.assignGoal(s, "g2", "a1").okState()
        assertEquals(40_000, Accounts.summaries(s).first { it.account?.id == "a1" }.targetMinor)
        val empty = Accounts.summaries(s).first { it.account?.id == "a2" }
        assertEquals(0, empty.savedMinor); assertNull(empty.targetMinor); assertNull(empty.progressBasisPoints)
    }

    @Test
    fun deletingAnAccountKeepsGoalsAndContributions() {
        var s = Accounts.create(base(), Account("a1", "Viajes", "EUR")).okState()
        s = Accounts.assignGoal(s, "g1", "a1").okState()
        val before = general(s)
        val d = Accounts.delete(s, "a1").okState()
        assertTrue(d.accounts.isEmpty())
        assertNull(d.goals.first { it.id == "g1" }.accountId)
        assertEquals(s.contributions, d.contributions)
        assertEquals(before, totalsByCurrency(d))
        assertFalse((Accounts.delete(d, "a1") as LedgerResult.Ok).changed)
    }

    @Test
    fun currencyMismatchAndInvalidInputAreRejected() {
        var s = Accounts.create(base(), Account("a1", "Viajes", "EUR")).okState()
        assertEquals(Reason.CURRENCY_MISMATCH, (Accounts.assignGoal(s, "g3", "a1") as LedgerResult.Rejected).reason)
        assertEquals(Reason.UNKNOWN_ACCOUNT, (Accounts.assignGoal(s, "g1", "zz") as LedgerResult.Rejected).reason)
        assertEquals(Reason.UNKNOWN_GOAL, (Accounts.assignGoal(s, "nope", "a1") as LedgerResult.Rejected).reason)
        assertTrue(Accounts.create(s, Account("b", "  ", "EUR")) is LedgerResult.Rejected)
        assertTrue(Accounts.create(s, Account("b", "x", "EU")) is LedgerResult.Rejected)
        assertTrue(Accounts.create(s, Account("b", "x", "EUR", "icono_raro")) is LedgerResult.Rejected)
        assertTrue(Accounts.create(s, Account("b", "x", "EUR", targetMinor = 0)) is LedgerResult.Rejected)
        repeat(Limits.MAX_ACCOUNTS - 1) { s = Accounts.create(s, Account("n$it", "N$it", "EUR")).okState() }
        assertTrue(Accounts.create(s, Account("last", "Last", "EUR")) is LedgerResult.Rejected)
    }

    @Test
    fun updateEditsDetailsOnly() {
        var s = Accounts.create(base(), Account("a1", "Viajes", "EUR")).okState()
        s = Accounts.update(s, "a1", "  Vacaciones ", "sun", 80_000).okState()
        assertEquals(Account("a1", "Vacaciones", "EUR", "sun", 80_000), s.accounts[0])
        assertTrue(Accounts.update(s, "a1", "", "sun", null) is LedgerResult.Rejected)
    }

    @Test
    fun movementsAreNewestFirstAndOnlyOfThatAccount() {
        var s = Accounts.create(base(), Account("a1", "Viajes", "EUR")).okState()
        s = Accounts.assignGoal(s, "g1", "a1").okState()
        s = Ledger.addContribution(s, contribution("c9", 1, TODAY, "g1"), TODAY).okState()
        val m = Accounts.movements(s, listOf("g1"))
        assertEquals(listOf("c9", "c1"), m.map { it.contribution.id })
    }

    @Test
    fun importRejectsBrokenAccountReferencesAndAcceptsGoodOnes() {
        var s = Accounts.create(base(), Account("a1", "Viajes", "EUR")).okState()
        s = Accounts.assignGoal(s, "g1", "a1").okState()
        assertNotNull(Ledger.sanitizeImport(s, TODAY))
        val ghost = s.copy(goals = s.goals.map { if (it.id == "g2") it.copy(accountId = "ghost") else it })
        assertNull(Ledger.sanitizeImport(ghost, TODAY))
        val wrongCurrency = s.copy(goals = s.goals.map { if (it.id == "g3") it.copy(accountId = "a1") else it })
        assertNull(Ledger.sanitizeImport(wrongCurrency, TODAY))
        assertNull(Ledger.sanitizeImport(s.copy(accounts = s.accounts + s.accounts), TODAY))
    }

    @Test
    fun v3FileMigratesToV4WithoutTouchingMoney() {
        val v3 = base().copy(version = 3)
        val up = assertNotNull(Migrations.upgrade(v3, TODAY))
        assertEquals(4, up.version)
        assertEquals(v3.goals, up.goals); assertEquals(v3.contributions, up.contributions)
        assertTrue(up.accounts.isEmpty())
        assertEquals(up, Migrations.upgrade(up, TODAY))
    }

    // ---- Evolución ----------------------------------------------------------------------------------

    @Test
    fun emptyStateHasNoDataForEveryRange() {
        for (r in EvolutionRange.entries) {
            val e = EvolutionCalc.build(AppState(goals = listOf(goal())), "EUR", r, TODAY)
            assertFalse(e.hasData); assertTrue(e.points.isEmpty()); assertEquals(0, e.totalMinor)
        }
    }

    @Test
    fun pointCountsPerRange() {
        val s = base()
        assertEquals(7, EvolutionCalc.build(s, "EUR", EvolutionRange.WEEK, TODAY).points.size)
        assertEquals(30, EvolutionCalc.build(s, "EUR", EvolutionRange.MONTH, TODAY).points.size)
        assertEquals(26, EvolutionCalc.build(s, "EUR", EvolutionRange.SIX_MONTHS, TODAY).points.size)
        assertEquals(12, EvolutionCalc.build(s, "EUR", EvolutionRange.YEAR, TODAY).points.size)
        assertEquals(1, EvolutionCalc.build(s, "EUR", EvolutionRange.ALL, TODAY).points.size)
    }

    @Test
    fun cumulativeIsMonotoneAndEndsAtTotalForEveryRange() {
        val s = base()
        for (r in EvolutionRange.entries) {
            val e = EvolutionCalc.build(s, "EUR", r, TODAY)
            assertEquals(15_000, e.totalMinor, "$r")
            assertEquals(e.totalMinor, e.points.last().cumulativeMinor, "$r")
            assertEquals(e.points.map { it.cumulativeMinor }.sorted(), e.points.map { it.cumulativeMinor }, "$r")
            // El acumulado nunca baja de lo que ya había antes de la ventana + lo aportado en ella.
            assertEquals(e.points.first().cumulativeMinor - e.points.first().contributedMinor + e.periodMinor, e.totalMinor, "$r")
        }
    }

    @Test
    fun currenciesAreNeverMixed() {
        val s = base()
        assertEquals(700, EvolutionCalc.build(s, "USD", EvolutionRange.MONTH, TODAY).totalMinor)
        assertEquals(15_000, EvolutionCalc.build(s, "EUR", EvolutionRange.MONTH, TODAY).totalMinor)
    }

    @Test
    fun oldContributionsAreBaselineNotPeriodAndPreviousPeriodComparesFairly() {
        var s = AppState(goals = listOf(goal("g1", 1_000_000)))
        s = Ledger.addContribution(s, contribution("old", 40_000, TODAY.minusDays(200), "g1"), TODAY).okState()
        s = Ledger.addContribution(s, contribution("p", 3_000, TODAY.minusDays(10), "g1"), TODAY).okState()
        s = Ledger.addContribution(s, contribution("n", 1_000, TODAY.minusDays(2), "g1"), TODAY).okState()
        val w = EvolutionCalc.build(s, "EUR", EvolutionRange.WEEK, TODAY)
        assertEquals(1_000, w.periodMinor); assertEquals(3_000, w.previousPeriodMinor)
        // Base previa a la ventana: 40.000 (hace 200 días) + 3.000 (hace 10 días); el primer día de la ventana no aporta.
        assertEquals(43_000, w.points.first().cumulativeMinor)
        assertEquals(44_000, w.totalMinor)
    }

    @Test
    fun allRangeStartsAtFirstContributionMonthAndHasNoPrevious() {
        var s = AppState(goals = listOf(goal("g1", 1_000_000)))
        s = Ledger.addContribution(s, contribution("a", 100, LocalDate.of(2025, 11, 20), "g1"), TODAY).okState()
        s = Ledger.addContribution(s, contribution("b", 200, TODAY, "g1"), TODAY).okState()
        val e = EvolutionCalc.build(s, "EUR", EvolutionRange.ALL, TODAY)
        assertEquals(LocalDate.of(2025, 11, 1), e.points.first().start)
        assertEquals(5, e.points.size)
        assertNull(e.previousPeriodMinor)
        assertEquals(300, e.totalMinor)
    }
}
