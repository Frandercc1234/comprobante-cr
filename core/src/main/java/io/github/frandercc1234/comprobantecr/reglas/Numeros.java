package io.github.frandercc1234.comprobantecr.reglas;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lee números del XML sin arriesgar el tiempo de validación: {@code new BigDecimal} sobre un texto muy
 * largo es cuadrático, y las reglas corren aunque el XSD haya fallado.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 */
public final class Numeros {

    /** La forma de {@code xs:decimal}: sin exponente ni separadores. Lineal: los cuantificadores son posesivos. */
    private static final Pattern DECIMAL = Pattern.compile("([+-]?+)([0-9]*+)(?:\\.([0-9]*+))?+");
    /** Dígitos significativos que se aceptan. El XSD no pasa de 18. */
    private static final int MAXIMO_DIGITOS = 40;

    private Numeros() {}

    /**
     * El número que representa el texto (con los espacios en los extremos que admite el XSD), o vacío si no
     * es un {@code xs:decimal} o tiene más de {@value #MAXIMO_DIGITOS} dígitos significativos. Los ceros a
     * la izquierda y los ceros finales de los decimales no cuentan para ese tope.
     */
    public static Optional<BigDecimal> decimal(String texto) {
        Matcher m = DECIMAL.matcher(texto.trim());
        if (!m.matches()) {
            return Optional.empty();
        }
        String entero = m.group(2);
        String fraccion = m.group(3) == null ? "" : m.group(3);
        if (entero.isEmpty() && fraccion.isEmpty()) {
            return Optional.empty();
        }
        int desde = 0;
        while (desde < entero.length() && entero.charAt(desde) == '0') {
            desde++;
        }
        int hasta = fraccion.length();
        while (hasta > 0 && fraccion.charAt(hasta - 1) == '0') {
            hasta--;
        }
        if (entero.length() - desde + hasta > MAXIMO_DIGITOS) {
            return Optional.empty();
        }
        String signo = m.group(1).equals("-") ? "-" : "";
        String decimales = hasta == 0 ? "" : "." + fraccion.substring(0, hasta);
        return Optional.of(new BigDecimal(signo + "0" + entero.substring(desde) + decimales));
    }
}
