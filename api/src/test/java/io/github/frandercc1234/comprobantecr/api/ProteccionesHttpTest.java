package io.github.frandercc1234.comprobantecr.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.web.filter.FormContentFilter;
import org.springframework.web.filter.HiddenHttpMethodFilter;

/**
 * Ataques a nivel de conexión contra el servidor real: cuerpos en métodos que no son POST, clientes lentos, muchas
 * solicitudes abiertas de un mismo cliente y solicitudes HTTP que Tomcat rechaza antes de llegar a la aplicación.
 * Detrás de un proxy simulado (X-Forwarded-For) para que cada prueba sea un cliente distinto.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "api.limite-por-minuto=100000", "api.proxies-confiables=1", "api.tiempo-maximo-lectura=1s",
        "api.max-en-curso-por-cliente=1"})
@DirtiesContext
class ProteccionesHttpTest {

    @LocalServerPort
    int puerto;

    @Autowired
    ApplicationContext contexto;

    ClienteHttp http;

    @BeforeEach
    void cliente() {
        http = new ClienteHttp(puerto);
    }

    private Socket abrir() throws IOException {
        Socket socket = new Socket("127.0.0.1", puerto);
        socket.setSoTimeout(5_000);
        return socket;
    }

    private static void escribir(OutputStream salida, String texto) throws IOException {
        salida.write(texto.getBytes(StandardCharsets.ISO_8859_1));
        salida.flush();
    }

    /** Lee la respuesta hasta el final de las cabeceras más lo que ya haya llegado del cuerpo. */
    private static String leerRespuesta(InputStream entrada) throws IOException {
        StringBuilder texto = new StringBuilder();
        byte[] bloque = new byte[4096];
        int n;
        while ((n = entrada.read(bloque)) != -1) {
            texto.append(new String(bloque, 0, n, StandardCharsets.ISO_8859_1));
            int fin = texto.indexOf("\r\n\r\n");
            if (fin >= 0 && texto.indexOf("}", fin) >= 0) {
                break;
            }
        }
        return texto.toString();
    }

    @Test
    void losFiltrosDeSpringQueLeenFormulariosEstanApagados() {
        assertThat(contexto.getBeansOfType(FormContentFilter.class)).isEmpty();
        assertThat(contexto.getBeansOfType(HiddenHttpMethodFilter.class)).isEmpty();
    }

    /**
     * El ataque de la revisión: un formulario urlencoded chunked de unos 5 MB en PUT, PATCH o DELETE. El 405 llega
     * cuando el cliente apenas mandó 64 KiB: nadie espera ni lee el resto.
     */
    @ParameterizedTest
    @CsvSource({"PUT,/v1/validar", "PATCH,/v1/validar", "DELETE,/v1/validar", "PUT,/v1/reglas", "DELETE,/otra"})
    void unMetodoQueNoEsPostConFormularioChunkedRecibe405SinLeerElCuerpo(String metodo, String ruta)
            throws IOException {
        try (Socket socket = abrir()) {
            OutputStream salida = socket.getOutputStream();
            escribir(salida, metodo + " " + ruta + " HTTP/1.1\r\nHost: x\r\nX-Forwarded-For: 203.0.113.1\r\n"
                    + "Content-Type: application/x-www-form-urlencoded\r\nTransfer-Encoding: chunked\r\n\r\n");
            byte[] trozo = new byte[64 * 1024];
            Arrays.fill(trozo, (byte) 'a');
            trozo[0] = 'a';
            trozo[1] = '=';
            escribir(salida, Integer.toHexString(trozo.length) + "\r\n");
            salida.write(trozo);
            escribir(salida, "\r\n");
            long inicio = System.nanoTime();

            String respuesta = leerRespuesta(socket.getInputStream());

            assertThat(respuesta).startsWith("HTTP/1.1 405");
            assertThat(respuesta).containsIgnoringCase("Content-Type: application/problem+json");
            assertThat((System.nanoTime() - inicio) / 1_000_000).isLessThan(2_000);
            // Mandar el resto (hasta 5 MiB) ya no puede hacer que el servidor lo guarde: Tomcat descarta como mucho
            // maxSwallowSize y cierra. Se comprueba que el servidor sigue respondiendo.
            try {
                for (int i = 0; i < 79; i++) {
                    escribir(salida, Integer.toHexString(trozo.length) + "\r\n");
                    salida.write(trozo);
                    escribir(salida, "\r\n");
                }
            } catch (IOException cerrada) {
                // Esperado: el servidor cerró la conexión.
            }
        }
        assertThat(http.get("/actuator/health").statusCode()).isEqualTo(200);
    }

    @ParameterizedTest
    @ValueSource(strings = {"PUT", "PATCH", "DELETE"})
    void unMetodoQueNoEsPostConContentLengthGrandeRecibe405SinEsperarElCuerpo(String metodo) throws IOException {
        try (Socket socket = abrir()) {
            escribir(socket.getOutputStream(), metodo + " /v1/validar HTTP/1.1\r\nHost: x\r\n"
                    + "X-Forwarded-For: 203.0.113.2\r\nContent-Type: application/x-www-form-urlencoded\r\n"
                    + "Content-Length: 5242880\r\n\r\na=b");

            String respuesta = leerRespuesta(socket.getInputStream());

            assertThat(respuesta).startsWith("HTTP/1.1 405");
            assertThat(respuesta).contains("Allow: POST");
        }
    }

    /**
     * Tras rechazar una solicitud con cuerpo pendiente, el servidor cierra la conexión enseguida: no retiene el hilo
     * esperando un cuerpo que no va a llegar ({@link ValvulaSinDrenaje}).
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
        "405|PUT /v1/validar|application/xml|100000",
        "415|POST /v1/validar|text/plain|100000",
        "413|POST /v1/validar|application/xml|2000000"})
    void trasUnRechazoConCuerpoPendienteLaConexionSeCierraSinEsperarlo(int estado, String linea, String tipo,
                                                                         long largo) throws IOException {
        try (Socket socket = abrir()) {
            escribir(socket.getOutputStream(), linea + " HTTP/1.1\r\nHost: x\r\nX-Forwarded-For: 203.0.113.6\r\n"
                    + "Content-Type: " + tipo + "\r\nContent-Length: " + largo + "\r\n\r\n<a>");
            long inicio = System.nanoTime();

            String respuesta = new String(socket.getInputStream().readAllBytes(), StandardCharsets.ISO_8859_1);

            assertThat(respuesta).startsWith("HTTP/1.1 " + estado);
            assertThat((System.nanoTime() - inicio) / 1_000_000).isLessThan(2_000);
        }
    }

    /** Un cliente que manda el cuerpo de a un byte no retiene el hilo más que {@code api.tiempo-maximo-lectura}. */
    @Test
    void unCuerpoQueLlegaMuyLentoRecibe408() throws Exception {
        try (Socket socket = abrir()) {
            OutputStream salida = socket.getOutputStream();
            escribir(salida, "POST /v1/validar HTTP/1.1\r\nHost: x\r\nX-Forwarded-For: 203.0.113.3\r\n"
                    + "Content-Type: application/xml\r\nContent-Length: 10000\r\n\r\n");
            long inicio = System.nanoTime();
            Thread goteo = Thread.ofVirtual().start(() -> {
                try {
                    for (int i = 0; i < 40; i++) {
                        escribir(salida, "<");
                        Thread.sleep(150);
                    }
                } catch (IOException | InterruptedException fin) {
                    // El servidor cerró o la prueba terminó.
                }
            });
            socket.setSoTimeout(5_000);

            String respuesta;
            try {
                respuesta = leerRespuesta(socket.getInputStream());
            } catch (SocketTimeoutException e) {
                respuesta = "(sin respuesta en 5 s)";
            } finally {
                goteo.interrupt();
            }

            assertThat(respuesta).startsWith("HTTP/1.1 408");
            assertThat(respuesta).containsIgnoringCase("Connection: close");
            assertThat((System.nanoTime() - inicio) / 1_000_000).isBetween(900L, 3_500L);
        }
    }

    /**
     * Un cliente con una solicitud abierta (aquí, un cuerpo que nunca termina de llegar) no puede abrir otra mientras
     * tanto; otros clientes y {@code /actuator/health} siguen respondiendo.
     */
    @Test
    void unClienteNoPuedeTenerMasSolicitudesAbiertasQueElMaximo() throws Exception {
        String lento = "203.0.113.4";
        try (Socket socket = abrir()) {
            escribir(socket.getOutputStream(), "POST /v1/validar HTTP/1.1\r\nHost: x\r\nX-Forwarded-For: " + lento
                    + "\r\nContent-Type: application/xml\r\nContent-Length: 10000\r\n\r\n<a>");
            Thread.sleep(300);

            HttpResponse<String> segunda = http.enviar(http.solicitud("/v1/conjuntos")
                    .header("X-Forwarded-For", lento).GET());
            assertThat(segunda.statusCode()).isEqualTo(429);
            assertThat(segunda.body()).contains("en curso");
            assertThat(segunda.headers().firstValue("Retry-After")).hasValue("1");

            assertThat(http.enviar(http.solicitud("/v1/conjuntos").header("X-Forwarded-For", "203.0.113.5")
                    .GET()).statusCode()).isEqualTo(200);
            assertThat(http.enviar(http.solicitud("/actuator/health").header("X-Forwarded-For", lento)
                    .GET()).statusCode()).isEqualTo(200);
        }
        // Al terminar la primera (aquí, por tiempo de lectura o cierre), el cliente vuelve a poder entrar.
        int estado = 0;
        for (int i = 0; i < 30 && estado != 200; i++) {
            estado = http.enviar(http.solicitud("/v1/conjuntos").header("X-Forwarded-For", lento).GET()).statusCode();
            if (estado != 200) {
                Thread.sleep(100);
            }
        }
        assertThat(estado).isEqualTo(200);
    }

    /** Errores que detecta Tomcat antes de la aplicación: problem+json con textos fijos, no la página HTML. */
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"ruta-larga", "cabecera-grande", "nulo-en-ruta", "cabecera-mal-formada", "control"})
    void losErroresDelContenedorSonProblemJsonSinDetalles(String caso) {
        String solicitud = switch (caso) {
            case "ruta-larga" -> "GET /v1/" + "a".repeat(9_000) + " HTTP/1.1\r\nHost: x\r\n\r\n";
            case "cabecera-grande" -> "GET /v1/conjuntos HTTP/1.1\r\nHost: x\r\nX-Relleno: " + "a".repeat(20_000)
                    + "\r\n\r\n";
            case "nulo-en-ruta" -> "GET /v1/%00 HTTP/1.1\r\nHost: x\r\n\r\n";
            case "cabecera-mal-formada" -> "GET /v1/conjuntos HTTP/1.1\r\nHost: x\r\nEsto no es cabecera\r\n\r\n";
            default -> "GET /v1/con\u0001juntos HTTP/1.1\r\nHost: x\r\n\r\n";
        };

        String respuesta = http.crudo(solicitud);

        assertThat(respuesta).startsWith("HTTP/1.1 4");
        assertThat(respuesta).containsIgnoringCase("Content-Type: application/problem+json");
        assertThat(respuesta).contains("\"type\":\"about:blank\"").contains("\"status\":4");
        assertThat(respuesta).doesNotContainIgnoringCase("tomcat").doesNotContainIgnoringCase("apache")
                .doesNotContainIgnoringCase("<html").doesNotContain("Exception").doesNotContain("a".repeat(100));
    }
}
