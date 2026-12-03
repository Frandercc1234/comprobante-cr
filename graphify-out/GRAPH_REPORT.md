# Graph Report - comprobante-cr  (2026-12-03)

## Corpus Check
- 46 files · ~27,378 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 9 file(s) not represented in the graph (top: .xml 4, (none) 3, .properties 2)

## Summary
- 618 nodes · 1637 edges · 25 communities (18 shown, 7 thin omitted)
- Extraction: 92% EXTRACTED · 8% INFERRED · 0% AMBIGUOUS · INFERRED: 134 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `f0a872a8`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- Plan y fuentes oficiales
- ValidadorTest
- DESIGN.md — dirección visual
- Pasos del job de CI
- ADR 0003: Límite de tamaño del XML en core
- Esquemas XSD descargados
- org.junit.jupiter.api.Test
- Módulos Maven
- POM padre
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- EntradaLs
- ServidorLocal
- Validador.java
- API REST (/v1/validar, /v1/reglas)
- Regla (interfaz)
- Anexos y Estructuras 4.4
- Validador (fachada pública)
- Descarga de XSD con verificación SHA-256
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- .generar
- CargadorEsquemas.java
- LectorSeguro.java
- Mutaciones

## God Nodes (most connected - your core abstractions)
1. `GeneradorComprobantesTest` - 33 edges
2. `DescargaYCacheTest` - 30 edges
3. `GeneradorComprobantes` - 24 edges
4. `CargadorEsquemas` - 23 edges
5. `ValidadorTest` - 20 edges
6. `LectorSeguro` - 19 edges
7. `Recolector` - 19 edges
8. `EntradaLs` - 19 edges
9. `Xml` - 17 edges
10. `ArchivoXsd` - 16 edges

## Surprising Connections (you probably didn't know these)
- `Descarga de XSD con verificación SHA-256` --rationale_for--> `CargadorEsquemas`  [INFERRED]
  docs/adr/0001-descarga-de-esquemas-en-primer-uso.md → CLAUDE.md
- `comprobante-cr Blueprint` --references--> `Skills del agente (skills.md)`  [EXTRACTED]
  CLAUDE.md → docs/skills.md
- `Catálogo inicial de reglas de negocio` --cites--> `Anexos y Estructuras 4.4`  [EXTRACTED]
  CLAUDE.md → docs/fuentes.md
- `Conjunto de reglas 4.4-2026-04` --implements--> `Conjuntos de reglas versionados por fecha`  [INFERRED]
  docs/fuentes.md → CLAUDE.md
- `Skill security-review` --conceptually_related_to--> `LectorSeguro (parser XML endurecido)`  [INFERRED]
  docs/skills.md → CLAUDE.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Decisión de no redistribuir y descargar XSD verificados** — docs_fuentes_directriz_dm_009_2021, docs_fuentes_ley_6683_art_75, docs_fuentes_no_redistribuir, docs_adr_0001_descarga_de_esquemas_en_primer_uso_adr_0001, docs_adr_0001_descarga_de_esquemas_en_primer_uso_descarga_verificada_sha256 [EXTRACTED 1.00]
- **Flujo de validar: lectura, tipo, XSD, reglas, resultado** — claude_lectorseguro, claude_detectortipo, claude_validadorxsd, claude_motorreglas, claude_resultado [EXTRACTED 1.00]
- **Metáfora de la hoja de revisión en la UI** — design_hoja_de_revision, design_anotacion_hallazgo, design_sello_resultado, design_paleta, design_tipografia [INFERRED 0.85]

## Communities (25 total, 7 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.16
Nodes (13): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Directriz DM-009-2021 (art. 7) (+5 more)

### Community 2 - "ValidadorTest"
Cohesion: 0.13
Nodes (6): TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE, ValidadorTest

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.18
Nodes (13): DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA), Tipografía IBM Plex Sans/Mono, Verificación de diseño (capturas, axe, prueba de la captura), Voz: español de Costa Rica en usted, design-taste-frontend (descartada) (+5 more)

### Community 5 - "Pasos del job de CI"
Cohesion: 0.08
Nodes (6): ConstructorDom, MapaLineas, Posicion, ValidadorXsd, LimiteAlcanzado, Recolector

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - "Esquemas XSD descargados"
Cohesion: 0.14
Nodes (4): Validador, LimiteProfundidadTest, LimiteTamanoTest, EsquemasRealesTest

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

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

### Community 22 - ".generar"
Cohesion: 0.10
Nodes (4): GeneradorComprobantes, Lineas, Xml, GeneradorComprobantesTest

### Community 23 - "CargadorEsquemas.java"
Cohesion: 0.07
Nodes (5): CargadorEsquemas, ConjuntoXsd, ArchivoXsd, Descargador, Intento

### Community 25 - "LectorSeguro.java"
Cohesion: 0.06
Nodes (15): DetectorTipo, Deteccion, LectorSeguro, DoctypeEncontrado, DefaultHandler2, Lectura, Hallazgo, Mensajes (+7 more)

### Community 28 - "Mutaciones"
Cohesion: 0.28
Nodes (3): Mutaciones, Abierto, Elemento

## Knowledge Gaps
- **27 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `FACTURA`, `NOTA_CREDITO`, `NOTA_DEBITO`, `TIQUETE` (+22 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 122 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **7 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `CargadorEsquemas` connect `CargadorEsquemas.java` to `Pasos del job de CI`, `Esquemas XSD descargados`, `org.junit.jupiter.api.Test`, `EntradaLs`, `.generar`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `FACTURA`, `NOTA_CREDITO` to the rest of the system?**
  _27 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `EntradaLs` connect `EntradaLs` to `CargadorEsquemas.java`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Should `ValidadorTest` be split into smaller, more focused modules?**
  _Cohesion score 0.13333333333333333 - nodes in this community are weakly interconnected._
- **Why does `GeneradorComprobantes` connect `.generar` to `GeneradorComprobantesTest.java`?**
  _High betweenness centrality (0.029) - this node is a cross-community bridge._
- **Should `GeneradorComprobantesTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.053821800090456805 - nodes in this community are weakly interconnected._