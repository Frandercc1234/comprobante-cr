# Graph Report - comprobante-cr  (2026-12-08)

## Corpus Check
- 118 files · ~59,788 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 48 file(s) not represented in the graph (top: .xml 43, (none) 3, .properties 2)
- WARNING: 48 of 166 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1407 nodes · 4867 edges · 50 communities (30 shown, 20 thin omitted)
- Extraction: 88% EXTRACTED · 12% INFERRED · 0% AMBIGUOUS · INFERRED: 581 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `b40a5554`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- Plan y fuentes oficiales
- ReglasDocumentoTest
- DESIGN.md — dirección visual
- .reemplazarTexto
- ValidadorXsd.java
- ADR 0003: Límite de tamaño del XML en core
- .validar
- org.junit.jupiter.api.Test
- Módulos Maven
- POM padre
- FechaFutura.java
- EntradaLs
- .evaluar
- Validador.java
- org.w3c.dom.Element
- Regla (interfaz)
- Catálogo inicial de reglas de negocio
- Mensajes
- Skills del agente (skills.md)
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- .generar
- ReglaBase
- Regla
- io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion
- .hijo
- .revisar
- LectorSeguro.java
- Descarga de XSD con verificación SHA-256
- Catálogo de reglas contrastado con el Anexo 4.4
- DetectorTipo.java
- .ejecutar
- ConstructorDom.java
- list
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- ValidadorTest
- .leer
- `4.4-2026-04` (vigente)
- io.github.frandercc1234.comprobantecr.resultado.Ubicacion
- org.junit.jupiter.api.Test
- DoctypeEncontrado
- .evaluar
- org.junit.jupiter.params.ParameterizedTest
- ReglaDeCalculo
- Mutaciones
- TraductorMensajesXsdTest
- .evaluar

## God Nodes (most connected - your core abstractions)
1. `ContextoValidacion` - 74 edges
2. `ReglasCalculoTest` - 68 edges
3. `ReglasDocumentoTest` - 52 edges
4. `ReglaBase` - 42 edges
5. `GeneradorComprobantes` - 34 edges
6. `GeneradorComprobantesTest` - 33 edges
7. `DescargaYCacheTest` - 30 edges
8. `ReglaDeCalculo` - 25 edges
9. `LineaCaso` - 24 edges
10. `CargadorEsquemas` - 23 edges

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

## Communities (50 total, 20 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.19
Nodes (11): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Directriz DM-009-2021 (art. 7) (+3 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.24
Nodes (10): ExportadorCatalogo / reglas.json, Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Tipografía IBM Plex Sans/Mono, Verificación de diseño (capturas, axe, prueba de la captura) (+2 more)

### Community 5 - "ValidadorXsd.java"
Cohesion: 0.12
Nodes (3): ValidadorXsd, LimiteAlcanzado, Recolector

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - ".validar"
Cohesion: 0.07
Nodes (11): CatalogoReglas, ConjuntoReglas, OpcionesValidacion, Validador, LimiteProfundidadTest, LimiteTamanoTest, CatalogoReglasTest, OpcionesValidacionTest (+3 more)

### Community 8 - "org.junit.jupiter.api.Test"
Cohesion: 0.05
Nodes (9): CargadorEsquemas, ConjuntoXsd, ArchivoXsd, Descargador, Intento, ConjuntoXsdTest, DescargaYCacheTest, ServidorLocal (+1 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 14 - ".evaluar"
Cohesion: 0.17
Nodes (7): Clase, MERCANCIA, SERVICIO, ResumenTotalesVenta, Nombres, Rango, Suma

### Community 16 - "org.w3c.dom.Element"
Cohesion: 0.27
Nodes (6): ResumenDesgloseImpuesto, Aporte, Declarado, Lectura, Par, Uso

### Community 17 - "Regla (interfaz)"
Cohesion: 0.15
Nodes (14): API REST (/v1/validar, /v1/reglas), CargadorEsquemas, ContextoValidacion, DetectorTipo, Hallazgo, LimiteUsoFilter (Bucket4j por IP), MotorReglas, Regla (interfaz) (+6 more)

### Community 18 - "Catálogo inicial de reglas de negocio"
Cohesion: 0.17
Nodes (11): Catálogo inicial de reglas de negocio, CLI fe, CoberturaReglasTest, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), GeneradorComprobantes y Mutaciones, Anexos y Estructuras 4.4, Conjunto de reglas 4.4-2026-04 (+3 more)

### Community 19 - "Mensajes"
Cohesion: 0.24
Nodes (4): Mensajes, Severidad, ADVERTENCIA, ERROR

### Community 20 - "Skills del agente (skills.md)"
Cohesion: 0.25
Nodes (8): LectorSeguro (parser XML endurecido), Lista de prohibiciones (señales de diseño IA), design-taste-frontend (descartada), Skill find-skills, Skills Java/Spring (java-junit, java-springboot, spring-boot-testing), Skill security-review, Skills del agente (skills.md), Skills web (next-best-practices, accessibility, playwright-best-practices)

### Community 21 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

### Community 22 - ".generar"
Cohesion: 0.05
Nodes (10): GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, LineaCaso, Componente, Descuento (+2 more)

### Community 23 - "ReglaBase"
Cohesion: 0.06
Nodes (18): ClaveEmisor, CabysFormato, CondicionVenta, CondicionVentaTrece, FechaFormato, MedioPago, MonedaTipoCambio, OtrosCargos (+10 more)

### Community 24 - "Regla"
Cohesion: 0.11
Nodes (5): ExportadorCatalogo, MotorReglas, Regla, ExportadorCatalogoTest, JsonMinimo

### Community 25 - "io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion"
Cohesion: 0.11
Nodes (6): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Reparto

### Community 29 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.50
Nodes (4): Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 31 - "Catálogo de reglas contrastado con el Anexo 4.4"
Cohesion: 0.14
Nodes (14): 1. Cómo leer este documento, 2. Reglas del conjunto `4.4-2026-04`, 3. Reglas eliminadas, 4. Reglas nuevas respecto al blueprint, 5. Segunda versión, 6. Discrepancias entre Anexo, XSD y `fuentes.md`, 7. Tolerancia e interpretación de la exoneración, Catálogo de reglas contrastado con el Anexo 4.4 (+6 more)

### Community 32 - "DetectorTipo.java"
Cohesion: 0.11
Nodes (13): DetectorTipo, Deteccion, Resultado, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE (+5 more)

### Community 33 - ".ejecutar"
Cohesion: 0.14
Nodes (4): ContextoValidacionTest, MotorReglasTest, ReglaRota, ReglaDePrueba

### Community 34 - "ConstructorDom.java"
Cohesion: 0.12
Nodes (3): ConstructorDom, MapaLineas, Posicion

### Community 36 - "list"
Cohesion: 0.19
Nodes (3): LineaImpuestoNeto, ResumenImpuesto, ResumenImpuestoAsumido

### Community 37 - "io.github.frandercc1234.comprobantecr.resultado.Hallazgo"
Cohesion: 0.06
Nodes (10): ClaveConsecutivo, ClaveDigitos, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo, ReglaDeClave (+2 more)

### Community 40 - ".leer"
Cohesion: 0.18
Nodes (5): Lectura, Hallazgo, Ubicacion, ConstructorDomTest, MapaLineasTest

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.20
Nodes (8): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 48 - "ReglaDeCalculo"
Cohesion: 0.07
Nodes (13): LineaBaseImponible, LineaDescuento, LineaExoneracion, LineaMontoTotal, LineaSubtotal, LineaTarifaCodigo, LineaTotal, ReglaDeCalculo (+5 more)

### Community 49 - "Mutaciones"
Cohesion: 0.14
Nodes (3): Mutaciones, Abierto, Elemento

## Knowledge Gaps
- **34 isolated node(s):** `SERVICIO`, `MERCANCIA`, `GRAVADO`, `EXENTO`, `NO_SUJETO` (+29 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 257 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **20 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Resultado` connect `DetectorTipo.java` to `.leer`, `GeneradorComprobantesTest.java`?**
  _High betweenness centrality (0.135) - this node is a cross-community bridge._
- **What connects `SERVICIO`, `MERCANCIA`, `GRAVADO` to the rest of the system?**
  _34 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas` connect `DetectorTipo.java` to ``4.4-2026-04` (vigente)`?**
  _High betweenness centrality (0.133) - this node is a cross-community bridge._
- **Should `ReglasDocumentoTest` be split into smaller, more focused modules?**
  _Cohesion score 0.11336032388663968 - nodes in this community are weakly interconnected._
- **Why does `Fuentes oficiales (fuentes.md)` connect `Plan y fuentes oficiales` to ``4.4-2026-04` (vigente)`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Should `ValidadorXsd.java` be split into smaller, more focused modules?**
  _Cohesion score 0.12096774193548387 - nodes in this community are weakly interconnected._