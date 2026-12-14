# RC2 — Plan de pruebas en dispositivo y plan piloto

**Estado: NINGUNA de estas pruebas se ha ejecutado** (no hay dispositivo físico en el entorno de desarrollo). Son la lista reproducible para el propietario. Marca cada fila con Pasa / Falla / Notas.

## A. Pruebas físicas (mínimo: 1 móvil Android 8–10, 1 Android 14+, 1 pantalla pequeña ≤5.5", 1 grande/plegable si es posible)
| # | Prueba | Esperado |
|---|---|---|
| 1 | Instalar RC2 **encima** de RC1 con datos | Se conservan objetivos, aportaciones y trofeos |
| 2 | Instalación limpia + onboarding | Sin cierres; aviso "importes introducidos por ti" visible |
| 3 | Crear objetivo, aportar normal / extra, borrar aportación | Progreso = suma exacta |
| 4 | Pausar y reanudar, completar objetivo | Plan se desplaza; completado bloquea aportes |
| 5 | Cerrar app a la fuerza y reabrir | Datos y trofeos persisten |
| 6 | PIN: crear, cambiar, quitar; 5 fallos seguidos | Bloqueo progresivo; persiste tras reiniciar el móvil |
| 7 | Autobloqueo 30 s/5 min, volver desde selector de archivos | Bloquea / no bloquea según ajuste |
| 8 | Biometría activar/usar/cancelar; cambiar huellas del sistema | Desbloquea con PIN siempre; los datos no se pierden |
| 9 | Exportar cifrada, borrar todo, importar con contraseña correcta/incorrecta | Restaura / mensaje claro |
| 10 | Importar archivo corrupto/truncado/de otra app | Rechazo sin cambios; los datos existentes intactos |
| 11 | Importar encima de datos existentes | Pide confirmación; existe copia `pre-import` |
| 12 | Exportar a Drive/almacenamiento externo y reimportar | Funciona con el selector del sistema |
| 13 | Sonidos y vibración con volumen alto/silencio/No molestar | Respeta silencio; sin cortes |
| 14 | Gestos (deslizar para confirmar, gráfico) y rendimiento en gama baja | Fluido, sin saltos |
| 15 | Resoluciones/escala de fuente 200 %/modo oscuro | Sin texto cortado; trofeos legibles |
| 16 | TalkBack en Inicio, Aportar, Trofeos, Ajustes | Etiquetas razonables, orden lógico |
| 17 | Recordatorios (permiso de notificaciones Android 13+) | Llegan; denegar no rompe |
| 18 | Girar/dividir pantalla, volver desde segundo plano | Sin pérdida de estado |
| 19 | 51 trofeos: revisar descripciones y categorías en pantalla | Entendibles; 0 mascotas accesibles |
| 20 | Consumo de batería/memoria tras 10 min | Sin anomalías |
Registrar: modelo, versión Android, versión de la app, resultado, captura.

## B. Plan piloto (8–12 personas, 2 semanas)
- **Participantes:** voluntarios reales captados por el propietario; **no hay participantes ni resultados inventados**. Mezclar perfiles (ahorrador habitual/ocasional, gama baja y alta).
- **Consentimiento:** explicar por escrito qué se prueba, que es voluntario, que pueden retirarse y que la app no envía datos. Pedir feedback por formulario aparte (sin datos financieros reales: usar importes de ejemplo o redondeados).
- **Tareas guiadas:** instalar, crear objetivo, 3 aportaciones, exportar/importar, activar PIN, mirar trofeos.
- **Métricas (sin telemetría en la app):** tareas completadas sin ayuda, tiempo, errores vistos, claridad (1–5), "¿entiendes que GOMV no mueve dinero?" (sí/no), bugs con captura.
- **Criterios de salida:** 0 pérdidas de datos, 0 cierres en tareas básicas, ≥ 80 % entienden el aviso. Con 8–12 personas **no se pueden sacar conclusiones estadísticas ni de mercado**; solo detectar problemas de uso.
