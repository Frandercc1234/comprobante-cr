package io.github.frandercc1234.comprobantecr.api;

import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Límite de uso por cliente. Va antes que cualquier filtro que lea el cuerpo y antes de Spring MVC: un 429 cuesta una
 * búsqueda en un mapa. Aplica a todas las rutas menos {@code /actuator/health} (la usa el chequeo de Render y nunca
 * pasa por la cola de validación). Los preflight de CORS no llegan aquí: los responde antes el filtro de CORS.
 *
 * <p>Dos controles:
 * <ul>
 *   <li><b>Solicitudes abiertas</b>: como mucho {@code maxEnCursoPorCliente} a la vez por cliente (ver
 *       {@link EnCursoPorCliente}).</li>
 *   <li><b>Fichas por ventana</b> ({@code LIMITE_POR_MINUTO}): cada solicitud cuesta 1 ficha más 1 por cada 64 KiB
 *       de cuerpo, porque validar 1 MiB cuesta mucho más que validar 9 KB. Sin {@code Content-Length} (chunked) se
 *       cobra el máximo posible. El costo nunca pasa del tamaño del bucket, así que toda solicitud puede pasar en
 *       algún momento. Con 30 fichas, una factura normal cuesta 1 y un XML de 1 MiB, 17.</li>
 * </ul>
 */
final class FiltroLimiteUso extends OncePerRequestFilter {

    static final long BYTES_POR_FICHA = 64 * 1024;
    private static final String SALUD = "/actuator/health";

    private final LimitadorPorIp limitador;
    private final EnCursoPorCliente enCurso;
    private final ResolutorIp resolutor;
    private final int limite;
    private final long tamanoMaximo;

    FiltroLimiteUso(LimitadorPorIp limitador, EnCursoPorCliente enCurso, ResolutorIp resolutor, int limite,
                    long tamanoMaximo) {
        this.limitador = limitador;
        this.enCurso = enCurso;
        this.resolutor = resolutor;
        this.limite = limite;
        this.tamanoMaximo = tamanoMaximo;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest solicitud) {
        return SALUD.equals(solicitud.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest solicitud, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        String cliente = resolutor.clave(solicitud);
        if (!enCurso.entrar(cliente)) {
            Problemas.escribir(respuesta, 429, Problemas.titulo(429),
                    "Tiene demasiadas solicitudes en curso. Espere a que terminen e intente de nuevo.",
                    Map.of("Retry-After", "1"));
            return;
        }
        try {
            ConsumptionProbe prueba = limitador.consumir(cliente, fichas(solicitud));
            if (!prueba.isConsumed()) {
                long segundos = Math.max(1, (prueba.getNanosToWaitForRefill() + 999_999_999L) / 1_000_000_000L);
                Problemas.escribir(respuesta, 429, Problemas.titulo(429),
                        "Se superó el límite de uso (" + limite + " por minuto; un XML grande cuenta más). "
                                + "Intente de nuevo en " + segundos + " segundos.",
                        Map.of("Retry-After", Long.toString(segundos)));
                return;
            }
            cadena.doFilter(solicitud, respuesta);
        } finally {
            enCurso.salir(cliente);
        }
    }

    long fichas(HttpServletRequest solicitud) {
        long largo = solicitud.getContentLengthLong();
        long bytes;
        if (largo >= 0) {
            bytes = largo;
        } else {
            bytes = solicitud.getHeader("Transfer-Encoding") != null ? tamanoMaximo : 0;
        }
        return Math.min(limite, 1 + bytes / BYTES_POR_FICHA);
    }
}
