package es.ahorra.core

import java.time.LocalDate

/**
 * Tarjeta de perfil que una persona comparte a mano (mensaje, correo…). Solo lleva datos de progreso general (nivel, racha, nº de trofeos):
 * NUNCA importes, nombres de objetivos ni fechas de aportaciones. No está firmada: cualquiera podría
 * escribir una tarjeta a su gusto, así que sirve para presumir entre amigos, no como prueba de nada.
 */
data class FriendCard(
    val profileId: String,
    val name: String,
    val level: Int,
    val bestStreak: Int,
    /** Número de trofeos desbloqueados. */
    val achievements: Int,
    val issuedOn: LocalDate,
)

object Friends {
    private fun clean(text: String, max: Int): String? {
        val t = text.trim()
        if (t.length > max || t.any { it.isISOControl() }) return null
        return t
    }

    private fun validId(id: String): Boolean =
        id.isNotEmpty() && id.length <= Limits.MAX_PROFILE_ID && id.all { it.isLetterOrDigit() || it == '-' }

    /** Mi tarjeta, construida a partir de mi estado. */
    fun myCard(state: AppState, today: LocalDate): FriendCard {
        return FriendCard(
            profileId = state.settings.profileId,
            name = state.settings.displayName,
            level = Gamification.level(state.contributions.size).number,
            bestStreak = Gamification.streak(state, today).best,
            achievements = state.rewards.achievements.size,
            issuedOn = today,
        )
    }

    /** Valida una tarjeta recibida (no fiable). Devuelve null si algo no cuadra; nunca la "arregla". */
    fun sanitize(card: FriendCard, today: LocalDate): FriendCard? {
        if (!validId(card.profileId)) return null
        val name = clean(card.name, Limits.MAX_DISPLAY_NAME)?.ifEmpty { null } ?: return null
        if (card.level !in 1..8) return null
        if (card.bestStreak !in 0..1200) return null
        if (card.achievements !in 0..AchievementCatalog.all.size) return null
        if (card.issuedOn.isAfter(today.plusDays(1)) || card.issuedOn.isBefore(Limits.MIN_DATE)) return null
        return card.copy(name = name)
    }
}
