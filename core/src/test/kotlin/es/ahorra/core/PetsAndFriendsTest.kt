package es.ahorra.core

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PetsAndFriendsTest {

    private val today = LocalDate.of(2026, 11, 26)

    private fun contribution(id: String, amount: Long, date: LocalDate, goalId: String = "g1") =
        Contribution(id, goalId, amount, date)

    private fun withGoal(): AppState = Ledger.createGoal(AppState(), goal()).okState()

    private fun add(s: AppState, id: String, amount: Long, date: LocalDate): AppState =
        Ledger.addContribution(s, contribution(id, amount, date), today).okState()

    @Test
    fun theCatalogHas45SpeciesOrderedByRarityAndAmount() {
        assertEquals(45, Pets.all.size)
        assertEquals(45, Pets.all.map { it.id }.toSet().size)
        assertEquals(listOf(15, 13, 10, 7), Rarity.entries.map { Pets.ofRarity(it).size })
        assertEquals(0L, Pets.all.first().unlockMajor)
        // cuanto más ahorro hace falta, más rara es la especie, sin excepciones
        Pets.all.zipWithNext().forEach { (x, y) ->
            assertTrue(y.unlockMajor > x.unlockMajor, "los umbrales deben crecer: ${x.id} -> ${y.id}")
            assertTrue(y.rarity.ordinal >= x.rarity.ordinal, "la rareza no puede bajar: ${x.id} -> ${y.id}")
        }
        Element.entries.forEach { e -> assertTrue(Pets.all.any { it.element == e }, "falta el elemento $e") }
    }

    @Test
    fun theFirstGoalHatchesTheFirstCommonAndItIsCollected() {
        val s = withGoal()
        assertEquals(Pets.all.first(), Pets.companionOf(s, s.goals.single()))
        assertEquals(Rarity.COMMON, Pets.companionOf(s, s.goals.single()).rarity)
        assertEquals(listOf(Pets.all.first().id), s.collection)
    }

    @Test
    fun speciesAreUnlockedOnlyByTotalSavedAmount() {
        var s = withGoal()
        s = add(s, "a", 10_000, today) // 100 € -> desbloquea las especies de 0, 15, 40 y 80
        assertEquals(4, Pets.unlocked(s).size)
        assertEquals(4, s.collection.size)
        assertEquals(Pets.all[4], Pets.nextUnlock(s))
        // el mismo ahorro repartido en otras fechas o aportaciones da lo mismo: no importa la constancia
        var t = withGoal()
        t = add(t, "x", 5_000, LocalDate.of(2026, 1, 3))
        t = add(t, "y", 5_000, LocalDate.of(2026, 6, 20))
        assertEquals(Pets.unlocked(s), Pets.unlocked(t))
    }

    @Test
    fun aNewEggHatchesIntoTheRarestUnlockedSpeciesNobodyHasYet() {
        var s = withGoal()
        s = add(s, "a", 10_000, today)
        val second = Ledger.createGoal(s, goal().copy(id = "g2")).okState()
        assertEquals(Pets.all[3], Pets.companionOf(second, second.goals.last()))
        // el primer objetivo conserva su especie: una especie nunca cambia a otra
        assertEquals(Pets.all[0], Pets.companionOf(second, second.goals.first()))
        // con otro huevo más, ya solo quedan las ya usadas: se repite la más rara desbloqueada
        val third = Ledger.createGoal(second, goal().copy(id = "g3")).okState()
        assertEquals(Pets.all[2], Pets.companionOf(third, third.goals.last()))
    }

    @Test
    fun theSameSavingsAlwaysGiveTheSameSpecies() {
        val a = Ledger.createGoal(add(withGoal(), "a", 10_000, today), goal().copy(id = "g2")).okState()
        val b = Ledger.createGoal(add(withGoal(), "a", 10_000, today), goal().copy(id = "g2")).okState()
        assertEquals(a.goals.last().petSpecies, b.goals.last().petSpecies)
    }

    @Test
    fun evolutionStageFollowsGoalProgressInsideTheSameSpecies() {
        var s = withGoal() // objetivo de 1.200 € = 120.000 céntimos
        val species = Pets.companionOf(s, s.goals.single())
        assertEquals(0, Pets.stageOf(s, s.goals.single()))
        s = add(s, "a", 48_000, today) // 40 %
        assertEquals(1, Pets.stageOf(s, s.goals.single()))
        s = add(s, "b", 36_000, today) // 70 %
        assertEquals(2, Pets.stageOf(s, s.goals.single()))
        assertEquals(species, Pets.companionOf(s, s.goals.single()), "la especie no cambia al evolucionar")
    }

    @Test
    fun theCollectionNeverShrinksEvenIfTheGoalIsDeleted() {
        var s = withGoal()
        s = add(s, "d", 10_000, today)
        val before = s.collection
        assertEquals(4, before.size)
        s = Ledger.deleteGoal(s, "g1").okState()
        assertEquals(before, Pets.discover(s).collection)
        assertEquals(before, s.collection)
    }

    @Test
    fun oldGoalsWithoutASavedSpeciesStillGetAStableCommonCompanion() {
        val s = AppState(goals = listOf(goal().copy(petSpecies = "")))
        val first = Pets.companionOf(s, s.goals.single())
        assertEquals(Rarity.COMMON, first.rarity)
        assertEquals(first, Pets.companionOf(s, s.goals.single()))
    }

    @Test
    fun petNamesAreValidatedAndCanBeChanged() {
        val s = Ledger.createGoal(AppState(), goal().copy(petName = "  Naranjito ")).okState()
        assertEquals("Naranjito", s.goals.single().petName)
        assertEquals(
            Reason.INVALID_PET_NAME,
            (Ledger.createGoal(AppState(), goal().copy(petName = "x".repeat(Limits.MAX_PET_NAME + 1))) as LedgerResult.Rejected).reason,
        )
        assertEquals("Luna", Ledger.renamePet(s, "g1", "Luna").okState().goals.single().petName)
        assertEquals(Reason.UNKNOWN_GOAL, (Ledger.renamePet(s, "zz", "Luna") as LedgerResult.Rejected).reason)
    }

    // ---- Amigos ----

    private fun card(id: String = "friend-1") = FriendCard(
        profileId = id, name = "Lucía", level = 3, bestStreak = 4, achievements = 5,
        collection = listOf("brotin", "espino"), companions = listOf(PetCompanion("espino", "Rayo", 1)), issuedOn = today,
    )

    @Test
    fun myCardCarriesNoMoneyOrGoalNames() {
        var s = withGoal()
        s = add(s, "a", 5_000, today)
        val mine = Friends.myCard(s.copy(settings = s.settings.copy(displayName = "Ana", profileId = "me-1")), today)
        assertEquals("Ana", mine.name)
        assertEquals(1, mine.companions.size)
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
        assertNull(Friends.sanitize(card().copy(collection = listOf("godzilla")), today))
        assertNull(Friends.sanitize(card().copy(companions = listOf(PetCompanion("dragon\u0000", ""))), today))
        assertNull(Friends.sanitize(card().copy(companions = listOf(PetCompanion("espino", "mal\nnombre"))), today))
        assertNull(Friends.sanitize(card().copy(companions = listOf(PetCompanion("espino", "", 7))), today))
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
    fun importRejectsUnknownSpeciesAndBadFriends() {
        val base = withGoal()
        // copias de versiones anteriores: las especies que ya no existen se descartan, no invalidan la copia
        val migrated = Ledger.sanitizeImport(base.copy(collection = listOf("chick", "fox")), today)!!
        assertTrue(migrated.collection.none { it == "chick" || it == "fox" })
        assertTrue(Ledger.sanitizeImport(base.copy(collection = List(200) { "nope$it" }), today) == null)
        assertTrue(Ledger.sanitizeImport(base.copy(friends = listOf(card().copy(level = 0))), today) == null)
        assertTrue(Ledger.sanitizeImport(base.copy(friends = listOf(card(), card())), today) == null)
        assertNotEquals(null, Ledger.sanitizeImport(base.copy(friends = listOf(card())), today))
    }
}
