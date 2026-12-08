# Graph Report - comprobante-cr  (2026-12-08)

## Corpus Check
- 120 files · ~63,849 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 48 file(s) not represented in the graph (top: .xml 43, (none) 3, .properties 2)
- WARNING: 48 of 168 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1461 nodes · 4964 edges · 58 communities (28 shown, 30 thin omitted)
- Extraction: 88% EXTRACTED · 12% INFERRED · 0% AMBIGUOUS · INFERRED: 584 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `22a1ff7a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- Plan y fuentes oficiales
- .decimal
- DESIGN.md — dirección visual
- .reemplazarTexto
- ValidadorXsd.java
- ADR 0003: Límite de tamaño del XML en core
- .validar
- DescargaYCacheTest
- Módulos Maven
- POM padre
- java.util.regex.Pattern
- ReglasDocumentoTest.java
- EntradaLs
- Catálogo de reglas
- Validador.java
- Recolector
- Regla (interfaz)
- Decisión: no redistribuir documentos de Hacienda
- Mensajes
- Validador (fachada pública)
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- .generar
- ReglaBase
- Regla
- io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion
- .contexto
- ContextoValidacion
- LectorSeguro.java
- Descarga de XSD con verificación SHA-256
- Catálogo de reglas contrastado con el Anexo 4.4
- DetectorTipo.java
- .ejecutar
- ConstructorDom.java
- ArchivoXsd
- ServidorLocal.java
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- ContextoValidacion.java
- .leer
- `4.4-2026-04` (vigente)
- io.github.frandercc1234.comprobantecr.resultado.Ubicacion
- org.junit.jupiter.api.Test
- DoctypeEncontrado
- .evaluar
- org.junit.jupiter.params.ParameterizedTest
- ReglaDeCalculo
- Mutaciones
- CargadorEsquemas
- TraductorMensajesXsdTest
- ConjuntoXsd
- CoberturaReglasTest
- .evaluar
- Pruebas

## God Nodes (most connected - your core abstractions)
1. `ContextoValidacion` - 74 edges
2. `ReglasCalculoTest` - 68 edges
3. `ReglasDocumentoTest` - 52 edges
4. `ReglaBase` - 42 edges
5. `Catálogo de reglas` - 41 edges
6. `GeneradorComprobantes` - 34 edges
7. `GeneradorComprobantesTest` - 33 edges
8. `DescargaYCacheTest` - 30 edges
9. `ReglaDeCalculo` - 25 edges
10. `LineaCaso` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Catálogo de reglas` --references--> `CoberturaReglasTest`  [INFERRED]
  docs/reglas.md → core/src/test/java/io/github/frandercc1234/comprobantecr/CoberturaReglasTest.java
- `Consecuencias` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
- `Decisión` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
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

## Communities (58 total, 30 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "Plan y fuentes oficiales"
Cohesion: 0.19
Nodes (9): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Conjuntos de reglas (+1 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.15
Nodes (16): ExportadorCatalogo / reglas.json, Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA), Tipografía IBM Plex Sans/Mono (+8 more)

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - ".validar"
Cohesion: 0.06
Nodes (9): OpcionesValidacion, Validador, LimiteProfundidadTest, LimiteTamanoTest, OpcionesValidacionTest, ValidadorReglasTest, Regla, ValidadorTest (+1 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 11 - "java.util.regex.Pattern"
Cohesion: 0.16
Nodes (3): Numeros, IdentificacionFormato, Formato

### Community 14 - "Catálogo de reglas"
Cohesion: 0.05
Nodes (40): CABYS-FORMATO, Catálogo de reglas, CLAVE-CONSECUTIVO, CLAVE-DIGITOS, CLAVE-EMISOR, CLAVE-FECHA, CLAVE-PAIS, CLAVE-SITUACION (+32 more)

### Community 16 - "Recolector"
Cohesion: 0.19
Nodes (3): MapaLineas, Posicion, Recolector

### Community 17 - "Regla (interfaz)"
Cohesion: 0.16
Nodes (13): Catálogo inicial de reglas de negocio, CoberturaReglasTest, ContextoValidacion, GeneradorComprobantes y Mutaciones, Hallazgo, MotorReglas, Regla (interfaz), Resultado (+5 more)

### Community 18 - "Decisión: no redistribuir documentos de Hacienda"
Cohesion: 0.20
Nodes (9): CLI fe, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), Directriz DM-009-2021 (art. 7), Ley 6683, art. 75, Política de firma XAdES-EPES (identificador y hash), Resolución MH-DGT-RES-0027-2024, Licencia Apache-2.0 (+1 more)

### Community 19 - "Mensajes"
Cohesion: 0.23
Nodes (6): Hallazgo, Mensajes, Severidad, ADVERTENCIA, ERROR, Ubicacion

### Community 20 - "Validador (fachada pública)"
Cohesion: 0.29
Nodes (6): API REST (/v1/validar, /v1/reglas), DetectorTipo, LectorSeguro (parser XML endurecido), LimiteUsoFilter (Bucket4j por IP), Validador (fachada pública), Skill security-review

### Community 21 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

### Community 22 - ".generar"
Cohesion: 0.06
Nodes (9): GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, LineaCaso, Componente, Descuento (+1 more)

### Community 23 - "ReglaBase"
Cohesion: 0.07
Nodes (14): CabysFormato, CondicionVenta, CondicionVentaTrece, FechaFormato, MedioPago, MonedaTipoCambio, OtrosCargos, ReferenciaDatos (+6 more)

### Community 24 - "Regla"
Cohesion: 0.08
Nodes (8): CatalogoReglas, ConjuntoReglas, ExportadorCatalogo, MotorReglas, Regla, CatalogoReglasTest, ExportadorCatalogoTest, JsonMinimo

### Community 25 - "io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion"
Cohesion: 0.06
Nodes (23): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Clase, MERCANCIA, SERVICIO (+15 more)

### Community 29 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.33
Nodes (6): CargadorEsquemas, ValidadorXsd, Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 31 - "Catálogo de reglas contrastado con el Anexo 4.4"
Cohesion: 0.14
Nodes (14): 1. Cómo leer este documento, 2. Reglas del conjunto `4.4-2026-04`, 3. Reglas eliminadas, 4. Reglas nuevas respecto al blueprint, 5. Segunda versión, 6. Discrepancias entre Anexo, XSD y `fuentes.md`, 7. Tolerancia e interpretación de la exoneración, Catálogo de reglas contrastado con el Anexo 4.4 (+6 more)

### Community 32 - "DetectorTipo.java"
Cohesion: 0.13
Nodes (13): DetectorTipo, Deteccion, Resultado, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE (+5 more)

### Community 33 - ".ejecutar"
Cohesion: 0.21
Nodes (3): MotorReglasTest, ReglaRota, ReglaDePrueba

### Community 35 - "ArchivoXsd"
Cohesion: 0.18
Nodes (3): ArchivoXsd, Descargador, Intento

### Community 37 - "io.github.frandercc1234.comprobantecr.resultado.Hallazgo"
Cohesion: 0.08
Nodes (10): ClaveConsecutivo, ClaveDigitos, ClaveEmisor, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo (+2 more)

### Community 40 - ".leer"
Cohesion: 0.16
Nodes (3): Lectura, ConstructorDomTest, MapaLineasTest

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.29
Nodes (7): `4.4-2026-04` (vigente), Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 48 - "ReglaDeCalculo"
Cohesion: 0.06
Nodes (15): LineaBaseImponible, LineaDescuento, LineaImpuestoNeto, LineaMontoTotal, LineaSubtotal, LineaTarifaCodigo, LineaTotal, ReglaDeCalculo (+7 more)

### Community 49 - "Mutaciones"
Cohesion: 0.14
Nodes (3): Mutaciones, Abierto, Elemento

## Knowledge Gaps
- **34 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `MERCANCIA`, `SERVICIO`, `ADVERTENCIA`, `ERROR` (+29 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 296 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **30 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `Plan y fuentes oficiales`, `CoberturaReglasTest`?**
  _High betweenness centrality (0.172) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `MERCANCIA`, `SERVICIO` to the rest of the system?**
  _34 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `CoberturaReglasTest` to `.validar`, `org.junit.jupiter.params.ParameterizedTest`, `Catálogo de reglas`, `GeneradorComprobantesTest.java`?**
  _High betweenness centrality (0.169) - this node is a cross-community bridge._
- **Should `.validar` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Should `Catálogo de reglas` be split into smaller, more focused modules?**
  _Cohesion score 0.05 - nodes in this community are weakly interconnected._
- **Should `.generar` be split into smaller, more focused modules?**
  _Cohesion score 0.05970924195223261 - nodes in this community are weakly interconnected._