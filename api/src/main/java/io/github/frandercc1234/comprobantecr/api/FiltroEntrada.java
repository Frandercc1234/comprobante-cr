package io.github.frandercc1234.comprobantecr.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Revisa el cuerpo antes de que nadie lo lea. Este filtro y los anteriores de la API se registran con más prioridad
 * que los filtros de Spring, y además {@code FormContentFilter} y {@code HiddenHttpMethodFilter} están apagados
 * ({@code application.yml}): ningún filtro de Spring lee un cuerpo antes de estos controles.
 * <ul>
 *   <li>Solo POST lleva cuerpo. Cualquier otro método con cuerpo ({@code Content-Length} mayor que cero o
 *       {@code Transfer-Encoding}) recibe 405 sin leer nada: así un PUT, PATCH o DELETE con un formulario
 *       {@code application/x-www-form-urlencoded} enorme nunca se procesa.</li>
 *   <li>Un {@code Content-Length} mayor que el máximo recibe 413 sin leer nada. Un cuerpo sin
 *       {@code Content-Length} (transferencia chunked) lo corta la lectura acotada del controlador o, en multipart,
 *       el límite de Tomcat ({@code MultipartConfigElement}).</li>
 *   <li>Todo POST, en cualquier ruta, debe ser {@code application/xml}, {@code text/xml} o
 *       {@code multipart/form-data}; si no, 415. Se mira en todas las rutas a propósito: así nada llega a hacer que
 *       Tomcat lea un formulario {@code application/x-www-form-urlencoded}, ni con una variante de la ruta.</li>
 * </ul>
 * El parámetro {@code charset} del tipo de contenido se ignora: el parser de core decide la codificación con la
 * declaración XML y la marca de orden de bytes, como en la CLI.
 */
final class FiltroEntrada extends OncePerRequestFilter {

    private static final Set<String> TIPOS_XML = Set.of("application/xml", "text/xml");
    private static final String MULTIPART = "multipart/form-data";
    private static final Pattern TIPO = Pattern.compile("[a-z0-9!#$&^_.+-]+/[a-z0-9!#$&^_.+-]+");

    private final long maximo;
    private final long maximoMultipart;

    FiltroEntrada(long maximo, long maximoMultipart) {
        this.maximo = maximo;
        this.maximoMultipart = maximoMultipart;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest solicitud, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        if (!"POST".equals(solicitud.getMethod()) && conCuerpo(solicitud)) {
            Problemas.escribir(respuesta, 405, Problemas.titulo(405),
                    "Solo POST /v1/validar admite un cuerpo.",
                    Map.of("Allow", "/v1/validar".equals(solicitud.getRequestURI()) ? "POST" : "GET"));
            return;
        }
        String tipo = tipoBase(solicitud.getContentType());
        boolean multipart = MULTIPART.equals(tipo);
        long declarado = solicitud.getContentLengthLong();
        if (declarado > (multipart ? maximoMultipart : maximo)) {
            Problemas.escribir(respuesta, ControladorValidacion.demasiadoGrande(maximo));
            return;
        }
        if ("POST".equals(solicitud.getMethod()) && !multipart && (tipo == null || !TIPOS_XML.contains(tipo))) {
            Problemas.escribir(respuesta, 415);
            return;
        }
        cadena.doFilter(solicitud, respuesta);
    }

    private static boolean conCuerpo(HttpServletRequest solicitud) {
        return solicitud.getContentLengthLong() > 0 || solicitud.getHeader("Transfer-Encoding") != null;
    }

    /**
     * Tipo y subtipo en minúsculas, sin parámetros; {@code null} si falta o no tiene la forma {@code tipo/subtipo}.
     * No usa el parser de Spring porque ese rechaza un {@code charset} desconocido, y el charset se ignora.
     */
    static String tipoBase(String contentType) {
        if (contentType == null) {
            return null;
        }
        int puntoYComa = contentType.indexOf(';');
        String base = (puntoYComa < 0 ? contentType : contentType.substring(0, puntoYComa)).strip()
                .toLowerCase(Locale.ROOT);
        return TIPO.matcher(base).matches() ? base : null;
    }
}
