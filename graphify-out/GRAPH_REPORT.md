# Graph Report - comprobante-cr  (2026-12-14)

## Corpus Check
- 236 files · ~121,786 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 61 file(s) not represented in the graph (top: .xml 50, (none) 6, .properties 3)

## Summary
- 2630 nodes · 8585 edges · 116 communities (61 shown, 55 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 774 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `fd57c95c`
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
- .validar
- DescargaYCacheTest
- Módulos Maven
- POM padre
- org.w3c.dom.Document
- FeCliTest
- Catálogo de reglas
- Validar.java
- Recolector
- Regla (interfaz)
- LineaCaso
- ContextoValidacion
- copiar-datos.mjs
- CargadorEsquemas
- io.github.frandercc1234.comprobantecr.resultado.TipoComprobante
- Entorno
- .limpiar
- ReglaDeCalculo
- Verificacion
- .hijo
- java.util.regex.Pattern
- ClaveFecha.java
- list
- CapturaRegistro.java
- ConfiguracionApi.java
- Regla
- ConstructorDom.java
- GeneradorComprobantesTest.java
- org.w3c.dom.Element
- ValidadorTest
- .caso
- ReglaBase
- .leer
- `4.4-2026-04` (vigente)
- .titulo
- org.junit.jupiter.api.Test
- jakarta.servlet.http.HttpServletResponse
- org.junit.jupiter.params.ParameterizedTest
- TraductorMensajesXsdTest
- .desdeP12
- Mutaciones
- .firmar
- Validador.java
- TipoComprobante
- EntradaLs
- .esProblema
- Hallazgo
- ClienteHttp
- EditorXml.tsx
- ErrorDeUso
- api.ts
- Validador.tsx
- PoliticaFirma
- ResumenDesgloseImpuesto
- FirmadorXades.java
- .validar
- LimitadorPorIp
- FiltroEntrada.java
- VerificadorFirma
- TraductorMensajesXsd
- spring
- tomcat
- api
- compilerOptions
- ProteccionesHttpTest
- application.yml
- FeCli
- web
- error
- Catálogo inicial de reglas de negocio
- .call
- health
- TiempoMaximoTest
- ApiApplication
- server
- LimiteProfundidadTest
- layout.tsx
- FirmadorXades
- ValvulaErrores.java
- .clave
- Prefijos
- ConjuntoXsdTest
- catalogo.ts
- .porDefecto
- fragmentos.d.mts
- acerca/page.tsx
- MAX_LINEAS_TROZO
- TiempoMaximoTest.java
- copiar-datos.mjs
- scripts
- ControladorErrores.java
- mvc
- MAX_TROZOS
- Regla
- VerificadorFirma.java
- postcss.config.mjs
- LimiteUsoTest
- comprobante-cr Blueprint
- Revisión de diseño, accesibilidad y responsive (paso 15)
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- capturas.mjs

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

## Communities (116 total, 55 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "ADR 0001: Descarga de esquemas en el primer uso"
Cohesion: 0.19
Nodes (8): ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas, Cambios respecto al blueprint, Consecuencias, Contexto, Decisión, Fuentes oficiales (fuentes.md)

### Community 2 - "package.json"
Cohesion: 0.09
Nodes (28): @axe-core/playwright, eslint, eslint-config-next, @fontsource/ibm-plex-mono, @fontsource/ibm-plex-sans, tailwindcss, @tailwindcss/postcss, @types/node (+20 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.12
Nodes (20): ExportadorCatalogo / reglas.json, Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA), Tipografía IBM Plex Sans/Mono (+12 more)

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 8 - "DescargaYCacheTest"
Cohesion: 0.11
Nodes (6): ArchivoXsd, Descargador, Intento, DescargaYCacheTest, ServidorLocal, Respuesta

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 14 - "Catálogo de reglas"
Cohesion: 0.05
Nodes (43): CABYS-FORMATO, Catálogo de reglas, CLAVE-CONSECUTIVO, CLAVE-DIGITOS, CLAVE-EMISOR, CLAVE-FECHA, CLAVE-PAIS, CLAVE-SITUACION (+35 more)

### Community 16 - "Recolector"
Cohesion: 0.17
Nodes (3): ValidadorXsd, LimiteAlcanzado, Recolector

### Community 17 - "Regla (interfaz)"
Cohesion: 0.13
Nodes (16): API REST (/v1/validar, /v1/reglas), CargadorEsquemas, ContextoValidacion, DetectorTipo, Hallazgo, LectorSeguro (parser XML endurecido), LimiteUsoFilter (Bucket4j por IP), MotorReglas (+8 more)

### Community 18 - "LineaCaso"
Cohesion: 0.17
Nodes (3): LineaCaso, Descuento, Impuesto

### Community 19 - "ContextoValidacion"
Cohesion: 0.09
Nodes (3): Campo, ContextoValidacion, ContextoValidacionTest

### Community 20 - "copiar-datos.mjs"
Cohesion: 0.10
Nodes (22): vitest, vitest@^5.1.2, archivosJava(), casos, dirsPrueba, ejemplos, fuentesOrigen, raiz (+14 more)

### Community 22 - "io.github.frandercc1234.comprobantecr.resultado.TipoComprobante"
Cohesion: 0.07
Nodes (7): GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, Componente, ValidadorFirmaTest

### Community 23 - "Entorno"
Cohesion: 0.13
Nodes (8): Comando, Entorno, Formato, json, texto, Reglas, Validar, Verificar

### Community 25 - "ReglaDeCalculo"
Cohesion: 0.07
Nodes (12): LineaDescuento, LineaExoneracion, LineaSubtotal, LineaTotal, ReglaDeCalculo, ResumenComprobante, ResumenDescuentos, ResumenTotalesVenta (+4 more)

### Community 27 - ".hijo"
Cohesion: 0.13
Nodes (5): LineaBaseImponible, LineaImpuesto, Linea, LineaTarifaCodigo, Montos

### Community 28 - "java.util.regex.Pattern"
Cohesion: 0.11
Nodes (9): ClaveEmisor, CabysFormato, MonedaTipoCambio, ReferenciaDatos, Numeros, CorreoFormato, IdentificacionFormato, Formato (+1 more)

### Community 30 - "list"
Cohesion: 0.14
Nodes (11): LineaImpuestoNeto, LineaMontoTotal, ResumenImpuesto, ResumenImpuestoAsumido, ResumenOtrosCargos, Origen, ANEXO, CRITERIO_PROPIO (+3 more)

### Community 31 - "CapturaRegistro.java"
Cohesion: 0.07
Nodes (22): FiltroRegistroPrivado, CapturaRegistro, ADR 0005: API REST: cliente para el límite de uso, tiempo máximo, tamaño y registro, Condiciones del paso 18 (despliegue), Consecuencias, Contexto, Decisiones, 1. Cómo leer este documento (+14 more)

### Community 32 - "ConfiguracionApi.java"
Cohesion: 0.10
Nodes (3): ConfiguracionApi, ProcesadorCors, PropiedadesApi

### Community 33 - "Regla"
Cohesion: 0.06
Nodes (12): CatalogoReglas, ConjuntoReglas, ExportadorCatalogo, MotorReglas, Regla, CoberturaReglasTest, CatalogoReglasTest, ExportadorCatalogoTest (+4 more)

### Community 36 - "org.w3c.dom.Element"
Cohesion: 0.12
Nodes (10): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Clase, MERCANCIA, SERVICIO (+2 more)

### Community 38 - ".caso"
Cohesion: 0.16
Nodes (3): Multipart, Multipart, Validar

### Community 39 - "ReglaBase"
Cohesion: 0.06
Nodes (16): ClaveConsecutivo, ClaveDigitos, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo, ReglaDeClave, CondicionVenta (+8 more)

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.25
Nodes (8): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 42 - ".titulo"
Cohesion: 0.13
Nodes (3): ControladorValidacion, MotorValidacion, ServicioValidacion

### Community 44 - "jakarta.servlet.http.HttpServletResponse"
Cohesion: 0.13
Nodes (3): ApiException, ManejadorErrores, Problemas

### Community 49 - "Mutaciones"
Cohesion: 0.14
Nodes (3): Mutaciones, Abierto, Elemento

### Community 51 - "Validador.java"
Cohesion: 0.08
Nodes (4): DetectorTipo, Deteccion, Mensajes, Ubicacion

### Community 52 - "TipoComprobante"
Cohesion: 0.10
Nodes (10): OpcionesValidacion, Resultado, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE, Validador (+2 more)

### Community 55 - ".esProblema"
Cohesion: 0.12
Nodes (5): ValidacionApiTest, ErroresYActuator, Reglas, Tamano, TipoDeContenido

### Community 58 - "ClienteHttp"
Cohesion: 0.19
Nodes (3): ClienteHttp, CorsTest, ConOrigenes

### Community 59 - "EditorXml.tsx"
Cohesion: 0.06
Nodes (36): @codemirror/commands, @codemirror/lang-xml, @codemirror/language, @codemirror/state, @codemirror/view, @lezer/highlight, react, react-dom (+28 more)

### Community 62 - "api.ts"
Cohesion: 0.16
Nodes (17): codigoPorEstado(), entero(), ErrorValidacion, esObjeto(), hallazgo(), MENSAJES_ERROR, OpcionesValidar, parsearResultado() (+9 more)

### Community 63 - "Validador.tsx"
Cohesion: 0.14
Nodes (22): Pagina(), EditorXml(), Props, ResumenResultado(), Props, SelectorEjemplos(), SIN_HALLAZGOS, Validador() (+14 more)

### Community 65 - "ResumenDesgloseImpuesto"
Cohesion: 0.31
Nodes (6): ResumenDesgloseImpuesto, Aporte, Declarado, Lectura, Par, Uso

### Community 68 - "LimitadorPorIp"
Cohesion: 0.19
Nodes (3): LimitadorPorIp, Entrada, LimitadorPorIpTest

### Community 69 - "FiltroEntrada.java"
Cohesion: 0.13
Nodes (4): EnCursoPorCliente, FiltroEntrada, FiltroLimiteUso, FiltroRespuesta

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

### Community 81 - "Catálogo inicial de reglas de negocio"
Cohesion: 0.15
Nodes (11): Catálogo inicial de reglas de negocio, CLI fe, CoberturaReglasTest, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), GeneradorComprobantes y Mutaciones, Anexos y Estructuras 4.4, Conjunto de reglas 4.4-2026-04 (+3 more)

### Community 83 - "health"
Cohesion: 0.29
Nodes (7): health, access, probes, show-components, show-details, endpoint, enabled

### Community 87 - "server"
Cohesion: 0.33
Nodes (6): enabled, server, compression, forward-headers-strategy, max-http-request-header-size, port

### Community 89 - "layout.tsx"
Cohesion: 0.11
Nodes (14): next, api, cabeceras, config, csp, metadata, mono, RootLayout() (+6 more)

### Community 96 - "catalogo.ts"
Cohesion: 0.10
Nodes (28): Bloque(), dynamicParams, Ejemplos(), generateMetadata(), PaginaRegla(), Props, metadata, PaginaReglas() (+20 more)

### Community 99 - "acerca/page.tsx"
Cohesion: 0.27
Nodes (5): metadata, PaginaAcerca(), Seccion(), BotonCopiar(), Codigo()

### Community 101 - "TiempoMaximoTest.java"
Cohesion: 0.14
Nodes (3): SinOrigenes, EsquemasNoDisponiblesTest, RegistroSinContenidoTest

### Community 102 - "copiar-datos.mjs"
Cohesion: 0.11
Nodes (13): @playwright/test, @playwright/test@^1.65.2, revisar(), RUTAS, asentar(), cargarEjemplo(), editor(), validar() (+5 more)

### Community 103 - "scripts"
Cohesion: 0.22
Nodes (9): scripts, build, capturas, dev, e2e, lint, prebuild, start (+1 more)

### Community 104 - "ControladorErrores.java"
Cohesion: 0.22
Nodes (3): ControladorErrores, ControladorReglas, Conjunto

### Community 105 - "mvc"
Cohesion: 0.29
Nodes (8): enabled, filter, filter, formcontent, hiddenmethod, problemdetails, enabled, mvc

### Community 108 - "VerificadorFirma.java"
Cohesion: 0.06
Nodes (5): DoctypeEncontrado, DefaultHandler2, FirmaIntegridad, FirmaXades, ReglaDeFirma

### Community 111 - "comprobante-cr Blueprint"
Cohesion: 0.25
Nodes (8): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), Directriz DM-009-2021 (art. 7), Licencia Apache-2.0, README comprobante-cr

### Community 112 - "Revisión de diseño, accesibilidad y responsive (paso 15)"
Cohesion: 0.25
Nodes (7): Cambios hechos en este paso, Capturas, DESIGN.md §10, DESIGN.md §3: prohibiciones, Lo que no se cumple del todo o queda a criterio del autor, Revisión de diseño, accesibilidad y responsive (paso 15), Sin verificar

### Community 117 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

## Knowledge Gaps
- **38 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS`, `json`, `texto` (+33 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 559 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **55 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Hallazgo` connect `Hallazgo` to `.reemplazarTexto`, `FirmaTest`, `org.w3c.dom.Document`, `Validar.java`, `Recolector`, `ContextoValidacion`, `.limpiar`, `ReglaDeCalculo`, `Verificacion`, `.hijo`, `java.util.regex.Pattern`, `ClaveFecha.java`, `list`, `Regla`, `GeneradorComprobantesTest.java`, `org.w3c.dom.Element`, `ValidadorTest`, `ReglaBase`, `org.junit.jupiter.api.Test`, `org.junit.jupiter.params.ParameterizedTest`, `TraductorMensajesXsdTest`, `.firmar`, `Validador.java`, `TipoComprobante`, `FeCli.java`, `FirmaTest.java`, `ResumenDesgloseImpuesto`, `FirmadorXades.java`, `.validar`, `TraductorMensajesXsd`, `CargadorEsquemas.java`, `EsquemasRealesTest.java`, `VerificadorFirma.java`?**
  _High betweenness centrality (0.125) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS` to the rest of the system?**
  _38 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `Regla` to `ADR 0001: Descarga de esquemas en el primer uso`, `org.junit.jupiter.params.ParameterizedTest`, `Catálogo de reglas`, `Validador.java`, `TipoComprobante`?**
  _High betweenness centrality (0.051) - this node is a cross-community bridge._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.09195402298850575 - nodes in this community are weakly interconnected._
- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `ADR 0001: Descarga de esquemas en el primer uso`, `Regla`?**
  _High betweenness centrality (0.047) - this node is a cross-community bridge._
- **Should `DESIGN.md — dirección visual` be split into smaller, more focused modules?**
  _Cohesion score 0.11904761904761904 - nodes in this community are weakly interconnected._