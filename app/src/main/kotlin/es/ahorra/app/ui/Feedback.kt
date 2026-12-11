package es.ahorra.app.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import es.ahorra.app.R

/** Los seis sonidos de GOMV (sintetizados por `tools/sounds/gen_sounds.py`). */
enum class Sfx(val res: Int) {
    TAP(R.raw.sfx_tap), SAVE(R.raw.sfx_save), SUCCESS(R.raw.sfx_success),
    UNLOCK(R.raw.sfx_unlock), TROPHY(R.raw.sfx_trophy), LEVEL_UP(R.raw.sfx_levelup),
}

/**
 * Sonido, vibración y movimiento reducido. Son preferencias del dispositivo (no datos del usuario): no se cifran,
 * no se exportan y no salen del móvil. Los sonidos usan el canal de "sonificación" del sistema, así que respetan el
 * modo silencio y el volumen; la vibración respeta el ajuste de respuesta háptica del sistema.
 */
object Feedback {
    private const val PREFS = "gomv_feedback"
    var soundEnabled by mutableStateOf(true); private set
    var hapticsEnabled by mutableStateOf(true); private set
    var reducedMotion by mutableStateOf(false); private set

    private var pool: SoundPool? = null
    private val ids = HashMap<Sfx, Int>()
    private val ready = HashSet<Int>()
    private var started = false

    @Synchronized
    fun init(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        soundEnabled = prefs.getBoolean("sound", true)
        hapticsEnabled = prefs.getBoolean("haptics", true)
        reducedMotion = if (prefs.contains("reduced_motion")) {
            prefs.getBoolean("reduced_motion", false)
        } else {
            // Por defecto sigue el ajuste del sistema "quitar animaciones".
            runCatching { Settings.Global.getFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }.getOrDefault(false)
        }
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val sp = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attrs).build()
        sp.setOnLoadCompleteListener { _, sampleId, status -> if (status == 0) synchronized(ready) { ready.add(sampleId) } }
        Sfx.entries.forEach { ids[it] = sp.load(app, it.res, 1) }
        pool = sp
    }

    fun setSound(context: Context, on: Boolean) { soundEnabled = on; save(context, "sound", on) }
    fun setHaptics(context: Context, on: Boolean) { hapticsEnabled = on; save(context, "haptics", on) }
    fun setReducedMotion(context: Context, on: Boolean) { reducedMotion = on; save(context, "reduced_motion", on) }

    private fun save(context: Context, key: String, value: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(key, value).apply()
    }

    fun play(sfx: Sfx) {
        if (!soundEnabled) return
        val id = ids[sfx] ?: return
        if (synchronized(ready) { id !in ready }) return
        pool?.play(id, 0.8f, 0.8f, 1, 0, 1f)
    }

    fun tick(view: View) {
        if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun celebrate(view: View) {
        if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
}
