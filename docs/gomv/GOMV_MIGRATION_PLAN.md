# GOMV — Plan de migración (FASE 0)

> **ACTUALIZACIÓN (código fuente v10 recibido):** donde este documento diga que falta el fuente, que hay discrepancia 4 vs 9 afinidades o que no existe cadena de migraciones, está desfasado: el catálogo usa 4 afinidades (el enum conserva 9 por compatibilidad) y se añadió migración v1→v2 con copia previa. Estado real: `CHANGELOG_Y_PENDIENTES.md`.

Fecha: 3 de diciembre de 2026. Principio: **ningún dato del usuario se pierde ni se reinterpreta en silencio.**

## 1. Identificadores y formatos a conservar (observados en APK 10)
| Elemento | Valor | Regla |
|---|---|---|
| `applicationId` / namespace | `es.ahorra.app` | No cambiar |
| Archivo de estado | `ahorra.dat` | No renombrar sin migración |
| Alias de clave Keystore | `ahorra_data_key_v1` | No borrar; nuevas claves con alias nuevo |
| AAD de GCM | `ahorra:v1` | Los datos v1 se leen siempre con este AAD |
| Cabecera de exportación cifrada | `AHORRA-ENC1` | El importador debe seguir aceptándola |
| Exportación | `ahorra-copia.json` | Seguir importando |
| Tarea WorkManager | `ahorra_daily_reminder` | Mantener o migrar explícitamente |
| Firma | Cert. `CN=Ahorra personal debug`, huella en la revisión de seguridad | Misma clave o no hay actualización |
| `versionCode` | 1 en el ZIP antiguo; el de APK 10 no verificado | Siempre mayor que el instalado |

## 2. Bloqueos previos (decisión del propietario)
- **R-01:** entregar `GOMV_SOURCE_VERSION_10.zip`. Sin él no puedo leer el formato real de `StateDto` v10 (criaturas, amigos, retos, bloqueo) ni escribir una migración fiable.
- **R-02:** localizar el keystore debug original (S-01).
- **R-03:** entregar el catálogo JSON de criaturas (fuente de verdad de IDs).
- **R-04:** una copia de datos de prueba exportada de una instalación v10 (sin datos personales reales).

## 3. Estrategia técnica
1. **Copia inalterada** del ZIP y de la APK 10 con su hash.
2. **Línea base:** exportar datos de prueba desde la v10 instalada; guardar JSON y archivo cifrado.
3. **Migraciones versionadas en el núcleo (JVM puro):** `Migration(from, to)` encadenadas; `AppState.CURRENT_VERSION` pasa de N a N+1. Cada paso es una función pura probada con datos de la línea base.
4. **Cambios aditivos:** campos nuevos con valor por defecto (categoría, prioridad, hitos, puntos, historial de canjes, estado archivado). No se eliminan ni renombran campos existentes.
5. **Copia previa automática:** antes de migrar, copiar `ahorra.dat` a `ahorra.dat.pre-vN` (no sobrescribir copias previas: sufijo único). Se borra solo tras N arranques correctos y con aviso.
6. **Escritura:** tmp + `fsync` + renombrado atómico (ya existente). Si la migración falla → estado `Unreadable`, se mantiene el archivo original y se informa.
7. **Integridad tras migrar:** mismo número de objetivos y aportaciones; suma de importes por objetivo idéntica; IDs únicos; logros y criaturas conseguidos ⊇ los de antes.
8. **Enums:** nuevos valores solo se añaden; los desconocidos se leen con valor de reserva, nunca excepción que descarte el archivo.
9. **Criaturas:** IDs y relaciones evolutivas intactos; el arte se enlaza por ID en un mapa de recursos nuevo.
10. **Puntos virtuales:** arrancan en un saldo calculado de forma determinista a partir del historial (sin generar recompensas retroactivas duplicadas), con registro de transacciones idempotente.

## 4. Pruebas obligatorias (a ejecutar cuando haya entorno)
- Unitarias: cada migración con datos de la línea base; ida y vuelta de exportación; idempotencia al migrar dos veces.
- Integración: actualizar encima de una instalación v10 de prueba (misma firma) y comprobar que se conservan objetivos, aportaciones, criaturas, amigos, logros, PIN, biometría y ajustes.
- Fallo inyectado: corte de escritura a mitad; datos corruptos; archivo de versión futura.
Estado actual: **ninguna ejecutada** (sin SDK ni código v10).

## 5. Qué no se hará
Cambiar `applicationId`, introducir Room/SQLite/Firebase, regenerar la firma, reiniciar preferencias o PIN, desinstalar la app original.
