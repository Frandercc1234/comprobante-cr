package io.github.frandercc1234.comprobantecr.resultado;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Properties;

/**
 * Arma hallazgos con los textos de {@code reglas/mensajes_es.properties}.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 */
public final class Mensajes {

    private static final String RECURSO = "/reglas/mensajes_es.properties";
    private static final Properties TEXTOS = cargar();

    private Mensajes() {}

    private static Properties cargar() {
        try (InputStream in = Mensajes.class.getResourceAsStream(RECURSO)) {
            if (in == null) {
                throw new IllegalStateException("Falta el recurso " + RECURSO);
            }
            Properties p = new Properties();
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return p;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String titulo(String reglaId) {
        return texto(reglaId + ".titulo");
    }

    public static Hallazgo hallazgo(String reglaId, Severidad severidad, Ubicacion ubicacion,
                                    String referencia, Object... argumentos) {
        String mensaje = new MessageFormat(texto(reglaId + ".mensaje")).format(argumentos);
        return new Hallazgo(reglaId, severidad, ubicacion, mensaje, texto(reglaId + ".comoCorregir"), referencia);
    }

    /**
     * Como {@link #hallazgo}, pero con los textos de una variante de la regla: las claves son
     * {@code <reglaId>.<variante>.mensaje} y {@code <reglaId>.<variante>.comoCorregir}. El hallazgo
     * conserva {@code reglaId} como id.
     */
    public static Hallazgo hallazgoVariante(String reglaId, String variante, Severidad severidad,
                                            Ubicacion ubicacion, String referencia, Object... argumentos) {
        String base = reglaId + "." + variante;
        String mensaje = new MessageFormat(texto(base + ".mensaje")).format(argumentos);
        return new Hallazgo(reglaId, severidad, ubicacion, mensaje, texto(base + ".comoCorregir"), referencia);
    }

    /** Texto de la clave, o {@code null} si no existe. */
    public static String textoOpcional(String clave) {
        return TEXTOS.getProperty(clave);
    }

    public static String texto(String clave) {
        String valor = TEXTOS.getProperty(clave);
        if (valor == null) {
            throw new IllegalStateException("Falta la clave " + clave + " en " + RECURSO);
        }
        return valor;
    }
}
