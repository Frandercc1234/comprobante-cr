package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Numeros;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/**
 * Lectura y comparación de montos de las reglas de cálculo.
 *
 * <p>Los montos del Anexo llevan hasta 5 decimales y se redondean con mitad hacia arriba (p. 14). La
 * bitácora 4.2 (p. 12) admite márgenes para sistemas que trabajan con 2 decimales, sin dar una cifra:
 * la tolerancia (0,01 por defecto, configurable) es una decisión del proyecto (ADR 0004).
 */
final class Montos {

    /** Decimales de un monto (p. 14). */
    static final int DECIMALES = 5;
    /** Decimales de trabajo en las divisiones, para que una sin representación exacta no lance. */
    static final int DECIMALES_DIVISION = 20;

    private Montos() {}

    /** Si {@code |declarado − esperado| <= tolerancia}, con el esperado exacto o redondeado a 5 decimales. */
    static boolean cuadra(BigDecimal declarado, BigDecimal esperado, BigDecimal tolerancia) {
        return declarado.subtract(esperado).abs().compareTo(tolerancia) <= 0
                || declarado.subtract(redondear(esperado)).abs().compareTo(tolerancia) <= 0;
    }

    private static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(DECIMALES, RoundingMode.HALF_UP);
    }

    /** El número del elemento, o vacío si no es un número válido. */
    static Optional<BigDecimal> leer(Element elemento) {
        return Numeros.decimal(elemento.getTextContent());
    }

    /** El número del primer hijo con ese nombre, o vacío si falta o no es un número válido. */
    static Optional<BigDecimal> hijo(ContextoValidacion ctx, Element padre, String nombre) {
        return ctx.hijo(padre, nombre).flatMap(Montos::leer);
    }

    /** Como {@link #hijo}, pero un hijo ausente vale cero. Vacío solo si está y no es un número válido. */
    static Optional<BigDecimal> hijoOCero(ContextoValidacion ctx, Element padre, String nombre) {
        Optional<Element> elemento = ctx.hijo(padre, nombre);
        return elemento.isEmpty() ? Optional.of(BigDecimal.ZERO) : leer(elemento.get());
    }

    /** Suma de los elementos (cero si no hay ninguno), o vacío si alguno no es un número válido. */
    static Optional<BigDecimal> suma(List<Element> elementos) {
        BigDecimal total = BigDecimal.ZERO;
        for (Element elemento : elementos) {
            Optional<BigDecimal> valor = leer(elemento);
            if (valor.isEmpty()) {
                return Optional.empty();
            }
            total = total.add(valor.get());
        }
        return Optional.of(total);
    }

    /** {@code base × tarifa / 100}: las tarifas vienen como porcentaje (13, no 0,13). */
    static BigDecimal porcentaje(BigDecimal base, BigDecimal tarifa) {
        return base.multiply(tarifa).movePointLeft(2);
    }

    /** El monto para un mensaje: hasta 5 decimales, sin ceros de relleno ni notación científica. */
    static String texto(BigDecimal valor) {
        BigDecimal limpio = redondear(valor).stripTrailingZeros();
        return limpio.signum() == 0 ? "0" : limpio.toPlainString();
    }
}
