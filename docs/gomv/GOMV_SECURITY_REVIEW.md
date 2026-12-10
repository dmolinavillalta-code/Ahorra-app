# GOMV — Revisión de seguridad
> **ACTUALIZACIÓN con el código fuente v10 (prevalece sobre lo anterior si hay contradicción).** Alcance: lectura de código (`Crypto.kt`, `LockStore.kt`, `BiometricAuth.kt`, `AhorraRepository.kt`, manifiesto). No es una auditoría ni un pentest; no se afirma que la app sea «segura».

| ID | Hallazgo | Severidad | Estado |
|---|---|---|---|
| S-01 | `app/build.gradle.kts` contiene la contraseña de la clave de depuración (`ahorradebug`) en texto plano | Media | Abierto. No tocado: cambiar la firma exige tu decisión; recomendado leerla de variables de entorno/`local.properties` |
| S-02 | El keystore de depuración no está en el ZIP; actualizar sobre la app instalada exige la misma clave (`CN=Ahorra personal debug`) | Informativo | Conserva tu keystore original |
| S-03 | AES-256-GCM, clave Keystore no exportable, AAD, IV nuevo por cifrado, escritura atómica | — | Correcto en lectura; pruebas JVM del cifrador |
| S-04 | PIN como sal + hash (100 000–2 000 000 iteraciones validadas) y bloqueo progresivo persistido cifrado | — | Correcto en lectura |
| S-05 | Biometría `BIOMETRIC_STRONG` solo desbloquea la interfaz (no ligada a clave criptográfica); PIN como respaldo | Baja | Aceptado por diseño |
| S-06 | `allowBackup=false`, `fullBackupContent=false`, reglas de extracción; sin `INTERNET` | — | Correcto en manifiesto |
| S-07 | Migración v1→v2 con copia previa `pre-v1` antes de guardar; si falla, el original queda intacto | — | Sin prueba instrumentada |
| S-08 | Puntos virtuales, canje idempotente por `transactionId`, un canje por artículo, saldo validado al importar | — | Pruebas del núcleo |
| S-09 | **`EncryptedStateStore.delete()` solo borra el archivo de datos y su temporal; las copias `pre-v*` creadas por la migración NO se borran con «Borrar todo»** (siguen cifradas, pero la clave del Keystore sí se borra, así que quedan ilegibles; aun así es un residuo) | Baja | Corregido en código (`delete()` borra también `*.pre-*`); sin compilar ni probar |

Firma: no se ha cambiado `applicationId`, firma ni keystore. Pendiente: pentest, revisión legal RGPD, accesibilidad.

---
## Revisión original (FASE 0, base antigua; parte puede estar desfasada)

Fecha: 3 de diciembre de 2026. Evidencia: **[CÓDIGO]** fuente leída (base antigua) · **[APK]** observado en el binario · **[DOC]** documentado.
Esto no es una auditoría de seguridad completa, ni una certificación, ni una garantía de cumplimiento RGPD/Google Play. No se afirma que GOMV sea «completamente segura».

## 1. Hallazgos

| ID | Sev. | Hallazgo | Evid. | Acción |
|---|---|---|---|---|
| S-01 | Alta | **Clave de firma debug sin recuperar.** El certificado de la APK 10 es `CN=Ahorra personal debug` (SHA-256 `01:55:1D:20:0C:B5:AA:6F:4A:DF:FA:C5:C3:AD:2D:38:84:F0:AB:A2:D0:57:A4:E6:2E:9E:A7:5F:B1:6A:F1:42`). El keystore no se ha recibido. Sin él, una APK nueva no podrá actualizar la instalada (los datos cifrados quedarían en la instalación antigua). | APK | El propietario localiza el keystore (sin enviarlo por chat). Comprobar huella con `keytool -list`. |
| S-02 | Alta | **Contraseña de depuración en texto claro en `app/build.gradle.kts`** (`ahorradebug`), según el informe de recepción. No aparece en la base antigua recibida. | DOC | Moverla a variables de entorno/`local.properties` ignorado por Git. Si el repositorio es público, considerar la clave comprometida a efectos de distribución. |
| S-03 | Media | Repositorio `dmolinavillalta-code/Ahorra-app` **público** (memoria del proyecto): historial con esa contraseña visible. | DOC | Revisar historial; no reutilizar la contraseña. |
| S-04 | Media | APK 10 es *debug* (40 MB descomprimidos, `DebugProbesKt`, ui-tooling). Es válida para pruebas, no para publicar. | APK | AAB release con R8 y firma de producción (la base ya prevé `release` por variables de entorno). |
| S-05 | Media | Sin cadena de migraciones del formato (`CURRENT_VERSION = 1`, `ignoreUnknownKeys`). Un campo nuevo mal migrado podría perder datos silenciosamente. | CÓDIGO | Ver plan de migración. |
| S-06 | Media | Repositorio, `StorageFormat`, `EncryptedStateStore` y `ReminderWorker` sin pruebas. | CÓDIGO | Añadir antes de tocar el formato. |
| S-07 | Media | PIN, bloqueo temporal, biometría, PBKDF2 de exportación: presentes pero **no auditados** (sin fuente; iteraciones, sal, comparación en tiempo constante, almacenamiento del hash no verificados). | APK | Auditar al recibir el ZIP. |
| S-08 | Baja | Bloqueo de capturas y ocultar en recientes: opción existente en Ajustes; no se ha verificado que use `FLAG_SECURE` ni si está activa por defecto. | APK | Auditar. |
| S-09 | Baja | Exportación en texto plano permitida (con aviso). | APK | Mantener; recomendar cifrada por defecto. |
| S-10 | Baja | Permisos fusionados incluyen `ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` (de WorkManager) y `USE_FINGERPRINT` (de Biometric). No hay `INTERNET`. | APK | Declarar en Data Safety; revisar en el AAB. |
| S-11 | Info | Dependencias fijadas por catálogo; sin escaneo automático de vulnerabilidades. | CÓDIGO | Activar Dependabot/OSV. |

## 2. Lo que está bien (verificado)
- AES-256-GCM, clave en Android Keystore no exportable, IV aleatorio por cifrado, AAD `ahorra:v1`; alteración de un byte detectada (prueba documentada). [CÓDIGO]
- Escritura atómica con `fsync`; si no se puede leer, no se sobrescribe. [CÓDIGO]
- `allowBackup=false` y reglas de extracción vacías: sin copia en la nube ni transferencia. [CÓDIGO]
- Sin permiso `INTERNET`: la app no puede enviar datos fuera. [APK, manifiesto fusionado]
- Una sola actividad exportada (launcher). [APK]
- Sin SDK de analítica/crash visibles entre las clases de la APK. [APK]

## 3. Reglas para la transformación
1. No introducir `INTERNET`, backend, cuentas ni terceros sin decisión del propietario y nueva evaluación RGPD.
2. No registrar importes ni objetivos en logs.
3. Ninguna clave, contraseña ni keystore en el repositorio ni en el chat.
4. Importaciones siempre validadas; rechazo total si falla.
5. Canjes de puntos: idempotentes (ID de transacción) y dentro del `Mutex` del repositorio.

## 4. No ejecutado
Pruebas de penetración, análisis estático/dinámico, lint, revisión independiente, verificación de PIN/PBKDF2 en código.
