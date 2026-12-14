# GOMV Prestige RC2 — Firma, secretos y publicación

## 1. Secretos (revisión del repositorio) — **V**
- Búsqueda de claves privadas, tokens (`ghp_`, `AKIA…`), `BEGIN PRIVATE KEY`, `.env`, `.jks/.p12/.pem`: **no hay ninguno**. El único archivo de claves versionado es `app/ahorra-debug.keystore` (clave de **depuración**).
- **S-01 (abierto, riesgo bajo, aceptado):** la contraseña de ese keystore (`ahorradebug`) está en `app/build.gradle.kts`. Es una clave de depuración pública por diseño; sirve solo para que los APK de prueba se actualicen unos sobre otros. **No debe usarse nunca para producción** y no se ha tocado (cambiarla rompería la actualización sobre APK ya instalados). Riesgo: quien tenga el repositorio puede firmar un APK "personal" con la misma clave y la app lo aceptaría como actualización si alguien lo instala a mano. Mitigación: instalar solo APK de la fuente oficial y, para producción, firma de Play distinta.

## 2. Firma depuración vs. producción
| | Depuración (`personal`) | Producción |
|---|---|---|
| Clave | `app/ahorra-debug.keystore` (en el repo) | **Clave de subida del propietario**, fuera del repo |
| Uso | APK de pruebas (`debug-release.yml`) | AAB para Google Play (`release.yml`) |
| Variables | — | `AHORRA_KEYSTORE_FILE`, `AHORRA_KEYSTORE_PASSWORD`, `AHORRA_KEY_ALIAS`, `AHORRA_KEY_PASSWORD` |
Secretos de GitHub necesarios: `AHORRA_KEYSTORE_B64` (keystore en base64), `AHORRA_KEYSTORE_PASSWORD`, `AHORRA_KEY_ALIAS`, `AHORRA_KEY_PASSWORD`. Sin ellos `release.yml` falla a propósito (no firma con la de depuración). **Yo no he creado ni inventado ninguna clave de subida.** El `assembleRelease`/`bundleRelease` de CI sale **sin firmar** y sirve solo para comprobar R8.
Procedimiento (lo ejecuta el propietario): 1) generar clave de subida (`keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000`) en su equipo; 2) guardarla **en dos sitios** (gestor de contraseñas + copia offline cifrada); 3) `base64 -w0 upload.jks` → secreto de GitHub; 4) lanzar `release.yml`; 5) activar **Play App Signing** al crear la app (Google custodia la clave de firma final; si se pierde la clave de subida se puede restablecer vía soporte de Play). Nunca pegar claves ni contraseñas en el chat.

## 3. Lista Google Play (comprobada contra el repositorio; los requisitos de Play cambian: revisar la consola antes de enviar)
| Punto | Estado |
|---|---|
| ID de paquete `es.ahorra.app` (no cambia) | **V** |
| Versión: RC2 `versionCode 16`, `1.3.0-rc2` (subir en cada subida) | **V** |
| targetSdk 36 (requisito vigente para apps nuevas desde 31/08/2026) | **V (código)** / **P** confirmar en consola |
| Permisos: solo notificaciones y biometría; sin INTERNET | **V** |
| AAB | Sin firmar en CI; firmado **B** (necesita clave del propietario) |
| Política de privacidad (URL pública obligatoria) | Borrador en `PRIVACY_POLICY_DRAFT.md`; **P** alojarla y revisarla (no es asesoría legal) |
| Declaración de seguridad de datos (Data safety) | Respuesta prevista: no se recopilan ni comparten datos; datos solo en el dispositivo, cifrados; sin transmisión. **P** (la rellena el propietario en consola) |
| Clasificación de contenido (cuestionario IARC) | **P** (apps financieras: declarar que no hay compras ni dinero real) |
| Categoría "Finanzas": revisar declaración de apps financieras de Play; la app **no** ofrece préstamos, pagos ni custodia | **P** |
| Icono, gráfico destacado 1024×500, capturas (mín. 2) y ficha en español | **P** (hay material en `docs/`; faltan capturas hechas en dispositivo real) |
| Pruebas cerradas (cuentas personales nuevas requieren 12 testers 14 días antes de producción — verificar en consola) | **P** |
| iOS | No existe versión iOS; no se afirma nada |
| Cuenta de desarrollador (tarifa única) | **B** (propietario) |
Texto honesto de ficha: *"Registra tus ahorros manualmente. GOMV no guarda, mueve ni gestiona dinero."*

## 4. Bloqueadores de lanzamiento (lista corta)
1. Clave de subida + Play App Signing (propietario). 2. Política de privacidad alojada. 3. Pruebas en dispositivos reales (ver `RC2_PLAN_PRUEBAS_FISICAS_Y_PILOTO.md`). 4. Ficha/capturas/Data safety/clasificación. 5. Pruebas cerradas exigidas por Play (según tipo de cuenta). 6. Revisión legal de textos (no la hace esta entrega).
