package es.ahorra.core

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertNotNull

/** RC2: validación financiera y de trofeos. Todo son entradas manuales; nada aquí mueve dinero. */
class Rc2ValidationTest {

    private fun add(s: AppState, id: String, amt: Long, date: LocalDate = TODAY, kind: ContributionKind = ContributionKind.REGULAR) =
        Ledger.addContribution(s, contribution(id, amt, date, kind = kind), TODAY)

    @Test
    fun displayedProgressEqualsSumOfContributions() {
        var s = stateWith()
        val amounts = listOf(1L, 99, 10_000, 3_333, 7)
        amounts.forEachIndexed { i, a -> s = add(s, "c$i", a).okState() }
        assertEquals(amounts.sum(), Ledger.savedMinor(s, "g1"))
        assertEquals(amounts.sum(), s.contributions.sumOf { it.amountMinor })
    }

    @Test
    fun removingAContributionSubtractsExactlyThatAmount() {
        var s = stateWith()
        s = add(s, "a", 5_000).okState()
        s = add(s, "b", 2_500).okState()
        s = Ledger.removeContribution(s, "a", TODAY).okState()
        assertEquals(2_500, Ledger.savedMinor(s, "g1"))
    }

    @Test
    fun invalidAmountsAndDatesAreRejected() {
        val s = stateWith()
        assertTrue(add(s, "x", 0) is LedgerResult.Rejected)
        assertTrue(add(s, "x", -5) is LedgerResult.Rejected)
        assertTrue(add(s, "x", Limits.MAX_CONTRIBUTION_MINOR + 1) is LedgerResult.Rejected)
        assertTrue(add(s, "x", 100, TODAY.plusDays(1)) is LedgerResult.Rejected)
        assertTrue(Ledger.addContribution(s, contribution("x", 100, goalId = "nope"), TODAY) is LedgerResult.Rejected)
    }

    @Test
    fun duplicateContributionIdIsIgnoredNotDoubleCounted() {
        var s = add(stateWith(), "a", 1_000).okState()
        val again = add(s, "a", 1_000) as LedgerResult.Ok
        assertFalse(again.changed)
        assertEquals(1_000, Ledger.savedMinor(again.state, "g1"))
    }

    @Test
    fun reachingTargetCompletesAndBlocksFurtherContributions() {
        var s = stateWith(goal(target = 10_000))
        s = add(s, "a", 4_000).okState()
        assertEquals(GoalStatus.ACTIVE, s.goals[0].status)
        s = add(s, "b", 6_000, kind = ContributionKind.EXTRA).okState()
        assertEquals(GoalStatus.COMPLETED, s.goals[0].status)
        assertEquals(10_000, Ledger.savedMinor(s, "g1"))
        assertTrue(add(s, "c", 1).let { it is LedgerResult.Rejected })
    }

    @Test
    fun overshootingTargetKeepsExactSumAndCompletes() {
        var s = stateWith(goal(target = 10_000))
        s = add(s, "a", 12_345).okState()
        assertEquals(GoalStatus.COMPLETED, s.goals[0].status)
        assertEquals(12_345, Ledger.savedMinor(s, "g1"))
        assertEquals(10_000, PlanCalculator.progressBasisPoints(12_345, 10_000).let { it })
    }

    @Test
    fun percentagesAreClampedAndRoundedDown() {
        assertEquals(0, PlanCalculator.progressBasisPoints(0, 10_000))
        assertEquals(3_333, PlanCalculator.progressBasisPoints(1, 3))
        assertEquals(5_000, PlanCalculator.progressBasisPoints(5_000, 10_000))
        assertEquals(10_000, PlanCalculator.progressBasisPoints(10_000, 10_000))
    }

    @Test
    fun scheduleSumsExactlyToRemainingWithNoRoundingLoss() {
        for (target in listOf(100_000L, 99_999, 1, 100_001, 1_000_003)) {
            for (months in listOf(1, 3, 7, 12, 36)) {
                val plan = PlanCalculator.buildSchedule(target, LocalDate.of(2026, 1, 1), months, 31)
                assertEquals(target, plan.sumOf { it.amountMinor }, "target=$target months=$months")
                assertEquals(months, plan.size)
            }
        }
    }

    @Test
    fun paymentDay31FallsOnLastDayOfShortMonths() {
        val d = PlanCalculator.dueDates(LocalDate.of(2026, 1, 1), 3, 31)
        assertEquals(LocalDate.of(2026, 1, 31), d[0])
        assertEquals(LocalDate.of(2026, 2, 28), d[1])
        assertEquals(LocalDate.of(2026, 3, 31), d[2])
    }

    @Test
    fun pauseAndResumeKeepSavedAmountAndShiftThePlan() {
        var s = add(stateWith(goal(target = 120_000)), "a", 30_000).okState()
        s = Ledger.pauseGoal(s, "g1", TODAY).okState()
        assertEquals(GoalStatus.PAUSED, s.goals[0].status)
        val later = TODAY.plusMonths(2)
        s = Ledger.resumeGoal(s, "g1", later).okState()
        assertEquals(GoalStatus.ACTIVE, s.goals[0].status)
        assertEquals(30_000, Ledger.savedMinor(s, "g1"))
        assertEquals(30_000, s.goals[0].planBaseSavedMinor)
        assertNull(s.goals[0].pausedSince)
        // Pausar dos veces seguidas o reanudar un objetivo activo no cambia nada.
        assertFalse((Ledger.resumeGoal(s, "g1", later) as LedgerResult.Ok).changed)
    }

    @Test
    fun editingTheTargetNeverChangesContributions() {
        var s = add(stateWith(goal(target = 100_000)), "a", 40_000).okState()
        val before = Ledger.savedMinor(s, "g1")
        s = Ledger.updatePlan(s, "g1", "Móvil", 200_000, 10, 5, TODAY).okState()
        assertEquals(before, Ledger.savedMinor(s, "g1"))
        assertEquals(40_000, s.goals[0].planBaseSavedMinor)
        // Bajar el objetivo por debajo de lo ahorrado completa el objetivo sin perder aportaciones.
        s = Ledger.updatePlan(s, "g1", "Móvil", 30_000, 10, 5, TODAY).okState()
        assertEquals(GoalStatus.COMPLETED, s.goals[0].status)
        assertEquals(before, Ledger.savedMinor(s, "g1"))
    }

    @Test
    fun deletingAGoalRemovesOnlyItsContributions() {
        val s0 = AppState(
            goals = listOf(goal("g1"), goal("g2")),
            contributions = listOf(contribution("a", 100, goalId = "g1"), contribution("b", 200, goalId = "g2")),
        )
        val s = Ledger.deleteGoal(s0, "g1", TODAY).okState()
        assertEquals(listOf("b"), s.contributions.map { it.id })
        assertEquals(200, Ledger.savedMinor(s, "g2"))
    }

    // ---- Trofeos ---------------------------------------------------------------------------------

    @Test
    fun catalogHas51UniqueTrophiesAllClassified() {
        val all = AchievementCatalog.all
        assertEquals(51, all.size)
        assertEquals(51, all.map { it.id }.toSet().size)
        val byCat = TrophyCategory.entries.associateWith { Trophies.inCategory(it).size }
        assertEquals(51, byCat.values.sum())
        assertTrue(byCat.values.all { it > 0 }, "categoría vacía: $byCat")
    }

    @Test
    fun emptyStateUnlocksNothing() {
        val s = Trophies.sync(AppState(), TODAY)
        assertTrue(s.rewards.achievements.isEmpty(), "falsos desbloqueos: ${s.rewards.achievements.map { it.id }}")
        assertTrue(s.rewards.milestones.isEmpty())
    }

    @Test
    fun syncIsIdempotentAndMonotone() {
        var s = stateWith(goal(target = 10_000))
        s = add(s, "a", 6_000).okState()
        val once = Trophies.sync(s, TODAY)
        assertEquals(once, Trophies.sync(once, TODAY))
        assertEquals(once.rewards.achievements.map { it.id }.toSet().size, once.rewards.achievements.size)
        // Borrar la aportación no quita lo ya conseguido.
        val removed = Ledger.removeContribution(once, "a", TODAY).okState()
        assertTrue(removed.rewards.achievements.map { it.id }.containsAll(once.rewards.achievements.map { it.id }))
    }

    @Test
    fun firstContributionUnlocksSomethingAndAllUnlockedIdsAreKnown() {
        val s = add(stateWith(), "a", 100).okState()
        assertTrue(s.rewards.achievements.isNotEmpty())
        assertTrue(s.rewards.achievements.all { AchievementCatalog.isKnown(it.id) })
        assertTrue(Trophies.validate(s.rewards, TODAY))
    }

    @Test
    fun importedFileWithUnknownOrFutureTrophyIsRejected() {
        val s = add(stateWith(), "a", 100).okState()
        val bad = s.copy(rewards = s.rewards.copy(achievements = s.rewards.achievements + AchievementRecord("no_existe", TODAY)))
        assertNull(Ledger.sanitizeImport(bad, TODAY))
        val future = s.copy(rewards = s.rewards.copy(achievements = s.rewards.achievements.map { AchievementRecord(it.id, TODAY.plusDays(3)) }))
        assertNull(Ledger.sanitizeImport(future, TODAY))
    }

    @Test
    fun sanitizeImportAcceptsAValidStateAndRejectsOrphans() {
        val s = add(stateWith(), "a", 100).okState()
        assertNotNull(Ledger.sanitizeImport(s, TODAY))
        val orphan = s.copy(contributions = s.contributions + contribution("z", 5, goalId = "ghost"))
        assertNull(Ledger.sanitizeImport(orphan, TODAY))
        val dup = s.copy(contributions = s.contributions + s.contributions)
        assertNull(Ledger.sanitizeImport(dup, TODAY))
        assertNull(Ledger.sanitizeImport(s.copy(version = AppState.CURRENT_VERSION + 1), TODAY))
    }

    @Test
    fun trophyUnlockedMetadataSurvivesImportRoundTrip() {
        val s = add(stateWith(), "a", 100).okState()
        val imp = Ledger.sanitizeImport(s, TODAY)!!
        assertEquals(s.rewards.achievements.map { it.id }.toSet(), imp.rewards.achievements.map { it.id }.toSet())
    }
}
