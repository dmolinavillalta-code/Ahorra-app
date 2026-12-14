# Auditoría inicial contrastada con `gomv-debug-12.apk` y el código fuente

Base: repositorio completo (rama `gomv-v2`, equivalente a la versión 12) y su estado actual en `prestige`. Se tiene el proyecto fuente completo, por lo que todas las modificaciones se hicieron sobre él (no sobre el APK).

## Correspondencia de componentes citados
| Componente | Existía en fuente v12 | Estado en RC |
|---|---|---|
| HomeScreen, GoalsScreen, NewGoalScreen, ProfileScreen, InsightsScreen, SettingsScreen, FriendsScreen, TrophyScreens | sí, funcionales | conservados y mejorados |
| AchievementCatalog | sí | conservado (51 trofeos, 6 categorías visibles) |
| BiometricAuth, LockController, AhorraRepository, ReminderWorker, ImportOutcome | sí | conservados sin cambios de seguridad |
| PetsScreen, PetAvatar, PetCompanionDto | sí | **eliminados** (ver informe de mascotas) |

Que una clase aparezca en el binario no prueba que la función estuviera completa: la verificación se hizo leyendo el código y con pruebas (ver informe de pruebas).

## Texto "Lorem ipsum"
Aparece en `classes10.dex` del **APK de depuración**. No está en el código fuente ni en los recursos (búsqueda sin coincidencias). Procede de `androidx.compose.ui:ui-tooling`, que se incluye solo con `debugImplementation` (proveedor de textos de ejemplo para vistas previas). No se muestra al usuario y no forma parte de las compilaciones release. Verificado: búsqueda en fuentes y en el dex; no verificado: contenido del dex del release firmado (no se ha generado).

## Arquitectura, módulos, persistencia, navegación
Ver `INFORME_ARQUITECTURA.md`. Dependencias directas: AndroidX (core, activity, navigation, lifecycle, WorkManager, Biometric), Compose BOM/Material 3, kotlinx-serialization y coroutines. Sin Room, Firebase ni red.

## Errores y riesgos hallados (en toda la transformación)
- Trofeo `growth` vacío (0 bytes) en el APK 13 → corregido y vigilado por script.
- S-01: contraseña del keystore de depuración en texto plano (clave pública de depuración; abierta, ver seguridad).
- Duplicación de sistemas de logros (insignias y trofeos) → unificado.
- Animación de desbloqueo de trofeo que no animaba → corregida.

## Conservar / eliminar / mejorar
Conservar: núcleo `:core`, cifrado, PIN/biometría, recordatorios, importar/exportar, retos mensuales, amigos (tarjeta). Eliminado: mascotas, puntos, tienda, insignias duplicadas. Mejoras ejecutadas: ver `CAMBIOS_RESPECTO_V12.md`.
