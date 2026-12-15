package es.ahorra.core

import java.time.LocalDate

enum class GoalStatus { ACTIVE, PAUSED, COMPLETED }

enum class ContributionKind { REGULAR, EXTRA }

/** Categoría de un objetivo (v2). Solo organiza y filtra: no cambia ningún cálculo. */
enum class GoalCategory {
    TECH, TRAVEL, STUDIES, HOUSING, EMERGENCY, TRANSPORT, HEALTH, LEISURE, FAMILY, PERSONAL, OTHER;

    companion object {
        /** Lectura tolerante: un valor desconocido (p. ej. de una versión futura) nunca invalida el archivo. */
        fun fromName(name: String): GoalCategory = entries.firstOrNull { it.name == name } ?: OTHER
    }
}

enum class GoalPriority {
    LOW, NORMAL, HIGH;

    companion object {
        fun fromName(name: String): GoalPriority = entries.firstOrNull { it.name == name } ?: NORMAL
    }
}

/** Colores de acento. Los desbloqueables son solo cosméticos y se obtienen por constancia (nivel). */
enum class Accent(val unlockLevel: Int) {
    TEAL(1), INDIGO(2), AMBER(3), ROSE(4), EMERALD(5), VIOLET(6);

    companion object {
        fun unlockedAt(level: Int): List<Accent> = entries.filter { it.unlockLevel <= level }
    }
}

/** Iconos disponibles para un objetivo. La interfaz traduce cada clave a un dibujo. */
object GoalIcons {
    const val DEFAULT = "target"
    val all: List<String> = listOf(
        "target", "phone", "plane", "car", "home", "laptop", "gift", "heart",
        "school", "ring", "bike", "shield", "music", "game", "sun",
    )

    fun isValid(key: String): Boolean = key in all
}

object Limits {
    const val MAX_TARGET_MINOR = 100_000_000_000L
    const val MAX_CONTRIBUTION_MINOR = 100_000_000_000L
    const val MAX_MONTHS = 600
    const val MAX_NAME = 60
    const val MAX_DISPLAY_NAME = 30
    const val MAX_NOTE = 140
    const val MAX_GOALS = 100
    const val MAX_CONTRIBUTIONS = 20_000
    const val MAX_CHALLENGES = 240
    const val MAX_FRIENDS = 50
    const val MAX_DESCRIPTION = 200
    const val MAX_GOAL_NOTES = 500
    const val MAX_MILESTONES = 12
    const val MAX_PROFILE_ID = 40
    const val MAX_ACCOUNTS = 20
    val MIN_DATE: LocalDate = LocalDate.of(2000, 1, 1)
}

/**
 * Un objetivo de ahorro. El plan es "(objetivo - ahorrado al empezar el plan)" repartido en [months] cuotas.
 * [planBaseSavedMinor] es lo ahorrado cuando se (re)calculó el plan.
 */
data class Goal(
    val id: String,
    val name: String,
    val targetMinor: Long,
    val currencyCode: String,
    val startDate: LocalDate,
    val months: Int,
    val paymentDay: Int,
    val planBaseSavedMinor: Long = 0,
    val status: GoalStatus = GoalStatus.ACTIVE,
    val pausedSince: LocalDate? = null,
    /** Meses (formato yyyy-MM) en los que el objetivo estuvo en pausa; no rompen la racha. */
    val pausedMonths: List<String> = emptyList(),
    val icon: String = GoalIcons.DEFAULT,
    // ---- Campos de la versión 2 del formato (todos opcionales: los objetivos antiguos usan los valores por defecto) ----
    val category: GoalCategory = GoalCategory.OTHER,
    val priority: GoalPriority = GoalPriority.NORMAL,
    val description: String = "",
    val notes: String = "",
    /** Archivado: se oculta de las listas activas, pero se conserva todo (aportaciones, historial). */
    val archived: Boolean = false,
    /**
     * Hitos de progreso en centésimas de porcentaje (500 = 5 %). Vacío = hitos estándar ([Milestones.DEFAULT]).
     * El 100 % siempre cuenta como hito, esté o no en la lista.
     */
    val milestonesBps: List<Int> = emptyList(),
    /** v4: espacio GOMV Account al que pertenece (null = "Ahorro general"). Un objetivo está en UN solo espacio. */
    val accountId: String? = null,
)

/**
 * v4 · Espacio GOMV (organización VIRTUAL de lo que la persona ha registrado; no es una cuenta bancaria ni tiene IBAN).
 * No guarda ninguna cantidad propia: su importe es siempre la suma de lo ahorrado en los objetivos que contiene,
 * así que nunca puede divergir del resumen general ni duplicar importes.
 */
data class Account(
    val id: String,
    val name: String,
    val currencyCode: String,
    val icon: String = GoalIcons.DEFAULT,
    /** Objetivo opcional del propio espacio; si es null se usa la suma de los objetivos que contiene. */
    val targetMinor: Long? = null,
)

/** Solo existen aportaciones CONFIRMADAS por la persona: lo pendiente o simulado nunca se guarda como ahorro. */
data class Contribution(
    val id: String,
    val goalId: String,
    val amountMinor: Long,
    val date: LocalDate,
    val kind: ContributionKind = ContributionKind.REGULAR,
    val note: String = "",
)

data class Settings(
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val accent: Accent = Accent.TEAL,
    /** Cómo quiere la persona que la llame la app. Solo se guarda en el móvil. */
    val displayName: String = "",
    val welcomeSeen: Boolean = false,
    /** Identificador aleatorio para que un amigo pueda actualizar tu tarjeta sin duplicarla. No es una cuenta. */
    val profileId: String = "",
)

/** Un logro desbloqueado (se conserva aunque cambien los datos que lo originaron). */
data class AchievementRecord(val id: String, val date: LocalDate)

/** Un hito de progreso alcanzado en un objetivo. */
data class MilestoneRecord(val goalId: String, val bps: Int, val date: LocalDate)

/**
 * Estado de trofeos. Solo guarda hechos verificables y con fecha: qué trofeos se han desbloqueado y qué hitos de
 * progreso se alcanzaron. No hay puntos, monedas ni tienda (se retiraron en la versión 3 del formato).
 */
data class RewardState(
    val achievements: List<AchievementRecord> = emptyList(),
    val milestones: List<MilestoneRecord> = emptyList(),
)

/** Reto personal voluntario aceptado para un mes concreto (formato yyyy-MM). */
data class ActiveChallenge(val challengeId: String, val month: String)

data class AppState(
    val version: Int = CURRENT_VERSION,
    val goals: List<Goal> = emptyList(),
    val contributions: List<Contribution> = emptyList(),
    val settings: Settings = Settings(),
    val challenges: List<ActiveChallenge> = emptyList(),
    /** Tarjetas de amigos importadas a mano: no hay servidor ni cuentas. */
    val friends: List<FriendCard> = emptyList(),
    val rewards: RewardState = RewardState(),
    /** v4: espacios GOMV Accounts. */
    val accounts: List<Account> = emptyList(),
) {
    companion object {
        /**
         * 1 = formato de la APK debug-10. 2 = categorías, hitos y recompensas (migración aditiva).
         * 3 = Prestige: sin mascotas, puntos ni tienda; solo trofeos (ver [Migrations]).
         * 4 = RC3: espacios GOMV Accounts (aditivo; ver [Migrations]).
         */
        const val CURRENT_VERSION = 4
    }
}
