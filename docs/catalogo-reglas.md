# Catálogo de reglas contrastado con el Anexo 4.4

Conjunto de reglas: **`4.4-2026-04`** (ver [fuentes.md](fuentes.md) y [conjuntos-de-reglas.md](conjuntos-de-reglas.md)).
Fuente: Anexos y Estructuras 4.4, bitácora al 22/04/2026, PDF de 99 páginas con el SHA-256 de `fuentes.md`. XSD: los cuatro de `fuentes.md`.
Decisiones de diseño asociadas: [ADR 0004](adr/0004-firma-ausente-tolerancia-y-c14n.md).

Este documento es la fuente detallada de las reglas de negocio. `CLAUDE.md` §8 tiene un resumen; si difieren, manda este documento, y por encima de este, el Anexo.

## 1. Cómo leer este documento

- **Páginas.** Son las del número impreso en el pie del PDF ("Página N de 99").
- **Texto.** Todo está escrito con palabras propias. No se copia texto del Anexo (ver "Condiciones de uso" en `fuentes.md`). Cada regla cita la sección, nota o página donde está la exigencia; quien necesite el texto exacto lo lee en el PDF oficial.
- **Origen.** Cada regla declara uno de dos orígenes:
  - `anexo`: la exigencia está escrita en el Anexo (se cita sección o nota y página).
  - `criterio-propio`: la regla, o la parte que decide su resultado, es una decisión del proyecto. Se dice por qué y qué parte del Anexo da contexto.
- **Lo que ya cubre el XSD no se repite.** Si el XSD ya rechaza algo (largo, enumeración, `minOccurs`, valores negativos en montos), la regla no lo vuelve a verificar. Así un XML con un error produce un hallazgo y no dos.
- **Tolerancia.** Toda comparación de montos usa `TOLERANCIA` (0,01 por defecto, configurable). Ver §7.
- **Comparación contra lo declarado.** Los totales se comparan contra la suma de los campos de línea **tal como vienen en el XML**, no contra valores recalculados. Si una línea está mal, falla la regla de línea, y el resumen no arrastra ese error.
- **Paso.** Paso de construcción de `CLAUDE.md` §12 donde se implementa (6 clave y consecutivo, 7 partes y documento, 8 cálculo, 10 firma).
- **Nodos ausentes.** Si el nodo que la regla necesita no está (porque el XSD ya reportó el faltante), la regla se omite sin hallazgo.

## 2. Reglas del conjunto `4.4-2026-04`

Columnas: `Aplica` usa los códigos de tipo (01 factura, 02 nota de débito, 03 nota de crédito, 04 tiquete). `Sev.` es ERROR o ADVERTENCIA.

### Paso 6. Clave y consecutivo

| Id | Aplica | Sev. | Origen | Qué verifica | Nota de implementación |
|---|---|---|---|---|---|
| `CLAVE-DIGITOS` | todos | ERROR | anexo: campo Clave p.18; nota 3, pp.65-68; bitácora 22/04/2026 punto 1, p.3 | Las posiciones 1-9 y 22-50 de la clave son dígitos. Solo las posiciones 10-21 (identificación) pueden tener letras. | Reemplaza a `CLAVE-LARGO`. El largo de 50 y el juego de caracteres los valida el XSD (`[a-zA-Z0-9]{50}`). |
| `CLAVE-PAIS` | todos | ERROR | anexo: nota 3 inciso a), p.67 | Posiciones 1-3 = `506`. | |
| `CLAVE-FECHA` | todos | ERROR | anexo: nota 3 incisos b) a d), p.67; FechaEmision p.19 | Posiciones 4-9 (día, mes, año en dos cifras) = fecha de `FechaEmision`. | Usar la fecha local en la zona horaria que declara `FechaEmision`; no convertir a UTC. |
| `CLAVE-EMISOR` | todos | ERROR | anexo: nota 3 inciso e), p.67; nota 4.1, p.69 | Posiciones 10-21 = número de identificación del emisor rellenado a 12 con ceros a la izquierda. | Son "caracteres", no "dígitos": la cédula jurídica puede tener letras. |
| `CLAVE-CONSECUTIVO` | todos | ERROR | anexo: nota 3 inciso f), p.67 | Posiciones 22-41 = `NumeroConsecutivo`. | |
| `CLAVE-SITUACION` | todos | ERROR | anexo: nota 3 inciso g), pp.67-68 | Posición 42 ∈ {1, 2, 3}. | |
| `CONSEC-TIPO` | todos | ERROR | anexo: nota 3 inciso c), p.66 | Posiciones 9-10 del consecutivo = código del tipo que corresponde al elemento raíz (01, 02, 03, 04). | |
| `CONSEC-FORMATO` | todos | ADVERTENCIA | criterio-propio (contexto: nota 3 incisos a, b y d, p.66) | Local ≠ `000`, terminal ≠ `00000` y número ≠ `0000000000`. | El XSD ya exige 20 dígitos. La nota describe cómo se numera pero no dice que esos valores se rechacen; por eso es advertencia. La secuencia sin saltos la verifica Hacienda con su base de datos y queda fuera. |

### Paso 7. Partes y documento

| Id | Aplica | Sev. | Origen | Qué verifica | Nota de implementación |
|---|---|---|---|---|---|
| `FECHA-FORMATO` | todos | ERROR | anexo: FechaEmision, p.19 | `FechaEmision` trae desfase horario (`Z` o `±hh:mm`), año de cuatro cifras y hora de 00 a 23. | Las tres exigencias salen del formato que declara el Anexo en p.19 (`date-time` de RFC 3339, sección 5.6). `xs:dateTime` valida el resto, pero acepta fechas sin zona, años de más de cuatro cifras o negativos y la hora `24:00:00`. |
| `FECHA-FUTURA` | todos | ADVERTENCIA | criterio-propio (contexto: FechaEmision, p.19) | `FechaEmision` no es posterior al reloj local más 5 minutos. | El Anexo prohíbe fechas distintas a la de generación pero no da margen. Los 5 minutos y la severidad son del proyecto, porque el resultado depende del reloj de quien valida. |
| `IDENT-FORMATO` | todos | ERROR | anexo: emisor p.20; receptor p.23; tercero de OtrosCargos p.48; nota 4, p.69; bitácora 22/04/2026 punto 1, p.3 | Según `Tipo`: 01 física 9 dígitos sin cero inicial; 02 jurídica 10 caracteres alfanuméricos; 03 DIMEX 11 o 12 dígitos sin cero inicial; 04 NITE 10 dígitos; 05 extranjero no domiciliado y 06 no contribuyente: 1 a 20 letras o dígitos. Nunca guiones ni espacios. | Aplica a `Emisor`, `Receptor` e `IdentificacionTercero`; la del tercero solo con `TipoDocumentoOC` 04 (pp.48-49). Solo formato: si 05 o 06 están permitidos en ese nodo y tipo de comprobante es de segunda versión (§5). El XSD solo pone máximo 20. |
| `CORREO-FORMATO` | todos | ERROR | anexo: CorreoElectronico del emisor p.22 y del receptor p.24 | Cada `CorreoElectronico` cumple el patrón de dirección que el Anexo publica para esos campos. | El XSD solo limita a 160 caracteres. El patrón del Anexo es una expresión regular técnica; se implementa una equivalente con prueba propia y se cita la página. |
| `TELEFONO-FORMATO` | todos | ADVERTENCIA | anexo: NumTelefono del emisor p.22 y del receptor p.24; bitácora 22/04/2026 punto 2, p.3 | `NumTelefono` tiene entre 8 y 20 dígitos. | El Anexo admite números especiales (da el 911 como ejemplo) sin definir la lista; por eso es advertencia. El XSD ya acepta de 3 a 20 dígitos. Se cuentan los dígitos como están escritos, con ceros a la izquierda (criterio propio). |
| `CONDICION-VENTA` | todos | ERROR | anexo: CondicionVenta p.24; CondicionVentaOtros y PlazoCredito p.25; nota 5, p.70 | (a) Código 12 solo en 01. (b) Códigos 09 y 11 nunca en 01-04 (son del recibo de pago). (c) Con 99, `CondicionVentaOtros` presente. (d) Con 02 o 10, `PlazoCredito` presente. | (a) y (b) solo pueden darse en 02 y 03: los XSD de 01 y 04 ya excluyen esos códigos. El "mayor que cero" del plazo va en `VALOR-POSITIVO`. |
| `CONDICION-VENTA-13` | todos | ADVERTENCIA | anexo: bitácora 4.4.0 punto 21, p.5; nota al pie 24 de la nota 5, p.70 | Avisa cuando `CondicionVenta` = 13. | El Anexo se contradice: la bitácora habilita el 13 en la factura electrónica y la nota al pie lo limita a la factura de compra. Hasta que Hacienda aclare, aviso y no error. |
| `MONEDA-TIPO-CAMBIO` | todos | ERROR | anexo: CodigoMoneda y TipoCambio, p.50; notas 13 y 13.1, p.76 | Si `CodigoMoneda` = CRC, `TipoCambio` = 1 exacto. Si es otra moneda, `TipoCambio` > 0. | Que el tipo de cambio del USD sea el de referencia del BCCR no se puede verificar fuera de línea. |
| `CABYS-FORMATO` | todos | ERROR | anexo: CodigoCABYS p.26; CodigoCABYSSurtido p.29; nota 17, p.80 | Cada `CodigoCABYS` y `CodigoCABYSSurtido` tiene 13 dígitos. | El Anexo exige que el código exista en el catálogo del BCCR, cuyos códigos son todos numéricos; un código con letras nunca existe. La existencia en el catálogo queda fuera del MVP. |
| `MEDIO-PAGO` | todos | ERROR | anexo: MedioPago, TipoMedioPago, MedioPagoOtros y TotalMedioPago, pp.55-56; nota 6, p.71 | (a) Hay al menos un `MedioPago` salvo si `CondicionVenta` es 02, 08 o 10. (b) Con `TipoMedioPago` 99, `MedioPagoOtros` presente. (c) Con dos o más medios, cada uno trae `TotalMedioPago`. | El catálogo de códigos ya lo valida el XSD. La suma contra el total va en `RESUMEN-COMPROBANTE`. |
| `OTROS-CARGOS` | todos | ERROR | anexo: OtrosCargos, pp.47-49; nota 16, p.80 | (a) Con `TipoDocumentoOC` 99, `TipoDocumentoOTROS` presente. (b) Con `TipoDocumentoOC` 04 (cobro de un tercero), `IdentificacionTercero` y `NombreTercero` presentes. | El formato de la identificación del tercero lo revisa `IDENT-FORMATO`. El total va en `RESUMEN-OTROS-CARGOS`. |
| `REFERENCIA-DATOS` | todos | ERROR | anexo: InformacionReferencia, pp.57-58; notas 9 y 10, pp.73-74 | En cada `InformacionReferencia`: (a) `Numero`, `Codigo` y `Razon` presentes salvo `TipoDocIR` 13. (b) Con `Codigo` 99, `CodigoReferenciaOTRO` presente. (c) Con `TipoDocIR` 99, `TipoDocRefOTRO` presente. (d) Con `TipoDocIR` 01-04, 09, 11, 12, 15 o 17-20, `Numero` tiene forma de clave (50 posiciones, mismas reglas que `CLAVE-DIGITOS` y `CLAVE-PAIS`). (e) `TipoDocIR` 16 no se usa en 01-04. | Reemplaza a `REFERENCIA-CODIGO`: el catálogo de códigos ya lo valida el XSD. Solo se evalúa si hay `InformacionReferencia`. |
| `VALOR-POSITIVO` | todos | ERROR | anexo: PlazoCredito p.25; Cantidad p.27; CantidadSurtido y PrecioUnitarioSurtido p.30; PrecioUnitario p.35; MontoCargo p.49; TotalMedioPago p.56 | Si están presentes, son mayores que cero: `PlazoCredito`, `Cantidad`, `CantidadSurtido`, `PrecioUnitarioSurtido`, `MontoCargo`, `TotalMedioPago` y `PrecioUnitario`. | `PrecioUnitario` puede ser 0 en una línea con `DetalleSurtido` que incluya regalías o bonificaciones (p.35); se reconocen por `CodigoDescuentoSurtido` 01, 02 o 03 (nota 20, p.81). Los negativos solo se reportan en `PlazoCredito` y `Cantidad`: en los demás campos ya los rechaza el XSD. |

### Paso 8. Cálculos de línea y de resumen

En todas: con `DetalleSurtido`, la línea se trata como dice cada nota; las reglas de componentes de surtido (`*Surtido`) quedan para una versión posterior salvo que se diga lo contrario. Si falta un dato de una fórmula o no es un número, esa comparación se omite, igual que las sumas que dependan de él. Los criterios comunes están en §7.

| Id | Aplica | Sev. | Origen | Qué verifica | Nota de implementación |
|---|---|---|---|---|---|
| `LINEA-MONTO-TOTAL` | todos | ERROR | anexo: MontoTotal p.35; validaciones generales punto 3, p.17 | `MontoTotal` = `Cantidad` × `PrecioUnitario`. | |
| `LINEA-DESCUENTO` | todos | ERROR | anexo: Descuento, MontoDescuento, CodigoDescuento, CodigoDescuentoOTRO y NaturalezaDescuento, pp.35-36; nota 20, p.81 | (a) La suma de `MontoDescuento` de la línea ≤ `MontoTotal`. (b) Con `CodigoDescuento` 99, `CodigoDescuentoOTRO` y `NaturalezaDescuento` presentes. | (a) Se deriva de que cada monto no supera el total y de que cada descuento se calcula sobre lo que queda tras el anterior. |
| `LINEA-SUBTOTAL` | todos | ERROR | anexo: SubTotal p.36 | Sin surtido: `SubTotal` = `MontoTotal` − Σ `MontoDescuento`. Con `DetalleSurtido`: `SubTotal` = Σ `SubTotalSurtido` × `Cantidad`. | La bitácora 4.2 (p.12) permite `SubTotal` 0 en bonificaciones; con un descuento igual al total la fórmula da 0 y no hay conflicto. |
| `LINEA-BASE-IMPONIBLE` | todos | ERROR | anexo: BaseImponible p.37 | En líneas con IVA (código 01): `BaseImponible` = `SubTotal` + Σ `Monto` de los impuestos 02, 04, 05 y 12 de la misma línea. Con `IVACobradoFabrica` 01: `BaseImponible` > 0. | No se compara la fórmula cuando la base es editable: `IVACobradoFabrica` 01 o impuesto código 07. Tampoco en líneas con surtido. Con descuento 01, 02 o 03 (regalía o bonificación) también se acepta `MontoTotal` en lugar de `SubTotal`. Criterio propio: si el IVA de la línea es exento o no sujeto (tarifas 10, 01 u 11) también se acepta base 0, porque el Anexo pide la base cuando hay gravamen pero el XSD exige el elemento siempre. |
| `LINEA-TARIFA-CODIGO` | todos | ERROR | anexo: Codigo del impuesto p.37; CodigoTarifaIVA y Tarifa pp.38-39; nota 8.1 y sus notas al pie, p.72 | (a) Impuesto 01 o 07 trae `CodigoTarifaIVA` (salvo línea con surtido). (b) Con impuesto 01, `Tarifa` coincide con su código: 01→0, 02→1, 03→2, 04→4, 05→0, 06→4, 07→8, 08→13, 09→0,5, 11→0. (c) Los códigos de tarifa 05, 06 y 07 solo se usan en 02 y 03. (d) Impuesto 12 (cemento) lleva `Tarifa` 5. | Para el código 10 (exenta) el Anexo no fija porcentaje: no se compara la tarifa, y `LINEA-IMPUESTO` exige monto 0. Tarifa como porcentaje (13, no 0,13). Las líneas con surtido no se revisan. |
| `LINEA-IMPUESTO` | todos | ERROR | anexo: Monto del impuesto pp.42-44; Codigo p.37; FactorCalculoIVA p.39 | Según el código: IVA 01 → `BaseImponible` × `Tarifa` / 100; tarifa 10 → 0; descuento 01 o 03 con IVA → `MontoTotal` × `Tarifa` / 100; 07 → `BaseImponible` × `Tarifa` / 100; 08 → `FactorCalculoIVA` × `SubTotal`; 03 → `CantidadUnidadMedida` × `ImpuestoUnidad`; 04 → `Cantidad` × `Proporcion` × `ImpuestoUnidad`; 05 bebidas → `Cantidad` × `CantidadUnidadMedida` × `ImpuestoUnidad` / `VolumenUnidadConsumo`; 05 jabón → `Cantidad` × `VolumenUnidadConsumo` × `ImpuestoUnidad`; 06 → `Cantidad` × `CantidadUnidadMedida` × `ImpuestoUnidad`; 12 → `Tarifa` × `SubTotal` / 100. Con surtido: Σ montos de impuesto de los componentes × `Cantidad`. | Los códigos 02 (selectivo) y 99 no tienen fórmula en el Anexo y no se verifican. En el 05 el XML no dice si es bebida o jabón: se acepta si cuadra con cualquiera de las dos fórmulas. Con descuento 02 (IVA cobrado al cliente) el IVA se acepta sobre `BaseImponible` o sobre `MontoTotal`. En las bebidas del 05 vale también el cociente impuesto/volumen redondeado antes a 5 decimales. No se compara un impuesto que traiga `MontoExportacion`. Con surtido solo se suman los componentes de 01, 02, 04, 05 y 06. |
| `LINEA-EXONERACION` | todos | ADVERTENCIA | anexo: Exoneracion, TarifaExonerada y MontoExoneracion, pp.44-46 | `MontoExoneracion` = `TarifaExonerada` / 100 × (`BaseImponible` si existe, si no `SubTotal`), y nunca mayor que el `Monto` del impuesto. | La fórmula por línea está escrita en el Anexo (p.46). Con surtido de tarifas distintas el monto es editable: solo se verifica que no supere el monto del impuesto. Lo ambiguo es el reparto en el resumen; eso va en `RESUMEN-EXONERACION`. La fórmula se aplica a 01 y 07 sin surtido; en lo demás solo el tope. Con descuento 01, 02 o 03 vale también `MontoTotal` como base. |
| `LINEA-IMPUESTO-NETO` | todos | ERROR | anexo: ImpuestoAsumidoEmisorFabrica p.46; ImpuestoNeto p.47 | `ImpuestoNeto` = Σ `Monto` − Σ `MontoExoneracion` − `ImpuestoAsumidoEmisorFabrica` (los ausentes cuentan 0). | |
| `LINEA-TOTAL` | todos | ERROR | anexo: MontoTotalLinea p.47 | `MontoTotalLinea` = `SubTotal` + `ImpuestoNeto`. | |
| `RESUMEN-TOTALES-VENTA` | todos | ERROR | anexo: Resumen, pp.50-53 | (a) Clasifica cada línea en servicio (CAByS que empieza con 5-9) o mercancía (0-4). (b) Sin exoneración en el documento: gravados = Σ `MontoTotal` de líneas con IVA en tarifa distinta de 01, 10 y 11 (excluye `IVACobradoFabrica` 02); exentos = tarifa 10; no sujetos = tarifas 01 y 11; cada uno contra `TotalServ*` y `TotalMerc*`. (c) Siempre: `TotalGravado`, `TotalExento`, `TotalExonerado` y `TotalNoSujeto` = servicios + mercancías; `TotalVenta` = la suma de los cuatro. | Con alguna exoneración en el documento, el punto (b) para gravados y exonerados pasa a `RESUMEN-EXONERACION`; exentos y no sujetos se siguen verificando aquí. Líneas sin IVA (solo otros impuestos) no se clasifican: el Anexo no dice dónde van. Con exoneración sigue siendo ERROR que, por servicios y por mercancías, gravado + exonerado = Σ `MontoTotal` de las líneas gravadas (tolerancia por cantidad de líneas exoneradas). Una línea que no se puede clasificar (sin IVA, IVA sin código de tarifa, surtido, tarifas mezcladas, CAByS mal formado) convierte el total en un rango: desde lo conocido hasta lo conocido más esas líneas. Solo se omite una clase si no se puede leer algún `MontoTotal`. |
| `RESUMEN-EXONERACION` | todos | ADVERTENCIA | anexo, interpretación del proyecto: TotalServGravados, TotalServExonerado, TotalMercanciasGravadas y TotalMercExonerada, pp.50-52 | Con exoneración, por línea: parte exonerada = `MontoTotal` × (`MontoExoneracion` / `Monto` del IVA); parte gravada = el resto. Las sumas por servicio y mercancía se comparan con los cuatro totales. | El Anexo define el porcentaje como suma de exonerados entre suma de impuestos, sin decir si es por línea o por documento. Se toma por línea (ADR 0004) y se reporta como advertencia. La tolerancia se multiplica por la cantidad de líneas exoneradas de la clase. Se omite la clase con surtido, líneas sin clasificar o exoneración que no cabe en el impuesto. |
| `RESUMEN-DESCUENTOS` | todos | ERROR | anexo: TotalDescuentos p.53 | `TotalDescuentos` = Σ `MontoDescuento` de las líneas. | Solo descuentos de línea; los de componentes de surtido no se suman (el Anexo no lo aclara). |
| `RESUMEN-VENTA-NETA` | todos | ERROR | anexo: TotalVentaNeta p.53 | `TotalVentaNeta` = `TotalVenta` − `TotalDescuentos`. | |
| `RESUMEN-IMPUESTO` | todos | ERROR | anexo: TotalImpuesto p.54 | `TotalImpuesto` = Σ `ImpuestoNeto` de las líneas. | Equivale a la definición del Anexo (montos de líneas sin exoneración más netos de las que la tienen). |
| `RESUMEN-DESGLOSE-IMPUESTO` | todos | ERROR | anexo: TotalDesgloseImpuesto, Codigo, CodigoTarifaIVA y TotalMontoImpuesto, pp.53-54 | (a) Si alguna línea tiene impuestos, hay `TotalDesgloseImpuesto`. (b) Hay un desglose por cada par (código de impuesto, código de tarifa) usado en las líneas, y ninguno que no se use. (c) `TotalMontoImpuesto` de cada par = Σ (`Monto` − `MontoExoneracion`) de ese par; en líneas con impuesto asumido o cobrado en fábrica el aporte es 0. | Con surtido se usan los impuestos de los componentes. El XSD tiene el nodo como opcional. Precisiones a (b) y (c): un par cuyo monto es 0 en todas las líneas puede faltar. Una línea con todo su impuesto asumido aporta 0; con impuesto asumido en parte o `IVACobradoFabrica` 01 se acepta cualquier monto entre 0 y el neto. La tarifa solo separa pares en 01 y 07. Con surtido exonerado no se compara el IVA. |
| `RESUMEN-IMPUESTO-ASUMIDO` | todos | ERROR | anexo: TotalImpAsumEmisorFabrica, pp.54-55 | Si alguna línea tiene `ImpuestoAsumidoEmisorFabrica` > 0, `TotalImpAsumEmisorFabrica` = Σ de ese campo. | |
| `RESUMEN-OTROS-CARGOS` | todos | ERROR | anexo: TotalOtrosCargos p.55 | Si hay `OtrosCargos`, `TotalOtrosCargos` = Σ `MontoCargo`. | |
| `RESUMEN-COMPROBANTE` | todos | ERROR | anexo: TotalComprobante p.56 | (a) `TotalComprobante` = `TotalVentaNeta` + `TotalImpuesto` + `TotalOtrosCargos` − `TotalIVADevuelto` (los ausentes cuentan 0). (b) Con dos o más medios de pago, `TotalComprobante` = Σ `TotalMedioPago`. | `TotalIVADevuelto` se toma como viene; su propia validación es de segunda versión. |

### Paso 10. Firma

| Id | Aplica | Sev. | Origen | Qué verifica | Nota de implementación |
|---|---|---|---|---|---|
| `FIRMA-PRESENTE` | todos | **ERROR** | anexo: nodo ds:Signature p.60; Anexo 2, p.84 | Hay al menos un `ds:Signature` hijo directo de la raíz. | **Cambia respecto al blueprint**, que la tenía como ADVERTENCIA. Reemplaza al error XSD de `ds:Signature` faltante: se reporta un solo hallazgo. La opción "sin firma" la desactiva junto con esa supresión. Ver ADR 0004. |
| `FIRMA-INTEGRIDAD` | todos | ERROR | anexo: Anexo 2, pp.84-85 | Cada firma verifica (digests y valor) contra el certificado incluido; llave RSA de 2048 o 4096 bits; digest SHA-256 o SHA-512. | Se aceptan canonicalización C14N 20010315 (la que pide el Anexo, p.14) y exc-c14n. No se valida la cadena contra la CA del BCCR. |
| `FIRMA-XADES` | todos | ERROR | anexo: Anexo 2, pp.84-85; nodo ds:Signature p.60; ejemplo de firma pp.86-88 | Firma enveloped; referencia a `SignedProperties` con el `Type` de XAdES; `SigningTime`, `SigningCertificate` y `SignaturePolicyIdentifier` con el identificador y el hash de la política de `fuentes.md`. | El valor del hash de la política solo aparece en el ejemplo del Anexo, no en su texto normativo. Con varias firmas (receptor, endosos) se revisa la primera, que es la del emisor. |

#### Notas de implementación del paso 10

- **Qué va en cada regla.** Que la firma cubra el documento completo (una sola referencia `URI=""` que excluye la firma) se reporta en `FIRMA-INTEGRIDAD`, no en `FIRMA-XADES` como decía la fila: sin esa referencia los digests no prueban nada del comprobante. `FIRMA-XADES` exige además que `ds:Signature` tenga `Id` y que `QualifyingProperties/@Target` apunte a él.
- **Filtro XPath del ejemplo del Anexo.** El ejemplo de firma (pp.86-88) excluye la firma con el filtro XPath `not(ancestor-or-self::ds:Signature)` en lugar de la transformación enveloped. Se acepta **solo** esa expresión exacta, con `ds` ligado al namespace de XMLDSig y como primera transformación de la referencia `URI=""`. Ningún otro XPath, XPath Filter 2 ni XSLT. Es la única excepción a "nada de transformaciones XPath" y se mantiene porque el Anexo manda (§16.6 del blueprint) y porque las contrafirmas del receptor o de endosos tienen que excluir las demás firmas. Quitarla es borrar una rama de `VerificadorFirma.revisarTransformaciones`. Tras el filtro solo pueden venir enveloped y, al final, una canonicalización.
- **El filtro no se ejecuta con Santuario.** Su `TransformXPath` evalúa la expresión nodo por nodo con costo cuadrático: unos 48 KB tardaban 0,75 s, 167 KB 8,4 s y 800 KB minutos, y un atacante lo dispara gratis (firma su `SignedInfo` con una llave propia y pone cualquier `DigestValue`). Como solo se acepta esa expresión exacta, su resultado se calcula directamente: una copia del documento sin ningún `ds:Signature` (en cualquier lugar), canonicalizada con el algoritmo de la referencia (sin comentarios, porque `URI=""` ya los excluye) y comparada con `MessageDigest.isEqual`. Las demás referencias siguen en Santuario. Las pruebas comparan este cálculo con el de Santuario (comentarios e instrucciones fuera de la raíz, espacios junto a las firmas, varias firmas, varias transformaciones). Tiempo medido con un XML de 1 MB alterado y el filtro: unos 140 ms.
- **SHA-1 en `CertDigest`.** El ejemplo del Anexo usa SHA-1 para el digest del certificado firmante. Se acepta SHA-1 **solo** ahí; nunca en el método de firma ni en los digests de las referencias. El firmador propio usa SHA-256.
- **Antienvoltura (wrapping).** Solo cuentan las firmas hijas directas de la raíz. Un `ds:Signature` en cualquier otro lugar que no esté dentro de una firma de la raíz da `FIRMA-INTEGRIDAD`, aunque la raíz no tenga firma: el filtro del Anexo excluye todas las firmas del digest, así que ahí se podría esconder, por ejemplo, una `LineaDetalle` dentro de `DetalleServicio` sin romper la firma. Dentro de una firma de la raíz solo se admiten elementos de XMLDSig, XAdES (1.3.2 y 1.4.1), XMLDSig 1.1 y exc-c14n; un elemento de otro namespace o sin namespace (contenido del comprobante dentro de `ds:Object`, que el XSD acepta porque es `lax`) da `FIRMA-INTEGRIDAD`. Se reporta solo el primero de cada tipo. Las referencias distintas de `URI=""` tienen que apuntar a un `Id` dentro de la misma firma. Un `Id` duplicado en el documento detiene la verificación criptográfica. No se resuelven URI externas (`http:`, `file:`, xpointer), con la validación segura de Santuario activa.
- **Límites.** Hasta 5 firmas (el `maxOccurs` de `ds:Signature` en los XSD 4.4), 5 referencias por firma, 3 transformaciones por referencia, URI `#id` de hasta 128 caracteres y 10 certificados de hasta 64 KiB. Los certificados que no tienen llave RSA de 2048 o 4096 bits se descartan antes de probar el valor de la firma. `FIRMA-INTEGRIDAD` revisa todas las firmas (hasta el límite); `FIRMA-XADES` solo la primera.
- **Varias firmas enveloped.** Si una segunda firma usa la transformación enveloped y no el filtro XPath, la primera deja de verificar, porque la segunda queda dentro de lo firmado. Es el comportamiento real de XMLDSig, no un error del verificador.
- **Firmador.** Firma con C14N 20010315, RSA-SHA256 y SHA-256, sin modificar el comprobante: la firma se inserta como texto antes de la etiqueta de cierre de la raíz, y se conservan la declaración, la codificación, los comentarios y los saltos de línea. Rechaza un documento que ya tiene `ds:Signature`, uno con DOCTYPE y un tipo no soportado. Antes de devolver el XML lo vuelve a leer y verifica la firma.
- **Certificado.** `VerificacionFirma.certificado()` es el certificado de la primera firma del documento con el que verificó su valor. No identifica al emisor: no se valida su cadena y cualquiera puede firmar con un certificado propio con el nombre que quiera.
- **Registro de Santuario.** Santuario escribe bajo el logger `org.apache.xml.security` (SLF4J o `java.util.logging`): en WARNING puede registrar URIs y digests de referencias que no verifican, y en DEBUG el contenido canonicalizado, es decir el comprobante completo. La librería no toca la configuración global de registro. **Pendiente para el paso 12:** la API debe apagar `org.apache.xml.security` (nivel OFF o ERROR) y la prueba de logs sin contenido del XML debe incluir un XML firmado y alterado. Resuelto en el paso 12 ([ADR 0005](adr/0005-api-rest.md)): `org.apache.xml.security` en OFF y bloqueado por `FiltroRegistroPrivado`; `RegistroSinContenidoTest` usa un XML firmado y alterado.
- **Límites conocidos.** No se valida la cadena contra la CA del BCCR, ni la vigencia o revocación del certificado. El hash de la política es fijo (el de `fuentes.md`). Un `SignedInfo` canonicalizado con comentarios que tenga comentarios dentro no verificaría, porque el DOM de lectura descarta los comentarios. La firma solo se ha probado con las pruebas del proyecto, no contra la plataforma de Hacienda.
- **Firma de los casos.** Los XML de `casos/validos` y `casos/invalidos` están firmados con un certificado ficticio y desechable (`CN=Firmante Ficticio de Prueba (sin validez)`): su llave privada se generó en memoria y se descartó, y en el repositorio no hay ningún .p12 ni llave. La firma verifica (integridad y XAdES-EPES) y no tiene ninguna validez. Las pruebas comparan cada archivo con lo que produce el generador en todo menos el `ds:Signature` y comprueban que la firma verifica. `-Dcasos.regenerar=true` reescribe y vuelve a firmar solo los archivos cuyo contenido cambió. El generador sigue armando una firma de relleno (`FIRMA-INTEGRIDAD` la rechaza); las pruebas que usan su salida la reemplazan con `FirmaDePrueba`.

### Hallazgos del sistema (no son reglas del catálogo)

`XML-MAL-FORMADO`, `XML-DOCTYPE`, `XML-TAMANO`, `TIPO-NO-SOPORTADO`, `XSD` e `INTERNO-<ID>` los produce el flujo de `Validador`, no el motor de reglas. No tienen caso en `casos/invalidos/` por regla; tienen pruebas propias.

### Conteo

| Paso | Reglas |
|---|---|
| 6 | 8 |
| 7 | 13 |
| 8 | 18 |
| 10 | 3 |
| **Total** | **42** |

## 3. Reglas eliminadas

| Id del blueprint | Razón |
|---|---|
| `CLAVE-LARGO` | La clave ya no es solo numérica (bitácora 22/04/2026, p.3) y el largo lo valida el XSD. Lo que queda útil pasa a `CLAVE-DIGITOS`. |
| `LINEA-NUMERO` | El Anexo (p.26) solo dice que `NumeroLinea` va de 1 a 1000, y eso ya lo valida el XSD. No exige que empiece en 1 ni que sea consecutivo. |
| `RECEPTOR-REQUERIDO` | En 01 el XSD ya exige el receptor. En 02 y 03 el Anexo (p.22, condición 2 de p.16) lo exige solo si el comprobante original lo tenía, y eso no se puede saber sin el original. En 04 es opcional. |
| `REFERENCIA-REQUERIDA` | En 02 y 03 el XSD ya exige `InformacionReferencia`. Lo que el XSD no cubre son dos casos de la factura (p.57 y p.22): exoneración tipo 11 y receptor tipo 05 con condición de venta 12. El segundo pertenece a los casos especiales de identificación 05/06, que el autor dejó para la segunda versión. El primero es ambiguo: p.57 lo exige en la factura, pero la nota al pie 44 (p.75) dice que el tipo 11 se usa solo en notas de crédito y débito. Una regla con un único caso de lectura dudosa daría falsos positivos, así que ambos casos pasan juntos a la segunda versión (§5). |
| `REFERENCIA-CODIGO` | El catálogo de códigos ya lo valida el XSD. Lo que el XSD no cubre pasa a `REFERENCIA-DATOS`. |

## 4. Reglas nuevas respecto al blueprint

| Id | Paso | Sev. | Origen | Por qué entra |
|---|---|---|---|---|
| `CLAVE-DIGITOS` | 6 | ERROR | anexo | Sustituye a `CLAVE-LARGO` (ver §3). |
| `CORREO-FORMATO` | 7 | ERROR | anexo | El Anexo rechaza correos fuera de su patrón y el XSD no lo revisa. |
| `TELEFONO-FORMATO` | 7 | ADVERTENCIA | anexo | Mínimo de 8 dígitos que el XSD no aplica. |
| `CONDICION-VENTA` | 7 | ERROR | anexo | Códigos que no corresponden a 02/03 y campos obligatorios según el código. |
| `CONDICION-VENTA-13` | 7 | ADVERTENCIA | anexo | Contradicción del Anexo sobre el código 13 (decisión del autor). |
| `OTROS-CARGOS` | 7 | ERROR | anexo | Campos obligatorios según el tipo de cargo. |
| `REFERENCIA-DATOS` | 7 | ERROR | anexo | Sustituye a `REFERENCIA-CODIGO` (ver §3). |
| `VALOR-POSITIVO` | 7 | ERROR | anexo | Campos que deben ser mayores que cero y que el XSD admite en cero o negativos. |
| `LINEA-DESCUENTO` | 8 | ERROR | anexo | Tope del descuento y campos obligatorios con el código 99. |
| `LINEA-BASE-IMPONIBLE` | 8 | ERROR | anexo | Fórmula de la base imponible. |
| `LINEA-TARIFA-CODIGO` | 8 | ERROR | anexo | Correspondencia entre código de tarifa y porcentaje. |
| `LINEA-EXONERACION` | 8 | ADVERTENCIA | anexo | Fórmula del monto exonerado por línea. |
| `LINEA-IMPUESTO-NETO` | 8 | ERROR | anexo | Fórmula del impuesto neto. |
| `RESUMEN-EXONERACION` | 8 | ADVERTENCIA | anexo | Reparto gravado/exonerado del resumen (interpretación del autor, por eso ADVERTENCIA); se separó de `RESUMEN-TOTALES-VENTA` para poder darle otra severidad. |
| `RESUMEN-VENTA-NETA` | 8 | ERROR | anexo | Fórmula de la venta neta. |
| `RESUMEN-DESGLOSE-IMPUESTO` | 8 | ERROR | anexo | Desglose de impuestos por código y tarifa. |
| `RESUMEN-IMPUESTO-ASUMIDO` | 8 | ERROR | anexo | Suma de impuestos asumidos o cobrados en fábrica. |
| `RESUMEN-OTROS-CARGOS` | 8 | ERROR | anexo | Suma de otros cargos. |

Además se **corrigieron** sin cambiar de id: `CLAVE-EMISOR` (caracteres, no dígitos), `IDENT-FORMATO` (jurídica alfanumérica, cero inicial prohibido en física y DIMEX, tipos 05 y 06), `MONEDA-TIPO-CAMBIO` (CRC exactamente 1), `CONSEC-FORMATO` (solo lo que el XSD no cubre, advertencia), `MEDIO-PAGO` (presencia y campos condicionales en vez del catálogo), `LINEA-IMPUESTO` (fórmula por código), `RESUMEN-TOTALES-VENTA` (fórmulas exactas), `RESUMEN-COMPROBANTE` (fórmula exacta), `FIRMA-PRESENTE` (ERROR), `FIRMA-INTEGRIDAD` (algoritmos permitidos).

## 5. Segunda versión

Quedan fuera de `4.4-2026-04` y se evaluarán para un conjunto posterior:

1. **IVA devuelto** (`TotalIVADevuelto`, p.55 y su nota al pie 16). La fórmula depende del monto pagado con tarjeta y de qué líneas son servicios de salud al 4 %; identificar servicios de salud exige el catálogo CAByS.
2. **CAByS obligatorio en notas de crédito y débito** (p.26). Depende de si el comprobante original tenía CAByS y de su fecha, datos que no están en la nota.
3. **Casos especiales de identificación 05 y 06** (pp.19-24, nota 4 y sus notas al pie 17 y 18, p.69): emisor 05 o 06 fuera de la factura de compra; receptor 05 en factura sin condición de venta 12 o sin `InformacionReferencia`; `OtrasSenasExtranjero` solo con tipo 05; receptor 06. El **formato** de los números 05 y 06 sí está en `IDENT-FORMATO`.
4. **Referencia obligatoria en la factura** con exoneración tipo 11 o con receptor 05 y condición 12 (p.57, p.22), por las razones de §3.

Otras exigencias del Anexo que este conjunto no cubre, anotadas durante el contraste (propuesta; el autor no ha decidido si entran en la segunda versión):

- Fórmulas propias de los componentes de surtido (`MontoTotalSurtido`, `SubTotalSurtido`, `BaseImponibleSurtido`, `MontoImpuestoSurtido`, pp.30-35). Las reglas de línea usan los componentes solo donde se indica.
- Formato de `ProveedorSistemas` (p.18): debe seguir el formato de una identificación, pero el XML no dice de qué tipo.
- Campos obligatorios por impuesto específico (`DatosImpuestoEspecifico`, `FactorCalculoIVA`, pp.39-41). Si faltan, `LINEA-IMPUESTO` no puede calcular y se omite.

## 6. Discrepancias entre Anexo, XSD y `fuentes.md`

| Tema | Anexo | XSD | Efecto en el proyecto |
|---|---|---|---|
| **Código de referencia 02** | Nota 9 (p.73) lo describe como corrección de monto. La lista de usos de la referencia (p.57, inciso c) también habla de notas que corrigen montos. | La documentación del código 02 en `CodigoReferenciaType` de los cuatro XSD lo describe como corrección de texto del documento de referencia. El 14, en cambio, coincide en ambos (corrección de monto por error material). | **Se contradicen.** Ninguna regla depende del significado del 02. La nota de débito de ejemplo del generador usa el código **04** (referencia a otro documento), que significa lo mismo en ambas fuentes; así el ejemplo no toma partido. |
| Código de referencia 12 | Nota 9 (p.73): nota de crédito financiera por exoneración posterior. | Crédito por exoneración posterior. | Diferencia de redacción, sin efecto en reglas. |
| Clave | Admite letras en la identificación (p.3, p.18). | `[a-zA-Z0-9]{50}` en los XSD vigentes. El CDN publica XSD viejos con `\d{50}` (ver `fuentes.md`). | Se usan los XSD de `www.hacienda.go.cr`. `CLAVE-DIGITOS` limita las letras a las posiciones 10-21. |
| Firma ausente | `ds:Signature` obligatorio (p.60). | `minOccurs=1` en los cuatro. | El blueprint la tenía como advertencia; ahora es ERROR (ADR 0004). |
| Condición de venta 13 | Bitácora p.5 la habilita en factura; nota al pie 24 (p.70) la limita a factura de compra. | Los XSD de 01 a 04 la aceptan. | `CONDICION-VENTA-13` como ADVERTENCIA. |
| Condición de venta 09, 11 y 12 | 09 y 11 solo en recibo de pago; 12 solo en factura (p.24). | Los XSD de 02 y 03 aceptan 09, 11 y 12. | `CONDICION-VENTA` los rechaza en 02 y 03. |
| `TipoDocIR` 16 | Solo en factura de compra (p.57, nota al pie 38 de p.74). | Los cuatro XSD lo aceptan. | `REFERENCIA-DATOS` lo rechaza. |
| Tipo de exoneración 11 | p.57 exige referencia en la factura con tipo 11; nota al pie 44 (p.75) lo limita a notas. | Los XSD de 01 a 04 lo aceptan. | Ambiguo; sin regla en este conjunto (§5). |
| Política de firma | El texto (p.85) da la URL; el hash solo aparece en el ejemplo (pp.86-88). | — | `fuentes.md` verificó que el hash del ejemplo coincide con el PDF del CDN. |
| Esquema de firma importado | — | Los XSD importan `../../xmldsig-core-schema.xsd`, que no existe en los servidores de Hacienda. | Se usa el del W3C (`fuentes.md`). |

## 7. Tolerancia e interpretación de la exoneración

**Tolerancia (criterio propio).**
- Valor por defecto: `TOLERANCIA = 0,01`, configurable desde la librería, la CLI (`--tolerancia`) y, si se expone, la API.
- Contexto en el Anexo: los montos llevan hasta 5 decimales y se redondea con mitad hacia arriba (p.14); desde la versión 4.2 Hacienda acepta márgenes para sistemas que trabajan con 2 decimales, sin dar una cifra (bitácora 4.2, p.12).
- Por qué 0,01: cubre un redondeo a 2 decimales (error máximo 0,005) más un segundo redondeo en el mismo cálculo.
- Cómo se aplica: `|declarado − esperado| ≤ TOLERANCIA`. Los totales se comparan contra los campos de línea declarados, no recalculados, para que el error no crezca con la cantidad de líneas.
- Las comparaciones exactas que no son montos (tipo de cambio 1 en CRC, códigos, tarifas de la nota 8.1) no usan tolerancia.

**Exoneración (interpretación).**
- El monto exonerado de cada línea tiene fórmula explícita (p.46): se verifica como ADVERTENCIA (decisión del autor: toda la exoneración se trata como interpretación) en `LINEA-EXONERACION`.
- El reparto entre gravado y exonerado del resumen usa un "porcentaje de exoneración" (suma de exonerados entre suma de impuestos, pp.50-52) sin decir si se calcula por línea o para todo el documento. El proyecto lo calcula **por línea** y lo reporta en `RESUMEN-EXONERACION` como ADVERTENCIA, con la fórmula documentada como interpretación (ADR 0004). Si Hacienda aclara que es por documento, se cambia en un conjunto nuevo.
- Lo que no depende de esa duda se sigue exigiendo como ERROR en `RESUMEN-TOTALES-VENTA`: gravado más exonerado suman las líneas gravadas, se calcule el porcentaje por línea o por documento.
- Tanto en el reparto como en esa suma, la tolerancia se multiplica por la cantidad de líneas exoneradas de la clase: quien redondea a 2 decimales línea por línea acumula una diferencia en cada una. El costo es que en documentos con muchas líneas exoneradas se dejan pasar diferencias pequeñas.

**Criterios comunes de las reglas de cálculo (criterio propio).** Se elige siempre la opción que no rechace un comprobante legítimo.
- Un monto cuadra con el valor esperado exacto o con ese valor redondeado a 5 decimales.
- Un total condicional ausente en el resumen cuenta 0, y se reporta si las líneas piden otro valor.
- Cuando no se sabe cuánto aporta una línea a un total, se acepta un rango en vez de un valor.
- Principales omisiones: líneas con surtido en base imponible y código de tarifa; la base editable (impuesto 07, fábrica 01); los impuestos 02 y 99, que no tienen fórmula; el impuesto con `MontoExportacion`; y las sumas en las que algún sumando falta o es ilegible.
