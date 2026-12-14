# RC2 — Auditoría de dependencias

**Método (ejecutado en CI, run `49403677396`, rama `rc2`):** `gradlew dependencies` (classpath de release de `:app` + runtime de `:core`) → `tools/osv_check.py` consulta OSV.dev (solo coordenadas Maven públicas; no se envía nada del usuario).
**Resultado: 139 dependencias únicas (directas + transitivas), 0 con avisos conocidos en OSV.dev el 2026-12-14.** — Estado: **Verificado** para "vulnerabilidades conocidas en OSV".
Limitaciones: OSV no cubre vulnerabilidades sin publicar ni errores lógicos; no es un análisis de composición completo (SCA) comercial. El paso queda en CI (informativo) para repetirlo en cada ejecución.

| Hallazgo | Severidad | Impacto | Mitigación / decisión | Estado |
|---|---|---|---|---|
| Vulnerabilidades conocidas | — | Ninguna encontrada | Repetir en cada CI | Verificado |
| `androidx.biometric:1.1.0` arrastra `appcompat 1.2.0` y `fragment 1.2.5` (antiguos, estables) | Baja | Riesgo de mantenimiento; sin avisos | No se actualiza: las versiones nuevas de biometric son alfa; riesgo mayor que el beneficio para un RC | Aceptado / revisar antes de producción |
| `ui-tooling` (Compose) | Info | Solo en `debug`; no entra en release | Verificado en el classpath de release | Verificado |
| Bibliotecas innecesarias | — | Sin redes, sin imágenes remotas, sin analítica | Revisado `libs.versions.toml`: todas se usan | Verificado |
| Licencias | Info | AndroidX, Kotlin/kotlinx, JetBrains annotations: Apache-2.0 (conocimiento general; **no** se ha ejecutado un escáner de licencias) | Antes de publicar, generar listado de licencias con un plugin y revisar | Verificado parcialmente |
| Versiones desactualizadas | Info | Las versiones fueron elegidas en nov-2026; no se ha ejecutado una comparación automática con el último release | Revisar `dependencyUpdates` antes de producción | Pendiente |
| Herramientas de build (AGP 9.5.0, Kotlin 2.4.21, acciones GitHub `@v4`) | Baja | Cadena de suministro de CI | Acciones por etiqueta mayor, no por SHA; fijar SHAs es recomendable para producción | Pendiente |
Cambios de dependencias en RC2: **ninguno** (no hay necesidad demostrada).
