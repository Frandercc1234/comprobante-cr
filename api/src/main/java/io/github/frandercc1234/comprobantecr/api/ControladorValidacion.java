package io.github.frandercc1234.comprobantecr.api;

import io.github.frandercc1234.comprobantecr.reglas.CatalogoReglas;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code POST /v1/validar}. El cuerpo nunca pasa por un convertidor de Spring (que lo leería entero sin límite):
 * se lee del flujo del servlet con un tope de bytes y de tiempo. Un XML inválido es una respuesta 200 con
 * {@code valido: false}; los códigos de error son solo para problemas de la solicitud o del servidor.
 */
@RestController
final class ControladorValidacion {

    private static final int BLOQUE = 8 * 1024;
    private static final String CAMPO = "archivo";

    private final ServicioValidacion servicio;
    private final long maximo;
    private final Duration tiempoLectura;

    ControladorValidacion(ServicioValidacion servicio, PropiedadesApi propiedades) {
        this.servicio = servicio;
        this.maximo = propiedades.tamanoMaximoBytes();
        this.tiempoLectura = propiedades.tiempoMaximoLectura();
    }

    @PostMapping(path = "/v1/validar", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Resultado> validar(HttpServletRequest solicitud) {
        String conjunto = conjuntoPedido(solicitud);
        boolean multipart = "multipart/form-data".equals(FiltroEntrada.tipoBase(solicitud.getContentType()));
        byte[] xml = multipart ? leerMultipart(solicitud) : leerCuerpo(solicitud);
        if (vacio(xml)) {
            throw new ApiException(400, Problemas.titulo(400), "El cuerpo está vacío: envíe el XML del comprobante.");
        }
        return ResponseEntity.ok(servicio.validar(conjunto, xml));
    }

    /**
     * Conjunto de {@code ?conjunto=}, o el vigente si no viene. Se lee de la cadena de consulta, nunca del cuerpo,
     * y se comprueba antes de leer el cuerpo.
     */
    static String conjuntoPedido(HttpServletRequest solicitud) {
        List<String> valores = parametro(solicitud.getQueryString(), "conjunto");
        if (valores.isEmpty()) {
            return CatalogoReglas.ID_VIGENTE;
        }
        String id = valores.size() == 1 ? valores.get(0) : null;
        if (id == null || CatalogoReglas.porId(id).isEmpty()) {
            throw new ApiException(400, Problemas.titulo(400),
                    "El conjunto de reglas pedido no existe. Consulte GET /v1/conjuntos.");
        }
        return id;
    }

    static List<String> parametro(String consulta, String nombre) {
        List<String> valores = new ArrayList<>();
        if (consulta == null || consulta.isEmpty()) {
            return valores;
        }
        try {
            for (String par : consulta.split("&")) {
                int igual = par.indexOf('=');
                String clave = URLDecoder.decode(igual < 0 ? par : par.substring(0, igual), StandardCharsets.UTF_8);
                if (clave.equals(nombre)) {
                    valores.add(igual < 0 ? "" : URLDecoder.decode(par.substring(igual + 1), StandardCharsets.UTF_8));
                }
            }
        } catch (IllegalArgumentException e) {
            throw new ApiException(400, Problemas.titulo(400), "La cadena de consulta no es válida.");
        }
        return valores;
    }

    private byte[] leerCuerpo(HttpServletRequest solicitud) {
        try (InputStream entrada = solicitud.getInputStream()) {
            return leerAcotado(entrada, maximo, tiempoLectura);
        } catch (IOException e) {
            throw new ApiException(400, Problemas.titulo(400), "No se pudo leer el cuerpo de la solicitud.");
        }
    }

    private byte[] leerMultipart(HttpServletRequest solicitud) {
        List<Part> campos = new ArrayList<>();
        try {
            for (Part parte : solicitud.getParts()) {
                if (CAMPO.equals(parte.getName())) {
                    campos.add(parte);
                }
            }
        } catch (IOException | ServletException | IllegalStateException e) {
            throw new ApiException(400, Problemas.titulo(400), "No se pudo leer el formulario multipart.");
        }
        if (campos.size() != 1) {
            throw new ApiException(400, Problemas.titulo(400), campos.isEmpty()
                    ? "El formulario multipart debe traer el XML en el campo archivo."
                    : "El formulario multipart debe traer un solo campo archivo.");
        }
        Part parte = campos.get(0);
        if (parte.getSize() > maximo) {
            throw demasiadoGrande(maximo);
        }
        try (InputStream entrada = parte.getInputStream()) {
            return leerAcotado(entrada, maximo, tiempoLectura);
        } catch (IOException e) {
            throw new ApiException(400, Problemas.titulo(400), "No se pudo leer el campo archivo.");
        }
    }

    /**
     * Lee como mucho {@code maximo} bytes: al primer byte de más responde 413 sin seguir leyendo. Así un cuerpo
     * chunked (sin {@code Content-Length}) nunca ocupa más de {@code maximo} en memoria. El plazo corta a un
     * cliente que manda el cuerpo de a poco; cada lectura sigue además el tiempo de espera del conector.
     */
    static byte[] leerAcotado(InputStream entrada, long maximo, Duration plazo) throws IOException {
        long limite = System.nanoTime() + plazo.toNanos();
        ByteArrayOutputStream salida = new ByteArrayOutputStream((int) Math.min(maximo, 64 * 1024));
        byte[] bloque = new byte[BLOQUE];
        long total = 0;
        int leidos;
        while ((leidos = entrada.read(bloque, 0, (int) Math.min(BLOQUE, maximo - total + 1))) != -1) {
            total += leidos;
            if (total > maximo) {
                throw demasiadoGrande(maximo);
            }
            salida.write(bloque, 0, leidos);
            if (System.nanoTime() - limite > 0) {
                throw new ApiException(408, Problemas.titulo(408),
                        "El cuerpo tardó demasiado en llegar. Intente de nuevo.", Map.of("Connection", "close"));
            }
        }
        return salida.toByteArray();
    }

    static ApiException demasiadoGrande(long maximo) {
        return new ApiException(413, Problemas.titulo(413),
                "El XML supera el máximo de " + maximo + " bytes (" + (maximo / 1024) + " KiB).");
    }

    /** Vacío o solo espacios (con o sin marca de orden de bytes UTF-8). */
    static boolean vacio(byte[] xml) {
        int i = xml.length >= 3 && (xml[0] & 0xFF) == 0xEF && (xml[1] & 0xFF) == 0xBB && (xml[2] & 0xFF) == 0xBF ? 3 : 0;
        for (; i < xml.length; i++) {
            byte b = xml[i];
            if (b != ' ' && b != '\t' && b != '\r' && b != '\n') {
                return false;
            }
        }
        return true;
    }
}
