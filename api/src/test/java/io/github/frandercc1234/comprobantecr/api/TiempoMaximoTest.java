package io.github.frandercc1234.comprobantecr.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.annotation.DirtiesContext;

/**
 * Tiempo máximo y trabajo acotado, con una validación artificialmente lenta que además ignora la interrupción
 * (como core, que no es interrumpible). Un hilo de validación y un lugar en la cola.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "api.limite-por-minuto=100000", "api.tiempo-maximo=400ms", "api.hilos-validacion=1",
        "api.cola-validacion=1",
        // Todas las solicitudes salen de 127.0.0.1: aquí se mide el pool, no el límite por cliente (ProteccionesHttpTest).
        "api.max-en-curso-por-cliente=10"})
@DirtiesContext
class TiempoMaximoTest {

    static final Duration LENTA = Duration.ofMillis(1500);
    static final AtomicInteger EJECUCIONES = new AtomicInteger();

    @TestConfiguration
    static class MotorLento {
        @Bean
        @Primary
        MotorValidacion motorLento() {
            return (conjunto, xml) -> {
                EJECUCIONES.incrementAndGet();
                if (!new String(xml, StandardCharsets.UTF_8).contains("RAPIDO")) {
                    long fin = System.nanoTime() + LENTA.toNanos();
                    while (System.nanoTime() < fin) {
                        Thread.onSpinWait(); // no mira la interrupción
                    }
                }
                return new Resultado(true, null, "4.4", conjunto, false, List.of(), 0);
            };
        }
    }

    @LocalServerPort
    int puerto;

    @Autowired
    ServicioValidacion servicio;

    ClienteHttp http;

    @BeforeEach
    void preparar() throws InterruptedException {
        http = new ClienteHttp(puerto);
        esperarLibre();
        EJECUCIONES.set(0);
    }

    private void esperarLibre() throws InterruptedException {
        long fin = System.nanoTime() + Duration.ofSeconds(10).toNanos();
        while (servicio.ocupadas() > 0 && System.nanoTime() < fin) {
            Thread.sleep(50);
        }
        assertThat(servicio.ocupadas()).isZero();
    }

    @Test
    void unaValidacionLentaEs503ConRetryAfterSinEsperarAQueTermine() throws InterruptedException {
        long inicio = System.nanoTime();
        HttpResponse<String> r = http.validar(("<a>" + RegistroSinContenidoTest.MARCA + "</a>").getBytes());
        long ms = (System.nanoTime() - inicio) / 1_000_000;

        assertThat(r.statusCode()).isEqualTo(503);
        assertThat(r.headers().firstValue("Retry-After")).hasValue("5");
        assertThat((String) JsonPath.read(r.body(), "$.detail")).contains("tiempo máximo");
        assertThat(r.body()).doesNotContain(RegistroSinContenidoTest.MARCA);
        assertThat(ms).isLessThan(LENTA.toMillis());
        ValidacionApiTest.sinFugas(r);

        esperarLibre();
        assertThat(http.validar("<a>RAPIDO</a>".getBytes()).statusCode()).isEqualTo(200);
    }

    @Test
    void conHilosYColaLlenosLaSolicitudSeRechazaAlInstanteYLaEncoladaNuncaCorre() throws Exception {
        List<CompletableFuture<HttpResponse<String>>> lentas = new ArrayList<>();
        for (int i = 0; i < 2; i++) { // una corre y otra espera en la cola
            lentas.add(CompletableFuture.supplyAsync(() -> http.validar("<a/>".getBytes())));
            Thread.sleep(100);
        }
        long inicio = System.nanoTime();
        HttpResponse<String> rechazada = http.validar("<a/>".getBytes());
        long ms = (System.nanoTime() - inicio) / 1_000_000;

        assertThat(rechazada.statusCode()).isEqualTo(503);
        assertThat((String) JsonPath.read(rechazada.body(), "$.detail")).contains("demasiadas validaciones");
        assertThat(ms).isLessThan(300);
        for (CompletableFuture<HttpResponse<String>> f : lentas) {
            assertThat(f.get().statusCode()).isEqualTo(503);
        }
        esperarLibre();
        // La que esperaba en la cola se canceló antes de empezar: solo corrió la primera.
        assertThat(EJECUCIONES.get()).isEqualTo(1);
    }

    @Test
    void elRegistroDelCaminoDe503NoTieneContenido() throws InterruptedException {
        List<String> textos;
        try (CapturaRegistro captura = new CapturaRegistro()) {
            assertThat(http.validar(("<a>" + RegistroSinContenidoTest.MARCA + "</a>").getBytes()).statusCode())
                    .isEqualTo(503);
            esperarLibre();
            textos = captura.textos();
        }
        assertThat(textos).anyMatch(t -> t.contains("POST /v1/validar 503"));
        assertThat(textos).noneMatch(t -> t.contains(RegistroSinContenidoTest.MARCA));
    }
}
