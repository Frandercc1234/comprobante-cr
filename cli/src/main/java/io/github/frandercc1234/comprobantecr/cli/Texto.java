package io.github.frandercc1234.comprobantecr.cli;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.io.PrintStream;

/**
 * Salida en texto. Todo lo que viene de fuera (valores del XML, nombres de archivo, sujeto del certificado)
 * pasa por {@link #limpiar} para que no pueda mandar secuencias de control a la terminal.
 */
final class Texto {

    static final String ROJO = "31";
    static final String VERDE = "32";
    static final String AMARILLO = "33";

    private Texto() {}

    /** Cambia los saltos y tabuladores por espacios y muestra como {@code \}{@code uXXXX} lo que no se imprime. */
    static String limpiar(String valor) {
        if (valor == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(valor.length());
        valor.codePoints().forEach(c -> {
            if (c == '\n' || c == '\r' || c == '\t') {
                sb.append(' ');
            } else if (peligroso(c)) {
                escapar(sb, c);
            } else {
                sb.appendCodePoint(c);
            }
        });
        return sb.toString();
    }

    /** Caracteres de control (C0, DEL, C1), de formato (incluidos los bidireccionales) y separadores raros. */
    static boolean peligroso(int c) {
        int tipo = Character.getType(c);
        return tipo == Character.CONTROL || tipo == Character.FORMAT || tipo == Character.LINE_SEPARATOR
                || tipo == Character.PARAGRAPH_SEPARATOR || tipo == Character.SURROGATE;
    }

    static void escapar(StringBuilder sb, int c) {
        for (char unidad : Character.toChars(c)) {
            sb.append(String.format("\\u%04x", (int) unidad));
        }
    }

    static String color(boolean activo, String codigo, String texto) {
        return activo ? "\u001B[" + codigo + "m" + texto + "\u001B[0m" : texto;
    }

    static void hallazgo(PrintStream out, boolean color, Hallazgo h) {
        String severidad = color(color, h.severidad() == Severidad.ERROR ? ROJO : AMARILLO, h.severidad().name());
        StringBuilder linea = new StringBuilder("  ").append(severidad).append(' ').append(limpiar(h.reglaId()));
        Ubicacion u = h.ubicacion();
        if (u != null) {
            if (u.linea() != null) {
                linea.append("  línea ").append(u.linea());
                if (u.columna() != null) {
                    linea.append(", columna ").append(u.columna());
                }
            }
            if (u.xpath() != null) {
                linea.append("  ").append(limpiar(u.xpath()));
            }
        }
        out.println(linea);
        out.println("    " + limpiar(h.mensaje()));
        out.println("    Cómo corregir: " + limpiar(h.comoCorregir()));
        out.println("    Referencia: " + limpiar(h.referencia()));
    }
}
