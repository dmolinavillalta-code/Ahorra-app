package es.ahorra.core

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FriendsTest {

    private val today = LocalDate.of(2026, 11, 26)

    private fun contribution(id: String, amount: Long, date: LocalDate, goalId: String = "g1") =
        Contribution(id, goalId, amount, date)

    private fun withGoal(): AppState = Ledger.createGoal(AppState(), goal(), today).okState()

    private fun add(s: AppState, id: String, amount: Long, date: LocalDate): AppState =
        Ledger.addContribution(s, contribution(id, amount, date), today).okState()

    // ---- Amigos ----

    private fun card(id: String = "friend-1") = FriendCard(
        profileId = id, name = "Lucía", level = 3, bestStreak = 4, achievements = 5,
        issuedOn = today,
    )

    @Test
    fun myCardCarriesNoMoneyOrGoalNames() {
        var s = withGoal()
        s = add(s, "a", 5_000, today)
        val mine = Friends.myCard(s.copy(settings = s.settings.copy(displayName = "Ana", profileId = "me-1")), today)
        assertEquals("Ana", mine.name)
        val text = mine.toString()
        assertTrue(!text.contains(s.goals.single().name), "el nombre del objetivo no debe viajar en la tarjeta")
    }

    @Test
    fun friendCardsAreValidatedAsUntrustedInput() {
        assertTrue(Friends.sanitize(card(), today) != null)
        assertNull(Friends.sanitize(card().copy(profileId = ""), today))
        assertNull(Friends.sanitize(card().copy(profileId = "a b"), today))
        assertNull(Friends.sanitize(card().copy(name = "  "), today))
        assertNull(Friends.sanitize(card().copy(name = "x".repeat(Limits.MAX_DISPLAY_NAME + 1)), today))
        assertNull(Friends.sanitize(card().copy(level = 9), today))
        assertNull(Friends.sanitize(card().copy(issuedOn = today.plusDays(30)), today))
    }

    @Test
    fun addingTheSameFriendUpdatesInsteadOfDuplicating() {
        var s = AppState()
        s = Ledger.addFriend(s, card(), today).okState()
        s = Ledger.addFriend(s, card().copy(level = 4), today).okState()
        assertEquals(1, s.friends.size)
        assertEquals(4, s.friends.single().level)
        val same = Ledger.addFriend(s, card().copy(level = 4), today)
        assertEquals(false, (same as LedgerResult.Ok).changed)
        assertEquals(0, Ledger.removeFriend(s, "friend-1").okState().friends.size)
    }

    @Test
    fun youCannotAddYourOwnCardAndTheListIsCapped() {
        val me = AppState(settings = Settings(profileId = "me-1"))
        assertEquals(Reason.INVALID_FRIEND, (Ledger.addFriend(me, card("me-1"), today) as LedgerResult.Rejected).reason)
        var s = AppState()
        repeat(Limits.MAX_FRIENDS) { s = Ledger.addFriend(s, card("f-$it"), today).okState() }
        assertEquals(Reason.LIMIT_REACHED, (Ledger.addFriend(s, card("one-more"), today) as LedgerResult.Rejected).reason)
    }

    @Test
    fun importRejectsBadFriends() {
        val base = withGoal()
        assertTrue(Ledger.sanitizeImport(base.copy(friends = listOf(card().copy(level = 0))), today) == null)
        assertTrue(Ledger.sanitizeImport(base.copy(friends = listOf(card(), card())), today) == null)
        assertNotEquals(null, Ledger.sanitizeImport(base.copy(friends = listOf(card())), today))
    }
}
