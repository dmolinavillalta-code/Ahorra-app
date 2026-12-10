package es.ahorra.core

import java.time.LocalDate

/**
 * Migraciones versionadas del estado. Cada paso es una función PURA (sin E/S) de la versión N a la N+1:
 *  - solo AÑADE campos con valores por defecto; nunca elimina, renombra ni reinterpreta datos existentes;
 *  - es idempotente (aplicarla sobre un estado ya migrado no cambia nada);
 *  - nunca modifica importes, fechas, aportaciones, criaturas, amigos, ajustes ni historial.
 *
 *  v1 -> v2: categorías/prioridad/descripción/notas/archivado/hitos por objetivo y estado de recompensas.
 *            Los hitos y logros ya conseguidos se registran con la fecha real del hito cuando se puede saber.
 *
 * La copia de seguridad del archivo previo a migrar la hace la capa de almacenamiento (ver `EncryptedStateStore`).
 */
object Migrations {
    /** Devuelve null si la versión no es válida (menor que 1) o es MÁS NUEVA que la que esta app entiende. */
    fun upgrade(state: AppState, today: LocalDate, sync: Boolean = true): AppState? {
        if (state.version < 1 || state.version > AppState.CURRENT_VERSION) return null
        var s = state
        while (s.version < AppState.CURRENT_VERSION) {
            s = when (s.version) {
                1 -> v1ToV2(s)
                else -> return null
            }
        }
        return if (sync && state.version < AppState.CURRENT_VERSION) Rewards.sync(s, today) else s
    }

    private fun v1ToV2(s: AppState): AppState = s.copy(version = 2)

    /** ¿Este estado necesita migración? (para decidir si hay que hacer copia previa del archivo). */
    fun needsUpgrade(state: AppState): Boolean = state.version < AppState.CURRENT_VERSION
}
