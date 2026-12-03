package io.github.frandercc1234.comprobantecr.xsd;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;

/** Servidor HTTP en 127.0.0.1 para probar el descargador sin red externa. */
final class ServidorLocal implements AutoCloseable {

    /** Respuesta del servidor para una petición (el parámetro es el número de petición, desde 1). */
    record Respuesta(int codigo, byte[] cuerpo, String ubicacion, boolean sinLargo) {
        static Respuesta ok(byte[] cuerpo) { return new Respuesta(200, cuerpo, null, false); }
        static Respuesta codigo(int codigo) { return new Respuesta(codigo, new byte[0], null, false); }
        static Respuesta redireccion(String destino) { return new Respuesta(302, new byte[0], destino, false); }
        static Respuesta okSinLargo(byte[] cuerpo) { return new Respuesta(200, cuerpo, null, true); }
    }

    private final HttpServer servidor;
    private final AtomicInteger peticiones = new AtomicInteger();
    private final List<String> userAgents = new CopyOnWriteArrayList<>();

    ServidorLocal(IntFunction<Respuesta> respuestas) throws IOException {
        servidor = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        servidor.createContext("/", intercambio -> {
            int numero = peticiones.incrementAndGet();
            userAgents.add(intercambio.getRequestHeaders().getFirst("User-Agent"));
            Respuesta r = respuestas.apply(numero);
            if (r.ubicacion() != null) {
                intercambio.getResponseHeaders().add("Location", r.ubicacion());
            }
            boolean conCuerpo = r.cuerpo().length > 0;
            // 0 = respuesta en trozos (sin Content-Length); -1 = sin cuerpo
            intercambio.sendResponseHeaders(r.codigo(), !conCuerpo ? -1 : r.sinLargo() ? 0 : r.cuerpo().length);
            if (conCuerpo) {
                try (OutputStream out = intercambio.getResponseBody()) {
                    out.write(r.cuerpo());
                }
            }
            intercambio.close();
        });
        servidor.start();
    }

    int puerto() { return servidor.getAddress().getPort(); }

    int peticiones() { return peticiones.get(); }

    List<String> userAgents() { return userAgents; }

    @Override
    public void close() {
        servidor.stop(0);
    }
}
