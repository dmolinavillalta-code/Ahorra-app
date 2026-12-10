# GOMV — Auditoría técnica (FASE 0)

> **ACTUALIZACIÓN (código fuente v10 recibido):** donde este documento diga que falta el fuente, que hay discrepancia 4 vs 9 afinidades o que no existe cadena de migraciones, está desfasado: el catálogo usa 4 afinidades (el enum conserva 9 por compatibilidad) y se añadió migración v1→v2 con copia previa. Estado real: `CHANGELOG_Y_PENDIENTES.md`.

Fecha: 3 de diciembre de 2026 · Alcance: solo lectura, sin modificar código ni datos.

## 1. Resultado principal

**El código fuente de la versión vigente (`GOMV_SOURCE_VERSION_10.zip`) no ha llegado.** Del código solo está disponible la base antigua (`ahorra-proyecto.zip`, fase 1). La versión vigente (APK 10) solo puede estudiarse por ingeniería inversa de sus metadatos y tablas de cadenas, lo que permite confirmar *qué existe*, pero no auditar *cómo está implementado*.

Consecuencia: la FASE 0 queda completa en lo que el material permite, y **cualquier modificación del código de GOMV Financial está bloqueada** hasta recibir el ZIP correcto (decisión R-01 del plan de migración). Esto es un bloqueo real según el apartado 34 del master prompt (falta de acceso al código), no una decisión mía.

## 2. Archivos recibidos y ausentes

Niveles de evidencia usados en todos los documentos: **[CÓDIGO]** leído en fuente · **[APK]** observado en el binario (clases, recursos, firma) · **[DOC]** solo descrito en documentación.

| Archivo citado en el prompt | Estado | Detalle |
|---|---|---|
| `gomv-debug-10.apk` | **Recibido** | 16.127.801 bytes. SHA-256 `8f6d4564…fd77bd` = hash documentado (coincide). 539 entradas. Es una compilación *debug*. |
| `ahorra-proyecto.zip` | **Recibido** | 135.747 bytes, 117 entradas, 32 archivos `.kt`. Es la base antigua (módulos `:app` y `:core`; sin criaturas, amigos, PIN, biometría ni retos). |
| `INFORME_AUDITORIA_GOMV_SOURCE_VERSION_10.md` | Recibido | Describe un ZIP de 175 entradas y 64 archivos Kotlin que **no es el recibido**. |
| Master prompt | Recibido | Texto completo (1.625 líneas). |
| Logotipo claro y oscuro | Recibidos como imágenes | `gomv-logo-light.png` (trazo oscuro, fondo claro) y `icon-512.png` (trazo marfil sobre fondo oscuro). No hay SVG vectorial fuente. |
| Referencias de figuritas | Recibidas | 3 capturas. Se usan solo como orientación de lenguaje artístico. |
| `GOMV_SOURCE_VERSION_10.zip` | **AUSENTE** | Bloqueo principal. |
| `gomv-debug-6/7/8/9.apk`, `ahorra-debug.apk`, `ahorra-fase2.apk`, `ahorra-fase3.apk` | Ausentes | No bloquean; solo permitirían pruebas de actualización entre versiones. |
| Catálogo JSON/CSV de criaturas y su documentación | Ausentes | La fuente de verdad de IDs/familias/afinidades no está disponible como archivo. |
| `ahorra-debug.keystore` | Ausente (intencionado) | Ver Revisión de seguridad. |

## 3. Qué se ha podido verificar en la APK 10 [APK]

- **Paquete/ID:** `es.ahorra.app`; actividad única `MainActivity`; clase de aplicación `AhorraApp`.
- **Versiones empaquetadas** (archivos `META-INF/*.version`): Compose UI 1.13.0, Material 3 1.5.0, Navigation Compose 2.10.2, Lifecycle 2.11.1, Activity 1.13.0, WorkManager 2.12.0, Biometric 1.1.0, kotlinx-coroutines. Coinciden con el catálogo de la base antigua.
- **Arquitectura:** dos paquetes `es.ahorra.core` (lógica) y `es.ahorra.app` (`data`, `ui`, `work`), consistente con los módulos `:core` y `:app`.
- **Clases de dominio presentes en `core`:** Ledger, MoneyMath, PlanCalculator, Gamification, Challenges, Friends/FriendCard, Pets/PetCompanion, Species/Form/Element/Rarity, Lockout, PinPolicy/PinRecord, PasswordCrypto, GoalSeries/ProgressSeries, `CreatureCatalogDataKt`.
- **Persistencia:** `EncryptedStateStore`, `LockStore`, `FriendCodec`, DTOs (`StateDto`, `GoalDto`, `ContributionDto`, `SettingsDto`, `FriendDto`, `PetCompanionDto`, `ChallengeDto`, `LockDto`). Sin base de datos propia: las tablas Room que aparecen son las internas de WorkManager.
- **Pantallas (clases `*Kt`):** Home, NewGoal, GoalDetail, Contribution, Pets, Friends, Achievements, Settings, Onboarding, LockScreens, HatchStage, FinalCeremony.
- **Catálogo:** 40 descripciones «Forma inicial», 40 «Forma intermedia» y 40 «Forma final» en la tabla de cadenas → coherente con 40 familias × 3 etapas = 120 formas. Etapas «Cría/Vigía/Guardián» presentes en recursos. [APK, solo texto; no se han podido leer IDs ni reglas de evolución]
- **Firma:** bloque APK Signature Scheme v2/v3. Certificado `CN=Ahorra personal debug`, válido del 25/11/2026 al 03/10/2059, huella SHA-256 `01:55:1D:20:0C:B5:AA:6F:4A:DF:FA:C5:C3:AD:2D:38:84:F0:AB:A2:D0:57:A4:E6:2E:9E:A7:5F:B1:6A:F1:42`. Sin firma v1 en META-INF.
- **Identificadores de almacenamiento que no deben cambiar:** archivo `ahorra.dat`, alias Keystore `ahorra_data_key_v1`, AAD `ahorra:v1`, cabecera de exportación cifrada `AHORRA-ENC1`, exportación `ahorra-copia.json`, tarea `ahorra_daily_reminder`.

## 4. Qué se ha leído en código [CÓDIGO] (base antigua, fase 1)

| Área | Hallazgo |
|---|---|
| Dinero | Enteros en unidades menores; reparto exacto (`splitEvenly`); sin `Double` para importes. |
| Persistencia | Un archivo JSON cifrado, escritura atómica (tmp + `fsync` + `ATOMIC_MOVE`), si no se puede descifrar queda `Unreadable` y **nunca se sobrescribe**. |
| Cifrado | AES-256-GCM, clave en Android Keystore (no exportable), IV de 12 bytes generado por el proveedor, AAD `ahorra:v1`. |
| Estado | `AhorraRepository` con `Mutex`, `StateFlow`; valida con el núcleo y guarda *antes* de publicar. |
| Importación | `sanitizeImport` descarta huérfanos, duplicados, importes ≤ 0 y fechas futuras. |
| Versionado de formato | `AppState.CURRENT_VERSION = 1` y `ignoreUnknownKeys`. **No hay cadena de migraciones**: un esquema nuevo necesita migración explícita (ver plan). |
| Pruebas | 43 pruebas JVM documentadas (Money/Plan 14, Ledger 13, Gamification 9, Cipher 7), ejecutadas con un mini-ejecutor propio, no JUnit. `StorageFormat`, `EncryptedStateStore`, `AhorraRepository` y `ReminderWorker` sin pruebas. |
| Build | AGP 9.5.0, Kotlin 2.4.21, Compose BOM 2026.11.01, compileSdk 37.1, targetSdk 36, minSdk 26, `versionCode = 1`. |

En la base antigua el Gradle **no** contiene contraseña de depuración ni firma debug (esa configuración se añadió después, según el informe).

## 5. Estado por área

| Área | Completo | Parcial | Falta / necesita intervención |
|---|---|---|---|
| Objetivos y aportaciones | Núcleo financiero [CÓDIGO] | Categorías, hitos, recurrentes, vinculados no existen | Ampliar modelo con migración |
| Cifrado y claves | Sí [CÓDIGO+APK] | Sin rotación de clave ni migración de formato | Cadena de migraciones |
| PIN y biometría | Presentes [APK] | No auditados (sin fuente) | Auditar al recibir el ZIP |
| Bloqueo de capturas | Opción presente [APK] | Sin verificar implementación | Auditar |
| Exportación/importación | Plano y con contraseña (PBKDF2, `AHORRA-ENC1`) [APK] | Iteraciones PBKDF2 no verificadas | Auditar |
| Criaturas 120 formas | Catálogo textual y dibujo por código [APK] | Arte provisional; sin 2D/3D reales | Biblia artística y arte |
| Amigos y tarjetas | Códigos de amigo locales [APK] | Sin servidor (por diseño) | Solo mejoras locales |
| Logros / retos / niveles | 13 claves de logro, 4 tipos de reto (EARLY, EXTRA, THREE, WEEKS), 8 niveles [APK] | Catálogo muy inferior al pedido (11 categorías) | Rediseño |
| Home/Goals/Insights/Collection/Profile | No | Hay Home, detalle, mascotas, amigos, ajustes | Rediseño de navegación |
| Puntos y tienda (Reward Studio) | No | — | Nuevo |
| Internacionalización | ES/EN [APK] | — | Revisar plurales/divisas |
| Pruebas UI/regresión | Un test Compose en la base antigua | No ejecutadas | Bloqueadas por falta de SDK |
| Compilación | — | — | **No ejecutada**: sin red ni Android SDK en este entorno |

## 6. Discrepancias detectadas

1. **ZIP recibido ≠ ZIP descrito.** El informe de recepción habla de 175 entradas y 64 archivos Kotlin; el ZIP adjunto tiene 117 entradas y 32. El informe es correcto para `GOMV_SOURCE_VERSION_10.zip`, no para este archivo.
2. **Afinidades:** la memoria del proyecto indica 4 afinidades en el catálogo; la APK contiene 9 recursos `element_*` (aire, tierra, eléctrico, fuego, hielo, luz, planta, sombra, agua). Puede ser un resto del sistema anterior de especies. **Sin el catálogo no puedo decidir cuál es la vigente.** No se toca nada hasta aclararlo.
3. **Familias:** las descripciones nombran 36 animales distintos para 40 familias (varios se repiten, p. ej. «ratón»/«ratón de bosque»). No es un error por sí mismo; se comprobará con el JSON.
4. **Estados de objetivo:** el modelo antiguo solo tiene ACTIVE/PAUSED/COMPLETED; el prompt pide también «archivado» y «eliminado». Requiere campo nuevo.

## 7. Qué NO se ha podido hacer

No se ha compilado, ni ejecutado pruebas, ni lint, ni instalado la APK en dispositivo/emulador (sin Android SDK ni red de paquetes). Las 92 pruebas «superadas» del informe de recepción son resultado documentado, no verificado por mí.
