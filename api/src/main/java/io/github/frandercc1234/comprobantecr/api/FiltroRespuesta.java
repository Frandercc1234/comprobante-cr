package io.github.frandercc1234.comprobantecr.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Primer filtro: pone las cabeceras de seguridad y registra una línea por solicitud.
 *
 * <p>La línea tiene solo lo que permite la sección 7 del blueprint: método, ruta, código, duración y tamaño del
 * cuerpo en bytes ({@code Content-Length}; {@code -} si el cliente no lo mandó). Nada del cuerpo, ni la IP, ni la
 * consulta ({@code ?conjunto=...}), ni cabeceras. La ruta se registra solo si es una de las rutas de la API; las
 * demás salen como {@code (otra)}, porque una ruta inventada por el cliente podría llevar cualquier texto.
 */
final class FiltroRespuesta extends OncePerRequestFilter {

    static final String LOGGER = "io.github.frandercc1234.comprobantecr.api.acceso";

    private static final Logger REGISTRO = LoggerFactory.getLogger(LOGGER);
    private static final Set<String> RUTAS =
            Set.of("/v1/validar", "/v1/reglas", "/v1/conjuntos", "/actuator/health", "/error");
    private static final Set<String> METODOS =
            Set.of("GET", "POST", "PUT", "DELETE", "PATCH", "HEAD", "OPTIONS", "TRACE");

    @Override
    protected void doFilterInternal(HttpServletRequest solicitud, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        long inicio = System.nanoTime();
        cabecerasDeSeguridad(respuesta);
        try {
            cadena.doFilter(solicitud, respuesta);
            // Algunos errores salen sin cuerpo (por ejemplo, un 404 de actuator): también van en problem+json.
            if (respuesta.getStatus() >= 400 && !respuesta.isCommitted() && respuesta.getContentType() == null) {
                Problemas.escribir(respuesta, respuesta.getStatus());
            }
        } finally {
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            long largo = solicitud.getContentLengthLong();
            if (REGISTRO.isInfoEnabled()) {
                REGISTRO.info("{} {} {} {}ms {}", metodo(solicitud), ruta(solicitud), respuesta.getStatus(), ms,
                        largo >= 0 ? largo + "B" : "-");
            }
        }
    }

    /** Cabeceras para una API JSON: sin caché, sin interpretar el tipo, sin marcos ni contenido activo. */
    static void cabecerasDeSeguridad(HttpServletResponse respuesta) {
        respuesta.setHeader("X-Content-Type-Options", "nosniff");
        respuesta.setHeader("Cache-Control", "no-store");
        respuesta.setHeader("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
        respuesta.setHeader("X-Frame-Options", "DENY");
        respuesta.setHeader("Referrer-Policy", "no-referrer");
        respuesta.setHeader("Strict-Transport-Security", "max-age=31536000");
    }

    private static String metodo(HttpServletRequest solicitud) {
        String m = solicitud.getMethod();
        return METODOS.contains(m) ? m : "(otro)";
    }

    private static String ruta(HttpServletRequest solicitud) {
        String r = solicitud.getRequestURI();
        return RUTAS.contains(r) ? r : "(otra)";
    }
}
