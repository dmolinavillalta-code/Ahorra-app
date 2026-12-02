# GOMV (antes "Ahorra")

App Android de **seguimiento de objetivos de ahorro**: eliges cuánto quieres ahorrar, para qué y en cuánto tiempo, y la app
calcula tu aportación mensual, registra tu progreso y te motiva con rachas, niveles y logros, sin azar ni presión.

- **Modelo A (v1):** la app **no mueve dinero**. El dinero sigue en tu banco; tú anotas lo que ahorras.
- **Privacidad:** sin cuenta, sin servidor, **sin permiso de Internet**, datos cifrados en el móvil (AES-256-GCM + Android Keystore).
- Español (por defecto) e inglés. Tema claro/oscuro. `minSdk 26`, `targetSdk 36`.

## Estado honesto

| | |
|---|---|
| Núcleo de negocio (`core/`) | ✅ Compilado y probado: **82 pruebas pasan** (también en CI) |
| App Android (Compose) | ✅ **Compila, pasa lint y pruebas unitarias en GitHub Actions** |
| Interfaz en dispositivo real | ⚠️ Pruebas automáticas mínimas en emulador; **sin revisión manual en móviles distintos, accesibilidad ni rendimiento** |
| Capa Android de bloqueo (`LockStore`, `LockController`) | ⚠️ Sin pruebas automáticas (la lógica de PIN/bloqueo sí está probada en `core`) |
| APK de prueba | ✅ Firmado con una clave de **depuración** pública del repositorio: solo para uso personal |
| AAB de publicación y Google Play | ❌ No realizados: requieren tu clave de firma y tu cuenta de desarrollador (ver `docs/PLAY_STORE_GUIDE.md`) |

Fase 2.1: mascotas coleccionables (se incuban manteniendo pulsado al crear un objetivo; 45 especies con 3 fases evolutivas propias; especie y rareza solo por ahorro total, sin azar), álbum de colección, amigos sin servidor (tarjetas compartidas a mano) y un único color naranja pastel.

Fase 2: bienvenida y bloqueo (PIN de 6 dígitos, huella opcional, bloqueo automático, ocultar contenido), copias cifradas con
contraseña, rediseño con animaciones, gráfica de evolución, iconos por objetivo, niveles, logros y retos opcionales.

Detalle completo en [`docs/TEST_RESULTS.md`](docs/TEST_RESULTS.md).

## Cómo compilar

**Opción 1: Android Studio (la más simple).** Abre la carpeta; sincroniza Gradle; ejecuta `app`.
**Opción 2: línea de comandos** (JDK 17 + Android SDK con `ANDROID_HOME`):
```bash
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```
**Opción 3: GitHub Actions (sin instalar nada).** Sube el repositorio y ejecuta el workflow *CI*; el APK debug queda como artefacto.
**Solo el núcleo, sin Android SDK:** `./tools/run_jvm_tests.sh` (JDK 17+; descarga el compilador de Kotlin desde GitHub).

## Estructura
```
core/            Reglas de negocio (Kotlin puro)           -> docs/ARCHITECTURE.md
app/             App Android (Compose)
docs/            Arquitectura, privacidad (borrador), inventario de datos, amenazas, guía de Play, pendientes, resultados
tools/           Verificador de recursos y ejecutor de pruebas sin Gradle
.github/         CI y release (AAB firmado con secretos)
```

## Documentación
[Arquitectura y modelo financiero](docs/ARCHITECTURE.md) · [Política de privacidad (borrador)](docs/PRIVACY_POLICY_DRAFT.md) ·
[Datos y permisos](docs/DATA_INVENTORY_AND_PERMISSIONS.md) · [Modelo de amenazas](docs/THREAT_MODEL.md) ·
[Guía de Google Play](docs/PLAY_STORE_GUIDE.md) · [Pendientes y costes](docs/LAUNCH_CHECKLIST.md) · [Resultados de pruebas](docs/TEST_RESULTS.md)

> Esto no es asesoramiento legal ni financiero. La política de privacidad y la viabilidad regulatoria requieren revisión de un profesional.

Fase 3: sistema de mascotas rehecho (45 especies, 9 elementos, líneas evolutivas propias dibujadas por código), pantalla de aportación premium, iconos propios y transición de retroceso tipo página. Verificado solo en CI (compilación, lint, pruebas de núcleo y de interfaz en emulador); sin revisión visual en un móvil real por mi parte.


## Fase 4: identidad GOMV

- La app pasa a llamarse **GOMV**. El identificador interno (`es.ahorra`) y el prefijo del código de amigos
  (`AHORRA-AMIGO1:`) no cambian, para no romper datos ni códigos ya generados.
- Identidad GOMV Financial: tinta verde (#101C19), esmeralda, marfil (#F4F6F2) y gris plata, sans del sistema. Logotipo oficial aportado por la persona
  responsable del proyecto (referencia en `docs/brand/gomv-logo-official-reference.png`); su geometría se midió sobre ese archivo y se regenera con
  `tools/gen_logo.py` (SVG/PNG en `docs/brand/`, icono vectorial y `Rings.kt`). Recursos para Google Play en `docs/play/`. Nada de esto se ha visto aún en un dispositivo.
- Nueva eclosión: escena de tinta con rayos finísimos, bisel de 60 marcas, huevo de porcelana con detalles dorados,
  destello breve y ficha de revelado con la rareza como acento. Sin confeti ni efectos infantiles.
- Las mascotas no se han tocado (se sustituirán cuando haya un diseño nuevo).
- Verificación: solo CI (compilación, lint, pruebas). No se ha visto la app en un dispositivo.

## Fase 5: ecosistema de criaturas (catálogo v1)

- 40 familias x 3 etapas = 120 especies, con sus nombres y afinidades (Tierra, Brasa, Chispa, Luz), tomadas de
  `docs/creatures/ahorra_species_catalog_v1.json` (se genera `CreatureCatalogData.kt` con `tools/gen_catalog.py`).
- La familia de cada huevo depende solo del ahorro total; la evolución depende del avance del objetivo (vigía al 35 %,
  guardián al 75 %) y es permanente (se guarda en el objetivo).
- Colección de 120 formas con filtros (afinidad, rareza, etapa, familia, descubiertas) y orden; ficha con línea evolutiva.
- Las copias y tarjetas de amigos anteriores se migran: cada especie antigua pasa a la familia equivalente.
- Las ilustraciones son PROVISIONALES (dibujadas por código según el animal de inspiración); las definitivas no existen aún.
