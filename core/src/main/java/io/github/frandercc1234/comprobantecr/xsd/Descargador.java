package io.github.frandercc1234.comprobantecr.xsd;

import io.github.frandercc1234.comprobantecr.xsd.ConjuntoXsd.ArchivoXsd;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;
import java.util.function.Function;

/**
 * Descarga un archivo XSD oficial con el cliente HTTP del JDK. No verifica el SHA-256: eso lo hace
 * {@link CargadorEsquemas} con el archivo ya descargado.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 *
 * <p>El servidor de Hacienda rechaza (HTTP 400) a los clientes que no se identifican, por eso el
 * User-Agent lleva el nombre del proyecto y una URL de contacto (ver ADR 0002).
 */
final class Descargador {

    /** Se usa la versión del jar si existe; en pruebas y en el IDE no hay manifiesto. */
    static final String VERSION = versionDelJar();
    static final String USER_AGENT =
            "comprobante-cr/" + VERSION + " (+https://github.com/Frandercc1234/comprobante-cr)";

    /** Tope de descarga: el XSD más grande pesa unos 120 KB. */
    static final int MAX_BYTES = 5 * 1024 * 1024;

    /** Espera antes de cada reintento: 1 s y 3 s, o sea 3 intentos en total. */
    static final long[] ESPERAS_MS = {1_000, 3_000};

    private static final String VERSION_POR_DEFECTO = "0.1.0";
    private static final int MAX_REDIRECCIONES = 3;
    private static final Duration TIEMPO_CONEXION = Duration.ofSeconds(10);
    private static final Duration TIEMPO_PETICION = Duration.ofSeconds(30);
    private static final Set<Integer> REDIRECCIONES = Set.of(301, 302, 303, 307, 308);
    private static final Set<String> HOSTS_LOCALES = Set.of("127.0.0.1", "localhost", "[::1]", "::1");

    private final HttpClient cliente;
    private final Function<String, URI> resolucion;
    private final boolean permitirHttpLocal;
    private final long[] esperasMs;
    private final int maxBytes;

    /** Descargador de producción: URLs tal cual, solo https, con las esperas y el tope fijos. */
    Descargador() {
        this(URI::create, false, ESPERAS_MS, MAX_BYTES);
    }

    /**
     * Para pruebas: {@code resolucion} convierte la URL del recurso en la URL real (por ejemplo, un
     * servidor local) y {@code permitirHttpLocal} acepta http solo hacia 127.0.0.1, localhost y ::1.
     */
    Descargador(Function<String, URI> resolucion, boolean permitirHttpLocal, long[] esperasMs, int maxBytes) {
        this.resolucion = resolucion;
        this.permitirHttpLocal = permitirHttpLocal;
        this.esperasMs = esperasMs.clone();
        this.maxBytes = maxBytes;
        this.cliente = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER) // las redirecciones se siguen a mano, solo hacia https
                .connectTimeout(TIEMPO_CONEXION)
                .build();
    }

    byte[] descargar(ArchivoXsd archivo) {
        URI inicial = resolucion.apply(archivo.url());
        for (int intento = 0; ; intento++) {
            Intento resultado = intentar(archivo, inicial);
            if (resultado.cuerpo() != null) {
                return resultado.cuerpo();
            }
            if (!resultado.reintentable() || intento >= esperasMs.length) {
                throw new EsquemaNoDisponibleException(archivo.nombre(), resultado.origen(),
                        resultado.codigo(), null, null, resultado.detalle(), resultado.causa());
            }
            dormir(archivo, inicial, esperasMs[intento]);
        }
    }

    private record Intento(byte[] cuerpo, String origen, Integer codigo, String detalle, Throwable causa,
                           boolean reintentable) {
        static Intento exito(byte[] cuerpo) {
            return new Intento(cuerpo, null, null, null, null, false);
        }

        static Intento fallo(URI origen, Integer codigo, String detalle, Throwable causa, boolean reintentable) {
            return new Intento(null, origen.toString(), codigo, detalle, causa, reintentable);
        }
    }

    private Intento intentar(ArchivoXsd archivo, URI inicial) {
        URI actual = inicial;
        for (int saltos = 0; ; saltos++) {
            if (!esquemaPermitido(actual)) {
                return Intento.fallo(actual, null,
                        "solo se permite descargar por https (o http hacia la propia máquina en pruebas)", null, false);
            }
            HttpRequest peticion = HttpRequest.newBuilder(actual)
                    .timeout(TIEMPO_PETICION)
                    .header("User-Agent", USER_AGENT)
                    .GET()
                    .build();
            HttpResponse<InputStream> respuesta;
            try {
                respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofInputStream());
            } catch (IOException e) {
                return Intento.fallo(actual, null, "error de red (" + e.getClass().getSimpleName() + ")", e, true);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return Intento.fallo(actual, null, "descarga interrumpida", e, false);
            }
            try (InputStream cuerpo = respuesta.body()) {
                int codigo = respuesta.statusCode();
                if (REDIRECCIONES.contains(codigo)) {
                    String destino = respuesta.headers().firstValue("Location").orElse(null);
                    if (destino == null || saltos >= MAX_REDIRECCIONES) {
                        return Intento.fallo(actual, codigo, "redirección inválida o demasiadas redirecciones", null, false);
                    }
                    try {
                        actual = actual.resolve(destino);
                    } catch (IllegalArgumentException e) {
                        return Intento.fallo(actual, codigo, "la redirección trae una dirección mal formada", e, false);
                    }
                    continue;
                }
                if (codigo != 200) {
                    return Intento.fallo(actual, codigo, "respuesta HTTP inesperada", null, esReintentable(codigo));
                }
                long declarado = respuesta.headers().firstValueAsLong("Content-Length").orElse(-1);
                if (declarado > maxBytes) {
                    return Intento.fallo(actual, codigo, "el archivo supera el tope de " + maxBytes + " bytes", null, false);
                }
                byte[] bytes = cuerpo.readNBytes(maxBytes + 1);
                if (bytes.length > maxBytes) {
                    return Intento.fallo(actual, codigo, "el archivo supera el tope de " + maxBytes + " bytes", null, false);
                }
                return Intento.exito(bytes);
            } catch (IOException e) {
                return Intento.fallo(actual, respuesta.statusCode(),
                        "error de red al leer la respuesta (" + e.getClass().getSimpleName() + ")", e, true);
            }
        }
    }

    /** 400 se reintenta porque el servidor de Hacienda lo devuelve de forma intermitente a clientes no reconocidos. */
    private static boolean esReintentable(int codigo) {
        return codigo >= 500 || codigo == 400 || codigo == 429;
    }

    private boolean esquemaPermitido(URI uri) {
        if ("https".equalsIgnoreCase(uri.getScheme())) {
            return true;
        }
        return permitirHttpLocal && "http".equalsIgnoreCase(uri.getScheme())
                && uri.getHost() != null && HOSTS_LOCALES.contains(uri.getHost().toLowerCase());
    }

    private static void dormir(ArchivoXsd archivo, URI origen, long milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EsquemaNoDisponibleException(archivo.nombre(), origen.toString(), null, null, null,
                    "descarga interrumpida", e);
        }
    }

    private static String versionDelJar() {
        String v = Descargador.class.getPackage().getImplementationVersion();
        return v == null || v.isBlank() ? VERSION_POR_DEFECTO : v;
    }
}
