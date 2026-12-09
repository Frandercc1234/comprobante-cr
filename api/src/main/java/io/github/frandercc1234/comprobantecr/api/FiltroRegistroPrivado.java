package io.github.frandercc1234.comprobantecr.api;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.turbo.TurboFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.slf4j.Marker;

/**
 * Filtro de Logback que se evalúa antes que el nivel de cada logger: lo que niega aquí no se registra aunque
 * alguien suba un nivel con {@code logging.level.*} o {@code LOGGING_LEVEL_*}. Garantiza la sección 7 del
 * blueprint (ningún registro con contenido del XML):
 * <ul>
 *   <li>Santuario ({@code org.apache.xml.security}) nunca registra: en WARNING escribe URIs y digests, y en DEBUG
 *       el comprobante canonicalizado completo.</li>
 *   <li>Tomcat y Spring Web solo registran ERROR: en DEBUG Tomcat copia los bytes recibidos y Spring los
 *       parámetros y cabeceras; en INFO o WARN algunos mensajes citan parte de la solicitud.</li>
 *   <li>Cualquier otro logger de terceros solo registra WARN o más: en DEBUG y TRACE no hay garantías.</li>
 *   <li>Los loggers de la API pasan sin cambios (no registran contenido) y Spring Boot puede decir INFO al
 *       arrancar.</li>
 * </ul>
 */
public final class FiltroRegistroPrivado extends TurboFilter {

    private static final String API = "io.github.frandercc1234.comprobantecr.api";
    private static final String[] SOLO_ERROR = {
        "org.apache.coyote", "org.apache.tomcat", "org.apache.catalina", "org.springframework.web",
        "org.springframework.http", "tools.jackson", "com.fasterxml.jackson"
    };

    @Override
    public FilterReply decide(Marker marcador, Logger logger, Level nivel, String formato, Object[] parametros,
                              Throwable error) {
        if (nivel == null || logger == null) {
            return FilterReply.NEUTRAL;
        }
        String nombre = logger.getName();
        if (nombre.startsWith("org.apache.xml.security")) {
            return FilterReply.DENY;
        }
        if (nombre.startsWith(API)) {
            return FilterReply.NEUTRAL;
        }
        for (String prefijo : SOLO_ERROR) {
            if (nombre.startsWith(prefijo)) {
                return nivel.isGreaterOrEqual(Level.ERROR) ? FilterReply.NEUTRAL : FilterReply.DENY;
            }
        }
        if (nivel.isGreaterOrEqual(Level.WARN)) {
            return FilterReply.NEUTRAL;
        }
        if (nivel.isGreaterOrEqual(Level.INFO) && nombre.startsWith("org.springframework.boot")) {
            return FilterReply.NEUTRAL;
        }
        return FilterReply.DENY;
    }
}
