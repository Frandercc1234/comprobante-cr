package io.github.frandercc1234.comprobantecr.api;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Página de error del contenedor ({@code /error}): reemplaza a la de Spring Boot, que devuelve la ruta, la fecha y,
 * según la configuración, el mensaje de la excepción. Aquí sale el mismo {@code problem+json} que en el resto de la
 * API. Pedida directamente (sin error en curso) responde 404.
 */
@RestController
final class ControladorErrores implements ErrorController {

    @RequestMapping("/error")
    void error(HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        Object codigo = solicitud.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int estado = codigo instanceof Integer i && i >= 400 && i <= 599 ? i : 404;
        FiltroRespuesta.cabecerasDeSeguridad(respuesta);
        Problemas.escribir(respuesta, estado);
    }
}
