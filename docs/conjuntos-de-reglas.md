# Conjuntos de reglas

Registro de cambios de cada conjunto de reglas. Un conjunto se identifica como `4.4-AAAA-MM`, donde la fecha es la de la bitácora del Anexo 4.4 en la que se basa (no la fecha de publicación de la librería).

Reglas para mantener este archivo:

- Cada conjunto nuevo agrega una entrada arriba de las anteriores. Las entradas viejas no se editan.
- Cada entrada dice en qué bitácora y XSD se basa (con referencia a `fuentes.md`), y lista reglas nuevas, corregidas, eliminadas y pendientes.
- Cuando el Anexo contradice al blueprint o a otro documento, manda el Anexo y la diferencia se anota aquí.
- El detalle de cada regla (fórmula, origen, página) vive en [catalogo-reglas.md](catalogo-reglas.md); aquí solo va el resumen de cambios.

---

## `4.4-2026-04` (vigente)

- **Base:** Anexos y Estructuras 4.4 con bitácora al 22/04/2026 y los cuatro XSD con `Last-Modified` 22/04/2026. Hashes en [fuentes.md](fuentes.md).
- **Reemplaza a:** el conjunto de ejemplo `4.4-2026-05` del blueprint, que nunca se publicó. Los cambios se listan respecto al catálogo de `CLAUDE.md` §8 en su versión original.
- **Total:** 42 reglas (8 de clave y consecutivo, 13 de partes y documento, 18 de cálculo, 3 de firma).
- **Decisiones:** [ADR 0004](adr/0004-firma-ausente-tolerancia-y-c14n.md).

### Eliminadas

- `CLAVE-LARGO`: el XSD ya valida largo y caracteres; desde el 22/04/2026 la clave admite letras en la identificación. Lo útil pasa a `CLAVE-DIGITOS`.
- `LINEA-NUMERO`: el Anexo no exige numeración desde 1 ni consecutiva; el rango 1-1000 ya lo valida el XSD.
- `RECEPTOR-REQUERIDO`: en la factura lo exige el XSD; en las notas depende del comprobante original, que no está disponible.
- `REFERENCIA-REQUERIDA`: en las notas lo exige el XSD; los dos casos de la factura pasan a la segunda versión.
- `REFERENCIA-CODIGO`: el catálogo de códigos ya lo valida el XSD; lo demás pasa a `REFERENCIA-DATOS`.

### Corregidas (mismo id)

- `CLAVE-EMISOR`: la identificación son caracteres (la jurídica puede tener letras).
- `CONSEC-FORMATO`: solo verifica lo que el XSD no cubre; pasa a ADVERTENCIA y a criterio propio.
- `FECHA-FORMATO`: además de la zona horaria, exige año de cuatro cifras y hora hasta 23, como el formato RFC 3339 que cita el Anexo (p.19); `xs:dateTime` admite lo contrario.
- `FECHA-FUTURA`: se declara criterio propio (los 5 minutos no están en el Anexo).
- `IDENT-FORMATO`: jurídica alfanumérica, sin cero inicial en física y DIMEX, se agregan los tipos 05 y 06 (solo formato), y se aplica también al tercero de otros cargos.
- `MONEDA-TIPO-CAMBIO`: con CRC el tipo de cambio debe ser exactamente 1.
- `CABYS-FORMATO`: incluye los códigos de componentes de surtido.
- `MEDIO-PAGO`: verifica presencia según la condición de venta y campos condicionales, no el catálogo.
- `LINEA-IMPUESTO`: fórmula según el código de impuesto, no solo base por tarifa.
- `RESUMEN-TOTALES-VENTA`: fórmulas exactas por servicio y mercancía; con exoneración, el reparto pasa a `RESUMEN-EXONERACION` y aquí queda la suma de gravado más exonerado.
- `RESUMEN-COMPROBANTE`: fórmula exacta y cuadre con los medios de pago.
- `FIRMA-PRESENTE`: **pasa de ADVERTENCIA a ERROR**, reemplaza al error XSD de firma faltante y se desactiva con la opción "sin firma".
- `FIRMA-INTEGRIDAD`: agrega los algoritmos permitidos y acepta C14N 20010315 y exc-c14n.

### Nuevas

- Paso 6: `CLAVE-DIGITOS`.
- Paso 7: `CORREO-FORMATO`, `TELEFONO-FORMATO` (ADVERTENCIA), `CONDICION-VENTA`, `CONDICION-VENTA-13` (ADVERTENCIA), `OTROS-CARGOS`, `REFERENCIA-DATOS`, `VALOR-POSITIVO`.
- Paso 8: `LINEA-DESCUENTO`, `LINEA-BASE-IMPONIBLE`, `LINEA-TARIFA-CODIGO`, `LINEA-EXONERACION` (ADVERTENCIA), `LINEA-IMPUESTO-NETO`, `RESUMEN-EXONERACION` (ADVERTENCIA), `RESUMEN-VENTA-NETA`, `RESUMEN-DESGLOSE-IMPUESTO`, `RESUMEN-IMPUESTO-ASUMIDO`, `RESUMEN-OTROS-CARGOS`.

### Diferencias con el Anexo que se documentan

- El código de referencia 02 tiene significados distintos en el Anexo (corrección de monto, nota 9, p.73) y en la documentación de los XSD (corrección de texto). Ninguna regla depende de él; la nota de débito de ejemplo usa el código 04.
- El código de condición de venta 13 aparece habilitado y restringido en dos lugares del Anexo; se reporta como advertencia.
- Firma: se acepta el filtro XPath exacto del ejemplo de firma del Anexo (en lugar de la transformación enveloped) y SHA-1 solo en `xades:CertDigest`, porque ese ejemplo los usa. Que la firma cubra todo el documento se reporta en `FIRMA-INTEGRIDAD`. Detalle en `catalogo-reglas.md`, notas del paso 10.
- Detalle de todas las discrepancias en `catalogo-reglas.md` §6.

### Precisiones de las reglas de cálculo

Se apartan del catálogo contrastado o lo concretan, para no rechazar comprobantes legítimos. El detalle está en `catalogo-reglas.md` (paso 8 y §7).

- En el desglose de impuestos puede faltar un par cuyo monto es cero en todas las líneas.
- Con impuesto asumido en parte, o cobrado en fábrica (01), el desglose admite cualquier monto entre cero y el neto.
- En las bebidas del impuesto 05 vale el cociente redondeado a 5 decimales antes de multiplicar.
- Un total condicional que no viene en el resumen cuenta como cero.
- Una línea que no se puede clasificar vuelve rango el total de venta, en lugar de apagar la comparación.
- Con exoneraciones, que gravado más exonerado sumen las líneas gravadas es ERROR; cómo se reparte sigue siendo advertencia.
- La tolerancia de esas dos comparaciones crece con la cantidad de líneas exoneradas.
- La regalía o bonificación con IVA cobrado al cliente (descuento 02) también admite `MontoTotal` como base.
- En líneas exentas o no sujetas se acepta base imponible cero (criterio propio).
- No se comparan: base editable (impuesto 07 o fábrica 01), impuestos sin fórmula (02 y 99), impuestos con `MontoExportacion`, la base y el código de tarifa de líneas con surtido, ni sumas con un sumando ausente o ilegible.

### Pendientes para la segunda versión

- IVA devuelto (`TotalIVADevuelto`).
- CAByS obligatorio en notas de crédito y débito.
- Casos especiales de identificación 05 y 06 (dónde se permiten, condición de venta 12, `OtrasSenasExtranjero`, receptor 06).
- Referencia obligatoria en la factura con exoneración tipo 11 o con receptor 05 y condición 12.
