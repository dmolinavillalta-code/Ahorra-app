# Métricas de producto y plan de pruebas con personas reales

## Principio
GOMV no tiene hoy analítica ni red (sin permiso INTERNET). No se ha medido nada ni existen resultados de usuarios. Todo lo siguiente es un diseño.

## Métricas (privacidad desde el diseño)
| Métrica | Cómo medirla sin datos financieros |
|---|---|
| Activación, primer objetivo, primera aportación | contadores locales (booleanos/fechas) calculables en el dispositivo; en el piloto, informados por la persona o vía formulario |
| Retención y uso recurrente | días con apertura (local); en piloto, sesión de seguimiento |
| Objetivos activos/completados | ya derivables del estado local; reportar solo agregados |
| Errores y abandono | informes de fallos opcionales (con consentimiento) si se añadiera un servicio; hoy: Android vitals de Google Play |
| Satisfacción | encuesta breve voluntaria (p. ej. SUS/NPS) en el piloto |
| Coste operativo | contabilidad |
Regla: nunca importes, nombres de objetivos ni notas; solo recuentos agregados. Cualquier envío requiere consentimiento explícito y actualizar política y Data safety.

## Plan de pruebas con usuarios (piloto)
1. Reclutar 8–12 personas de perfiles distintos (primera vez con apps financieras, uso habitual, 55+, lector de pantalla, móvil modesto) con consentimiento informado.
2. Tareas: instalar, crear objetivo, registrar aportación, corregir un error de registro, pausar/reanudar, ver un trofeo, exportar/borrar datos.
3. Medir: tasa de tarea completada, tiempo, errores, preguntas "¿qué cantidad es dinero real?" (comprensión de que son anotaciones), escala SUS.
4. Cuestionario final y entrevista de 15 min. Sin grabar datos financieros reales (usar importes ficticios).
5. Criterios de salida: ≥ 90 % completa las tareas clave; sin pérdidas de datos; comprensión correcta de que GOMV no custodia dinero.
6. No se harán afirmaciones comerciales de satisfacción o resultados hasta tener estos datos.
