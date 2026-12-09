package io.github.frandercc1234.comprobantecr.api;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuración de la API (prefijo {@code api}). {@code application.yml} enlaza cada valor con su variable
 * de entorno de la sección 11 del blueprint.
 *
 * @param limitePorMinuto    solicitudes permitidas por cliente en cada ventana ({@code LIMITE_POR_MINUTO})
 * @param ventanaLimite      duración de la ventana del límite de uso (un minuto; se cambia solo en pruebas)
 * @param maxClientesLimite  tope de clientes que el límite recuerda a la vez (acota la memoria)
 * @param proxiesConfiables  proxies de confianza delante de la API: cuántos valores de {@code X-Forwarded-For},
 *                           contados desde la derecha, agregó la infraestructura propia. 0 ignora la cabecera.
 * @param tamanoMaximoBytes  tamaño máximo del XML ({@code TAMANO_MAXIMO_BYTES})
 * @param tiempoMaximo       tiempo máximo de una validación, contando la espera en cola
 * @param tiempoMaximoLectura tiempo máximo para recibir el cuerpo completo (contra clientes muy lentos)
 * @param hilosValidacion    hilos que validan en paralelo
 * @param colaValidacion     validaciones que pueden esperar turno; las demás reciben 503 de inmediato
 * @param corsOrigins        orígenes permitidos separados por comas ({@code CORS_ORIGINS}); vacío: ninguno
 * @param xsdDir             directorio con los XSD oficiales ya descargados (la imagen Docker lo define); vacío:
 *                           la caché del usuario de core, que descarga en el primer uso
 * @param maxEnCursoPorCliente solicitudes que un mismo cliente puede tener abiertas a la vez (recibiendo el cuerpo,
 *                           esperando o validando); las demás reciben 429 al instante
 */
@ConfigurationProperties("api")
public record PropiedadesApi(
        @DefaultValue("30") int limitePorMinuto,
        @DefaultValue("1m") Duration ventanaLimite,
        @DefaultValue("10000") int maxClientesLimite,
        @DefaultValue("1") int proxiesConfiables,
        @DefaultValue("1048576") long tamanoMaximoBytes,
        @DefaultValue("5s") Duration tiempoMaximo,
        @DefaultValue("5s") Duration tiempoMaximoLectura,
        @DefaultValue("2") int hilosValidacion,
        @DefaultValue("4") int colaValidacion,
        @DefaultValue("") String corsOrigins,
        @DefaultValue("") String xsdDir,
        @DefaultValue("2") int maxEnCursoPorCliente) {

    /** Mismo tope que core por defecto (ADR 0003): la API nunca acepta más que la librería. */
    static final long TAMANO_TECHO = 10L * 1024 * 1024;

    /** Margen para las cabeceras y separadores de un cuerpo multipart (el archivo sigue limitado al máximo). */
    static final long MARGEN_MULTIPART = 16 * 1024;

    /** Origen web: esquema, host y puerto opcional, sin ruta, comodines ni credenciales. */
    private static final Pattern ORIGEN = Pattern.compile("https?://[A-Za-z0-9.-]+(:\\d{1,5})?");

    public PropiedadesApi {
        positivo(limitePorMinuto, "api.limite-por-minuto");
        positivo(maxClientesLimite, "api.max-clientes-limite");
        positivo(hilosValidacion, "api.hilos-validacion");
        positivo(maxEnCursoPorCliente, "api.max-en-curso-por-cliente");
        if (colaValidacion < 0) {
            throw new IllegalArgumentException("api.cola-validacion no puede ser negativa");
        }
        if (proxiesConfiables < 0 || proxiesConfiables > 5) {
            throw new IllegalArgumentException("api.proxies-confiables debe estar entre 0 y 5");
        }
        if (tamanoMaximoBytes <= 0 || tamanoMaximoBytes > TAMANO_TECHO) {
            throw new IllegalArgumentException("api.tamano-maximo-bytes debe estar entre 1 y " + TAMANO_TECHO);
        }
        positivo(ventanaLimite, "api.ventana-limite");
        positivo(tiempoMaximo, "api.tiempo-maximo");
        positivo(tiempoMaximoLectura, "api.tiempo-maximo-lectura");
        corsOrigins = corsOrigins == null ? "" : corsOrigins;
        xsdDir = xsdDir == null ? "" : xsdDir.strip();
        origenes(corsOrigins); // falla al arrancar si hay un origen mal escrito o un comodín
    }

    /** Orígenes de {@code CORS_ORIGINS}, sin espacios ni barra final. */
    public List<String> origenesCors() {
        return origenes(corsOrigins);
    }

    /** Tamaño máximo de un cuerpo multipart completo. */
    public long tamanoMaximoMultipart() {
        return tamanoMaximoBytes + MARGEN_MULTIPART;
    }

    private static List<String> origenes(String lista) {
        return Arrays.stream(lista.split(","))
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .map(s -> s.endsWith("/") ? s.substring(0, s.length() - 1) : s)
                .peek(s -> {
                    if (!ORIGEN.matcher(s).matches()) {
                        throw new IllegalArgumentException("CORS_ORIGINS tiene un origen no válido (se espera "
                                + "https://host o http://host:puerto, sin comodines ni rutas): " + s);
                    }
                })
                .distinct()
                .toList();
    }

    private static void positivo(int valor, String nombre) {
        if (valor <= 0) {
            throw new IllegalArgumentException(nombre + " debe ser mayor que cero");
        }
    }

    private static void positivo(Duration valor, String nombre) {
        if (valor == null || valor.isZero() || valor.isNegative()) {
            throw new IllegalArgumentException(nombre + " debe ser mayor que cero");
        }
    }
}
