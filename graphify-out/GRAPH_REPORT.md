# Graph Report - comprobante-cr  (2026-12-08)

## Corpus Check
- 148 files · ~83,193 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 49 file(s) not represented in the graph (top: .xml 43, (none) 3, .properties 3)
- WARNING: 49 of 197 files seen (25%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1884 nodes · 6551 edges · 67 communities (33 shown, 34 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 699 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `a0307af5`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- Plan y fuentes oficiales
- .hallazgo
- DESIGN.md — dirección visual
- .reemplazarTexto
- FirmaTest
- ADR 0003: Límite de tamaño del XML en core
- .validar
- DescargaYCacheTest
- Módulos Maven
- POM padre
- Verificacion
- ReglasCalculoTest.java
- FeCliTest
- Catálogo de reglas
- Validador.java
- Recolector
- Regla (interfaz)
- .generar
- Mensajes
- FeCli
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- LineaCaso
- Entorno
- .limpiar
- ReglaDeCalculo
- .codigo
- ContextoValidacion
- LectorSeguro.java
- Descarga de XSD con verificación SHA-256
- list
- Catálogo de reglas contrastado con el Anexo 4.4
- Firmador.java
- .ejecutar
- ConstructorDom.java
- Firmar.java
- FirmaTest.java
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- org.xml.sax.SAXException
- .leer
- `4.4-2026-04` (vigente)
- io.github.frandercc1234.comprobantecr.resultado.Ubicacion
- org.junit.jupiter.api.Test
- EntradaLs
- org.junit.jupiter.params.ParameterizedTest
- ValidadorTest
- org.w3c.dom.Element
- Mutaciones
- .acotar
- TraductorMensajesXsdTest
- Calculada
- io.github.frandercc1234.comprobantecr.resultado.TipoComprobante
- Skills del agente (skills.md)
- .validar
- .decimal
- ErrorDeUso
- GeneradorComprobantesTest
- Formato
- PoliticaFirma

## God Nodes (most connected - your core abstractions)
1. `ContextoValidacion` - 75 edges
2. `ReglasCalculoTest` - 68 edges
3. `ReglasDocumentoTest` - 52 edges
4. `FirmaTest` - 50 edges
5. `Catálogo de reglas` - 44 edges
6. `ReglaBase` - 42 edges
7. `FeCliTest` - 34 edges
8. `GeneradorComprobantes` - 34 edges
9. `Validador` - 33 edges
10. `GeneradorComprobantesTest` - 33 edges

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

## Communities (67 total, 34 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.13
Nodes (13): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Directriz DM-009-2021 (art. 7) (+5 more)

### Community 2 - ".hallazgo"
Cohesion: 0.06
Nodes (8): CondicionVentaTrece, FechaFormato, FechaFutura, FechaHora, OtrosCargos, ValorPositivo, IdentificacionFormato, Formato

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
Cohesion: 0.09
Nodes (6): Validador, LimiteProfundidadTest, LimiteTamanoTest, OpcionesValidacionTest, ValidadorReglasTest, EsquemasRealesTest

### Community 8 - "DescargaYCacheTest"
Cohesion: 0.07
Nodes (9): CargadorEsquemas, ConjuntoXsd, ArchivoXsd, Descargador, Intento, ConjuntoXsdTest, DescargaYCacheTest, ServidorLocal (+1 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 11 - "Verificacion"
Cohesion: 0.06
Nodes (8): FirmadorXades, VerificacionFirma, VerificadorFirma, Verificacion, FirmaIntegridad, FirmaXades, ReglaDeFirma, Credencial

### Community 14 - "Catálogo de reglas"
Cohesion: 0.05
Nodes (43): CABYS-FORMATO, Catálogo de reglas, CLAVE-CONSECUTIVO, CLAVE-DIGITOS, CLAVE-EMISOR, CLAVE-FECHA, CLAVE-PAIS, CLAVE-SITUACION (+35 more)

### Community 17 - "Regla (interfaz)"
Cohesion: 0.12
Nodes (19): Catálogo inicial de reglas de negocio, CLI fe, CoberturaReglasTest, ContextoValidacion, DetectorTipo, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), GeneradorComprobantes y Mutaciones (+11 more)

### Community 19 - "Mensajes"
Cohesion: 0.18
Nodes (8): DetectorTipo, Deteccion, Hallazgo, Mensajes, Severidad, ADVERTENCIA, ERROR, Ubicacion

### Community 21 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

### Community 22 - "LineaCaso"
Cohesion: 0.14
Nodes (3): LineaCaso, Descuento, Impuesto

### Community 23 - "Entorno"
Cohesion: 0.16
Nodes (5): Comando, Entorno, Reglas, Validar, Verificar

### Community 25 - "ReglaDeCalculo"
Cohesion: 0.07
Nodes (14): LineaDescuento, LineaImpuestoNeto, LineaMontoTotal, LineaSubtotal, LineaTarifaCodigo, LineaTotal, ReglaDeCalculo, ResumenDescuentos (+6 more)

### Community 26 - ".codigo"
Cohesion: 0.31
Nodes (6): ResumenDesgloseImpuesto, Aporte, Declarado, Lectura, Par, Uso

### Community 27 - "ContextoValidacion"
Cohesion: 0.05
Nodes (10): MapaLineas, ContextoValidacion, Prefijos, MotorReglas, OpcionesValidacion, ContextoValidacionTest, MotorReglasTest, ReglaRota (+2 more)

### Community 28 - "LectorSeguro.java"
Cohesion: 0.16
Nodes (3): LectorSeguro, Lectura, MapaLineasTest

### Community 29 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.33
Nodes (6): CargadorEsquemas, ValidadorXsd, Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 30 - "list"
Cohesion: 0.09
Nodes (10): CabysFormato, CondicionVenta, MedioPago, MonedaTipoCambio, ReferenciaDatos, FirmaPresente, Numeros, CorreoFormato (+2 more)

### Community 31 - "Catálogo de reglas contrastado con el Anexo 4.4"
Cohesion: 0.13
Nodes (15): 1. Cómo leer este documento, 2. Reglas del conjunto `4.4-2026-04`, 3. Reglas eliminadas, 4. Reglas nuevas respecto al blueprint, 5. Segunda versión, 6. Discrepancias entre Anexo, XSD y `fuentes.md`, 7. Tolerancia e interpretación de la exoneración, Catálogo de reglas contrastado con el Anexo 4.4 (+7 more)

### Community 33 - ".ejecutar"
Cohesion: 0.07
Nodes (11): CatalogoReglas, ConjuntoReglas, ExportadorCatalogo, Origen, ANEXO, CRITERIO_PROPIO, Regla, CoberturaReglasTest (+3 more)

### Community 37 - "io.github.frandercc1234.comprobantecr.resultado.Hallazgo"
Cohesion: 0.08
Nodes (10): ClaveConsecutivo, ClaveDigitos, ClaveEmisor, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo (+2 more)

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.25
Nodes (8): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 46 - "ValidadorTest"
Cohesion: 0.12
Nodes (12): Resultado, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE, ValidadorTest, ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas (+4 more)

### Community 48 - "org.w3c.dom.Element"
Cohesion: 0.07
Nodes (14): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Clase, MERCANCIA, SERVICIO (+6 more)

### Community 49 - "Mutaciones"
Cohesion: 0.15
Nodes (3): Mutaciones, Abierto, Elemento

### Community 50 - ".acotar"
Cohesion: 0.30
Nodes (4): ResumenTotalesVenta, Nombres, Rango, Suma

### Community 54 - "Calculada"
Cohesion: 0.26
Nodes (3): Calculada, ImpuestoCalculado, Componente

### Community 57 - "Skills del agente (skills.md)"
Cohesion: 0.25
Nodes (8): LectorSeguro (parser XML endurecido), Lista de prohibiciones (señales de diseño IA), design-taste-frontend (descartada), Skill find-skills, Skills Java/Spring (java-junit, java-springboot, spring-boot-testing), Skill security-review, Skills del agente (skills.md), Skills web (next-best-practices, accessibility, playwright-best-practices)

### Community 63 - "Formato"
Cohesion: 0.50
Nodes (3): Formato, json, texto

## Knowledge Gaps
- **36 isolated node(s):** `io.github.frandercc1234:comprobante-cr-cli`, `io.github.frandercc1234:comprobante-cr-parent`, `ADVERTENCIA`, `ERROR`, `FACTURA` (+31 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 352 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **34 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `Plan y fuentes oficiales`, `.ejecutar`?**
  _High betweenness centrality (0.128) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-cli`, `io.github.frandercc1234:comprobante-cr-parent`, `ADVERTENCIA` to the rest of the system?**
  _36 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `.ejecutar` to `Firmador.java`, `Catálogo de reglas`, `.validar`?**
  _High betweenness centrality (0.125) - this node is a cross-community bridge._
- **Should `Plan y fuentes oficiales` be split into smaller, more focused modules?**
  _Cohesion score 0.13450292397660818 - nodes in this community are weakly interconnected._
- **Should `.hallazgo` be split into smaller, more focused modules?**
  _Cohesion score 0.05853658536585366 - nodes in this community are weakly interconnected._
- **Should `FirmaTest` be split into smaller, more focused modules?**
  _Cohesion score 0.07742478434672838 - nodes in this community are weakly interconnected._