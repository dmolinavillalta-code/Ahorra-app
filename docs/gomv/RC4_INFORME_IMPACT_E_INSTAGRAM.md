# RC4 — GOMV Impact e Instagram oficial
## Canal oficial (regla innegociable) — Verificado (pruebas)
- Único canal social oficial: Instagram `@gomv.agency`, URL exacta `https://www.instagram.com/gomv.agency?bqrl=MW4wbG9vcmJxeWFuYQ==` (constante única en `OfficialChannels.kt`).
- Presente en: **Perfil**, **Información de GOMV** (Ajustes → Acerca de) y **GOMV Impact**. Etiqueta «Instagram oficial de GOMV» y aviso: «canal de información, no de atención al cliente ni de soporte».
- Enlace: `ACTION_VIEW` con la URL https. Android abre la app de Instagram si está instalada (enlaces de aplicación) o el navegador; si no hay ninguno, muestra un mensaje sin cerrarse. **Esto último no se ha probado en dispositivo (Pendiente)**: depende de que Instagram esté configurado como gestor de ese enlace.
- No hay otras redes, correos ni teléfonos: prueba automática de código/recursos (`OfficialChannelsTest`) busca Facebook, TikTok, X, LinkedIn, YouTube, `mailto:`, `tel:`, etc., y exige una sola referencia a instagram.com.
## GOMV Impact — implementación real
Sección propia (pantalla completa) accesible desde Inicio (tarjeta) y Perfil: **Misión**, **Cómo funciona**, **Modelo de contribución empresarial**, **Criterios de colaboración**, **Transparencia y verificación**, **Participación voluntaria**, **Resultados verificados** (vacío hasta que existan datos reales; estructura `ImpactProgram`), **Preguntas frecuentes** (5) e **Instagram oficial**. Estado visible «Fase de preparación».
No se inventan organizaciones, comidas, beneficiarios, donaciones ni cifras; los apartados futuros están marcados «previsto»; se afirma que GOMV no custodia los ahorros y que no se atribuye a nadie una donación que no haya hecho. Los textos son redacción propia: **requieren validación del propietario y revisión legal antes de publicar** (Pendiente).
## Limitaciones
No se ha revisado visualmente en dispositivo (sin capturas propias). Los acuerdos reales y resultados verificados no existen: el apartado «Resultados verificados» permanecerá vacío por diseño.
