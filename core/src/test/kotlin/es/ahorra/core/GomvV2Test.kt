package es.ahorra.core

import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Pruebas de la transformación GOMV Financial (formato v2): migraciones, hitos, logros, recompensas, estadísticas. */
class GomvV2Test {

    private val today = LocalDate.of(2026, 3, 10)

    private fun rejected(r: LedgerResult): Reason = (r as LedgerResult.Rejected).reason

    private fun build(vararg c: Contribution, g: Goal = goal(target = 100_000)): AppState {
        var s = Ledger.createGoal(AppState(), g, today).okState()
        for (x in c) s = Ledger.addContribution(s, x, today).okState()
        return s
    }

    /** Estado con la forma exacta de la APK debug-10 (versión 1, sin campos nuevos). */
    private fun v1State(): AppState {
        val g1 = goal(id = "g1", target = 100_000)
        val g2 = goal(id = "g2", target = 50_000, currency = "USD").copy(petName = "Brasa", icon = "plane")
        return AppState(
            version = 1,
            goals = listOf(g1, g2),
            contributions = listOf(
                contribution("c1", 10_000, LocalDate.of(2026, 1, 15), "g1"),
                contribution("c2", 30_000, LocalDate.of(2026, 2, 3), "g1", ContributionKind.EXTRA),
                contribution("c3", 5_000, LocalDate.of(2026, 2, 20), "g2"),
            ),
            settings = Settings(remindersEnabled = true, reminderHour = 7, displayName = "Ana", profileId = "p-1"),
            collection = listOf("E01-1"),
            challenges = listOf(ActiveChallenge("three", "2026-02")),
        )
    }

    // ---- Migraciones ----------------------------------------------------------------------------------------------

    @Test
    fun migrationFromV1KeepsEveryExistingValueUntouched() {
        val old = v1State()
        val up = assertNotNull(Migrations.upgrade(old, today))
        assertEquals(AppState.CURRENT_VERSION, up.version)
        assertEquals(old.goals, up.goals)
        assertEquals(old.contributions, up.contributions)
        assertEquals(old.settings, up.settings)
        assertEquals(old.challenges, up.challenges)
        assertEquals(old.collection, up.collection)
        assertEquals(old.friends, up.friends)
        assertEquals(old.contributions.sumOf { it.amountMinor }, up.contributions.sumOf { it.amountMinor })
    }

    @Test
    fun migrationIsIdempotent() {
        val once = assertNotNull(Migrations.upgrade(v1State(), today))
        assertEquals(once, Migrations.upgrade(once, today))
    }

    @Test
    fun futureOrInvalidVersionsAreRefusedNotGuessed() {
        assertNull(Migrations.upgrade(AppState(version = AppState.CURRENT_VERSION + 1), today))
        assertNull(Migrations.upgrade(AppState(version = 0), today))
        assertTrue(Migrations.needsUpgrade(AppState(version = 1)))
        assertFalse(Migrations.needsUpgrade(AppState()))
    }

    @Test
    fun migrationRegistersEarnedMilestonesWithTheirRealDate() {
        val up = assertNotNull(Migrations.upgrade(v1State(), today))
        val g1 = up.rewards.milestones.filter { it.goalId == "g1" }
        // g1: 10.000 de 100.000 el 15/01 = 10 %; con 30.000 más el 03/02 llega a 40 %.
        assertEquals(listOf(500, 1_000, 2_500), g1.map { it.bps })
        assertEquals(LocalDate.of(2026, 1, 15), g1.first { it.bps == 1_000 }.date)
        assertEquals(LocalDate.of(2026, 2, 3), g1.first { it.bps == 2_500 }.date)
    }

    @Test
    fun aV1BackupImportsIntoV2WithoutLosingAnything() {
        val old = v1State()
        val imported = assertNotNull(Ledger.sanitizeImport(old, today))
        assertEquals(AppState.CURRENT_VERSION, imported.version)
        assertEquals(old.goals.map { it.id to it.targetMinor }, imported.goals.map { it.id to it.targetMinor })
        assertEquals(old.contributions.map { it.id to it.amountMinor }, imported.contributions.map { it.id to it.amountMinor })
        assertEquals("Brasa", imported.goals.first { it.id == "g2" }.petName)
        assertTrue(imported.collection.contains("E01-1"))
    }

    @Test
    fun importRejectsTamperedRewards() {
        val good = build(contribution("a", 10_000, LocalDate.of(2026, 2, 1)))
        assertNotNull(Ledger.sanitizeImport(good, today))
        assertNull(Ledger.sanitizeImport(good.copy(rewards = good.rewards.copy(pointsEarned = -5)), today))
        val badCost = good.rewards.copy(pointsEarned = 999, purchases = listOf(Purchase("t", "frame_thin", 1, today)))
        assertNull(Ledger.sanitizeImport(good.copy(rewards = badCost), today))
        val notOwned = good.rewards.copy(equipped = listOf("frame_thin"))
        assertNull(Ledger.sanitizeImport(good.copy(rewards = notOwned), today))
        val unknownAch = good.rewards.copy(achievements = listOf(AchievementRecord("made_up", today)))
        assertNull(Ledger.sanitizeImport(good.copy(rewards = unknownAch), today))
        val overspent = good.rewards.copy(pointsEarned = 10, purchases = listOf(Purchase("t", "frame_thin", 60, today)))
        assertNull(Ledger.sanitizeImport(good.copy(rewards = overspent), today))
    }

    // ---- Detalles y archivado de objetivos ------------------------------------------------------------------------

    @Test
    fun editingDetailsNeverTouchesAmountsDatesOrHistory() {
        val s = build(contribution("a", 10_000, LocalDate.of(2026, 2, 1)))
        val g = s.goals.single()
        val r = Ledger.updateDetails(s, g.id, GoalCategory.TRAVEL, GoalPriority.HIGH, "  Japón  ", "notas", listOf(2_000, 4_000), today).okState()
        val g2 = r.goals.single()
        assertEquals(GoalCategory.TRAVEL, g2.category)
        assertEquals("Japón", g2.description)
        assertEquals(listOf(2_000, 4_000), g2.milestonesBps)
        assertEquals(g.targetMinor, g2.targetMinor)
        assertEquals(g.startDate, g2.startDate)
        assertEquals(g.planBaseSavedMinor, g2.planBaseSavedMinor)
        assertEquals(s.contributions, r.contributions)
    }

    @Test
    fun invalidDetailsAndMilestonesAreRejected() {
        val s = build()
        val id = s.goals.single().id
        assertEquals(Reason.INVALID_DETAILS, rejected(Ledger.updateDetails(s, id, GoalCategory.OTHER, GoalPriority.LOW, "x".repeat(201), "", emptyList(), today)))
        assertEquals(Reason.INVALID_MILESTONES, rejected(Ledger.updateDetails(s, id, GoalCategory.OTHER, GoalPriority.LOW, "", "", listOf(0), today)))
        assertEquals(Reason.INVALID_MILESTONES, rejected(Ledger.updateDetails(s, id, GoalCategory.OTHER, GoalPriority.LOW, "", "", listOf(500, 500), today)))
        assertEquals(Reason.INVALID_MILESTONES, rejected(Ledger.updateDetails(s, id, GoalCategory.OTHER, GoalPriority.LOW, "", "", List(13) { it + 1 }, today)))
        assertEquals(Reason.UNKNOWN_GOAL, rejected(Ledger.updateDetails(s, "nope", GoalCategory.OTHER, GoalPriority.LOW, "", "", emptyList(), today)))
    }

    @Test
    fun archivingOnlyHidesAndIsReversibleAndIdempotent() {
        val s = build(contribution("a", 10_000, LocalDate.of(2026, 2, 1)))
        val id = s.goals.single().id
        val archived = Ledger.setArchived(s, id, true, today).okState()
        assertTrue(archived.goals.single().archived)
        assertEquals(s.contributions, archived.contributions)
        assertEquals(s.goals.single().petSpecies, archived.goals.single().petSpecies)
        assertFalse((Ledger.setArchived(archived, id, true, today) as LedgerResult.Ok).changed)
        assertFalse(Ledger.setArchived(archived, id, false, today).okState().goals.single().archived)
    }

    @Test
    fun unknownEnumNamesFromFutureVersionsFallBackInsteadOfFailing() {
        assertEquals(GoalCategory.OTHER, GoalCategory.fromName("SPACE_TRAVEL"))
        assertEquals(GoalPriority.NORMAL, GoalPriority.fromName("URGENT"))
        assertEquals(GoalCategory.HOUSING, GoalCategory.fromName("HOUSING"))
    }

    // ---- Hitos ----------------------------------------------------------------------------------------------------

    @Test
    fun defaultMilestonesAreReachedFromRealSavingsOnly() {
        val s = build(contribution("a", 25_000, LocalDate.of(2026, 2, 1)))
        val g = s.goals.single()
        assertEquals(listOf(500, 1_000, 2_500), Milestones.reached(s, g))
        assertEquals(5_000, Milestones.next(s, g))
        val almost = build(contribution("a", 99_999, LocalDate.of(2026, 2, 1)))
        assertFalse(10_000 in Milestones.reached(almost, almost.goals.single()))
    }

    @Test
    fun hundredPercentAlwaysCountsAndCustomMilestonesReplaceTheDefaults() {
        val s = build(contribution("a", 100_000, LocalDate.of(2026, 2, 1)), g = goal(target = 100_000).copy(milestonesBps = listOf(3_000)))
        assertEquals(listOf(3_000, 10_000), Milestones.reached(s, s.goals.single()))
        assertNull(Milestones.next(s, s.goals.single()))
    }

    @Test
    fun newlyReachedListsOnlyTheMilestonesCrossedByTheLastContribution() {
        val before = build(contribution("a", 6_000, LocalDate.of(2026, 2, 1)))
        val after = Ledger.addContribution(before, contribution("b", 20_000, LocalDate.of(2026, 2, 5)), today).okState()
        assertEquals(listOf(1_000, 2_500), Milestones.newlyReached(before, after, "g1"))
        assertEquals(emptyList(), Milestones.newlyReached(after, after, "g1"))
    }

    // ---- Logros ----------------------------------------------------------------------------------------------------

    @Test
    fun theCatalogCoversTheElevenCategoriesWithUniqueIds() {
        val all = AchievementCatalog.all
        assertTrue(all.size >= 50, "al menos 50 logros, hay ${all.size}")
        assertEquals(all.size, all.map { it.id }.toSet().size)
        for (cat in AchievementCategory.entries) assertTrue(all.count { it.category == cat } >= 4, "categoría $cat con menos de 4")
        assertEquals(11, AchievementCategory.entries.size)
        assertTrue(all.filter { it.secret }.all { it.category == AchievementCategory.SECRET })
        assertTrue(all.filter { it.category == AchievementCategory.SECRET }.all { it.secret })
        for (r in AchievementRarity.entries) assertTrue(all.any { it.rarity == r }, "sin logros de rareza $r")
    }

    @Test
    fun anAchievementNeedsOnlyOneCentNeverAnAmountThePersonCannotAfford() {
        val s = build(contribution("a", 1, LocalDate.of(2026, 2, 1)))
        val ids = s.rewards.achievements.map { it.id }
        assertTrue("first_goal" in ids && "first_contribution" in ids)
    }

    @Test
    fun syncRecordsAchievementsOnceWithTheirDateAndIsIdempotent() {
        val s = build(contribution("a", 1_000, LocalDate.of(2026, 2, 1)))
        val again = Rewards.sync(s, LocalDate.of(2026, 3, 20))
        assertEquals(s, again)
        assertEquals(LocalDate.of(2026, 3, 10), s.rewards.achievements.first { it.id == "first_contribution" }.date)
        assertEquals(s.rewards.achievements.map { it.id }.toSet().size, s.rewards.achievements.size)
    }

    @Test
    fun restingIsRecognisedNotPunished() {
        var s = build(contribution("a", 1_000, LocalDate.of(2026, 2, 1)))
        s = Ledger.pauseGoal(s, "g1", today).okState()
        s = Rewards.sync(s, today)
        assertTrue(s.rewards.achievements.any { it.id == "rest_is_progress" })
    }

    @Test
    fun secretAchievementsUnlockOnlyWhenTheirConditionHolds() {
        val none = build(contribution("a", 1_000, LocalDate.of(2026, 2, 1)))
        assertFalse(none.rewards.achievements.any { it.id == "leap_day" })
        val leap = build(contribution("a", 1_000, LocalDate.of(2024, 2, 29)))
        assertTrue(leap.rewards.achievements.any { it.id == "leap_day" })
        val comeback = build(
            contribution("a", 1_000, LocalDate.of(2025, 11, 5)),
            contribution("b", 1_000, LocalDate.of(2026, 2, 5)),
        )
        assertTrue(comeback.rewards.achievements.any { it.id == "comeback" })
    }

    // ---- Puntos y tienda -------------------------------------------------------------------------------------------

    @Test
    fun pointsDoNotDependOnTheAmountSaved() {
        // Objetivo enorme: ninguna de las dos aportaciones alcanza el primer hito (5 %), así que solo cuenta la actividad.
        val tiny = build(contribution("a", 100, LocalDate.of(2026, 2, 1)), g = goal(target = 10_000_000))
        val larger = build(contribution("a", 4_000, LocalDate.of(2026, 2, 1)), g = goal(target = 10_000_000))
        assertTrue(tiny.rewards.milestones.isEmpty() && larger.rewards.milestones.isEmpty())
        // Única vía por la que el ahorro influye: descubrir criaturas (el catálogo las desbloquea por ahorro total, por diseño).
        // Descontados esos puntos, la actividad idéntica da puntos idénticos.
        fun withoutCreatures(st: AppState) = st.rewards.pointsEarned - st.collection.toSet().size * Rewards.POINTS_PER_FORM_DISCOVERED
        assertEquals(withoutCreatures(tiny), withoutCreatures(larger))
        assertTrue(Rewards.balance(tiny) > 0)
    }

    @Test
    fun deletingAGoalOrAContributionNeverRemovesEarnedPoints() {
        val s = build(contribution("a", 30_000, LocalDate.of(2026, 2, 1)), contribution("b", 5_000, LocalDate.of(2026, 2, 8)))
        val earned = s.rewards.pointsEarned
        assertTrue(earned > 0)
        val noContribution = Ledger.removeContribution(s, "a", today).okState()
        assertTrue(noContribution.rewards.pointsEarned >= earned)
        assertEquals(s.rewards.milestones, noContribution.rewards.milestones)
        val noGoal = Ledger.deleteGoal(s, "g1", today).okState()
        assertTrue(noGoal.goals.isEmpty())
        assertTrue(noGoal.rewards.pointsEarned >= earned)
        assertTrue(noGoal.rewards.achievements.any { it.id == "first_contribution" })
        assertEquals(Rewards.balance(s), Rewards.balance(noGoal))
    }

    @Test
    fun recreatingAGoalCannotFarmPoints() {
        val s = build(contribution("a", 30_000, LocalDate.of(2026, 2, 1)))
        val gone = Ledger.deleteGoal(s, "g1", today).okState()
        val again = Ledger.createGoal(gone, goal(id = "g1", target = 100_000), today).okState()
        val again2 = Ledger.addContribution(again, contribution("a", 30_000, LocalDate.of(2026, 2, 1)), today).okState()
        assertEquals(s.rewards.pointsEarned, again2.rewards.pointsEarned)
    }

    private fun richState(): AppState {
        var s = build(g = goal(target = 100_000))
        for (i in 1..10) s = Ledger.addContribution(s, contribution("c$i", 1_000, LocalDate.of(2026, 2, i)), today).okState()
        return s
    }

    @Test
    fun redeemingChargesOnceAndIsIdempotentPerTransaction() {
        val s = richState()
        val before = Rewards.balance(s)
        assertTrue(before >= 60, "saldo suficiente para el marco más barato, hay $before")
        val bought = Rewards.redeem(s, "frame_thin", "tx-1", today).okState()
        assertEquals(before - 60, Rewards.balance(bought))
        val retry = Rewards.redeem(bought, "frame_thin", "tx-1", today)
        assertFalse((retry as LedgerResult.Ok).changed)
        assertEquals(before - 60, Rewards.balance(retry.state))
        assertEquals(Reason.ALREADY_OWNED, rejected(Rewards.redeem(bought, "frame_thin", "tx-2", today)))
        assertEquals(1, bought.rewards.purchases.size)
    }

    @Test
    fun redeemRefusesWhenPointsAreNotEnoughOrItemIsUnknown() {
        val s = build()
        assertEquals(Reason.INSUFFICIENT_POINTS, rejected(Rewards.redeem(s, "acc_crown", "tx", today)))
        assertEquals(Reason.UNKNOWN_ITEM, rejected(Rewards.redeem(s, "free_money", "tx", today)))
        assertEquals(0, s.rewards.purchases.size)
    }

    @Test
    fun equipmentNeedsOwnershipAndReplacesTheSameSlot() {
        val s = richState()
        assertEquals(Reason.NOT_OWNED, rejected(Rewards.equip(s, "frame_thin")))
        var t = Rewards.redeem(s, "frame_thin", "t1", today).okState()
        if (Rewards.balance(t) >= 100) t = Rewards.redeem(t, "frame_double", "t2", today).okState()
        t = Rewards.equip(t, "frame_thin").okState()
        if (Rewards.owns(t, "frame_double")) {
            t = Rewards.equip(t, "frame_double").okState()
            assertEquals(listOf("frame_double"), t.rewards.equipped)
        }
        assertEquals(t.rewards.equipped.toSet().size, t.rewards.equipped.size)
        assertEquals(emptyList(), Rewards.unequip(t, t.rewards.equipped.first()).okState().rewards.equipped)
    }

    @Test
    fun theStoreCatalogIsCosmeticOnlyAndConsistent() {
        val items = RewardCatalog.items
        assertEquals(items.size, items.map { it.id }.toSet().size)
        assertTrue(items.all { it.cost > 0 })
        for (slot in RewardSlot.entries) assertTrue(items.any { it.slot == slot }, "sin elementos de $slot")
    }

    // ---- Estadísticas ----------------------------------------------------------------------------------------------

    @Test
    fun monthlyInsightsNeverMixCurrencies() {
        val eur = goal(id = "g1", target = 100_000)
        val usd = goal(id = "g2", target = 100_000, currency = "USD")
        var s = Ledger.createGoal(AppState(), eur, today).okState()
        s = Ledger.createGoal(s, usd, today).okState()
        s = Ledger.addContribution(s, contribution("a", 1_000, LocalDate.of(2026, 3, 1), "g1"), today).okState()
        s = Ledger.addContribution(s, contribution("b", 7_000, LocalDate.of(2026, 3, 2), "g2"), today).okState()
        assertEquals(listOf("EUR", "USD"), Insights.currencies(s))
        val m = YearMonth.of(2026, 3)
        assertEquals(1_000L, Insights.monthly(s, "EUR", m, 3).last().contributedMinor)
        assertEquals(7_000L, Insights.monthly(s, "USD", m, 3).last().contributedMinor)
        assertEquals(listOf(YearMonth.of(2026, 1), YearMonth.of(2026, 2), m), Insights.monthly(s, "EUR", m, 3).map { it.month })
        assertEquals(listOf(YearPoint(2026, 1_000)), Insights.yearly(s, "EUR"))
    }

    @Test
    fun planVsActualIsAPlainDifferenceWithoutJudgement() {
        val s = build(contribution("a", 25_000, LocalDate.of(2026, 3, 1)))
        val g = s.goals.single()
        val p = Insights.planVsActual(s, g, LocalDate.of(2026, 3, 10))
        assertEquals(25_000L, p.actualMinor)
        assertEquals(p.actualMinor - p.plannedToDateMinor, p.deltaMinor)
        assertEquals(0L, Insights.planVsActual(s, g, LocalDate.of(2025, 1, 1)).plannedToDateMinor)
    }

    @Test
    fun trendNeedsDataOnBothSidesAndUsesATenPercentBand() {
        fun pts(vararg v: Long) = v.mapIndexed { i, x -> MonthPoint(YearMonth.of(2026, 1).plusMonths(i.toLong()), x, 0) }
        assertEquals(Trend.NONE, Insights.trend(pts(1, 2, 3)))
        assertEquals(Trend.NONE, Insights.trend(pts(0, 0, 0, 5, 5, 5)))
        assertEquals(Trend.UP, Insights.trend(pts(10, 10, 10, 20, 20, 20)))
        assertEquals(Trend.DOWN, Insights.trend(pts(20, 20, 20, 10, 10, 10)))
        assertEquals(Trend.FLAT, Insights.trend(pts(100, 100, 100, 105, 105, 105)))
    }

    @Test
    fun progressCenterKeepsMoneyAndVirtualPointsSeparate() {
        val s = richState()
        val pc = ProgressCenter.of(s, today)
        assertEquals(120, pc.collection.totalForms)
        assertEquals(40, pc.collection.totalFamilies)
        assertEquals(1, pc.financial.byCurrency.size)
        assertEquals(Rewards.balance(s), pc.virtualPoints)
        assertEquals(10, pc.consistency.activeDays)
        assertEquals(AchievementCatalog.all.size, pc.personal.achievementsTotal)
        assertTrue(pc.financial.byCurrency.single().savedMinor == 10_000L)
    }

    @Test fun prestigeTrophyCategoriesAndMetalsCoverEveryAchievement() {
        for (c in TrophyCategory.entries) assertTrue(Trophies.inCategory(c).isNotEmpty(), "categoría vacía $c")
        assertEquals(8, TrophyCategory.entries.size)
        assertEquals(AchievementCatalog.all.size, TrophyCategory.entries.sumOf { Trophies.inCategory(it).size })
        assertEquals(Metal.PLATINUM, Trophies.metal(AchievementRarity.LEGENDARY))
        assertEquals(Metal.GRAPHITE, Trophies.metal(AchievementRarity.COMMON))
        assertEquals(6, Trophies.flagships.size)
        assertTrue(Trophies.flagships.all { AchievementCatalog.isKnown(it) })
    }

    @Test fun flagshipTrophiesNeedRealActivityAndNothingAtStart() {
        val today = LocalDate.of(2026, 6, 1)
        val empty = AppState()
        val got = AchievementCatalog.satisfied(empty, today)
        assertTrue(Trophies.flagships.none { it in got })
    }
}
