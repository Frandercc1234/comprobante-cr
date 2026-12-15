# Graph Report - comprobante-cr  (2026-12-15)

## Corpus Check
- 253 files · ~135,962 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 62 file(s) not represented in the graph (top: .xml 50, (none) 7, .properties 3)

## Summary
- 2810 nodes · 8887 edges · 130 communities (87 shown, 43 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 787 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `db8ad638`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- with
- README.es.md
- package.json
- DESIGN.md — dirección visual
- .reemplazarTexto
- FirmaTest
- ADR 0003: Límite de tamaño del XML en core
- .validar
- DescargaYCacheTest
- Módulos Maven
- POM padre
- .detectar
- FeCliTest.java
- FeCliTest
- Catálogo de reglas
- picocli.CommandLine.Command
- Recolector
- Regla (interfaz)
- FeCli
- ReglaDeClave
- copiar-datos.mjs
- LectorSeguro
- .generar
- .doFilterInternal
- .limpiar
- .call
- Verificacion
- ReglaDeCalculo
- .evaluar
- Entorno
- Hallazgo
- CapturaRegistro.java
- ConfiguracionApi.java
- Regla
- ConstructorDom.java
- .leer
- .esProblema
- ValidadorTest
- Descargador
- .titulo
- org.junit.jupiter.api.Test
- `4.4-2026-04` (vigente)
- ServicioValidacion.java
- org.junit.jupiter.api.Test
- jakarta.servlet.http.HttpServletResponse
- ReglasDocumentoTest
- steps
- ServidorLocal
- Mutaciones
- Terminos
- CargadorEsquemas
- Validador
- EntradaLs
- api-docker
- cli-smoke
- web
- ContextoValidacion
- on
- EditorXml.tsx
- next
- ErrorDeUso
- api.ts
- Validador
- PoliticaFirma
- ResumenDesgloseImpuesto
- FirmadorXades.java
- .escribir
- LimitadorPorIp
- scripts
- dependencies
- Ubicacion
- spring
- tomcat
- api
- compilerOptions
- jobs
- application.yml
- ReglaDeFirma
- web
- error
- tipos.ts
- comprobante-cr
- health
- correr.sh
- ValorPositivo
- ApiApplication
- server
- descarga-real
- layout.tsx
- FirmadorXades
- ValvulaErrores.java
- .clave
- java
- .evaluar
- catalogo.ts
- ConfiguracionApi.java
- fragmentos.d.mts
- acerca/page.tsx
- MAX_LINEAS_TROZO
- ProteccionesHttpTest.java
- copiar-datos.mjs
- ConjuntoXsdTest
- jakarta.servlet.http.HttpServletRequest
- mvc
- MAX_TROZOS
- focoVisible
- ControladorReglas
- postcss.config.mjs
- Revisión de diseño, accesibilidad y responsive (paso 15)
- Validador (fachada pública)
- org.w3c.dom.Document
- Descarga de XSD con verificación SHA-256
- capturas.mjs
- ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas
- ReglaBase
- with
- colores.test.ts
- Despliegue
- dry_run
- publicar
- construir
- release.yml
- [0.1.0] - 2026-12-15
- ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual
- steps
- contents
- Third-party notices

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

## Communities (130 total, 43 thin omitted)

### Community 0 - "with"
Cohesion: 0.17
Nodes (12): with, cache, cache-dependency-path, distribution, if-no-files-found, java-version, key, name (+4 more)

### Community 1 - "README.es.md"
Cohesion: 0.18
Nodes (11): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Directriz DM-009-2021 (art. 7) (+3 more)

### Community 2 - "package.json"
Cohesion: 0.09
Nodes (29): @axe-core/playwright, eslint, eslint-config-next, @fontsource/ibm-plex-mono, @fontsource/ibm-plex-sans, tailwindcss, @tailwindcss/postcss, @types/node (+21 more)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.15
Nodes (16): ExportadorCatalogo / reglas.json, Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA), Tipografía IBM Plex Sans/Mono (+8 more)

### Community 5 - "FirmaTest"
Cohesion: 0.08
Nodes (5): Algoritmos, FiltroYEnvolturaTest, FirmaArtesanal, FirmaTest, P12

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - ".validar"
Cohesion: 0.07
Nodes (13): LimiteProfundidadTest, LimiteTamanoTest, OpcionesValidacionTest, ValidadorReglasTest, Regla, EsquemasRealesTest, Cantidades, Cómo repetir (+5 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 14 - "Catálogo de reglas"
Cohesion: 0.05
Nodes (43): CABYS-FORMATO, Catálogo de reglas, CLAVE-CONSECUTIVO, CLAVE-DIGITOS, CLAVE-EMISOR, CLAVE-FECHA, CLAVE-PAIS, CLAVE-SITUACION (+35 more)

### Community 15 - "picocli.CommandLine.Command"
Cohesion: 0.14
Nodes (8): Comando, Formato, json, texto, Reglas, Validar, Verificar, FirmaException

### Community 16 - "Recolector"
Cohesion: 0.15
Nodes (3): ValidadorXsd, LimiteAlcanzado, Recolector

### Community 17 - "Regla (interfaz)"
Cohesion: 0.16
Nodes (13): Catálogo inicial de reglas de negocio, CoberturaReglasTest, ContextoValidacion, GeneradorComprobantes y Mutaciones, Hallazgo, MotorReglas, Regla (interfaz), Resultado (+5 more)

### Community 19 - "ReglaDeClave"
Cohesion: 0.07
Nodes (10): ClaveConsecutivo, ClaveDigitos, ClaveEmisor, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo (+2 more)

### Community 20 - "copiar-datos.mjs"
Cohesion: 0.11
Nodes (21): archivosJava(), benchResultados, casos, dirsPrueba, ejemplos, fuentesOrigen, raiz, reglasDestino (+13 more)

### Community 21 - "LectorSeguro"
Cohesion: 0.15
Nodes (3): LectorSeguro, DoctypeEncontrado, DefaultHandler2

### Community 22 - ".generar"
Cohesion: 0.05
Nodes (9): PrimeraValidacion, ValidacionBench, GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, Componente (+1 more)

### Community 27 - "ReglaDeCalculo"
Cohesion: 0.06
Nodes (17): LineaBaseImponible, LineaDescuento, LineaExoneracion, LineaImpuestoNeto, LineaMontoTotal, LineaSubtotal, LineaTarifaCodigo, LineaTotal (+9 more)

### Community 28 - ".evaluar"
Cohesion: 0.23
Nodes (3): FechaFormato, FechaFutura, FechaHora

### Community 30 - "Hallazgo"
Cohesion: 0.14
Nodes (8): Numeros, Origen, ANEXO, CRITERIO_PROPIO, Hallazgo, Severidad, ADVERTENCIA, ERROR

### Community 31 - "CapturaRegistro.java"
Cohesion: 0.07
Nodes (22): FiltroRegistroPrivado, CapturaRegistro, ADR 0005: API REST: cliente para el límite de uso, tiempo máximo, tamaño y registro, Condiciones del paso 18 (despliegue), Consecuencias, Contexto, Decisiones, 1. Cómo leer este documento (+14 more)

### Community 32 - "ConfiguracionApi.java"
Cohesion: 0.13
Nodes (3): ConfiguracionApi, ProcesadorCors, PropiedadesApi

### Community 33 - "Regla"
Cohesion: 0.06
Nodes (9): MotorReglas, Regla, CoberturaReglasTest, CatalogoReglasTest, ExportadorCatalogoTest, JsonMinimo, MotorReglasTest, ReglaRota (+1 more)

### Community 36 - ".esProblema"
Cohesion: 0.05
Nodes (11): ClienteHttp, Multipart, LimiteUsoTest, ProteccionesHttpTest, TiempoMaximoTest, ValidacionApiTest, Multipart, Reglas (+3 more)

### Community 37 - "ValidadorTest"
Cohesion: 0.10
Nodes (3): Prefijos, ContextoValidacionTest, ValidadorTest

### Community 40 - "org.junit.jupiter.api.Test"
Cohesion: 0.11
Nodes (3): ErroresYActuator, NumerosTest, TraductorMensajesXsdTest

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.25
Nodes (8): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 43 - "org.junit.jupiter.api.Test"
Cohesion: 0.09
Nodes (4): LineaCaso, Descuento, Impuesto, ReglasCalculoTest

### Community 46 - "steps"
Cohesion: 0.47
Nodes (9): steps, steps, steps, steps, if, name, run, uses (+1 more)

### Community 49 - "Mutaciones"
Cohesion: 0.14
Nodes (3): Mutaciones, Abierto, Elemento

### Community 50 - "Terminos"
Cohesion: 0.31
Nodes (7): Props, SelectorEjemplos(), Terminos(), partirTerminos(), Trozo, Ejemplo, terminos()

### Community 51 - "CargadorEsquemas"
Cohesion: 0.15
Nodes (4): PrepararEsquemas, CargadorEsquemas, ConjuntoXsd, ArchivoXsd

### Community 52 - "Validador"
Cohesion: 0.09
Nodes (10): OpcionesValidacion, Resultado, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE, Validador (+2 more)

### Community 54 - "api-docker"
Cohesion: 0.25
Nodes (8): env, if, permissions, runs-on, timeout-minutes, CONTENEDOR, IMAGEN, api-docker

### Community 55 - "cli-smoke"
Cohesion: 0.25
Nodes (8): needs, permissions, runs-on, timeout-minutes, cli-smoke, permissions, contents, permissions

### Community 56 - "web"
Cohesion: 0.29
Nodes (7): run, web, working-directory, defaults, needs, runs-on, timeout-minutes

### Community 57 - "ContextoValidacion"
Cohesion: 0.06
Nodes (9): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, LineaImpuesto, Linea, Montos (+1 more)

### Community 58 - "on"
Cohesion: 0.29
Nodes (7): on, pull_request, push, schedule, workflow_dispatch, branches, cron

### Community 59 - "EditorXml.tsx"
Cohesion: 0.09
Nodes (23): react, react@^19.3.1, campoMarcas, EstadoMarcas, EVENTO_GEOMETRIA, fijarActiva, fijarMarcas, ManejadorEditor (+15 more)

### Community 60 - "next"
Cohesion: 0.20
Nodes (6): next, api, cabeceras, config, csp, metadata

### Community 62 - "api.ts"
Cohesion: 0.15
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

### Community 69 - "scripts"
Cohesion: 0.22
Nodes (9): scripts, build, capturas, dev, e2e, lint, prebuild, start (+1 more)

### Community 70 - "dependencies"
Cohesion: 0.12
Nodes (16): @codemirror/commands, @codemirror/lang-xml, @codemirror/language, @codemirror/state, @codemirror/view, @lezer/highlight, react-dom, dependencies (+8 more)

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

### Community 78 - "ReglaDeFirma"
Cohesion: 0.25
Nodes (3): FirmaIntegridad, FirmaXades, ReglaDeFirma

### Community 79 - "web"
Cohesion: 0.25
Nodes (8): default, enabled, access, web, include, endpoints, discovery, exposure

### Community 80 - "error"
Cohesion: 0.25
Nodes (8): include-binding-errors, include-exception, include-message, include-path, include-stacktrace, whitelabel, error, enabled

### Community 81 - "tipos.ts"
Cohesion: 0.29
Nodes (10): Props, ResumenResultado(), CodigoError, Resultado, contar(), formatearBytes(), NOMBRES_TIPO, nombreTipo() (+2 more)

### Community 82 - "comprobante-cr"
Cohesion: 0.11
Nodes (18): API REST, Arquitectura, Arranque en frío de la API pública, CLI (`fe.jar`), comprobante-cr, Contenido, Contribuir y reportar errores, Instalación (+10 more)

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
Cohesion: 0.16
Nodes (13): metadata, mono, RootLayout(), sans, Calentamiento(), ENLACES, esActual(), IDS (+5 more)

### Community 94 - "java"
Cohesion: 0.40
Nodes (5): if, permissions, runs-on, timeout-minutes, java

### Community 95 - ".evaluar"
Cohesion: 0.21
Nodes (7): Clase, MERCANCIA, SERVICIO, ResumenTotalesVenta, Nombres, Rango, Suma

### Community 96 - "catalogo.ts"
Cohesion: 0.12
Nodes (24): Bloque(), dynamicParams, Ejemplos(), generateMetadata(), PaginaRegla(), Props, metadata, PaginaReglas() (+16 more)

### Community 97 - "ConfiguracionApi.java"
Cohesion: 0.08
Nodes (5): CatalogoReglas, ConjuntoReglas, ExportadorCatalogo, Mensajes, EsquemaNoDisponibleException

### Community 99 - "acerca/page.tsx"
Cohesion: 0.26
Nodes (6): formatoMs(), metadata, PaginaAcerca(), Seccion(), BotonCopiar(), Codigo()

### Community 101 - "ProteccionesHttpTest.java"
Cohesion: 0.11
Nodes (6): CorsTest, ConOrigenes, SinOrigenes, EsquemasNoDisponiblesTest, RegistroSinContenidoTest, MotorLento

### Community 102 - "copiar-datos.mjs"
Cohesion: 0.15
Nodes (15): @playwright/test, axeSeCae(), revisar(), RUTAS, asentar(), cargarEjemplo(), editor(), hidratada() (+7 more)

### Community 104 - "jakarta.servlet.http.HttpServletRequest"
Cohesion: 0.17
Nodes (3): ControladorErrores, FiltroEntrada, FiltroRespuesta

### Community 105 - "mvc"
Cohesion: 0.29
Nodes (8): enabled, filter, filter, formcontent, hiddenmethod, problemdetails, enabled, mvc

### Community 112 - "Revisión de diseño, accesibilidad y responsive (paso 15)"
Cohesion: 0.22
Nodes (8): Ajustes posteriores al paso 15, Cambios hechos en este paso, Capturas, DESIGN.md §10, DESIGN.md §3: prohibiciones, Lo que no se cumple del todo o queda a criterio del autor, Revisión de diseño, accesibilidad y responsive (paso 15), Sin verificar

### Community 113 - "Validador (fachada pública)"
Cohesion: 0.14
Nodes (12): API REST (/v1/validar, /v1/reglas), CLI fe, DetectorTipo, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), LectorSeguro (parser XML endurecido), LimiteUsoFilter (Bucket4j por IP), Validador (fachada pública) (+4 more)

### Community 114 - "org.w3c.dom.Document"
Cohesion: 0.11
Nodes (3): VerificacionFirma, MapaLineas, Posicion

### Community 117 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.33
Nodes (6): CargadorEsquemas, ValidadorXsd, Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C), XSD 4.4 (Factura, ND, NC, Tiquete), Skill impeccable

### Community 120 - "ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas"
Cohesion: 0.40
Nodes (5): ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas, Cambios respecto al blueprint, Consecuencias, Contexto, Decisión

### Community 125 - "ReglaBase"
Cohesion: 0.07
Nodes (13): CabysFormato, CondicionVenta, CondicionVentaTrece, MedioPago, MonedaTipoCambio, OtrosCargos, ReferenciaDatos, FirmaPresente (+5 more)

### Community 129 - "with"
Cohesion: 0.18
Nodes (11): with, cache, distribution, fetch-depth, if-no-files-found, java-version, key, name (+3 more)

### Community 130 - "colores.test.ts"
Cohesion: 0.15
Nodes (10): vitest, vitest@^5.1.2, archivos, hexFueraDeTabla(), literales(), PERMITIDOS, PROHIBIDO, SRC (+2 more)

### Community 133 - "Despliegue"
Cohesion: 0.33
Nodes (5): API (Render), Comprobaciones hechas el 2026-12-15, Despliegue, Limitaciones conocidas, Web (Vercel)

### Community 134 - "dry_run"
Cohesion: 0.22
Nodes (9): default, description, type, dry_run, on, push, workflow_dispatch, tags (+1 more)

### Community 136 - "publicar"
Cohesion: 0.25
Nodes (8): GH_TOKEN, REPO, publicar, env, if, needs, runs-on, timeout-minutes

### Community 138 - "construir"
Cohesion: 0.29
Nodes (7): env, runs-on, timeout-minutes, DRY_RUN, EVENTO, TAG, construir

### Community 140 - "release.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, jobs, name

### Community 141 - "[0.1.0] - 2026-12-15"
Cohesion: 0.40
Nodes (4): [0.1.0] - 2026-12-15, Added, Changelog, Known limitations

### Community 144 - "ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual"
Cohesion: 0.40
Nodes (5): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3)

### Community 145 - "steps"
Cohesion: 0.60
Nodes (5): steps, steps, name, run, uses

### Community 146 - "contents"
Cohesion: 0.50
Nodes (4): permissions, permissions, contents, permissions

### Community 147 - "Third-party notices"
Cohesion: 0.50
Nodes (3): Dependencies, IBM Plex Sans and IBM Plex Mono, Third-party notices

## Knowledge Gaps
- **38 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS`, `json`, `texto` (+33 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 644 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **43 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Hallazgo` connect `Hallazgo` to `.reemplazarTexto`, `FirmaTest`, `.validar`, `.detectar`, `FeCliTest.java`, `picocli.CommandLine.Command`, `Recolector`, `ReglaDeClave`, `LectorSeguro`, `.limpiar`, `Verificacion`, `.evaluar`, `Regla`, `ValidadorTest`, `org.junit.jupiter.api.Test`, `ReglasDocumentoTest`, `Validador`, `ContextoValidacion`, `ResumenDesgloseImpuesto`, `FirmadorXades.java`, `Ubicacion`, `ValorPositivo`, `.evaluar`, `ConfiguracionApi.java`, `.evaluar`, `org.w3c.dom.Document`, `ReglaBase`?**
  _High betweenness centrality (0.102) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `MAX_LINEAS_TROZO`, `MAX_TROZOS` to the rest of the system?**
  _38 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.08817204301075268 - nodes in this community are weakly interconnected._
- **Why does `ContextoValidacion` connect `ContextoValidacion` to `ResumenDesgloseImpuesto`, `Regla`, `ConfiguracionApi.java`, `ValidadorTest`, `.validar`, `ReglasDocumentoTest`, `.evaluar`, `org.w3c.dom.Document`, `ReglaDeClave`, `Validador`, `ValorPositivo`, `ReglaBase`, `.evaluar`, `GeneradorComprobantesTest.java`, `Hallazgo`, `.evaluar`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `FirmaTest` be split into smaller, more focused modules?**
  _Cohesion score 0.07928331466965285 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `Regla` to `ConfiguracionApi.java`, `ReglasDocumentoTest`, `Catálogo de reglas`, `Validador`, `ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._
- **Should `.validar` be split into smaller, more focused modules?**
  _Cohesion score 0.06773211567732115 - nodes in this community are weakly interconnected._