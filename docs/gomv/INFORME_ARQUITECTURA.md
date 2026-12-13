# Informe de arquitectura — GOMV Prestige 1.0.0

- **Plataforma**: solo Android (Kotlin 2.4.21, AGP 9.5.0, Compose BOM 2026.11.01, Material 3). minSdk 26, targetSdk 36. No hay código iOS ni multiplataforma.
- **Módulos**: `:core` (Kotlin puro, sin Android: modelo, `Ledger`, `PlanCalculator`, `Insights`, `AchievementCatalog`, `Trophies`, `Migrations`, `Friends`) y `:app` (almacenamiento cifrado, bloqueo, recordatorios con WorkManager, interfaz Compose).
- **Estado**: un único `AppState` inmutable; toda mutación pasa por funciones puras de `Ledger` (resultado `Ok`/`Rejected`) y se guarda de forma atómica y cifrada. Versión de formato actual: **3**.
- **Almacenamiento**: `ahorra.dat` cifrado AES-256-GCM, clave `ahorra_data_key_v1` en Android Keystore, AAD `ahorra:v1`; DTO kotlinx-serialization (`StorageFormat.kt`) con `ignoreUnknownKeys` (lo retirado se ignora al leer).
- **Migraciones**: `Migrations.upgrade` encadena v1→v2→v3; `AhorraRepository.upgradeIfNeeded` guarda copia cifrada `pre-v<N>` antes de reescribir.
- **Trofeos**: 51 definiciones con predicados puros (`AchievementCatalog`); `Trophies.sync` registra desbloqueos de forma idempotente y monótona (un trofeo no se pierde si se borran datos); 4 acabados (grafito, plata, oro, platino) derivados de la rareza; 6 insignia (flagships). Sin puntos, monedas ni tienda.
- **Interfaz**: 5 pestañas — Inicio, Objetivos, Análisis, Colección, Perfil. Componentes reutilizables: `PremiumButton`, `ProgressBar`, `TrophyImage`, `GomvLogo` (logotipo original, vectorial, sin cambios), `GomvSymbol` (nuevo símbolo, recurso `gomv_symbol.webp`).
- **Retroalimentación**: `Feedback` (sonido breve configurable, vibración, reducir movimiento por defecto según la escala de animación del sistema; SoundPool con uso de sonificación, respeta el silencio).
- **Recursos**: 51 imágenes de trofeo WebP 320 px (~1 MB en total), 6 sonidos WAV cortos, símbolo 512 px sin pérdida (18 KB). Textos ES/EN generados por `tools/gen_v2_text.py` con comprobación contra el núcleo.
- **Deuda conocida**: arte de trofeos procedural v1 (vectorial, no de estudio); sonidos `success` y `unlock` existen pero solo se usan `tap/save/trophy/levelup`.
