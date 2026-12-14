# Informe de seguridad y privacidad — GOMV Prestige

Revisión técnica de lo existente; **no es una certificación ni una declaración de cumplimiento legal** (RGPD/LOPDGDD, Google Play Data safety, etc.).

## Verificado por revisión de código/configuración
- Datos locales cifrados (AES-256-GCM, clave no exportable en Android Keystore, escritura atómica). Sin cambios en esta versión.
- PIN guardado solo como hash con sal; huella opcional; ocultar contenido en capturas.
- Permisos: solo `POST_NOTIFICATIONS` y `USE_BIOMETRIC`. **Sin `INTERNET`**; sin servidores, cuentas ni analítica. Esta versión no añade permisos ni dependencias de red.
- Tarjeta de amigos: nombre, nivel, racha y nº de trofeos; sin importes ni nombres de objetivos; se comparte solo por acción manual.
- Minimización: se eliminan del almacenamiento nombre/especie de mascota, colección, puntos y compras (menos datos que antes).
- Migración v2→v3 con copia cifrada previa; la copia se borra con "Borrar todos los datos".

## Pendiente / riesgos conocidos
- **S-01 (abierto)**: la contraseña del keystore de depuración está en texto plano en `build.gradle.kts`. Es una clave de depuración pública (no sirve para Google Play); no se ha modificado porque no debe sustituirse el keystore. La firma de producción debe inyectarse por variables de entorno (ya soportado).
- Copias de seguridad de Android: revisar `allowBackup`/reglas antes de publicar (no verificado en dispositivo).
- Política de privacidad: existe un borrador (`docs/PRIVACY_POLICY_DRAFT.md`) actualizado sin mascotas; requiere revisión legal y URL pública. Formulario Data safety de Play sin rellenar.
- No ejecutado: pruebas de intrusión, análisis de dependencias con herramienta (OSV/Dependabot), pruebas de recuperación en dispositivo real, revisión legal.

## Auditoría de seguridad ampliada (revisión de código y configuración, 2026-12-14)
| Punto | Resultado |
|---|---|
| Cifrado y claves | AES-256-GCM, clave en Android Keystore (no exportable); no hay claves en el código salvo la de depuración (S-01) |
| Logs | búsqueda de `Log.`, `println`, `printStackTrace`, Timber en código de app y núcleo: **sin coincidencias** |
| Copias de seguridad | `allowBackup=false`, `fullBackupContent=false`, reglas de extracción excluyen nube y transferencia entre dispositivos; el cambio de móvil se hace con "Exportar mis datos" |
| Capturas | `FLAG_SECURE` activable por ajuste (ver `MainActivity`) |
| Permisos | notificaciones y biometría; sin internet |
| Importación | `Ledger.sanitizeImport` migra y valida (trofeos manipulados rechazados, prueba superada en núcleo) |
| Dependencias | sin análisis automático de vulnerabilidades ejecutado (pendiente: Dependabot/OSV) |
| Bloqueo automático, recuperación del PIN, exportación (¿cifrada?) | existen; no re-auditados en profundidad en esta fase; pendiente prueba en dispositivo |
Limitaciones: ninguna prueba de intrusión ni revisión externa; no se afirma cumplimiento normativo.

## Informe de privacidad (resumen)
Datos tratados: solo en el dispositivo (objetivos, aportaciones, ajustes, nombre opcional, id aleatorio de perfil). Sin transmisión, cuentas ni analítica. Tarjeta de amigos: nombre, nivel, racha, nº de trofeos; solo por acción manual. Borrado: "Borrar todos los datos" elimina archivo, copias `pre-*`, clave y recordatorios. Pendiente: revisión legal de la política (`docs/PRIVACY_POLICY_DRAFT.md`), formulario Data safety, y si se añadiera medición, hacerla agregada/local (ver `METRICAS_Y_PLAN_USUARIOS.md`).
