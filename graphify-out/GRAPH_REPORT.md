# Graph Report - comprobante-cr  (2026-12-15)

## Corpus Check
- 244 files · ~125,728 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 61 file(s) not represented in the graph (top: .xml 50, (none) 6, .properties 3)

## Summary
- 2686 nodes · 8713 edges · 113 communities (63 shown, 50 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 786 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `3a2050be`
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
- org.w3c.dom.Document
- FeCliTest.java
- FeCliTest
- Catálogo de reglas
- ServicioValidacion.java
- Recolector
- Regla (interfaz)
- LineaCaso
- ReglaDeClave
- copiar-datos.mjs
- LectorSeguro.java
- .generar
- Entorno
- .limpiar
- ReglaDeFirma
- Verificacion
- org.w3c.dom.Element
- ReglaBase
- .firmar
- Hallazgo
- CapturaRegistro.java
- ConfiguracionApi.java
- Regla
- ConstructorDom.java
- EntradaLs
- CargadorEsquemas
- ValidadorTest
- .esProblema
- .porDefecto
- .leer
- `4.4-2026-04` (vigente)
- .titulo
- org.junit.jupiter.api.Test
- jakarta.servlet.http.HttpServletResponse
- ReglasDocumentoTest
- TraductorMensajesXsdTest
- org.junit.jupiter.params.ParameterizedTest
- Mutaciones
- .verificar
- ioexception
- TipoComprobante
- LimiteProfundidadTest
- Métricas
- ErroresYActuator
- .firmar
- Hallazgo
- EditorXml.tsx
- .motorLento
- ErrorDeUso
- api.ts
- Validador.tsx
- PoliticaFirma
- ResumenDesgloseImpuesto
- Regla
- LimitadorPorIp
- FiltroEntrada.java
- dependencies
- TraductorMensajesXsd
- spring
- tomcat
- api
- compilerOptions
- .evaluar
- application.yml
- FeCli
- web
- error
- tipos.ts
- .call
- health
- correr.sh
- LineaDescuento
- ApiApplication
- server
- LineaImpuestoNeto
- layout.tsx
- FirmadorXades
- ValvulaErrores.java
- .clave
- ResumenDescuentos
- .porDefecto
- catalogo.ts
- Catálogo de reglas contrastado con el Anexo 4.4
- fragmentos.d.mts
- acerca/page.tsx
- MAX_LINEAS_TROZO
- TiempoMaximoTest.java
- copiar-datos.mjs
- scripts
- ControladorErrores.java
- mvc
- MAX_TROZOS
- colores.test.ts
- postcss.config.mjs
- Revisión de diseño, accesibilidad y responsive (paso 15)
- Descarga de XSD con verificación SHA-256
- capturas.mjs
- ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas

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

## Communities (113 total, 50 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "comprobante-cr Blueprint"
Cohesion: 0.09
Nodes (20): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual (+12 more)

### Community 2 - "package.json"
Cohesion: 0.09
Nodes (29): @axe-core/playwright, eslint, eslint-config-next, @fontsource/ibm-plex-mono, @fontsource/ibm-plex-sans, tailwindcss, @tailwindcss/postcss, @types/node (+21 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.13
Nodes (18): ExportadorCatalogo / reglas.json, LectorSeguro (parser XML endurecido), Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA) (+10 more)

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 8 - "CargadorEsquemas"
Cohesion: 0.08
Nodes (8): ConjuntoXsd, ArchivoXsd, Descargador, Intento, ConjuntoXsdTest, DescargaYCacheTest, ServidorLocal, Respuesta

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
Cohesion: 0.09
Nodes (23): API REST (/v1/validar, /v1/reglas), Catálogo inicial de reglas de negocio, CLI fe, CoberturaReglasTest, ContextoValidacion, DetectorTipo, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma) (+15 more)

### Community 18 - "LineaCaso"
Cohesion: 0.16
Nodes (3): LineaCaso, Descuento, Impuesto

### Community 19 - "ReglaDeClave"
Cohesion: 0.08
Nodes (10): ClaveConsecutivo, ClaveDigitos, ClaveEmisor, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo (+2 more)

### Community 20 - "copiar-datos.mjs"
Cohesion: 0.10
Nodes (23): vitest, vitest@^5.1.2, archivosJava(), benchResultados, casos, dirsPrueba, ejemplos, fuentesOrigen (+15 more)

### Community 21 - "LectorSeguro.java"
Cohesion: 0.08
Nodes (8): DetectorTipo, Deteccion, LectorSeguro, DoctypeEncontrado, DefaultHandler2, Lectura, Mensajes, Ubicacion

### Community 22 - ".generar"
Cohesion: 0.05
Nodes (9): PrimeraValidacion, ValidacionBench, GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, Componente (+1 more)

### Community 23 - "Entorno"
Cohesion: 0.13
Nodes (8): Comando, Entorno, Formato, json, texto, Reglas, Validar, Verificar

### Community 25 - "ReglaDeFirma"
Cohesion: 0.25
Nodes (3): FirmaIntegridad, FirmaXades, ReglaDeFirma

### Community 27 - "org.w3c.dom.Element"
Cohesion: 0.06
Nodes (19): Clase, MERCANCIA, SERVICIO, LineaBaseImponible, LineaExoneracion, LineaImpuesto, Linea, LineaMontoTotal (+11 more)

### Community 28 - "ReglaBase"
Cohesion: 0.06
Nodes (16): CabysFormato, CondicionVenta, CondicionVentaTrece, FechaFormato, FechaFutura, FechaHora, MedioPago, MonedaTipoCambio (+8 more)

### Community 30 - "Hallazgo"
Cohesion: 0.13
Nodes (11): ResumenImpuesto, ResumenImpuestoAsumido, ResumenOtrosCargos, FirmaPresente, Origen, ANEXO, CRITERIO_PROPIO, Hallazgo (+3 more)

### Community 31 - "CapturaRegistro.java"
Cohesion: 0.16
Nodes (3): FiltroRegistroPrivado, CapturaRegistro, Decisiones

### Community 32 - "ConfiguracionApi.java"
Cohesion: 0.09
Nodes (3): ConfiguracionApi, ProcesadorCors, PropiedadesApi

### Community 33 - "Regla"
Cohesion: 0.06
Nodes (9): MotorReglas, Regla, CoberturaReglasTest, ContextoValidacionTest, ExportadorCatalogoTest, JsonMinimo, MotorReglasTest, ReglaRota (+1 more)

### Community 38 - ".esProblema"
Cohesion: 0.05
Nodes (11): ClienteHttp, Multipart, LimiteUsoTest, ProteccionesHttpTest, TiempoMaximoTest, ValidacionApiTest, Multipart, Reglas (+3 more)

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.25
Nodes (8): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 42 - ".titulo"
Cohesion: 0.16
Nodes (3): ControladorValidacion, MotorValidacion, ServicioValidacion

### Community 44 - "jakarta.servlet.http.HttpServletResponse"
Cohesion: 0.12
Nodes (3): ApiException, ManejadorErrores, Problemas

### Community 49 - "Mutaciones"
Cohesion: 0.13
Nodes (3): Mutaciones, Abierto, Elemento

### Community 51 - "ioexception"
Cohesion: 0.11
Nodes (4): CatalogoReglas, ConjuntoReglas, ExportadorCatalogo, CatalogoReglasTest

### Community 52 - "TipoComprobante"
Cohesion: 0.09
Nodes (10): OpcionesValidacion, Resultado, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE, Validador (+2 more)

### Community 54 - "Métricas"
Cohesion: 0.25
Nodes (7): Cantidades, Cómo repetir, Metodología, Máquina y entorno, Métricas, Primera validación (JVM nueva), Tiempo de validación

### Community 57 - "Hallazgo"
Cohesion: 0.06
Nodes (8): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, LineaTarifaCodigo, ContextoValidacion, ValorPositivo

### Community 59 - "EditorXml.tsx"
Cohesion: 0.09
Nodes (22): react, campoMarcas, EstadoMarcas, EVENTO_GEOMETRIA, fijarActiva, fijarMarcas, ManejadorEditor, Marca (+14 more)

### Community 62 - "api.ts"
Cohesion: 0.18
Nodes (16): codigoPorEstado(), entero(), ErrorValidacion, esObjeto(), hallazgo(), MENSAJES_ERROR, OpcionesValidar, parsearResultado() (+8 more)

### Community 63 - "Validador.tsx"
Cohesion: 0.21
Nodes (13): Pagina(), EditorXml(), Props, SelectorEjemplos(), SIN_HALLAZGOS, Validador(), cargarTexto(), elegirEjemplo() (+5 more)

### Community 65 - "ResumenDesgloseImpuesto"
Cohesion: 0.31
Nodes (6): ResumenDesgloseImpuesto, Aporte, Declarado, Lectura, Par, Uso

### Community 68 - "LimitadorPorIp"
Cohesion: 0.19
Nodes (3): LimitadorPorIp, Entrada, LimitadorPorIpTest

### Community 69 - "FiltroEntrada.java"
Cohesion: 0.13
Nodes (4): EnCursoPorCliente, FiltroEntrada, FiltroLimiteUso, FiltroRespuesta

### Community 70 - "dependencies"
Cohesion: 0.12
Nodes (17): @codemirror/commands, @codemirror/lang-xml, @codemirror/language, @codemirror/state, @codemirror/view, @lezer/highlight, react-dom, dependencies (+9 more)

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

### Community 81 - "tipos.ts"
Cohesion: 0.28
Nodes (10): Props, ResumenResultado(), Resultado, Ubicacion, contar(), formatearBytes(), NOMBRES_TIPO, nombreTipo() (+2 more)

### Community 83 - "health"
Cohesion: 0.29
Nodes (7): health, access, probes, show-components, show-details, endpoint, enabled

### Community 87 - "server"
Cohesion: 0.33
Nodes (6): enabled, server, compression, forward-headers-strategy, max-http-request-header-size, port

### Community 89 - "layout.tsx"
Cohesion: 0.11
Nodes (14): next, api, cabeceras, config, csp, metadata, mono, RootLayout() (+6 more)

### Community 90 - "FirmadorXades"
Cohesion: 0.13
Nodes (3): FirmadorXades, Algoritmos, Credencial

### Community 96 - "catalogo.ts"
Cohesion: 0.10
Nodes (28): Bloque(), dynamicParams, Ejemplos(), generateMetadata(), PaginaRegla(), Props, metadata, PaginaReglas() (+20 more)

### Community 97 - "Catálogo de reglas contrastado con el Anexo 4.4"
Cohesion: 0.13
Nodes (15): 1. Cómo leer este documento, 2. Reglas del conjunto `4.4-2026-04`, 3. Reglas eliminadas, 4. Reglas nuevas respecto al blueprint, 5. Segunda versión, 6. Discrepancias entre Anexo, XSD y `fuentes.md`, 7. Tolerancia e interpretación de la exoneración, Catálogo de reglas contrastado con el Anexo 4.4 (+7 more)

### Community 99 - "acerca/page.tsx"
Cohesion: 0.26
Nodes (6): formatoMs(), metadata, PaginaAcerca(), Seccion(), BotonCopiar(), Codigo()

### Community 101 - "TiempoMaximoTest.java"
Cohesion: 0.13
Nodes (5): CorsTest, ConOrigenes, SinOrigenes, EsquemasNoDisponiblesTest, RegistroSinContenidoTest

### Community 102 - "copiar-datos.mjs"
Cohesion: 0.13
Nodes (17): @playwright/test, axeSeCae(), revisar(), RUTAS, asentar(), cargarEjemplo(), editor(), hidratada() (+9 more)

### Community 103 - "scripts"
Cohesion: 0.22
Nodes (9): scripts, build, capturas, dev, e2e, lint, prebuild, start (+1 more)

### Community 104 - "ControladorErrores.java"
Cohesion: 0.24
Nodes (3): ControladorErrores, ControladorReglas, Conjunto

### Community 105 - "mvc"
Cohesion: 0.29
Nodes (8): enabled, filter, filter, formcontent, hiddenmethod, problemdetails, enabled, mvc

### Community 107 - "colores.test.ts"
Cohesion: 0.22
Nodes (8): archivos, hexFueraDeTabla(), literales(), PERMITIDOS, PROHIBIDO, SRC, TABLA, WEB

### Community 112 - "Revisión de diseño, accesibilidad y responsive (paso 15)"
Cohesion: 0.22
Nodes (8): Ajustes posteriores al paso 15, Cambios hechos en este paso, Capturas, DESIGN.md §10, DESIGN.md §3: prohibiciones, Lo que no se cumple del todo o queda a criterio del autor, Revisión de diseño, accesibilidad y responsive (paso 15), Sin verificar

### Community 117 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.33
Nodes (6): CargadorEsquemas, ValidadorXsd, Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 120 - "ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas"
Cohesion: 0.40
Nodes (5): ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas, Cambios respecto al blueprint, Consecuencias, Contexto, Decisión

## Knowledge Gaps
- **38 isolated node(s):** `io.github.frandercc1234:comprobante-cr-bench`, `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS`, `ANEXO` (+33 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 578 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **50 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Hallazgo` connect `Hallazgo` to `.reemplazarTexto`, `FirmaTest`, `org.w3c.dom.Document`, `FeCliTest.java`, `Recolector`, `ReglaDeClave`, `LectorSeguro.java`, `.limpiar`, `Verificacion`, `org.w3c.dom.Element`, `ReglaBase`, `.firmar`, `Regla`, `ValidadorTest`, `org.junit.jupiter.api.Test`, `ReglasDocumentoTest`, `TraductorMensajesXsdTest`, `org.junit.jupiter.params.ParameterizedTest`, `.verificar`, `ioexception`, `TipoComprobante`, `Hallazgo`, `ResumenDesgloseImpuesto`, `VerificadorFirma.java`, `TraductorMensajesXsd`, `.evaluar`, `.porDefecto`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-bench`, `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO` to the rest of the system?**
  _38 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `Regla` to `Catálogo de reglas`, `org.junit.jupiter.params.ParameterizedTest`, `ioexception`, `TipoComprobante`, `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `comprobante-cr Blueprint` be split into smaller, more focused modules?**
  _Cohesion score 0.09116809116809117 - nodes in this community are weakly interconnected._
- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `comprobante-cr Blueprint`, `Regla`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.08817204301075268 - nodes in this community are weakly interconnected._