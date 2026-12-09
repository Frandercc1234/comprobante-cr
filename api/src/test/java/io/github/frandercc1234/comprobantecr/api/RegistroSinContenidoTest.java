package io.github.frandercc1234.comprobantecr.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;

/**
 * Sección 7: ningún registro contiene el cuerpo, la IP ni la consulta, en el camino normal ni en los de error, aunque
 * todos los loggers estén en TRACE. Cada solicitud lleva una marca; ningún evento puede contenerla.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "api.limite-por-minuto=100000")
@DirtiesContext
class RegistroSinContenidoTest {

    static final String MARCA = "MARCA-PRIVADA-9Q7Z";
    private static final String IP_MARCADA = "203.0.113.99";

    @LocalServerPort
    int puerto;

    @Test
    void ningunRegistroTieneLaMarcaNiLaIp() {
        ClienteHttp http = new ClienteHttp(puerto);
        List<String> textos;
        try (CapturaRegistro captura = new CapturaRegistro()) {
            // Firmado y alterado después de firmar: Santuario recorre la firma que no verifica.
            String alterado = new String(ClienteHttp.caso("validos/factura.xml"), StandardCharsets.UTF_8)
                    .replace("Producto de ejemplo 1", MARCA);
            HttpResponse<String> firma = http.enviar(http.solicitud("/v1/validar?conjunto=4.4-2026-04")
                    .header("Content-Type", "application/xml")
                    .header("X-Forwarded-For", MARCA + ", " + IP_MARCADA)
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(alterado)));
            assertThat(firma.statusCode()).isEqualTo(200);
            assertThat((List<String>) JsonPath.read(firma.body(), "$.hallazgos[*].reglaId")).contains("FIRMA-INTEGRIDAD");

            // Multipart con el mismo XML alterado.
            ClienteHttp.Multipart m = ClienteHttp.multipart("archivo", MARCA + ".xml",
                    alterado.getBytes(StandardCharsets.UTF_8));
            assertThat(http.post("/v1/validar", m.tipo(), m.cuerpo()).statusCode()).isEqualTo(200);

            // XML mal formado, con DOCTYPE, demasiado grande (con y sin Content-Length), tipo no soportado.
            assertThat(http.validar(("<a><" + MARCA + "></a>").getBytes()).statusCode()).isEqualTo(200);
            assertThat(http.validar(("<!DOCTYPE a [<!ENTITY " + MARCA + " SYSTEM \"http://x/\">]><a/>").getBytes())
                    .statusCode()).isEqualTo(200);
            assertThat(http.validar(ClienteHttp.relleno(1_048_676, MARCA)).statusCode()).isEqualTo(413);
            assertThat(http.postChunked("/v1/validar", "application/xml", ClienteHttp.relleno(1_048_676, MARCA))
                    .statusCode()).isEqualTo(413);
            assertThat(http.post("/v1/validar", "application/json", ("{\"x\":\"" + MARCA + "\"}").getBytes())
                    .statusCode()).isEqualTo(415);
            assertThat(http.post("/v1/validar", "application/x-www-form-urlencoded", ("a=" + MARCA).getBytes())
                    .statusCode()).isEqualTo(415);

            // Consulta, ruta y cabeceras con la marca.
            assertThat(http.get("/v1/reglas?conjunto=" + MARCA).statusCode()).isEqualTo(400);
            assertThat(http.get("/v1/" + MARCA).statusCode()).isEqualTo(404);
            assertThat(http.enviar(http.solicitud("/v1/conjuntos").header("Accept", "text/" + MARCA)).statusCode())
                    .isEqualTo(406);
            assertThat(http.crudo("GET /" + MARCA + "\u0001 HTTP/1.1\r\nHost: x\r\n\r\n")).startsWith("HTTP/1.1 400");

            textos = captura.textos();
            assertThat(captura.eventos()).noneMatch(e -> e.getLoggerName().startsWith("org.apache.xml.security"));
        }

        assertThat(textos).anyMatch(t -> t.contains("POST /v1/validar 200"));
        assertThat(textos).anyMatch(t -> t.contains("POST /v1/validar 413"));
        assertThat(textos).anyMatch(t -> t.contains("GET (otra) 404"));
        assertThat(textos).noneMatch(t -> t.contains(MARCA));
        assertThat(textos).noneMatch(t -> t.contains(IP_MARCADA) || t.contains("127.0.0.1"));
        assertThat(textos).noneMatch(t -> t.contains("Producto de ejemplo") || t.contains("Empresa Ejemplo"));
    }
}
