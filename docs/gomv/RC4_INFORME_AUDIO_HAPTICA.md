# RC4 — Auditoría de audio y háptica (un solo motor: `Feedback`/SoundPool)
Medido sobre los 9 WAV (mono 16-bit 44,1 kHz; análisis con script, no escucha):
| Sonido | Duración | Pico | Frec. aprox. | Peso |
|---|---|---|---|---|
| tap | 80 ms | −2,9 dBFS | ~1 kHz | 6 KB |
| key | 70 ms | −2,9 | ~0,6 kHz | 6 KB |
| swipe_tick | 30 ms | −2,9 | ~4,3 kHz | 2 KB |
| save | 720 ms | −2,9 | ~1 kHz | 62 KB |
| unlock | 800 ms | −2,9 | ~1 kHz | 68 KB |
| error | 400 ms | −2,9 | ~150 Hz | 34 KB |
| success | 1,2 s | −2,9 | ~0,8 kHz | 103 KB |
| trophy | 1,8 s | −2,9 | ~1,1 kHz | 155 KB |
| levelup | 2,3 s | −2,9 | ~0,6 kHz | 198 KB |
Hallazgos: (1) todos normalizados al mismo pico, así que la **discreción la dan los volúmenes de reproducción** (toque 0,6–0,8, tecla 0,6, tick 0,5); sin DC apreciable ni clics finales (cola 0). (2) **Eventos duplicados reales:** una misma aportación podía lanzar a la vez guardar + objetivo completado + trofeo + nivel (hasta ~2,3 s superpuestos). **Corregido** con `SfxArbiter` (mismo motor): rango SAVE/UNLOCK < SUCCESS < TROPHY/LEVEL_UP; dentro de 1,5 s el de mayor rango sustituye al menor y los de igual o menor rango se omiten; los micro-sonidos no se arbitran. Probado en JVM (`SfxArbiterTest`). (3) El sonido de «navegación» reutiliza TAP a 0,4 de volumen (no hay uno propio). (4) El nivel «Suave» multiplica el volumen por 0,45; no se oye audio al desplazarse.
Preferencias, modo silencio (solo suena con timbre normal), háptica del sistema y movimiento reducido: revisados en código; la intensidad de vibración «Suave» usa un único pulso. **No he escuchado ni notado nada en dispositivo: la calidad percibida (agudeza de 4,3 kHz del tick, duración de 2,3 s de level-up) es Pendiente**; si el piloto lo considera largo/agudo se regeneran con `tools/sounds/`.
