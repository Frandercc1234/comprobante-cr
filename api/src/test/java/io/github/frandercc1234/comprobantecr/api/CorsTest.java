package io.github.frandercc1234.comprobantecr.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;

class CorsTest {

    private static HttpResponse<String> preflight(ClienteHttp http, String origen) {
        return http.enviar(http.solicitud("/v1/validar")
                .header("Origin", origen)
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody()));
    }

    @Nested
    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
            "api.limite-por-minuto=1", "api.cors-origins= https://web.example.test/ , http://localhost:3000"})
    @DirtiesContext
    class ConOrigenes {

        @LocalServerPort
        int puerto;

        @Test
        void elPreflightDeUnOrigenPermitidoDevuelveSoloEseOrigenSinCredenciales() {
            HttpResponse<String> r = preflight(new ClienteHttp(puerto), "https://web.example.test");

            assertThat(r.statusCode()).isEqualTo(200);
            assertThat(r.headers().firstValue("Access-Control-Allow-Origin")).hasValue("https://web.example.test");
            assertThat(r.headers().firstValue("Access-Control-Allow-Credentials")).isEmpty();
            assertThat(r.headers().firstValue("Access-Control-Allow-Methods")).hasValueSatisfying(
                    m -> assertThat(m).contains("POST").doesNotContain("*").doesNotContain("DELETE"));
            assertThat(r.headers().firstValue("Access-Control-Allow-Headers")).hasValueSatisfying(
                    h -> assertThat(h.toLowerCase()).isEqualTo("content-type"));
            assertThat(r.headers().firstValue("Access-Control-Max-Age")).hasValue("600");
        }

        @Test
        void losPreflightNoConsumenElLimiteDeUso() {
            ClienteHttp http = new ClienteHttp(puerto);
            for (int i = 0; i < 5; i++) {
                assertThat(preflight(http, "http://localhost:3000").statusCode()).isEqualTo(200);
            }
        }

        @ParameterizedTest
        @ValueSource(strings = {"https://malo.example.test", "https://web.example.test.malo.test", "null",
                "http://web.example.test"})
        void unOrigenNoPermitidoRecibe403SinCabecerasCors(String origen) {
            HttpResponse<String> r = preflight(new ClienteHttp(puerto), origen);

            assertThat(r.statusCode()).isEqualTo(403);
            assertThat(r.headers().firstValue("Access-Control-Allow-Origin")).isEmpty();
            assertThat(r.headers().firstValue("Content-Type")).hasValueSatisfying(
                    t -> assertThat(t).startsWith("application/problem+json"));
        }

        @Test
        void unaRespuestaConError429LlevaLasCabecerasCorsParaQueLaWebLaLea() {
            ClienteHttp http = new ClienteHttp(puerto);
            HttpResponse<String> r = null;
            for (int i = 0; i < 3; i++) {
                r = http.enviar(http.solicitud("/v1/conjuntos").header("Origin", "http://localhost:3000")
                        .header("X-Forwarded-For", "198.51.100.77").timeout(Duration.ofSeconds(5)).GET());
            }

            assertThat(r.statusCode()).isEqualTo(429);
            assertThat(r.headers().firstValue("Access-Control-Allow-Origin")).hasValue("http://localhost:3000");
            assertThat(r.headers().firstValue("Access-Control-Expose-Headers")).hasValueSatisfying(
                    h -> assertThat(h).contains("Retry-After"));
        }
    }

    @Nested
    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
            properties = "api.limite-por-minuto=100000")
    @DirtiesContext
    class SinOrigenes {

        @LocalServerPort
        int puerto;

        @Test
        void conCorsOriginsVacioNingunOrigenRecibeCabecerasCors() {
            ClienteHttp http = new ClienteHttp(puerto);
            HttpResponse<String> pre = preflight(http, "https://web.example.test");
            HttpResponse<String> get = http.enviar(http.solicitud("/v1/conjuntos")
                    .header("Origin", "https://web.example.test").GET());

            assertThat(pre.headers().firstValue("Access-Control-Allow-Origin")).isEmpty();
            assertThat(get.headers().firstValue("Access-Control-Allow-Origin")).isEmpty();
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"*", "https://*.example.test", "https://web.example.test/ruta", "web.example.test",
            "https://ok.example.test,*", "javascript:alert(1)"})
    void unOrigenComodinOMalEscritoImpideArrancar(String origenes) {
        assertThatThrownBy(() -> new PropiedadesApi(30, Duration.ofMinutes(1), 10_000, 1, 1_048_576,
                Duration.ofSeconds(5), Duration.ofSeconds(10), 2, 4, origenes, "", 2))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void lasPropiedadesRechazanValoresFueraDeRango() {
        assertThatThrownBy(() -> new PropiedadesApi(0, Duration.ofMinutes(1), 10_000, 1, 1_048_576,
                Duration.ofSeconds(5), Duration.ofSeconds(10), 2, 4, "", "", 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PropiedadesApi(30, Duration.ofMinutes(1), 10_000, 1, 20_000_000,
                Duration.ofSeconds(5), Duration.ofSeconds(10), 2, 4, "", "", 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PropiedadesApi(30, Duration.ofMinutes(1), 10_000, 1, 1_048_576,
                Duration.ofSeconds(5), Duration.ofSeconds(10), 2, 4, "", "", 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
