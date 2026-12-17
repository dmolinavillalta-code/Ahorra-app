# RC4 — Pruebas de regresión, riesgos pendientes y compatibilidad
## Compatibilidad (Verificado por pruebas/CI)
`applicationId`, firma de depuración (keystore intacto), formato de datos **v4 sin cambios respecto a RC3**, migraciones (v3→v4 probada), formatos de exportación (`AHORRA-ENC1` y JSON) y historial: **no tocados**. El APK se instala encima de RC3/RC2/RC1.
## Regresión (ver resultado de CI en el mensaje de entrega)
JVM `core` (140), `:app` unitarias (incl. `OfficialChannelsTest`, `SfxArbiterTest`, `AccountsFormatTest`, exportación), lint, release R8 + AAB sin firmar, UI en emulador (Inicio, Impact, Instagram, único «Nuevo objetivo»).
## Riesgos pendientes
| ID | Riesgo | Estado |
|---|---|---|
| R4-01 | Sin pruebas ni mediciones en dispositivo (rendimiento, sonido, háptica, resoluciones, TalkBack) | Pendiente |
| R4-02 | Apertura de Instagram sin probar en móviles con/sin la app | Pendiente |
| R4-03 | Textos de Impact sin validación del propietario/legal | Pendiente |
| R4-04 | AAB sin firmar (falta clave de subida del propietario); no se ha firmado nada | Bloqueado |
| R4-05 | Calidad percibida de sonidos (tick agudo, level-up 2,3 s) sin escuchar | Pendiente |
| R4-06 | Contraste: revisados los usos de latón/verde; faltan comprobaciones en todas las pantallas y con fuente 200 % | Parcial |
| R4-07 | Compilación reproducible bit a bit no demostrada | Aceptado |
| R3-03, R3-10, R2-04…R2-11 | Heredados (ver informes RC2/RC3) | Abiertos |
