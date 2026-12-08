# Graph Report - comprobante-cr  (2026-12-08)

## Corpus Check
- 135 files · ~77,833 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 48 file(s) not represented in the graph (top: .xml 43, (none) 3, .properties 2)
- WARNING: 48 of 183 files seen (26%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1730 nodes · 6103 edges · 74 communities (38 shown, 36 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 682 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `a25610a9`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- Plan y fuentes oficiales
- ReglaBase
- DESIGN.md — dirección visual
- .reemplazarTexto
- FirmaTest
- ADR 0003: Límite de tamaño del XML en core
- .validar
- DescargaYCacheTest
- Módulos Maven
- POM padre
- Verificacion
- EntradaLs
- Catálogo de reglas
- Validador.java
- Recolector
- Regla (interfaz)
- Mensajes
- ReglaDeClave
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- .generar
- java.util.regex.Pattern
- .regla
- io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion
- .codigo
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- LectorSeguro.java
- Descarga de XSD con verificación SHA-256
- Catálogo de reglas contrastado con el Anexo 4.4
- .hijo
- .ejecutar
- ConstructorDom.java
- ValidadorXsd.java
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- ContextoValidacion.java
- .leer
- `4.4-2026-04` (vigente)
- io.github.frandercc1234.comprobantecr.resultado.Ubicacion
- org.junit.jupiter.api.Test
- .evaluar
- org.junit.jupiter.params.ParameterizedTest
- ValidadorTest
- ReglasDocumentoTest
- ReglaDeCalculo
- Mutaciones
- .acotar
- TraductorMensajesXsdTest
- FirmaDePrueba.java
- CoberturaReglasTest
- io.github.frandercc1234.comprobantecr.resultado.TipoComprobante
- Catálogo inicial de reglas de negocio
- Pruebas
- Validador
- VerificadorFirma.java
- TipoComprobante
- ConjuntoReglas
- PoliticaFirma
- set
- ExportadorCatalogoTest
- ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas
- .elCatalogoVigenteExportaSusReglasConTodosLosTextos
- Skills del agente (skills.md)
- ClaveFecha.java
- .ejecutar
- FechaFutura
- .evaluar

## God Nodes (most connected - your core abstractions)
1. `ContextoValidacion` - 77 edges
2. `ReglasCalculoTest` - 68 edges
3. `ReglasDocumentoTest` - 52 edges
4. `FirmaTest` - 50 edges
5. `Catálogo de reglas` - 44 edges
6. `ReglaBase` - 42 edges
7. `GeneradorComprobantes` - 34 edges
8. `GeneradorComprobantesTest` - 33 edges
9. `Validador` - 31 edges
10. `Verificacion` - 30 edges

## Surprising Connections (you probably didn't know these)
- `Consecuencias` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
- `Decisión` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
- `Catálogo de reglas` --references--> `CoberturaReglasTest`  [INFERRED]
  docs/reglas.md → core/src/test/java/io/github/frandercc1234/comprobantecr/CoberturaReglasTest.java
- `Descarga de XSD con verificación SHA-256` --rationale_for--> `CargadorEsquemas`  [INFERRED]
  docs/adr/0001-descarga-de-esquemas-en-primer-uso.md → CLAUDE.md
- `comprobante-cr Blueprint` --references--> `Skills del agente (skills.md)`  [EXTRACTED]
  CLAUDE.md → docs/skills.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Decisión de no redistribuir y descargar XSD verificados** — docs_fuentes_directriz_dm_009_2021, docs_fuentes_ley_6683_art_75, docs_fuentes_no_redistribuir, docs_adr_0001_descarga_de_esquemas_en_primer_uso_adr_0001, docs_adr_0001_descarga_de_esquemas_en_primer_uso_descarga_verificada_sha256 [EXTRACTED 1.00]
- **Flujo de validar: lectura, tipo, XSD, reglas, resultado** — claude_lectorseguro, claude_detectortipo, claude_validadorxsd, claude_motorreglas, claude_resultado [EXTRACTED 1.00]
- **Metáfora de la hoja de revisión en la UI** — design_hoja_de_revision, design_anotacion_hallazgo, design_sello_resultado, design_paleta, design_tipografia [INFERRED 0.85]

## Communities (74 total, 36 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.16
Nodes (13): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Directriz DM-009-2021 (art. 7) (+5 more)

### Community 2 - "ReglaBase"
Cohesion: 0.11
Nodes (8): CondicionVenta, CondicionVentaTrece, FechaFormato, OtrosCargos, Origen, ANEXO, CRITERIO_PROPIO, ReglaBase

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.18
Nodes (12): API REST (/v1/validar, /v1/reglas), ExportadorCatalogo / reglas.json, LimiteUsoFilter (Bucket4j por IP), Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector) (+4 more)

### Community 5 - "FirmaTest"
Cohesion: 0.08
Nodes (5): Algoritmos, FiltroYEnvolturaTest, FirmaArtesanal, FirmaTest, P12

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - ".validar"
Cohesion: 0.08
Nodes (6): LimiteProfundidadTest, LimiteTamanoTest, OpcionesValidacionTest, ValidadorReglasTest, Regla, EsquemasRealesTest

### Community 8 - "DescargaYCacheTest"
Cohesion: 0.07
Nodes (9): CargadorEsquemas, ConjuntoXsd, ArchivoXsd, Descargador, Intento, ConjuntoXsdTest, DescargaYCacheTest, ServidorLocal (+1 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 11 - "Verificacion"
Cohesion: 0.07
Nodes (5): FirmadorXades, VerificacionFirma, VerificadorFirma, Verificacion, Credencial

### Community 14 - "Catálogo de reglas"
Cohesion: 0.05
Nodes (43): CABYS-FORMATO, Catálogo de reglas, CLAVE-CONSECUTIVO, CLAVE-DIGITOS, CLAVE-EMISOR, CLAVE-FECHA, CLAVE-PAIS, CLAVE-SITUACION (+35 more)

### Community 16 - "Recolector"
Cohesion: 0.14
Nodes (3): ValidadorXsd, LimiteAlcanzado, Recolector

### Community 17 - "Regla (interfaz)"
Cohesion: 0.24
Nodes (10): ContextoValidacion, DetectorTipo, Hallazgo, MotorReglas, Regla (interfaz), Resultado, TipoComprobante (01-04), Validador (fachada pública) (+2 more)

### Community 19 - "Mensajes"
Cohesion: 0.25
Nodes (6): Hallazgo, Mensajes, Severidad, ADVERTENCIA, ERROR, Ubicacion

### Community 20 - "ReglaDeClave"
Cohesion: 0.10
Nodes (7): ClaveConsecutivo, ClaveDigitos, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo, ReglaDeClave

### Community 21 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

### Community 22 - ".generar"
Cohesion: 0.06
Nodes (9): GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, LineaCaso, Componente, Descuento (+1 more)

### Community 23 - "java.util.regex.Pattern"
Cohesion: 0.11
Nodes (9): ClaveEmisor, CabysFormato, MonedaTipoCambio, ReferenciaDatos, Numeros, CorreoFormato, IdentificacionFormato, Formato (+1 more)

### Community 25 - "io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion"
Cohesion: 0.14
Nodes (11): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Clase, MERCANCIA, SERVICIO (+3 more)

### Community 26 - ".codigo"
Cohesion: 0.31
Nodes (6): ResumenDesgloseImpuesto, Aporte, Declarado, Lectura, Par, Uso

### Community 28 - "LectorSeguro.java"
Cohesion: 0.13
Nodes (3): LectorSeguro, DoctypeEncontrado, DefaultHandler2

### Community 29 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.33
Nodes (6): CargadorEsquemas, ValidadorXsd, Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 31 - "Catálogo de reglas contrastado con el Anexo 4.4"
Cohesion: 0.13
Nodes (15): 1. Cómo leer este documento, 2. Reglas del conjunto `4.4-2026-04`, 3. Reglas eliminadas, 4. Reglas nuevas respecto al blueprint, 5. Segunda versión, 6. Discrepancias entre Anexo, XSD y `fuentes.md`, 7. Tolerancia e interpretación de la exoneración, Catálogo de reglas contrastado con el Anexo 4.4 (+7 more)

### Community 32 - ".hijo"
Cohesion: 0.11
Nodes (6): LineaDescuento, LineaExoneracion, LineaImpuesto, Linea, LineaMontoTotal, LineaTotal

### Community 33 - ".ejecutar"
Cohesion: 0.14
Nodes (4): ContextoValidacionTest, MotorReglasTest, ReglaRota, ReglaDePrueba

### Community 40 - ".leer"
Cohesion: 0.21
Nodes (3): Lectura, ConstructorDomTest, MapaLineasTest

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.29
Nodes (7): `4.4-2026-04` (vigente), Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 48 - "ReglaDeCalculo"
Cohesion: 0.10
Nodes (8): LineaImpuestoNeto, LineaSubtotal, LineaTarifaCodigo, Montos, ReglaDeCalculo, ResumenComprobante, ResumenImpuestoAsumido, ResumenVentaNeta

### Community 49 - "Mutaciones"
Cohesion: 0.12
Nodes (3): Mutaciones, Abierto, Elemento

### Community 50 - ".acotar"
Cohesion: 0.18
Nodes (5): ResumenOtrosCargos, ResumenTotalesVenta, Nombres, Rango, Suma

### Community 53 - "FirmaDePrueba.java"
Cohesion: 0.10
Nodes (3): FirmaException, Firmador, FirmaDePrueba

### Community 56 - "Catálogo inicial de reglas de negocio"
Cohesion: 0.20
Nodes (9): Catálogo inicial de reglas de negocio, CLI fe, CoberturaReglasTest, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), GeneradorComprobantes y Mutaciones, Anexos y Estructuras 4.4, Conjunto de reglas 4.4-2026-04 (+1 more)

### Community 58 - "Validador"
Cohesion: 0.19
Nodes (3): OpcionesValidacion, Resultado, Validador

### Community 59 - "VerificadorFirma.java"
Cohesion: 0.10
Nodes (4): FirmaIntegridad, FirmaPresente, FirmaXades, ReglaDeFirma

### Community 62 - "TipoComprobante"
Cohesion: 0.20
Nodes (7): DetectorTipo, Deteccion, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE

### Community 63 - "ConjuntoReglas"
Cohesion: 0.25
Nodes (3): CatalogoReglas, ConjuntoReglas, CatalogoReglasTest

### Community 67 - "ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas"
Cohesion: 0.22
Nodes (6): ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas, Cambios respecto al blueprint, Consecuencias, Contexto, Decisión, Conjuntos de reglas

### Community 69 - "Skills del agente (skills.md)"
Cohesion: 0.25
Nodes (8): LectorSeguro (parser XML endurecido), Lista de prohibiciones (señales de diseño IA), design-taste-frontend (descartada), Skill find-skills, Skills Java/Spring (java-junit, java-springboot, spring-boot-testing), Skill security-review, Skills del agente (skills.md), Skills web (next-best-practices, accessibility, playwright-best-practices)

## Knowledge Gaps
- **34 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `ADVERTENCIA`, `ERROR`, `ANEXO`, `CRITERIO_PROPIO` (+29 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 330 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas`, `CoberturaReglasTest`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `ADVERTENCIA`, `ERROR` to the rest of the system?**
  _34 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `CoberturaReglasTest` to `Validador`, `org.junit.jupiter.params.ParameterizedTest`, `Catálogo de reglas`, `CoberturaReglasTest.java`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Should `ReglaBase` be split into smaller, more focused modules?**
  _Cohesion score 0.11333333333333333 - nodes in this community are weakly interconnected._
- **Why does `Fuentes oficiales (fuentes.md)` connect `Plan y fuentes oficiales` to `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `FirmaTest` be split into smaller, more focused modules?**
  _Cohesion score 0.0820476858345021 - nodes in this community are weakly interconnected._