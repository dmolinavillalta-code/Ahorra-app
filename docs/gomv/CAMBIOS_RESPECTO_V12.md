# Registro de cambios respecto a la versión 12 (GOMV Prestige 1.0.0, versionCode 13)

## Eliminado
- Sistema de mascotas completo, puntos virtuales y tienda de recompensas (ver `INFORME_ELIMINACION_MASCOTAS.md`).
- 11 trofeos de mascotas; insignias antiguas duplicadas; XP.
- Documentación y arte de criaturas.

## Añadido
- Colección de trofeos como sistema central: 51 trofeos con acabados grafito, plata, oro y platino; 4 nuevos: primera semana de constancia, colchón de seguridad, plan a largo plazo, al ritmo del plan. Ninguno exige cantidades de dinero ni premia deuda o ahorro compulsivo.
- Nuevo símbolo GOMV como segundo identificador (bienvenida, perfil, Acerca de). Logotipo original sin cambios.
- Inicio: pendiente por ahorrar, próximas aportaciones (3), acceso a la colección.
- Ceremonia al completar un objetivo con el trofeo "Objetivo completado".
- Botón estándar "Crear objetivo".
- Formato de datos v3 con migración v2→v3 y copia cifrada previa.

## Cambiado
- Tarjeta de amigos: nombre, nivel, racha y número de trofeos.
- Perfil: progreso de trofeos e insignias en lugar de colección de criaturas.
- versionCode 1→13, versionName `1.0.0-prestige` (applicationId y firma sin cambios).

## Sin cambios
applicationId `es.ahorra.app`, keystore, paleta, logotipo original, cifrado, PIN/biometría, permisos (solo notificaciones y biometría), sin red.

---
# Actualización 1.1.0-prestige (versionCode 14): acabado final
- **Corregido**: `trophy_growth.webp` estaba vacío (0 bytes) en el APK 13; regenerado. `check_resources.py` ahora falla ante recursos de 0 bytes o sonidos diminutos.
- **Sonido**: 9 sonidos nuevos a 44,1 kHz (tap, key, swipe_tick, save, success, trophy, levelup, unlock, error); motor central con precarga al arrancar y respeto del modo silencio. Mapa en `MAPA_SONORO.md`. Los hápticos ahora respetan el ajuste Vibración (antes algunos lo ignoraban).
- **Visual**: cifras tabulares en toda la tipografía; contador de importes tipo odómetro (`AnimatedRollingAmount`); tarjetas de cristal con filete degradado y compresión 0,96 con muelle (`GlassCard`); resplandores en el saldo (según nivel) y en los anillos; estado "Al día"/"Aportación pendiente" y fecha prevista en cada objetivo; brillo único al completar; entrada escalonada en Inicio y Objetivos.
- **Trofeos**: inclinación 3D con reflejo especular en detalle y desbloqueo; bloqueados con silueta apagada y candado; corregida la animación de aparición del diálogo de desbloqueo (no animaba).
- **Gráfico del objetivo**: curva Bézier de grosor creciente y selector táctil con importe exacto por día.
- **Gestos**: deslizar para guardar en la confirmación de aportación (el botón normal sigue); deslizar una tarjeta de objetivo en Inicio para aportar +5/+10/+20 con aviso y "Deshacer".
- **CI**: añade compilación release con R8 (sin firmar) — superada.

---
# 1.2.0-rc1 (versionCode 15): candidata a lanzamiento
- Trofeos reorganizados en las **6 categorías** pedidas: Primeros pasos, Constancia, Objetivos, Hitos de ahorro, Disciplina, Progreso a largo plazo (los 51 trofeos se conservan; solo cambia su agrupación).
- Aviso visible en Inicio: los importes son anotaciones del usuario; GOMV no guarda ni mueve dinero (no hay integración bancaria).
- CI compila además el AAB de release (sin firmar).
- Nuevos documentos: auditoría inicial, GOMV Impact, monetización, métricas y plan de pruebas con usuarios; informe de seguridad/privacidad ampliado.

## 1.3.0-rc2 (versionCode 16) — Production Validation Candidate
- Seguridad: copia local previa a cada importación (`pre-import`); auditoría documentada de cifrado, PIN, exportación y migraciones (`RC2_AUDITORIAS.md`).
- Pruebas nuevas: `Rc2ValidationTest` (19: finanzas, planes, pausas, límites, trofeos, importación), `ExportImportFormatTest` (6, en `:app`). `core`: 124 pruebas JVM pasan localmente.
- CI: auditoría de dependencias con OSV.dev (139 dependencias, 0 avisos).
- Documentación RC2: auditorías, dependencias, firma y publicación, plan físico y piloto, errores pendientes, plan GOMV Impact/Plus (`RC2_PLAN_FUTURO_IMPACT_PLUS.md`).
- Sin cambios de formato de datos, de `applicationId` ni de firma. Sin funciones nuevas visibles.

## 1.4.0-rc3 (versionCode 17) — Signature Experience
- Nuevo: gráfico de evolución en Inicio (5 periodos), GOMV Accounts (formato de datos v4), GOMV Impact (pantalla completa, en preparación), actividad reciente, etiqueta «registrado por ti», intensidad de sonido/vibración.
- Núcleo: `Evolution.kt`, `Accounts.kt`, migración v3→v4, validación de importación de espacios.
- Pruebas: +14 JVM (`Rc3AccountsEvolutionTest`), +2 `:app` (`AccountsFormatTest`), +4 de interfaz (`Rc3ScreenTest`, emulador en CI).
- Sin cambios de `applicationId`, firma ni keystore. Informes: `RC3_INFORME.md`, `RC3_ERRORES_PENDIENTES.md`, `RC3_INSTALACION_Y_VALIDACION.md`.

## 1.5.0-rc4 (versionCode 18) — Refinamiento, Impact y canal oficial
- Verificada la fuente exacta de RC3 (`RC4_VERIFICACION_FUENTE_RC3.md`); RC3 intacta en `rc3`.
- Instagram oficial `@gomv.agency` (Perfil, Acerca de, Impact); sin otras redes ni canales inventados.
- Impact reestructurado (misión, cómo funciona, modelo, criterios, transparencia, resultados verificados, FAQ, Instagram).
- Inicio: sin botón flotante (único «Nuevo objetivo» en cabecera de objetivos); corrección de contraste del gráfico y chips en tema claro; archivo exportado `gomv-copia.*`.
- Audio: arbitraje de celebraciones simultáneas (`SfxArbiter`); auditoría de los 9 sonidos.
- Sin cambios de `applicationId`, firma, datos ni exportación.
