package io.github.frandercc1234.comprobantecr.api;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Cliente HTTP/1.1 del JDK contra el servidor real de la prueba (Tomcat en un puerto aleatorio): así se prueban los
 * límites del conector, la transferencia chunked y las páginas de error del contenedor, que MockMvc no ejecuta.
 */
final class ClienteHttp {

    static final Path CASOS = Path.of("..", "core", "src", "test", "resources", "casos");

    private final int puerto;
    private final HttpClient cliente = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    ClienteHttp(int puerto) {
        this.puerto = puerto;
    }

    static byte[] caso(String ruta) {
        try {
            return Files.readAllBytes(CASOS.resolve(ruta));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    HttpRequest.Builder solicitud(String ruta) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + puerto + ruta)).timeout(Duration.ofSeconds(30));
    }

    HttpResponse<String> enviar(HttpRequest.Builder solicitud) {
        try {
            return cliente.send(solicitud.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    HttpResponse<String> get(String ruta) {
        return enviar(solicitud(ruta).GET());
    }

    /** POST con {@code Content-Length}; {@code tipo} nulo no manda {@code Content-Type}. */
    HttpResponse<String> post(String ruta, String tipo, byte[] cuerpo) {
        HttpRequest.Builder b = solicitud(ruta).POST(HttpRequest.BodyPublishers.ofByteArray(cuerpo));
        if (tipo != null) {
            b.header("Content-Type", tipo);
        }
        return enviar(b);
    }

    /** POST chunked: el cliente no conoce el largo, así que no manda {@code Content-Length}. */
    HttpResponse<String> postChunked(String ruta, String tipo, byte[] cuerpo) {
        HttpRequest.Builder b = solicitud(ruta)
                .POST(HttpRequest.BodyPublishers.ofInputStream(() -> new ByteArrayInputStream(cuerpo)));
        if (tipo != null) {
            b.header("Content-Type", tipo);
        }
        return enviar(b);
    }

    HttpResponse<String> validar(byte[] xml) {
        return post("/v1/validar", "application/xml", xml);
    }

    /** Cuerpo multipart/form-data con los campos dados (nombre, nombre de archivo o {@code null}, contenido). */
    static Multipart multipart(Object... campos) {
        String borde = "----limite" + System.nanoTime();
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        for (int i = 0; i < campos.length; i += 3) {
            String nombre = (String) campos[i];
            String archivo = (String) campos[i + 1];
            byte[] contenido = (byte[]) campos[i + 2];
            String cabecera = "--" + borde + "\r\nContent-Disposition: form-data; name=\"" + nombre + "\""
                    + (archivo == null ? "" : "; filename=\"" + archivo + "\"\r\nContent-Type: application/xml")
                    + "\r\n\r\n";
            salida.writeBytes(cabecera.getBytes(StandardCharsets.UTF_8));
            salida.writeBytes(contenido);
            salida.writeBytes("\r\n".getBytes(StandardCharsets.UTF_8));
        }
        salida.writeBytes(("--" + borde + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return new Multipart("multipart/form-data; boundary=" + borde, salida.toByteArray());
    }

    record Multipart(String tipo, byte[] cuerpo) {}

    /** Manda bytes crudos por un socket y devuelve lo que responda el servidor (para solicitudes mal formadas). */
    String crudo(String texto) {
        try (Socket socket = new Socket("127.0.0.1", puerto)) {
            socket.setSoTimeout(10_000);
            OutputStream out = socket.getOutputStream();
            out.write(texto.getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
            InputStream in = socket.getInputStream();
            return new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Manda bytes crudos y devuelve solo la primera línea de la respuesta, sin esperar a que se cierre. */
    String primeraLinea(String texto) {
        try (Socket socket = new Socket("127.0.0.1", puerto)) {
            socket.setSoTimeout(10_000);
            socket.getOutputStream().write(texto.getBytes(StandardCharsets.ISO_8859_1));
            socket.getOutputStream().flush();
            InputStream in = socket.getInputStream();
            StringBuilder linea = new StringBuilder();
            int c;
            while ((c = in.read()) != -1 && c != '\n') {
                linea.append((char) c);
            }
            return linea.toString().strip();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** {@code n} bytes de relleno que empiezan como un XML. */
    static byte[] relleno(int n, String marca) {
        byte[] base = ("<?xml version=\"1.0\"?><a>" + marca).getBytes(StandardCharsets.UTF_8);
        byte[] cuerpo = new byte[n];
        java.util.Arrays.fill(cuerpo, (byte) 'x');
        System.arraycopy(base, 0, cuerpo, 0, Math.min(base.length, n));
        return cuerpo;
    }
}
