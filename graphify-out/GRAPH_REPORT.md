# Graph Report - comprobante-cr  (2026-12-02)

## Corpus Check
- Corpus is ~10,779 words - fits in a single context window. You may not need a graph.

## Summary
- 92 nodes · 107 edges · 11 communities (10 shown, 1 thin omitted)
- Extraction: 88% EXTRACTED · 12% INFERRED · 0% AMBIGUOUS · INFERRED: 13 edges (avg confidence: 0.83)
- Token cost: 142,747 input · 0 output

## Community Hubs (Navigation)
- Workflow de CI
- Plan y fuentes oficiales
- Reglas, firma y CLI
- Dirección visual web
- Modelo de dominio
- Pasos del job de CI
- Lectura segura y API
- Esquemas XSD descargados
- Skills del agente
- Módulos Maven
- POM padre

## God Nodes (most connected - your core abstractions)
1. `DESIGN.md — dirección visual` - 12 edges
2. `comprobante-cr Blueprint` - 9 edges
3. `Skills del agente (skills.md)` - 8 edges
4. `Validador (fachada pública)` - 7 edges
5. `Descarga de XSD con verificación SHA-256` - 6 edges
6. `steps` - 5 edges
7. `with` - 5 edges
8. `Regla (interfaz)` - 5 edges
9. `Resultado` - 5 edges
10. `ADR 0001: Descarga de esquemas en el primer uso` - 5 edges

## Surprising Connections (you probably didn't know these)
- `Descarga de XSD con verificación SHA-256` --rationale_for--> `CargadorEsquemas`  [INFERRED]
  docs/adr/0001-descarga-de-esquemas-en-primer-uso.md → CLAUDE.md
- `comprobante-cr Blueprint` --references--> `Fuentes oficiales (fuentes.md)`  [EXTRACTED]
  CLAUDE.md → docs/fuentes.md
- `comprobante-cr Blueprint` --references--> `Skills del agente (skills.md)`  [EXTRACTED]
  CLAUDE.md → docs/skills.md
- `Skill security-review` --conceptually_related_to--> `LectorSeguro (parser XML endurecido)`  [INFERRED]
  docs/skills.md → CLAUDE.md
- `Conjunto de reglas 4.4-2026-04` --implements--> `Conjuntos de reglas versionados por fecha`  [INFERRED]
  docs/fuentes.md → CLAUDE.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Flujo de validar: lectura, tipo, XSD, reglas, resultado** — claude_lectorseguro, claude_detectortipo, claude_validadorxsd, claude_motorreglas, claude_resultado [EXTRACTED 1.00]
- **Decisión de no redistribuir y descargar XSD verificados** — docs_fuentes_directriz_dm_009_2021, docs_fuentes_ley_6683_art_75, docs_fuentes_no_redistribuir, docs_adr_0001_descarga_de_esquemas_en_primer_uso_adr_0001, docs_adr_0001_descarga_de_esquemas_en_primer_uso_descarga_verificada_sha256 [EXTRACTED 1.00]
- **Metáfora de la hoja de revisión en la UI** — design_hoja_de_revision, design_anotacion_hallazgo, design_sello_resultado, design_paleta, design_tipografia [INFERRED 0.85]

## Communities (11 total, 1 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.13
Nodes (14): concurrency, cancel-in-progress, group, runs-on, timeout-minutes, jobs, java, name (+6 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.16
Nodes (13): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Directriz DM-009-2021 (art. 7) (+5 more)

### Community 2 - "Reglas, firma y CLI"
Cohesion: 0.20
Nodes (9): Catálogo inicial de reglas de negocio, CLI fe, CoberturaReglasTest, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), GeneradorComprobantes y Mutaciones, Anexos y Estructuras 4.4, Conjunto de reglas 4.4-2026-04 (+1 more)

### Community 3 - "Dirección visual web"
Cohesion: 0.24
Nodes (10): ExportadorCatalogo / reglas.json, Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Tipografía IBM Plex Sans/Mono, Verificación de diseño (capturas, axe, prueba de la captura) (+2 more)

### Community 4 - "Modelo de dominio"
Cohesion: 0.28
Nodes (8): ContextoValidacion, Hallazgo, MotorReglas, Regla (interfaz), Resultado, TipoComprobante (01-04), Anotación al margen (hallazgo), Sello de resultado

### Community 5 - "Pasos del job de CI"
Cohesion: 0.22
Nodes (9): steps, name, run, uses, with, cache, distribution, java-version (+1 more)

### Community 6 - "Lectura segura y API"
Cohesion: 0.29
Nodes (6): API REST (/v1/validar, /v1/reglas), DetectorTipo, LectorSeguro (parser XML endurecido), LimiteUsoFilter (Bucket4j por IP), Validador (fachada pública), Skill security-review

### Community 7 - "Esquemas XSD descargados"
Cohesion: 0.33
Nodes (6): CargadorEsquemas, ValidadorXsd, Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 8 - "Skills del agente"
Cohesion: 0.33
Nodes (6): Lista de prohibiciones (señales de diseño IA), design-taste-frontend (descartada), Skill find-skills, Skills Java/Spring (java-junit, java-springboot, spring-boot-testing), Skills del agente (skills.md), Skills web (next-best-practices, accessibility, playwright-best-practices)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

## Knowledge Gaps
- **21 isolated node(s):** `io.github.frandercc1234:comprobante-cr-api`, `io.github.frandercc1234:comprobante-cr-bench`, `io.github.frandercc1234:comprobante-cr-cli`, `io.github.frandercc1234:comprobante-cr-parent`, `DetectorTipo` (+16 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 37 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **1 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `DESIGN.md — dirección visual` connect `Dirección visual web` to `Skills del agente`, `Plan y fuentes oficiales`, `Modelo de dominio`, `Esquemas XSD descargados`?**
  _High betweenness centrality (0.192) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Validador (fachada pública)` (e.g. with `API REST (/v1/validar, /v1/reglas)` and `CLI fe`) actually correct?**
  _`Validador (fachada pública)` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `io.github.frandercc1234:comprobante-cr-api`, `io.github.frandercc1234:comprobante-cr-bench`, `io.github.frandercc1234:comprobante-cr-cli` to the rest of the system?**
  _21 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.13333333333333333 - nodes in this community are weakly interconnected._
- **Why does `comprobante-cr Blueprint` connect `Plan y fuentes oficiales` to `Skills del agente`, `Dirección visual web`?**
  _High betweenness centrality (0.136) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Descarga de XSD con verificación SHA-256` (e.g. with `CargadorEsquemas` and `Skill impeccable`) actually correct?**
  _`Descarga de XSD con verificación SHA-256` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Why does `Validador (fachada pública)` connect `Lectura segura y API` to `Reglas, firma y CLI`, `Modelo de dominio`, `Esquemas XSD descargados`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._