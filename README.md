# comprobante-cr

Validator and signer for Costa Rica electronic invoices (comprobantes electrónicos), version 4.4. Java library, CLI, REST API and website.

**Unofficial tool.** Not affiliated with the Ministerio de Hacienda and does not replace its validation.

Status: early development. Nothing is usable yet.

## Build

Requires Java 21 and Maven 3.9 or later.

```
mvn -B verify
```

## Metrics

Validating a signed invoice with the full rule set takes a median of 1.8 ms (1 line), 6.0 ms (50 lines) and 51 ms (500 lines), and 62 ms at p95 for 500 lines (the noisiest size: read it as an order of magnitude). The set `4.4-2026-04` has 42 rules and 43 synthetic test documents. Measured with JMH on 2026-12-15 on a mid-range laptop, with a warm JVM; the first validation in a new JVM takes about 290 ms; machine, method and full table in [docs/metricas.md](docs/metricas.md) (Spanish).

## License

Apache-2.0. See [LICENSE](LICENSE).
