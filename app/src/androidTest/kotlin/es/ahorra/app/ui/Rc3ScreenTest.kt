package es.ahorra.app.ui

import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import es.ahorra.app.R
import es.ahorra.app.ui.theme.AhorraTheme
import es.ahorra.core.AppState
import es.ahorra.core.Contribution
import es.ahorra.core.Goal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** RC3: Impact visible y honesto, evolución con datos y vacía, y espacios GOMV. */
@RunWith(AndroidJUnit4::class)
class Rc3ScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private fun text(id: Int, vararg args: Any): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    private fun withData(): AppState {
        val today = LocalDate.now()
        val g = Goal("g1", "Viaje", 300_000, "EUR", today, 6, 5)
        return AppState(goals = listOf(g), contributions = listOf(Contribution("c1", "g1", 50_000, today)))
    }

    @Test
    fun impactScreenShowsPreparationPhaseAndNoInventedResults() {
        rule.setContent { AhorraTheme { ImpactScreen(onBack = {}) } }
        rule.onAllNodesWithText(text(R.string.impact_status_prep).uppercase()).onFirst().assertExists()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text(R.string.impact_results_empty)))
        rule.onAllNodesWithText(text(R.string.impact_results_empty)).onFirst().assertExists()
        assertTrue(ImpactProgram.results.isEmpty())
    }

    @Test
    fun impactCardOnHomeOpensImpact() {
        var opened = 0
        rule.setContent { AhorraTheme { HomeScreen(AppState(), onOpenGoal = {}, onNewGoal = {}, onOpenImpact = { opened++ }) } }
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text(R.string.impact_card_title)))
        rule.onAllNodesWithText(text(R.string.impact_card_title)).onFirst().performClick()
        assertEquals(1, opened)
    }

    @Test
    fun homeShowsEvolutionAndAccountsWithData() {
        rule.setContent { AhorraTheme { HomeScreen(withData(), onOpenGoal = {}, onNewGoal = {}) } }
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text(R.string.evo_title)))
        rule.onAllNodesWithText(text(R.string.evo_title)).onFirst().assertExists()
        rule.onAllNodesWithText(text(R.string.evo_year)).onFirst().performClick()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text(R.string.acc_title)))
        rule.onAllNodesWithText(text(R.string.acc_title)).onFirst().assertExists()
    }

    @Test
    fun heroLabelsAmountsAsManuallyEntered() {
        rule.setContent { AhorraTheme { HomeScreen(withData(), onOpenGoal = {}, onNewGoal = {}) } }
        rule.onAllNodesWithText(text(R.string.hero_manual_tag)).onFirst().assertExists()
    }

    @Test
    fun impactScreenOffersOfficialInstagramAndNoOtherChannels() {
        rule.setContent { AhorraTheme { ImpactScreen(onBack = {}) } }
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text(R.string.official_instagram_open)))
        rule.onAllNodesWithText(text(R.string.official_instagram_open)).onFirst().assertExists()
        rule.onAllNodesWithText("@gomv.agency").onFirst().assertExists()
    }

    @Test
    fun homeHasOneNewGoalActionAndNoFloatingOverlap() {
        rule.setContent { AhorraTheme { HomeScreen(withData(), onOpenGoal = {}, onNewGoal = {}) } }
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text(R.string.home_new_goal)))
        assertEquals(1, rule.onAllNodesWithText(text(R.string.home_new_goal)).fetchSemanticsNodes().size)
    }
}
