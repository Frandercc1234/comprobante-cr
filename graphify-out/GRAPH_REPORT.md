# Graph Report - comprobante-cr  (2026-12-02)

## Corpus Check
- 29 files · ~14,866 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 4 file(s) not represented in the graph (top: (none) 3, .properties 1)

## Summary
- 263 nodes · 500 edges · 11 communities (7 shown, 4 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 24 edges (avg confidence: 0.84)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `bd64f6ed`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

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
1. `ValidadorTest` - 20 edges
2. `LectorSeguro` - 18 edges
3. `Hallazgo` - 18 edges
4. `TipoComprobante` - 17 edges
5. `ConstructorDom` - 15 edges
6. `Lectura` - 12 edges
7. `DESIGN.md — dirección visual` - 12 edges
8. `MapaLineas` - 11 edges
9. `Resultado` - 10 edges
10. `Ubicacion` - 10 edges

## Surprising Connections (you probably didn't know these)
- `Descarga de XSD con verificación SHA-256` --rationale_for--> `CargadorEsquemas`  [INFERRED]
  docs/adr/0001-descarga-de-esquemas-en-primer-uso.md → CLAUDE.md
- `comprobante-cr Blueprint` --references--> `Skills del agente (skills.md)`  [EXTRACTED]
  CLAUDE.md → docs/skills.md
- `Conjunto de reglas 4.4-2026-04` --implements--> `Conjuntos de reglas versionados por fecha`  [INFERRED]
  docs/fuentes.md → CLAUDE.md
- `Skill security-review` --conceptually_related_to--> `LectorSeguro (parser XML endurecido)`  [INFERRED]
  docs/skills.md → CLAUDE.md
- `io.github.frandercc1234:comprobante-cr-api` --depends_on--> `io.github.frandercc1234:comprobante-cr-core`  [EXTRACTED]
  api/pom.xml → core/pom.xml

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Decisión de no redistribuir y descargar XSD verificados** — docs_fuentes_directriz_dm_009_2021, docs_fuentes_ley_6683_art_75, docs_fuentes_no_redistribuir, docs_adr_0001_descarga_de_esquemas_en_primer_uso_adr_0001, docs_adr_0001_descarga_de_esquemas_en_primer_uso_descarga_verificada_sha256 [EXTRACTED 1.00]
- **Flujo de validar: lectura, tipo, XSD, reglas, resultado** — claude_lectorseguro, claude_detectortipo, claude_validadorxsd, claude_motorreglas, claude_resultado [EXTRACTED 1.00]
- **Metáfora de la hoja de revisión en la UI** — design_hoja_de_revision, design_anotacion_hallazgo, design_sello_resultado, design_paleta, design_tipografia [INFERRED 0.85]

## Communities (11 total, 4 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.08
Nodes (23): concurrency, cancel-in-progress, group, runs-on, steps, timeout-minutes, jobs, java (+15 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.11
Nodes (19): comprobante-cr Blueprint, Despliegue en Render y Vercel, Firma XAdES-EPES con Apache Santuario, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr (+11 more)

### Community 2 - "Reglas, firma y CLI"
Cohesion: 0.10
Nodes (15): DetectorTipo, Deteccion, Lectura, Hallazgo, Resultado, Severidad, ADVERTENCIA, ERROR (+7 more)

### Community 3 - "Dirección visual web"
Cohesion: 0.05
Nodes (43): API REST (/v1/validar, /v1/reglas), CargadorEsquemas, Catálogo inicial de reglas de negocio, CLI fe, CoberturaReglasTest, ContextoValidacion, DetectorTipo, ExportadorCatalogo / reglas.json (+35 more)

### Community 5 - "Pasos del job de CI"
Cohesion: 0.12
Nodes (3): ConstructorDom, MapaLineas, Posicion

### Community 6 - "Lectura segura y API"
Cohesion: 0.13
Nodes (4): LectorSeguro, DoctypeEncontrado, DefaultHandler2, MapaLineasTest

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

## Knowledge Gaps
- **27 isolated node(s):** `ERROR`, `ADVERTENCIA`, `FACTURA`, `NOTA_DEBITO`, `NOTA_CREDITO` (+22 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 83 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **4 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TipoComprobante` connect `Reglas, firma y CLI` to `Modelo de dominio`, `Esquemas XSD descargados`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **What connects `ERROR`, `ADVERTENCIA`, `FACTURA` to the rest of the system?**
  _27 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.08333333333333333 - nodes in this community are weakly interconnected._
- **Why does `Hallazgo` connect `Reglas, firma y CLI` to `Modelo de dominio`, `Lectura segura y API`, `Esquemas XSD descargados`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._
- **Should `Plan y fuentes oficiales` be split into smaller, more focused modules?**
  _Cohesion score 0.10952380952380952 - nodes in this community are weakly interconnected._
- **Why does `LectorSeguro` connect `Lectura segura y API` to `Reglas, firma y CLI`, `Modelo de dominio`?**
  _High betweenness centrality (0.043) - this node is a cross-community bridge._
- **Should `Reglas, firma y CLI` be split into smaller, more focused modules?**
  _Cohesion score 0.09851551956815115 - nodes in this community are weakly interconnected._