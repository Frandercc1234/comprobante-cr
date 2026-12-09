package io.github.frandercc1234.comprobantecr.api;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.read.ListAppender;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.LoggerFactory;

/**
 * Captura todo lo que llega a Logback con todos los loggers en TRACE (también los de {@code java.util.logging}, que
 * usan Tomcat y Santuario): el peor caso de alguien que sube los niveles con {@code logging.level.*}. Lo que deja
 * pasar {@link FiltroRegistroPrivado} es lo que se escribiría en el registro.
 */
final class CapturaRegistro implements AutoCloseable {

    private final LoggerContext contexto = (LoggerContext) LoggerFactory.getILoggerFactory();
    private final ListAppender<ILoggingEvent> lista = new ListAppender<>();
    private final Map<Logger, Level> niveles = new HashMap<>();
    private final java.util.logging.Level nivelJul;

    CapturaRegistro() {
        lista.setContext(contexto);
        lista.start();
        Logger raiz = contexto.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        raiz.addAppender(lista);
        for (Logger l : contexto.getLoggerList()) {
            niveles.put(l, l.getLevel());
            l.setLevel(Level.TRACE);
        }
        java.util.logging.Logger julRaiz = java.util.logging.Logger.getLogger("");
        nivelJul = julRaiz.getLevel();
        julRaiz.setLevel(java.util.logging.Level.ALL);
        for (String nombre : List.of("org.apache", "org.apache.xml.security", "org.apache.coyote", "org.apache.tomcat",
                "org.apache.catalina")) {
            java.util.logging.Logger.getLogger(nombre).setLevel(java.util.logging.Level.ALL);
        }
    }

    List<ILoggingEvent> eventos() {
        return List.copyOf(lista.list);
    }

    /** Mensaje, argumentos y excepción de cada evento, como texto. */
    List<String> textos() {
        return eventos().stream().map(e -> e.getLoggerName() + " " + e.getFormattedMessage()
                + (e.getThrowableProxy() == null ? "" : ThrowableProxyUtil.asString(e.getThrowableProxy()))).toList();
    }

    @Override
    public void close() {
        contexto.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).detachAppender(lista);
        niveles.forEach(Logger::setLevel);
        java.util.logging.Logger.getLogger("").setLevel(nivelJul);
        lista.stop();
    }
}
