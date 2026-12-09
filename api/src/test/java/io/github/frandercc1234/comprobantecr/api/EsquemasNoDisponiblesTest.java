package io.github.frandercc1234.comprobantecr.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Sin los XSD oficiales (directorio vacío, como una imagen mal construida): la API arranca, health responde y
 * {@code /v1/validar} da 503 sin decir de dónde se intentó leer ni qué archivo faltaba. Nunca descarga nada.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "api.limite-por-minuto=100000")
@DirtiesContext
class EsquemasNoDisponiblesTest {

    static final Path VACIO;

    static {
        try {
            VACIO = Files.createTempDirectory("xsd-vacio-");
            VACIO.toFile().deleteOnExit();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @DynamicPropertySource
    static void directorio(DynamicPropertyRegistry registro) {
        registro.add("api.xsd-dir", VACIO::toString);
    }

    @LocalServerPort
    int puerto;

    @Test
    void validarEs503SinFiltrarElOrigen() {
        ClienteHttp http = new ClienteHttp(puerto);
        List<String> textos;
        HttpResponse<String> r;
        try (CapturaRegistro captura = new CapturaRegistro()) {
            r = http.validar(ClienteHttp.caso("validos/factura.xml"));
            textos = captura.textos();
        }

        assertThat(r.statusCode()).isEqualTo(503);
        assertThat(r.headers().firstValue("Retry-After")).isPresent();
        assertThat(r.body()).contains("esquemas oficiales")
                .doesNotContain(VACIO.toString()).doesNotContain(VACIO.getFileName().toString())
                .doesNotContainIgnoringCase(".xsd").doesNotContain("http").doesNotContainIgnoringCase("sha-256");
        ValidacionApiTest.sinFugas(r);
        assertThat(textos).noneMatch(t -> t.contains(VACIO.getFileName().toString()));
        assertThat(http.get("/actuator/health").statusCode()).isEqualTo(200);
        assertThat(http.get("/v1/reglas").statusCode()).isEqualTo(200);
    }

    @Test
    void unXmlMalFormadoNoNecesitaLosEsquemas() {
        HttpResponse<String> r = new ClienteHttp(puerto).validar("<a>".getBytes());

        assertThat(r.statusCode()).isEqualTo(200);
    }
}
