package es.ahorra.app.ui

import es.ahorra.app.ui.SfxArbiter.Action as A
import kotlin.test.Test
import kotlin.test.assertEquals

class SfxArbiterTest {
    @Test
    fun microSoundsAreNeverArbitrated() {
        val a = SfxArbiter()
        repeat(5) { assertEquals(A.PLAY, a.decide(Sfx.TAP, 100L + it)) }
        assertEquals(A.PLAY, a.decide(Sfx.ERROR, 110)); assertEquals(A.PLAY, a.decide(Sfx.KEY, 111))
    }

    @Test
    fun trophyReplacesSaveAndSuccessWhenTheyCoincide() {
        val a = SfxArbiter()
        assertEquals(A.PLAY, a.decide(Sfx.SAVE, 1_000))
        assertEquals(A.PLAY_REPLACING_PREVIOUS, a.decide(Sfx.TROPHY, 1_050))
        assertEquals(A.SKIP, a.decide(Sfx.SUCCESS, 1_100))
        assertEquals(A.SKIP, a.decide(Sfx.LEVEL_UP, 1_200)) // mismo rango que el trofeo: no se pisan
    }

    @Test
    fun lowerRankAfterHigherIsSkippedAndWindowExpires() {
        val a = SfxArbiter()
        assertEquals(A.PLAY, a.decide(Sfx.TROPHY, 0))
        assertEquals(A.SKIP, a.decide(Sfx.SAVE, 500))
        assertEquals(A.PLAY, a.decide(Sfx.SAVE, 5_000))
    }
}
