package io.github.frandercc1234.comprobantecr.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import io.github.frandercc1234.comprobantecr.reglas.CatalogoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ExportadorCatalogo;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Cada código de la tabla de la sección 8 y sus bordes, contra el servidor real. Los XSD salen de la caché de
 * core (la misma que usan sus pruebas); el límite de uso se sube para que no interfiera (tiene su propia prueba).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "api.limite-por-minuto=100000")
class ValidacionApiTest {

    private static final int MAXIMO = 1_048_576;

    @LocalServerPort
    int puerto;

    ClienteHttp http;

    @BeforeEach
    void cliente() {
        http = new ClienteHttp(puerto);
    }

    private static void esProblema(HttpResponse<String> r, int estado) {
        assertThat(r.statusCode()).isEqualTo(estado);
        assertThat(r.headers().firstValue("Content-Type")).hasValueSatisfying(
                t -> assertThat(t).startsWith("application/problem+json"));
        assertThat((Integer) JsonPath.read(r.body(), "$.status")).isEqualTo(estado);
        assertThat((String) JsonPath.read(r.body(), "$.title")).isNotBlank();
        assertThat((String) JsonPath.read(r.body(), "$.detail")).isNotBlank();
        sinFugas(r);
    }

    /** Ninguna respuesta dice qué servidor o librerías hay detrás, ni trae trazas. */
    static void sinFugas(HttpResponse<String> r) {
        assertThat(r.headers().firstValue("Server")).isEmpty();
        assertThat(r.headers().firstValue("X-Powered-By")).isEmpty();
        assertThat(r.body()).doesNotContainIgnoringCase("tomcat").doesNotContainIgnoringCase("spring")
                .doesNotContain("Exception").doesNotContain("at org.").doesNotContain("at java.")
                .doesNotContain("\"trace\"").doesNotContain("\"path\"").doesNotContain("\"instance\"");
    }

    @Nested
    class Validar {

        @ParameterizedTest
        @CsvSource({"factura.xml,FACTURA", "nota-debito.xml,NOTA_DEBITO", "nota-credito.xml,NOTA_CREDITO",
                "tiquete.xml,TIQUETE"})
        void unValidoFirmadoResponde200ValidoConLosCamposDeResultado(String archivo, String tipo) {
            HttpResponse<String> r = http.validar(ClienteHttp.caso("validos/" + archivo));

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat(r.headers().firstValue("Content-Type")).hasValueSatisfying(
                    t -> assertThat(t).startsWith("application/json"));
            String b = r.body();
            assertThat((Boolean) JsonPath.read(b, "$.valido")).isTrue();
            assertThat((String) JsonPath.read(b, "$.tipo")).isEqualTo(tipo);
            assertThat((String) JsonPath.read(b, "$.version")).isEqualTo("4.4");
            assertThat((String) JsonPath.read(b, "$.conjuntoReglas")).isEqualTo(CatalogoReglas.ID_VIGENTE);
            assertThat((Boolean) JsonPath.read(b, "$.sinFirma")).isFalse();
            assertThat((List<?>) JsonPath.read(b, "$.hallazgos[?(@.severidad == 'ERROR')]")).isEmpty();
            assertThat((Number) JsonPath.read(b, "$.duracionMs")).isNotNull();
            assertThat(r.headers().firstValue("Cache-Control")).hasValue("no-store");
            assertThat(r.headers().firstValue("X-Content-Type-Options")).hasValue("nosniff");
            sinFugas(r);
        }

        @Test
        void unInvalidoResponde200ConValidoFalseYElHallazgo() {
            HttpResponse<String> r = http.validar(ClienteHttp.caso("invalidos/CLAVE-FECHA.xml"));

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat((Boolean) JsonPath.read(r.body(), "$.valido")).isFalse();
            List<String> ids = JsonPath.read(r.body(), "$.hallazgos[*].reglaId");
            assertThat(ids).contains("CLAVE-FECHA");
            Map<String, Object> ubicacion = JsonPath.read(r.body(), "$.hallazgos[0].ubicacion");
            assertThat(ubicacion).containsKeys("xpath", "linea", "columna");
        }

        @Test
        void unXmlMalFormadoEs200ConXmlMalFormado() {
            HttpResponse<String> r = http.validar("<FacturaElectronica><a></FacturaElectronica>".getBytes());

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat((Boolean) JsonPath.read(r.body(), "$.valido")).isFalse();
            assertThat((String) JsonPath.read(r.body(), "$.tipo")).isNull();
            assertThat((List<String>) JsonPath.read(r.body(), "$.hallazgos[*].reglaId")).containsExactly("XML-MAL-FORMADO");
        }

        @Test
        void unXmlConDoctypeYEntidadExternaNoSeResuelve() {
            String xxe = "<?xml version=\"1.0\"?><!DOCTYPE a [<!ENTITY x SYSTEM \"file:///etc/passwd\">]><a>&x;</a>";
            HttpResponse<String> r = http.validar(xxe.getBytes(StandardCharsets.UTF_8));

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat((List<String>) JsonPath.read(r.body(), "$.hallazgos[*].reglaId")).containsExactly("XML-DOCTYPE");
        }

        @ParameterizedTest
        @ValueSource(strings = {"text/xml", "application/xml; charset=UTF-8", "TEXT/XML; charset=utf-8",
                "application/xml; charset=klingon", "application/xml; charset=\"ISO-8859-1\""})
        void aceptaLosTiposXmlYIgnoraElCharsetDeLaCabecera(String tipo) {
            HttpResponse<String> r = http.post("/v1/validar", tipo, ClienteHttp.caso("validos/factura.xml"));

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat((Boolean) JsonPath.read(r.body(), "$.valido")).isTrue();
        }

        @Test
        void unXmlEnUtf16ConSuMarcaSeLeeIgual() {
            String xml = new String(ClienteHttp.caso("validos/factura.xml"), StandardCharsets.UTF_8)
                    .replaceFirst("encoding=\"UTF-8\"", "encoding=\"UTF-16\"");
            HttpResponse<String> r = http.post("/v1/validar", "application/xml; charset=utf-8",
                    xml.getBytes(StandardCharsets.UTF_16));

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat((String) JsonPath.read(r.body(), "$.tipo")).isEqualTo("FACTURA");
        }

        @Test
        void conElConjuntoVigenteExplicito() {
            HttpResponse<String> r = http.post("/v1/validar?conjunto=" + CatalogoReglas.ID_VIGENTE, "application/xml",
                    ClienteHttp.caso("validos/factura.xml"));

            assertThat(r.statusCode()).isEqualTo(200);
        }

        @ParameterizedTest
        @ValueSource(strings = {"?conjunto=4.4-1999-01", "?conjunto=", "?conjunto=4.4-2026-04&conjunto=4.4-2026-04",
                "?conjunto=%E9"})
        void unConjuntoInexistenteEs400(String consulta) {
            esProblema(http.post("/v1/validar" + consulta, "application/xml", ClienteHttp.caso("validos/factura.xml")), 400);
        }

        @Test
        void unConjuntoInexistenteSeRechazaAntesDeLeerElCuerpo() {
            // El cuerpo excede el máximo pero sin Content-Length: si se leyera primero, sería 413.
            HttpResponse<String> r = http.postChunked("/v1/validar?conjunto=no", "application/xml",
                    ClienteHttp.relleno(MAXIMO + 100, ""));

            esProblema(r, 400);
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   ", " \r\n\t ", "﻿  "})
        void unCuerpoVacioOSoloEspaciosEs400(String cuerpo) {
            esProblema(http.validar(cuerpo.getBytes(StandardCharsets.UTF_8)), 400);
        }
    }

    @Nested
    class Tamano {

        @Test
        void exactamenteElMaximoNoEs413() {
            HttpResponse<String> r = http.validar(ClienteHttp.relleno(MAXIMO, ""));

            assertThat(r.statusCode()).isEqualTo(200); // XML mal formado, pero se leyó
        }

        @Test
        void conContentLengthMayorEs413SinLeer() {
            HttpResponse<String> r = http.validar(ClienteHttp.relleno(MAXIMO + 100, ""));

            esProblema(r, 413);
            assertThat((String) JsonPath.read(r.body(), "$.detail")).contains("1048576");
        }

        @Test
        void conExpectContinueEl413LlegaSinInvitarAMandarElCuerpo() {
            String linea = http.primeraLinea("POST /v1/validar HTTP/1.1\r\nHost: x\r\nContent-Type: application/xml\r\n"
                    + "Content-Length: 2000000\r\nExpect: 100-continue\r\n\r\n");

            assertThat(linea).startsWith("HTTP/1.1 413");
        }

        @Test
        void chunkedSinContentLengthEs413() {
            esProblema(http.postChunked("/v1/validar", "application/xml", ClienteHttp.relleno(MAXIMO + 100, "")), 413);
        }

        @Test
        void multipartConContentLengthMayorEs413() {
            ClienteHttp.Multipart m = ClienteHttp.multipart("archivo", "f.xml", ClienteHttp.relleno(MAXIMO + 100, ""));
            esProblema(http.post("/v1/validar", m.tipo(), m.cuerpo()), 413);
        }

        @Test
        void multipartChunkedConArchivoMayorEs413() {
            ClienteHttp.Multipart m = ClienteHttp.multipart("archivo", "f.xml", ClienteHttp.relleno(MAXIMO + 100, ""));
            esProblema(http.postChunked("/v1/validar", m.tipo(), m.cuerpo()), 413);
        }

        @Test
        void unCuerpoEnormeEnOtraRutaTambienEs413() {
            esProblema(http.post("/v1/reglas", "application/xml", ClienteHttp.relleno(MAXIMO + 100_000, "")), 413);
        }
    }

    @Nested
    class Multipart {

        @Test
        void conElCampoArchivoValida() {
            ClienteHttp.Multipart m = ClienteHttp.multipart("archivo", "factura.xml", ClienteHttp.caso("validos/factura.xml"));
            HttpResponse<String> r = http.post("/v1/validar", m.tipo(), m.cuerpo());

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat((Boolean) JsonPath.read(r.body(), "$.valido")).isTrue();
        }

        @Test
        void chunkedConElCampoArchivoValida() {
            ClienteHttp.Multipart m = ClienteHttp.multipart("archivo", "factura.xml", ClienteHttp.caso("validos/factura.xml"));
            HttpResponse<String> r = http.postChunked("/v1/validar", m.tipo(), m.cuerpo());

            assertThat(r.statusCode()).isEqualTo(200);
        }

        @Test
        void sinElCampoArchivoEs400() {
            ClienteHttp.Multipart m = ClienteHttp.multipart("otro", "factura.xml", ClienteHttp.caso("validos/factura.xml"));
            esProblema(http.post("/v1/validar", m.tipo(), m.cuerpo()), 400);
        }

        @Test
        void conDosCamposArchivoEs400() {
            byte[] xml = ClienteHttp.caso("validos/factura.xml");
            ClienteHttp.Multipart m = ClienteHttp.multipart("archivo", "a.xml", xml, "archivo", "b.xml", xml);
            esProblema(http.post("/v1/validar", m.tipo(), m.cuerpo()), 400);
        }

        @Test
        void conDemasiadasPartesEs400() {
            byte[] poco = "x".getBytes(StandardCharsets.UTF_8);
            ClienteHttp.Multipart m = ClienteHttp.multipart("a", null, poco, "b", null, poco, "c", null, poco,
                    "d", null, poco, "e", null, poco, "archivo", "f.xml", ClienteHttp.caso("validos/factura.xml"));
            esProblema(http.post("/v1/validar", m.tipo(), m.cuerpo()), 400);
        }

        @Test
        void unMultipartMalFormadoEs400() {
            esProblema(http.post("/v1/validar", "multipart/form-data; boundary=zzz", "no es multipart".getBytes()), 400);
        }

        @Test
        void conElArchivoVacioEs400() {
            ClienteHttp.Multipart m = ClienteHttp.multipart("archivo", "f.xml", new byte[0]);
            esProblema(http.post("/v1/validar", m.tipo(), m.cuerpo()), 400);
        }
    }

    @Nested
    class TipoDeContenido {

        @ParameterizedTest
        @ValueSource(strings = {"application/json", "application/x-www-form-urlencoded", "text/plain",
                "application/soap+xml", "application/", "///", "multipart/mixed; boundary=x"})
        void unTipoNoSoportadoEs415(String tipo) {
            esProblema(http.post("/v1/validar", tipo, "{\"a\":1}".getBytes()), 415);
        }

        @ParameterizedTest
        @NullSource
        void sinContentTypeEs415(String tipo) {
            esProblema(http.post("/v1/validar", tipo, ClienteHttp.caso("validos/factura.xml")), 415);
        }
    }

    @Nested
    class Reglas {

        @Test
        void devuelveElMismoCatalogoQueReglasJson() {
            HttpResponse<String> r = http.get("/v1/reglas");

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat(r.headers().firstValue("Content-Type")).hasValueSatisfying(
                    t -> assertThat(t).startsWith("application/json"));
            assertThat(r.body()).isEqualTo(ExportadorCatalogo.exportar(CatalogoReglas.vigente()));
            List<Map<String, Object>> reglas = JsonPath.read(r.body(), "$");
            assertThat(reglas).hasSize(CatalogoReglas.vigente().reglas().size());
            assertThat(reglas.get(0)).containsOnlyKeys("id", "severidad", "aplicaA", "titulo", "descripcion",
                    "comoCorregir", "origen", "referencia", "conjunto");
        }

        @Test
        void conElConjuntoVigenteYConUnoInexistente() {
            assertThat(http.get("/v1/reglas?conjunto=" + CatalogoReglas.ID_VIGENTE).statusCode()).isEqualTo(200);
            esProblema(http.get("/v1/reglas?conjunto=nada"), 400);
        }

        @Test
        void conjuntos() {
            HttpResponse<String> r = http.get("/v1/conjuntos");

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat(r.body()).isEqualTo("[{\"id\":\"4.4-2026-04\",\"vigente\":true,\"fecha\":\"2026-04\"}]");
        }
    }

    @Nested
    class ErroresYActuator {

        @Test
        void healthSoloDiceElEstado() {
            HttpResponse<String> r = http.get("/actuator/health");

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat(r.body()).isEqualTo("{\"status\":\"UP\"}");
        }

        @ParameterizedTest
        @ValueSource(strings = {"/actuator", "/actuator/info", "/actuator/env", "/actuator/metrics",
                "/actuator/health/liveness", "/", "/v1", "/v1/validar/extra", "/error", "/v1/reglas.json"})
        void lasDemasRutasSon404EnProblemJson(String ruta) {
            esProblema(http.get(ruta), 404);
        }

        @Test
        void unMetodoNoPermitidoEs405ConAllow() {
            HttpResponse<String> r = http.get("/v1/validar");

            esProblema(r, 405);
            assertThat(r.headers().firstValue("Allow")).hasValue("POST");
            esProblema(http.enviar(http.solicitud("/v1/reglas").DELETE()), 405);
        }

        @Test
        void unAcceptNoJsonEs406EnProblemJson() {
            esProblema(http.enviar(http.solicitud("/v1/conjuntos").header("Accept", "text/html")), 406);
        }

        @Test
        void unaSolicitudHttpMalFormadaNoDiceQueServidorEs() {
            String respuesta = http.crudo("GET /v1/con\u0001juntos HTTP/1.1\r\nHost: x\r\n\r\n");

            assertThat(respuesta).startsWith("HTTP/1.1 400");
            assertThat(respuesta).doesNotContainIgnoringCase("tomcat").doesNotContainIgnoringCase("apache")
                    .doesNotContain("Exception");
        }

        @Test
        void unaCabeceraEnormeEsRechazadaSinDetalles() {
            String respuesta = http.crudo("GET /v1/conjuntos HTTP/1.1\r\nHost: x\r\nX-Relleno: "
                    + "a".repeat(20_000) + "\r\n\r\n");

            assertThat(respuesta).startsWith("HTTP/1.1 4");
            assertThat(respuesta).doesNotContainIgnoringCase("tomcat").doesNotContain("Exception");
        }
    }
}
