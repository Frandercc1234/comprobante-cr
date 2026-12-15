# Graph Report - comprobante-cr  (2026-12-15)

## Corpus Check
- 244 files · ~126,885 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 61 file(s) not represented in the graph (top: .xml 50, (none) 6, .properties 3)

## Summary
- 2718 nodes · 8763 edges · 114 communities (72 shown, 42 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 786 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `00110103`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- with
- comprobante-cr Blueprint
- package.json
- DESIGN.md — dirección visual
- .reemplazarTexto
- FirmaTest
- ADR 0003: Límite de tamaño del XML en core
- .porDefecto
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
- ReglaDeCalculo
- .evaluar
- Hallazgo
- CapturaRegistro.java
- ConfiguracionApi.java
- Regla
- ConstructorDom.java
- .evaluar
- .escribir
- ValidadorTest
- .esProblema
- .leer
- `4.4-2026-04` (vigente)
- .titulo
- org.junit.jupiter.api.Test
- jakarta.servlet.http.HttpServletResponse
- ReglasDocumentoTest
- steps
- .decimal
- org.junit.jupiter.api.Test
- Terminos
- ioexception
- TipoComprobante
- api-docker
- cli-smoke
- web
- Hallazgo
- on
- EditorXml.tsx
- ManejadorEditor
- ErrorDeUso
- api.ts
- Validador.tsx
- PoliticaFirma
- ResumenDesgloseImpuesto
- Prefijos
- LimitadorPorIp
- FiltroEntrada.java
- dependencies
- TraductorMensajesXsd
- spring
- tomcat
- api
- compilerOptions
- jobs
- application.yml
- FeCli
- web
- error
- tipos.ts
- .call
- health
- correr.sh
- .detectar
- ApiApplication
- server
- descarga-real
- layout.tsx
- FirmadorXades
- ValvulaErrores.java
- .clave
- standardcharsets
- java
- eslint-config-next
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
- focoVisible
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

## Communities (114 total, 42 thin omitted)

### Community 0 - "with"
Cohesion: 0.17
Nodes (12): with, cache, cache-dependency-path, distribution, if-no-files-found, java-version, key, name (+4 more)

### Community 1 - "comprobante-cr Blueprint"
Cohesion: 0.09
Nodes (20): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual (+12 more)

### Community 2 - "package.json"
Cohesion: 0.10
Nodes (26): @axe-core/playwright, eslint, @fontsource/ibm-plex-mono, @fontsource/ibm-plex-sans, tailwindcss, @tailwindcss/postcss, @types/node, @types/react (+18 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.13
Nodes (18): ExportadorCatalogo / reglas.json, LectorSeguro (parser XML endurecido), Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA) (+10 more)

### Community 5 - "FirmaTest"
Cohesion: 0.07
Nodes (7): Algoritmos, VerificacionFirma, Credencial, FiltroYEnvolturaTest, FirmaArtesanal, FirmaTest, P12

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - ".porDefecto"
Cohesion: 0.07
Nodes (13): LimiteProfundidadTest, LimiteTamanoTest, OpcionesValidacionTest, ValidadorReglasTest, Regla, EsquemasRealesTest, Cantidades, Cómo repetir (+5 more)

### Community 8 - "CargadorEsquemas"
Cohesion: 0.05
Nodes (11): PrepararEsquemas, CargadorEsquemas, EntradaLs, ConjuntoXsd, ArchivoXsd, Descargador, Intento, ConjuntoXsdTest (+3 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 11 - "org.w3c.dom.Document"
Cohesion: 0.17
Nodes (3): Lectura, MapaLineas, Posicion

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
Cohesion: 0.15
Nodes (3): LineaCaso, Descuento, Impuesto

### Community 19 - "ReglaDeClave"
Cohesion: 0.08
Nodes (10): ClaveConsecutivo, ClaveDigitos, ClaveEmisor, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo (+2 more)

### Community 20 - "copiar-datos.mjs"
Cohesion: 0.07
Nodes (29): archivosJava(), benchResultados, casos, dirsPrueba, ejemplos, fuentesOrigen, raiz, reglasDestino (+21 more)

### Community 21 - "LectorSeguro.java"
Cohesion: 0.13
Nodes (3): LectorSeguro, DoctypeEncontrado, DefaultHandler2

### Community 22 - ".generar"
Cohesion: 0.05
Nodes (9): PrimeraValidacion, ValidacionBench, GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, Componente (+1 more)

### Community 23 - "Entorno"
Cohesion: 0.13
Nodes (8): Comando, Entorno, Formato, json, texto, Reglas, Validar, Verificar

### Community 25 - "ReglaDeFirma"
Cohesion: 0.25
Nodes (3): FirmaIntegridad, FirmaXades, ReglaDeFirma

### Community 27 - "ReglaDeCalculo"
Cohesion: 0.06
Nodes (16): LineaDescuento, LineaExoneracion, LineaImpuestoNeto, LineaMontoTotal, LineaSubtotal, LineaTarifaCodigo, LineaTotal, ReglaDeCalculo (+8 more)

### Community 30 - "Hallazgo"
Cohesion: 0.08
Nodes (23): CabysFormato, CondicionVenta, CondicionVentaTrece, FechaFormato, MedioPago, MonedaTipoCambio, OtrosCargos, ReferenciaDatos (+15 more)

### Community 31 - "CapturaRegistro.java"
Cohesion: 0.16
Nodes (3): FiltroRegistroPrivado, CapturaRegistro, Decisiones

### Community 32 - "ConfiguracionApi.java"
Cohesion: 0.09
Nodes (3): ConfiguracionApi, ProcesadorCors, PropiedadesApi

### Community 33 - "Regla"
Cohesion: 0.06
Nodes (9): Reglas, ExportadorCatalogo, MotorReglas, Regla, CoberturaReglasTest, ExportadorCatalogoTest, JsonMinimo, MotorReglasTest (+1 more)

### Community 35 - ".evaluar"
Cohesion: 0.25
Nodes (4): ResumenTotalesVenta, Nombres, Rango, Suma

### Community 38 - ".esProblema"
Cohesion: 0.06
Nodes (10): ClienteHttp, Multipart, LimiteUsoTest, ProteccionesHttpTest, TiempoMaximoTest, ValidacionApiTest, Multipart, Tamano (+2 more)

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.25
Nodes (8): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 42 - ".titulo"
Cohesion: 0.18
Nodes (3): ControladorValidacion, MotorValidacion, ServicioValidacion

### Community 46 - "steps"
Cohesion: 0.47
Nodes (9): steps, steps, steps, steps, if, name, run, uses (+1 more)

### Community 49 - "org.junit.jupiter.api.Test"
Cohesion: 0.08
Nodes (5): ErroresYActuator, Mutaciones, Abierto, Elemento, TraductorMensajesXsdTest

### Community 50 - "Terminos"
Cohesion: 0.33
Nodes (6): vitest, vitest@^5.1.2, Terminos(), partirTerminos(), Trozo, terminos()

### Community 51 - "ioexception"
Cohesion: 0.15
Nodes (4): CatalogoReglas, ConjuntoReglas, Mensajes, CatalogoReglasTest

### Community 52 - "TipoComprobante"
Cohesion: 0.09
Nodes (9): OpcionesValidacion, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE, Validador, FirmaDePrueba (+1 more)

### Community 54 - "api-docker"
Cohesion: 0.25
Nodes (8): env, if, permissions, runs-on, timeout-minutes, CONTENEDOR, IMAGEN, api-docker

### Community 55 - "cli-smoke"
Cohesion: 0.25
Nodes (8): needs, permissions, runs-on, timeout-minutes, cli-smoke, permissions, contents, permissions

### Community 56 - "web"
Cohesion: 0.29
Nodes (7): run, web, working-directory, defaults, needs, runs-on, timeout-minutes

### Community 57 - "Hallazgo"
Cohesion: 0.05
Nodes (14): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Clase, MERCANCIA, SERVICIO (+6 more)

### Community 58 - "on"
Cohesion: 0.29
Nodes (7): on, pull_request, push, schedule, workflow_dispatch, branches, cron

### Community 59 - "EditorXml.tsx"
Cohesion: 0.13
Nodes (20): react, react@^19.3.1, campoMarcas, EstadoMarcas, EVENTO_GEOMETRIA, fijarActiva, fijarMarcas, Marca (+12 more)

### Community 62 - "api.ts"
Cohesion: 0.16
Nodes (18): codigoPorEstado(), entero(), ErrorValidacion, esObjeto(), hallazgo(), MENSAJES_ERROR, OpcionesValidar, parsearResultado() (+10 more)

### Community 63 - "Validador.tsx"
Cohesion: 0.19
Nodes (14): Pagina(), EditorXml(), Props, SelectorEjemplos(), suscribir(), useEsEscritorio(), SIN_HALLAZGOS, Validador() (+6 more)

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
Cohesion: 0.13
Nodes (15): @codemirror/commands, @codemirror/lang-xml, @codemirror/language, @codemirror/state, @codemirror/view, @lezer/highlight, react-dom, dependencies (+7 more)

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

### Community 76 - "jobs"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, jobs, name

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
Cohesion: 0.31
Nodes (9): Props, ResumenResultado(), Resultado, contar(), formatearBytes(), NOMBRES_TIPO, nombreTipo(), plural() (+1 more)

### Community 83 - "health"
Cohesion: 0.29
Nodes (7): health, access, probes, show-components, show-details, endpoint, enabled

### Community 87 - "server"
Cohesion: 0.33
Nodes (6): enabled, server, compression, forward-headers-strategy, max-http-request-header-size, port

### Community 88 - "descarga-real"
Cohesion: 0.40
Nodes (5): if, permissions, runs-on, timeout-minutes, descarga-real

### Community 89 - "layout.tsx"
Cohesion: 0.11
Nodes (15): next, api, cabeceras, config, csp, next@^16.5.1, metadata, mono (+7 more)

### Community 94 - "java"
Cohesion: 0.40
Nodes (5): if, permissions, runs-on, timeout-minutes, java

### Community 95 - "eslint-config-next"
Cohesion: 0.50
Nodes (3): eslint-config-next, config, eslint-config-next@^16.5.1

### Community 96 - "catalogo.ts"
Cohesion: 0.12
Nodes (24): Bloque(), dynamicParams, Ejemplos(), generateMetadata(), PaginaRegla(), Props, metadata, PaginaReglas() (+16 more)

### Community 97 - "Catálogo de reglas contrastado con el Anexo 4.4"
Cohesion: 0.13
Nodes (15): 1. Cómo leer este documento, 2. Reglas del conjunto `4.4-2026-04`, 3. Reglas eliminadas, 4. Reglas nuevas respecto al blueprint, 5. Segunda versión, 6. Discrepancias entre Anexo, XSD y `fuentes.md`, 7. Tolerancia e interpretación de la exoneración, Catálogo de reglas contrastado con el Anexo 4.4 (+7 more)

### Community 99 - "acerca/page.tsx"
Cohesion: 0.26
Nodes (6): formatoMs(), metadata, PaginaAcerca(), Seccion(), BotonCopiar(), Codigo()

### Community 101 - "TiempoMaximoTest.java"
Cohesion: 0.13
Nodes (6): CorsTest, ConOrigenes, SinOrigenes, EsquemasNoDisponiblesTest, RegistroSinContenidoTest, MotorLento

### Community 102 - "copiar-datos.mjs"
Cohesion: 0.15
Nodes (15): @playwright/test, axeSeCae(), revisar(), RUTAS, asentar(), cargarEjemplo(), editor(), hidratada() (+7 more)

### Community 103 - "scripts"
Cohesion: 0.22
Nodes (9): scripts, build, capturas, dev, e2e, lint, prebuild, start (+1 more)

### Community 104 - "ControladorErrores.java"
Cohesion: 0.24
Nodes (3): ControladorErrores, ControladorReglas, Conjunto

### Community 105 - "mvc"
Cohesion: 0.29
Nodes (8): enabled, filter, filter, formcontent, hiddenmethod, problemdetails, enabled, mvc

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
- **38 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS`, `json`, `texto` (+33 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 594 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **42 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Hallazgo` connect `Hallazgo` to `.reemplazarTexto`, `FirmaTest`, `.porDefecto`, `org.w3c.dom.Document`, `FeCliTest.java`, `Recolector`, `ReglaDeClave`, `LectorSeguro.java`, `.limpiar`, `Verificacion`, `.evaluar`, `Regla`, `.evaluar`, `ValidadorTest`, `FirmaTest.java`, `org.junit.jupiter.api.Test`, `ReglasDocumentoTest`, `org.junit.jupiter.api.Test`, `ioexception`, `TipoComprobante`, `Override`, `Hallazgo`, `ResumenDesgloseImpuesto`, `VerificadorFirma.java`, `TraductorMensajesXsd`, `.detectar`, `standardcharsets`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS` to the rest of the system?**
  _38 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `comprobante-cr Blueprint` be split into smaller, more focused modules?**
  _Cohesion score 0.09116809116809117 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `Regla` to `ReglasDocumentoTest`, `Catálogo de reglas`, `ioexception`, `TipoComprobante`, `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.10256410256410256 - nodes in this community are weakly interconnected._
- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `comprobante-cr Blueprint`, `Regla`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `DESIGN.md — dirección visual` be split into smaller, more focused modules?**
  _Cohesion score 0.13071895424836602 - nodes in this community are weakly interconnected._