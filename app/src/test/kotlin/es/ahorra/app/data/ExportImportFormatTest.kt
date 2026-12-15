package es.ahorra.app.data

import es.ahorra.core.AppState
import es.ahorra.core.Contribution
import es.ahorra.core.Goal
import es.ahorra.core.Ledger
import es.ahorra.core.PasswordCrypto
import java.security.GeneralSecurityException
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** RC2: la tubería completa de exportar/importar (JSON de la app + cifrado con contraseña + validación). */
class ExportImportFormatTest {
    private val today = LocalDate.of(2026, 3, 10)
    private val pw = "una contraseña larga".toCharArray()

    private fun sample(): AppState {
        val g = Goal(id = "g1", name = "Viaje", targetMinor = 250_000, currencyCode = "EUR",
            startDate = LocalDate.of(2026, 1, 1), months = 10, paymentDay = 5)
        var s = (Ledger.createGoal(AppState(), g, today) as es.ahorra.core.LedgerResult.Ok).state
        s = (Ledger.addContribution(s, Contribution("c1", "g1", 12_345, today.minusDays(2)), today) as es.ahorra.core.LedgerResult.Ok).state
        return s
    }

    @Test
    fun jsonRoundTripPreservesGoalsContributionsAndTrophies() {
        val s = sample()
        val back = assertNotNull(StorageFormat.decode(StorageFormat.encode(s)))
        assertEquals(s.goals, back.goals)
        assertEquals(s.contributions, back.contributions)
        assertEquals(s.rewards, back.rewards)
        assertTrue(back.rewards.achievements.isNotEmpty())
    }

    @Test
    fun encryptedExportRoundTripsAndPassesImportValidation() {
        val s = sample()
        val file = PasswordCrypto.encrypt(StorageFormat.encode(s).toByteArray(), pw, PasswordCrypto.MIN_ITERATIONS)
        assertTrue(PasswordCrypto.isEncrypted(file))
        val text = String(PasswordCrypto.decrypt(file, pw), Charsets.UTF_8)
        val imported = assertNotNull(Ledger.sanitizeImport(assertNotNull(StorageFormat.decode(text)), today))
        assertEquals(12_345, Ledger.savedMinor(imported, "g1"))
    }

    @Test
    fun wrongPasswordTruncatedAndTamperedExportsFailClosed() {
        val file = PasswordCrypto.encrypt(StorageFormat.encode(sample()).toByteArray(), pw, PasswordCrypto.MIN_ITERATIONS)
        assertFailsWith<GeneralSecurityException> { PasswordCrypto.decrypt(file, "otra contraseña".toCharArray()) }
        assertFailsWith<GeneralSecurityException> { PasswordCrypto.decrypt(file.copyOf(file.size / 2), pw) }
        val t = file.copyOf(); t[t.size - 3] = (t[t.size - 3].toInt() xor 1).toByte()
        assertFailsWith<GeneralSecurityException> { PasswordCrypto.decrypt(t, pw) }
    }

    @Test
    fun corruptIncompleteAndFutureJsonAreRejected() {
        val json = StorageFormat.encode(sample())
        assertNull(StorageFormat.decode(""))
        assertNull(StorageFormat.decode("no es json"))
        assertNull(StorageFormat.decode(json.take(json.length / 2)))
        val future = json.replace("\"version\":${AppState.CURRENT_VERSION}", "\"version\":${AppState.CURRENT_VERSION + 5}")
        val dec = StorageFormat.decode(future)
        if (dec != null) assertNull(Ledger.sanitizeImport(dec, today))
    }

    @Test
    fun olderVersionFileIsMigratedOnImport() {
        val v1 = sample().copy(version = 1, rewards = es.ahorra.core.RewardState())
        val imported = assertNotNull(Ledger.sanitizeImport(v1, today))
        assertEquals(AppState.CURRENT_VERSION, imported.version)
        assertEquals(12_345, Ledger.savedMinor(imported, "g1"))
    }

    @Test
    fun exportDoesNotContainKeysOrPins() {
        val text = StorageFormat.encode(sample()).lowercase()
        for (w in listOf("pin", "salt", "keystore", "password")) assertTrue(!text.contains("\"$w"), w)
    }

    @Test
    fun plainJsonIsNotMistakenForEncryptedFile() {
        assertTrue(!PasswordCrypto.isEncrypted(StorageFormat.encode(sample()).toByteArray()))
        assertContentEquals(byteArrayOf(), byteArrayOf())
    }
}

/** RC3: espacios GOMV Accounts en el formato v4 y compatibilidad con archivos v3 (RC1/RC2). */
class AccountsFormatTest {
    private val today = LocalDate.of(2026, 3, 10)

    @Test
    fun accountsAndAssignmentsRoundTrip() {
        val g = Goal(id = "g1", name = "Viaje", targetMinor = 100_000, currencyCode = "EUR",
            startDate = LocalDate.of(2026, 1, 1), months = 10, paymentDay = 5)
        var s = (Ledger.createGoal(AppState(), g, today) as es.ahorra.core.LedgerResult.Ok).state
        s = (es.ahorra.core.Accounts.create(s, es.ahorra.core.Account("a1", "Viajes", "EUR", "plane", 50_000)) as es.ahorra.core.LedgerResult.Ok).state
        s = (es.ahorra.core.Accounts.assignGoal(s, "g1", "a1") as es.ahorra.core.LedgerResult.Ok).state
        val back = assertNotNull(StorageFormat.decode(StorageFormat.encode(s)))
        assertEquals(s.accounts, back.accounts)
        assertEquals("a1", back.goals[0].accountId)
        assertEquals(4, back.version)
        assertNotNull(Ledger.sanitizeImport(back, today))
    }

    @Test
    fun v3FileWithoutAccountFieldsStillLoadsAndMigrates() {
        val v3 = """{"version":3,"goals":[{"id":"g1","name":"Móvil","targetMinor":120000,"currencyCode":"EUR","startDate":"2026-01-01","months":12,"paymentDay":5}],"contributions":[{"id":"c1","goalId":"g1","amountMinor":5000,"date":"2026-02-01"}]}"""
        val decoded = assertNotNull(StorageFormat.decode(v3))
        assertEquals(3, decoded.version)
        assertTrue(decoded.accounts.isEmpty())
        val up = assertNotNull(es.ahorra.core.Migrations.upgrade(decoded, today))
        assertEquals(4, up.version)
        assertEquals(5_000, Ledger.savedMinor(up, "g1"))
    }
}
