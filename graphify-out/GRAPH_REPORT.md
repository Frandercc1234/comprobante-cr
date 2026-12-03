# Graph Report - comprobante-cr  (2026-12-03)

## Corpus Check
- 64 files · ~39,327 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 9 file(s) not represented in the graph (top: .xml 4, (none) 3, .properties 2)

## Summary
- 810 nodes · 2281 edges · 42 communities (23 shown, 19 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 215 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `37239745`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- Plan y fuentes oficiales
- ValidadorTest
- DESIGN.md — dirección visual
- Validador.java
- Pasos del job de CI
- ADR 0003: Límite de tamaño del XML en core
- .validar
- org.junit.jupiter.api.Test
- Módulos Maven
- POM padre
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- ContextoValidacion
- EntradaLs
- CargadorEsquemas.java
- Validador.java
- EsquemasRealesTest
- Regla (interfaz)
- Decisión: no redistribuir documentos de Hacienda
- Validador (fachada pública)
- Descarga de XSD con verificación SHA-256
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- .generar
- Descargador
- Regla
- DetectorTipo.java
- Catálogo de reglas contrastado con el Anexo 4.4
- LectorSeguro
- Lectura
- Mensajes
- .leer
- DoctypeEncontrado
- Resultado
- `4.4-2026-04` (vigente)

## God Nodes (most connected - your core abstractions)
1. `ContextoValidacion` - 37 edges
2. `GeneradorComprobantesTest` - 33 edges
3. `DescargaYCacheTest` - 30 edges
4. `GeneradorComprobantes` - 24 edges
5. `Regla` - 23 edges
6. `CargadorEsquemas` - 23 edges
7. `ValidadorTest` - 20 edges
8. `Validador` - 19 edges
9. `Recolector` - 19 edges
10. `EntradaLs` - 19 edges

## Surprising Connections (you probably didn't know these)
- `Decisión` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
- `Consecuencias` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
- `Descarga de XSD con verificación SHA-256` --rationale_for--> `CargadorEsquemas`  [INFERRED]
  docs/adr/0001-descarga-de-esquemas-en-primer-uso.md → CLAUDE.md
- `comprobante-cr Blueprint` --references--> `Skills del agente (skills.md)`  [EXTRACTED]
  CLAUDE.md → docs/skills.md
- `README comprobante-cr` --conceptually_related_to--> `comprobante-cr Blueprint`  [INFERRED]
  README.md → CLAUDE.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Decisión de no redistribuir y descargar XSD verificados** — docs_fuentes_directriz_dm_009_2021, docs_fuentes_ley_6683_art_75, docs_fuentes_no_redistribuir, docs_adr_0001_descarga_de_esquemas_en_primer_uso_adr_0001, docs_adr_0001_descarga_de_esquemas_en_primer_uso_descarga_verificada_sha256 [EXTRACTED 1.00]
- **Flujo de validar: lectura, tipo, XSD, reglas, resultado** — claude_lectorseguro, claude_detectortipo, claude_validadorxsd, claude_motorreglas, claude_resultado [EXTRACTED 1.00]
- **Metáfora de la hoja de revisión en la UI** — design_hoja_de_revision, design_anotacion_hallazgo, design_sello_resultado, design_paleta, design_tipografia [INFERRED 0.85]

## Communities (42 total, 19 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.21
Nodes (9): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Conjuntos de reglas (+1 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.15
Nodes (16): ExportadorCatalogo / reglas.json, Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA), Tipografía IBM Plex Sans/Mono (+8 more)

### Community 4 - "Validador.java"
Cohesion: 0.19
Nodes (5): CatalogoReglas, ConjuntoReglas, OpcionesValidacion, Validador, CatalogoReglasTest

### Community 5 - "Pasos del job de CI"
Cohesion: 0.07
Nodes (6): ConstructorDom, MapaLineas, Posicion, ValidadorXsd, LimiteAlcanzado, Recolector

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - ".validar"
Cohesion: 0.15
Nodes (4): LimiteProfundidadTest, LimiteTamanoTest, OpcionesValidacionTest, ValidadorReglasTest

### Community 8 - "org.junit.jupiter.api.Test"
Cohesion: 0.13
Nodes (5): CargadorEsquemas, ConjuntoXsd, ArchivoXsd, ConjuntoXsdTest, DescargaYCacheTest

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 12 - "ContextoValidacion"
Cohesion: 0.07
Nodes (8): ContextoValidacion, Prefijos, MotorReglas, Regla, ContextoValidacionTest, MotorReglasTest, ReglaRota, ReglaDePrueba

### Community 17 - "Regla (interfaz)"
Cohesion: 0.16
Nodes (13): Catálogo inicial de reglas de negocio, CoberturaReglasTest, ContextoValidacion, GeneradorComprobantes y Mutaciones, Hallazgo, MotorReglas, Regla (interfaz), Resultado (+5 more)

### Community 18 - "Decisión: no redistribuir documentos de Hacienda"
Cohesion: 0.20
Nodes (9): CLI fe, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), Directriz DM-009-2021 (art. 7), Ley 6683, art. 75, Política de firma XAdES-EPES (identificador y hash), Resolución MH-DGT-RES-0027-2024, Licencia Apache-2.0 (+1 more)

### Community 19 - "Validador (fachada pública)"
Cohesion: 0.29
Nodes (6): API REST (/v1/validar, /v1/reglas), DetectorTipo, LectorSeguro (parser XML endurecido), LimiteUsoFilter (Bucket4j por IP), Validador (fachada pública), Skill security-review

### Community 20 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.33
Nodes (6): CargadorEsquemas, ValidadorXsd, Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 21 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

### Community 22 - ".generar"
Cohesion: 0.08
Nodes (7): GeneradorComprobantes, Lineas, Xml, GeneradorComprobantesTest, Mutaciones, Abierto, Elemento

### Community 24 - "Regla"
Cohesion: 0.10
Nodes (7): ExportadorCatalogo, Origen, ANEXO, CRITERIO_PROPIO, ExportadorCatalogoTest, JsonMinimo, Regla

### Community 25 - "DetectorTipo.java"
Cohesion: 0.16
Nodes (7): DetectorTipo, Deteccion, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE

### Community 31 - "Catálogo de reglas contrastado con el Anexo 4.4"
Cohesion: 0.14
Nodes (14): 1. Cómo leer este documento, 2. Reglas del conjunto `4.4-2026-04`, 3. Reglas eliminadas, 4. Reglas nuevas respecto al blueprint, 5. Segunda versión, 6. Discrepancias entre Anexo, XSD y `fuentes.md`, 7. Tolerancia e interpretación de la exoneración, Catálogo de reglas contrastado con el Anexo 4.4 (+6 more)

### Community 34 - "Lectura"
Cohesion: 0.30
Nodes (4): Lectura, Hallazgo, Ubicacion, MapaLineasTest

### Community 35 - "Mensajes"
Cohesion: 0.23
Nodes (4): Mensajes, Severidad, ADVERTENCIA, ERROR

### Community 40 - "Resultado"
Cohesion: 0.40
Nodes (6): Resultado, ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas, Cambios respecto al blueprint, Consecuencias, Contexto, Decisión

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.33
Nodes (6): `4.4-2026-04` (vigente), Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión

## Knowledge Gaps
- **29 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `ANEXO`, `CRITERIO_PROPIO`, `ADVERTENCIA`, `ERROR` (+24 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 151 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **19 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Resultado` connect `Resultado` to `DetectorTipo.java`, `assertthat`, `Lectura`?**
  _High betweenness centrality (0.200) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `ANEXO`, `CRITERIO_PROPIO` to the rest of the system?**
  _29 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas` connect `Resultado` to `Plan y fuentes oficiales`?**
  _High betweenness centrality (0.195) - this node is a cross-community bridge._
- **Should `Pasos del job de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06758832565284179 - nodes in this community are weakly interconnected._
- **Should `.validar` be split into smaller, more focused modules?**
  _Cohesion score 0.14616755793226383 - nodes in this community are weakly interconnected._
- **Should `org.junit.jupiter.api.Test` be split into smaller, more focused modules?**
  _Cohesion score 0.13283208020050125 - nodes in this community are weakly interconnected._