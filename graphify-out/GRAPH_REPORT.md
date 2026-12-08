# Graph Report - comprobante-cr  (2026-12-07)

## Corpus Check
- 75 files · ~41,736 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 17 file(s) not represented in the graph (top: .xml 12, (none) 3, .properties 2)

## Summary
- 908 nodes · 2650 edges · 35 communities (21 shown, 14 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 263 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `3ca5067c`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- Plan y fuentes oficiales
- ValidadorTest
- DESIGN.md — dirección visual
- .reemplazarTexto
- ValidadorXsd.java
- ADR 0003: Límite de tamaño del XML en core
- .validar
- org.junit.jupiter.api.Test
- Módulos Maven
- POM padre
- ContextoValidacion
- EntradaLs
- ServidorLocal
- Validador.java
- Regla (interfaz)
- Decisión: no redistribuir documentos de Hacienda
- Validador (fachada pública)
- Skills del agente (skills.md)
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- .generar
- Regla
- list
- Catálogo de reglas contrastado con el Anexo 4.4
- LectorSeguro
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- `4.4-2026-04` (vigente)

## God Nodes (most connected - your core abstractions)
1. `ContextoValidacion` - 37 edges
2. `GeneradorComprobantesTest` - 33 edges
3. `DescargaYCacheTest` - 30 edges
4. `ReglaDeClave` - 26 edges
5. `GeneradorComprobantes` - 24 edges
6. `CargadorEsquemas` - 23 edges
7. `Regla` - 21 edges
8. `ValidadorTest` - 20 edges
9. `Recolector` - 19 edges
10. `EntradaLs` - 19 edges

## Surprising Connections (you probably didn't know these)
- `Consecuencias` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
- `Decisión` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
- `Descarga de XSD con verificación SHA-256` --rationale_for--> `CargadorEsquemas`  [INFERRED]
  docs/adr/0001-descarga-de-esquemas-en-primer-uso.md → CLAUDE.md
- `comprobante-cr Blueprint` --references--> `Skills del agente (skills.md)`  [EXTRACTED]
  CLAUDE.md → docs/skills.md
- `Conjunto de reglas 4.4-2026-04` --implements--> `Conjuntos de reglas versionados por fecha`  [INFERRED]
  docs/fuentes.md → CLAUDE.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Decisión de no redistribuir y descargar XSD verificados** — docs_fuentes_directriz_dm_009_2021, docs_fuentes_ley_6683_art_75, docs_fuentes_no_redistribuir, docs_adr_0001_descarga_de_esquemas_en_primer_uso_adr_0001, docs_adr_0001_descarga_de_esquemas_en_primer_uso_descarga_verificada_sha256 [EXTRACTED 1.00]
- **Flujo de validar: lectura, tipo, XSD, reglas, resultado** — claude_lectorseguro, claude_detectortipo, claude_validadorxsd, claude_motorreglas, claude_resultado [EXTRACTED 1.00]
- **Metáfora de la hoja de revisión en la UI** — design_hoja_de_revision, design_anotacion_hallazgo, design_sello_resultado, design_paleta, design_tipografia [INFERRED 0.85]

## Communities (35 total, 14 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.17
Nodes (11): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Directriz DM-009-2021 (art. 7) (+3 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.24
Nodes (10): ExportadorCatalogo / reglas.json, Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Tipografía IBM Plex Sans/Mono, Verificación de diseño (capturas, axe, prueba de la captura) (+2 more)

### Community 4 - ".reemplazarTexto"
Cohesion: 0.14
Nodes (5): CasosInvalidosTest, Mutaciones, Abierto, Elemento, ReglasClaveTest

### Community 5 - "ValidadorXsd.java"
Cohesion: 0.07
Nodes (6): ConstructorDom, MapaLineas, Posicion, ValidadorXsd, LimiteAlcanzado, Recolector

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - ".validar"
Cohesion: 0.09
Nodes (8): CatalogoReglas, ConjuntoReglas, Validador, LimiteProfundidadTest, LimiteTamanoTest, CatalogoReglasTest, ValidadorReglasTest, EsquemasRealesTest

### Community 8 - "org.junit.jupiter.api.Test"
Cohesion: 0.08
Nodes (8): CargadorEsquemas, ConjuntoXsd, ArchivoXsd, Descargador, Intento, ConjuntoXsdTest, DescargaYCacheTest, TraductorMensajesXsdTest

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 12 - "ContextoValidacion"
Cohesion: 0.07
Nodes (8): ContextoValidacion, Prefijos, OpcionesValidacion, ContextoValidacionTest, MotorReglasTest, ReglaRota, OpcionesValidacionTest, ReglaDePrueba

### Community 17 - "Regla (interfaz)"
Cohesion: 0.16
Nodes (13): Catálogo inicial de reglas de negocio, CoberturaReglasTest, ContextoValidacion, GeneradorComprobantes y Mutaciones, Hallazgo, MotorReglas, Regla (interfaz), Resultado (+5 more)

### Community 18 - "Decisión: no redistribuir documentos de Hacienda"
Cohesion: 0.33
Nodes (6): CLI fe, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), Ley 6683, art. 75, Política de firma XAdES-EPES (identificador y hash), Resolución MH-DGT-RES-0027-2024

### Community 19 - "Validador (fachada pública)"
Cohesion: 0.22
Nodes (8): API REST (/v1/validar, /v1/reglas), CargadorEsquemas, DetectorTipo, LectorSeguro (parser XML endurecido), LimiteUsoFilter (Bucket4j por IP), Validador (fachada pública), ValidadorXsd, Skill security-review

### Community 20 - "Skills del agente (skills.md)"
Cohesion: 0.20
Nodes (10): Lista de prohibiciones (señales de diseño IA), Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), design-taste-frontend (descartada), Skill find-skills, Skill impeccable, Skills Java/Spring (java-junit, java-springboot, spring-boot-testing) (+2 more)

### Community 21 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

### Community 22 - ".generar"
Cohesion: 0.09
Nodes (4): GeneradorComprobantes, Lineas, Xml, GeneradorComprobantesTest

### Community 24 - "Regla"
Cohesion: 0.08
Nodes (9): ExportadorCatalogo, MotorReglas, Origen, ANEXO, CRITERIO_PROPIO, Regla, ExportadorCatalogoTest, JsonMinimo (+1 more)

### Community 31 - "Catálogo de reglas contrastado con el Anexo 4.4"
Cohesion: 0.14
Nodes (14): 1. Cómo leer este documento, 2. Reglas del conjunto `4.4-2026-04`, 3. Reglas eliminadas, 4. Reglas nuevas respecto al blueprint, 5. Segunda versión, 6. Discrepancias entre Anexo, XSD y `fuentes.md`, 7. Tolerancia e interpretación de la exoneración, Catálogo de reglas contrastado con el Anexo 4.4 (+6 more)

### Community 32 - "LectorSeguro"
Cohesion: 0.05
Nodes (24): DetectorTipo, Deteccion, LectorSeguro, DoctypeEncontrado, DefaultHandler2, Hallazgo, Mensajes, Resultado (+16 more)

### Community 37 - "io.github.frandercc1234.comprobantecr.resultado.Hallazgo"
Cohesion: 0.06
Nodes (11): ClaveConsecutivo, ClaveDigitos, ClaveEmisor, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo (+3 more)

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.29
Nodes (7): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión

## Knowledge Gaps
- **29 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `ANEXO`, `CRITERIO_PROPIO`, `FACTURA`, `NOTA_CREDITO` (+24 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 173 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **14 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Resultado` connect `LectorSeguro` to `ExportadorCatalogoTest.java`?**
  _High betweenness centrality (0.182) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `ANEXO`, `CRITERIO_PROPIO` to the rest of the system?**
  _29 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas` connect `LectorSeguro` to `Plan y fuentes oficiales`?**
  _High betweenness centrality (0.178) - this node is a cross-community bridge._
- **Should `.reemplazarTexto` be split into smaller, more focused modules?**
  _Cohesion score 0.14366998577524892 - nodes in this community are weakly interconnected._
- **Should `ValidadorXsd.java` be split into smaller, more focused modules?**
  _Cohesion score 0.07380520266182698 - nodes in this community are weakly interconnected._
- **Should `.validar` be split into smaller, more focused modules?**
  _Cohesion score 0.0907103825136612 - nodes in this community are weakly interconnected._