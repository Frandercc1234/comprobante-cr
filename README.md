# comprobante-cr

[![CI](https://github.com/Frandercc1234/comprobante-cr/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Frandercc1234/comprobante-cr/actions/workflows/ci.yml)
[![Apache-2.0](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

English | [Español](README.es.md)

Validator and signer for Costa Rica electronic invoices (comprobantes electrónicos), version 4.4. Java library, CLI, REST API and website.

**Unofficial tool: not affiliated with the Ministerio de Hacienda and does not replace its validation.** Read [Limitations](#limitations) before relying on any result.

Demo: <https://comprobante-cr.vercel.app>

![Validator showing four errors, each one linked to its line in the XML (interface in Spanish)](web/tests/capturas/validador-varios-errores-1440x900.png)

## Example output

A synthetic invoice whose key carries a different date ([CLAVE-FECHA.xml](core/src/test/resources/casos/invalidos/CLAVE-FECHA.xml)), validated with the CLI (messages are in Spanish):

```
$ java -jar fe.jar validar CLAVE-FECHA.xml
CLAVE-FECHA.xml: CON ERRORES (errores: 1, advertencias: 0)
  Tipo: FacturaElectronica (01) - conjunto 4.4-2026-04 - 634 ms

  ERROR CLAVE-FECHA  línea 3, columna 10  /FacturaElectronica/Clave
    La clave dice 28/05/26, pero FechaEmision es 10/05/2026.
    Cómo corregir: Genere la clave con la misma fecha de FechaEmision (posiciones 4 a 9 de la clave: día, mes y año).
    Referencia: Anexos y Estructuras 4.4, nota 3, incisos b) a d) (p. 67); campo FechaEmision (p. 19)
```

The same file sent to `POST /v1/validar`:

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

## Contents

- [Example output](#example-output)
- [What it is](#what-it-is)
- [Why](#why)
- [Installation](#installation)
- [Library usage](#library-usage)
- [CLI usage](#cli-usage)
- [REST API](#rest-api)
- [Architecture](#architecture)
- [Security and privacy](#security-and-privacy)
- [Metrics](#metrics)
- [Cold start of the public API](#cold-start-of-the-public-api)
- [Limitations](#limitations)
- [How it was built](#how-it-was-built)
- [Contributing and reporting errors](#contributing-and-reporting-errors)
- [License](#license)

## What it is

A set of tools that checks a version 4.4 electronic voucher XML before it is sent to Hacienda. It validates the structure against the official XSD, applies the business rules of the Anexos y Estructuras, and explains each error in Spanish: what is wrong, where, and how to fix it. It can also sign the XML with XAdES-EPES on your own machine.

Supported documents: 01 (factura), 02 (nota de débito), 03 (nota de crédito) and 04 (tiquete electrónico).

For whom:

- Developers who integrate electronic invoicing into their own systems. They use the Java library, or the CLI in their CI.
- Accountants and technical staff who received a rejection from Hacienda and do not understand why. They use the website.

## Why

Hacienda rejects vouchers with messages that are often unclear, and checking only the XSD misses errors such as a key with the wrong date or totals that do not add up. This project focuses on four things:

1. **Business rules, not only the XSD.** Each rule has an id, cites the note or section of the Anexo it comes from, and carries a message and a fix in Spanish. Rules the project decided on its own are marked as such (`CRITERIO_PROPIO`) and give their reason.
2. **Versioned rule sets.** The current set is `4.4-2026-04`; changes are logged in [docs/conjuntos-de-reglas.md](docs/conjuntos-de-reglas.md).
3. **One synthetic test case per rule.** A test fails if a rule has no case or stops detecting it.
4. **Explicit security and published measurements.** See [Security and privacy](#security-and-privacy) and [Metrics](#metrics).

The rule catalog is in [docs/reglas.md](docs/reglas.md) (generated from the code) and in [docs/catalogo-reglas.md](docs/catalogo-reglas.md) (formulas, Anexo pages and implementation notes). Both are in Spanish.

## Installation

**The library is not published on Maven Central yet.** There are no artifacts to download from Maven Central today. When it is published, the coordinates will be `io.github.frandercc1234:comprobante-cr-core`; until then, do not add that dependency to a project expecting it to resolve.

Requires Java 21 and Maven 3.9 or later to build.

### CLI (`fe.jar`)

Download `fe.jar` from the [v0.1.0 release](https://github.com/Frandercc1234/comprobante-cr/releases/tag/v0.1.0), check it against its [SHA256SUMS](https://github.com/Frandercc1234/comprobante-cr/releases/download/v0.1.0/SHA256SUMS) and run it with Java 21:

```
java -jar fe.jar --version
```

Or build it from source:

```
git clone https://github.com/Frandercc1234/comprobante-cr.git
cd comprobante-cr
mvn -B -pl cli -am package
java -jar cli/target/fe.jar --version
```

### Library, from source

```
mvn -pl core -am install
```

This installs the library in your local Maven repository (`~/.m2`). Then add, using the version that appears in the project's `pom.xml` (currently `0.1.0-SNAPSHOT`):

```xml
<dependency>
  <groupId>io.github.frandercc1234</groupId>
  <artifactId>comprobante-cr-core</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

This only resolves on the machine where you ran `install`.

### Official XSD files

The repository does not include the official XSD files. On first use, the library downloads them from `www.hacienda.go.cr` into `~/.comprobante-cr/xsd/` and checks each file against a SHA-256 hash; if the download fails or a hash does not match, validation stops with an explicit error and never validates against a different schema. The first validation therefore needs network access. Details in [docs/fuentes.md](docs/fuentes.md) and in [ADR 0002](docs/adr/0002-xsd-vigentes-desde-hacienda-go-cr.md). You can also point to a directory with the files downloaded by hand: `--xsd-dir` in the CLI, or the `comprobantecr.xsd.dir` system property in the library.

## Library usage

```java
import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import java.nio.file.Files;
import java.nio.file.Path;

byte[] xml = Files.readAllBytes(Path.of("factura.xml"));

Resultado r = Validador.porDefecto().validar(xml);   // latest rule set
System.out.println(r.valido() + " " + r.tipo() + " " + r.conjuntoReglas());
for (Hallazgo h : r.hallazgos()) {
    System.out.println(h.reglaId() + " " + h.severidad() + ": " + h.mensaje());
    System.out.println("  How to fix: " + h.comoCorregir());
}
```

Validate a draft that is not signed yet, with a different amount tolerance (default `0.01`):

```java
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import java.math.BigDecimal;

OpcionesValidacion opciones = OpcionesValidacion.porDefecto()
        .conExigirFirma(false)
        .conTolerancia(new BigDecimal("0.01"));
Resultado r = Validador.porDefecto().conOpciones(opciones).validar(xml);
```

A specific rule set: `Validador.conConjunto("4.4-2026-04")`.

Sign and verify (the signature is made in your JVM; the `.p12` never leaves your machine):

```java
import io.github.frandercc1234.comprobantecr.Firmador;
import io.github.frandercc1234.comprobantecr.firma.VerificacionFirma;

char[] clave = System.console().readPassword("p12 password: ");
byte[] firmado = Firmador.desdeP12(Path.of("llave.p12"), clave).firmar(xml);
java.util.Arrays.fill(clave, '\0');

VerificacionFirma v = Firmador.verificar(firmado);
System.out.println(v.valida() + " signatures: " + v.firmas());
```

`Firmador.verificar` checks the cryptographic integrity and the XAdES-EPES structure. It does not validate the certificate chain (see [Limitations](#limitations)).

## CLI usage

```
fe validar <archivo.xml>... [--formato texto|json] [--conjunto <id>] [--sin-firma] [--tolerancia <monto>] [--xsd-dir <directorio>]
fe firmar <entrada.xml> --p12 <archivo.p12> [--salida <firmado.xml>]
fe verificar <firmado.xml>
fe reglas [--formato texto|json]
fe --version
```

- `validar` accepts one or more files. `--sin-firma` validates a draft before signing it: it reports neither `FIRMA-PRESENTE` nor the XSD error for a missing signature, and reports everything else. `--tolerancia` changes the amount tolerance (default 0.01). `--xsd-dir` uses the official XSD files from a directory and downloads nothing.
- `firmar` reads the `.p12` password from the `FE_P12_CLAVE` environment variable or asks for it on the console without echo. It is never accepted as a plain-text argument. Without `--salida`, it writes `<entrada>-firmado.xml`.
- `verificar` prints whether the signature verifies. It does not check the certificate chain.
- `reglas` lists the rules of the current set.

Exit codes: `0` valid, `1` there are ERROR findings (or the signature does not verify), `2` usage error or a file that could not be read.

## REST API

Public base URL: `https://comprobante-cr-api.onrender.com` (free plan: see [Cold start](#cold-start-of-the-public-api)). Stateless, no authentication, no database.

| Method and path | Input | Output |
|---|---|---|
| `POST /v1/validar` | Body `application/xml` or `text/xml`, or `multipart/form-data` with a `archivo` field. Optional `?conjunto=4.4-2026-04`. | `Resultado` as JSON. An invalid XML returns 200 with `valido: false`. |
| `GET /v1/reglas` | Optional `?conjunto=` | The rule catalog |
| `GET /v1/conjuntos` | none | Available rule sets |
| `GET /actuator/health` | none | `{"status":"UP"}` |

```
curl -X POST -H 'Content-Type: application/xml' --data-binary @factura.xml \
  'https://comprobante-cr-api.onrender.com/v1/validar'
```

Limits: 1 MB per XML (413 above it), 30 requests per minute per IP (429 with a `Retry-After` header; a large body costs more than one request), 5 seconds maximum validation time (503). Errors use `application/problem+json` and never include XML content. Other statuses: 400 (empty body or unknown rule set), 415 (unsupported content type). The reasoning behind these limits is in [ADR 0005](docs/adr/0005-api-rest.md).

## Architecture

Modules of the Maven multimodule project:

- `core`: validation and signing library (no framework).
- `cli`: the `fe` command (picocli), packaged as `fe.jar`.
- `api`: Spring Boot REST API, no database.
- `bench`: JMH benchmarks.
- `web`: Next.js site (validator, rule catalog, about page).

Validation pipeline in `core`:

```
bytes
  -> secure reading (hardened parser, line and column map)
  -> type detection (01, 02, 03, 04 in 4.4)
  -> XSD validation (official schema for that type)
  -> business rules (42 rules, in id order)
  -> signature checks (FIRMA-PRESENTE, FIRMA-INTEGRIDAD, FIRMA-XADES)
  -> Resultado (valido, tipo, conjuntoReglas, hallazgos, duracionMs)
```

If reading fails or the type is not supported, validation ends there with a single finding. If the XSD reports errors, rules that depend on missing nodes are skipped. A rule that fails unexpectedly produces an `INTERNO-<ID>` warning and does not stop the others. Signing lives in `core/firma` (Apache Santuario plus hand-built XAdES-EPES properties).

## Security and privacy

- **Hardened XML parser:** DOCTYPE is rejected (this blocks XXE and entity-expansion attacks), external entities and XInclude are off, secure processing is on, and external access for DTD and schema is disabled. A document with DOCTYPE produces an `XML-DOCTYPE` finding and is not processed further.
- **Limits:** the library rejects XML larger than 10 MiB by default (`XML-TAMANO`, configurable; [ADR 0003](docs/adr/0003-limite-de-tamano-en-core.md)); the API accepts 1 MB, 30 requests per minute per IP, and 5 seconds per validation.
- **Nothing is stored.** The API processes the XML in memory and discards it; nothing is written to disk or to a database. Logs contain only method, known route, status code, duration and size in bytes: never the body or voucher data. The IP is used in memory for the rate limit and is not logged. The website sends the XML only to this project's API and uses no third-party analytics.
- **The signing key never travels.** The `.p12` file is never uploaded to the API or to the website. Only the library and the CLI sign, on your own machine. The CLI takes the password from the console without echo or from `FE_P12_CLAVE`.
- The official XSD files are verified by SHA-256 before use.

## Metrics

Measured with JMH on 2026-12-15 on an AMD Ryzen 5 4500U laptop (6 cores, 7.4 GB), Windows 11, Eclipse Temurin 21.0.13, under normal use (background processes not isolated). These are **times of the library on that machine, with a warm JVM; they are not times of the public API**, where network and the cold start of the service are added. Signed synthetic invoice, default configuration:

| Detail lines | p50 | p95 |
|---:|---:|---:|
| 1 | 1.76 ms | 2.79 ms |
| 50 | 5.96 ms | 7.83 ms |
| 500 | 51.3 ms | 62.2 ms |

The 500-line figures are the least stable (read them as an order of magnitude). The first validation in a new JVM takes about 290 ms (median). Counts: 42 rules in set `4.4-2026-04`, 43 synthetic test XML files, and 1,002 tests executed by `mvn -B verify` (2026-12-15). Method, full table and how to repeat the measurement: [docs/metricas.md](docs/metricas.md) (Spanish).

## Cold start of the public API

The public API runs on the free plan of Render, which puts the service to sleep after a while without use. **The first validation after inactivity can take up to a minute and a half** (measured: about 80 s for the health check to respond and about 4 s for the first validation). The website sends a warm-up request to the API when it loads, and the screen warns about this wait when you enter. The following validations take milliseconds. See [docs/despliegue.md](docs/despliegue.md).

## Limitations

- **The XAdES-EPES signature was verified only with this project's own tests and has not been tested against the Hacienda platform.**
- **The certificate chain is not validated against the BCCR CA.** Signature verification checks integrity and structure, not who signed.
- **Unofficial tool: it is not affiliated with the Ministerio de Hacienda and does not replace its validation.** A voucher that passes here can still be rejected by Hacienda.
- Only vouchers 01 to 04 and only version 4.4. Purchase (08), export (09), payment receipt (10) and receiver messages are out of scope, as is sending to Hacienda.
- The CAByS code is validated by format only (13 digits), not against the full catalog.
- The rules are interpretations of the Anexos y Estructuras, each with its cited source, and may contain errors. If you find one, please open an issue.
- The official XSD files are not redistributed in this repository: they are downloaded on first use from `www.hacienda.go.cr` and verified with SHA-256 (see [docs/fuentes.md](docs/fuentes.md) and the [ADRs](docs/adr/)). The first validation needs network access.
- Neither this repository nor the website stores the XML files you validate.

## How it was built

The code was written with [Claude Code](https://claude.com/claude-code) as a tool, following the plan in [CLAUDE.md](CLAUDE.md). The author set the scope, made the decisions, reviewed the results and approved progress; a second Claude agent also reviewed changes before commits. Architecture decisions are recorded in the [ADRs](docs/adr/). Every non-signature rule has its own synthetic XML case, and the three signature rules (`FIRMA-*`) have their own tests.

## Contributing and reporting errors

Report wrong or missing rules, false positives and bugs as an issue at <https://github.com/Frandercc1234/comprobante-cr/issues>. Use only synthetic data: do not attach real vouchers or real taxpayer data. When you report a rule, say which part of the Anexo you read and attach a minimal synthetic XML. To work on the code, run `mvn -B verify` (Java 21, Maven 3.9). Changes to the rule set must come with their test case and keep [docs/reglas.md](docs/reglas.md) up to date. Changes to the release are recorded in [CHANGELOG.md](CHANGELOG.md).

## License

Apache-2.0. See [LICENSE](LICENSE).
