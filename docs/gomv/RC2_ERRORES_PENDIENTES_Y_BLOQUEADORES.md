# RC2 — Errores conocidos, riesgos residuales y bloqueadores

## Corregido en RC2
- **R2-01 (media):** la importación sobrescribía los datos sin copia previa → ahora `ahorra.dat.pre-import[.n]` antes de escribir; si falla la copia no se importa.
- Ningún otro defecto reproducible encontrado en lógica financiera/trofeos tras 19 pruebas nuevas en `core` y 6 en `:app` (ver abajo).

## Abiertos
| ID | Descripción | Gravedad | Estado |
|---|---|---|---|
| R2-02 | Sin pruebas en dispositivo físico (sonido, háptica, gestos, TalkBack, biometría, SAF, rendimiento) | Alta (bloquea producción) | Pendiente (plan en `RC2_PLAN_PRUEBAS_FISICAS_Y_PILOTO.md`) |
| R2-03 | Sin clave de subida ni AAB firmado | Alta | Bloqueado (propietario) |
| R2-04 | S-01: contraseña del keystore de depuración pública | Baja | Aceptado, documentado |
| R2-05 | Bloqueo progresivo del PIN depende del reloj del dispositivo | Baja | Documentado |
| R2-06 | Exportación sin contraseña disponible (con aviso) | Baja | Decisión de producto abierta |
| R2-07 | Copias `pre-import`/`pre-v*` se acumulan sin límite | Baja | Pendiente (limitar a las últimas N) |
| R2-08 | Sin recordatorio de copia de seguridad (los datos se pierden al desinstalar) | Media | Propuesto, no implementado |
| R2-09 | Licencias y versiones desactualizadas sin escáner automático | Baja | Pendiente |
| R2-10 | Política de privacidad, Data safety, capturas, clasificación: sin hacer | Alta para publicar | Pendiente (propietario) |
| R2-11 | Actualización RC1→RC2 y migración con datos reales: solo probadas con datos sintéticos | Media | Verificado parcialmente |

## ¿Se recomienda RC2?
**Como candidata a pruebas cerradas/piloto: sí.** Como versión de producción: **no todavía**; cumple los criterios de ausencia de errores críticos conocidos, operaciones financieras y persistencia cubiertas por pruebas automáticas, cifrado y exportación revisados, pero faltan pruebas en dispositivo, clave de firma y publicación (R2-02, R2-03, R2-10).
