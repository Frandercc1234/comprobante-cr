package io.github.frandercc1234.comprobantecr.reglas.documento;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Las partes de un {@code xs:dateTime}, que admite más que el formato del Anexo. */
record FechaHora(String fecha, boolean anioDeCuatroCifras, String hora, String fraccion, String zona) {

    /** Lineal: los cuantificadores son posesivos y cada parte termina en un separador distinto. */
    private static final Pattern FORMA = Pattern.compile(
            "(-?+([0-9]{4,}+)-[0-9]{2}-[0-9]{2})T([0-9]{2}:[0-9]{2}:[0-9]{2})"
                    + "(\\.[0-9]++)?+(Z|[+-][0-9]{2}:[0-9]{2})?+");

    /** Vacío si el texto no tiene la forma de una fecha con hora (eso ya lo reporta el XSD). */
    static Optional<FechaHora> leer(String texto) {
        Matcher m = FORMA.matcher(texto.trim());
        if (!m.matches()) {
            return Optional.empty();
        }
        boolean cuatro = m.group(2).length() == 4 && !m.group(1).startsWith("-");
        return Optional.of(new FechaHora(m.group(1), cuatro, m.group(3),
                m.group(4) == null ? "" : m.group(4), m.group(5) == null ? "" : m.group(5)));
    }

    boolean horaVeinticuatro() {
        return hora.startsWith("24");
    }
}
