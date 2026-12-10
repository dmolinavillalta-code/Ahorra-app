# Auditoría de recuperación: código fuente de `gomv-debug-10.apk`

## Identificación de la versión
- Repositorio: dmolinavillalta-code/Ahorra-app, commit **2b0fde12a7e38944af6438df80a02f55a08612fb** ("Logotipo oficial GOMV…").
- La etiqueta `debug-10` apunta a ese commit y la ejecución de GitHub Actions "APK de prueba (Release)" que generó el APK usó ese mismo commit.
- APK: `gomv-debug-10.apk`, 16 127 801 bytes, SHA-256 `8f6d4564a8495a5c78a3291f4dae20d338e7444f2e2d27457a03dd0ea6fd77bd`.
- Comprobación cruzada con el contenido del APK: contiene la cadena "Welcome to GOMV Financial" y "Objetivo en marcha" (strings.xml actual), las clases `FinalCeremony`, `GomvMarkCanvas`, `CreatureCatalogData`; y respecto al APK 9 (commit 75c2b02) solo cambia el recurso `ic_launcher_foreground.xml` (el icono con el logotipo oficial) además del código.
- Limitación: no se puede reproducir el APK byte a byte desde aquí (no hay Android SDK ni red en el entorno de trabajo); la correspondencia se apoya en la etiqueta, la ejecución de CI y la comprobación del contenido.
- Valores sin tocar: applicationId `es.ahorra.app`, versionCode 1, versionName 0.1.0, versiones de dependencias (`gradle/libs.versions.toml`), estructuras de almacenamiento.

## Qué contiene (y qué no)
1. Kotlin: 64 archivos; Java: 0 (el proyecto no usa Java).
2. Módulos: `:core` (JVM puro, lógica y modelo) y `:app` (Android, Compose). Paquetes `es.ahorra.core` y `es.ahorra.app.{data,ui,…}`.
3. Gráficos: icono vectorial (`ic_launcher_foreground.xml`, `ic_notification.xml`, `mipmap-anydpi-v26`), logotipo SVG/PNG en `docs/brand/`, recursos Google Play en `docs/play/`, referencia de criaturas. **No hay fuentes** (se usa la sans del sistema), **ni imágenes de criaturas**: los dibujos se generan por código (`ui/Creature.kt`) y son provisionales.
4. Pantallas Compose: `app/src/main/kotlin/es/ahorra/app/ui/`.
5. Mascotas, colección, evolución, amigos, logros, rachas y objetivos: `core/…/Pets.kt`, `CreatureCatalogData.kt` (generado por `tools/gen_catalog.py`), `Friends.kt`, `Gamification`/`Challenges`, `Ledger.kt`; interfaz en `ui/Pets*.kt`, `FriendsScreen.kt`, `GoalDetailScreen.kt`, `FinalCeremony.kt`. PIN/biometría: `core/…/PinPolicy.kt`, `app/…/data/LockController.kt`, `LockStore.kt`, `ui/BiometricAuth.kt`, `ui/LockScreens.kt`. Copias cifradas con contraseña: `core/…/PasswordCrypto.kt`; datos en `app/…/data/EncryptedStateStore.kt`, `AhorraRepository.kt`; códigos de amigo: `FriendCodec.kt`.
6. Almacenamiento: no hay base de datos SQL; los datos se guardan como un único archivo cifrado (AES-256-GCM, `data/Crypto.kt`, `PayloadCipher.kt`, `StorageFormat.kt`). Copias de seguridad: exportación/importación cifrada (`Ledger.sanitizeImport`).
7. `AndroidManifest.xml` y Gradle: incluidos (`build.gradle.kts`, `app/`, `core/`, `settings.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, wrapper con `gradle-wrapper.jar`, `gradlew`).
8. Compilación: Kotlin 2.4.21, AGP 9.5.0, Gradle 9.6.0, Compose BOM 2026.11.01, compileSdk 37, minSdk 26.
9. Tests: `core/src/test` (92 pruebas), `app/src/test` (cifrado), `app/src/androidTest` (HomeScreenTest). Pruebas del núcleo ejecutadas en esta copia: 92 superadas; comprobación de recursos es/en: correcta. Las pruebas de la app y de interfaz solo las ejecuta GitHub Actions (comprobadas en verde para este commit).
10. Documentación: `README.md`, `docs/ARCHITECTURE.md`, `THREAT_MODEL.md`, `DATA_INVENTORY_AND_PERMISSIONS.md`, `PRIVACY_POLICY_DRAFT.md`, `PLAY_STORE_GUIDE.md`, `LAUNCH_CHECKLIST.md`, `TEST_RESULTS.md`, `docs/creatures/`.
11. Migraciones: no hay esquema SQL; las migraciones son de formato JSON y de catálogo (`Pets.migrateSpeciesId/migrateCollectionId`, `Friends.migrate`, `Ledger.sanitizeImport`, `StorageFormat.kt`).
12. Abrir en Android Studio: archivo raíz Gradle completo; `local.properties` no se incluye (Android Studio lo crea con la ruta del SDK).

## Excluido a propósito (por tu instrucción de no incluir claves) y diferencias con el repositorio
- **`app/ahorra-debug.keystore`**: clave de firma de depuración (estaba en el repositorio). Sin ella, `assembleDebug` falla porque `app/build.gradle.kts` (sin modificar) la referencia como `ahorra-debug.keystore`. Para firmar con la misma firma que el APK 10 hay que restaurar ese archivo del repositorio original (commit 2b0fde1); si se genera otra clave, el APK no podrá instalarse como actualización encima del anterior.
- **Aviso**: `app/build.gradle.kts` contiene en claro la contraseña de esa clave de depuración (`ahorradebug`), tal y como estaba en el repositorio. No se ha modificado para mantener la copia exacta.
- Las claves de la firma real de lanzamiento no existen en el repositorio: el flujo `release.yml` las lee de secretos de GitHub (solo aparecen sus nombres).
- Omitido `tools/__pycache__/gen_logo.cpython-313.pyc`, un archivo compilado subido por error al repositorio (sin valor).
- Carpetas `build/` y similares no se incluyen (no forman parte del repositorio).

## Archivos que faltan
Ninguno del repositorio, salvo los dos excluidos arriba. No se ha reconstruido ni inventado nada.
