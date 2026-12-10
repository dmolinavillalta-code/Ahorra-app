# GOMV — Inventario de funcionalidades (FASE 0)

> **ACTUALIZACIÓN (código fuente v10 recibido):** donde este documento diga que falta el fuente, que hay discrepancia 4 vs 9 afinidades o que no existe cadena de migraciones, está desfasado: el catálogo usa 4 afinidades (el enum conserva 9 por compatibilidad) y se añadió migración v1→v2 con copia previa. Estado real: `CHANGELOG_Y_PENDIENTES.md`.

Fecha: 3 de diciembre de 2026.
Evidencia: **[CÓDIGO]** leído en fuente (solo base antigua) · **[APK]** presencia observada en la APK 10 (clases/recursos; no implica que funcione correctamente) · **[DOC]** solo documentada · **—** no existe.
Estado: ✅ completo · 🟡 parcial · ⬜ falta · 🔒 conservar sin cambios de formato · 🎨 rediseñar.

## A. Núcleo financiero
| Función | Evid. | Estado | Notas |
|---|---|---|---|
| Crear objetivo (nombre, cantidad, moneda, fecha, meses, día de pago) | CÓDIGO+APK | ✅ 🔒 | Límites: 100 objetivos, 20.000 aportaciones, 600 meses, nombre 60, nota 140 |
| Plan mensual con reparto exacto | CÓDIGO | ✅ 🔒 | Sin pérdida de céntimos |
| Aportación regular/extra con nota | CÓDIGO+APK | ✅ 🔒 | Solo confirmadas; fechas futuras rechazadas |
| Pausar/reanudar (meses pausados no rompen racha) | CÓDIGO | ✅ 🔒 | |
| Completar/reabrir, cambio de plan, borrado | CÓDIGO | ✅ 🔒 | |
| Estado «archivado» | — | ⬜ | Requiere migración |
| Categorías, prioridad, notas largas, icono/imagen, descripción | — | ⬜ | `GoalIcons` existe en APK (parcial) |
| Hitos configurables (5/10/25/50/75/90/100 %) | APK parcial | 🟡 | Hay logros 25/50/75 %, no hitos configurables |
| Objetivos recurrentes/flexibles/vinculados/secundarios | — | ⬜ | |
| Multi-moneda sin mezclar | CÓDIGO | 🟡 | `CurrencySummary` en APK; conversión no existe (correcto) |
| Series de progreso por objetivo | APK | 🟡 | `GoalSeries`, `ProgressSeries` |

## B. Seguridad y datos
| Función | Evid. | Estado | Notas |
|---|---|---|---|
| Archivo cifrado AES-256-GCM + Keystore | CÓDIGO+APK | ✅ 🔒 | `ahorra.dat`, alias `ahorra_data_key_v1` |
| Lectura fallida ⇒ no sobrescribir | CÓDIGO | ✅ 🔒 | |
| PIN con política y bloqueo temporal | APK | 🟡 | `PinPolicy`, `Lockout`, `LockStore`; sin fuente |
| Biometría | APK | 🟡 | Biometric 1.1.0; sin fuente |
| Bloqueo de capturas / ocultar en recientes | APK | 🟡 | Opción en Ajustes; implementación sin verificar |
| Exportar plano | CÓDIGO+APK | ✅ 🔒 | `ahorra-copia.json` |
| Exportar/importar con contraseña | APK | 🟡 | Cabecera `AHORRA-ENC1`, PBKDF2-HMAC-SHA256 |
| Importación validada | CÓDIGO | ✅ 🔒 | |
| Borrado total (archivo+clave+recordatorios) | CÓDIGO | ✅ | |
| Recordatorios (WorkManager) | CÓDIGO+APK | ✅ | Versión pública sin importes |

## C. Criaturas y progresión
| Función | Evid. | Estado | Notas |
|---|---|---|---|
| Catálogo 40 familias × 3 etapas | APK | ✅ 🔒 | 120 descripciones; IDs no legibles sin JSON |
| Familia asignada por total ahorrado | APK (texto `pets_total_saved`) | 🟡 | Regla no auditada |
| Evolución permanente (35 %/75 % según memoria del proyecto) | DOC | 🟡 | A verificar en código |
| Rareza (común, rara, épica, legendaria) | APK | ✅ | Prompt pide 5 rarezas (+poco común) ⇒ ampliar |
| Afinidades | APK | 🟡 | 9 `element_*` vs 4 documentadas: **discrepancia** |
| Colección, filtros por familia/etapa/rareza/afinidad, orden | APK | ✅ 🎨 | |
| Eclosión (mantener pulsado) y ceremonia final | APK | ✅ 🎨 | `HatchStage`, `FinalCeremony` |
| Arte 2D/3D real | — | ⬜ | Hoy: dibujo por código (`Creature`, `Glyph`) |
| Personalidad/emociones/animaciones por criatura | — | ⬜ | |
| Escenarios, accesorios, apariencias | — | ⬜ | |
| Mascota compañera con nombre | APK | ✅ | `PetCompanion`, máx. nombre |
| Logros | APK | 🟡 | 13 claves vs 11 categorías pedidas |
| Rachas por meses | CÓDIGO | ✅ 🔒 | No penaliza pausas |
| Niveles (8, por nº de aportaciones) | CÓDIGO+APK | ✅ | |
| Retos (4 tipos) | APK | 🟡 | Sin pausar/descartar verificado |
| Puntos virtuales y tienda | — | ⬜ | Nuevo (Reward Studio) |
| Progress Center (4 dimensiones) | — | ⬜ | |

## D. Social
| Función | Evid. | Estado | Notas |
|---|---|---|---|
| Amigos por código copiable, tarjetas compartibles | APK | ✅ 🔒 | `FriendCodec`, `MAX_FRIENDS`; 100 % local |
| Visitar compañeros y logros de amigos | APK | ✅ | Sin red; no hay sincronización |
| Controles de privacidad granulares | — | ⬜ | |
| Comunidad online | — | ⬜ | Solo propuesta documental (sin backend) |

## E. Interfaz
| Función | Evid. | Estado | Notas |
|---|---|---|---|
| Onboarding, Home, detalle, aportación, ajustes | APK | ✅ 🎨 | |
| Navegación Home/Goals/Insights/Collection/Profile | — | ⬜ | Hoy: pestañas distintas |
| Insights (plan vs real, anual, tendencias) | — | ⬜ | |
| Tema Dark Premium (#080D14 …) | — | ⬜ | Hoy: Midnight Forest #101C19 (memoria del proyecto) |
| Acentos de color | APK | ✅ | 7 `accent_*` |
| Idiomas ES/EN | APK | ✅ | |
| Accesibilidad (TalkBack, movimiento reducido) | APK parcial | 🟡 | `hatch_a11y`; sin auditar |

## F. Negocio y publicación
| Función | Estado |
|---|---|
| GOMV Free/Plus | ⬜ (solo especificación; sin cobros) |
| Recursos Google Play | 🟡 existen en el ZIP descrito por el informe, no recibidos |
| AAB firmado | ⬜ (requiere claves del propietario) |

**Regla de uso de este inventario:** ninguna fila se marcará como completa en el producto final hasta tener la función ejecutándose y probada.
