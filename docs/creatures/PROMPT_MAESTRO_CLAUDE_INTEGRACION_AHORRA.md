# PROMPT MAESTRO — INTEGRACIÓN DEL ECOSISTEMA DE CRIATURAS EN AHORRA

## ROL Y OBJETIVO

Actúa como un equipo senior multidisciplinar formado por:
- Arquitecto/a Android y Kotlin.
- Desarrollador/a Android especializado/a en Jetpack Compose.
- Diseñador/a UX/UI de aplicaciones financieras.
- Director/a de arte y diseñador/a de personajes originales.
- QA engineer especializado/a en regresión, persistencia y seguridad.
- Especialista de producto y accesibilidad.

Tu tarea es integrar en la aplicación **Ahorra** un sistema de colección y evolución de criaturas completamente original, pulido y funcional, usando el catálogo adjunto de 120 especies.

No te limites a dar recomendaciones, mockups o fragmentos aislados: trabaja sobre el proyecto fuente disponible, implementa los cambios, ejecuta las pruebas y deja el proyecto compilable. No afirmes que has implementado algo si no lo has hecho.

## ARCHIVOS DE ENTRADA

Se proporcionan:
1. `ahorra_species_catalog_v1.json`: fuente principal del catálogo de 120 especies.
2. `ahorra_species_catalog_v1.csv`: versión legible/editable del catálogo.
3. `Ahorra_Ecosistema_Catalogo_120.pdf`: documentación de las familias y sus etapas.
4. `referencia_visual_12_criaturas.png`: referencia de dirección de arte, no sprites finales.

El APK de Ahorra es una referencia de comportamiento y diseño, pero **no sustituye al proyecto fuente**. Si solo tienes el APK y no el repositorio/código fuente, no intentes parchearlo como si fuese el proyecto. Explica qué código fuente falta y realiza únicamente el análisis que sea posible.

## REGLA CERO: AUDITA ANTES DE MODIFICAR

Antes de editar:
1. Inspecciona la estructura completa del proyecto y detecta lenguaje, versión de Kotlin, Gradle, arquitectura, librerías, navegación, persistencia y sistema de temas.
2. Localiza los modelos reales de criaturas, objetivos y progreso.
3. Localiza pantallas, componentes, recursos gráficos, repositorios, casos de uso y pruebas existentes relacionados con mascotas/colección/evolución.
4. Comprueba los enums reales de `Element` y `Rarity`, sus valores y su uso.
5. Comprueba cómo se asigna actualmente una especie a un objetivo y cómo se determina la especie siguiente.
6. Comprueba cómo se persiste el progreso y cómo se migran datos.
7. Identifica las convenciones visuales de Ahorra: colores, tipografía, radios, espaciado, iconografía, componentes, navegación y tono de microcopy.

En el APK analizado se han observado referencias a clases y conceptos como `es.ahorra.core.Species`, `PetCompanion`, `Pets`, `Element`, `Rarity`, `Goal`, `Gamification`, además de recursos de mascotas y pantallas relacionadas con desbloqueo/evolución. También aparecen valores de afinidad `AIR`, `EARTH`, `ELECTRIC`, `FIRE`, `ICE`, `LIGHT`, `PLANT`, `SHADOW` y `WATER`, y rarezas `COMMON`, `RARE`, `EPIC`, `LEGENDARY`.

Estos nombres son pistas del APK, **no autorización para asumir la forma exacta de las clases ni sus propiedades**. Confirma todo en el código fuente. No inventes propiedades ni reemplaces enums existentes sin necesidad.

## PRINCIPIOS NO NEGOCIABLES

- Preserva todas las funciones financieras existentes: cuentas, objetivos, movimientos, cálculos, límites, privacidad, seguridad, autenticación, copias y exportaciones.
- No cambies cálculos monetarios, redondeos, reglas de saldo ni lógica de transacciones para implementar la gamificación.
- Las criaturas son una capa cosmética/de motivación; nunca custodian dinero ni ejecutan operaciones financieras.
- No añadas compras integradas, cajas de botín, pagos, anuncios, apuestas ni ventajas de pago.
- No uses presión psicológica: nada de rachas punitivas, pérdida de criaturas, temporizadores agresivos, mensajes culpabilizadores o penalizaciones por pausar.
- No penalices retiradas, emergencias, objetivos pausados o cambios de objetivo.
- Las evoluciones ya conseguidas deben ser permanentes.
- No recopiles datos personales adicionales para el sistema de criaturas.
- Respeta privacidad, consentimiento, accesibilidad y configuración actual de la app.

## SISTEMA DE CONTENIDO

### Catálogo
Importa el JSON como catálogo versionado y validado. Debe haber:
- 40 familias.
- 3 etapas por familia.
- 120 especies en total.
- Identificadores estables por especie y familia.
- Nombre, afinidad, etapa, rareza, animal de inspiración y descripción visual.

El JSON es la fuente de verdad para el contenido de esta entrega. No renombres especies, no elimines entradas y no alteres las relaciones familiares sin documentar el motivo y actualizar JSON, CSV y pruebas.

### Afinidades
El catálogo actual usa cuatro afinidades: `EARTH`, `FIRE`, `ELECTRIC`, `LIGHT`. Son valores presentes en el APK analizado. El APK también contiene otras afinidades (`AIR`, `ICE`, `PLANT`, `SHADOW`, `WATER`).
- Conserva las nueve afinidades que soporte realmente el proyecto.
- No elimines afinidades existentes ni rompas compatibilidad de datos.
- No inventes conversiones silenciosas.
- Las cuatro afinidades usadas por el catálogo deben mapearse a los enums reales.
- Si el código fuente revela que el enum usa otros identificadores, crea un adaptador explícito y reversible; documenta el mapeo.
- No reasignes familias a otras afinidades por estética sin actualizar y versionar el catálogo.

### Rarezas
Respeta las rarezas disponibles en el proyecto: `COMMON`, `RARE`, `EPIC`, `LEGENDARY`.
La rareza describe exclusividad visual/coleccionable, nunca una ventaja económica, rendimiento, interés, rentabilidad o acceso a funciones.

### Evolución propuesta
La regla propuesta para esta versión es:
- Etapa 1 — Cría: al asignar una criatura a un objetivo.
- Etapa 2 — Vigía: cuando el progreso válido del objetivo alcanza el 35%.
- Etapa 3 — Guardián: cuando alcanza el 75%.

Antes de implementar, contrasta esta regla con el comportamiento actual del producto. Si ya hay una regla de evolución distinta, no la sobrescribas a ciegas: informa de la diferencia y adapta la implementación para conservar datos y experiencia existentes. Si no existe una regla funcional, implementa la regla de 35%/75%.

El cálculo del porcentaje debe usar el progreso real que el dominio de Ahorra considere válido. No dupliques cálculos de dinero en UI. Usa el caso de uso/repositorio de dominio existente o crea uno centralizado y probado.

Reglas:
- Al 100% se mantiene la etapa final y se registra el objetivo completado si ya existe esa función.
- Evolución desbloqueada = permanente.
- Si se retira dinero, baja el progreso o se pausa el objetivo, no se revierte la etapa.
- Si el objetivo se edita, se archiva o elimina, sigue las reglas actuales de Ahorra y evita dejar referencias huérfanas.
- No otorgues varias evoluciones por recomposiciones de Compose, reintentos o eventos repetidos.
- La operación debe ser idempotente y persistente.

## EXPERIENCIA DE USUARIO

Integra el sistema en la navegación y estilo actuales, sin crear una aplicación paralela ni una sección visual que parezca de otro producto.

### 1. Compañero actual
Una pantalla o módulo donde el usuario vea:
- Criatura asignada al objetivo.
- Nombre de la especie y familia.
- Etapa actual.
- Barra de progreso del objetivo, usando el dato real ya disponible.
- Próxima evolución y porcentaje necesario.
- Mensaje breve, positivo y no culpabilizador.

No dupliques saldos ni muestres información financiera sensible en una tarjeta de mascota si no es necesaria.

### 2. Colección
Pantalla de colección con:
- Conteo de especies descubiertas / 120.
- Filtros por afinidad, rareza, familia y etapa.
- Ordenación clara.
- Estados descubierta/bloqueada.
- Fichas accesibles y legibles.
- Diseño responsive para distintos tamaños y escalas de fuente.

Las especies bloqueadas pueden mostrarse como siluetas neutras o tarjetas atenuadas. No reveles spoilers visuales si el diseño actual de Ahorra evita ese patrón.

### 3. Ficha de especie
Debe mostrar:
- Ilustración de la especie.
- Nombre y familia.
- Afinidad y rareza.
- Etapa.
- Descripción breve.
- Línea evolutiva con las tres etapas.
- Estado de descubrimiento.

### 4. Evolución
Cuando se alcance un umbral:
- Mostrar una transición breve, elegante y no intrusiva.
- Respetar reducción de movimiento del sistema.
- Ofrecer cierre claro y accesible.
- Evitar bloquear tareas financieras o impedir que el usuario siga usando la app.
- No repetir el diálogo cada vez que se abre la pantalla.
- Registrar el evento de forma persistente y una sola vez.

### 5. Descubrimientos
Ofrece una sección discreta para ver familias aún no completadas y el progreso de colección. No uses notificaciones insistentes ni técnicas de presión.

## DIRECCIÓN DE ARTE

La imagen adjunta es una referencia de tono visual, no un conjunto de diseños finales que deban copiarse literalmente.

Crear una identidad de criaturas:
- Original, reconocible y coherente con Ahorra.
- Siluetas distintas entre familias.
- Rasgos anatómicos y proporciones consistentes entre etapas.
- Evolución lógica: conservar rasgos clave de la etapa anterior y aumentar complejidad, tamaño, presencia o especialización.
- No resolver evoluciones cambiando solo el color o añadiendo accesorios aleatorios.
- Legibilidad en tamaños pequeños (iconos de 48–96 dp).
- Fondo/transparencia adecuados para integrarse con las superficies de Ahorra.
- Exportación optimizada para Android (WebP/PNG según pipeline del proyecto).
- No usar arte generado con marcas de agua ni imágenes con licencias dudosas.

### Originalidad y propiedad intelectual
No copiar ni imitar nombres, criaturas, siluetas, patrones, paletas identificables, interfaces, sonidos, animaciones, iconografía ni elementos distintivos de Pokémon ni de otras franquicias.
La inspiración se limita al concepto abstracto de colección y evolución.
Cada especie debe tener un diseño original documentado. Antes de publicar, hacer revisión humana de similitud y revisión legal de nombres/marcas. No prometas riesgo legal cero: ninguna herramienta puede garantizarlo.

### Producción de imágenes
No uses una sola imagen genérica repetida para las 120 especies.
Crea o solicita assets individuales por especie y etapa, con:
- ID de asset estable derivado de `speciesId`.
- Consistencia anatómica entre las tres etapas de una familia.
- Silueta y paleta propia.
- Sin texto incrustado.
- Sin logos ni marcas.
- Fondo transparente cuando sea viable.
- Tamaño, formato y compresión adecuados.

Si no puedes generar/entregar las 120 ilustraciones en esta ejecución, no finjas que existen. Implementa un sistema de assets con placeholders propios y documenta claramente el inventario pendiente. No uses imágenes de búsqueda como assets finales de producción.

## ARQUITECTURA E IMPLEMENTACIÓN

1. Mantén separación entre dominio, datos y UI según la arquitectura existente.
2. El catálogo debe cargarse desde un recurso local versionado; no debe depender de una conexión de red.
3. Valida el JSON al cargar: IDs únicos, 120 especies, 40 familias, tres etapas por familia, etapas válidas y referencias coherentes.
4. Añade un adaptador entre el JSON y los modelos reales de dominio.
5. Evita meter lógica de evolución dentro de composables.
6. Persiste descubrimientos y evoluciones con el mecanismo ya usado por Ahorra.
7. Usa migraciones compatibles y valores por defecto seguros.
8. No borres datos de usuarios ni reinicies la base de datos.
9. Mantén compatibilidad con instalaciones actualizadas desde versiones anteriores.
10. No añadas dependencias sin justificar; prioriza las existentes.

### Compatibilidad del modelo
No supongas que `Species` tiene los mismos campos que el JSON. Crea un mapper entre DTO de catálogo y modelo interno, o adapta el modelo de forma compatible. No cambies nombres de campos persistidos sin migración.

### Assets
Define un esquema de nombres determinista, por ejemplo:
`creatures/{familyId}/{speciesId}.webp`
Ajusta la ruta al pipeline real del proyecto. Implementa fallback si un asset no está disponible, sin crashear.

## PRUEBAS OBLIGATORIAS

Añade pruebas unitarias/integración/UI adecuadas para:
- Catálogo contiene exactamente 120 especies y 40 familias.
- Cada familia tiene exactamente tres etapas.
- IDs únicos y relaciones de evolución válidas.
- Valores de afinidad y rareza mapeados a enums existentes.
- Progreso 0%, 34%, 35%, 74%, 75% y 100%.
- Evolución no repetida por eventos duplicados.
- Evolución permanente tras retirada de dinero.
- Objetivo pausado, archivado, editado o eliminado.
- Restauración de datos y actualización desde una versión anterior.
- Assets faltantes.
- Accesibilidad, escalado de texto y reducción de movimiento.
- Regresión de operaciones financieras existentes.

Ejecuta:
- Tests unitarios.
- Tests de integración disponibles.
- Lint.
- Compilación debug.
- Si el entorno lo permite, compilación release y comprobación de firma/configuración sin publicar.

No declares éxito si algún comando no se ejecutó. Informa de los errores reales.

## ENTREGABLES

Al finalizar, entrega:
1. Resumen de lo implementado.
2. Lista de archivos creados/modificados.
3. Explicación del mapeo entre JSON y modelos existentes.
4. Confirmación del número real de especies/familias cargadas.
5. Capturas o descripción de pantallas implementadas.
6. Estado de los assets: terminados, placeholders y pendientes.
7. Tests ejecutados y resultados.
8. Problemas encontrados y decisiones pendientes.
9. Pasos exactos para compilar y probar.
10. Confirmación explícita de que la lógica financiera original no se modificó, o detalle exacto de cualquier cambio inevitable.

## ORDEN DE TRABAJO

Trabaja por fases y no te saltes la auditoría:

FASE A — Auditoría del proyecto y diagnóstico.
FASE B — Plan de integración y riesgos; espera aprobación solo si hay una decisión que pueda romper datos o cambiar una regla de negocio.
FASE C — Importación y validación del catálogo.
FASE D — Adaptación de dominio, persistencia y evolución.
FASE E — UI de compañero, colección, ficha y descubrimiento.
FASE F — Assets y fallbacks.
FASE G — Pruebas, compilación y revisión de regresiones.
FASE H — Informe final.

Si hay acceso al repositorio y no existe un riesgo destructivo, continúa implementando sin detenerte a pedir permiso por cada archivo. Si falta el proyecto fuente, detente después del diagnóstico y solicita el repositorio Android Studio completo. No afirmes que puedes integrar cambios directamente en un APK compilado.

**Prioridad absoluta: mantener Ahorra estable, segura, coherente y compilable. El ecosistema de criaturas debe mejorar la experiencia sin comprometer el núcleo financiero.**
