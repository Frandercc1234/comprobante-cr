# Graph Report - comprobante-cr  (2026-12-09)

## Corpus Check
- 207 files · ~108,862 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 61 file(s) not represented in the graph (top: .xml 50, (none) 6, .properties 3)
- WARNING: 61 of 269 files seen (23%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2502 nodes · 8350 edges · 95 communities (56 shown, 39 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 773 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `37a20766`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- ADR 0001: Descarga de esquemas en el primer uso
- package.json
- DESIGN.md — dirección visual
- .reemplazarTexto
- FirmaTest
- ADR 0003: Límite de tamaño del XML en core
- .sinXsd
- CargadorEsquemas
- Módulos Maven
- POM padre
- org.w3c.dom.Element
- FeCliTest.java
- FeCliTest
- Catálogo de reglas
- Validar.java
- Recolector
- Regla (interfaz)
- LineaCaso
- ReglaDeClave
- FeCli
- java.util.regex.Pattern
- io.github.frandercc1234.comprobantecr.resultado.TipoComprobante
- Entorno
- .limpiar
- ReglaDeCalculo
- .codigo
- .validador
- LectorSeguro.java
- .doFilterInternal
- list
- CapturaRegistro.java
- ConfiguracionApi.java
- Regla
- ConstructorDom.java
- Firmar.java
- Hallazgo
- .esProblema
- .leer
- `4.4-2026-04` (vigente)
- io.github.frandercc1234.comprobantecr.resultado.Ubicacion
- org.junit.jupiter.api.Test
- jakarta.servlet.http.HttpServletResponse
- org.junit.jupiter.params.ParameterizedTest
- ValidadorTest
- Catálogo inicial de reglas de negocio
- .factura
- Mutaciones
- TraductorMensajesXsdTest
- LectorSeguro.java
- VerificadorFirma.java
- comprobante-cr Blueprint
- ErroresYActuator
- .decimal
- Regla
- EditorXml.tsx
- ServicioValidacion.java
- ErrorDeUso
- api.ts
- utilidades.ts
- PoliticaFirma
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- .clave
- LimitadorPorIp
- FiltroEntrada.java
- spring
- tomcat
- api
- compilerOptions
- application.yml
- web
- error
- EntradaLs
- health
- ApiApplication
- server
- org.w3c.dom.Document
- FirmadorXades
- ValvulaErrores.java
- standardcharsets
- TipoComprobante
- next
- Validador.tsx
- TiempoMaximoTest.java
- copiar-datos.mjs
- scripts
- ControladorErrores.java
- mvc
- ManejadorEditor
- postcss.config.mjs

## God Nodes (most connected - your core abstractions)
1. `Hallazgo` - 193 edges
2. `ContextoValidacion` - 179 edges
3. `TipoComprobante` - 97 edges
4. `Severidad` - 81 edges
5. `ReglasCalculoTest` - 68 edges
6. `ReglasDocumentoTest` - 52 edges
7. `FirmaTest` - 50 edges
8. `ReglaBase` - 48 edges
9. `Catálogo de reglas` - 44 edges
10. `GeneradorComprobantes` - 42 edges

## Surprising Connections (you probably didn't know these)
- `Consecuencias` --references--> `CoberturaReglasTest`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/test/java/io/github/frandercc1234/comprobantecr/CoberturaReglasTest.java
- `Decisiones` --references--> `FiltroRegistroPrivado`  [INFERRED]
  docs/adr/0005-api-rest.md → api/src/main/java/io/github/frandercc1234/comprobantecr/api/FiltroRegistroPrivado.java
- `Notas de implementación del paso 10` --references--> `RegistroSinContenidoTest`  [INFERRED]
  docs/catalogo-reglas.md → api/src/test/java/io/github/frandercc1234/comprobantecr/api/RegistroSinContenidoTest.java
- `Catálogo de reglas` --references--> `CoberturaReglasTest`  [INFERRED]
  docs/reglas.md → core/src/test/java/io/github/frandercc1234/comprobantecr/CoberturaReglasTest.java
- `Notas de implementación del paso 10` --references--> `FiltroRegistroPrivado`  [INFERRED]
  docs/catalogo-reglas.md → api/src/main/java/io/github/frandercc1234/comprobantecr/api/FiltroRegistroPrivado.java

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Decisión de no redistribuir y descargar XSD verificados** — docs_fuentes_directriz_dm_009_2021, docs_fuentes_ley_6683_art_75, docs_fuentes_no_redistribuir, docs_adr_0001_descarga_de_esquemas_en_primer_uso_adr_0001, docs_adr_0001_descarga_de_esquemas_en_primer_uso_descarga_verificada_sha256 [EXTRACTED 1.00]
- **Flujo de validar: lectura, tipo, XSD, reglas, resultado** — claude_lectorseguro, claude_detectortipo, claude_validadorxsd, claude_motorreglas, claude_resultado [EXTRACTED 1.00]
- **Metáfora de la hoja de revisión en la UI** — design_hoja_de_revision, design_anotacion_hallazgo, design_sello_resultado, design_paleta, design_tipografia [INFERRED 0.85]

## Communities (95 total, 39 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "ADR 0001: Descarga de esquemas en el primer uso"
Cohesion: 0.19
Nodes (8): ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas, Cambios respecto al blueprint, Consecuencias, Contexto, Decisión, Fuentes oficiales (fuentes.md)

### Community 2 - "package.json"
Cohesion: 0.08
Nodes (30): eslint, eslint-config-next, @fontsource/ibm-plex-mono, @fontsource/ibm-plex-sans, @playwright/test, tailwindcss, @tailwindcss/postcss, @types/node (+22 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.12
Nodes (20): ExportadorCatalogo / reglas.json, Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA), Tipografía IBM Plex Sans/Mono (+12 more)

### Community 5 - "FirmaTest"
Cohesion: 0.08
Nodes (5): Algoritmos, FiltroYEnvolturaTest, FirmaArtesanal, FirmaTest, P12

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 8 - "CargadorEsquemas"
Cohesion: 0.06
Nodes (11): PrepararEsquemas, CargadorEsquemas, ConjuntoXsd, ArchivoXsd, Descargador, Intento, ConjuntoXsdTest, DescargaYCacheTest (+3 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 14 - "Catálogo de reglas"
Cohesion: 0.05
Nodes (43): CABYS-FORMATO, Catálogo de reglas, CLAVE-CONSECUTIVO, CLAVE-DIGITOS, CLAVE-EMISOR, CLAVE-FECHA, CLAVE-PAIS, CLAVE-SITUACION (+35 more)

### Community 16 - "Recolector"
Cohesion: 0.16
Nodes (3): ValidadorXsd, LimiteAlcanzado, Recolector

### Community 17 - "Regla (interfaz)"
Cohesion: 0.13
Nodes (16): API REST (/v1/validar, /v1/reglas), CargadorEsquemas, ContextoValidacion, DetectorTipo, Hallazgo, LectorSeguro (parser XML endurecido), LimiteUsoFilter (Bucket4j por IP), MotorReglas (+8 more)

### Community 18 - "LineaCaso"
Cohesion: 0.14
Nodes (3): LineaCaso, Descuento, Impuesto

### Community 19 - "ReglaDeClave"
Cohesion: 0.08
Nodes (10): ClaveConsecutivo, ClaveDigitos, ClaveEmisor, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo (+2 more)

### Community 21 - "java.util.regex.Pattern"
Cohesion: 0.11
Nodes (9): CabysFormato, FechaFutura, FechaHora, MonedaTipoCambio, ReferenciaDatos, CorreoFormato, IdentificacionFormato, Formato (+1 more)

### Community 22 - "io.github.frandercc1234.comprobantecr.resultado.TipoComprobante"
Cohesion: 0.07
Nodes (7): GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, Componente, ValidadorFirmaTest

### Community 23 - "Entorno"
Cohesion: 0.13
Nodes (8): Comando, Entorno, Formato, json, texto, Reglas, Validar, Verificar

### Community 25 - "ReglaDeCalculo"
Cohesion: 0.06
Nodes (17): LineaBaseImponible, LineaDescuento, LineaExoneracion, LineaImpuestoNeto, LineaMontoTotal, LineaSubtotal, LineaTarifaCodigo, LineaTotal (+9 more)

### Community 26 - ".codigo"
Cohesion: 0.31
Nodes (6): ResumenDesgloseImpuesto, Aporte, Declarado, Lectura, Par, Uso

### Community 28 - "LectorSeguro.java"
Cohesion: 0.09
Nodes (6): DetectorTipo, Deteccion, LectorSeguro, DoctypeEncontrado, DefaultHandler2, Mensajes

### Community 30 - "list"
Cohesion: 0.09
Nodes (15): CondicionVenta, CondicionVentaTrece, FechaFormato, MedioPago, OtrosCargos, FirmaPresente, ReglaDeFirma, Numeros (+7 more)

### Community 31 - "CapturaRegistro.java"
Cohesion: 0.06
Nodes (22): FiltroRegistroPrivado, CapturaRegistro, ADR 0005: API REST: cliente para el límite de uso, tiempo máximo, tamaño y registro, Condiciones del paso 18 (despliegue), Consecuencias, Contexto, Decisiones, 1. Cómo leer este documento (+14 more)

### Community 32 - "ConfiguracionApi.java"
Cohesion: 0.09
Nodes (3): ConfiguracionApi, ProcesadorCors, PropiedadesApi

### Community 33 - "Regla"
Cohesion: 0.06
Nodes (10): Reglas, ExportadorCatalogo, MotorReglas, Regla, CoberturaReglasTest, CatalogoReglasTest, ExportadorCatalogoTest, JsonMinimo (+2 more)

### Community 37 - "Hallazgo"
Cohesion: 0.05
Nodes (19): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Clase, MERCANCIA, SERVICIO (+11 more)

### Community 38 - ".esProblema"
Cohesion: 0.06
Nodes (10): ClienteHttp, Multipart, LimiteUsoTest, ProteccionesHttpTest, TiempoMaximoTest, ValidacionApiTest, Multipart, Tamano (+2 more)

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.25
Nodes (8): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 44 - "jakarta.servlet.http.HttpServletResponse"
Cohesion: 0.13
Nodes (3): ApiException, ManejadorErrores, Problemas

### Community 46 - "ValidadorTest"
Cohesion: 0.10
Nodes (3): Prefijos, ContextoValidacionTest, ValidadorTest

### Community 47 - "Catálogo inicial de reglas de negocio"
Cohesion: 0.15
Nodes (11): Catálogo inicial de reglas de negocio, CLI fe, CoberturaReglasTest, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), GeneradorComprobantes y Mutaciones, Anexos y Estructuras 4.4, Conjunto de reglas 4.4-2026-04 (+3 more)

### Community 49 - "Mutaciones"
Cohesion: 0.18
Nodes (3): Mutaciones, Abierto, Elemento

### Community 51 - "LectorSeguro.java"
Cohesion: 0.07
Nodes (4): Lectura, CatalogoReglas, ConjuntoReglas, Ubicacion

### Community 54 - "comprobante-cr Blueprint"
Cohesion: 0.25
Nodes (8): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), Directriz DM-009-2021 (art. 7), Licencia Apache-2.0, README comprobante-cr

### Community 59 - "EditorXml.tsx"
Cohesion: 0.09
Nodes (27): @codemirror/commands, @codemirror/lang-xml, @codemirror/language, @codemirror/state, @codemirror/view, @lezer/highlight, react, react-dom (+19 more)

### Community 60 - "ServicioValidacion.java"
Cohesion: 0.16
Nodes (3): ControladorValidacion, MotorValidacion, ServicioValidacion

### Community 62 - "api.ts"
Cohesion: 0.18
Nodes (15): codigoPorEstado(), entero(), ErrorValidacion, esObjeto(), hallazgo(), MENSAJES_ERROR, OpcionesValidar, parsearResultado() (+7 more)

### Community 63 - "utilidades.ts"
Cohesion: 0.23
Nodes (13): IDS_CONOCIDOS, ListaHallazgos, Props, ResumenResultado(), Resultado, contar(), formatearBytes(), NOMBRES_TIPO (+5 more)

### Community 65 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

### Community 68 - "LimitadorPorIp"
Cohesion: 0.19
Nodes (3): LimitadorPorIp, Entrada, LimitadorPorIpTest

### Community 72 - "spring"
Cohesion: 0.17
Nodes (12): name, serialization, banner-mode, log-startup-info, add-mappings, indent-output, spring, application (+4 more)

### Community 73 - "tomcat"
Cohesion: 0.18
Nodes (11): enabled, tomcat, max, min-spare, accept-count, connection-timeout, keep-alive-timeout, max-connections (+3 more)

### Community 74 - "api"
Cohesion: 0.18
Nodes (11): api, cola-validacion, cors-origins, hilos-validacion, limite-por-minuto, max-en-curso-por-cliente, proxies-confiables, tamano-maximo-bytes (+3 more)

### Community 75 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowJs, esModuleInterop, incremental, isolatedModules, jsx, lib, module (+11 more)

### Community 77 - "application.yml"
Cohesion: 0.22
Nodes (8): enabled, env, org.apache.xml.security, root, logging, level, management, info

### Community 79 - "web"
Cohesion: 0.25
Nodes (8): default, enabled, access, web, include, endpoints, discovery, exposure

### Community 80 - "error"
Cohesion: 0.25
Nodes (8): include-binding-errors, include-exception, include-message, include-path, include-stacktrace, whitelabel, error, enabled

### Community 83 - "health"
Cohesion: 0.29
Nodes (7): health, access, probes, show-components, show-details, endpoint, enabled

### Community 87 - "server"
Cohesion: 0.33
Nodes (6): enabled, server, compression, forward-headers-strategy, max-http-request-header-size, port

### Community 88 - "org.w3c.dom.Document"
Cohesion: 0.13
Nodes (3): VerificacionFirma, MapaLineas, Posicion

### Community 95 - "TipoComprobante"
Cohesion: 0.10
Nodes (9): OpcionesValidacion, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE, Validador, FirmaDePrueba (+1 more)

### Community 96 - "next"
Cohesion: 0.13
Nodes (9): next, api, cabeceras, config, csp, next@^16.5.1, metadata, mono (+1 more)

### Community 97 - "Validador.tsx"
Cohesion: 0.17
Nodes (15): Pagina(), EditorXml(), Props, SelectorEjemplos(), SIN_HALLAZGOS, Validador(), cargarTexto(), elegirEjemplo() (+7 more)

### Community 101 - "TiempoMaximoTest.java"
Cohesion: 0.13
Nodes (5): CorsTest, ConOrigenes, SinOrigenes, EsquemasNoDisponiblesTest, RegistroSinContenidoTest

### Community 102 - "copiar-datos.mjs"
Cohesion: 0.22
Nodes (4): ejemplos, pares, raiz, web

### Community 103 - "scripts"
Cohesion: 0.25
Nodes (8): scripts, build, dev, e2e, lint, prebuild, start, test

### Community 104 - "ControladorErrores.java"
Cohesion: 0.24
Nodes (3): ControladorErrores, ControladorReglas, Conjunto

### Community 105 - "mvc"
Cohesion: 0.29
Nodes (8): enabled, filter, filter, formcontent, hiddenmethod, problemdetails, enabled, mvc

## Knowledge Gaps
- **36 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `json`, `texto`, `ANEXO`, `CRITERIO_PROPIO` (+31 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 512 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **39 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Hallazgo` connect `Hallazgo` to `.reemplazarTexto`, `FirmaTest`, `CargadorEsquemas`, `org.w3c.dom.Element`, `FeCliTest.java`, `Validar.java`, `Recolector`, `ReglaDeClave`, `.limpiar`, `.codigo`, `LectorSeguro.java`, `list`, `Regla`, `EsquemasRealesTest.java`, `io.github.frandercc1234.comprobantecr.resultado.Ubicacion`, `org.junit.jupiter.api.Test`, `org.junit.jupiter.params.ParameterizedTest`, `ValidadorTest`, `TraductorMensajesXsdTest`, `LectorSeguro.java`, `VerificadorFirma.java`, `FirmaTest.java`, `org.w3c.dom.Document`, `standardcharsets`, `TipoComprobante`?**
  _High betweenness centrality (0.122) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `json`, `texto` to the rest of the system?**
  _36 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `Regla` to `ADR 0001: Descarga de esquemas en el primer uso`, `org.junit.jupiter.params.ParameterizedTest`, `Catálogo de reglas`, `LectorSeguro.java`, `TipoComprobante`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.0773109243697479 - nodes in this community are weakly interconnected._
- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `ADR 0001: Descarga de esquemas en el primer uso`, `Regla`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `DESIGN.md — dirección visual` be split into smaller, more focused modules?**
  _Cohesion score 0.11904761904761904 - nodes in this community are weakly interconnected._