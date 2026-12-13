# Compilar y mantener GOMV Prestige

## Requisitos
JDK 17+ y Android SDK (compileSdk 37.x según `app/build.gradle.kts`). Sin claves privadas para depurar.

## Comandos
- APK de depuración: `./gradlew :app:assembleDebug` → `app/build/outputs/apk/debug/`.
- Pruebas: `./gradlew :core:test :app:testDebugUnitTest` · lint: `./gradlew :app:lintDebug` · interfaz (emulador): `./gradlew :app:connectedDebugAndroidTest`.
- Núcleo sin Gradle: `./tools/run_jvm_tests.sh`.
- CI: `.github/workflows/ci.yml` (3 trabajos) y `debug-release.yml` (publica un pre-release con el APK de depuración).

## Regenerar recursos
- Textos de trofeos y mapas: `python3 tools/gen_v2_text.py` (falla si la tabla no coincide con `AchievementCatalog.kt`). Al añadir un trofeo: predicado en el núcleo, entrada en `ACH` de `gen_v2_text.py`, entrada en `SPEC` de `tools/trophies/gen_trophies.py`; luego `python3 tools/trophies/gen_trophies.py`, `render_trophies.py <dir>` y convertir a `res/drawable-nodpi/trophy_<id>.webp`.
- Comprobación: `python3 tools/check_resources.py`.
- Símbolo: fuente `brand/gomv_symbol_source.jpg`; derivado `brand/gomv_symbol_512.png` y `res/drawable-nodpi/gomv_symbol.webp` (luminancia→alfa, recortado, sin redibujar).

## Reglas de mantenimiento
No cambiar `applicationId`, ni el keystore de depuración; no tocar `GomvLogo`/`docs/brand` (logotipo original). Cambios de formato de datos: subir `AppState.CURRENT_VERSION`, añadir migración y prueba. Firma de producción: variables `AHORRA_KEYSTORE_*` (ver `release.yml`); nunca en el repositorio.
