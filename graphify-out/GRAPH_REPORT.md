# Graph Report - comprobante-cr  (2026-12-09)

## Corpus Check
- 225 files · ~116,896 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 61 file(s) not represented in the graph (top: .xml 50, (none) 6, .properties 3)
- WARNING: 61 of 287 files seen (21%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2581 nodes · 8489 edges · 104 communities (58 shown, 46 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 774 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `9088ca27`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- comprobante-cr Blueprint
- package.json
- DESIGN.md — dirección visual
- .reemplazarTexto
- FirmaTest
- ADR 0003: Límite de tamaño del XML en core
- .sinXsd
- CargadorEsquemas
- Módulos Maven
- POM padre
- VerificadorFirma
- FeCliTest.java
- FeCliTest
- Catálogo de reglas
- PrepararEsquemas.java
- Recolector
- Regla (interfaz)
- LineaCaso
- ReglaDeClave
- org.junit.jupiter.params.ParameterizedTest
- java.util.regex.Pattern
- io.github.frandercc1234.comprobantecr.resultado.TipoComprobante
- FeCli.java
- .limpiar
- ReglaDeCalculo
- Verificacion
- .hijo
- LectorSeguro.java
- Severidad
- CapturaRegistro.java
- ConfiguracionApi.java
- Regla
- ConstructorDom.java
- Catálogo de reglas contrastado con el Anexo 4.4
- org.w3c.dom.Element
- .caso
- ReglaBase
- .leer
- `4.4-2026-04` (vigente)
- .titulo
- org.junit.jupiter.api.Test
- jakarta.servlet.http.HttpServletResponse
- org.junit.jupiter.params.ParameterizedTest
- TraductorMensajesXsdTest
- java.security.cert.X509Certificate
- .revisar
- Mutaciones
- .firmar
- Validador
- Descarga de XSD con verificación SHA-256
- .esProblema
- .firmar
- ContextoValidacion
- ClienteHttp
- EditorXml.tsx
- ServicioValidacion.java
- ErrorDeUso
- api.ts
- utilidades.ts
- PoliticaFirma
- Regla
- .clave
- LimitadorPorIp
- FiltroEntrada.java
- .evaluar
- FechaFutura.java
- spring
- tomcat
- api
- compilerOptions
- ProteccionesHttpTest
- application.yml
- .detectar
- web
- error
- ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas
- health
- TiempoMaximoTest
- ApiApplication
- server
- FirmadorXades
- ValvulaErrores.java
- Prefijos
- ConjuntoXsdTest
- TipoComprobante
- catalogo.ts
- Validador.tsx
- fragmentos.d.mts
- MAX_LINEAS_TROZO
- TiempoMaximoTest.java
- copiar-datos.mjs
- scripts
- ControladorReglas
- mvc
- MAX_TROZOS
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
- `Notas de implementación del paso 10` --references--> `FiltroRegistroPrivado`  [INFERRED]
  docs/catalogo-reglas.md → api/src/main/java/io/github/frandercc1234/comprobantecr/api/FiltroRegistroPrivado.java
- `Notas de implementación del paso 10` --references--> `RegistroSinContenidoTest`  [INFERRED]
  docs/catalogo-reglas.md → api/src/test/java/io/github/frandercc1234/comprobantecr/api/RegistroSinContenidoTest.java
- `Catálogo de reglas` --references--> `CoberturaReglasTest`  [INFERRED]
  docs/reglas.md → core/src/test/java/io/github/frandercc1234/comprobantecr/CoberturaReglasTest.java

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Decisión de no redistribuir y descargar XSD verificados** — docs_fuentes_directriz_dm_009_2021, docs_fuentes_ley_6683_art_75, docs_fuentes_no_redistribuir, docs_adr_0001_descarga_de_esquemas_en_primer_uso_adr_0001, docs_adr_0001_descarga_de_esquemas_en_primer_uso_descarga_verificada_sha256 [EXTRACTED 1.00]
- **Flujo de validar: lectura, tipo, XSD, reglas, resultado** — claude_lectorseguro, claude_detectortipo, claude_validadorxsd, claude_motorreglas, claude_resultado [EXTRACTED 1.00]
- **Metáfora de la hoja de revisión en la UI** — design_hoja_de_revision, design_anotacion_hallazgo, design_sello_resultado, design_paleta, design_tipografia [INFERRED 0.85]

## Communities (104 total, 46 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "comprobante-cr Blueprint"
Cohesion: 0.09
Nodes (20): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual (+12 more)

### Community 2 - "package.json"
Cohesion: 0.08
Nodes (28): eslint, eslint-config-next, @fontsource/ibm-plex-mono, @fontsource/ibm-plex-sans, @playwright/test, tailwindcss, @tailwindcss/postcss, @types/node (+20 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.13
Nodes (18): ExportadorCatalogo / reglas.json, LectorSeguro (parser XML endurecido), Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA) (+10 more)

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - ".sinXsd"
Cohesion: 0.07
Nodes (6): LimiteProfundidadTest, LimiteTamanoTest, OpcionesValidacionTest, ValidadorReglasTest, ValidadorTest, EsquemasRealesTest

### Community 8 - "CargadorEsquemas"
Cohesion: 0.06
Nodes (10): PrepararEsquemas, CargadorEsquemas, EntradaLs, ConjuntoXsd, ArchivoXsd, Descargador, Intento, DescargaYCacheTest (+2 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 14 - "Catálogo de reglas"
Cohesion: 0.05
Nodes (43): CABYS-FORMATO, Catálogo de reglas, CLAVE-CONSECUTIVO, CLAVE-DIGITOS, CLAVE-EMISOR, CLAVE-FECHA, CLAVE-PAIS, CLAVE-SITUACION (+35 more)

### Community 16 - "Recolector"
Cohesion: 0.11
Nodes (4): TraductorMensajesXsd, ValidadorXsd, LimiteAlcanzado, Recolector

### Community 17 - "Regla (interfaz)"
Cohesion: 0.09
Nodes (23): API REST (/v1/validar, /v1/reglas), Catálogo inicial de reglas de negocio, CLI fe, CoberturaReglasTest, ContextoValidacion, DetectorTipo, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma) (+15 more)

### Community 18 - "LineaCaso"
Cohesion: 0.16
Nodes (3): LineaCaso, Descuento, Impuesto

### Community 19 - "ReglaDeClave"
Cohesion: 0.11
Nodes (6): ClaveFecha, ClavePais, ConsecutivoFormato, ReglaDeClave, Campo, Hallazgo

### Community 21 - "java.util.regex.Pattern"
Cohesion: 0.14
Nodes (7): ClaveEmisor, FechaHora, MonedaTipoCambio, Numeros, IdentificacionFormato, Formato, TelefonoFormato

### Community 22 - "io.github.frandercc1234.comprobantecr.resultado.TipoComprobante"
Cohesion: 0.06
Nodes (7): GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, Componente, ValidadorFirmaTest

### Community 23 - "FeCli.java"
Cohesion: 0.05
Nodes (11): Comando, Entorno, FeCli, Version, Firmar, Formato, json, texto (+3 more)

### Community 24 - ".limpiar"
Cohesion: 0.13
Nodes (3): Archivos, Json, Texto

### Community 25 - "ReglaDeCalculo"
Cohesion: 0.05
Nodes (24): LineaBaseImponible, LineaDescuento, LineaExoneracion, LineaImpuestoNeto, LineaMontoTotal, LineaSubtotal, LineaTarifaCodigo, LineaTotal (+16 more)

### Community 28 - "LectorSeguro.java"
Cohesion: 0.09
Nodes (6): LectorSeguro, DoctypeEncontrado, DefaultHandler2, Lectura, Mensajes, Ubicacion

### Community 29 - "Severidad"
Cohesion: 0.18
Nodes (6): Origen, ANEXO, CRITERIO_PROPIO, Severidad, ADVERTENCIA, ERROR

### Community 31 - "CapturaRegistro.java"
Cohesion: 0.16
Nodes (3): FiltroRegistroPrivado, CapturaRegistro, Decisiones

### Community 32 - "ConfiguracionApi.java"
Cohesion: 0.08
Nodes (3): ConfiguracionApi, ProcesadorCors, PropiedadesApi

### Community 33 - "Regla"
Cohesion: 0.07
Nodes (9): ExportadorCatalogo, MotorReglas, Regla, CoberturaReglasTest, ExportadorCatalogoTest, JsonMinimo, MotorReglasTest, ReglaRota (+1 more)

### Community 34 - "ConstructorDom.java"
Cohesion: 0.12
Nodes (3): ConstructorDom, MapaLineas, Posicion

### Community 35 - "Catálogo de reglas contrastado con el Anexo 4.4"
Cohesion: 0.13
Nodes (15): 1. Cómo leer este documento, 2. Reglas del conjunto `4.4-2026-04`, 3. Reglas eliminadas, 4. Reglas nuevas respecto al blueprint, 5. Segunda versión, 6. Discrepancias entre Anexo, XSD y `fuentes.md`, 7. Tolerancia e interpretación de la exoneración, Catálogo de reglas contrastado con el Anexo 4.4 (+7 more)

### Community 36 - "org.w3c.dom.Element"
Cohesion: 0.13
Nodes (14): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Clase, MERCANCIA, SERVICIO (+6 more)

### Community 38 - ".caso"
Cohesion: 0.17
Nodes (3): Multipart, Multipart, Validar

### Community 39 - "ReglaBase"
Cohesion: 0.08
Nodes (11): CabysFormato, CondicionVenta, CondicionVentaTrece, FechaFormato, MedioPago, OtrosCargos, ReferenciaDatos, ValorPositivo (+3 more)

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.25
Nodes (8): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 44 - "jakarta.servlet.http.HttpServletResponse"
Cohesion: 0.12
Nodes (3): ApiException, ManejadorErrores, Problemas

### Community 49 - "Mutaciones"
Cohesion: 0.18
Nodes (3): Mutaciones, Abierto, Elemento

### Community 51 - "Validador"
Cohesion: 0.13
Nodes (4): CatalogoReglas, ConjuntoReglas, Validador, CatalogoReglasTest

### Community 54 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.33
Nodes (6): CargadorEsquemas, ValidadorXsd, Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 55 - ".esProblema"
Cohesion: 0.13
Nodes (5): ValidacionApiTest, ErroresYActuator, Reglas, Tamano, TipoDeContenido

### Community 59 - "EditorXml.tsx"
Cohesion: 0.10
Nodes (24): @codemirror/commands, @codemirror/lang-xml, @codemirror/language, @codemirror/state, @codemirror/view, @lezer/highlight, react, react-dom (+16 more)

### Community 62 - "api.ts"
Cohesion: 0.21
Nodes (14): codigoPorEstado(), entero(), ErrorValidacion, esObjeto(), hallazgo(), MENSAJES_ERROR, OpcionesValidar, parsearResultado() (+6 more)

### Community 63 - "utilidades.ts"
Cohesion: 0.18
Nodes (17): Marca, Props, IDS_CONOCIDOS, ListaHallazgos, Props, Props, ResumenResultado(), Hallazgo (+9 more)

### Community 67 - ".clave"
Cohesion: 0.13
Nodes (4): EnCursoPorCliente, FiltroLimiteUso, ResolutorIp, ResolutorIpTest

### Community 68 - "LimitadorPorIp"
Cohesion: 0.19
Nodes (3): LimitadorPorIp, Entrada, LimitadorPorIpTest

### Community 69 - "FiltroEntrada.java"
Cohesion: 0.17
Nodes (3): ControladorErrores, FiltroEntrada, FiltroRespuesta

### Community 70 - ".evaluar"
Cohesion: 0.17
Nodes (4): ResumenTotalesVenta, Nombres, Rango, Suma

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

### Community 81 - "ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas"
Cohesion: 0.40
Nodes (5): ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas, Cambios respecto al blueprint, Consecuencias, Contexto, Decisión

### Community 83 - "health"
Cohesion: 0.29
Nodes (7): health, access, probes, show-components, show-details, endpoint, enabled

### Community 87 - "server"
Cohesion: 0.33
Nodes (6): enabled, server, compression, forward-headers-strategy, max-http-request-header-size, port

### Community 95 - "TipoComprobante"
Cohesion: 0.11
Nodes (9): OpcionesValidacion, Resultado, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE, FirmaDePrueba (+1 more)

### Community 96 - "catalogo.ts"
Cohesion: 0.05
Nodes (43): next, api, cabeceras, config, csp, metadata, PaginaAcerca(), Seccion() (+35 more)

### Community 97 - "Validador.tsx"
Cohesion: 0.16
Nodes (16): Pagina(), EditorXml(), Props, SelectorEjemplos(), SIN_HALLAZGOS, Validador(), cargarTexto(), elegirEjemplo() (+8 more)

### Community 101 - "TiempoMaximoTest.java"
Cohesion: 0.22
Nodes (5): CorsTest, ConOrigenes, SinOrigenes, EsquemasNoDisponiblesTest, RegistroSinContenidoTest

### Community 102 - "copiar-datos.mjs"
Cohesion: 0.09
Nodes (22): vitest, vitest@^5.1.2, archivosJava(), casos, dirsPrueba, ejemplos, fuentesOrigen, raiz (+14 more)

### Community 103 - "scripts"
Cohesion: 0.25
Nodes (8): scripts, build, dev, e2e, lint, prebuild, start, test

### Community 105 - "mvc"
Cohesion: 0.29
Nodes (8): enabled, filter, filter, formcontent, hiddenmethod, problemdetails, enabled, mvc

## Knowledge Gaps
- **38 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS`, `FACTURA`, `NOTA_CREDITO` (+33 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 542 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **46 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Hallazgo` connect `ReglaDeClave` to `.reemplazarTexto`, `FirmaTest`, `.sinXsd`, `FeCliTest.java`, `Recolector`, `org.junit.jupiter.params.ParameterizedTest`, `java.util.regex.Pattern`, `FeCli.java`, `.limpiar`, `Verificacion`, `.hijo`, `LectorSeguro.java`, `Severidad`, `list`, `Regla`, `ConstructorDom.java`, `org.w3c.dom.Element`, `.camino`, `ReglaBase`, `org.junit.jupiter.api.Test`, `org.junit.jupiter.params.ParameterizedTest`, `TraductorMensajesXsdTest`, `java.security.cert.X509Certificate`, `.revisar`, `.firmar`, `Validador`, `VerificadorFirma.java`, `ContextoValidacion`, `VerificadorFirma.java`, `.evaluar`, `FechaFutura.java`, `.detectar`, `org.w3c.dom.Document`, `TipoComprobante`?**
  _High betweenness centrality (0.129) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS` to the rest of the system?**
  _38 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `Regla` to `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas`, `Validador`, `org.junit.jupiter.params.ParameterizedTest`, `Catálogo de reglas`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `comprobante-cr Blueprint` be split into smaller, more focused modules?**
  _Cohesion score 0.09116809116809117 - nodes in this community are weakly interconnected._
- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `comprobante-cr Blueprint`, `Regla`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.07563025210084033 - nodes in this community are weakly interconnected._