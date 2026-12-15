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
        val g2 = goal(id = "g2", target = 50_000, currency = "USD").copy(icon = "plane")
        return AppState(
            version = 1,
            goals = listOf(g1, g2),
            contributions = listOf(
                contribution("c1", 10_000, LocalDate.of(2026, 1, 15), "g1"),
                contribution("c2", 30_000, LocalDate.of(2026, 2, 3), "g1", ContributionKind.EXTRA),
                contribution("c3", 5_000, LocalDate.of(2026, 2, 20), "g2"),
            ),
            settings = Settings(remindersEnabled = true, reminderHour = 7, displayName = "Ana", profileId = "p-1"),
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
    fun aV1BackupImportsIntoTheCurrentFormatWithoutLosingAnything() {
        val old = v1State()
        val imported = assertNotNull(Ledger.sanitizeImport(old, today))
        assertEquals(AppState.CURRENT_VERSION, imported.version)
        assertEquals(old.goals.map { it.id to it.targetMinor }, imported.goals.map { it.id to it.targetMinor })
        assertEquals(old.contributions.map { it.id to it.amountMinor }, imported.contributions.map { it.id to it.amountMinor })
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
        assertEquals(s.goals.single().name, archived.goals.single().name)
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
    fun theCatalogCoversEveryInternalCategoryWithUniqueIds() {
        val all = AchievementCatalog.all
        assertTrue(all.size >= 50, "al menos 50 logros, hay ${all.size}")
        assertEquals(all.size, all.map { it.id }.toSet().size)
        for (cat in AchievementCategory.entries) assertTrue(all.count { it.category == cat } >= 4, "categoría $cat con menos de 4")
        assertEquals(9, AchievementCategory.entries.size)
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
        val again = Trophies.sync(s, LocalDate.of(2026, 3, 20))
        assertEquals(s, again)
        assertEquals(LocalDate.of(2026, 3, 10), s.rewards.achievements.first { it.id == "first_contribution" }.date)
        assertEquals(s.rewards.achievements.map { it.id }.toSet().size, s.rewards.achievements.size)
    }

    @Test
    fun restingIsRecognisedNotPunished() {
        var s = build(contribution("a", 1_000, LocalDate.of(2026, 2, 1)))
        s = Ledger.pauseGoal(s, "g1", today).okState()
        s = Trophies.sync(s, today)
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




    private fun richState(): AppState {
        var s = build(g = goal(target = 100_000))
        for (i in 1..10) s = Ledger.addContribution(s, contribution("c$i", 1_000, LocalDate.of(2026, 2, i)), today).okState()
        return s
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


    @Test fun prestigeTrophyCategoriesAndMetalsCoverEveryAchievement() {
        for (c in TrophyCategory.entries) assertTrue(Trophies.inCategory(c).isNotEmpty(), "categoría vacía $c")
        assertEquals(6, TrophyCategory.entries.size)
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

    // ---- Prestige: migración v2 -> v3 y trofeos --------------------------------------------------------------------

    private fun v2State(): AppState {
        val s = build(contribution("a", 10_000, LocalDate.of(2026, 2, 1)), contribution("b", 5_000, LocalDate.of(2026, 2, 8)))
        return s.copy(
            version = 2,
            rewards = s.rewards.copy(achievements = s.rewards.achievements + AchievementRecord("collect_5", today)),
        )
    }

    @Test
    fun migrationFromV2KeepsFinancialDataAndDropsOnlyRetiredTrophies() {
        val old = v2State()
        val up = assertNotNull(Migrations.upgrade(old, today))
        assertEquals(AppState.CURRENT_VERSION, up.version)
        assertEquals(old.goals, up.goals)
        assertEquals(old.contributions, up.contributions)
        assertEquals(old.settings, up.settings)
        assertEquals(old.challenges, up.challenges)
        assertEquals(old.rewards.milestones, up.rewards.milestones)
        assertFalse(up.rewards.achievements.any { it.id == "collect_5" })
        assertTrue(up.rewards.achievements.any { it.id == "first_contribution" })
        assertEquals(up, Migrations.upgrade(up, today))
    }

    @Test
    fun trophiesAreNeverLostWhenDataIsDeleted() {
        val s = build(contribution("a", 30_000, LocalDate.of(2026, 2, 1)), contribution("b", 5_000, LocalDate.of(2026, 2, 8)))
        val before = s.rewards.achievements.map { it.id }.toSet()
        val noGoal = Ledger.deleteGoal(s, "g1", today).okState()
        assertTrue(noGoal.goals.isEmpty())
        assertTrue(before.all { id -> noGoal.rewards.achievements.any { it.id == id } })
    }

    @Test
    fun importRejectsTamperedTrophies() {
        val good = build(contribution("a", 10_000, LocalDate.of(2026, 2, 1)))
        assertNotNull(Ledger.sanitizeImport(good, today))
        val unknown = good.rewards.copy(achievements = listOf(AchievementRecord("made_up", today)))
        assertNull(Ledger.sanitizeImport(good.copy(rewards = unknown), today))
        val future = good.rewards.copy(achievements = listOf(AchievementRecord("first_goal", today.plusDays(5))))
        assertNull(Ledger.sanitizeImport(good.copy(rewards = future), today))
        val dup = good.rewards.copy(achievements = listOf(AchievementRecord("first_goal", today), AchievementRecord("first_goal", today)))
        assertNull(Ledger.sanitizeImport(good.copy(rewards = dup), today))
    }

    @Test
    fun firstWeekNeedsThreeDifferentDaysInsideSevenDays() {
        val two = build(contribution("a", 100, LocalDate.of(2026, 3, 1)), contribution("b", 100, LocalDate.of(2026, 3, 2)))
        assertFalse(two.rewards.achievements.any { it.id == "first_week" })
        val spread = build(contribution("a", 100, LocalDate.of(2026, 2, 1)), contribution("b", 100, LocalDate.of(2026, 2, 9)), contribution("c", 100, LocalDate.of(2026, 2, 20)))
        assertFalse(spread.rewards.achievements.any { it.id == "first_week" })
        val week = build(contribution("a", 100, LocalDate.of(2026, 3, 1)), contribution("b", 100, LocalDate.of(2026, 3, 3)), contribution("c", 100, LocalDate.of(2026, 3, 6)))
        assertTrue(week.rewards.achievements.any { it.id == "first_week" })
    }

    @Test
    fun noRetiredPetOrPointsTrophiesRemainInTheCatalog() {
        val ids = AchievementCatalog.all.map { it.id }.toSet()
        for (gone in listOf("name_your_pet", "collect_5", "collect_120", "first_scout", "first_guardian", "family_complete", "guardians_3", "families_complete_5")) {
            assertFalse(gone in ids, gone)
        }
        assertEquals(ids.size, AchievementCatalog.all.size)
    }

    @Test
    fun progressCenterReportsTrophiesNotPoints() {
        val pc = ProgressCenter.of(richState(), today)
        assertEquals(AchievementCatalog.all.size, pc.trophies.total)
        assertEquals(6, pc.trophies.flagshipsTotal)
        assertEquals(1, pc.financial.byCurrency.size)
        assertEquals(10, pc.consistency.activeDays)
    }
}
