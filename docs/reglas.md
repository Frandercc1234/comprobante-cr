# Catálogo de reglas

Archivo generado desde el código por `CoberturaReglasTest`. No lo edite a mano.
Conjunto `4.4-2026-04`: 42 reglas. Las fórmulas y las decisiones de interpretación están en [catalogo-reglas.md](catalogo-reglas.md).

| Regla | Severidad | Qué verifica |
|---|---|---|
| [CABYS-FORMATO](#cabys-formato) | ERROR | Los códigos CAByS tienen 13 dígitos |
| [CLAVE-CONSECUTIVO](#clave-consecutivo) | ERROR | La clave contiene el mismo consecutivo del comprobante |
| [CLAVE-DIGITOS](#clave-digitos) | ERROR | Solo la identificación dentro de la clave admite letras |
| [CLAVE-EMISOR](#clave-emisor) | ERROR | La clave lleva la identificación del emisor |
| [CLAVE-FECHA](#clave-fecha) | ERROR | La fecha de la clave coincide con la fecha de emisión |
| [CLAVE-PAIS](#clave-pais) | ERROR | La clave empieza con el código de Costa Rica |
| [CLAVE-SITUACION](#clave-situacion) | ERROR | La situación del comprobante en la clave es válida |
| [CONDICION-VENTA](#condicion-venta) | ERROR | La condición de venta corresponde al comprobante y trae sus datos |
| [CONDICION-VENTA-13](#condicion-venta-13) | ADVERTENCIA | Aviso por la condición de venta 13 |
| [CONSEC-FORMATO](#consec-formato) | ADVERTENCIA | El consecutivo no tiene partes en cero |
| [CONSEC-TIPO](#consec-tipo) | ERROR | El consecutivo indica el tipo de comprobante correcto |
| [CORREO-FORMATO](#correo-formato) | ERROR | Los correos electrónicos tienen forma de dirección |
| [FECHA-FORMATO](#fecha-formato) | ERROR | La fecha de emisión tiene el formato completo |
| [FECHA-FUTURA](#fecha-futura) | ADVERTENCIA | La fecha de emisión no está en el futuro |
| [FIRMA-INTEGRIDAD](#firma-integridad) | ERROR | La firma verifica y usa algoritmos permitidos |
| [FIRMA-PRESENTE](#firma-presente) | ERROR | El comprobante está firmado |
| [FIRMA-XADES](#firma-xades) | ERROR | La firma del emisor es XAdES-EPES con la política de Hacienda |
| [IDENT-FORMATO](#ident-formato) | ERROR | El número de identificación tiene el formato de su tipo |
| [LINEA-BASE-IMPONIBLE](#linea-base-imponible) | ERROR | La base imponible del IVA es correcta |
| [LINEA-DESCUENTO](#linea-descuento) | ERROR | Los descuentos de la línea son válidos |
| [LINEA-EXONERACION](#linea-exoneracion) | ADVERTENCIA | El monto exonerado corresponde a la tarifa exonerada |
| [LINEA-IMPUESTO](#linea-impuesto) | ERROR | El monto de cada impuesto sigue su fórmula |
| [LINEA-IMPUESTO-NETO](#linea-impuesto-neto) | ERROR | El impuesto neto de la línea es correcto |
| [LINEA-MONTO-TOTAL](#linea-monto-total) | ERROR | El monto total de la línea es cantidad por precio |
| [LINEA-SUBTOTAL](#linea-subtotal) | ERROR | El subtotal de la línea descuenta los descuentos |
| [LINEA-TARIFA-CODIGO](#linea-tarifa-codigo) | ERROR | El código de tarifa del IVA coincide con el porcentaje |
| [LINEA-TOTAL](#linea-total) | ERROR | El total de la línea suma subtotal e impuesto neto |
| [MEDIO-PAGO](#medio-pago) | ERROR | El medio de pago está completo |
| [MONEDA-TIPO-CAMBIO](#moneda-tipo-cambio) | ERROR | El tipo de cambio corresponde a la moneda |
| [OTROS-CARGOS](#otros-cargos) | ERROR | Cada cargo trae los datos que exige su tipo |
| [REFERENCIA-DATOS](#referencia-datos) | ERROR | La información de referencia está completa |
| [RESUMEN-COMPROBANTE](#resumen-comprobante) | ERROR | El total del comprobante cuadra |
| [RESUMEN-DESCUENTOS](#resumen-descuentos) | ERROR | El total de descuentos suma los de las líneas |
| [RESUMEN-DESGLOSE-IMPUESTO](#resumen-desglose-impuesto) | ERROR | El desglose de impuestos está completo y cuadra |
| [RESUMEN-EXONERACION](#resumen-exoneracion) | ADVERTENCIA | El resumen reparte bien lo gravado y lo exonerado |
| [RESUMEN-IMPUESTO](#resumen-impuesto) | ERROR | El total de impuesto suma el impuesto neto de las líneas |
| [RESUMEN-IMPUESTO-ASUMIDO](#resumen-impuesto-asumido) | ERROR | El total de impuesto asumido suma el de las líneas |
| [RESUMEN-OTROS-CARGOS](#resumen-otros-cargos) | ERROR | El total de otros cargos suma los cargos |
| [RESUMEN-TOTALES-VENTA](#resumen-totales-venta) | ERROR | Los totales de venta cuadran con las líneas |
| [RESUMEN-VENTA-NETA](#resumen-venta-neta) | ERROR | La venta neta resta los descuentos |
| [TELEFONO-FORMATO](#telefono-formato) | ADVERTENCIA | El número de teléfono tiene de 8 a 20 dígitos |
| [VALOR-POSITIVO](#valor-positivo) | ERROR | Las cantidades y los precios son mayores que cero |

## CABYS-FORMATO

**Los códigos CAByS tienen 13 dígitos**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, CodigoCABYS (p. 26), CodigoCABYSSurtido (p. 29); nota 17 (p. 80)

CodigoCABYS y CodigoCABYSSurtido llevan 13 dígitos. No se comprueba que el código exista en el catálogo.

Cómo corregir: Copie el código de 13 dígitos tal como aparece en el catálogo CAByS.

## CLAVE-CONSECUTIVO

**La clave contiene el mismo consecutivo del comprobante**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, nota 3, inciso f) (p. 67)

Las posiciones 22 a 41 de la clave repiten completo el NumeroConsecutivo.

Cómo corregir: Arme la clave y NumeroConsecutivo con el mismo consecutivo de 20 dígitos.

## CLAVE-DIGITOS

**Solo la identificación dentro de la clave admite letras**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, campo Clave (p. 18) y nota 3 (pp. 65-68); bitácora del 22/04/2026, punto 1 (p. 3)

Todas las posiciones de la clave deben ser números, salvo las de la 10 a la 21, que guardan la identificación del emisor y pueden tener letras.

Cómo corregir: Genere la clave con solo números en las posiciones 1 a 9 y 22 a 50.

## CLAVE-EMISOR

**La clave lleva la identificación del emisor**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, nota 3, inciso e) (p. 67); nota 4.1 (p. 69)

Las posiciones 10 a 21 de la clave guardan el número de identificación del emisor, completado con ceros a la izquierda hasta 12 caracteres.

Cómo corregir: Genere la clave con el número de Emisor/Identificacion/Numero, rellenado con ceros a la izquierda hasta 12 caracteres.

## CLAVE-FECHA

**La fecha de la clave coincide con la fecha de emisión**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, nota 3, incisos b) a d) (p. 67); campo FechaEmision (p. 19)

Las posiciones 4 a 9 de la clave guardan el día, el mes y los dos últimos dígitos del año de FechaEmision, tomados en la hora local que ahí se escribe.

Cómo corregir: Genere la clave con la misma fecha de FechaEmision (posiciones 4 a 9 de la clave: día, mes y año).

## CLAVE-PAIS

**La clave empieza con el código de Costa Rica**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, nota 3, inciso a) (p. 67)

Las tres primeras posiciones de la clave son el código de país, que para Costa Rica es 506.

Cómo corregir: Escriba 506 en las posiciones 1 a 3 de la clave.

## CLAVE-SITUACION

**La situación del comprobante en la clave es válida**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, nota 3, inciso g) (pp. 67-68)

La posición 42 de la clave indica la situación en que se emitió el comprobante: 1 normal, 2 contingencia o 3 sin internet.

Cómo corregir: Use 1 para un comprobante normal, 2 si es de contingencia o 3 si se emitió sin internet.

## CONDICION-VENTA

**La condición de venta corresponde al comprobante y trae sus datos**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, CondicionVenta (p. 24), CondicionVentaOtros y PlazoCredito (p. 25); nota 5 (p. 70)

Las notas no usan los códigos 09, 11 ni 12. El código 99 exige CondicionVentaOtros, y los códigos 02 y 10 exigen PlazoCredito.

Cómo corregir: Agregue el elemento que falta o cambie la condición de venta.

## CONDICION-VENTA-13

**Aviso por la condición de venta 13**

- Severidad: ADVERTENCIA
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, bitácora 4.4.0, punto 21 (p. 5); nota 5, nota al pie 24 (p. 70)

El código 13 (bienes usados de un no contribuyente) aparece en el Anexo habilitado en un lugar y restringido en otro.

Cómo corregir: Confirme que ese código se admite en su tipo de comprobante; el Anexo también lo reserva para la factura de compra.

## CONSEC-FORMATO

**El consecutivo no tiene partes en cero**

- Severidad: ADVERTENCIA
- Aplica a: 01, 02, 03, 04
- Origen: criterio propio
- Referencia: Criterio propio de comprobante-cr: el Anexo describe cómo se numera (nota 3, incisos a, b y d, p. 66) pero no dice que los valores en cero se rechacen.

El local, la terminal y el número del consecutivo se numeran normalmente desde uno. Un valor en cero suele indicar un dato sin asignar.

Cómo corregir: Revise la numeración de su sistema y asigne el local, la terminal y el número desde uno.

## CONSEC-TIPO

**El consecutivo indica el tipo de comprobante correcto**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, nota 3, inciso c) (p. 66)

Las posiciones 9 y 10 del consecutivo son el código del tipo de comprobante: 01 factura, 02 nota de débito, 03 nota de crédito y 04 tiquete.

Cómo corregir: Use en las posiciones 9 y 10 del consecutivo el código que corresponde a este comprobante y genere la clave con ese consecutivo.

## CORREO-FORMATO

**Los correos electrónicos tienen forma de dirección**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, campo CorreoElectronico del emisor (p. 22) y del receptor (p. 24)

Cada CorreoElectronico del emisor y del receptor debe ser una sola dirección con nombre, arroba y un dominio con punto.

Cómo corregir: Escriba una dirección completa, como nombre@example.com. Para varios correos del emisor, use un elemento CorreoElectronico por cada uno.

## FECHA-FORMATO

**La fecha de emisión tiene el formato completo**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, campo FechaEmision (p. 19)

FechaEmision lleva año de cuatro cifras, hora de 00 a 23 y zona horaria (Z o un desfase como -06:00).

Cómo corregir: Escriba la fecha como AAAA-MM-DDThh:mm:ss-06:00, con la zona horaria de su sistema.

## FECHA-FUTURA

**La fecha de emisión no está en el futuro**

- Severidad: ADVERTENCIA
- Aplica a: 01, 02, 03, 04
- Origen: criterio propio
- Referencia: Criterio propio de comprobante-cr: el Anexo no admite fechas posteriores a la generación (campo FechaEmision, p. 19) pero no da margen; los 5 minutos son del proyecto.

FechaEmision no debe ser posterior a la hora actual del equipo que valida, con un margen de 5 minutos.

Cómo corregir: Genere el comprobante con la fecha y hora reales de emisión. Revise también el reloj y la zona horaria del equipo.

## FIRMA-INTEGRIDAD

**La firma verifica y usa algoritmos permitidos**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, Anexo 2 (pp. 84-85)

Cada firma se verifica contra el certificado que trae: el valor de la firma y el digest de cada referencia. Se aceptan llaves RSA de 2048 o 4096 bits, firma RSA con SHA-256 o SHA-512, digest SHA-256 o SHA-512 y canonicalización C14N o exc-c14n. Una referencia con URI vacía debe cubrir todo el comprobante y las demás solo pueden apuntar dentro de la misma firma. No se valida la cadena del certificado contra la CA del BCCR.

Cómo corregir: Vuelva a firmar el XML original con un firmador XAdES-EPES y no modifique el archivo después de firmarlo.

## FIRMA-PRESENTE

**El comprobante está firmado**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, nodo ds:Signature (p. 60) y Anexo 2 (p. 84)

El comprobante lleva un ds:Signature como hijo directo del elemento raíz. Este hallazgo reemplaza al error del esquema por la firma faltante. Con la opción "sin firma" (para revisar un borrador antes de firmarlo) no se reporta.

Cómo corregir: Firme el XML con XAdES-EPES (por ejemplo con fe firmar). Si solo quiere revisar un borrador, valide con la opción "sin firma".

## FIRMA-XADES

**La firma del emisor es XAdES-EPES con la política de Hacienda**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, Anexo 2 (pp. 84-85) y ejemplo de firma (pp. 86-88)

La primera firma, que es la del emisor, lleva Id y un ds:Object con xades:QualifyingProperties dirigido a ella, una referencia a xades:SignedProperties con el tipo de XAdES, la fecha de la firma, el certificado firmante y la política de firma de Hacienda con su identificador y su hash.

Cómo corregir: Firme con un firmador XAdES-EPES configurado con la política de Hacienda.

## IDENT-FORMATO

**El número de identificación tiene el formato de su tipo**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, identificación del emisor (p. 20), del receptor (p. 23) y del tercero de OtrosCargos (p. 48); nota 4 (p. 69); bitácora del 22/04/2026, punto 1 (p. 3)

Cada número de identificación (emisor, receptor y tercero de otros cargos) debe tener el largo y los caracteres que corresponden a su tipo, sin guiones ni espacios.

Cómo corregir: Escriba el número completo, sin guiones ni espacios, y revise que Tipo corresponda a ese número.

## LINEA-BASE-IMPONIBLE

**La base imponible del IVA es correcta**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, BaseImponible (p. 37)

En una línea con IVA, BaseImponible es SubTotal más los impuestos 02, 04, 05 y 12 de la línea. Puede editarse con IVA cobrado en fábrica 01 o con el impuesto 07. En líneas exentas o no sujetas también se acepta cero.

Cómo corregir: Escriba en BaseImponible el SubTotal más los montos de los impuestos 02, 04, 05 y 12.

## LINEA-DESCUENTO

**Los descuentos de la línea son válidos**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, Descuento, MontoDescuento, CodigoDescuento, CodigoDescuentoOTRO y NaturalezaDescuento (pp. 35-36); nota 20 (p. 81)

La suma de los descuentos de una línea no supera su MontoTotal. El código de descuento 99 exige CodigoDescuentoOTRO y NaturalezaDescuento.

Cómo corregir: Reduzca los montos de descuento para que juntos no pasen de MontoTotal.

## LINEA-EXONERACION

**El monto exonerado corresponde a la tarifa exonerada**

- Severidad: ADVERTENCIA
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, Exoneracion, TarifaExonerada y MontoExoneracion (pp. 44-46)

MontoExoneracion es la tarifa exonerada aplicada a la base imponible y nunca es mayor que el monto del impuesto.

Cómo corregir: Multiplique TarifaExonerada por la base imponible y divida entre 100.

## LINEA-IMPUESTO

**El monto de cada impuesto sigue su fórmula**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, Codigo del impuesto (p. 37), FactorCalculoIVA (p. 39), Monto del impuesto (pp. 42-44)

El Monto de cada impuesto se calcula según su código: por tarifa sobre la base, por factor o por unidades. Los impuestos 02 y 99 no se comprueban.

Cómo corregir: Calcule el monto con la fórmula del código de impuesto y los datos de la línea.

## LINEA-IMPUESTO-NETO

**El impuesto neto de la línea es correcto**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, ImpuestoAsumidoEmisorFabrica (p. 46), ImpuestoNeto (p. 47)

ImpuestoNeto es la suma de los montos de impuesto menos lo exonerado y menos lo asumido por el emisor o cobrado en fábrica.

Cómo corregir: Reste de la suma de impuestos los MontoExoneracion y ImpuestoAsumidoEmisorFabrica.

## LINEA-MONTO-TOTAL

**El monto total de la línea es cantidad por precio**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, MontoTotal (p. 35); validaciones generales, punto 3 (p. 17)

MontoTotal de cada línea de detalle es Cantidad multiplicada por PrecioUnitario.

Cómo corregir: Escriba en MontoTotal el resultado de Cantidad por PrecioUnitario, con hasta 5 decimales.

## LINEA-SUBTOTAL

**El subtotal de la línea descuenta los descuentos**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, SubTotal (p. 36)

SubTotal es MontoTotal menos los descuentos de la línea. En una línea con surtido es la suma de los SubTotalSurtido por la cantidad de la línea.

Cómo corregir: Reste de MontoTotal la suma de los MontoDescuento de la línea.

## LINEA-TARIFA-CODIGO

**El código de tarifa del IVA coincide con el porcentaje**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, Codigo del impuesto (p. 37), CodigoTarifaIVA y Tarifa (pp. 38-39); nota 8.1 y sus notas al pie (p. 72)

Los impuestos 01 y 07 llevan CodigoTarifaIVA. En el 01, Tarifa es el porcentaje de ese código. Los códigos 05, 06 y 07 son solo de notas, y el impuesto al cemento lleva tarifa 5.

Cómo corregir: Use el porcentaje que corresponde al código de tarifa, o cambie el código.

## LINEA-TOTAL

**El total de la línea suma subtotal e impuesto neto**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, MontoTotalLinea (p. 47)

MontoTotalLinea es SubTotal más ImpuestoNeto.

Cómo corregir: Escriba en MontoTotalLinea la suma de SubTotal e ImpuestoNeto.

## MEDIO-PAGO

**El medio de pago está completo**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, MedioPago, TipoMedioPago, MedioPagoOtros y TotalMedioPago (pp. 55-56); nota 6 (p. 71)

Salvo en las ventas a crédito (condiciones 02, 08 y 10) hay al menos un MedioPago. El tipo 99 exige MedioPagoOtros y, con varios medios, cada uno lleva TotalMedioPago.

Cómo corregir: Agregue en ResumenFactura al menos un MedioPago.

## MONEDA-TIPO-CAMBIO

**El tipo de cambio corresponde a la moneda**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, CodigoMoneda y TipoCambio (p. 50); notas 13 y 13.1 (p. 76)

En colones (CRC) el tipo de cambio es exactamente 1. En otra moneda es mayor que cero.

Cómo corregir: Indique en TipoCambio el valor de esa moneda en colones.

## OTROS-CARGOS

**Cada cargo trae los datos que exige su tipo**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, nodo OtrosCargos (pp. 47-49); nota 16 (p. 80)

El tipo de cargo 99 exige TipoDocumentoOTROS, y el 04 (cobro de un tercero) exige IdentificacionTercero y NombreTercero.

Cómo corregir: Agregue el elemento que falta dentro de OtrosCargos o cambie el tipo de cargo.

## REFERENCIA-DATOS

**La información de referencia está completa**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, InformacionReferencia (pp. 57-58); notas 9 y 10 (pp. 73-74)

Cada referencia trae Numero, Codigo y Razon (salvo TipoDocIR 13), los detalles que exige el código 99 y, cuando se refiere a un comprobante, una clave de 50 posiciones. El tipo 16 es solo de la factura de compra.

Cómo corregir: Agregue el elemento que falta dentro de InformacionReferencia.

## RESUMEN-COMPROBANTE

**El total del comprobante cuadra**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, TotalComprobante (p. 56)

TotalComprobante es la venta neta más el impuesto y los otros cargos, menos el IVA devuelto. Con dos o más medios de pago, coincide con la suma de TotalMedioPago.

Cómo corregir: Recalcule TotalComprobante con TotalVentaNeta, TotalImpuesto, TotalOtrosCargos y TotalIVADevuelto.

## RESUMEN-DESCUENTOS

**El total de descuentos suma los de las líneas**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, TotalDescuentos (p. 53)

TotalDescuentos es la suma de todos los MontoDescuento de las líneas de detalle.

Cómo corregir: Sume los MontoDescuento de todas las líneas.

## RESUMEN-DESGLOSE-IMPUESTO

**El desglose de impuestos está completo y cuadra**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, TotalDesgloseImpuesto, Codigo, CodigoTarifaIVA y TotalMontoImpuesto (pp. 53-54)

Hay un TotalDesgloseImpuesto por cada código de impuesto (y tarifa, en el IVA) usado en las líneas, con el impuesto menos lo exonerado. Lo asumido por el emisor va en cero.

Cómo corregir: Sume por código y tarifa el monto de cada impuesto menos su exoneración.

## RESUMEN-EXONERACION

**El resumen reparte bien lo gravado y lo exonerado**

- Severidad: ADVERTENCIA
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, TotalServGravados, TotalServExonerado, TotalMercanciasGravadas y TotalMercExonerada (pp. 50-52); interpretación del proyecto (ADR 0004)

Con exoneraciones, de cada línea gravada una parte del MontoTotal es exonerada en la proporción del impuesto exonerado. El Anexo no aclara si la proporción es por línea o por documento, por eso es un aviso.

Cómo corregir: Reparta cada línea según MontoExoneracion entre Monto del IVA y sume por servicios y mercancías.

## RESUMEN-IMPUESTO

**El total de impuesto suma el impuesto neto de las líneas**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, TotalImpuesto (p. 54)

TotalImpuesto es la suma de ImpuestoNeto de todas las líneas.

Cómo corregir: Sume el ImpuestoNeto de todas las líneas.

## RESUMEN-IMPUESTO-ASUMIDO

**El total de impuesto asumido suma el de las líneas**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, TotalImpAsumEmisorFabrica (pp. 54-55)

Si alguna línea tiene ImpuestoAsumidoEmisorFabrica, TotalImpAsumEmisorFabrica es la suma de ese campo.

Cómo corregir: Sume ImpuestoAsumidoEmisorFabrica de todas las líneas.

## RESUMEN-OTROS-CARGOS

**El total de otros cargos suma los cargos**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, TotalOtrosCargos (p. 55)

Si hay OtrosCargos, TotalOtrosCargos es la suma de sus MontoCargo.

Cómo corregir: Sume el MontoCargo de cada OtrosCargos.

## RESUMEN-TOTALES-VENTA

**Los totales de venta cuadran con las líneas**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, Resumen del comprobante (pp. 50-53)

Los totales gravados, exentos y no sujetos de servicios y mercancías suman el MontoTotal de sus líneas, los totales generales suman esos dos y TotalVenta suma los cuatro generales. Con exoneraciones, gravado más exonerado suman las líneas gravadas.

Cómo corregir: Recalcule el total con las líneas o con los totales que lo componen. Los servicios son los códigos CAByS que empiezan de 5 a 9.

## RESUMEN-VENTA-NETA

**La venta neta resta los descuentos**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, TotalVentaNeta (p. 53)

TotalVentaNeta es TotalVenta menos TotalDescuentos.

Cómo corregir: Reste TotalDescuentos de TotalVenta.

## TELEFONO-FORMATO

**El número de teléfono tiene de 8 a 20 dígitos**

- Severidad: ADVERTENCIA
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, campo NumTelefono del emisor (p. 22) y del receptor (p. 24); bitácora del 22/04/2026, punto 2 (p. 3)

NumTelefono lleva normalmente de 8 a 20 dígitos. Existen números especiales cortos, por eso es un aviso.

Cómo corregir: Escriba el número completo. Si es un número especial, puede dejarlo así.

## VALOR-POSITIVO

**Las cantidades y los precios son mayores que cero**

- Severidad: ERROR
- Aplica a: 01, 02, 03, 04
- Origen: Anexo
- Referencia: Anexos y Estructuras 4.4, PlazoCredito (p. 25), Cantidad (p. 27), CantidadSurtido y PrecioUnitarioSurtido (p. 30), PrecioUnitario (p. 35), MontoCargo (p. 49), TotalMedioPago (p. 56)

El plazo de crédito, las cantidades, los precios unitarios, los cargos y los montos por medio de pago deben ser mayores que cero. El precio unitario puede ser cero en un surtido con regalías o bonificaciones.

Cómo corregir: Indique un valor mayor que cero o elimine el elemento si no aplica.
