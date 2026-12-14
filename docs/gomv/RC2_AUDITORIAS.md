# GOMV Prestige RC2 — Auditorías (cifrado, bloqueo, exportación/importación, migraciones)

Leyenda: **V** Verificado (ejecutado) · **VP** Verificado parcialmente · **P** Pendiente · **B** Bloqueado por falta de recursos · **NA** No aplicable.
Alcance honesto: es una **revisión de código + pruebas automáticas**. No es una auditoría externa ni una certificación.

## 0. Correspondencia fuente ↔ binario RC1
- El APK RC1 (`debug-15`) salió del commit `bcce319`; `versionCode 15`, `versionName 1.2.0-rc1`. RC1 queda intacto en la rama `rc1`; RC2 se desarrolla en `rc2`. **V**

## 1. Cifrado en reposo (`ahorra.dat`)
| Aspecto | Resultado | Estado |
|---|---|---|
| Algoritmo | AES-256-GCM (`AES/GCM/NoPadding`), etiqueta 128 bits | V (código) |
| Clave | Android Keystore, no exportable, alias `ahorra_data_key_v1`; sin requisito de autenticación de usuario | V (código) |
| IV/nonce | 12 bytes generados por el proveedor en cada cifrado (nunca fijo); se valida longitud al leer | V (código + test JVM `everyEncryptionUsesAFreshIv`) |
| AAD | `ahorra:v1` autenticado | V |
| Archivo corrupto/manipulado/truncado | Rechazado; el archivo ilegible **nunca se sobrescribe**; la app lo indica | V (tests JVM de bit-flip, truncado, clave distinta) |
| Escritura | Temporal + fsync + `ATOMIC_MOVE`: una interrupción deja el archivo anterior intacto | VP (código revisado; sin prueba de corte de energía real) |
| Keystore en dispositivo real (StrongBox/TEE, borrado de clave por cambio de biometría) | La clave **no** depende de biometría, por lo que no se invalida al cambiar huellas | VP (no probado en dispositivos) |
Riesgo residual: la protección de Keystore es la del dispositivo; con el teléfono desbloqueado y root, no hay garantía. `allowBackup=false`: reinstalar o cambiar de teléfono **pierde** los datos si no hay exportación.

## 2. PIN y bloqueo
- PIN de 6 dígitos, PBKDF2-HMAC-SHA256 100 000 iteraciones, sal 16 B aleatoria, comparación en tiempo constante; solo se guardan sal+hash dentro de un archivo propio cifrado con la misma clave de Keystore. **V (código + tests)**
- Fuerza bruta: 5 fallos por ronda → bloqueo de 30 s que se duplica hasta 15 min; contador persistido (sobrevive a reinicios). Limitación: usa el reloj del dispositivo (cambiar la hora lo reduce). Un PIN de 6 dígitos tiene 10⁶ combinaciones: el bloqueo es una **barrera de interfaz**, no protege frente a quien extraiga los archivos (que además están cifrados con Keystore). **V (tests) / documentado**
- Autobloqueo (inmediato/30 s/5 min) con reloj monótono `elapsedRealtime`; la app arranca bloqueada tras reiniciarse el proceso; `FLAG_SECURE` opcional. **VP (lógica revisada y probada en CI de UI; no en dispositivos)**
- Biometría: atajo de desbloqueo cuando hay PIN; no sustituye al PIN. **VP (sin dispositivo)**
- Cambio/eliminación del PIN: requiere conocer el PIN actual. **V (código)**
- **No hay recuperación del PIN** (a propósito: una recuperación sería un bypass). Si se olvida: el único camino es "borrar todos los datos" desde la pantalla de bloqueo, lo que elimina datos locales. **Por eso se recomienda exportar con contraseña periódicamente.** Si el archivo de bloqueo es ilegible, la app **no** abre sin PIN: muestra pantalla de error con la misma salida (borrado). **V (código)**

## 3. Exportación / importación
Formato `AHORRA-ENC1`: cabecera ASCII + iteraciones (4 B) + sal 16 B + IV 12 B + AES-256-GCM; **toda la cabecera es AAD** (no se puede alterar iteraciones/sal sin romper la etiqueta). KDF PBKDF2-HMAC-SHA256, 210 000 iteraciones por defecto, límites 100 000..2 000 000 (evita DoS por archivo malicioso). Contraseña mínima 8 caracteres. No se guarda ni la contraseña ni claves en el archivo. **V**
Contenido: objetivos (con su plan), aportaciones/historial, trofeos e hitos, retos, tarjetas de amigos y ajustes necesarios (JSON `StorageFormat`, versión de datos 3). No incluye PIN ni configuración de bloqueo (se decide así: restaurar en otro móvil no debe traer un PIN antiguo).
Importación: descifra → decodifica → `Ledger.sanitizeImport` (migra versiones antiguas, límites, identificadores únicos, aportaciones huérfanas, fechas futuras, trofeos desconocidos, recalcula estados) → **diálogo de confirmación antes de sobrescribir** → guardado atómico. Una vez la validación falla, no se toca nada. **V (tests)**
**Cambio RC2:** antes de sobrescribir se guarda copia local `ahorra.dat.pre-import[.n]` (cifrada con la clave de Keystore; si la copia falla, no se importa). Hasta RC1 un archivo válido pero equivocado podía reemplazar los datos sin vuelta atrás. **V (código; ejercitado en CI de compilación, sin prueba en dispositivo)**
Pruebas: `SecurityCryptoTest` (ida y vuelta, contraseña incorrecta, manipulación de 13 posiciones, truncado, ajeno), `ExportImportFormatTest` (tubería completa, JSON corrupto/incompleto/futuro, versión antigua), `Rc2ValidationTest`. **Importante:** si falta la contraseña de un `.enc`, **no se puede recuperar** (no hay puerta trasera). Exportación sin contraseña genera JSON legible: se avisa en pantalla (revisar texto en pruebas físicas). Compatibilidad: leen cualquier versión de datos ≤ 3 (migración aditiva); un archivo de versión futura se rechaza con mensaje. Transferencia entre dispositivos: manual (el archivo lo mueve la persona); **no hay transferencia automática**.
Pendiente: prueba real de exportar/importar con el selector del sistema (SAF), archivos grandes (20 000 aportaciones) y cancelación a mitad. **P (plan físico)**

## 4. Copias de seguridad
`allowBackup=false` y reglas de exclusión: Google/cloud/transferencia directa **no** copian datos (decisión de privacidad). Propuesta local ya cubierta: exportación cifrada manual. Mejora recomendada post-RC2 (no implementada, sin cambiar privacidad): recordatorio local mensual "Haz una copia" con un toque a la exportación. Sin sincronización en la nube.

## 5. Migraciones
Versión de datos 1→2→3, aditivas, copia `pre-v<N>` antes de migrar, sin sobrescribir nunca archivos ilegibles. RC1→RC2: **formato de datos sin cambios (v3)**, misma firma de depuración y `applicationId`, así que el APK RC2 se instala **encima** de RC1 conservando datos. **VP**: formato probado por pruebas; la actualización encima en un móvil real no se ha ejecutado (**P**). Migración v2→v3 con datos reales de la v10/v12: **P** (solo pruebas sintéticas).
