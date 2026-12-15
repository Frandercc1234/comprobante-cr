# Changelog

All notable changes to this project are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[Semantic Versioning](https://semver.org/).

Rule sets are versioned separately from the library (for example `4.4-2026-04`); see
`docs/conjuntos-de-reglas.md` for their own changelog.

## [0.1.0] - 2026-12-15

First release. Unofficial tool: it is not affiliated with the Ministerio de Hacienda of Costa Rica and does not
replace its validation.

### Added

- **core library** (Java 21):
  - Hardened XML reading: DOCTYPE and external entities are rejected (XXE and entity-expansion protection),
    namespace-aware parsing, and line and column tracking for every element.
  - Detection of the voucher type (01 invoice, 02 debit note, 03 credit note, 04 ticket) for version 4.4.
  - Structural validation against the official 4.4 XSD, with errors reported at line and column and the common
    parser messages translated to Spanish. The XSD files are not redistributed in this repository: they are
    downloaded from the official site and verified by SHA-256 (see `docs/fuentes.md`).
  - Business-rule engine with the rule set `4.4-2026-04`: 42 rules, each with an id, its source in the Annexes
    and Structures document (or marked as the project's own criterion), and a message and a fix in Spanish.
    Every rule has a synthetic test case, and a test fails if a rule has none.
  - XAdES-EPES signing with a PKCS#12 file and signature verification (integrity and XAdES structure; the
    certificate chain is not validated).
  - Options to validate an unsigned draft and to change the amount tolerance.
- **CLI `fe`**: `validar`, `firmar`, `verificar` and `reglas` commands, text and JSON output, and exit codes
  0 (valid), 1 (errors found) and 2 (usage or file error). Distributed as the executable `fe.jar` in the GitHub
  release, with its `SHA256SUMS`.
- **REST API** (Spring Boot, stateless): `POST /v1/validar`, `GET /v1/reglas`, `GET /v1/conjuntos` and the
  health endpoint. 1 MB body limit, per-IP rate limit, 5 second validation timeout, `application/problem+json`
  errors, and logs that never contain the XML. Docker image included.
- **Website** (Next.js): validator with XML editor, rule catalog and rule detail pages generated at build
  time, and an "about" page. Spanish interface. Nothing is stored.
- JMH benchmarks and published measurements (`docs/metricas.md`).
- Continuous integration: build and tests with an 85 % line-coverage minimum for `core`, rule-catalog
  consistency check, CLI smoke test, API image test and web tests (Playwright, axe).

### Known limitations

- Not published to Maven Central yet: this release provides `fe.jar` only.
- The XAdES-EPES signature was verified only with this project's own tests. It has **not** been tested against
  the Ministerio de Hacienda platform, and the certificate chain is not validated against the BCCR certificate
  authority.
- Only voucher types 01, 02, 03 and 04 are supported. Purchase (08), export (09), payment receipt (10),
  receiver messages, sending to Hacienda and PDF generation are out of scope.
- CAByS codes are checked for format only, not against the full catalog.
- The rules are this project's reading of the Annexes and may differ from Hacienda's own validation; the
  exoneration split in the invoice summary is reported as a warning for that reason. Planned for a later
  version: returned VAT, mandatory CAByS in notes and the special cases of identification types 05 and 06.

[0.1.0]: https://github.com/Frandercc1234/comprobante-cr/releases/tag/v0.1.0
