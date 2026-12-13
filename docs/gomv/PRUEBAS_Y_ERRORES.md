# Informe de pruebas y errores conocidos — GOMV Prestige

Fecha: 2026-12-13. Solo se marca como superado lo que se ejecutó.

## Ejecutado y superado
| Prueba | Dónde | Resultado |
|---|---|---|
| Pruebas del núcleo y cifrado (migración v2→v3 conserva datos financieros, trofeos monótonos, importación manipulada rechazada, primera semana, catálogo sin trofeos de mascotas, centro de progreso con trofeos, amigos, ledger, plan, retos) | local (`kc.sh`, mini-ejecutor) | 105 superadas, 0 fallos |
| Job "Núcleo (JVM)" | GitHub Actions | superado |
| Compilación `:app`, pruebas unitarias y lint, APK de depuración | GitHub Actions (job "App Android") | superado en la última ejecución sobre la rama `prestige` |
| Pruebas de interfaz en emulador (`HomeScreenTest`: estado vacío, botón nuevo objetivo, tarjeta con progreso 16 %) | GitHub Actions (emulador) | superado tras actualizar la prueba (ver abajo) |
| Coherencia de recursos (`tools/check_resources.py`: ES/EN, sin `INTERNET`, drawables existentes) | local | OK |
| Búsqueda de referencias a mascotas en código y recursos | local (grep) | sin coincidencias funcionales |
| Ambos identificadores (logotipo original + símbolo nuevo) presentes | revisión de código: `GomvLogo` en bienvenida/Inicio; `GomvSymbol` en bienvenida, perfil y Acerca de | **no verificado visualmente en dispositivo** |

## Errores encontrados y corregidos durante la transformación
- Recursos duplicados `profile_trophies/profile_flagships` (fallo de CI) → corregido.
- `HomeScreenTest` buscaba un único nodo "Viaje"; ahora aparece también en "Próximas aportaciones" → prueba ajustada (fallo de CI → corregido).

## NO ejecutado
Navegación y creación/edición de objetivos, aportaciones, persistencia y desbloqueo de trofeos **en dispositivo real**; migración con archivo v2 real; accesibilidad (TalkBack, contraste, escala de fuente); rendimiento (60 FPS, memoria, arranque); sonido/vibración con el teléfono en silencio; pruebas en varias resoluciones y versiones de Android; APK de release/AAB firmado (requiere la clave de subida, que no está en este entorno).

## Errores/limitaciones conocidos
- Arte de trofeos procedural v1; algunos emblemas (p. ej. "al ritmo del plan") son sutiles.
- Inicio no incluye gráfico propio de evolución: el progreso se ve en la barra global y en Análisis.
- Sonidos `success` y `unlock` generados pero sin uso.
- La etiqueta `v12-baseline` solo existe en local.
