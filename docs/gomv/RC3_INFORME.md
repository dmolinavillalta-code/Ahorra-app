# GOMV Prestige RC3 — Signature Experience (informe)

Leyenda: **V** Verificado (ejecutado) · **VP** Verificado parcialmente · **P** Pendiente · **B** Bloqueado por falta de recursos · **NA** No aplicable.
Base: RC2 (rama `rc2`, que contiene RC1 + pruebas/auditorías). RC3 se trabaja en la rama `rc3`; RC1 y RC2 siguen intactas. Sin cambios de `applicationId`, firma ni keystore.

## 1. Antes / después (descripción; no hay capturas)
No hay emulador ni dispositivo en el entorno de desarrollo, así que **no se adjuntan capturas** (B). Cambios en lenguaje:
| Área | RC2 (antes) | RC3 (después) |
|---|---|---|
| Inicio | Tarjeta resumen + próximas aportaciones + trofeos + lista de objetivos | Resumen con etiqueta «registrado por ti · sin verificación bancaria» y evolución del mes; **gráfico de evolución**; **GOMV Accounts**; **tarjeta GOMV Impact**; **actividad reciente**; después lo anterior |
| Gráfico | Solo por objetivo y barras mensuales en Análisis | Gráfico global con 5 periodos, consulta táctil por tramo y comparación con el periodo anterior |
| Espacios | No existían | GOMV Accounts (virtuales) |
| Impact | Solo documento | Pantalla completa de 8 secciones + resultados + FAQ + contacto, accesible desde Inicio y Perfil |
| Sensorial | Sonido, vibración, movimiento reducido | + intensidad (suave/normal) de sonido y vibración |

## 2. Inicio (V compilación/pruebas CI; VP visual)
Resumen: total registrado, pendiente, progreso general, objetivos activos (ya existían) + evolución respecto al periodo anterior. **Se etiqueta siempre como importes anotados por la persona**; no se usa la palabra "saldo". No existe integración bancaria, así que no hay nada "verificado".

## 3. Gráfico de evolución (V lógica; VP interfaz)
`core/Evolution.kt` calcula la serie (puro y probado): semana (7 puntos diarios), mes (30 diarios), 6 meses (26 semanales), año (12 mensuales), histórico (mensual desde la primera aportación). Acumulado = aportaciones reales ≤ día; el acumulado previo a la ventana se usa como base; las monedas no se mezclan. Sin datos: estado vacío que invita a la primera aportación, sin dibujar nada. Interacción: tocar/arrastrar muestra importe acumulado y aportado del tramo (háptica ligera, **sin audio al arrastrar**); la animación de aparición se omite con «reducir animaciones». Descripción de accesibilidad con totales.
Pruebas (JVM, ejecutadas): vacío en los 5 periodos, nº de puntos, acumulado monótono y termina en el total, monedas separadas, base previa/periodo anterior, histórico sin comparación.

## 4. GOMV Accounts (V núcleo; VP interfaz)
Diseño anti-duplicación: **un espacio no guarda dinero**. Su importe es la suma de lo ahorrado en sus objetivos y cada objetivo está en un solo espacio (o en «Ahorro general» virtual), por lo que la suma de espacios == total por moneda **por construcción**, y se prueba. Nombre, icono, objetivo opcional (propio o suma de objetivos), progreso, historial de movimientos, edición, creación propia y plantillas (Emergencias, Vivienda, Viajes, Vehículo, Educación). Eliminación segura: los objetivos vuelven a «Ahorro general», no se borra ninguna aportación y el total no cambia. Un objetivo no puede entrar en un espacio de otra moneda. Sin IBAN ni lenguaje bancario; nota visible de que son espacios virtuales.
No se permite repartir un mismo objetivo entre varios espacios (decisión deliberada: evita duplicados). Formato de datos **v4** (aditivo, migración v3→v4 con copia previa `pre-v3`); un archivo RC3 **no** se abre en RC1/RC2 (rechazan versiones futuras en lugar de perder datos).
Pruebas: 10 de Accounts + 2 de formato en `:app`.

## 5. GOMV Impact (V compilación/pruebas; VP visual)
Sección funcional accesible desde Inicio y desde Perfil (pestaña de la navegación principal). Contiene los 10 apartados pedidos. **Estado: «Fase de preparación»**, sin organizaciones, cantidades ni resultados inventados; el contenido que describe el futuro está marcado como «previsto». Resultados: estructura de datos (`ImpactProgram`) vacía y preparada para recibir datos reales con fuente. Nada sale de los ahorros del usuario; se dice explícitamente. No hay imágenes de personas. El canal de contacto indica que aún no existe. **Los textos son redacción propia y requieren revisión del propietario/legal antes de publicar.**

## 6. Signature Sound y háptica (VP)
Los 9 sonidos originales de RC1 (sintetizados por `tools/sounds/gen_sounds.py`, sin material de terceros) cubren: botón (TAP/KEY), confirmación (SAVE), creación (SUCCESS), objetivo completado (UNLOCK/ceremonia), trofeo (TROPHY), error (ERROR), navegación (TAP suave). Se mantiene el tamaño sin añadir audio. Controles: sonido on/off, vibración on/off, **intensidad** (nuevo), reducir animaciones; respeta modo silencio y la respuesta háptica del sistema; sin vibración continua ni audio al desplazarse. **No se han escuchado ni sentido en un dispositivo (P)**: la calidad y el volumen relativo hay que validarlos a mano (ver plan físico RC2 + estas filas).

## 7. Rendimiento (VP: sin mediciones en dispositivo)
**No se declara ningún FPS.** No hay dispositivo, así que no se ha medido fluidez, batería ni memoria (B). Lo ejecutado: tiempo de cálculo en JVM de escritorio con el peor caso (20 000 aportaciones, 100 objetivos): evolución 4–16 ms por periodo, resumen de espacios 49 ms (primera ejecución, JIT frío). En un móvil de gama baja puede ser varias veces mayor; los cálculos se hacen en `remember` (no en cada recomposición) pero **en el hilo principal**; si en pruebas reales se nota, se moverán a un hilo de fondo. Revisión estática: animaciones de bajo coste (Canvas, una `Animatable`), sin bucles infinitos, sonidos en `SoundPool` compartido, sin fugas conocidas (sin `Context` estáticos de Activity). Pendiente: Macrobenchmark/Perfetto en 2–3 dispositivos.

## 8. Accesibilidad (VP: revisión estática, sin TalkBack real)
Hecho: descripción semántica del gráfico y de los botones de icono; información no transmitida solo por color (texto «+/−», etiquetas de estado); controles de audio/vibración/animación; movimiento reducido respetado; objetivos táctiles ≥ 48 dp en chips/botones (Material); tipografía escalable (`sp`; el gráfico mantiene altura fija y los textos están fuera del Canvas). Pendiente (P): TalkBack real, contraste medido (el latón sobre tinta oscura debe comprobarse con una herramienta), escala de fuente 200 %.

## 9. Pruebas ejecutadas
- JVM (`core`): 140 pasan, 0 fallan (incluye 19 RC2 + 14 RC3).
- CI (`:app`): ver estado en el registro de cambios / mensaje de entrega.
- No ejecutado: pruebas en dispositivo, sonido, vibración, rendimiento, TalkBack, migración con datos reales RC1→RC3.

## 10. Migración desde RC1/RC2 (VP)
v3→v4 probada con datos sintéticos (JVM y `:app`). Misma firma y `applicationId`: se instala encima. Copia `pre-v3` antes de migrar. Sin probar con un dispositivo con datos reales (P).

## 11. Errores / pendientes
Ver `RC3_ERRORES_PENDIENTES.md`.
