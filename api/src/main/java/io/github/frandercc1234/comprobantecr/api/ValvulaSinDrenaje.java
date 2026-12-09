package io.github.frandercc1234.comprobantecr.api;

import jakarta.servlet.ServletException;
import java.io.IOException;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.valves.ValveBase;
import org.apache.coyote.ActionCode;

/**
 * Cuando la API rechaza una solicitud que trae cuerpo (405, 413, 415, 429...), Tomcat por defecto lee y descarta el
 * resto del cuerpo para reusar la conexión, y espera hasta {@code connection-timeout} si el cliente no lo manda. En ese
 * tiempo el hilo queda ocupado: un atacante podría bloquear todos los hilos con cuerpos declarados que nunca llegan,
 * aunque cada uno reciba su rechazo al instante.
 *
 * <p>Esta válvula, después de la aplicación, le dice a Tomcat que no drene ese cuerpo y cierre la conexión al terminar
 * la respuesta (el mismo mecanismo que Tomcat usa para subidas abortadas). Una respuesta exitosa no cambia: el
 * controlador ya leyó todo el cuerpo.
 */
final class ValvulaSinDrenaje extends ValveBase {

    ValvulaSinDrenaje() {
        super(true);
    }

    @Override
    public void invoke(Request solicitud, Response respuesta) throws IOException, ServletException {
        try {
            getNext().invoke(solicitud, respuesta);
        } finally {
            if (respuesta.getStatus() >= 400 && conCuerpo(solicitud)) {
                solicitud.getCoyoteRequest().action(ActionCode.DISABLE_SWALLOW_INPUT, null);
            }
        }
    }

    private static boolean conCuerpo(Request solicitud) {
        return solicitud.getContentLengthLong() > 0 || solicitud.getHeader("Transfer-Encoding") != null;
    }
}
