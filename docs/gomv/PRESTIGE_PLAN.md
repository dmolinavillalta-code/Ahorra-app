# Plan de transformación GOMV Prestige (elaborado antes de ejecutar)

Punto de partida: rama `gomv-v2` (APK `gomv-debug-12`, formato de datos v2). Copia de seguridad: la rama `gomv-v2` se conserva intacta y se creó la etiqueta local `v12-baseline` (no se pudo publicar la etiqueta: el servidor devolvió 403; la rama sigue siendo el respaldo). Trabajo en la rama independiente `prestige`.

## Hallazgos del análisis
- Arquitectura: `:core` (Kotlin puro, reglas y formato) + `:app` (Compose/Material 3). Almacenamiento: un archivo cifrado AES-256-GCM (`ahorra.dat`), clave en Android Keystore, escritura atómica.
- Sistema de mascotas: `Pets`, `CreatureCatalogData` (120 formas), `Rewards` (puntos, tienda, equipar), `Goal.pet*`, `AppState.collection`, 6 pantallas/vistas, 120 imágenes de criaturas, 11 trofeos y textos asociados, tarjeta de amigos con mascotas.
- Duplicación: coexistían el enum antiguo `Achievement` (13 insignias) y el catálogo de trofeos (58).

## Decisiones
1. Eliminar mascotas, puntos y tienda de raíz (núcleo, almacenamiento, interfaz, recursos, textos, documentación).
2. Formato de datos v3 con migración v2→v3 que **no toca datos financieros** y hace copia cifrada previa (`pre-v2`).
3. Un solo sistema de recompensas: trofeos metálicos (grafito, plata, oro, platino). 51 trofeos; sin monedas, tienda ni puntos.
4. El nuevo símbolo se incorpora como segundo identificador (bienvenida, perfil, Acerca de) sin tocar el logotipo original ni la paleta.
5. Inicio: ahorrado, pendiente, progreso, próximas aportaciones y acceso a la colección.
6. No se cambia `applicationId`, firma ni keystore. Sin permisos nuevos, sin red.

## Orden de ejecución
núcleo y pruebas → almacenamiento → interfaz → recursos y arte → símbolo → Inicio → CI → informes → APK.
