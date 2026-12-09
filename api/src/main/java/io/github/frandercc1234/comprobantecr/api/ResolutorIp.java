package io.github.frandercc1234.comprobantecr.api;

import jakarta.servlet.http.HttpServletRequest;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Decide qué cliente hizo la solicitud, para el límite de uso. El resultado es una clave en memoria: nunca se
 * registra ni sale en una respuesta.
 *
 * <p><b>X-Forwarded-For.</b> Cada proxy <em>agrega</em> al final la dirección de quien le habló, y un cliente puede
 * mandar la cabecera ya llena con lo que quiera. El valor de más a la izquierda (el "cliente original") lo controla
 * el cliente y no sirve para limitar. El único valor confiable es el que agregó el proxy propio: con
 * {@code proxiesConfiables = n}, el n-ésimo contando desde la derecha. Render agrega la IP del cliente al final y
 * no borra lo que venía (ver el reporte del paso 12), así que el valor por defecto es 1. Con 0 se ignora la
 * cabecera y se usa la dirección de la conexión (despliegue sin proxy). Si la cabecera trae menos valores de los
 * esperados o el valor no es una IP, se usa la dirección de la conexión.
 *
 * <p><b>IPv6.</b> Un cliente IPv6 suele tener un /64 entero; se agrupa por /64 para que no pueda rotar direcciones
 * dentro de su propia red y saltarse el límite.
 */
final class ResolutorIp {

    /** Tope de valores que se miran: la cabecera completa no puede pasar de unos 8 KB igual. */
    private static final int MAX_VALORES = 64;
    private static final Pattern IPV4 =
            Pattern.compile("(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)(\\.(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)){3}");
    /** Solo caracteres de un literal IPv6 (sin zona): así {@link InetAddress#getByName} nunca consulta DNS. */
    private static final Pattern IPV6 = Pattern.compile("[0-9A-Fa-f:.]{2,45}");

    private final int proxiesConfiables;

    ResolutorIp(int proxiesConfiables) {
        this.proxiesConfiables = proxiesConfiables;
    }

    String clave(HttpServletRequest solicitud) {
        String conexion = solicitud.getRemoteAddr();
        if (proxiesConfiables > 0) {
            List<String> valores = valoresXff(solicitud);
            if (valores.size() >= proxiesConfiables) {
                String candidato = normalizar(valores.get(valores.size() - proxiesConfiables));
                if (candidato != null) {
                    return candidato;
                }
            }
        }
        String directa = normalizar(conexion);
        return directa != null ? directa : "desconocido";
    }

    /** Valores de todas las cabeceras X-Forwarded-For, en orden (varias líneas equivalen a una lista unida). */
    private static List<String> valoresXff(HttpServletRequest solicitud) {
        List<String> valores = new ArrayList<>();
        for (String linea : Collections.list(solicitud.getHeaders("X-Forwarded-For"))) {
            // Los vacíos conservan su lugar: si se saltaran, un valor del cliente podría correrse a la posición
            // del proxy. Un valor vacío en esa posición no es una IP y se usa la conexión.
            for (String parte : linea.split(",", -1)) {
                valores.add(parte.strip());
            }
        }
        return valores.size() > MAX_VALORES ? valores.subList(valores.size() - MAX_VALORES, valores.size()) : valores;
    }

    /** Clave estable de una IP literal, o {@code null} si el texto no es una IP. */
    static String normalizar(String texto) {
        if (texto == null) {
            return null;
        }
        String t = texto.strip();
        if (t.startsWith("[") && t.endsWith("]")) {
            t = t.substring(1, t.length() - 1);
        }
        if (IPV4.matcher(t).matches()) {
            return t;
        }
        if (!t.contains(":") || !IPV6.matcher(t).matches()) {
            return null;
        }
        try {
            InetAddress direccion = InetAddress.getByName(t); // literal: sin consulta DNS
            byte[] bytes = direccion.getAddress();
            if (!(direccion instanceof Inet6Address)) {
                return direccion.getHostAddress(); // IPv4 mapeada en IPv6
            }
            for (int i = 8; i < 16; i++) {
                bytes[i] = 0;
            }
            return "v6:" + HexFormat.of().formatHex(bytes, 0, 8) + "/64";
        } catch (UnknownHostException | RuntimeException e) {
            return null;
        }
    }
}
