# Estado de las ilustraciones de criaturas

- Catálogo: 120 formas (40 familias × 3 etapas: Cría, Vigía, Guardián), embebido en `core` (`CreatureCatalogData.kt`, generado con `tools/gen_catalog.py`).
- Dibujos actuales: **provisionales**, generados por código (`app/.../ui/Creature.kt`, 11 planes corporales y paletas por elemento). No son las ilustraciones finales.
- Faltan: las 120 ilustraciones finales (una por forma). Los elementos usados hoy son 4 de 9 (tierra, fuego, eléctrico, luz).
- Al llegar los dibujos finales: sustituir `drawCreature` por recursos por id de forma (`E01-1`…); las reglas de desbloqueo y evolución no cambian.
