# GOMV — Hoja de ruta de producto (FASE 0 → 10)

> **ACTUALIZACIÓN (código fuente v10 recibido):** donde este documento diga que falta el fuente, que hay discrepancia 4 vs 9 afinidades o que no existe cadena de migraciones, está desfasado: el catálogo usa 4 afinidades (el enum conserva 9 por compatibilidad) y se añadió migración v1→v2 con copia previa. Estado real: `CHANGELOG_Y_PENDIENTES.md`.

Fecha: 3 de diciembre de 2026. Estados reales: ninguna fase posterior a la 0 ha empezado en código.

## Fase 0 — Auditoría · **Hecha con limitaciones**
Cinco documentos generados. Limitación: falta el código v10 (R-01).

## Fases 1–2 — Planificación y Design System · *Puedo avanzar ya*
- Arquitectura objetivo sobre `:core` + `:app` (sin nuevos módulos Gradle), navegación Home/Goals/Insights/Collection/Profile.
- Tokens: Obsidian #080D14, Midnight #101925, Slate #192536, Emerald #35C99A, Mint #8CE8C4, White #F4F7FA, Steel #91A0B1, Danger #F07178; Inter; rejilla de 4 dp; números tabulares.
- Derivados del logo: variantes clara/oscura/monocromo/icono adaptativo a partir de las imágenes recibidas (se pide el SVG original).
- Decisión pendiente: la memoria del proyecto indica paleta Midnight Forest/Emerald #168568 (debug-9); el prompt actual fija Dark Premium. **Asumo el prompt actual** salvo que me indiques lo contrario.

## Fase 3 — Rediseño principal · *Bloqueada por R-01*
Home, Goals, Insights, Collection, Profile/Settings sobre el código existente.

## Fase 4 — Progresión · *Bloqueada por R-01*
Progress Center (4 dimensiones), 11 categorías de logros con rareza, puntos virtuales y Reward Studio (sin azar ni compras), hitos configurables, retos pausables.

## Fase 5 — Criaturas · *Parcialmente avanzable*
- Avanzable sin código: biblia de 40 familias y ficha de 37 campos por forma; estándar artístico; familia piloto.
- Necesita el catálogo JSON para respetar IDs.
- Arte 3D/animación: este entorno no dispone de modelador 3D ni de generación de imagen de producción; lo realista es **fichas de diseño + 2D vectorial (SVG) por código** y especificaciones para un artista/herramienta 3D. No marcaré ninguna forma como «terminada» sin recurso real.

## Fase 6 — Seguridad y migraciones · *Tras R-01/R-02*
## Fase 7 — Analítica, i18n y accesibilidad
## Fase 8 — Monetización: propuesta Free/Plus por escrito, **sin cobros**
## Fase 9 — QA: ejecutable solo con Android SDK (CI de GitHub Actions o equipo local del propietario)
## Fase 10 — Lanzamiento: AAB y firma de producción requieren claves del propietario; no se publica nada automáticamente.

## Decisiones que requieren autorización del propietario
1. Enviar el ZIP fuente v10, el catálogo JSON y (si es posible) el SVG del logo.
2. Cómo obtener la compilación: CI en GitHub o su Android Studio (aquí no hay SDK ni red).
3. Confirmar paleta Dark Premium frente a Midnight Forest.
4. Resolver 4 vs 9 afinidades.
5. Cualquier cambio de firma, `applicationId`, backend, cobros o publicación.

## Riesgos principales
Pérdida de actualización por firma (S-01) · migración de datos sin fuente v10 · alcance de arte 120 formas sin herramientas 3D · imposibilidad de ejecutar pruebas aquí.
