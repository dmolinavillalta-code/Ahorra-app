# Preparación para Google Play y nota sobre iOS

## Android / Google Play (estado)
| Requisito | Estado |
|---|---|
| applicationId | `es.ahorra.app` (sin cambios) |
| Versionado | versionCode 13, versionName 1.0.0-prestige |
| targetSdk | 36 (requisito vigente indicado en el código) |
| Permisos | notificaciones y biometría; sin internet |
| Firma de producción / AAB | **pendiente**: requiere la clave de subida (no existe aquí); `release.yml` la toma de secretos del repositorio |
| Política de privacidad | borrador en `docs/PRIVACY_POLICY_DRAFT.md`; falta revisión legal y URL pública |
| Data safety | por rellenar según `docs/DATA_INVENTORY_AND_PERMISSIONS.md` |
| Gráficos | `docs/play/icon-512.png`, `feature-graphic-1024x500.png`; **faltan capturas de pantalla** de esta versión (requieren dispositivo/emulador) y ficha de tienda final |
| Pruebas | ver `PRUEBAS_Y_ERRORES.md`; no se declara lista para producción |
Guías existentes: `docs/PLAY_STORE_GUIDE.md`, `docs/LAUNCH_CHECKLIST.md`. No se afirma aprobación ni certificación de Google Play.

## iOS (no soportado)
El proyecto es solo Android; el APK no es publicable en App Store. Para una versión iOS haría falta: reescribir la interfaz (SwiftUI) o migrar a Kotlin Multiplatform reutilizando `:core` (ya es Kotlin puro), sustituir Keystore→Keychain y cifrado equivalente, Face ID, notificaciones locales, cuenta Apple Developer, firma/perfiles, ficha y etiquetas de privacidad de App Store, y pruebas en dispositivos Apple.
