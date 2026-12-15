# comprobante-cr

[![CI](https://github.com/Frandercc1234/comprobante-cr/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Frandercc1234/comprobante-cr/actions/workflows/ci.yml)
[![Apache-2.0](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

[English](README.md) | Español

Validador y firmador de comprobantes electrónicos de Costa Rica, versión 4.4. Librería Java, CLI, API REST y sitio web.

**Herramienta no oficial: no está afiliada al Ministerio de Hacienda y no reemplaza su validación.** Lea las [limitaciones](#limitaciones) antes de confiar en un resultado.

Demo: <https://comprobante-cr.vercel.app>

![Validador con cuatro errores, cada uno unido a su línea del XML](web/tests/capturas/validador-varios-errores-1440x900.png)

## Ejemplo de salida

Una factura sintética cuya clave lleva otra fecha ([CLAVE-FECHA.xml](core/src/test/resources/casos/invalidos/CLAVE-FECHA.xml)), validada con la CLI:

```
$ java -jar fe.jar validar CLAVE-FECHA.xml
CLAVE-FECHA.xml: CON ERRORES (errores: 1, advertencias: 0)
  Tipo: FacturaElectronica (01) - conjunto 4.4-2026-04 - 634 ms

  ERROR CLAVE-FECHA  línea 3, columna 10  /FacturaElectronica/Clave
    La clave dice 28/05/26, pero FechaEmision es 10/05/2026.
    Cómo corregir: Genere la clave con la misma fecha de FechaEmision (posiciones 4 a 9 de la clave: día, mes y año).
    Referencia: Anexos y Estructuras 4.4, nota 3, incisos b) a d) (p. 67); campo FechaEmision (p. 19)
```

El mismo archivo enviado a `POST /v1/validar`:

```json
{
  "valido": false,
  "tipo": "FACTURA",
  "version": "4.4",
  "conjuntoReglas": "4.4-2026-04",
  "sinFirma": false,
  "hallazgos": [
    {
      "reglaId": "CLAVE-FECHA",
      "severidad": "ERROR",
      "ubicacion": { "xpath": "/FacturaElectronica/Clave", "linea": 3, "columna": 10 },
      "mensaje": "La clave dice 28/05/26, pero FechaEmision es 10/05/2026.",
      "comoCorregir": "Genere la clave con la misma fecha de FechaEmision (posiciones 4 a 9 de la clave: día, mes y año).",
      "referencia": "Anexos y Estructuras 4.4, nota 3, incisos b) a d) (p. 67); campo FechaEmision (p. 19)"
    }
  ],
  "duracionMs": 288
}
```

## Contenido

- [Ejemplo de salida](#ejemplo-de-salida)
- [Qué es](#qué-es)
- [Por qué](#por-qué)
- [Instalación](#instalación)
- [Uso de la librería](#uso-de-la-librería)
- [Uso de la CLI](#uso-de-la-cli)
- [API REST](#api-rest)
- [Arquitectura](#arquitectura)
- [Seguridad y privacidad](#seguridad-y-privacidad)
- [Métricas](#métricas)
- [Arranque en frío de la API pública](#arranque-en-frío-de-la-api-pública)
- [Limitaciones](#limitaciones)
- [Cómo se construyó](#cómo-se-construyó)
- [Contribuir y reportar errores](#contribuir-y-reportar-errores)
- [Licencia](#licencia)

## Qué es

Un conjunto de herramientas que revisa un XML de comprobante electrónico 4.4 antes de enviarlo a Hacienda. Valida la estructura contra el XSD oficial, aplica las reglas de negocio de los Anexos y Estructuras y explica cada error en español: qué está mal, dónde y cómo corregirlo. También puede firmar el XML con XAdES-EPES en su propia máquina.

Comprobantes soportados: 01 (factura), 02 (nota de débito), 03 (nota de crédito) y 04 (tiquete electrónico).

Para quién:

- Desarrolladores que integran facturación electrónica en sistemas propios. Usan la librería Java, o la CLI en su CI.
- Contadores y personas técnicas que recibieron un rechazo de Hacienda y no entienden por qué. Usan el sitio web.

## Por qué

Hacienda rechaza comprobantes con mensajes que a menudo no son claros, y validar solo contra el XSD no detecta errores como una clave con la fecha equivocada o totales que no cuadran. Este proyecto se concentra en cuatro puntos:

1. **Reglas de negocio, no solo XSD.** Cada regla tiene un id, cita la nota o sección del Anexo de donde sale y trae un mensaje y una corrección en español. Las reglas que el proyecto decidió por su cuenta se marcan como tales (`CRITERIO_PROPIO`) y dan su razón.
2. **Conjuntos de reglas versionados.** El vigente es `4.4-2026-04`; los cambios se registran en [docs/conjuntos-de-reglas.md](docs/conjuntos-de-reglas.md).
3. **Un caso de prueba sintético por regla.** Una prueba falla si una regla no tiene caso o deja de detectarlo.
4. **Seguridad explícita y mediciones publicadas.** Vea [Seguridad y privacidad](#seguridad-y-privacidad) y [Métricas](#métricas).

El catálogo de reglas está en [docs/reglas.md](docs/reglas.md) (generado desde el código) y en [docs/catalogo-reglas.md](docs/catalogo-reglas.md) (fórmulas, páginas del Anexo y notas de implementación).

## Instalación

**La librería todavía no está publicada en Maven Central.** Hoy no hay artefactos que descargar de Maven Central. Cuando se publique, las coordenadas serán `io.github.frandercc1234:comprobante-cr-core`; mientras tanto, no agregue esa dependencia a un proyecto esperando que se resuelva.

Para compilar se requiere Java 21 y Maven 3.9 o superior.

### CLI (`fe.jar`)

Descargue `fe.jar` del [release v0.1.0](https://github.com/Frandercc1234/comprobante-cr/releases/tag/v0.1.0), compruébelo con su [SHA256SUMS](https://github.com/Frandercc1234/comprobante-cr/releases/download/v0.1.0/SHA256SUMS) y ejecútelo con Java 21:

```
java -jar fe.jar --version
```

O compílelo desde el código fuente:

```
git clone https://github.com/Frandercc1234/comprobante-cr.git
cd comprobante-cr
mvn -B -pl cli -am package
java -jar cli/target/fe.jar --version
```

### Librería, desde el código fuente

```
mvn -pl core -am install
```

Esto instala la librería en su repositorio Maven local (`~/.m2`). Después agregue, con la versión que figura en el `pom.xml` del proyecto (hoy `0.1.0-SNAPSHOT`):

```xml
<dependency>
  <groupId>io.github.frandercc1234</groupId>
  <artifactId>comprobante-cr-core</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Solo se resuelve en la máquina donde corrió `install`.

### XSD oficiales

El repositorio no incluye los XSD oficiales. En el primer uso, la librería los descarga de `www.hacienda.go.cr` a `~/.comprobante-cr/xsd/` y verifica cada archivo con un hash SHA-256; si la descarga falla o un hash no coincide, la validación termina con un error explícito y nunca valida con otro esquema. Por eso la primera validación necesita red. Detalle en [docs/fuentes.md](docs/fuentes.md) y en el [ADR 0002](docs/adr/0002-xsd-vigentes-desde-hacienda-go-cr.md). También puede indicar un directorio con los archivos descargados a mano: `--xsd-dir` en la CLI, o la propiedad de sistema `comprobantecr.xsd.dir` en la librería.

## Uso de la librería

```java
import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import java.nio.file.Files;
import java.nio.file.Path;

byte[] xml = Files.readAllBytes(Path.of("factura.xml"));

Resultado r = Validador.porDefecto().validar(xml);   // conjunto de reglas más reciente
System.out.println(r.valido() + " " + r.tipo() + " " + r.conjuntoReglas());
for (Hallazgo h : r.hallazgos()) {
    System.out.println(h.reglaId() + " " + h.severidad() + ": " + h.mensaje());
    System.out.println("  Cómo corregir: " + h.comoCorregir());
}
```

Validar un borrador que todavía no está firmado, con otra tolerancia de montos (por defecto `0.01`):

```java
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import java.math.BigDecimal;

OpcionesValidacion opciones = OpcionesValidacion.porDefecto()
        .conExigirFirma(false)
        .conTolerancia(new BigDecimal("0.01"));
Resultado r = Validador.porDefecto().conOpciones(opciones).validar(xml);
```

Un conjunto de reglas específico: `Validador.conConjunto("4.4-2026-04")`.

Firmar y verificar (la firma se hace en su JVM; el `.p12` no sale de su máquina):

```java
import io.github.frandercc1234.comprobantecr.Firmador;
import io.github.frandercc1234.comprobantecr.firma.VerificacionFirma;

char[] clave = System.console().readPassword("Clave del p12: ");
byte[] firmado = Firmador.desdeP12(Path.of("llave.p12"), clave).firmar(xml);
java.util.Arrays.fill(clave, '\0');

VerificacionFirma v = Firmador.verificar(firmado);
System.out.println(v.valida() + " firmas: " + v.firmas());
```

`Firmador.verificar` revisa la integridad criptográfica y la estructura XAdES-EPES. No valida la cadena del certificado (vea las [limitaciones](#limitaciones)).

## Uso de la CLI

```
fe validar <archivo.xml>... [--formato texto|json] [--conjunto <id>] [--sin-firma] [--tolerancia <monto>] [--xsd-dir <directorio>]
fe firmar <entrada.xml> --p12 <archivo.p12> [--salida <firmado.xml>]
fe verificar <firmado.xml>
fe reglas [--formato texto|json]
fe --version
```

- `validar` acepta uno o más archivos. `--sin-firma` valida un borrador antes de firmarlo: no reporta `FIRMA-PRESENTE` ni el error XSD de firma faltante, y reporta todo lo demás. `--tolerancia` cambia la tolerancia de montos (por defecto 0.01). `--xsd-dir` usa los XSD oficiales de un directorio y no descarga nada.
- `firmar` toma la clave del `.p12` de la variable de entorno `FE_P12_CLAVE` o la pide por consola sin eco. Nunca se acepta como argumento en texto plano. Sin `--salida`, escribe `<entrada>-firmado.xml`.
- `verificar` informa si la firma verifica. No revisa la cadena del certificado.
- `reglas` lista las reglas del conjunto vigente.

Códigos de salida: `0` válido, `1` hay hallazgos ERROR (o la firma no verifica), `2` error de uso o de lectura de archivo.

## API REST

URL pública: `https://comprobante-cr-api.onrender.com` (plan gratuito: vea el [arranque en frío](#arranque-en-frío-de-la-api-pública)). Sin estado, sin autenticación, sin base de datos.

| Método y ruta | Entrada | Salida |
|---|---|---|
| `POST /v1/validar` | Cuerpo `application/xml` o `text/xml`, o `multipart/form-data` con un campo `archivo`. Parámetro opcional `?conjunto=4.4-2026-04`. | `Resultado` en JSON. Un XML inválido devuelve 200 con `valido: false`. |
| `GET /v1/reglas` | `?conjunto=` opcional | El catálogo de reglas |
| `GET /v1/conjuntos` | ninguna | Conjuntos de reglas disponibles |
| `GET /actuator/health` | ninguna | `{"status":"UP"}` |

```
curl -X POST -H 'Content-Type: application/xml' --data-binary @factura.xml \
  'https://comprobante-cr-api.onrender.com/v1/validar'
```

Límites: 1 MB por XML (413 si lo supera), 30 solicitudes por minuto por IP (429 con la cabecera `Retry-After`; un cuerpo grande cuesta más de una solicitud) y 5 segundos como máximo de validación (503). Los errores usan `application/problem+json` y nunca incluyen contenido del XML. Otros códigos: 400 (cuerpo vacío o conjunto inexistente) y 415 (tipo de contenido no soportado). El razonamiento de estos límites está en el [ADR 0005](docs/adr/0005-api-rest.md).

## Arquitectura

Módulos del proyecto Maven multimódulo:

- `core`: librería de validación y firma (sin framework).
- `cli`: el comando `fe` (picocli), empaquetado como `fe.jar`.
- `api`: API REST con Spring Boot, sin base de datos.
- `bench`: benchmarks JMH.
- `web`: sitio Next.js (validador, catálogo de reglas, página de información).

Flujo de validación en `core`:

```
bytes
  -> lectura segura (parser endurecido, mapa de líneas y columnas)
  -> detección de tipo (01, 02, 03, 04 en 4.4)
  -> validación XSD (esquema oficial de ese tipo)
  -> reglas de negocio (42 reglas, en orden de id)
  -> reglas de firma (FIRMA-PRESENTE, FIRMA-INTEGRIDAD, FIRMA-XADES)
  -> Resultado (valido, tipo, conjuntoReglas, hallazgos, duracionMs)
```

Si la lectura falla o el tipo no es soportado, la validación termina ahí con un solo hallazgo. Si el XSD reporta errores, se omiten las reglas que dependen de nodos ausentes. Una regla que falla de forma inesperada produce una advertencia `INTERNO-<ID>` y no detiene a las demás. La firma está en `core/firma` (Apache Santuario más las propiedades XAdES-EPES armadas a mano).

## Seguridad y privacidad

- **Parser XML endurecido:** se rechaza el DOCTYPE (esto bloquea XXE y la expansión de entidades), las entidades externas y XInclude están apagados, el procesamiento seguro está activo y el acceso externo a DTD y esquemas está deshabilitado. Un documento con DOCTYPE produce un hallazgo `XML-DOCTYPE` y no se procesa más.
- **Límites:** la librería rechaza por defecto un XML de más de 10 MiB (`XML-TAMANO`, configurable; [ADR 0003](docs/adr/0003-limite-de-tamano-en-core.md)); la API acepta 1 MB, 30 solicitudes por minuto por IP y 5 segundos por validación.
- **Nada se guarda.** La API procesa el XML en memoria y lo descarta; no escribe nada en disco ni en una base de datos. Los logs contienen solo método, ruta conocida, código de estado, duración y tamaño en bytes: nunca el cuerpo ni datos del comprobante. La IP se usa en memoria para el límite de uso y no se registra. El sitio envía el XML solo a la API de este proyecto y no usa analítica de terceros.
- **La llave de firma no viaja.** El archivo `.p12` nunca se sube a la API ni al sitio web. Solo la librería y la CLI firman, en su propia máquina. La CLI toma la clave por consola sin eco o de `FE_P12_CLAVE`.
- Los XSD oficiales se verifican con SHA-256 antes de usarse.

## Métricas

Medidas con JMH el 2026-12-15 en una portátil AMD Ryzen 5 4500U (6 núcleos, 7,4 GB), Windows 11, Eclipse Temurin 21.0.13, en uso normal (sin aislar procesos de fondo). **Son tiempos de la librería en esa máquina, con la JVM ya calentada; no son tiempos de la API pública**, a los que se suman la red y el arranque en frío del servicio. Factura sintética firmada, configuración por defecto:

| Líneas de detalle | p50 | p95 |
|---:|---:|---:|
| 1 | 1,76 ms | 2,79 ms |
| 50 | 5,96 ms | 7,83 ms |
| 500 | 51,3 ms | 62,2 ms |

Las cifras de 500 líneas son las menos estables (tómelas como orden de magnitud). La primera validación en una JVM nueva tarda unos 290 ms (mediana). Cantidades: 42 reglas en el conjunto `4.4-2026-04`, 43 XML sintéticos de prueba y 1 002 pruebas ejecutadas por `mvn -B verify` (2026-12-15). Método, tabla completa y cómo repetir la medición: [docs/metricas.md](docs/metricas.md).

## Arranque en frío de la API pública

La API pública corre en el plan gratuito de Render, que duerme el servicio tras un rato sin uso. **La primera validación tras inactividad puede tardar hasta un minuto y medio** (medido: unos 80 s hasta que responde el health y unos 4 s la primera validación). El sitio envía una petición de calentamiento a la API al cargar, y la pantalla avisa de esta espera al entrar. Las validaciones siguientes tardan milisegundos. Vea [docs/despliegue.md](docs/despliegue.md).

## Limitaciones

- **La firma XAdES-EPES se verificó solo con las pruebas propias del proyecto y no se ha probado contra la plataforma de Hacienda.**
- **No se valida la cadena del certificado contra la CA del BCCR.** La verificación de la firma revisa integridad y estructura, no quién firmó.
- **Herramienta no oficial: no está afiliada al Ministerio de Hacienda y no reemplaza su validación.** Un comprobante que pasa aquí todavía puede ser rechazado por Hacienda.
- Solo comprobantes 01 a 04 y solo versión 4.4. Quedan fuera compra (08), exportación (09), recibo electrónico de pago (10), los mensajes del receptor y el envío a Hacienda.
- El CAByS solo se valida por formato (13 dígitos), no contra el catálogo completo.
- Las reglas son interpretaciones de los Anexos y Estructuras, cada una con su fuente citada, y pueden tener errores. Si encuentra uno, abra un issue.
- Los XSD oficiales no se redistribuyen en este repositorio: se descargan en el primer uso desde `www.hacienda.go.cr` y se verifican con SHA-256 (vea [docs/fuentes.md](docs/fuentes.md) y los [ADR](docs/adr/)). La primera validación necesita red.
- Ni este repositorio ni el sitio web guardan los XML que usted valida.

## Cómo se construyó

El código se escribió con [Claude Code](https://claude.com/claude-code) como herramienta, a partir del plan en [CLAUDE.md](CLAUDE.md). El autor definió el alcance, tomó las decisiones, revisó los resultados y aprobó el avance; además, otro agente de Claude revisaba los cambios antes de los commits. Las decisiones de arquitectura están en los [ADR](docs/adr/). Cada regla que no es de firma tiene su caso XML sintético, y las tres de firma (`FIRMA-*`) tienen pruebas propias.

## Contribuir y reportar errores

Reporte reglas equivocadas o faltantes, falsos positivos y fallos como un issue en <https://github.com/Frandercc1234/comprobante-cr/issues>. Use solo datos sintéticos: no adjunte comprobantes reales ni datos reales de contribuyentes. Al reportar una regla, indique qué parte del Anexo leyó y adjunte un XML sintético mínimo. Para trabajar en el código, ejecute `mvn -B verify` (Java 21, Maven 3.9). Un cambio en el conjunto de reglas debe traer su caso de prueba y mantener al día [docs/reglas.md](docs/reglas.md). Los cambios por versión se registran en [CHANGELOG.md](CHANGELOG.md).

## Licencia

Apache-2.0. Vea [LICENSE](LICENSE).
