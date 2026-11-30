# Ahorra — Ecosistema de criaturas (v1.0)

## Qué incluye
- 40 familias originales y 120 especies (3 etapas por familia).
- 4 afinidades alineadas con los valores de elemento detectados en el APK: EARTH, FIRE, ELECTRIC y LIGHT.
- Rarezas COMMON, RARE, EPIC y LEGENDARY.
- Evolución vinculada al progreso del objetivo, no a compras ni a gasto.

## Hallazgos del APK de referencia
El APK contiene referencias a `Species`, `Rarity`, `Element`, `PetCompanion`, `PetsScreen`, `SpeciesDialog`, `EvolutionDialog` y `CreatureImage`. También aparecen los elementos `EARTH`, `FIRE`, `ELECTRIC`, `LIGHT` y las rarezas `COMMON`, `RARE`, `EPIC`, `LEGENDARY`.
Esto indica que existe una base de colección y evolución. El catálogo JSON es una propuesta de contenido y no se debe asumir que sus campos son plug-and-play con el modelo Kotlin compilado.

## Reglas recomendadas
1. Cada objetivo puede tener una criatura compañera.
2. La etapa 1 se asigna al vincular la criatura.
3. Evolución a etapa 2 al 35% del objetivo y a etapa 3 al 75%.
4. Una evolución conseguida nunca retrocede si cambia el saldo.
5. No se debe incentivar al usuario a ahorrar más de lo que puede permitirse.
6. La rareza solo afecta al coleccionismo y al aspecto visual; nunca a intereses, rentabilidad, acceso a dinero ni funciones financieras.

## Integración Android recomendada
- Importar `ahorra_species_catalog_v1.json` como asset versionado.
- Crear un adaptador entre `speciesId`, `familyId`, `element`, `rarity` y el modelo Kotlin real de `Species`.
- Mantener `PetCompanion` asociado al ID de objetivo existente.
- Guardar `speciesId` y `stage` de forma persistente y migrable.
- Añadir tests para evolución en 0%, 34%, 35%, 74%, 75% y 100%; objetivo pausado; objetivo editado; retirada parcial; restauración de copia.
- No modificar directamente el APK compilado: integrar desde el proyecto fuente y volver a compilar, firmar y probar.

## Dirección de arte
- Mascotas compactas y expresivas, con siluetas legibles a 48–96 dp.
- Una característica anatómica dominante por etapa; evitar accesorios aleatorios.
- Evolución coherente: conservar cara, patrón y rasgo central de la familia, aumentando tamaño, complejidad y presencia.
- Ilustración de referencia incluida aparte; no representa las 120 especies finales.
