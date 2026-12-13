# Informe de eliminación del sistema de mascotas

## Qué se eliminó
| Capa | Elementos |
|---|---|
| Núcleo | `Pets.kt`, `CreatureCatalogData.kt` (120 formas), `Rewards.kt` (puntos, tienda, equipar), `Goal.petName/petSpecies/petStage`, `AppState.collection`, `Purchase`, límites y razones de rechazo asociados, `PetCompanion` en tarjetas de amigos, enum antiguo `Achievement` |
| Almacenamiento | campos `petName/petSpecies/petStage`, `collection`, `pointsEarned`, `purchases`, `equipped`, `companions` en los DTO |
| Interfaz | `Creature.kt`, `HatchStage.kt`, `PetCatalog.kt`, `PetViews.kt`, `PetsScreen.kt`, `FinalCeremony.kt` (sustituida por `GoalCompleteCeremony`, con trofeo), botón "mantén para incubar" y ceremonia de eclosión en Nuevo objetivo (ahora botón normal "Crear objetivo"), diálogos de evolución y de especie desbloqueada, ruta `creatures`, tienda, XP y puntos del perfil, insignias antiguas |
| Recursos | 120 imágenes de criaturas y sus documentos (`docs/creatures`), `tools/gen_catalog.py`, ~170 cadenas ES/EN (mascotas, huevo, rareza, afinidad, tienda, puntos), 11 trofeos de mascotas (imágenes y textos) |
| Notificaciones | los recordatorios no mencionaban mascotas; sin cambios |

## Impacto en datos de personas usuarias
- **Se conserva íntegro**: objetivos, aportaciones, hitos, retos, ajustes, PIN, amigos (nombre, nivel, racha), trofeos que siguen en el catálogo.
- **Se descarta**: nombre y especie de la mascota de cada objetivo, colección de formas, puntos, compras/equipado, y los 11 trofeos que dependían de mascotas.
- **Estrategia segura**: al abrir con formato v2, `AhorraRepository.upgradeIfNeeded` guarda primero una copia cifrada `pre-v2` (misma clave y mismo cifrado) y solo entonces migra. Los campos retirados se ignoran al leer (`ignoreUnknownKeys`), por lo que nunca provocan fallos. La copia `pre-*` se borra con "Borrar todos los datos".
- Los trofeos de mascotas descartados eran logros de un sistema retirado; no representaban dinero. Los puntos eran virtuales, sin valor monetario.
- Tarjetas de amigos antiguas siguen siendo legibles: se ignoran sus campos de mascotas.

## Verificación
- Núcleo: pruebas `migrationFromV2KeepsFinancialDataAndDropsOnlyRetiredTrophies`, `noRetiredPetOrPointsTrophiesRemainInTheCatalog`, `progressCenterReportsTrophiesNotPoints` (ver `TEST_RESULTS.md`).
- Búsqueda de referencias en código y recursos: sin coincidencias funcionales de mascota/criatura/especie/huevo/eclosión (ver informe de pruebas). El texto de este informe y de la documentación histórica (p. ej. auditoría) puede nombrar el sistema retirado.
- Pendiente: probar la migración con un archivo real v2 en un dispositivo (no ejecutado).
