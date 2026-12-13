# Mapa de eventos sonoros y hápticos (GOMV Prestige 1.1)

Sonidos sintetizados por `tools/sounds/gen_sounds.py` (44,1 kHz, 16 bit, mono, ADSR, sin recortes; determinista). Motor: `Feedback` (alias `HapticAndSoundEngine`), SoundPool precargado en `AhorraApp.onCreate`. Solo suena con el timbre del sistema en modo normal y si el ajuste Sonido está activo; la vibración respeta el ajuste Vibración; sin permiso `VIBRATE` (se usan las constantes hápticas de la vista).

| Sonido | Evento | Háptico |
|---|---|---|
| `sfx_tap` | cambio de pestaña; chips de importe rápido | tick suave |
| `sfx_key` (tono sube con el dígito) | teclado de importes y teclado de PIN | tick suave |
| `sfx_swipe_tick` | cada cuarto de recorrido al deslizar para guardar; escalones de aportación rápida; arrastre del gráfico | tick de reloj / umbral |
| `sfx_save` | aportación registrada; objetivo creado | tick / doble pulso |
| `sfx_success` | objetivo completado | doble pulso |
| `sfx_trophy` | trofeo desbloqueado | doble pulso |
| `sfx_levelup` | subida de nivel | — |
| `sfx_unlock` | desbloqueo con PIN o biometría | — |
| `sfx_error` | PIN incorrecto, validación rechazada | rechazo |

No conectado: apertura/cierre de modales (solo los ya listados; no se añadió sonido a diálogos para no saturar).
