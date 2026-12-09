package io.github.frandercc1234.comprobantecr.api;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

/**
 * Convierte toda excepción de Spring MVC en un {@code application/problem+json} con textos propios. Nunca se usa el
 * mensaje de la excepción (podría citar el contenido recibido o detalles internos) y no se registra nada salvo la
 * clase de un error inesperado.
 */
@RestControllerAdvice
final class ManejadorErrores {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    private final long maximo;

    ManejadorErrores(PropiedadesApi propiedades) {
        this.maximo = propiedades.tamanoMaximoBytes();
    }

    @ExceptionHandler(ApiException.class)
    void api(ApiException e, HttpServletResponse respuesta) throws IOException {
        Problemas.escribir(respuesta, e);
    }

    @ExceptionHandler(MultipartException.class)
    void multipart(MultipartException e, HttpServletResponse respuesta) throws IOException {
        if (causa(e, "FileCountLimitExceeded")) {
            Problemas.escribir(respuesta, 400, Problemas.titulo(400),
                    "El formulario multipart trae demasiados campos: envíe solo el campo archivo.", Map.of());
            return;
        }
        if (e instanceof MaxUploadSizeExceededException || causa(e, "SizeLimitExceeded")
                || causa(e, "SizeException")) {
            Problemas.escribir(respuesta, ControladorValidacion.demasiadoGrande(maximo));
            return;
        }
        Problemas.escribir(respuesta, 400, Problemas.titulo(400), "No se pudo leer el formulario multipart.", Map.of());
    }

    @ExceptionHandler(Exception.class)
    void otra(Exception e, HttpServletResponse respuesta) throws IOException {
        if (e instanceof ErrorResponse error) {
            // 404, 405, 406 y demás errores de la solicitud que detecta Spring.
            int estado = error.getStatusCode().value();
            String permitidos = error.getHeaders().getFirst(HttpHeaders.ALLOW);
            Problemas.escribir(respuesta, estado, Problemas.titulo(estado), Problemas.detalle(estado),
                    permitidos == null ? Map.of() : Map.of(HttpHeaders.ALLOW, permitidos));
            return;
        }
        LOG.error("Error inesperado: {}", e.getClass().getName());
        Problemas.escribir(respuesta, 500);
    }

    /** Tomcat informa cada límite de multipart con su propia clase, envuelta por Spring. */
    private static boolean causa(Throwable e, String nombre) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t.getClass().getSimpleName().contains(nombre)) {
                return true;
            }
        }
        return false;
    }
}
