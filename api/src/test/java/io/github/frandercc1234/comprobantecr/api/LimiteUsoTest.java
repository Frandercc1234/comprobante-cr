package io.github.frandercc1234.comprobantecr.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;

/**
 * Límite de uso contra el servidor real: 3 solicitudes por ventana de 2 s, detrás de un proxy (X-Forwarded-For con
 * un valor confiable al final). Cada prueba usa su propio cliente simulado para no depender del orden.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "api.limite-por-minuto=3", "api.ventana-limite=2s", "api.proxies-confiables=1"})
@DirtiesContext
class LimiteUsoTest {

    @LocalServerPort
    int puerto;

    ClienteHttp http;

    @BeforeEach
    void cliente() {
        http = new ClienteHttp(puerto);
    }

    private HttpResponse<String> getDesde(String xff, String ruta) {
        return http.enviar(http.solicitud(ruta).header("X-Forwarded-For", xff).GET());
    }

    @Test
    void alPasarElLimiteResponde429ConRetryAfterYSeReiniciaConLaVentana() throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            assertThat(getDesde("198.51.100.10", "/v1/conjuntos").statusCode()).isEqualTo(200);
        }
        HttpResponse<String> r = getDesde("198.51.100.10", "/v1/conjuntos");

        assertThat(r.statusCode()).isEqualTo(429);
        assertThat(r.headers().firstValue("Content-Type")).hasValueSatisfying(
                t -> assertThat(t).startsWith("application/problem+json"));
        long espera = Long.parseLong(r.headers().firstValue("Retry-After").orElseThrow());
        assertThat(espera).isBetween(1L, 2L);
        assertThat((Integer) JsonPath.read(r.body(), "$.status")).isEqualTo(429);
        ValidacionApiTest.sinFugas(r);

        Thread.sleep(2_200);
        assertThat(getDesde("198.51.100.10", "/v1/conjuntos").statusCode()).isEqualTo(200);
    }

    @Test
    void unXForwardedForFalsificadoNoSaltaElLimite() {
        for (int i = 0; i < 3; i++) {
            assertThat(getDesde("198.51.100.20", "/v1/reglas").statusCode()).isEqualTo(200);
        }
        // El cliente antepone direcciones inventadas; el proxy agrega la real al final.
        for (String falso : new String[] {"1.1.1.1, 198.51.100.20", "10.0.0.1, 10.0.0.2, 198.51.100.20",
                "basura, 198.51.100.20"}) {
            assertThat(getDesde(falso, "/v1/reglas").statusCode()).isEqualTo(429);
        }
    }

    @Test
    void otroClienteTieneSuPropioLimiteYHealthNoSeLimita() {
        for (int i = 0; i < 4; i++) {
            getDesde("198.51.100.30", "/v1/conjuntos");
        }
        assertThat(getDesde("198.51.100.30", "/v1/conjuntos").statusCode()).isEqualTo(429);
        assertThat(getDesde("198.51.100.31", "/v1/conjuntos").statusCode()).isEqualTo(200);
        assertThat(getDesde("198.51.100.30", "/actuator/health").statusCode()).isEqualTo(200);
    }

    @Test
    void elLimiteAplicaATodasLasRutasYVaAntesDeLeerElCuerpo() {
        for (int i = 0; i < 3; i++) {
            getDesde("198.51.100.40", "/nada");
        }
        // Un POST que sería 415 o 413: el 429 llega primero.
        HttpResponse<String> r = http.enviar(http.solicitud("/v1/validar")
                .header("X-Forwarded-For", "198.51.100.40").header("Content-Type", "application/json")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofByteArray(ClienteHttp.relleno(500_000, ""))));
        assertThat(r.statusCode()).isEqualTo(429);
    }

    @Test
    void unCuerpoGrandeConsumeMasDelLimite() {
        // 130 KiB = 1 ficha + 2 por cada 64 KiB = 3: agota el límite de 3 de una vez.
        HttpResponse<String> grande = http.enviar(http.solicitud("/v1/validar")
                .header("X-Forwarded-For", "198.51.100.50").header("Content-Type", "application/xml")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofByteArray(ClienteHttp.relleno(130 * 1024, ""))));
        assertThat(grande.statusCode()).isEqualTo(200);
        assertThat(getDesde("198.51.100.50", "/v1/conjuntos").statusCode()).isEqualTo(429);

        // Una solicitud pequeña cuesta 1: otro cliente puede hacer 3.
        for (int i = 0; i < 3; i++) {
            assertThat(getDesde("198.51.100.51", "/v1/conjuntos").statusCode()).isEqualTo(200);
        }
    }

    @Test
    void ipv6SeAgrupaPorSlash64() {
        for (int i = 0; i < 3; i++) {
            assertThat(getDesde("2001:db8:1:2::" + (i + 1), "/v1/conjuntos").statusCode()).isEqualTo(200);
        }
        assertThat(getDesde("2001:db8:1:2:ffff::9", "/v1/conjuntos").statusCode()).isEqualTo(429);
        assertThat(getDesde("2001:db8:1:3::1", "/v1/conjuntos").statusCode()).isEqualTo(200);
    }
}
