package es.ahorra.app.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.HapticFeedbackConstants as H
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import es.ahorra.app.R

/** Los nueve sonidos de GOMV (sintetizados por `tools/sounds/gen_sounds.py`; mapa de eventos en docs/gomv/MAPA_SONORO.md). */
enum class Sfx(val res: Int) {
    TAP(R.raw.sfx_tap), KEY(R.raw.sfx_key), SWIPE_TICK(R.raw.sfx_swipe_tick), SAVE(R.raw.sfx_save),
    SUCCESS(R.raw.sfx_success), UNLOCK(R.raw.sfx_unlock), TROPHY(R.raw.sfx_trophy), LEVEL_UP(R.raw.sfx_levelup),
    ERROR(R.raw.sfx_error),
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
    /** Intensidad 0 = suave, 1 = normal. Sonido: volumen; vibración: patrones más sobrios (un solo pulso). */
    var soundLevel by mutableStateOf(1); private set
    var hapticLevel by mutableStateOf(1); private set

    private var pool: SoundPool? = null
    private val ids = HashMap<Sfx, Int>()
    private val ready = HashSet<Int>()
    private var started = false
    private var audio: AudioManager? = null

    @Synchronized
    fun init(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        audio = app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        soundEnabled = prefs.getBoolean("sound", true)
        hapticsEnabled = prefs.getBoolean("haptics", true)
        soundLevel = prefs.getInt("sound_level", 1).coerceIn(0, 1)
        hapticLevel = prefs.getInt("haptic_level", 1).coerceIn(0, 1)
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
        val sp = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attrs).build()
        sp.setOnLoadCompleteListener { _, sampleId, status -> if (status == 0) synchronized(ready) { ready.add(sampleId) } }
        Sfx.entries.forEach { ids[it] = sp.load(app, it.res, 1) }
        pool = sp
    }

    fun setSound(context: Context, on: Boolean) { soundEnabled = on; save(context, "sound", on) }
    fun setHaptics(context: Context, on: Boolean) { hapticsEnabled = on; save(context, "haptics", on) }
    fun setReducedMotion(context: Context, on: Boolean) { reducedMotion = on; save(context, "reduced_motion", on) }

    fun setSoundLevel(context: Context, level: Int) { soundLevel = level.coerceIn(0, 1); context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("sound_level", soundLevel).apply() }
    fun setHapticLevel(context: Context, level: Int) { hapticLevel = level.coerceIn(0, 1); context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("haptic_level", hapticLevel).apply() }

    private fun save(context: Context, key: String, value: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(key, value).apply()
    }

    /** Solo suena con el timbre del sistema en modo normal: en silencio o vibración no se reproduce nada. */
    private fun audible(): Boolean = soundEnabled && (audio?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL) == AudioManager.RINGER_MODE_NORMAL

    /** [rate] 0,5–2,0 cambia el tono (se usa en el teclado para dar una ligera variación por dígito). */
    fun play(sfx: Sfx, rate: Float = 1f, volume: Float = 0.8f) {
        if (!audible()) return
        val id = ids[sfx] ?: return
        if (synchronized(ready) { id !in ready }) return
        val now = android.os.SystemClock.elapsedRealtime()
        val action = arbiter.decide(sfx, now)
        if (action == SfxArbiter.Action.SKIP) return
        if (action == SfxArbiter.Action.PLAY_REPLACING_PREVIOUS) lastCeremonyStream.takeIf { it != 0 }?.let { pool?.stop(it) }
        val v = if (soundLevel == 0) volume * 0.45f else volume
        val stream = pool?.play(id, v, v, 1, 0, rate.coerceIn(0.5f, 2f)) ?: 0
        if (arbiter.rank(sfx) > 0) lastCeremonyStream = stream
    }

    private val arbiter = SfxArbiter()
    private var lastCeremonyStream = 0

    /** Sonido + háptico del teclado numérico; el tono sube un poco con el dígito. */
    fun key(view: View, digit: Int = 0) {
        play(Sfx.KEY, 0.9f + (digit.coerceIn(0, 9)) * 0.03f, 0.6f)
        tick(view)
    }

    /** Tick suave (marcar un dígito, cambiar de pestaña). */
    fun tick(view: View) {
        if (hapticsEnabled) view.performHapticFeedback(H.CONTEXT_CLICK)
    }

    /** Pulso seco al cruzar un umbral (gesto de deslizar). */
    fun threshold(view: View) {
        play(Sfx.SWIPE_TICK, 1f, 0.5f)
        if (hapticsEnabled) view.performHapticFeedback(if (android.os.Build.VERSION.SDK_INT >= 30) H.GESTURE_THRESHOLD_ACTIVATE else H.CLOCK_TICK)
    }

    /** Tick de arrastre (cada paso de un slider o gesto). */
    fun drag(view: View) {
        play(Sfx.SWIPE_TICK, 1f, 0.35f)
        if (hapticsEnabled) view.performHapticFeedback(H.CLOCK_TICK)
    }

    /** Doble pulso expansivo: objetivo completado y trofeos. */
    fun celebrate(view: View) {
        if (!hapticsEnabled) return
        if (hapticLevel == 0) { view.performHapticFeedback(H.CONTEXT_CLICK); return }
        view.performHapticFeedback(H.LONG_PRESS)
        view.postDelayed({ view.performHapticFeedback(if (android.os.Build.VERSION.SDK_INT >= 30) H.CONFIRM else H.LONG_PRESS) }, 120)
    }

    /** Navegación relevante (abrir una sección): sonido muy suave + tick. Sin sonido al desplazarse. */
    fun navigate(view: View) {
        play(Sfx.TAP, 0.85f, 0.4f)
        tick(view)
    }

    /** Error de validación o PIN incorrecto: sonido grave apagado y háptico de rechazo. */
    fun error(view: View) {
        play(Sfx.ERROR, 1f, 0.7f)
        if (hapticsEnabled) view.performHapticFeedback(if (android.os.Build.VERSION.SDK_INT >= 30) H.REJECT else H.LONG_PRESS)
    }
}

/** Nombre de la especificación: motor central de sonido y háptica. */
typealias HapticAndSoundEngine = Feedback
