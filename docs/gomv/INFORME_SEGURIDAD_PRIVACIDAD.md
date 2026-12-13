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
