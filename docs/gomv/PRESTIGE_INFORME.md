# GOMV Financial — Official First Draft (Project Prestige): informe de estado

Rama `gomv-v2`. Estado verificado por el CI de GitHub Actions (núcleo JVM, compilación Android, pruebas unitarias, lint y pruebas de interfaz en emulador): **verde** en la última ejecución. No se ha probado en un móvil real.

## Decisiones aplicadas (dirección creativa aprobada)
- **Metallic Prestige:** 4 acabados (grafito, plata, oro, platino) derivados de la rareza (común→grafito, poco común→plata, raro→oro, épico y legendario→platino).
- **Collection:** el sistema principal es la colección de trofeos (pestaña «Colección», 8 categorías). Se **retiró la tienda de recompensas de la interfaz**: no hay monedas ni canje. Los puntos pasan a ser **XP** (experiencia), solo un indicador. Los datos de la tienda (compras/equipados) se conservan en el archivo para no perder nada de versiones anteriores.
- **Finanzas primero:** Inicio, Objetivos y Análisis no cambian de prioridad; los trofeos viven en su pestaña y en diálogos puntuales.
- **Logo:** no se ha tocado ningún recurso del logo ni iconos de lanzador (comprobado con diff contra `main`).

## Clasificación de funciones (A conservar · B conservar y mejorar · C rediseñar · D sustituir · E retirar)
| Función | Clase | Nota |
|---|---|---|
| Objetivos, aportaciones, plan, historial | B | categorías, prioridad, notas, archivo, hitos |
| Estadísticas | B | pestaña Análisis (mensual, anual, plan vs real, tendencia) |
| Logros | C/D | catálogo de 58 con 8 categorías visibles y trofeos propios; IDs anteriores conservados |
| Puntos y niveles | B | puntos→XP; niveles por aportaciones sin cambios |
| Recompensas/tienda | E | retirada de la interfaz (decisión «sin ecosistema complejo»); datos conservados |
| Mascotas/criaturas | B (secundaria) | fuera de la navegación principal; accesibles en Perfil → Criaturas; siguen como miniatura en tarjetas de objetivo |
| Amigos, retos | A | sin cambios |
| PIN, biometría, cifrado, importación/exportación | A | sin debilitar; ver `GOMV_SECURITY_REVIEW.md` |

## Trofeos
58 ilustraciones, una por logro, en `res/drawable-nodpi/trophy_<id>.webp` (320 px, ≈1,1 MB en total). Generadas por `tools/trophies/gen_trophies.py` (SVG con degradados metálicos, brillos, sombra y peana; cada logro con su silueta y emblema; ornamentos extra según metal) y renderizadas con `render_trophies.py`. **Honestidad:** es arte procedural v1, coherente pero no equivale a modelado 3D ni a ilustración de estudio; varias siluetas se reutilizan con emblemas distintos (p. ej. copa, corona, medalla). Es un recurso **provisional de calidad de borrador**, no definitivo. Bloqueados: gris atenuado; los secretos ocultan su silueta.
Seis trofeos insignia: First Milestone, Discipline, Achievement, Growth, Consistency, Prestige (condiciones en `docs/ACHIEVEMENT_CATALOG.md`).

## Sonido, vibración y movimiento
6 sonidos originales sintetizados por código (`tools/sounds/gen_sounds.py`): Tap, Save, Success, Unlock, Trophy, Level Up. **Cableados hoy:** Tap (pestañas), Save (aportación guardada), Trophy (desbloqueo) y Level Up. **Success y Unlock existen pero aún no se reproducen.** Ajustes independientes de sonido, vibración y «reducir movimiento» (por defecto sigue el ajuste del sistema). Los sonidos usan el canal de sonificación del sistema (respetan silencio/volumen). **No verificado:** cómo suenan en un móvil, ni la latencia.

## Migraciones
No hay cambio de formato respecto a v2: los trofeos y metales se derivan en tiempo de ejecución; no se escribe nada nuevo en el archivo. Quien venga de v1 usa la migración v1→v2 con copia previa (informe en `GOMV_MIGRATION_PLAN.md`).

## Pruebas
Núcleo: pruebas JUnit del módulo `:core` en CI (incluye `GomvV2Test` con las nuevas de trofeos). App: pruebas unitarias, lint y pruebas de interfaz en emulador en CI. **No ejecutado:** pruebas manuales en dispositivo, accesibilidad (TalkBack), rendimiento/60 FPS, batería, pruebas de penetración. El tamaño de APK pasó de ≈16 MB (debug 10) a lo que indique la entrega; el APK debug no está optimizado.

## Pendiente / errores conocidos
- Success y Unlock sin reproducir; sin animación de nivel ni de objetivo completado nueva (se conserva la existente).
- Contadores animados y barras animadas nuevos: no implementados.
- Home sin cambios; miniaturas de criaturas siguen en tarjetas de objetivo.
- Editor de hitos personalizados y celebración de hitos en la pantalla de aportación: pendientes.
- Materiales gráficos de Google Play (capturas, banner) **no producidos**: requieren capturas reales del móvil y el logo original.
- APK de lanzamiento/AAB: requieren tu clave de subida (nunca por chat).
- Escalabilidad 100.000 usuarios: la app es local; no hay servidor. Una sincronización futura exigiría diseño y coste aparte; no se introdujo infraestructura.
- Revisión legal RGPD/Play, accesibilidad y pentest: pendientes.

## Compilar y publicar
`./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` (JDK 17, Android SDK). APK de prueba: workflow «APK de prueba (Release)». Publicación en Play: `docs/PLAY_STORE_GUIDE.md` y `LAUNCH_CHECKLIST.md`; no se ha publicado nada ni se afirma aprobación de Google Play.
