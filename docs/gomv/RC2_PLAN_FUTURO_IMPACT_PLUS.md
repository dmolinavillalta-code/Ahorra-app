# GOMV Impact / GOMV Plus — plan de implementación futura (NO implementado en RC2)
Principio: nada de esto entra en RC2 ni toca su estabilidad. Sin donaciones, pagos ni suscripciones dentro de la app hasta decisión expresa.
1. **Prerrequisitos:** RC2 validada en dispositivos y piloto; política de privacidad publicada; decisión legal/fiscal del propietario.
2. **Impact (fase I1):** solo informativo y local: "porcentaje de tu ahorro" que la persona decide destinar, anotado manualmente, siempre distinguiendo "registrado por ti" de "verificado". Sin mover dinero. Ver `GOMV_IMPACT.md`.
3. **Plus (fase P1):** funciones de comodidad (más temas, informes) tras *feature flag* local; la facturación, si llega, vía Google Play Billing y solo con aprobación (ver `MONETIZACION.md`).
4. **Ramas y pruebas:** rama de feature, pruebas de núcleo primero, migración de datos aditiva (v4) con copia previa, y regresión completa de RC2 antes de integrar.
5. **No negociable:** sin cuentas obligatorias, sin transmisión de datos personales, sin afirmar custodia de dinero.
