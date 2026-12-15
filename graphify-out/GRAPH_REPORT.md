# Graph Report - comprobante-cr  (2026-12-15)

## Corpus Check
- 245 files · ~127,241 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 61 file(s) not represented in the graph (top: .xml 50, (none) 6, .properties 3)

## Summary
- 2723 nodes · 8767 edges · 134 communities (79 shown, 55 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 786 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `3324b0d8`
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
- .sinXsd
- CargadorEsquemas
- Módulos Maven
- POM padre
- org.junit.jupiter.params.ParameterizedTest
- FeCliTest.java
- FeCliTest
- Catálogo de reglas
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
- java.util.regex.Pattern
- Hallazgo
- CapturaRegistro.java
- ConfiguracionApi.java
- Regla
- MapaLineas
- ReglasDocumentoTest.java
- .esProblema
- ValidadorTest
- ClienteHttp
- .caso
- .leer
- `4.4-2026-04` (vigente)
- .titulo
- org.junit.jupiter.api.Test
- jakarta.servlet.http.HttpServletResponse
- ReglasDocumentoTest
- steps
- .decimal
- Mutaciones
- Terminos
- ConjuntoReglas
- Validador
- api-docker
- cli-smoke
- web
- Hallazgo
- on
- EditorXml.tsx
- .validar
- ErrorDeUso
- api.ts
- Validador
- PoliticaFirma
- ResumenDesgloseImpuesto
- Prefijos
- LimitadorPorIp
- FiltroEntrada.java
- dependencies
- Ubicacion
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
- .porDefecto
- ApiApplication
- server
- descarga-real
- layout.tsx
- FirmadorXades
- ValvulaErrores.java
- .clave
- java
- eslint-config-next
- catalogo.ts
- CoberturaReglasTest.java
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
- ValidacionBench.java
- postcss.config.mjs
- Calculada
- GeneradorComprobantesTest
- Revisión de diseño, accesibilidad y responsive (paso 15)
- comprobante-cr Blueprint
- ExportadorCatalogoTest
- ProteccionesHttpTest
- .factura
- Validador (fachada pública)
- capturas.mjs
- ValidadorFirmaTest
- ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas
- .porDefecto
- CoberturaReglasTest
- LimiteUsoTest
- TiempoMaximoTest
- .evaluar
- EsquemaNoDisponibleException
- LimiteProfundidadTest
- Métricas
- Firmar.java
- ValorPositivo
- JsonMinimo
- Regla
- Despliegue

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

## Communities (134 total, 55 thin omitted)

### Community 0 - "with"
Cohesion: 0.17
Nodes (12): with, cache, cache-dependency-path, distribution, if-no-files-found, java-version, key, name (+4 more)

### Community 1 - "comprobante-cr Blueprint"
Cohesion: 0.17
Nodes (9): ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3), Conjuntos de reglas (+1 more)

### Community 2 - "package.json"
Cohesion: 0.10
Nodes (27): @axe-core/playwright, eslint, @fontsource/ibm-plex-mono, @fontsource/ibm-plex-sans, tailwindcss, @tailwindcss/postcss, @types/node, @types/react (+19 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.12
Nodes (20): ExportadorCatalogo / reglas.json, Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA), Tipografía IBM Plex Sans/Mono (+12 more)

### Community 5 - "FirmaTest"
Cohesion: 0.07
Nodes (6): Algoritmos, Credencial, FiltroYEnvolturaTest, FirmaArtesanal, FirmaTest, P12

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 8 - "CargadorEsquemas"
Cohesion: 0.05
Nodes (11): PrepararEsquemas, CargadorEsquemas, EntradaLs, ConjuntoXsd, ArchivoXsd, Descargador, Intento, ConjuntoXsdTest (+3 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 11 - "org.junit.jupiter.params.ParameterizedTest"
Cohesion: 0.14
Nodes (5): TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE

### Community 14 - "Catálogo de reglas"
Cohesion: 0.05
Nodes (43): CABYS-FORMATO, Catálogo de reglas, CLAVE-CONSECUTIVO, CLAVE-DIGITOS, CLAVE-EMISOR, CLAVE-FECHA, CLAVE-PAIS, CLAVE-SITUACION (+35 more)

### Community 16 - "Recolector"
Cohesion: 0.16
Nodes (3): ValidadorXsd, LimiteAlcanzado, Recolector

### Community 17 - "Regla (interfaz)"
Cohesion: 0.16
Nodes (13): Catálogo inicial de reglas de negocio, CoberturaReglasTest, ContextoValidacion, GeneradorComprobantes y Mutaciones, Hallazgo, MotorReglas, Regla (interfaz), Resultado (+5 more)

### Community 18 - "LineaCaso"
Cohesion: 0.14
Nodes (3): LineaCaso, Descuento, Impuesto

### Community 19 - "ReglaDeClave"
Cohesion: 0.08
Nodes (10): ClaveConsecutivo, ClaveDigitos, ClaveEmisor, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo (+2 more)

### Community 20 - "copiar-datos.mjs"
Cohesion: 0.07
Nodes (29): archivosJava(), benchResultados, casos, dirsPrueba, ejemplos, fuentesOrigen, raiz, reglasDestino (+21 more)

### Community 21 - "LectorSeguro.java"
Cohesion: 0.09
Nodes (5): LectorSeguro, DoctypeEncontrado, DefaultHandler2, Lectura, MapaLineasTest

### Community 25 - "ReglaDeFirma"
Cohesion: 0.25
Nodes (3): FirmaIntegridad, FirmaXades, ReglaDeFirma

### Community 26 - "Verificacion"
Cohesion: 0.17
Nodes (3): VerificacionFirma, VerificadorFirma, Verificacion

### Community 27 - "ReglaDeCalculo"
Cohesion: 0.07
Nodes (15): LineaDescuento, LineaImpuestoNeto, LineaMontoTotal, LineaSubtotal, LineaTarifaCodigo, LineaTotal, ReglaDeCalculo, ResumenComprobante (+7 more)

### Community 28 - "java.util.regex.Pattern"
Cohesion: 0.09
Nodes (8): CabysFormato, FechaFutura, FechaHora, MonedaTipoCambio, Numeros, IdentificacionFormato, Formato, TelefonoFormato

### Community 30 - "Hallazgo"
Cohesion: 0.09
Nodes (15): CondicionVenta, CondicionVentaTrece, FechaFormato, MedioPago, OtrosCargos, FirmaPresente, Origen, ANEXO (+7 more)

### Community 31 - "CapturaRegistro.java"
Cohesion: 0.06
Nodes (22): FiltroRegistroPrivado, CapturaRegistro, ADR 0005: API REST: cliente para el límite de uso, tiempo máximo, tamaño y registro, Condiciones del paso 18 (despliegue), Consecuencias, Contexto, Decisiones, 1. Cómo leer este documento (+14 more)

### Community 32 - "ConfiguracionApi.java"
Cohesion: 0.08
Nodes (4): ConfiguracionApi, ProcesadorCors, PropiedadesApi, CorsTest

### Community 33 - "Regla"
Cohesion: 0.10
Nodes (6): MotorReglas, Regla, ContextoValidacionTest, MotorReglasTest, ReglaRota, ReglaDePrueba

### Community 34 - "MapaLineas"
Cohesion: 0.08
Nodes (3): ConstructorDom, MapaLineas, Posicion

### Community 35 - "ReglasDocumentoTest.java"
Cohesion: 0.11
Nodes (8): Comando, Formato, json, texto, Reglas, Validar, Verificar, OpcionesValidacion

### Community 36 - ".esProblema"
Cohesion: 0.12
Nodes (5): ValidacionApiTest, ErroresYActuator, Reglas, Tamano, TipoDeContenido

### Community 39 - ".caso"
Cohesion: 0.16
Nodes (3): Multipart, Multipart, Validar

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.29
Nodes (7): `4.4-2026-04` (vigente), Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 42 - ".titulo"
Cohesion: 0.18
Nodes (3): ControladorValidacion, MotorValidacion, ServicioValidacion

### Community 44 - "jakarta.servlet.http.HttpServletResponse"
Cohesion: 0.13
Nodes (3): ApiException, ManejadorErrores, Problemas

### Community 46 - "steps"
Cohesion: 0.47
Nodes (9): steps, steps, steps, steps, if, name, run, uses (+1 more)

### Community 49 - "Mutaciones"
Cohesion: 0.19
Nodes (3): Mutaciones, Abierto, Elemento

### Community 50 - "Terminos"
Cohesion: 0.27
Nodes (8): Props, SelectorEjemplos(), TarjetaRegla(), Terminos(), partirTerminos(), Trozo, Ejemplo, terminos()

### Community 51 - "ConjuntoReglas"
Cohesion: 0.29
Nodes (3): CatalogoReglas, ConjuntoReglas, CatalogoReglasTest

### Community 52 - "Validador"
Cohesion: 0.10
Nodes (3): Resultado, Validador, FirmaDePrueba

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
Nodes (18): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Clase, MERCANCIA, SERVICIO (+10 more)

### Community 58 - "on"
Cohesion: 0.29
Nodes (7): on, pull_request, push, schedule, workflow_dispatch, branches, cron

### Community 59 - "EditorXml.tsx"
Cohesion: 0.09
Nodes (23): react, react@^19.3.1, campoMarcas, EstadoMarcas, EVENTO_GEOMETRIA, fijarActiva, fijarMarcas, ManejadorEditor (+15 more)

### Community 62 - "api.ts"
Cohesion: 0.16
Nodes (18): SIN_HALLAZGOS, codigoPorEstado(), entero(), ErrorValidacion, esObjeto(), hallazgo(), MENSAJES_ERROR, OpcionesValidar (+10 more)

### Community 63 - "Validador"
Cohesion: 0.39
Nodes (7): Pagina(), EditorXml(), Validador(), cargarTexto(), elegirEjemplo(), limpiarResultado(), recibirArchivo()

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
Nodes (16): @codemirror/commands, @codemirror/lang-xml, @codemirror/language, @codemirror/state, @codemirror/view, @lezer/highlight, react-dom, dependencies (+8 more)

### Community 71 - "Ubicacion"
Cohesion: 0.13
Nodes (4): Mensajes, Ubicacion, TraductorMensajesXsd, TraductorMensajesXsdTest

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
Cohesion: 0.25
Nodes (11): Props, ResumenResultado(), Resultado, Severidad, Ubicacion, contar(), formatearBytes(), NOMBRES_TIPO (+3 more)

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
Nodes (14): next, api, cabeceras, config, csp, metadata, mono, RootLayout() (+6 more)

### Community 90 - "FirmadorXades"
Cohesion: 0.15
Nodes (3): FirmadorXades, DetectorTipo, Deteccion

### Community 94 - "java"
Cohesion: 0.40
Nodes (5): if, permissions, runs-on, timeout-minutes, java

### Community 95 - "eslint-config-next"
Cohesion: 0.50
Nodes (3): eslint-config-next, config, eslint-config-next@^16.5.1

### Community 96 - "catalogo.ts"
Cohesion: 0.12
Nodes (24): vitest, Bloque(), dynamicParams, Ejemplos(), generateMetadata(), PaginaRegla(), Props, metadata (+16 more)

### Community 99 - "acerca/page.tsx"
Cohesion: 0.26
Nodes (6): formatoMs(), metadata, PaginaAcerca(), Seccion(), BotonCopiar(), Codigo()

### Community 101 - "TiempoMaximoTest.java"
Cohesion: 0.15
Nodes (4): SinOrigenes, EsquemasNoDisponiblesTest, RegistroSinContenidoTest, MotorLento

### Community 102 - "copiar-datos.mjs"
Cohesion: 0.15
Nodes (15): @playwright/test, axeSeCae(), revisar(), RUTAS, asentar(), cargarEjemplo(), editor(), hidratada() (+7 more)

### Community 103 - "scripts"
Cohesion: 0.22
Nodes (9): scripts, build, capturas, dev, e2e, lint, prebuild, start (+1 more)

### Community 104 - "ControladorErrores.java"
Cohesion: 0.22
Nodes (3): ControladorErrores, ControladorReglas, Conjunto

### Community 105 - "mvc"
Cohesion: 0.29
Nodes (8): enabled, filter, filter, formcontent, hiddenmethod, problemdetails, enabled, mvc

### Community 110 - "Calculada"
Cohesion: 0.23
Nodes (3): Calculada, ImpuestoCalculado, Componente

### Community 112 - "Revisión de diseño, accesibilidad y responsive (paso 15)"
Cohesion: 0.22
Nodes (8): Ajustes posteriores al paso 15, Cambios hechos en este paso, Capturas, DESIGN.md §10, DESIGN.md §3: prohibiciones, Lo que no se cumple del todo o queda a criterio del autor, Revisión de diseño, accesibilidad y responsive (paso 15), Sin verificar

### Community 113 - "comprobante-cr Blueprint"
Cohesion: 0.13
Nodes (14): CLI fe, comprobante-cr Blueprint, Despliegue en Render y Vercel, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19) (+6 more)

### Community 117 - "Validador (fachada pública)"
Cohesion: 0.22
Nodes (8): API REST (/v1/validar, /v1/reglas), CargadorEsquemas, DetectorTipo, LectorSeguro (parser XML endurecido), LimiteUsoFilter (Bucket4j por IP), Validador (fachada pública), ValidadorXsd, Skill security-review

### Community 120 - "ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas"
Cohesion: 0.40
Nodes (5): ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas, Cambios respecto al blueprint, Consecuencias, Contexto, Decisión

### Community 128 - "Métricas"
Cohesion: 0.25
Nodes (7): Cantidades, Cómo repetir, Metodología, Máquina y entorno, Métricas, Primera validación (JVM nueva), Tiempo de validación

### Community 133 - "Despliegue"
Cohesion: 0.40
Nodes (4): API (Render), Comprobaciones hechas el 2026-12-15, Despliegue, Web (Vercel)

## Knowledge Gaps
- **38 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS`, `json`, `texto` (+33 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 598 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **55 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Hallazgo` connect `Hallazgo` to `ValorPositivo`, `.reemplazarTexto`, `FirmaTest`, `org.junit.jupiter.params.ParameterizedTest`, `FeCliTest.java`, `Recolector`, `ReglaDeClave`, `LectorSeguro.java`, `.limpiar`, `Verificacion`, `java.util.regex.Pattern`, `Regla`, `MapaLineas`, `ReglasDocumentoTest.java`, `ValidadorTest`, `org.junit.jupiter.api.Test`, `ReglasDocumentoTest`, `Validador`, `.evaluar`, `Hallazgo`, `ResumenDesgloseImpuesto`, `VerificadorFirma.java`, `Ubicacion`, `.porDefecto`, `FirmadorXades`, `CoberturaReglasTest.java`, `CoberturaReglasTest`, `.evaluar`?**
  _High betweenness centrality (0.122) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS` to the rest of the system?**
  _38 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.09788359788359788 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `CoberturaReglasTest` to `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas`, `CoberturaReglasTest.java`, `Validador`, `Catálogo de reglas`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `DESIGN.md — dirección visual` be split into smaller, more focused modules?**
  _Cohesion score 0.11904761904761904 - nodes in this community are weakly interconnected._
- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `comprobante-cr Blueprint`, `CoberturaReglasTest`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `FirmaTest` be split into smaller, more focused modules?**
  _Cohesion score 0.07379921665635951 - nodes in this community are weakly interconnected._