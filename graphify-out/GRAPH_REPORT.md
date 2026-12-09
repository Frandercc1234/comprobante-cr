# Graph Report - comprobante-cr  (2026-12-09)

## Corpus Check
- 182 files · ~96,673 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 53 file(s) not represented in the graph (top: .xml 44, (none) 5, .properties 3)
- WARNING: 53 of 235 files seen (23%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2345 nodes · 7731 edges · 99 communities (51 shown, 48 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 766 edges (avg confidence: 0.85)
- Token cost: 142,747 input · 0 output

## Graph Freshness
- Built from commit: `46eb0666`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Workflow de CI
- catalogo-reglas.md
- DESIGN.md — dirección visual
- .reemplazarTexto
- FirmaTest
- ADR 0003: Límite de tamaño del XML en core
- .validar
- DescargaYCacheTest
- Módulos Maven
- POM padre
- Verificacion
- ReglasCalculoTest.java
- FeCliTest
- Catálogo de reglas
- Validador.java
- Recolector
- Regla (interfaz)
- .validos
- Mensajes
- FeCli
- .esProblema
- io.github.frandercc1234.comprobantecr.resultado.TipoComprobante
- Entorno
- .limpiar
- ReglaDeCalculo
- .codigo
- .ejecutar
- LectorSeguro
- Descarga de XSD con verificación SHA-256
- list
- CapturaRegistro.java
- ConfiguracionApi.java
- ExportadorCatalogo
- ConstructorDom.java
- Firmar.java
- ClaveFecha.java
- io.github.frandercc1234.comprobantecr.resultado.Hallazgo
- ClienteHttp
- ContextoValidacion
- org.junit.jupiter.api.Test
- `4.4-2026-04` (vigente)
- io.github.frandercc1234.comprobantecr.resultado.Ubicacion
- org.junit.jupiter.api.Test
- jakarta.servlet.http.HttpServletResponse
- org.junit.jupiter.params.ParameterizedTest
- ValidadorTest
- ProteccionesHttpTest.java
- .camino
- Mutaciones
- .acotar
- ControladorValidacion.java
- FirmadorXades.java
- FirmaTest.java
- .doFilterInternal
- .firmar
- picocli.CommandLine.Command
- jakarta.servlet.http.HttpServletRequest
- .decimal
- ServicioValidacion.java
- ErrorDeUso
- .validar
- Formato
- PoliticaFirma
- Detalle
- .formula
- .clave
- LimitadorPorIp
- FiltroEntrada.java
- .contexto
- spring
- tomcat
- api
- Decisión: no redistribuir documentos de Hacienda
- .revisar
- application.yml
- .call
- web
- error
- .evaluar
- VerificadorFirma.java
- health
- ExportadorCatalogoTest
- ReglaRota
- ApiApplication
- server
- MapaLineas
- Prefijos
- .desdeP12
- ValvulaErrores.java
- TiempoMaximoTest
- comprobante-cr Blueprint
- TiempoMaximoTest.java
- mvc
- DoctypeEncontrado
- .evaluar

## God Nodes (most connected - your core abstractions)
1. `ContextoValidacion` - 75 edges
2. `ReglasCalculoTest` - 68 edges
3. `ReglasDocumentoTest` - 52 edges
4. `FirmaTest` - 50 edges
5. `Catálogo de reglas` - 44 edges
6. `ReglaBase` - 42 edges
7. `GeneradorComprobantes` - 34 edges
8. `FeCliTest` - 34 edges
9. `Validador` - 33 edges
10. `GeneradorComprobantesTest` - 33 edges

## Surprising Connections (you probably didn't know these)
- `Decisiones` --references--> `Resultado`  [INFERRED]
  docs/adr/0005-api-rest.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
- `Consecuencias` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
- `Decisión` --references--> `Resultado`  [INFERRED]
  docs/adr/0004-firma-ausente-tolerancia-y-c14n.md → core/src/main/java/io/github/frandercc1234/comprobantecr/resultado/Resultado.java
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

## Communities (99 total, 48 thin omitted)

### Community 0 - "Workflow de CI"
Cohesion: 0.06
Nodes (34): concurrency, cancel-in-progress, group, if, runs-on, steps, timeout-minutes, if (+26 more)

### Community 1 - "catalogo-reglas.md"
Cohesion: 0.21
Nodes (6): ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual, Consecuencias, Contexto, Decisión, Notas de implementación (paso 3), Fuentes oficiales (fuentes.md)

### Community 3 - "DESIGN.md — dirección visual"
Cohesion: 0.13
Nodes (19): ExportadorCatalogo / reglas.json, LectorSeguro (parser XML endurecido), Sitio web Next.js (validador, reglas, acerca), Composición (herramienta como página principal), DESIGN.md — dirección visual, Movimiento (120-200 ms, ease-out), Paleta (papel, tinta, corrector), Lista de prohibiciones (señales de diseño IA) (+11 more)

### Community 5 - "FirmaTest"
Cohesion: 0.19
Nodes (3): Algoritmos, FirmaArtesanal, FirmaTest

### Community 6 - "ADR 0003: Límite de tamaño del XML en core"
Cohesion: 0.40
Nodes (4): ADR 0003: Límite de tamaño del XML en core, Consecuencias, Contexto, Decisión

### Community 7 - ".validar"
Cohesion: 0.05
Nodes (13): Reglas, CatalogoReglas, ConjuntoReglas, OpcionesValidacion, Validador, CoberturaReglasTest, LimiteProfundidadTest, LimiteTamanoTest (+5 more)

### Community 8 - "DescargaYCacheTest"
Cohesion: 0.05
Nodes (10): PrepararEsquemas, CargadorEsquemas, EntradaLs, ConjuntoXsd, ArchivoXsd, Descargador, Intento, DescargaYCacheTest (+2 more)

### Community 9 - "Módulos Maven"
Cohesion: 0.50
Nodes (4): io.github.frandercc1234:comprobante-cr-api, io.github.frandercc1234:comprobante-cr-bench, io.github.frandercc1234:comprobante-cr-cli, io.github.frandercc1234:comprobante-cr-core

### Community 11 - "Verificacion"
Cohesion: 0.07
Nodes (3): FirmadorXades, VerificadorFirma, Verificacion

### Community 14 - "Catálogo de reglas"
Cohesion: 0.05
Nodes (43): CABYS-FORMATO, Catálogo de reglas, CLAVE-CONSECUTIVO, CLAVE-DIGITOS, CLAVE-EMISOR, CLAVE-FECHA, CLAVE-PAIS, CLAVE-SITUACION (+35 more)

### Community 17 - "Regla (interfaz)"
Cohesion: 0.16
Nodes (13): Catálogo inicial de reglas de negocio, CoberturaReglasTest, ContextoValidacion, GeneradorComprobantes y Mutaciones, Hallazgo, MotorReglas, Regla (interfaz), Resultado (+5 more)

### Community 19 - "Mensajes"
Cohesion: 0.18
Nodes (7): DetectorTipo, Deteccion, Hallazgo, Mensajes, Severidad, ADVERTENCIA, ERROR

### Community 21 - ".esProblema"
Cohesion: 0.12
Nodes (6): Multipart, ValidacionApiTest, Multipart, Tamano, TipoDeContenido, Validar

### Community 22 - "io.github.frandercc1234.comprobantecr.resultado.TipoComprobante"
Cohesion: 0.05
Nodes (10): GeneradorComprobantes, Calculada, ImpuestoCalculado, Xml, GeneradorComprobantesTest, LineaCaso, Componente, Descuento (+2 more)

### Community 25 - "ReglaDeCalculo"
Cohesion: 0.09
Nodes (8): LineaExoneracion, LineaMontoTotal, LineaTotal, ReglaDeCalculo, ResumenDescuentos, ResumenImpuesto, ResumenImpuestoAsumido, ResumenOtrosCargos

### Community 26 - ".codigo"
Cohesion: 0.30
Nodes (6): ResumenDesgloseImpuesto, Aporte, Declarado, Lectura, Par, Uso

### Community 29 - "Descarga de XSD con verificación SHA-256"
Cohesion: 0.20
Nodes (9): API REST (/v1/validar, /v1/reglas), CargadorEsquemas, DetectorTipo, LimiteUsoFilter (Bucket4j por IP), Validador (fachada pública), ValidadorXsd, Caché local ~/.comprobante-cr/xsd/, XML Signature Core Schema (W3C) (+1 more)

### Community 30 - "list"
Cohesion: 0.08
Nodes (14): CabysFormato, CondicionVenta, CondicionVentaTrece, FechaFormato, FechaFutura, MedioPago, MonedaTipoCambio, OtrosCargos (+6 more)

### Community 31 - "CapturaRegistro.java"
Cohesion: 0.07
Nodes (22): FiltroRegistroPrivado, CapturaRegistro, ADR 0005: API REST: cliente para el límite de uso, tiempo máximo, tamaño y registro, Condiciones del paso 18 (despliegue), Consecuencias, Contexto, Decisiones, 1. Cómo leer este documento (+14 more)

### Community 32 - "ConfiguracionApi.java"
Cohesion: 0.10
Nodes (3): ConfiguracionApi, ProcesadorCors, PropiedadesApi

### Community 33 - "ExportadorCatalogo"
Cohesion: 0.19
Nodes (3): ExportadorCatalogo, MotorReglas, Regla

### Community 37 - "io.github.frandercc1234.comprobantecr.resultado.Hallazgo"
Cohesion: 0.08
Nodes (10): ClaveConsecutivo, ClaveDigitos, ClaveEmisor, ClaveFecha, ClavePais, ClaveSituacion, ConsecutivoFormato, ConsecutivoTipo (+2 more)

### Community 39 - "ContextoValidacion"
Cohesion: 0.09
Nodes (3): ContextoValidacion, ReferenciaDatos, ValorPositivo

### Community 40 - "org.junit.jupiter.api.Test"
Cohesion: 0.11
Nodes (5): ErroresYActuator, ConstructorDomTest, MapaLineasTest, ConjuntoXsdTest, TraductorMensajesXsdTest

### Community 41 - "`4.4-2026-04` (vigente)"
Cohesion: 0.25
Nodes (8): `4.4-2026-04` (vigente), Conjuntos de reglas, Corregidas (mismo id), Diferencias con el Anexo que se documentan, Eliminadas, Nuevas, Pendientes para la segunda versión, Precisiones de las reglas de cálculo

### Community 44 - "jakarta.servlet.http.HttpServletResponse"
Cohesion: 0.11
Nodes (3): ApiException, ManejadorErrores, Problemas

### Community 46 - "ValidadorTest"
Cohesion: 0.12
Nodes (12): Resultado, TipoComprobante, FACTURA, NOTA_CREDITO, NOTA_DEBITO, TIQUETE, ValidadorTest, ADR 0004: Firma ausente, tolerancia, canonicalización y origen de las reglas (+4 more)

### Community 48 - ".camino"
Cohesion: 0.12
Nodes (3): LineaImpuestoNeto, ResumenComprobante, ResumenVentaNeta

### Community 49 - "Mutaciones"
Cohesion: 0.14
Nodes (3): Mutaciones, Abierto, Elemento

### Community 50 - ".acotar"
Cohesion: 0.27
Nodes (4): ResumenTotalesVenta, Nombres, Rango, Suma

### Community 51 - "ControladorValidacion.java"
Cohesion: 0.15
Nodes (3): ControladorErrores, ControladorReglas, Conjunto

### Community 57 - "picocli.CommandLine.Command"
Cohesion: 0.27
Nodes (4): Comando, Reglas, Validar, Verificar

### Community 63 - "Formato"
Cohesion: 0.50
Nodes (3): Formato, json, texto

### Community 65 - "Detalle"
Cohesion: 0.12
Nodes (10): Detalle, Categoria, EXENTO, GRAVADO, NO_SUJETO, Clase, MERCANCIA, SERVICIO (+2 more)

### Community 66 - ".formula"
Cohesion: 0.16
Nodes (4): LineaBaseImponible, LineaSubtotal, LineaTarifaCodigo, Montos

### Community 68 - "LimitadorPorIp"
Cohesion: 0.17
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

### Community 75 - "Decisión: no redistribuir documentos de Hacienda"
Cohesion: 0.33
Nodes (6): CLI fe, Firma XAdES-EPES con Apache Santuario, Firmador (fachada de firma), Ley 6683, art. 75, Política de firma XAdES-EPES (identificador y hash), Resolución MH-DGT-RES-0027-2024

### Community 77 - "application.yml"
Cohesion: 0.22
Nodes (8): enabled, env, org.apache.xml.security, root, logging, level, management, info

### Community 79 - "web"
Cohesion: 0.25
Nodes (8): default, enabled, access, web, include, endpoints, discovery, exposure

### Community 80 - "error"
Cohesion: 0.25
Nodes (8): include-binding-errors, include-exception, include-message, include-path, include-stacktrace, whitelabel, error, enabled

### Community 82 - "VerificadorFirma.java"
Cohesion: 0.11
Nodes (5): VerificacionFirma, FirmaIntegridad, FirmaPresente, FirmaXades, ReglaDeFirma

### Community 83 - "health"
Cohesion: 0.29
Nodes (7): health, access, probes, show-components, show-details, endpoint, enabled

### Community 85 - "ReglaRota"
Cohesion: 0.18
Nodes (4): Origen, ANEXO, CRITERIO_PROPIO, ReglaRota

### Community 87 - "server"
Cohesion: 0.33
Nodes (6): enabled, server, compression, forward-headers-strategy, max-http-request-header-size, port

### Community 88 - "MapaLineas"
Cohesion: 0.14
Nodes (3): Lectura, MapaLineas, Posicion

### Community 97 - "comprobante-cr Blueprint"
Cohesion: 0.20
Nodes (10): comprobante-cr Blueprint, Despliegue en Render y Vercel, Graphify (mapa del código), Publicación en Maven Central, Orden de construcción (pasos A-19), ADR 0001: Descarga de esquemas en el primer uso, Riesgo: HTTP 400 inconsistente de hacienda.go.cr, Directriz DM-009-2021 (art. 7) (+2 more)

### Community 101 - "TiempoMaximoTest.java"
Cohesion: 0.16
Nodes (5): CorsTest, ConOrigenes, SinOrigenes, EsquemasNoDisponiblesTest, RegistroSinContenidoTest

### Community 105 - "mvc"
Cohesion: 0.29
Nodes (8): enabled, filter, filter, formcontent, hiddenmethod, problemdetails, enabled, mvc

## Knowledge Gaps
- **36 isolated node(s):** `io.github.frandercc1234:comprobante-cr-parent`, `EXENTO`, `GRAVADO`, `NO_SUJETO`, `ADVERTENCIA` (+31 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 444 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Catálogo de reglas` connect `Catálogo de reglas` to `catalogo-reglas.md`, `.validar`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **What connects `io.github.frandercc1234:comprobante-cr-parent`, `EXENTO`, `GRAVADO` to the rest of the system?**
  _36 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Workflow de CI` be split into smaller, more focused modules?**
  _Cohesion score 0.06386554621848739 - nodes in this community are weakly interconnected._
- **Why does `CoberturaReglasTest` connect `.validar` to `org.junit.jupiter.params.ParameterizedTest`, `org.junit.jupiter.params.provider.MethodSource`, `FirmaTest.java`, `Catálogo de reglas`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **Should `DESIGN.md — dirección visual` be split into smaller, more focused modules?**
  _Cohesion score 0.1286549707602339 - nodes in this community are weakly interconnected._
- **Why does `GeneradorComprobantes` connect `io.github.frandercc1234.comprobantecr.resultado.TipoComprobante` to `.validos`, `org.junit.jupiter.api.Test`, `list`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._
- **Should `.validar` be split into smaller, more focused modules?**
  _Cohesion score 0.05375139977603583 - nodes in this community are weakly interconnected._