package io.github.frandercc1234.comprobantecr.api;

import java.io.IOException;
import java.io.Writer;
import java.util.concurrent.atomic.AtomicBoolean;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.valves.ErrorReportValve;
import org.apache.coyote.ActionCode;

/**
 * Reemplaza la página de error HTML de Tomcat. La usa el contenedor para los errores que detecta antes de llegar a la
 * aplicación: una ruta de más de 8 KB, cabeceras demasiado grandes o mal formadas, un {@code %00} en la ruta. Responde
 * el mismo {@code application/problem+json} que el resto de la API, con textos fijos: sin la versión de Tomcat, sin
 * traza y sin nada de la solicitud.
 *
 * <p>Pública con constructor vacío porque Tomcat la instancia por nombre ({@code errorReportValveClass}).
 */
public final class ValvulaErrores extends ErrorReportValve {

    public ValvulaErrores() {
        setShowReport(false);
        setShowServerInfo(false);
    }

    @Override
    protected void report(Request solicitud, Response respuesta, Throwable error) {
        int estado = respuesta.getStatus();
        if (estado < 400 || respuesta.getContentWritten() > 0 || !respuesta.setErrorReported()) {
            return;
        }
        AtomicBoolean puedeEscribir = new AtomicBoolean(false);
        respuesta.getCoyoteResponse().action(ActionCode.IS_IO_ALLOWED, puedeEscribir);
        if (!puedeEscribir.get()) {
            return;
        }
        try {
            respuesta.setContentType(Problemas.TIPO);
            respuesta.setCharacterEncoding("UTF-8");
            respuesta.setHeader("X-Content-Type-Options", "nosniff");
            respuesta.setHeader("Cache-Control", "no-store");
            Writer salida = respuesta.getReporter();
            if (salida != null) {
                salida.write(Problemas.json(estado, Problemas.titulo(estado), Problemas.detalle(estado)));
                respuesta.finishResponse();
            }
        } catch (IOException | IllegalStateException e) {
            // La conexión ya no admite respuesta: no hay nada más que hacer.
        }
    }
}
