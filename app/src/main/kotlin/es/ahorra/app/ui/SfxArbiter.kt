package es.ahorra.app.ui

/**
 * RC4: evita que varias "celebraciones" suenen a la vez (guardar + objetivo completado + trofeo + nivel pueden
 * dispararse por la misma aportación). Mismo motor de audio: solo decide qué sonido se reproduce.
 * Rango: SAVE/UNLOCK=1, SUCCESS=2, TROPHY/LEVEL_UP=3. Los microsonidos (toque, tecla, tick, error) no se arbitran.
 */
internal class SfxArbiter(private val windowMs: Long = 1500) {
    enum class Action { SKIP, PLAY, PLAY_REPLACING_PREVIOUS }

    private var lastRank = 0
    private var lastAt = Long.MIN_VALUE / 2

    fun rank(sfx: Sfx): Int = when (sfx) {
        Sfx.SAVE, Sfx.UNLOCK -> 1
        Sfx.SUCCESS -> 2
        Sfx.TROPHY, Sfx.LEVEL_UP -> 3
        else -> 0
    }

    fun decide(sfx: Sfx, nowMs: Long): Action {
        val r = rank(sfx)
        if (r == 0) return Action.PLAY
        val recent = nowMs - lastAt in 0..windowMs
        if (!recent) { lastRank = r; lastAt = nowMs; return Action.PLAY }
        if (r <= lastRank) return Action.SKIP
        lastRank = r; lastAt = nowMs
        return Action.PLAY_REPLACING_PREVIOUS
    }
}
