# comprobante-cr — Blueprint

Validador y firmador open source de comprobantes electrónicos de Costa Rica, versión 4.4. Librería Java, CLI, API y sitio web.

Herramienta no oficial. No está afiliada al Ministerio de Hacienda y no reemplaza su validación.

---

## 1. Resumen

**Qué es.** Un conjunto de herramientas que revisa un XML de comprobante electrónico 4.4 antes de enviarlo a Hacienda. Valida la estructura contra el XSD oficial, aplica las reglas de negocio de los Anexos y Estructuras y explica cada error en español: qué está mal, dónde y cómo corregirlo. También firma el XML con XAdES-EPES en local.

**Para quién.**
- Desarrolladores que integran facturación electrónica en sistemas propios. Usan la librería Java o la CLI en su CI.
- Contadores y personas técnicas que reciben un rechazo de Hacienda y no entienden por qué. Usan el sitio web.

**Problema.** Hacienda rechaza comprobantes con mensajes poco claros. Las librerías existentes son sobre todo PHP, validan solo el XSD y se desactualizan cuando Hacienda cambia los esquemas o los catálogos. No hay una referencia abierta que explique cada regla y su fuente.

**Lo que lo diferencia.**
1. Reglas de negocio, no solo XSD. Cada regla tiene un id, cita la nota o sección del Anexo de donde sale y trae un mensaje y una corrección en español.
2. Conjuntos de reglas versionados por fecha (por ejemplo `4.4-2026-05`) con changelog.
3. Un caso de prueba sintético por regla. La CI falla si una regla no tiene caso o deja de detectarlo.
4. Seguridad explícita: parser endurecido contra XXE, límites de tamaño, nada se guarda, la firma nunca pasa por la web.
5. Resultados medidos y publicados: cantidad de reglas, cobertura, tiempo de validación p50 y p95.

## 2. Alcance

### MVP
1. Lectura segura del XML y detección del tipo de comprobante.
2. Validación contra los XSD 4.4 vigentes, con línea y columna de cada error.
3. Motor de reglas de negocio para los comprobantes 01 (factura), 02 (nota de débito), 03 (nota de crédito) y 04 (tiquete).
4. Firma XAdES-EPES y verificación de firma en la librería y la CLI.
5. CLI `fe` para validar y firmar desde la terminal o la CI.
6. API REST stateless `POST /v1/validar` y `GET /v1/reglas`.
7. Sitio web: validador (pegar o subir XML), catálogo de reglas y página de información.
8. Publicación de la librería en Maven Central y README en inglés y español.

### Fuera de alcance
- Envío a Hacienda (ambiente de pruebas o producción) y consulta de estado.
- Comprobantes 08 (compra), 09 (exportación), 10 (recibo electrónico de pago) y mensajes receptor.
- Generación de PDF o representación gráfica.
- Validación del CAByS contra el catálogo completo (solo formato en el MVP).
- Cuentas de usuario, historial, base de datos.
- Firma desde la web.
- IA o LLM para generar mensajes.

## 3. Usuarios y roles

No hay login ni roles.

| Actor | Puede |
|---|---|
| Visitante del sitio | Validar un XML, ver el catálogo de reglas. Sujeto a límite de uso por IP. |
| Cliente de la API | Llamar `POST /v1/validar` y `GET /v1/reglas`. Mismo límite. |
| Usuario de la librería o CLI | Todo, incluida la firma, en su propia máquina. |

## 4. Stack

| Pieza | Tecnología | Versión mínima | Por qué |
|---|---|---|---|
| Lenguaje | Java | 21 (LTS) | Perfil Java del autor. Records y pattern matching simplifican el modelo. |
| Build | Maven multimódulo | 3.9 | Estándar para publicar en Maven Central. |
| XML | JAXP (DOM + `javax.xml.validation`) | incluido en el JDK | Sin dependencias para leer y validar XSD. |
| Firma | Apache Santuario (`org.apache.santuario:xmlsec`) | última 4.x estable | Implementación madura de XMLDSig. Las propiedades XAdES-EPES se agregan a mano. |
| CLI | picocli | última 4.x estable | Parsing de argumentos y ayuda generada. |
| API | Spring Boot (web, actuator, validation) | última 4.x estable | Perfil Spring. Sin base de datos. |
| Límite de uso | Bucket4j | última 8.x estable | Límite en memoria por IP, sin Redis. |
| Pruebas Java | JUnit 5, AssertJ | últimas estables | Estándar. |
| Benchmark | JMH | última estable | Medición de tiempos publicable. |
| Web | Next.js (App Router) + TypeScript | 16 | Stack del autor. |
| Estilos | Tailwind CSS | 4 | Stack del autor. |
| Editor XML en web | CodeMirror 6 (`@codemirror/lang-xml`) | 6 | Ligero, permite marcar líneas con error. |
| Pruebas web | Vitest, Playwright | últimas estables | Unitarias y de extremo a extremo. |
| CI | GitHub Actions | — | Gratis en repos públicos. |
| Despliegue API | Render (plan free, Docker) | — | Gratis, sin tarjeta. No hay base de datos que conectar. |
| Despliegue web | Vercel (Hobby) | — | Gratis, sin tarjeta. |
| Publicación | Maven Central (Central Portal, namespace `io.github.frandercc1234`) | — | Gratis, verificado con GitHub. |
| Mapa del código para el agente | Graphify (`pip install graphifyy`, comando `graphify`) | última estable | Grafo de conocimiento del repo. Claude Code lo consulta en vez de leer y buscar archivo por archivo. Requiere Python 3.10+. |
| Skills del agente | `find-skills` (vercel-labs/skills) y las que elija con ella | — | Buscar e instalar las skills mejor hechas para cada área del proyecto. |
| Diseño | `DESIGN.md` en la raíz | — | Dirección visual obligatoria para la web. Manda sobre los valores por defecto. |

Paquete Java base: `io.github.frandercc1234.comprobantecr`.

## 5. Estructura de carpetas

```
comprobante-cr/
├── pom.xml                         # POM padre: versiones, módulos, plugins comunes
├── README.md                       # Inglés: qué es, uso, métricas, arquitectura
├── README.es.md                    # Español: mismo contenido
├── LICENSE                         # Apache-2.0
├── CHANGELOG.md                    # Cambios por versión de la librería
├── CLAUDE.md                       # Copia de este blueprint (Graphify agrega su sección al final)
├── DESIGN.md                       # Dirección visual obligatoria para la web
├── skills-lock.json                # Skills instaladas con su commit (lo genera `npx skills`)
├── .claude/
│   ├── skills/                     # Skills del proyecto instaladas con find-skills
│   └── settings.json               # Hook de Graphify (lo genera `graphify claude install`)
├── graphify-out/                   # Grafo generado por Graphify; en .gitignore salvo GRAPH_REPORT.md
├── docs/
│   ├── skills.md                   # Skills elegidas: fuente, commit, por qué y en qué pasos se usan
│   ├── fuentes.md                  # Documentos oficiales usados: URL, fecha, SHA-256, condiciones de uso
│   ├── reglas.md                   # Catálogo de reglas generado desde el código
│   ├── conjuntos-de-reglas.md      # Changelog de cada conjunto de reglas (4.4-AAAA-MM)
│   ├── arquitectura.md             # Diagrama y flujo de validación
│   └── adr/                        # Decisiones de arquitectura, una por archivo
├── core/
│   ├── pom.xml
│   └── src/
│       ├── main/java/io/github/frandercc1234/comprobantecr/
│       │   ├── Validador.java              # Fachada pública: validar(bytes) -> Resultado
│       │   ├── Firmador.java               # Fachada pública: firmar y verificar
│       │   ├── lectura/                    # Parser seguro, detección de tipo, mapa de líneas
│       │   ├── xsd/                        # Carga de esquemas y validación estructural
│       │   ├── reglas/                     # Interfaz Regla, motor, catálogo, contexto
│       │   │   ├── clave/                  # Reglas de clave y consecutivo
│       │   │   ├── partes/                 # Emisor, receptor, identificaciones
│       │   │   ├── documento/              # Fechas, moneda, referencias, medio de pago
│       │   │   └── calculos/               # Líneas de detalle y resumen
│       │   ├── firma/                      # XAdES-EPES con Santuario
│       │   └── resultado/                  # Resultado, Hallazgo, Severidad, Ubicacion
│       ├── main/resources/
│       │   ├── xsd/4.4/                    # XSD oficiales vigentes (si las condiciones lo permiten)
│       │   └── reglas/mensajes_es.properties  # Mensajes y correcciones por id de regla
│       └── test/
│           ├── java/.../                   # Pruebas unitarias y de cobertura de reglas
│           ├── java/.../casos/             # Generador de comprobantes sintéticos y mutaciones
│           └── resources/casos/
│               ├── validos/                # Un XML válido por tipo (01, 02, 03, 04)
│               └── invalidos/              # Un XML por regla: <REGLA-ID>.xml
├── cli/
│   ├── pom.xml
│   └── src/main/java/.../cli/              # Comandos validar, firmar, verificar, reglas
├── api/
│   ├── pom.xml
│   ├── Dockerfile                          # Multietapa, usuario sin privilegios
│   └── src/
│       ├── main/java/.../api/              # Controladores, límite de uso, manejo de errores
│       ├── main/resources/application.yml
│       └── test/java/.../api/              # Pruebas de controladores
├── bench/
│   ├── pom.xml
│   └── src/main/java/.../bench/            # Benchmarks JMH
├── web/
│   ├── package.json
│   ├── next.config.ts
│   ├── public/ejemplos/                    # XML sintéticos copiados desde core/src/test/resources/casos
│   ├── src/app/                            # Rutas: /, /reglas, /reglas/[id], /acerca
│   ├── src/components/                     # Editor, lista de hallazgos, tarjetas de regla
│   ├── src/lib/                            # Cliente de la API, tipos
│   ├── src/data/reglas.json                # Catálogo exportado desde core en el build
│   └── tests/                              # Vitest y Playwright
└── .github/workflows/
    ├── ci.yml                              # Build, pruebas, cobertura de reglas, web
    └── release.yml                         # Publicación a Maven Central al crear un tag v*
```

## 6. Modelo de datos

No hay base de datos. Todo se procesa en memoria y se descarta.

### Modelo de dominio (core)

```java
public enum Severidad { ERROR, ADVERTENCIA }

public enum TipoComprobante {
    FACTURA("01", "FacturaElectronica"),
    NOTA_DEBITO("02", "NotaDebitoElectronica"),
    NOTA_CREDITO("03", "NotaCreditoElectronica"),
    TIQUETE("04", "TiqueteElectronico");
    // codigo, elementoRaiz
}

public record Ubicacion(String xpath, Integer linea, Integer columna) {}

public record Hallazgo(
    String reglaId,          // p. ej. "CLAVE-FECHA"
    Severidad severidad,
    Ubicacion ubicacion,
    String mensaje,          // qué está mal, en español
    String comoCorregir,     // acción concreta
    String referencia        // sección o nota del Anexo 4.4
) {}

public record Resultado(
    boolean valido,                 // true si no hay hallazgos de severidad ERROR
    TipoComprobante tipo,           // null si no se pudo detectar
    String version,                 // "4.4"
    String conjuntoReglas,          // p. ej. "4.4-2026-04"
    boolean sinFirma,               // true si se validó con la opción "sin firma" (ADR 0004)
    List<Hallazgo> hallazgos,
    long duracionMs
) {}

// Resultado de Firmador.verificar: firmas encontradas, certificado de la primera y hallazgos FIRMA-*.
public record VerificacionFirma(int firmas, X509Certificate certificado, List<Hallazgo> hallazgos) {
    boolean valida();               // firmas > 0 y sin hallazgos
}

public enum Origen { ANEXO, CRITERIO_PROPIO }   // de dónde sale la regla (ADR 0004)

public interface Regla {
    String id();
    Severidad severidad();
    Set<TipoComprobante> aplicaA();
    Origen origen();
    String referencia();     // ANEXO: sección o nota y página; CRITERIO_PROPIO: razón y contexto del Anexo
    List<Hallazgo> evaluar(ContextoValidacion ctx);
}
```

`ContextoValidacion` contiene el `Document` DOM, el tipo detectado, el mapa de líneas por nodo y helpers XPath con los namespaces de la 4.4.

### Catálogo exportado (`reglas.json`)

```json
[
  {
    "id": "CLAVE-FECHA",
    "severidad": "ERROR",
    "aplicaA": ["01", "02", "03", "04"],
    "titulo": "La fecha de la clave coincide con la fecha de emisión",
    "descripcion": "...",
    "comoCorregir": "...",
    "origen": "ANEXO",
    "referencia": "Anexos y Estructuras 4.4, ...",
    "conjunto": "4.4-2026-04"
  }
]
```

Lo genera una clase de `core` (`ExportadorCatalogo`) en la fase `package`. La web lo copia a `web/src/data/reglas.json` en su build.

## 7. Seguridad

**Autenticación.** No hay. La API es pública con límite de uso.

**RLS.** No aplica: no hay base de datos.

**Parser XML endurecido (core).** Obligatorio en `lectura/LectorSeguro`:
- `DocumentBuilderFactory` con `FEATURE_SECURE_PROCESSING = true`.
- `http://apache.org/xml/features/disallow-doctype-decl = true` (bloquea DTD, XXE y billion laughs).
- `external-general-entities` y `external-parameter-entities` en `false`.
- `setXIncludeAware(false)`, `setExpandEntityReferences(false)`.
- `ACCESS_EXTERNAL_DTD` y `ACCESS_EXTERNAL_SCHEMA` en `""` para el parser y para el `SchemaFactory` (los XSD se cargan desde el classpath).
- Namespace aware.
- Un documento con DOCTYPE produce un hallazgo `XML-DOCTYPE` de severidad ERROR y no se procesa más.

**Límites.**
- Tamaño máximo del XML: 1 MB en la API (configurable). La librería no impone límite.
- Límite de uso en la API: 30 solicitudes por minuto por IP (variable `LIMITE_POR_MINUTO`). Respuesta 429 con `Retry-After`.
- Tiempo máximo de validación en la API: 5 segundos; si se excede, 503.

**Privacidad.**
- La API no guarda el XML en disco ni en base de datos.
- Ningún log contiene el cuerpo de la solicitud ni datos del comprobante. Solo se registra: método, ruta, código de estado, duración y tamaño en bytes.
- La IP se usa solo en memoria para el límite de uso y no se registra.
- La web envía el XML solo a la API propia. No usa analítica de terceros.

**Firma.** La llave privada (.p12) nunca se sube a la API ni a la web. Solo la librería y la CLI firman, en la máquina del usuario. La contraseña del .p12 en la CLI se pide por consola sin eco o por variable de entorno, nunca como argumento en texto plano.

**CORS.** Solo los orígenes de `CORS_ORIGINS`.

**Cabeceras web.** `Content-Security-Policy` que permite `connect-src` solo a `NEXT_PUBLIC_API_URL`, más `X-Content-Type-Options: nosniff` y `Referrer-Policy: strict-origin-when-cross-origin`.

**Validación de entradas en la API.** `Content-Type` debe ser `application/xml`, `text/xml` o `multipart/form-data` con un campo `archivo`. Cualquier otro: 415.

## 8. API y lógica

### Librería (core)

```java
Resultado r = Validador.porDefecto().validar(bytes);           // conjunto de reglas más reciente
Resultado r = Validador.conConjunto("4.4-2026-04").validar(bytes);   // conConjunto llega con la CLI y la API (pasos 11 y 12)
// Opciones (ADR 0004): validar un borrador sin firma y cambiar la tolerancia de montos.
OpcionesValidacion opciones = OpcionesValidacion.porDefecto().conExigirFirma(false).conTolerancia(new BigDecimal("0.01"));
Resultado r = Validador.porDefecto().conOpciones(opciones).validar(bytes);

byte[] firmado = Firmador.desdeP12(rutaP12, clave).firmar(bytes);
VerificacionFirma v = Firmador.verificar(bytesFirmados);        // integridad y certificado incluido
```

Flujo de `validar`:
1. `LectorSeguro` parsea. Si falla: hallazgo `XML-MAL-FORMADO` o `XML-DOCTYPE` con línea y columna, y termina.
2. `DetectorTipo` lee el elemento raíz y el namespace. Si no es 01-04 en 4.4: hallazgo `TIPO-NO-SOPORTADO` y termina.
3. `ValidadorXsd` valida contra el XSD del tipo. Cada error del `ErrorHandler` se convierte en hallazgo `XSD` con línea, columna y el mensaje del parser traducido a un texto entendible cuando el patrón es conocido (elemento faltante, valor fuera de patrón, largo excedido). Si hay errores XSD, las reglas de negocio que dependen de nodos ausentes se omiten sin fallar. Excepción: el error XSD por `ds:Signature` faltante no se reporta como `XSD`; lo reemplaza un único hallazgo `FIRMA-PRESENTE` (ERROR). Con la opción "sin firma" no aparece ninguno de los dos, y se siguen reportando todos los demás errores XSD (ADR 0004; se implementa en el paso 10).
4. `MotorReglas` ejecuta todas las reglas que aplican al tipo, en orden de id. Las reglas de cálculo comparan montos con la tolerancia configurada.
5. Se arma `Resultado` con la duración.

Ninguna regla lanza excepciones hacia afuera. Un error inesperado dentro de una regla produce un hallazgo `INTERNO-<REGLA-ID>` de severidad ADVERTENCIA y se sigue con las demás.

### Catálogo de reglas (conjunto `4.4-2026-04`)

La fuente detallada es `docs/catalogo-reglas.md`: fórmula exacta, página del Anexo, origen y nota de implementación de cada regla, más las reglas eliminadas, la segunda versión y las discrepancias entre Anexo y XSD. Esta tabla es un resumen; si difieren, manda `docs/catalogo-reglas.md`, y por encima de él, el Anexo. Los cambios respecto al catálogo original de este blueprint están en `docs/conjuntos-de-reglas.md`.

Cada regla declara su origen: `anexo` (con sección o nota y página en `referencia`) o `criterio-propio` (decisión del proyecto, con su razón). Lo que ya valida el XSD no se repite en una regla.

| Id | Aplica a | Sev. | Origen | Verifica |
|---|---|---|---|---|
| `CLAVE-DIGITOS` | todos | ERROR | anexo | Fuera de las posiciones 10-21 (identificación), la clave son dígitos. |
| `CLAVE-PAIS` | todos | ERROR | anexo | Posiciones 1-3 = `506`. |
| `CLAVE-FECHA` | todos | ERROR | anexo | Día, mes y año de la clave = fecha local de `FechaEmision`. |
| `CLAVE-EMISOR` | todos | ERROR | anexo | Posiciones 10-21 = identificación del emisor rellenada a 12 con ceros (caracteres, no solo dígitos). |
| `CLAVE-CONSECUTIVO` | todos | ERROR | anexo | Posiciones 22-41 = `NumeroConsecutivo`. |
| `CLAVE-SITUACION` | todos | ERROR | anexo | Posición 42 es 1, 2 o 3. |
| `CONSEC-TIPO` | todos | ERROR | anexo | Tipo dentro del consecutivo = elemento raíz (01, 02, 03, 04). |
| `CONSEC-FORMATO` | todos | ADVERTENCIA | criterio-propio | Local, terminal y número no son todo ceros. |
| `FECHA-FORMATO` | todos | ERROR | anexo | `FechaEmision` trae zona horaria. |
| `FECHA-FUTURA` | todos | ADVERTENCIA | criterio-propio | `FechaEmision` no está en el futuro (tolerancia de 5 minutos). |
| `IDENT-FORMATO` | todos | ERROR | anexo | Formato por tipo de identificación (01-06) en emisor, receptor y tercero de otros cargos. |
| `CORREO-FORMATO` | todos | ERROR | anexo | Correos con el patrón del Anexo. |
| `TELEFONO-FORMATO` | todos | ADVERTENCIA | anexo | Teléfono de 8 a 20 dígitos. |
| `CONDICION-VENTA` | todos | ERROR | anexo | Códigos permitidos por tipo y campos que exige cada código (99, 02, 10). |
| `CONDICION-VENTA-13` | todos | ADVERTENCIA | anexo | Aviso por el código 13, que el Anexo habilita y restringe en dos lugares. |
| `MONEDA-TIPO-CAMBIO` | todos | ERROR | anexo | CRC con tipo de cambio 1; otra moneda con tipo de cambio mayor que cero. |
| `CABYS-FORMATO` | todos | ERROR | anexo | Cada código CAByS (también de surtido) tiene 13 dígitos. |
| `MEDIO-PAGO` | todos | ERROR | anexo | Medio de pago presente según la condición de venta; campos que exigen el código 99 y el uso de varios medios. |
| `OTROS-CARGOS` | todos | ERROR | anexo | Campos que exigen los tipos de cargo 99 y 04. |
| `REFERENCIA-DATOS` | todos | ERROR | anexo | Campos obligatorios de cada referencia, forma de clave en `Numero` y tipo 16 no permitido. |
| `VALOR-POSITIVO` | todos | ERROR | anexo | Cantidades, precios, plazo, cargos y montos de medio de pago mayores que cero. |
| `LINEA-MONTO-TOTAL` | todos | ERROR | anexo | `MontoTotal` = `Cantidad` × `PrecioUnitario`. |
| `LINEA-DESCUENTO` | todos | ERROR | anexo | Descuentos no superan el monto total; campos del código 99. |
| `LINEA-SUBTOTAL` | todos | ERROR | anexo | `SubTotal` = `MontoTotal` − descuentos (o suma del surtido). |
| `LINEA-BASE-IMPONIBLE` | todos | ERROR | anexo | Base imponible del IVA = subtotal + impuestos 02, 04, 05 y 12. |
| `LINEA-TARIFA-CODIGO` | todos | ERROR | anexo | Código de tarifa presente y coherente con el porcentaje (nota 8.1). |
| `LINEA-IMPUESTO` | todos | ERROR | anexo | Monto de cada impuesto según la fórmula de su código. |
| `LINEA-EXONERACION` | todos | ADVERTENCIA | anexo | Monto exonerado = tarifa exonerada × base, sin superar el impuesto. |
| `LINEA-IMPUESTO-NETO` | todos | ERROR | anexo | Impuesto neto = impuestos − exoneraciones − impuesto asumido. |
| `LINEA-TOTAL` | todos | ERROR | anexo | `MontoTotalLinea` = `SubTotal` + `ImpuestoNeto`. |
| `RESUMEN-TOTALES-VENTA` | todos | ERROR | anexo | Totales por servicio y mercancía (gravado, exento, no sujeto) y `TotalVenta`. |
| `RESUMEN-EXONERACION` | todos | ADVERTENCIA | anexo | Reparto gravado/exonerado del resumen, calculado por línea (interpretación del autor, por eso ADVERTENCIA). |
| `RESUMEN-DESCUENTOS` | todos | ERROR | anexo | `TotalDescuentos` = suma de descuentos de las líneas. |
| `RESUMEN-VENTA-NETA` | todos | ERROR | anexo | `TotalVentaNeta` = `TotalVenta` − `TotalDescuentos`. |
| `RESUMEN-IMPUESTO` | todos | ERROR | anexo | `TotalImpuesto` = suma de impuestos netos. |
| `RESUMEN-DESGLOSE-IMPUESTO` | todos | ERROR | anexo | Desglose por código y tarifa, completo y con sus montos. |
| `RESUMEN-IMPUESTO-ASUMIDO` | todos | ERROR | anexo | `TotalImpAsumEmisorFabrica` = suma de impuestos asumidos. |
| `RESUMEN-OTROS-CARGOS` | todos | ERROR | anexo | `TotalOtrosCargos` = suma de cargos. |
| `RESUMEN-COMPROBANTE` | todos | ERROR | anexo | `TotalComprobante` = venta neta + impuesto + otros cargos − IVA devuelto; cuadra con los medios de pago. |
| `FIRMA-PRESENTE` | todos | ERROR | anexo | Hay `ds:Signature`. Reemplaza al error XSD de firma faltante. Se desactiva con la opción "sin firma". |
| `FIRMA-INTEGRIDAD` | todos | ERROR | anexo | Digests y valor de firma verifican; RSA 2048/4096; SHA-256/512. |
| `FIRMA-XADES` | todos | ERROR | anexo | Propiedades XAdES-EPES y política de firma de `docs/fuentes.md`. |

Eliminadas respecto al catálogo original: `CLAVE-LARGO`, `LINEA-NUMERO`, `RECEPTOR-REQUERIDO`, `REFERENCIA-REQUERIDA` y `REFERENCIA-CODIGO` (razones en `docs/catalogo-reglas.md` §3). Para una segunda versión: IVA devuelto, CAByS obligatorio en notas y casos especiales de identificación 05/06.

Tolerancia de redondeo: `TOLERANCIA = 0,01` por defecto, configurable (criterio propio, ADR 0004). El Anexo da 5 decimales en montos y redondeo mitad hacia arriba (p.14) y acepta márgenes para sistemas de 2 decimales sin cifra (p.12); la constante cita esas páginas. Los totales se comparan contra los campos de línea tal como vienen en el XML, no recalculados.

Cada regla tiene en `mensajes_es.properties`: `<id>.titulo`, `<id>.mensaje` (con marcadores `{0}`, `{1}` para valores encontrados y esperados), `<id>.comoCorregir`.

Ejemplo de hallazgo:

```json
{
  "reglaId": "CLAVE-FECHA",
  "severidad": "ERROR",
  "ubicacion": { "xpath": "/FacturaElectronica/Clave", "linea": 3, "columna": 10 },
  "mensaje": "La clave dice 15/11/26, pero FechaEmision es 16/11/2026.",
  "comoCorregir": "Genere la clave con la misma fecha de FechaEmision (posiciones 4 a 9 de la clave: día, mes y año).",
  "referencia": "Anexos y Estructuras 4.4, <sección verificada>"
}
```

### Firma (core/firma)

- Firma enveloped con Santuario: canonicalización C14N 20010315 (`http://www.w3.org/TR/2001/REC-xml-c14n-20010315`, la que pide el Anexo en p.14), RSA-SHA256, digest SHA-256.
- La verificación acepta C14N 20010315 y también exc-c14n (`http://www.w3.org/2001/10/xml-exc-c14n#`), y los algoritmos que permite el Anexo 2: RSA 2048 o 4096, digest SHA-256 o SHA-512 (ADR 0004).
- `ds:KeyInfo` con `X509Data` del certificado del .p12.
- `ds:Object` con `xades:QualifyingProperties` → `SignedProperties` → `SigningTime`, `SigningCertificate` (digest SHA-256 del certificado) y `SignaturePolicyIdentifier` con el identificador y el hash de la política que indique la resolución vigente de Hacienda.
- Referencia firmada a `SignedProperties` con `Type="http://uri.etsi.org/01903#SignedProperties"`.
- Para pruebas se genera un .p12 autofirmado en tiempo de prueba con `KeyPairGenerator` y un certificado X.509 (Bouncy Castle `bcpkix` solo en scope `test`). No se commitea ningún .p12.
- La verificación revisa integridad criptográfica y estructura XAdES. No valida la cadena contra la CA del BCCR: se documenta como limitación.
- La firma solo se prueba con las pruebas propias del proyecto; no se ha probado contra la plataforma de Hacienda. Se documenta como limitación en los README (paso 19).

### CLI (`fe`)

```
fe validar <archivo.xml>... [--formato texto|json] [--conjunto 4.4-2026-04] [--sin-firma] [--tolerancia 0.01]
fe firmar <entrada.xml> --p12 <archivo.p12> [--salida firmado.xml]   # clave por consola o FE_P12_CLAVE
fe verificar <firmado.xml>
fe reglas [--formato texto|json]
fe --version
```

`--sin-firma` valida un borrador antes de firmarlo: no reporta `FIRMA-PRESENTE` ni el error XSD de firma faltante, y reporta todo lo demás. `--tolerancia` cambia la tolerancia de montos (por defecto 0.01).

Códigos de salida: `0` válido, `1` hay hallazgos ERROR, `2` error de uso o de lectura de archivo. Salida texto con colores ANSI solo si la terminal lo soporta.

Se distribuye como jar ejecutable (`fe.jar`) en cada release de GitHub.

### API REST (api)

| Método y ruta | Entrada | Salida 200 | Errores |
|---|---|---|---|
| `POST /v1/validar` | Cuerpo `application/xml` o `text/xml`, o `multipart/form-data` con campo `archivo`. Máx. 1 MB. Parámetro opcional `?conjunto=4.4-2026-04`. | `Resultado` en JSON. Un XML inválido devuelve 200 con `valido: false`. | 400 cuerpo vacío o conjunto inexistente · 413 mayor a 1 MB · 415 tipo de contenido no soportado · 429 límite de uso · 503 tiempo excedido |
| `GET /v1/reglas` | `?conjunto=` opcional | Lista del catálogo (mismo formato que `reglas.json`) | 400 conjunto inexistente |
| `GET /v1/conjuntos` | — | `[{ "id": "4.4-2026-04", "vigente": true, "fecha": "2026-04" }]` | — |
| `GET /actuator/health` | — | `{ "status": "UP" }` | — |

Errores con formato `application/problem+json` (RFC 9457): `type`, `title`, `status`, `detail`. Nunca incluyen contenido del XML.

## 9. Pantallas

Idioma de la interfaz: español. Todas las páginas muestran en el pie: "Herramienta no oficial. No reemplaza la validación del Ministerio de Hacienda. Los XML no se guardan."

### `/` Validador
- **Muestra:** título corto, editor CodeMirror a la izquierda (escritorio) o arriba (móvil), panel de resultados al lado o abajo.
- **Componentes:** `EditorXml` (pegar, arrastrar archivo, botón "Subir archivo"), selector de ejemplos (factura válida, factura con error de clave, nota de crédito sin referencia, tiquete con totales que no cuadran), botón "Validar", `ResumenResultado` (válido o cantidad de errores y advertencias, tipo detectado, conjunto de reglas, duración), `ListaHallazgos` (cada hallazgo con severidad, mensaje, cómo corregir, referencia y enlace a `/reglas/[id]`). Al hacer clic en un hallazgo, el editor salta a la línea y la resalta.
- **Estado vacío:** editor vacío con texto guía y los ejemplos visibles.
- **Cargando:** botón deshabilitado con indicador. Si pasan más de 3 segundos: mensaje "El servidor se está despertando. La primera validación puede tardar hasta un minuto."
- **Error:** mensaje según código (413: "El archivo supera 1 MB", 429: "Demasiadas validaciones. Pruebe de nuevo en un minuto", red o 5xx: "No se pudo validar. Intente de nuevo"). El contenido del editor se conserva.
- **Éxito sin errores:** estado verde con "Sin errores según el conjunto 4.4-…", más las advertencias si las hay.

### `/reglas` Catálogo
- **Muestra:** lista de todas las reglas desde `reglas.json` (generada en build, sin llamar a la API).
- **Componentes:** buscador por id o texto, filtros por tipo de comprobante y severidad, `TarjetaRegla` (id, título, severidad, aplica a).
- **Estado vacío (filtro sin resultados):** "Ninguna regla coincide" y botón para limpiar filtros.
- **Cargando y error:** no aplica (datos estáticos).

### `/reglas/[id]` Detalle de regla
- **Muestra:** título, descripción, por qué existe, cómo corregir, referencia al Anexo, tipos a los que aplica, conjunto en que se agregó o cambió, y un fragmento XML de ejemplo incorrecto y corregido.
- **Generación:** estática con `generateStaticParams` desde `reglas.json`.
- **Error:** id inexistente → página 404 con enlace al catálogo.

### `/acerca`
- **Muestra:** qué es y qué no es, privacidad (qué se procesa y qué no se guarda), fuentes oficiales (desde `docs/fuentes.md`), cómo usar la librería y la CLI con fragmentos copiables, métricas (reglas, casos de prueba, tiempos p50 y p95), enlace al repo y a Maven Central.

## 10. UI

**La dirección visual completa está en `DESIGN.md` y es obligatoria.** El sitio no puede parecer hecho por IA ni salido de una plantilla: es parte central de cómo el proyecto se diferencia. Si algo de esta sección o de una skill contradice `DESIGN.md`, manda `DESIGN.md`.

Resumen de `DESIGN.md`:
- **Concepto:** hoja de revisión de un corrector de pruebas. El XML es el documento; los hallazgos son anotaciones al margen unidas a su línea; el resultado es un sello discreto.
- **Paleta:** papel `#FAFAF7`, hoja `#FFFFFF`, tinta `#1C1B19`, gris `#6B6A65`, línea `#E4E2DC`, acento `#1F5F8B`, corrector `#B42318`, advertencia `#B54708`, ok `#067647`. Variables en Tailwind 4 `@theme`.
- **Tipografía:** IBM Plex Sans y IBM Plex Mono con cifras tabulares. Título máximo de 28 px.
- **Layout:** la herramienta es la página principal, sin landing. Escritorio con documento al centro y margen de anotaciones; móvil (375 px) en una columna con anotaciones numeradas por línea.
- **Movimiento:** de 120 a 200 ms, ease-out, sin rebotes ni animaciones al hacer scroll. Respetar `prefers-reduced-motion`.
- **Textos:** español de Costa Rica en usted, sin tono de marketing.
- **Lista de prohibiciones:** sección 3 de `DESIGN.md` (gradientes, hero genérico, tarjetas con íconos, glassmorphism, emojis, Inter, etc.).

**Accesibilidad:** navegación completa con teclado, foco visible, `aria-live="polite"` en el resumen de resultados, severidad indicada con texto además del color, etiquetas en todos los controles, editor con nombre accesible.

## 11. Variables de entorno

| Nombre | Dónde | Ejemplo | Origen |
|---|---|---|---|
| `PORT` | api | `8080` | Render la define. Spring la lee con `server.port=${PORT:8080}`. |
| `CORS_ORIGINS` | api | `https://comprobante-cr.vercel.app,http://localhost:3000` | URL de Vercel tras el primer despliegue. |
| `LIMITE_POR_MINUTO` | api | `30` | Valor elegido. |
| `TAMANO_MAXIMO_BYTES` | api | `1048576` | Valor elegido. |
| `JAVA_TOOL_OPTIONS` | api | `-XX:MaxRAMPercentage=62 -XX:+UseSerialGC` | Ya la define el Dockerfile (no hace falta ponerla en Render; si se pone, reemplaza la de la imagen). 62 % de los 512 MB de Render free da unos 317 MB de heap. |
| `NEXT_PUBLIC_API_URL` | web | `https://comprobante-cr-api.onrender.com` | URL de Render tras el primer despliegue. |
| `FE_P12_CLAVE` | cli (opcional, local) | — | La define el usuario en su máquina. Nunca en el repo. |
| `MAVEN_CENTRAL_USERNAME` | GitHub secret | — | Token de usuario generado en central.sonatype.com. |
| `MAVEN_CENTRAL_PASSWORD` | GitHub secret | — | Token de usuario generado en central.sonatype.com. |
| `GPG_PRIVATE_KEY` | GitHub secret | — | `gpg --armor --export-secret-keys <id>` en la máquina del autor. |
| `GPG_PASSPHRASE` | GitHub secret | — | La frase de la llave GPG. |

Archivo `api/.env.example` y `web/.env.example` con los nombres y valores de ejemplo no secretos. `.env` en `.gitignore`.

## 12. Orden de construcción

Cada paso termina con su comando de verificación en verde. No se avanza si falla.

### Paso A. Preparación del constructor: skills, Graphify y DESIGN.md
Se hace antes que todo lo demás.

**A1. DESIGN.md**
- Copiar `DESIGN.md` (entregado junto con este blueprint) a la raíz del repo. No modificarlo sin aprobación del autor.

**A2. Skills con find-skills**
- Instalar find-skills:
  ```
  npx -y skills add vercel-labs/skills --skill find-skills --agent claude-code
  ```
- Usar find-skills para buscar las mejores skills para cada área de este proyecto:
  1. Java 21 y diseño de librerías publicables (API pública, Maven multimódulo).
  2. XML, XSD y firma digital XML (XMLDSig, XAdES), incluida la seguridad de parsers (XXE).
  3. Spring Boot (API REST) y sus pruebas.
  4. Next.js App Router y buenas prácticas de React.
  5. Dirección de arte y diseño que no parezca hecho por IA.
  6. Pulido de interfaz y microinteracciones.
  7. Animación de interfaz.
  8. Accesibilidad web.
  9. Pruebas de extremo a extremo con Playwright.
  10. GitHub Actions y publicación en Maven Central.
  11. Revisión de seguridad de código.
- Punto de partida conocido (ya usadas con buen resultado por el autor; confirmar que siguen siendo las mejores opciones o encontrar mejores): `design-taste-frontend` (leonxlnx/taste-skill), `emil-design-eng` (emilkowalski/skills), `impeccable` (pbakaus/impeccable), `next-best-practices` (vercel-labs/openreview), `java-springboot` y `spring-boot-testing` (github/awesome-copilot).
- Criterios para elegir cada skill: fuente reconocida (organización oficial o autor conocido), mantenimiento reciente, cantidad de instalaciones o estrellas, SKILL.md claro y enfocado. Leer el SKILL.md completo antes de proponerla. Descartar las que ejecuten scripts sin explicar qué hacen o pidan llaves o accesos.
- Máximo 12 skills en total. Si dos cubren lo mismo, elegir una.
- **Presentar la lista al autor (nombre, fuente, para qué, en qué pasos) y esperar su aprobación antes de instalar.**
- Instalar las aprobadas con `npx -y skills add <fuente> --skill <nombre> --agent claude-code`. Commitear `.claude/skills/` y `skills-lock.json`.
- Escribir `docs/skills.md` con la tabla: skill, fuente, commit, por qué, pasos donde se usa.
- Durante la construcción, si un paso necesita algo que ninguna skill instalada cubre, usar find-skills de nuevo, proponer como máximo 2 y esperar aprobación.

**A3. Graphify**
- Instalar (requiere Python 3.10+):
  ```
  pip install graphifyy
  graphify install --platform windows      # en Windows; en Linux o macOS: graphify install
  ```
- Después del paso 1 (cuando exista el esqueleto del repo), construir el grafo y conectarlo a Claude Code:
  ```
  /graphify .
  graphify claude install
  ```
  `graphify claude install` agrega una sección a `CLAUDE.md` y un hook en `.claude/settings.json` para que Claude Code consulte el grafo antes de buscar archivos.
- Al terminar cada paso del 2 en adelante, actualizar el grafo volviendo a correr `/graphify .` (o dejar `graphify . --watch` corriendo en una terminal aparte).
- Agregar `graphify-out/` a `.gitignore`, excepto `graphify-out/GRAPH_REPORT.md`, que se commitea como documentación de la arquitectura.
- No incluir en el grafo los PDF de Hacienda si el paso 0 determina que no se pueden redistribuir: agregarlos a `.graphifyignore` o al mecanismo de exclusión que documente Graphify.

- **Criterio:** `DESIGN.md` en la raíz; skills aprobadas instaladas y documentadas; Graphify instalado (el grafo se construye después del paso 1).
- **Verificar:** `test -f DESIGN.md && ls .claude/skills && test -f docs/skills.md && graphify --help`

### Paso 0. Fuentes oficiales y condiciones de uso
- **Hacer:** buscar en el sitio del Ministerio de Hacienda (hacienda.go.cr y el portal de comprobantes electrónicos) los documentos vigentes: Anexos y Estructuras 4.4 (PDF), XSD 4.4 de los tipos 01-04 en su última actualización, la resolución de disposiciones técnicas vigente y la política de firma. Revisar las condiciones de uso de cada sitio. Crear `docs/fuentes.md` con: nombre, URL, fecha de consulta, fecha del documento, SHA-256 y qué dicen las condiciones.
- **Regla de parada:** si las condiciones prohíben redistribuir los XSD, no se copian al repo. En ese caso `core` los descarga en el primer uso desde la URL oficial a `~/.comprobante-cr/xsd/`, verifica el SHA-256 de `fuentes.md` y lo documenta. Si las condiciones prohíben usarlos para este fin, parar y avisar al autor.
- **Criterio:** `docs/fuentes.md` completo; XSD en `core/src/main/resources/xsd/4.4/` o mecanismo de descarga documentado.
- **Verificar:** `sha256sum core/src/main/resources/xsd/4.4/*.xsd` coincide con `docs/fuentes.md` (o prueba del descargador en el paso 3).

### Paso 1. Esqueleto del monorepo y CI
- **Archivos:** `pom.xml` padre con módulos `core`, `cli`, `api`, `bench`; POM de cada módulo; `LICENSE` Apache-2.0; `.gitignore`; `.github/workflows/ci.yml` (JDK 21 Temurin, caché Maven, `mvn -B verify`); `README.md` mínimo.
- **Al terminar:** construir el grafo con `/graphify .` y correr `graphify claude install` (paso A3).
- **Criterio:** compila sin código de negocio; CI en verde en GitHub; `graphify-out/GRAPH_REPORT.md` existe.
- **Verificar:** `mvn -B verify && test -f graphify-out/GRAPH_REPORT.md`

### Paso 2. Lectura segura y detección de tipo
- **Archivos:** `lectura/LectorSeguro.java`, `lectura/MapaLineas.java` (guarda línea y columna de cada elemento usando un parser SAX con `Locator` que construye el DOM), `lectura/DetectorTipo.java`, `resultado/*`, `Validador.java` (solo pasos 1 y 2 del flujo).
- **Pruebas:** XML mal formado → `XML-MAL-FORMADO` con línea; XML con DOCTYPE y entidad externa → `XML-DOCTYPE` sin resolver la entidad; billion laughs → `XML-DOCTYPE` en menos de 1 s; raíz desconocida → `TIPO-NO-SOPORTADO`; las cuatro raíces 4.4 → tipo correcto.
- **Criterio:** todas las pruebas pasan; ningún acceso a red durante las pruebas.
- **Verificar:** `mvn -B -pl core test`

### Paso 3. Validación XSD
- **Archivos:** `xsd/CargadorEsquemas.java` (desde classpath o caché del paso 0, `ACCESS_EXTERNAL_*` vacíos, `LSResourceResolver` para imports internos), `xsd/ValidadorXsd.java`, `xsd/TraductorMensajesXsd.java`.
- **Pruebas:** XML sin un elemento obligatorio → hallazgo `XSD` con línea correcta y mensaje traducido; valor que viola un patrón → mensaje traducido; esquema cargado una sola vez (caché) aunque se valide 1.000 veces.
- **Criterio:** pruebas en verde.
- **Verificar:** `mvn -B -pl core test`

### Paso 4. Generador de comprobantes sintéticos
- **Archivos:** `core/src/test/java/.../casos/GeneradorComprobantes.java` (builder fluido que arma un XML 4.4 válido para 01, 02, 03 y 04 con datos ficticios: cédulas inventadas como `3101000000`, nombres "Empresa Ejemplo S.A.", clave y consecutivo coherentes, líneas con totales correctos), `casos/Mutaciones.java` (funciones que alteran un nodo concreto), y los XML generados en `test/resources/casos/validos/`.
- **Pruebas:** cada XML válido generado pasa el XSD sin hallazgos.
- **Criterio:** 4 XML válidos, uno por tipo, que pasan el XSD.
- **Verificar:** `mvn -B -pl core test -Dtest=GeneradorComprobantesTest`

### Paso 5. Motor de reglas y catálogo
- **Archivos:** `reglas/Regla.java`, `reglas/ContextoValidacion.java`, `reglas/MotorReglas.java`, `reglas/CatalogoReglas.java` (registro de reglas por conjunto), `reglas/ConjuntoReglas.java`, `reglas/ExportadorCatalogo.java`, `resources/reglas/mensajes_es.properties`, `docs/conjuntos-de-reglas.md`.
- **Conjunto vigente:** `4.4-2026-04` (bitácora del Anexo al 22/04/2026; ver `docs/fuentes.md`), no el `4.4-2026-05` que este blueprint usaba como ejemplo. Tiene 42 reglas (`docs/catalogo-reglas.md`). El modelo incluye `origen()` en cada regla y las opciones "sin firma" y tolerancia (ADR 0004); la supresión del error XSD de firma llega en el paso 10.
- **Pruebas:** el motor ejecuta solo reglas del tipo detectado; una regla que lanza excepción produce `INTERNO-<ID>` y no detiene a las demás; el exportador genera JSON válido con todos los campos.
- **Criterio:** pruebas en verde; `core/target/reglas.json` generado en `package`.
- **Verificar:** `mvn -B -pl core package && test -s core/target/reglas.json`

### Paso 6. Reglas de clave y consecutivo
- **Archivos:** `reglas/clave/*` para `CLAVE-DIGITOS`, `CLAVE-PAIS`, `CLAVE-FECHA`, `CLAVE-EMISOR`, `CLAVE-CONSECUTIVO`, `CLAVE-SITUACION`, `CONSEC-TIPO` y `CONSEC-FORMATO` (8 reglas), con mensajes. `CLAVE-LARGO` ya no existe: el XSD valida el largo.
- **Antes de programar:** leer las filas del paso 6 en `docs/catalogo-reglas.md` (estructura de clave y consecutivo ya contrastada con la nota 3 del Anexo) y anotar la referencia y el origen de cada regla.
- **Pruebas:** por regla, un caso inválido generado con `Mutaciones` en `casos/invalidos/<ID>.xml` que dispara esa regla y solo esa; los 4 válidos no la disparan. Los casos se validan con la opción "sin firma" o firmados, para que no aparezca `FIRMA-PRESENTE`.
- **Criterio:** pruebas en verde.
- **Verificar:** `mvn -B -pl core test`

### Paso 7. Reglas de partes y documento
- **Archivos:** `reglas/partes/*` (`IDENT-FORMATO`, `CORREO-FORMATO`, `TELEFONO-FORMATO`), `reglas/documento/*` (`FECHA-FORMATO`, `FECHA-FUTURA`, `CONDICION-VENTA`, `CONDICION-VENTA-13`, `MONEDA-TIPO-CAMBIO`, `CABYS-FORMATO`, `MEDIO-PAGO`, `OTROS-CARGOS`, `REFERENCIA-DATOS`, `VALOR-POSITIVO`) (13 reglas). `RECEPTOR-REQUERIDO`, `REFERENCIA-REQUERIDA` y `REFERENCIA-CODIGO` ya no existen (ver `docs/catalogo-reglas.md` §3).
- **Antes de programar:** leer las filas del paso 7 en `docs/catalogo-reglas.md` (largos de identificación, condición de venta, medios de pago y referencias ya contrastados). Los casos especiales de identificación 05/06 son de segunda versión: aquí solo se valida su formato.
- **Pruebas:** igual que el paso 6.
- **Criterio y verificar:** `mvn -B -pl core test`

### Paso 8. Reglas de cálculo
- **Archivos:** `reglas/calculos/*` (`LINEA-MONTO-TOTAL`, `LINEA-DESCUENTO`, `LINEA-SUBTOTAL`, `LINEA-BASE-IMPONIBLE`, `LINEA-TARIFA-CODIGO`, `LINEA-IMPUESTO`, `LINEA-EXONERACION`, `LINEA-IMPUESTO-NETO`, `LINEA-TOTAL`, `RESUMEN-TOTALES-VENTA`, `RESUMEN-EXONERACION`, `RESUMEN-DESCUENTOS`, `RESUMEN-VENTA-NETA`, `RESUMEN-IMPUESTO`, `RESUMEN-DESGLOSE-IMPUESTO`, `RESUMEN-IMPUESTO-ASUMIDO`, `RESUMEN-OTROS-CARGOS`, `RESUMEN-COMPROBANTE`) (18 reglas), `reglas/calculos/Montos.java` (BigDecimal y `TOLERANCIA` 0,01 configurable, con cita de p.12 y p.14 del Anexo). `LINEA-NUMERO` ya no existe.
- **Antes de programar:** leer las filas del paso 8 en `docs/catalogo-reglas.md` (fórmulas ya contrastadas) y su §7 (tolerancia e interpretación de la exoneración). Los totales se comparan contra los campos de línea tal como vienen. El IVA devuelto es de segunda versión: `RESUMEN-COMPROBANTE` solo lo resta tal como viene.
- **Pruebas:** igual que el paso 6, más casos con varias líneas, descuentos, exoneración, moneda extranjera, impuestos específicos y redondeo en el límite de la tolerancia (dentro y fuera).
- **Criterio y verificar:** `mvn -B -pl core test`

### Paso 9. Prueba de cobertura de reglas
- **Archivos:** `core/src/test/java/.../CoberturaReglasTest.java`.
- **Comportamiento:** para cada regla del catálogo vigente existe `casos/invalidos/<ID>.xml` (salvo `FIRMA-*` y las reglas `XML-*`/`XSD`, que tienen pruebas propias); ese archivo produce un hallazgo con ese id y ningún otro ERROR de regla de negocio; los 4 válidos producen cero hallazgos ERROR. Genera `docs/reglas.md` desde el catálogo y falla si el archivo commiteado difiere (la CI detecta catálogos desactualizados).
- **Criterio:** prueba en verde; agregar una regla sin caso hace fallar la prueba (comprobarlo una vez a mano).
- **Verificar:** `mvn -B -pl core test -Dtest=CoberturaReglasTest`

### Paso 10. Firma y verificación
- **Archivos:** `firma/FirmadorXades.java` (C14N 20010315), `firma/VerificadorFirma.java` (acepta C14N 20010315 y exc-c14n), `firma/PoliticaFirma.java` (identificador y hash de la política, con referencia a `fuentes.md`), `Firmador.java`, reglas `FIRMA-*`, y en `Validador` la supresión del error XSD de `ds:Signature` faltante y la opción "sin firma" (ADR 0004).
- **Antes de programar:** decidir con el autor qué pasa con la firma de relleno de los 4 XML válidos del generador: firmarlos en la prueba con el .p12 generado, o quitarla y validarlos con "sin firma". `CoberturaReglasTest` usa la misma decisión.
- **Pruebas:** firmar un válido con .p12 generado en la prueba → `FIRMA-INTEGRIDAD` y `FIRMA-XADES` sin hallazgos; verificar una firma hecha con exc-c14n → sin hallazgos; alterar un monto después de firmar → `FIRMA-INTEGRIDAD`; quitar `SignaturePolicyIdentifier` → `FIRMA-XADES`; XML sin firma → un solo hallazgo `FIRMA-PRESENTE` (ERROR) y ningún `XSD` por la firma; el mismo XML con "sin firma" → ni `FIRMA-PRESENTE` ni ese error XSD, pero otro error XSD agregado a propósito sí aparece.
- **Criterio:** pruebas en verde; ningún .p12 en el repo (`git ls-files '*.p12'` vacío).
- **Verificar:** `mvn -B -pl core test && test -z "$(git ls-files '*.p12' '*.pfx')"`

### Paso 11. CLI
- **Archivos:** `cli/.../FeCli.java` y comandos `Validar`, `Firmar`, `Verificar`, `Reglas`; plugin `maven-shade-plugin` para `fe.jar`.
- **Pruebas:** códigos de salida 0, 1 y 2; salida JSON igual al `Resultado`; `firmar` lee la clave de `FE_P12_CLAVE` o de consola.
- **Criterio:** `java -jar cli/target/fe.jar validar core/src/test/resources/casos/validos/factura.xml` sale con 0 y uno inválido con 1.
- **Verificar:** `mvn -B -pl cli -am package && java -jar cli/target/fe.jar validar core/src/test/resources/casos/invalidos/CLAVE-FECHA.xml; test $? -eq 1`

### Paso 12. API REST
- **Archivos:** `api/.../ApiApplication.java`, `ValidacionController.java`, `ReglasController.java`, `LimiteUsoFilter.java` (Bucket4j por IP, respetando `X-Forwarded-For` solo del primer salto), `ManejadorErrores.java` (problem+json), `application.yml` (límite de tamaño, CORS, actuator solo `health`, logs sin cuerpo), `Dockerfile` multietapa con usuario sin privilegios, `.env.example`.
- **Pruebas:** MockMvc para cada código de la tabla de la sección 8; prueba que verifica que ningún log contiene una cadena marcada del XML enviado.
- **Criterio:** pruebas en verde; imagen Docker arranca y responde health en local con menos de 300 MB de memoria.
- **Verificar:** `mvn -B -pl api -am verify && docker build -t comprobante-cr-api -f api/Dockerfile . && docker run -d -p 8080:8080 --name cc-api comprobante-cr-api && sleep 20 && curl -fsS localhost:8080/actuator/health && curl -fsS -X POST -H 'Content-Type: application/xml' --data-binary @core/src/test/resources/casos/invalidos/CLAVE-FECHA.xml localhost:8080/v1/validar && docker rm -f cc-api`

### Paso 13. Web: validador
- **Antes de programar:** leer `DESIGN.md` completo y cargar las skills de diseño aprobadas en el paso A (dirección de arte, pulido, animación). Cada componente sigue `DESIGN.md`; no usar estilos por defecto de plantillas ni de librerías de componentes.
- **Archivos:** proyecto Next.js en `web/` (TypeScript, Tailwind 4, App Router), `src/app/page.tsx`, `src/components/EditorXml.tsx`, `ResumenResultado.tsx`, `ListaHallazgos.tsx`, `SelectorEjemplos.tsx`, `src/lib/api.ts`, `src/lib/tipos.ts`, script `prebuild` que copia `core/target/reglas.json` a `src/data/` y los XML de casos a `public/ejemplos/`, cabeceras de seguridad en `next.config.ts`, `.env.example`.
- **Pruebas:** Vitest para `api.ts` (mapeo de errores 413, 429, red); Playwright contra la API local: cargar ejemplo con error de clave, validar, ver el hallazgo `CLAVE-FECHA`, clic y comprobar que la línea queda resaltada.
- **Criterio:** pruebas en verde; `npm run build` sin errores.
- **Verificar:** `cd web && npm ci && npm run lint && npm run test && npm run build`

### Paso 14. Web: catálogo, detalle y acerca
- **Archivos:** `src/app/reglas/page.tsx`, `src/app/reglas/[id]/page.tsx`, `src/app/acerca/page.tsx`, `src/components/TarjetaRegla.tsx`, `src/app/not-found.tsx`.
- **Pruebas:** Playwright: buscar "clave" muestra las reglas `CLAVE-*`; abrir una regla muestra referencia y ejemplo; id inexistente da 404.
- **Criterio:** todas las reglas del catálogo tienen página estática generada.
- **Verificar:** `cd web && npm run build && npx playwright test`

### Paso 15. Revisión de diseño, accesibilidad y responsive
- **Hacer:** revisar con Playwright en 375×812 y 1440×900 las cuatro rutas, capturas en `web/tests/capturas/`; pasar `@axe-core/playwright` sin violaciones serias o críticas; probar navegación completa con teclado en el validador.
- **Revisión anti-IA:** recorrer la sección 3 de `DESIGN.md` pantalla por pantalla y la sección 10 completa (incluida la prueba de la captura). Pasar las skills de dirección de arte y pulido sobre las capturas y aplicar lo que no contradiga `DESIGN.md`. Escribir el resultado en `web/tests/capturas/revision.md`: cada prohibición marcada como cumplida y los cambios hechos.
- **Mostrar las capturas al autor y esperar su visto bueno antes del paso 16.**
- **Criterio:** cero violaciones serias o críticas de axe; capturas sin desbordes; cero incumplimientos de la lista de prohibiciones; visto bueno del autor.
- **Verificar:** `cd web && npx playwright test --grep @a11y`

### Paso 16. Benchmarks y métricas
- **Archivos:** `bench/.../ValidacionBench.java` (JMH: validar factura de 1, 50 y 500 líneas), script `bench/correr.sh`, sección "Métricas" en ambos README con: cantidad de reglas, cantidad de casos de prueba, tiempos p50 y p95, máquina usada.
- **Criterio:** números reales medidos e incluidos en el README con fecha.
- **Verificar:** `mvn -B -pl bench -am package && java -jar bench/target/benchmarks.jar -wi 3 -i 5 -f 1`

### Paso 17. CI completa
- **Archivos:** `ci.yml` con jobs `java` (verify + cobertura de reglas + `docs/reglas.md` sin diferencias), `cli-smoke` (paso 11), `api-docker` (build de la imagen), `web` (lint, test, build, Playwright con la API levantada en el mismo job).
- **Criterio:** todos los jobs en verde en un PR de prueba.
- **Verificar:** `gh run list --limit 1` muestra `success`.

### Paso 18. Despliegue
- **Hacer:** lo de la sección 14.
- **Criterio:** la web pública valida un ejemplo con error de punta a punta.
- **Verificar:** `curl -fsS https://<api>.onrender.com/actuator/health` y abrir `https://<web>.vercel.app`, cargar un ejemplo y validar.

### Paso 19. Publicación en Maven Central y README final
- **Archivos:** `release.yml` (al crear un tag `v*`: firma GPG y publicación con `central-publishing-maven-plugin`; sube `fe.jar` al release de GitHub), metadatos obligatorios en el POM (nombre, descripción, URL, licencia, desarrollador, SCM), `README.md` y `README.es.md` completos (qué es, por qué, demo, instalación Maven, uso de librería y CLI, arquitectura, seguridad, métricas, limitaciones, aviso de no oficial), `CHANGELOG.md`.
- **Requisito de los README (ADR 0004):** en "Limitaciones", decir de forma visible que la firma XAdES-EPES se verificó solo con las pruebas del proyecto y **no se ha probado contra la plataforma de Hacienda**, además de que no se valida la cadena contra la CA del BCCR.
- **Requisito previo del autor:** cuenta en central.sonatype.com con login de GitHub, namespace `io.github.frandercc1234` verificado, token de usuario y llave GPG publicada en un servidor de llaves. Si no está listo, publicar primero solo el release de GitHub y dejar Maven Central para después; el resto del proyecto no depende de esto.
- **Criterio:** `v0.1.0` visible en Maven Central (o release de GitHub con `fe.jar` si Maven Central queda pendiente).
- **Verificar:** `gh release view v0.1.0` y, si aplica, la búsqueda del artefacto en central.sonatype.com.

## 13. Pruebas

| Qué | Cómo | Dónde |
|---|---|---|
| Parser seguro (XXE, DOCTYPE, mal formado) | JUnit con XML maliciosos | `core` |
| XSD | JUnit con mutaciones estructurales | `core` |
| Cada regla de negocio | Un XML inválido por regla que dispara solo esa; los válidos no disparan nada | `core`, `CoberturaReglasTest` |
| Cálculos | Casos con varias líneas, descuentos, exoneración, moneda extranjera y redondeo en el límite de la tolerancia | `core` |
| Firma | Firmar, verificar, alterar después de firmar, quitar política | `core` |
| CLI | Códigos de salida y formato JSON | `cli` |
| API | MockMvc por código de estado; logs sin contenido del XML; límite de uso | `api` |
| Web unitario | Vitest en cliente de API y utilidades | `web` |
| Web extremo a extremo | Playwright: validar ejemplo, saltar a línea, catálogo, 404 | `web` |
| Accesibilidad | axe con Playwright en 375 y 1440 px | `web` |
| Rendimiento | JMH, resultados en README | `bench` |

Cobertura mínima de líneas en `core`: 85 % con JaCoCo; la CI falla por debajo.

## 14. Despliegue

### API en Render
1. En render.com: New → Web Service → conectar el repo `Frandercc1234/comprobante-cr`.
2. Runtime Docker, Dockerfile path `api/Dockerfile`, Docker context `.` (raíz del repo), plan Free, región Oregon.
3. Variables: `CORS_ORIGINS` (temporal `http://localhost:3000`), `LIMITE_POR_MINUTO=30`, `TAMANO_MAXIMO_BYTES=1048576`. `JAVA_TOOL_OPTIONS` no se define en Render: la trae la imagen (`-XX:MaxRAMPercentage=62 -XX:+UseSerialGC`).
4. Health check path: `/actuator/health`.
5. Desplegar y probar `curl -fsS https://<servicio>.onrender.com/actuator/health`.

### Web en Vercel
1. En vercel.com: Add New → Project → importar el repo.
2. Root directory `web`. Framework Next.js.
3. Variable `NEXT_PUBLIC_API_URL=https://<servicio>.onrender.com`.
4. El build necesita `reglas.json` y los ejemplos. Commitear `web/src/data/reglas.json` y `web/public/ejemplos/` (generados por el paso 13 y verificados por la CI para que no queden desactualizados), porque Vercel no corre Maven.
5. Desplegar. Copiar la URL final y ponerla en `CORS_ORIGINS` de Render junto con `http://localhost:3000`. Redesplegar la API.

### Comprobación final
- Abrir la web, cargar "Factura con error de clave", validar y ver `CLAVE-FECHA`.
- Abrir `/reglas` y una regla.
- Revisar en los logs de Render que no aparece contenido del XML.

## 15. Supuestos y riesgos

**Supuestos**
- Los XSD y el Anexo 4.4 son documentos públicos que Hacienda publica para desarrolladores. Se confirma en el paso 0 antes de copiarlos.
- Los XML de prueba son sintéticos, con identificaciones y nombres inventados.
- El nombre del proyecto es `comprobante-cr`.
- La primera validación tras inactividad tarda hasta un minuto por el plan free de Render. Se acepta y la web lo comunica.

**Riesgos**
- **Hacienda cambia la 4.4 otra vez.** Mitigación: conjuntos de reglas versionados, `fuentes.md` con hash y fecha, changelog.
- **Una regla interpreta mal el Anexo.** Mitigación: cada regla cita su fuente, el sitio aclara que es no oficial, y se acepta reporte de errores con plantilla de issue en GitHub.
- **Condiciones de uso que impidan redistribuir los XSD.** Mitigación: descarga en el primer uso con verificación de hash (paso 0).
- **XAdES-EPES con Santuario requiere armar las propiedades a mano.** Mitigación: pruebas de verificación propias; la verificación contra la CA del BCCR queda documentada como fuera de alcance.
- **Proyectos parecidos ya existen (sobre todo en PHP) y hay un validador comercial como API.** Mitigación: el valor está en Java, reglas explicadas con fuente, cobertura demostrable, seguridad y apertura.
- **Maven Central requiere GPG y verificación de namespace.** Mitigación: release de GitHub con `fe.jar` como alternativa inmediata.

## 16. Reglas para el constructor

1. Seguir el orden de la sección 12, empezando por el paso A. No empezar un paso sin que el anterior pase su verificación.
2. Consultar el grafo de Graphify antes de buscar archivos a mano y actualizarlo al terminar cada paso.
3. Usar las skills instaladas en los pasos que indica `docs/skills.md`. No instalar skills nuevas sin aprobación del autor.
4. En la web, `DESIGN.md` manda. Nada que aparezca en su lista de prohibiciones llega a `main`.
5. No agregar funciones fuera del alcance de la sección 2.
6. Ante una diferencia entre este documento y el Anexo oficial, manda el Anexo. Documentar la diferencia en `docs/conjuntos-de-reglas.md`.
7. No inventar reglas, catálogos ni fórmulas. Cada regla cita su fuente en `referencia`.
8. Ningún dato real de contribuyentes en el repo. Solo datos sintéticos.
9. Ningún secreto, `.p12`, `.pfx` ni `.env` en el repo.
10. Código simple y organizado. Sin abstracciones que no se usen. Nombres en español para el dominio, convenciones de Java en el resto.
11. Probar cada paso antes de seguir y no marcar un paso como terminado si sus pruebas fallan.
12. Responder siempre en español.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, run `graphify query "<question>"` before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. Read raw files only for lines the graph or an earlier read already located. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.

## Subagentes
- tareas-rapidas (Haiku): búsquedas, lectura, correr verificaciones, cambios mínimos.
- tareas-normales (Sonnet): implementar pasos y pruebas con criterios claros.
- tareas-dificiles (Opus): arquitectura, seguridad, Stripe, depuración difícil y revisión del diff antes de cada commit.
- Solo la sesión principal hace commits, después de correr la verificación completa.
