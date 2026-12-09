package io.github.frandercc1234.comprobantecr.cli;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/** JSON de la CLI, con los mismos campos que {@link Resultado}. Siempre en UTF-8. */
final class Json {

    private Json() {}

    /** Un {@link Resultado}. Con {@code archivo} no nulo (varios archivos) se antepone el campo del mismo nombre. */
    static String resultado(Resultado r, String archivo) {
        String hallazgos = r.hallazgos().isEmpty() ? "[]" : r.hallazgos().stream()
                .map(Json::hallazgo)
                .collect(Collectors.joining(",\n    ", "[\n    ", "\n  ]"));
        return "{\n"
                + (archivo == null ? "" : "  \"archivo\": " + cadena(archivo) + ",\n")
                + "  \"valido\": " + r.valido() + ",\n"
                + "  \"tipo\": " + cadena(r.tipo() == null ? null : r.tipo().name()) + ",\n"
                + "  \"version\": " + cadena(r.version()) + ",\n"
                + "  \"conjuntoReglas\": " + cadena(r.conjuntoReglas()) + ",\n"
                + "  \"sinFirma\": " + r.sinFirma() + ",\n"
                + "  \"hallazgos\": " + hallazgos + ",\n"
                + "  \"duracionMs\": " + r.duracionMs() + "\n"
                + "}";
    }

    /** Objeto de error: de un archivo que no se pudo validar o, sin {@code archivo}, de toda la corrida. */
    static String error(String archivo, String mensaje) {
        return "{\n"
                + (archivo == null ? "" : "  \"archivo\": " + cadena(archivo) + ",\n")
                + "  \"error\": " + cadena(mensaje) + "\n}";
    }

    private static String hallazgo(Hallazgo h) {
        Ubicacion u = h.ubicacion();
        String ubicacion = u == null ? "null" : "{\"xpath\": " + cadena(u.xpath())
                + ", \"linea\": " + u.linea() + ", \"columna\": " + u.columna() + "}";
        return "{\"reglaId\": " + cadena(h.reglaId())
                + ", \"severidad\": " + cadena(h.severidad().name())
                + ", \"ubicacion\": " + ubicacion
                + ", \"mensaje\": " + cadena(h.mensaje())
                + ", \"comoCorregir\": " + cadena(h.comoCorregir())
                + ", \"referencia\": " + cadena(h.referencia()) + "}";
    }

    /** Cadena JSON entre comillas, o {@code null}. */
    private static String cadena(String valor) {
        if (valor == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (c == '"' || c == '\\') {
                sb.append('\\').append(c);
            } else if (c < 0x20) {
                Texto.escapar(sb, c);
            } else {
                sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    /**
     * Escribe el JSON en UTF-8. Antes escapa lo que {@code cadena} deja pasar y una terminal interpreta (DEL,
     * C1, controles bidireccionales): solo pueden estar dentro de cadenas, así que el valor no cambia.
     */
    static void escribir(PrintStream out, String json) {
        StringBuilder sb = new StringBuilder(json.length());
        json.codePoints().forEach(c -> {
            if (c >= 0x7F && Texto.peligroso(c)) {
                Texto.escapar(sb, c);
            } else {
                sb.appendCodePoint(c);
            }
        });
        if (sb.isEmpty() || sb.charAt(sb.length() - 1) != '\n') {
            sb.append('\n');
        }
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        out.write(bytes, 0, bytes.length);
        out.flush();
    }
}
