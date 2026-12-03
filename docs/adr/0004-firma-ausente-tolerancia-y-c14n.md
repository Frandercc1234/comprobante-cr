# ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas

- Estado: aceptada
- Fecha: 2026-12-03
- Decidió: el autor (después del contraste del catálogo con el Anexo 4.4)

## Contexto

El contraste del catálogo del blueprint (`CLAUDE.md` §8) con Anexos y Estructuras 4.4 (bitácora al 22/04/2026) dejó varias decisiones abiertas:

- El blueprint pone `FIRMA-PRESENTE` como ADVERTENCIA, pero el Anexo (p.60) y los cuatro XSD (`ds:Signature` con `minOccurs=1`) la hacen obligatoria. Un XML sin firma ya produce un error XSD, así que la advertencia no tenía efecto.
- El Anexo no da una tolerancia numérica. Solo dice que los montos llevan 5 decimales, que se redondea mitad hacia arriba (p.14) y que se aceptan márgenes para sistemas de 2 decimales sin decir cuánto (bitácora 4.2, p.12).
- El Anexo pide canonicalización C14N 20010315 (p.14). Hay firmadores que usan exc-c14n.
- Algunas reglas salen del Anexo y otras son decisiones del proyecto, y el catálogo no las distinguía.
- El reparto gravado/exonerado del resumen usa un porcentaje que el Anexo no aclara si es por línea o por documento (pp.50-52).
- La firma del proyecto nunca se ha enviado a Hacienda.

El detalle de cada regla está en [docs/catalogo-reglas.md](../catalogo-reglas.md).

## Decisión

1. **Firma ausente es ERROR.** Un XML sin `ds:Signature` produce un solo hallazgo `FIRMA-PRESENTE` (ERROR), que **reemplaza** al hallazgo `XSD` por el elemento `ds:Signature` faltante. No se reportan los dos.
2. **Opción "sin firma".** `Validador` acepta una opción para validar un borrador antes de firmarlo (CLI `--sin-firma`). Con ella:
   - no se ejecuta `FIRMA-PRESENTE` y no se reporta el error XSD de `ds:Signature` faltante (ni el hallazgo de la regla ni el del XSD);
   - el filtro alcanza **solo** ese error XSD concreto (elemento `ds:Signature` esperado y ausente como hijo de la raíz), identificado por el elemento esperado y no por el texto del mensaje;
   - **no** oculta ningún otro hallazgo: el resto de errores XSD (incluido cualquier error dentro de una firma presente) y todas las demás reglas se reportan igual. Si el XML sí trae una firma, `FIRMA-INTEGRIDAD` y `FIRMA-XADES` se ejecutan.
   - El `Resultado` indica que se validó sin firma, para que nadie lo confunda con un comprobante listo para enviar.
3. **Reparto en el tiempo.** El paso 5 solo agrega la opción al modelo (`Validador` y contexto). La supresión del error XSD y la regla `FIRMA-PRESENTE` llegan con las reglas `FIRMA-*` del paso 10.
4. **Tolerancia 0,01, configurable.** Es criterio propio. Se compara `|declarado − esperado| ≤ TOLERANCIA`, y los totales del resumen se comparan contra los campos de línea tal como vienen, no recalculados. Configurable en la librería y en la CLI (`--tolerancia`). La constante cita p.12 y p.14 del Anexo como contexto.
5. **Canonicalización.** El firmador usa C14N 20010315 (`http://www.w3.org/TR/2001/REC-xml-c14n-20010315`), como pide el Anexo. El verificador acepta también exc-c14n (`http://www.w3.org/2001/10/xml-exc-c14n#`), con o sin comentarios en ambos casos, porque es la otra forma habitual y no altera la seguridad de la verificación.
6. **Origen de cada regla.** `Regla` declara `origen()`: `ANEXO` (con sección o nota y página en `referencia()`) o `CRITERIO_PROPIO` (con la razón y la parte del Anexo que da contexto). Se exporta como `"origen"` en `reglas.json`. Son criterio propio en `4.4-2026-04`: la tolerancia, `FECHA-FUTURA` (los 5 minutos) y `CONSEC-FORMATO`.
7. **Exoneración.** El reparto gravado/exonerado del resumen se calcula por línea y se reporta como ADVERTENCIA (`RESUMEN-EXONERACION`), con la fórmula documentada como interpretación. El monto exonerado de cada línea (`LINEA-EXONERACION`) tiene fórmula explícita en el Anexo (p.46) y, por decisión del autor, también se reporta como ADVERTENCIA: toda la exoneración se trata como interpretación.
8. **Condición de venta 13** se reporta como ADVERTENCIA (`CONDICION-VENTA-13`) porque el Anexo se contradice (bitácora p.5 frente a la nota al pie 24, p.70).
9. **Firma no probada contra Hacienda.** Requisito para la publicación (paso 19): los dos README deben decir que la firma XAdES-EPES del proyecto se verificó con sus propias pruebas y no se ha probado contra la plataforma de Hacienda.

## Cambios respecto al blueprint

- §8: `FIRMA-PRESENTE` deja de ser ADVERTENCIA y pasa a ERROR, con la opción "sin firma".
- §8: el catálogo cambia. Se eliminan `CLAVE-LARGO`, `LINEA-NUMERO`, `RECEPTOR-REQUERIDO`, `REFERENCIA-REQUERIDA` y `REFERENCIA-CODIGO`; entran `CLAVE-DIGITOS`, `REFERENCIA-DATOS` y 16 reglas nuevas; se corrigen otras. Lista completa en `docs/catalogo-reglas.md` y en `docs/conjuntos-de-reglas.md`.
- §6: `Regla` gana `origen()` y `reglas.json` gana `"origen"`.
- El id del conjunto vigente es `4.4-2026-04` (ya acordado en `fuentes.md`).

## Consecuencias

- Los cuatro XML válidos del generador traen hoy una firma de relleno, que `FIRMA-INTEGRIDAD` va a rechazar. En el paso 10 hay que firmarlos de verdad en la prueba (con el .p12 generado en tiempo de prueba) o quitar la firma de relleno y validarlos con la opción "sin firma". `CoberturaReglasTest` (paso 9) debe usar la misma decisión.
- Los casos inválidos de las reglas de negocio se validan con "sin firma" o firmados; si no, `FIRMA-PRESENTE` aparecería en todos.
- Una tolerancia configurable hace que un mismo XML pueda pasar o no según el valor. El `Resultado` no la incluye hoy; si se expone en la API conviene devolverla.
- Que la firma no esté probada contra Hacienda es un riesgo conocido y declarado, no una garantía.
