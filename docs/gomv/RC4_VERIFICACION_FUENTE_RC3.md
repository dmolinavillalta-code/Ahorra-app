# Verificación de la fuente exacta de RC3
**Resultado: Verificado.** La fuente de RC3 es el commit `9e79ce52d911981ccac73721217101cbd32e7887` (rama `rc3`, que se conserva sin cambios).
| Comprobación | Resultado |
|---|---|
| Ejecución de CI que construyó el APK (`debug-release.yml`, run 49670602067) | `head_sha` = `9e79ce5…`, rama `rc3` |
| HEAD de `rc3` en el remoto | `9e79ce5…` (idéntico) |
| `GOMV_Prestige_RC3_fuente.zip` entregado | Generado con `git archive` de ese commit; `versionCode 17`, `versionName 1.4.0-rc3`; contiene `AccountsUi.kt`, `ImpactUi.kt`, `EvolutionCard.kt`, `Rc3AccountsEvolutionTest.kt` |
| APK RC3 entregado (SHA-256 `04364a0ebc76322fee44f08dbc04a08acbc3a6d15da42b084d8e651d1033de33`) | Manifiesto con `1.4.0-rc3`; `classes4.dex` contiene las clases de EvolutionCard, ImpactUi y AccountsUi |
| Archivo «fuente RC2» | Es otro entregable (`GOMV_Prestige_RC2_fuente.zip`, versionCode 16, commit `c933c36`); no corresponde al APK RC3 |
Limitación honesta: no se ha demostrado una **compilación reproducible bit a bit** (un APK recompilado no tiene por qué dar el mismo hash: cambian marcas de tiempo y firma de depuración). La correspondencia se prueba por commit de CI + contenido del APK, no por igualdad de hash de un segundo build.
