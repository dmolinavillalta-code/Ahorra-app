package es.ahorra.core

import java.time.LocalDate

/**
 * Migraciones versionadas del estado. Cada paso es una función PURA (sin E/S) de la versión N a la N+1:
 *  - es idempotente (aplicarla sobre un estado ya migrado no cambia nada);
 *  - nunca modifica importes, fechas, aportaciones, objetivos, amigos, ajustes ni historial financiero.
 *
 *  v1 -> v2: categorías/prioridad/descripción/notas/archivado/hitos por objetivo y estado de recompensas.
 *            Los hitos y logros ya conseguidos se registran con la fecha real del hito cuando se puede saber.
 *  v2 -> v3 (Prestige): se retiran las mascotas, los puntos y la tienda. Esos campos ya NO existen en el modelo, así que
 *            la capa de lectura (`StorageFormat`) los ignora al leer; aquí se descartan los trofeos antiguos que ya no
 *            existen en el catálogo (p. ej. los de coleccionismo de criaturas) y se recalculan los vigentes.
 *            Lo que se pierde está documentado en `docs/gomv/INFORME_ELIMINACION_MASCOTAS.md`. No se toca ningún dato
 *            financiero. La copia previa del archivo (`pre-v2`/`pre-v1`) permite recuperar el contenido anterior.
 *
 *  v3 -> v4 (RC3): GOMV Accounts. Aditiva: los objetivos existentes quedan sin espacio (= "Ahorro general").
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
                2 -> v2ToV3(s)
                3 -> v3ToV4(s)
                else -> return null
            }
        }
        return if (sync && state.version < AppState.CURRENT_VERSION) Trophies.sync(s, today) else s
    }

    private fun v1ToV2(s: AppState): AppState = s.copy(version = 2)

    private fun v2ToV3(s: AppState): AppState = s.copy(
        version = 3,
        rewards = s.rewards.copy(achievements = s.rewards.achievements.filter { AchievementCatalog.isKnown(it.id) }),
    )

    /** v3 -> v4 (RC3): añade `accounts` (vacío) y `accountId` (null) = todo queda en "Ahorro general". No toca importes. */
    private fun v3ToV4(s: AppState): AppState = s.copy(version = 4)

    /** ¿Este estado necesita migración? (para decidir si hay que hacer copia previa del archivo). */
    fun needsUpgrade(state: AppState): Boolean = state.version < AppState.CURRENT_VERSION
}
