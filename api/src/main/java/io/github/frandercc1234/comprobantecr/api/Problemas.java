package io.github.frandercc1234.comprobantecr.api;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Escribe respuestas {@code application/problem+json} (RFC 9457) directamente en la respuesta del servlet, sin
 * negociación de contenido: así salen igual desde un filtro, desde el manejador de errores de Spring y desde la
 * página de error del contenedor, aunque el cliente pida otro {@code Accept}.
 *
 * <p>Solo campos {@code type}, {@code title}, {@code status} y {@code detail}, con textos fijos: nunca contenido
 * del XML, ni la ruta pedida, ni trazas, ni versiones de librerías.
 */
final class Problemas {

    static final String TIPO = "application/problem+json";

    private Problemas() {}

    static void escribir(HttpServletResponse respuesta, ApiException e) throws IOException {
        escribir(respuesta, e.estado(), e.titulo(), e.detalle(), e.cabeceras());
    }

    static void escribir(HttpServletResponse respuesta, int estado) throws IOException {
        escribir(respuesta, estado, titulo(estado), detalle(estado), Map.of());
    }

    static void escribir(HttpServletResponse respuesta, int estado, String titulo, String detalle,
                         Map<String, String> cabeceras) throws IOException {
        if (respuesta.isCommitted()) {
            return;
        }
        respuesta.resetBuffer();
        respuesta.setStatus(estado);
        // Un error puede llegar antes de leer el cuerpo; ValvulaSinDrenaje hace que Tomcat no lo espere y cierre. Se
        // avisa aquí para que ningún cliente o proxy intente reusar esa conexión.
        respuesta.setHeader("Connection", "close");
        cabeceras.forEach(respuesta::setHeader);
        byte[] bytes = json(estado, titulo, detalle).getBytes(StandardCharsets.UTF_8);
        respuesta.setContentType(TIPO);
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.setContentLength(bytes.length);
        respuesta.getOutputStream().write(bytes);
        respuesta.flushBuffer();
    }

    static String json(int estado, String titulo, String detalle) {
        return "{\"type\":\"about:blank\",\"title\":" + cadena(titulo) + ",\"status\":" + estado
                + ",\"detail\":" + cadena(detalle) + "}";
    }

    static String titulo(int estado) {
        return switch (estado) {
            case 400 -> "Solicitud no válida";
            case 403 -> "Prohibido";
            case 404 -> "No encontrado";
            case 405 -> "Método no permitido";
            case 406 -> "No aceptable";
            case 408 -> "Tiempo de envío agotado";
            case 413 -> "Contenido demasiado grande";
            case 414 -> "Ruta demasiado larga";
            case 415 -> "Tipo de contenido no soportado";
            case 429 -> "Demasiadas solicitudes";
            case 431 -> "Cabeceras demasiado grandes";
            case 503 -> "Servicio no disponible";
            default -> estado >= 500 ? "Error interno" : "Solicitud no válida";
        };
    }

    static String detalle(int estado) {
        return switch (estado) {
            case 404 -> "La ruta no existe. Rutas disponibles: POST /v1/validar, GET /v1/reglas, GET /v1/conjuntos.";
            case 405 -> "La ruta no admite ese método.";
            case 406 -> "Las respuestas de esta API son JSON.";
            case 413 -> "El cuerpo supera el tamaño máximo permitido.";
            case 414 -> "La ruta o la consulta son demasiado largas.";
            case 431 -> "Las cabeceras de la solicitud son demasiado grandes.";
            case 415 -> "Envíe el XML como application/xml, text/xml o multipart/form-data con el campo archivo.";
            case 503 -> "El servicio no está disponible en este momento. Intente de nuevo en unos segundos.";
            default -> estado >= 500 ? "Ocurrió un error inesperado. Intente de nuevo." : "La solicitud no es válida.";
        };
    }

    private static String cadena(String valor) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (c == '"' || c == '\\') {
                sb.append('\\').append(c);
            } else if (c < 0x20 || c == 0x2028 || c == 0x2029) {
                sb.append(String.format("\\u%04x", (int) c));
            } else {
                sb.append(c);
            }
        }
        return sb.append('"').toString();
    }
}
