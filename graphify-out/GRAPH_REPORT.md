# Graph Report - comprobante-cr  (2026-12-03)

## Corpus Check
- 41 files · ~23,460 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 5 file(s) not represented in the graph (top: (none) 3, .properties 2)

## Summary
- 507 nodes · 1237 edges · 22 communities (14 shown, 8 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 63 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `bed3d7bf`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- Plan y fuentes oficiales
- LectorSeguro.java
- DESIGN.md — dirección visual
- Pasos del job de CI
- CargadorEsquemas.java
- Esquemas XSD descargados
- org.junit.jupiter.api.Test
- Módulos Maven
- POM padre
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- EsquemasRealesTest
- EntradaLs
- ServidorLocal
- Validador.java
- API REST (/v1/validar, /v1/reglas)
- Regla (interfaz)
- Anexos y Estructuras 4.4
- Validador (fachada pública)
- Descarga de XSD con verificación SHA-256
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual

## God Nodes (most connected - your core abstractions)
1. `DescargaYCacheTest` - 30 edges
2. `CargadorEsquemas` - 25 edges
3. `ValidadorTest` - 20 edges
4. `EntradaLs` - 19 edges
5. `Recolector` - 19 edges
6. `LectorSeguro` - 17 edges
7. `ArchivoXsd` - 16 edges
8. `ConstructorDom` - 15 edges
9. `Descargador` - 15 edges
10. `EsquemasRealesTest` - 14 edges

## Surprising Connections (you probably didn't know these)
- `Descarga de XSD con verificación SHA-256` --rationale_for--> `CargadorEsquemas`  [INFERRED]
  docs/adr/0001-descarga-de-esquemas-en-primer-uso.md → CLAUDE.md
- `comprobante-cr Blueprint` --references--> `Skills del agente (skills.md)`  [EXTRACTED]
  CLAUDE.md → docs/skills.md
- `Catálogo inicial de reglas de negocio` --cites--> `Anexos y Estructuras 4.4`  [EXTRACTED]
  CLAUDE.md → docs/fuentes.md
- `Skill security-review` --conceptually_related_to--> `LectorSeguro (parser XML endurecido)`  [INFERRED]
  docs/skills.md → CLAUDE.md
- `Conjunto de reglas 4.4-2026-04` --implements--> `Conjuntos de reglas versionados por fecha`  [INFERRED]
  docs/fuentes.md → CLAUDE.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Decisión de no redistribuir y descargar XSD verificados** — docs_fuentes_directriz_dm_009_2021, docs_fuentes_ley_6683_art_75, docs_fuentes_no_redistribuir, docs_adr_0001_descarga_de_esquemas_en_primer_uso_adr_0001, docs_adr_0001_descarga_de_esquemas_en_primer_uso_descarga_verificada_sha256 [EXTRACTED 1.00]
- **Flujo de validar: lectura, tipo, XSD, reglas, resultado** — claude_lectorseguro, claude_detectortipo, claude_validadorxsd, claude_motorreglas, claude_resultado [EXTRACTED 1.00]
- **Metáfora de la hoja de revisión en la UI** — design_hoja_de_revision, design_anotacion_hallazgo, design_sello_resultado, design_paleta, design_tipografia [INFERRED 0.85]

## Communities (22 total, 8 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.16
Nodes (13): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Directriz DM-009-2021 (art. 7) (+5 more)

### Community 2 - "LectorSeguro.java"
Cohesion: 0.05
Nodes (20): DetectorTipo, Deteccion, LectorSeguro, DoctypeEncontrado, DefaultHandler2, Lectura, Hallazgo, Mensajes (+12 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.18
Nodes (13): DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA), Tipografía IBM Plex Sans/Mono, Verificación de diseño (capturas, axe, prueba de la captura), Voz: español de Costa Rica en usted, design-taste-frontend (descartada) (+5 more)

### Community 5 - "Pasos del job de CI"
Cohesion: 0.07
Nodes (5): ConstructorDom, MapaLineas, Posicion, LimiteAlcanzado, Recolector

### Community 6 - "CargadorEsquemas.java"
Cohesion: 0.08
Nodes (5): CargadorEsquemas, ConjuntoXsd, ArchivoXsd, Descargador, Intento

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 12 - "EsquemasRealesTest"
Cohesion: 0.29
Nodes (3): Validador, ValidadorXsd, EsquemasRealesTest

### Community 16 - "API REST (/v1/validar, /v1/reglas)"
Cohesion: 0.22
Nodes (8): API REST (/v1/validar, /v1/reglas), Catálogo inicial de reglas de negocio, CoberturaReglasTest, ExportadorCatalogo / reglas.json, GeneradorComprobantes y Mutaciones, LimiteUsoFilter (Bucket4j por IP), Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal)

### Community 17 - "Regla (interfaz)"
Cohesion: 0.28
Nodes (8): ContextoValidacion, Hallazgo, MotorReglas, Regla (interfaz), Resultado, TipoComprobante (01-04), Anotación al margen (hallazgo), Sello de resultado

### Community 18 - "Anexos y Estructuras 4.4"
Cohesion: 0.29
Nodes (6): CLI fe, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), Anexos y Estructuras 4.4, Conjunto de reglas 4.4-2026-04, Política de firma XAdES-EPES (identificador y hash)

### Community 19 - "Validador (fachada pública)"
Cohesion: 0.33
Nodes (6): CargadorEsquemas, DetectorTipo, LectorSeguro (parser XML endurecido), Validador (fachada pública), ValidadorXsd, Skill security-review

### Community 20 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.50
Nodes (4): Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 21 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

## Knowledge Gaps
- **27 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `ADVERTENCIA`, `ERROR`, `FACTURA`, `NOTA_CREDITO` (+22 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 114 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **8 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `CargadorEsquemas` connect `CargadorEsquemas.java` to `org.junit.jupiter.api.Test`, `EsquemasRealesTest`, `EntradaLs`, `Validador.java`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `ADVERTENCIA`, `ERROR` to the rest of the system?**
  _27 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `EntradaLs` connect `EntradaLs` to `CargadorEsquemas.java`?**
  _High betweenness centrality (0.051) - this node is a cross-community bridge._
- **Should `LectorSeguro.java` be split into smaller, more focused modules?**
  _Cohesion score 0.0517503805175038 - nodes in this community are weakly interconnected._
- **Why does `ServidorLocal` connect `ServidorLocal` to `org.junit.jupiter.api.Test`, `ValidadorTest.java`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._
- **Should `ValidadorTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06588235294117648 - nodes in this community are weakly interconnected._