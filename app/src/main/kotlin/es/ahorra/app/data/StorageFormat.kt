package es.ahorra.app.data

import es.ahorra.core.Accent
import es.ahorra.core.AchievementRecord
import es.ahorra.core.ActiveChallenge
import es.ahorra.core.GoalCategory
import es.ahorra.core.GoalPriority
import es.ahorra.core.MilestoneRecord
import es.ahorra.core.Purchase
import es.ahorra.core.RewardState
import es.ahorra.core.GoalIcons
import es.ahorra.core.AppState
import es.ahorra.core.Contribution
import es.ahorra.core.FriendCard
import es.ahorra.core.PetCompanion
import es.ahorra.core.ContributionKind
import es.ahorra.core.Goal
import es.ahorra.core.GoalStatus
import es.ahorra.core.Settings
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate

/**
 * Formato de almacenamiento y exportación (JSON). Es una capa aparte del dominio para poder
 * evolucionar el archivo (campo `version`) sin tocar las reglas de negocio.
 */
@Serializable
data class GoalDto(
    val id: String,
    val name: String,
    val targetMinor: Long,
    val currencyCode: String,
    val startDate: String,
    val months: Int,
    val paymentDay: Int,
    val planBaseSavedMinor: Long = 0,
    val status: String = "ACTIVE",
    val pausedSince: String? = null,
    val pausedMonths: List<String> = emptyList(),
    val icon: String = GoalIcons.DEFAULT,
    val petName: String = "",
    val petSpecies: String = "",
    val petStage: Int = 0,
    // Formato v2 (todos con valor por defecto: los archivos v1 siguen leyéndose igual).
    val category: String = "OTHER",
    val priority: String = "NORMAL",
    val description: String = "",
    val notes: String = "",
    val archived: Boolean = false,
    val milestonesBps: List<Int> = emptyList(),
)

@Serializable
data class ContributionDto(
    val id: String,
    val goalId: String,
    val amountMinor: Long,
    val date: String,
    val kind: String = "REGULAR",
    val note: String = "",
)

@Serializable
data class SettingsDto(
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val accent: String = "TEAL",
    val displayName: String = "",
    val welcomeSeen: Boolean = false,
    val profileId: String = "",
)

@Serializable
data class PetCompanionDto(val speciesId: String, val petName: String = "", val stage: Int = 0)

@Serializable
data class FriendDto(
    val profileId: String,
    val name: String,
    val level: Int,
    val bestStreak: Int,
    val achievements: Int,
    val collection: List<String> = emptyList(),
    val companions: List<PetCompanionDto> = emptyList(),
    val issuedOn: String,
)

@Serializable
data class ChallengeDto(val challengeId: String, val month: String)

@Serializable
data class AchievementRecordDto(val id: String, val date: String)

@Serializable
data class MilestoneRecordDto(val goalId: String, val bps: Int, val date: String)

@Serializable
data class PurchaseDto(val transactionId: String, val itemId: String, val cost: Int, val date: String)

@Serializable
data class RewardsDto(
    val pointsEarned: Long = 0,
    val achievements: List<AchievementRecordDto> = emptyList(),
    val milestones: List<MilestoneRecordDto> = emptyList(),
    val purchases: List<PurchaseDto> = emptyList(),
    val equipped: List<String> = emptyList(),
)

@Serializable
data class StateDto(
    val version: Int = AppState.CURRENT_VERSION,
    val goals: List<GoalDto> = emptyList(),
    val contributions: List<ContributionDto> = emptyList(),
    val settings: SettingsDto = SettingsDto(),
    val challenges: List<ChallengeDto> = emptyList(),
    val collection: List<String> = emptyList(),
    val friends: List<FriendDto> = emptyList(),
    val rewards: RewardsDto = RewardsDto(),
)

object StorageFormat {
    private const val MAX_CHARS = 20_000_000

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(state: AppState): String = json.encodeToString(StateDto.serializer(), state.toDto())

    /** Devuelve null si el texto no es un estado válido (corrupto, truncado o de otra versión de formato). */
    fun decode(text: String): AppState? {
        if (text.length > MAX_CHARS) return null
        return try {
            json.decodeFromString(StateDto.serializer(), text).toDomain()
        } catch (e: Exception) {
            null
        }
    }
}

internal fun AppState.toDto() = StateDto(
    version = version,
    goals = goals.map {
        GoalDto(
            id = it.id, name = it.name, targetMinor = it.targetMinor, currencyCode = it.currencyCode,
            startDate = it.startDate.toString(), months = it.months, paymentDay = it.paymentDay,
            planBaseSavedMinor = it.planBaseSavedMinor, status = it.status.name,
            pausedSince = it.pausedSince?.toString(), pausedMonths = it.pausedMonths, icon = it.icon, petName = it.petName, petSpecies = it.petSpecies, petStage = it.petStage,
            category = it.category.name, priority = it.priority.name, description = it.description, notes = it.notes,
            archived = it.archived, milestonesBps = it.milestonesBps,
        )
    },
    contributions = contributions.map {
        ContributionDto(
            id = it.id, goalId = it.goalId, amountMinor = it.amountMinor, date = it.date.toString(),
            kind = it.kind.name, note = it.note,
        )
    },
    settings = SettingsDto(
        settings.remindersEnabled, settings.reminderHour, settings.accent.name,
        settings.displayName, settings.welcomeSeen, settings.profileId,
    ),
    challenges = challenges.map { ChallengeDto(it.challengeId, it.month) },
    collection = collection,
    friends = friends.map { it.toDto() },
    rewards = rewards.toDto(),
)

internal fun RewardState.toDto() = RewardsDto(
    pointsEarned = pointsEarned,
    achievements = achievements.map { AchievementRecordDto(it.id, it.date.toString()) },
    milestones = milestones.map { MilestoneRecordDto(it.goalId, it.bps, it.date.toString()) },
    purchases = purchases.map { PurchaseDto(it.transactionId, it.itemId, it.cost, it.date.toString()) },
    equipped = equipped,
)

internal fun RewardsDto.toDomain() = RewardState(
    pointsEarned = pointsEarned,
    achievements = achievements.map { AchievementRecord(it.id, LocalDate.parse(it.date)) },
    milestones = milestones.map { MilestoneRecord(it.goalId, it.bps, LocalDate.parse(it.date)) },
    purchases = purchases.map { Purchase(it.transactionId, it.itemId, it.cost, LocalDate.parse(it.date)) },
    equipped = equipped,
)

internal fun FriendCard.toDto() = FriendDto(
    profileId, name, level, bestStreak, achievements, collection,
    companions.map { PetCompanionDto(it.speciesId, it.petName, it.stage) }, issuedOn.toString(),
)

internal fun FriendDto.toDomain() = FriendCard(
    profileId, name, level, bestStreak, achievements, collection,
    companions.map { PetCompanion(it.speciesId, it.petName, it.stage) }, LocalDate.parse(issuedOn),
)

internal fun StateDto.toDomain() = AppState(
    version = version,
    goals = goals.map {
        Goal(
            id = it.id, name = it.name, targetMinor = it.targetMinor, currencyCode = it.currencyCode,
            startDate = LocalDate.parse(it.startDate), months = it.months, paymentDay = it.paymentDay,
            planBaseSavedMinor = it.planBaseSavedMinor, status = GoalStatus.valueOf(it.status),
            pausedSince = it.pausedSince?.let(LocalDate::parse), pausedMonths = it.pausedMonths, icon = it.icon, petName = it.petName, petSpecies = it.petSpecies, petStage = it.petStage,
            category = GoalCategory.fromName(it.category), priority = GoalPriority.fromName(it.priority),
            description = it.description, notes = it.notes, archived = it.archived, milestonesBps = it.milestonesBps,
        )
    },
    contributions = contributions.map {
        Contribution(
            id = it.id, goalId = it.goalId, amountMinor = it.amountMinor, date = LocalDate.parse(it.date),
            kind = ContributionKind.valueOf(it.kind), note = it.note,
        )
    },
    settings = Settings(
        settings.remindersEnabled, settings.reminderHour, Accent.valueOf(settings.accent),
        settings.displayName, settings.welcomeSeen, settings.profileId,
    ),
    challenges = challenges.map { ActiveChallenge(it.challengeId, it.month) },
    collection = collection,
    friends = friends.map { it.toDomain() },
    rewards = rewards.toDomain(),
)
