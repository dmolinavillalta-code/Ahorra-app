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

    private fun withGoal(): AppState = Ledger.createGoal(AppState(), goal(), today).okState()

    private fun add(s: AppState, id: String, amount: Long, date: LocalDate): AppState =
        Ledger.addContribution(s, contribution(id, amount, date), today).okState()

    @Test
    fun theCatalogHas40FamiliesAnd120SpeciesOrderedByAmount() {
        assertEquals(40, Pets.all.size)
        assertEquals(120, Pets.allForms.size)
        assertEquals(40, Pets.all.map { it.id }.toSet().size)
        assertEquals(120, Pets.allForms.map { it.id }.toSet().size)
        assertEquals(0L, Pets.all.first().unlockMajor)
        // cuanto más ahorro hace falta, más rara es la familia (la forma final nunca baja de rareza)
        Pets.all.zipWithNext().forEach { (x, y) ->
            assertTrue(y.unlockMajor > x.unlockMajor, "los umbrales deben crecer: ${x.id} -> ${y.id}")
            assertTrue(y.rarity.ordinal >= x.rarity.ordinal, "la rareza no puede bajar: ${x.id} -> ${y.id}")
        }
    }

    @Test
    fun theFirstGoalHatchesTheFirstFamilyAndItsHatchlingIsCollected() {
        val s = withGoal()
        val family = Pets.all.first()
        assertEquals(family, Pets.companionOf(s, s.goals.single()))
        assertEquals(Rarity.COMMON, family.forms.first().rarity)
        assertEquals(listOf(family.forms.first().id), s.collection)
    }

    @Test
    fun familiesAreUnlockedOnlyByTotalSavedAmount() {
        var s = withGoal()
        s = add(s, "a", 10_000, today) // 100 en total
        val expected = Pets.all.count { it.unlockMajor <= 100L }
        assertEquals(expected, Pets.unlocked(s).size)
        assertEquals(expected, s.collection.size)
        assertEquals(Pets.all[expected], Pets.nextUnlock(s))
        // el mismo ahorro repartido en otras fechas o aportaciones da lo mismo: no importa la constancia
        var t = withGoal()
        t = add(t, "x", 5_000, LocalDate.of(2026, 1, 3))
        t = add(t, "y", 5_000, LocalDate.of(2026, 6, 20))
        assertEquals(Pets.unlocked(s), Pets.unlocked(t))
    }

    @Test
    fun aNewEggHatchesIntoTheRarestUnlockedFamilyNobodyHasYet() {
        var s = withGoal()
        s = add(s, "a", 10_000, today)
        val unlocked = Pets.unlocked(s)
        val second = Ledger.createGoal(s, goal().copy(id = "g2")).okState()
        assertEquals(unlocked.last(), Pets.companionOf(second, second.goals.last()))
        // el primer objetivo conserva su familia: una familia nunca cambia a otra
        assertEquals(Pets.all[0], Pets.companionOf(second, second.goals.first()))
    }

    @Test
    fun theSameSavingsAlwaysGiveTheSameFamily() {
        val a = Ledger.createGoal(add(withGoal(), "a", 10_000, today), goal().copy(id = "g2")).okState()
        val b = Ledger.createGoal(add(withGoal(), "a", 10_000, today), goal().copy(id = "g2")).okState()
        assertEquals(a.goals.last().petSpecies, b.goals.last().petSpecies)
    }

    @Test
    fun stageThresholdsAre35And75Percent() {
        assertEquals(0, Pets.stageForProgress(0))
        assertEquals(0, Pets.stageForProgress(3_400))
        assertEquals(1, Pets.stageForProgress(3_500))
        assertEquals(1, Pets.stageForProgress(7_400))
        assertEquals(2, Pets.stageForProgress(7_500))
        assertEquals(2, Pets.stageForProgress(10_000))
        // 1.200 EUR de objetivo: 34 % = 408 EUR, 35 % = 420 EUR, 74 % = 888 EUR, 75 % = 900 EUR
        val expected = listOf(40_800L to 0, 42_000L to 1, 88_800L to 1, 90_000L to 2, 120_000L to 2)
        for ((amount, stage) in expected) {
            val s = add(withGoal(), "a", amount, today)
            assertEquals(stage, Pets.stageOf(s, s.goals.single()), "con $amount céntimos")
            assertEquals(stage, s.goals.single().petStage, "la etapa queda guardada")
        }
    }

    @Test
    fun evolutionStaysInsideTheSameFamilyAndFormsFollowTheStage() {
        var s = withGoal()
        val family = Pets.companionOf(s, s.goals.single())
        s = add(s, "a", 42_000, today)
        s = add(s, "b", 48_000, today)
        assertEquals(2, Pets.stageOf(s, s.goals.single()))
        assertEquals(family, Pets.companionOf(s, s.goals.single()), "la familia no cambia al evolucionar")
        assertEquals(family.forms.map { it.id }.toSet(), s.collection.filter { it.startsWith(family.id) }.toSet())
    }

    @Test
    fun anEarnedEvolutionIsPermanentAndRecomputingIsIdempotent() {
        var s = add(withGoal(), "a", 90_000, today)
        assertEquals(2, s.goals.single().petStage)
        // retirar dinero (aportación negativa de tipo retirada) no deshace la etapa
        s = Ledger.removeContribution(s, "a").okState()
        assertEquals(0L, Ledger.savedMinor(s, "g1"))
        assertEquals(2, Pets.stageOf(s, s.goals.single()))
        assertEquals(2, Pets.discover(s).goals.single().petStage)
        // pausar tampoco
        val paused = Ledger.pauseGoal(s, "g1", today).okState()
        assertEquals(2, Pets.stageOf(paused, paused.goals.single()))
        // recalcular una y otra vez no cambia nada
        val once = Pets.discover(s)
        assertEquals(once, Pets.discover(once))
    }

    @Test
    fun theCollectionNeverShrinksEvenIfTheGoalIsDeleted() {
        var s = withGoal()
        s = add(s, "d", 10_000, today)
        val before = s.collection
        assertTrue(before.isNotEmpty())
        s = Ledger.deleteGoal(s, "g1").okState()
        assertEquals(before, Pets.discover(s).collection)
        assertEquals(before, s.collection)
    }

    @Test
    fun oldGoalsWithoutASavedFamilyStillGetAStableStarterCompanion() {
        val s = AppState(goals = listOf(goal().copy(petSpecies = "")))
        val first = Pets.companionOf(s, s.goals.single())
        assertTrue(first in Pets.all.take(10))
        assertEquals(first, Pets.companionOf(s, s.goals.single()))
    }

    @Test
    fun speciesFromThePreviousVersionMigrateToTheEquivalentFamily() {
        assertEquals(Pets.all.first().id, Pets.migrateSpeciesId("brotin"))
        assertEquals(Pets.all.last().id, Pets.migrateSpeciesId("fulmin"))
        assertEquals(Pets.all.first().forms.first().id, Pets.migrateCollectionId("brotin"))
        assertNull(Pets.migrateSpeciesId("no-existe"))
        val old = AppState(goals = listOf(goal().copy(petSpecies = "ignix")), collection = listOf("brotin", "ignix", "zzz"))
        val clean = Ledger.sanitizeImport(old, today)!!
        assertTrue(Pets.species(clean.goals.single().petSpecies) != null)
        assertTrue(clean.collection.all(Pets::isKnown) && clean.collection.size >= 2)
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
        collection = listOf("E01-1", "E01-2"), companions = listOf(PetCompanion("E01", "Rayo", 1)), issuedOn = today,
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
        assertNull(Friends.sanitize(card().copy(companions = listOf(PetCompanion("E01", "mal\nnombre"))), today))
        assertNull(Friends.sanitize(card().copy(companions = listOf(PetCompanion("E01", "", 7))), today))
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
        // ids desconocidos (de versiones muy antiguas) se descartan, no invalidan la copia
        val migrated = Ledger.sanitizeImport(base.copy(collection = listOf("chick", "fox")), today)!!
        assertTrue(migrated.collection.none { it == "chick" || it == "fox" })
        assertTrue(Ledger.sanitizeImport(base.copy(collection = List(200) { "nope$it" }), today) == null)
        assertTrue(Ledger.sanitizeImport(base.copy(friends = listOf(card().copy(level = 0))), today) == null)
        assertTrue(Ledger.sanitizeImport(base.copy(friends = listOf(card(), card())), today) == null)
        assertNotEquals(null, Ledger.sanitizeImport(base.copy(friends = listOf(card())), today))
    }
}
