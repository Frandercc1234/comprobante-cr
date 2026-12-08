package io.github.frandercc1234.comprobantecr.reglas;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Opciones que cambian cómo se aplican las reglas.
 *
 * @param tolerancia diferencia máxima aceptada en las reglas de cálculo, en la moneda del comprobante.
 *                   Por defecto 0,01. Nunca negativa.
 * @param exigirFirma si es {@code false} (opción "sin firma", ADR 0004), un XML sin firma no es un problema
 *                    (por ejemplo, un borrador): no se reporta {@code FIRMA-PRESENTE} ni el error XSD por
 *                    {@code ds:Signature} faltante. Todo lo demás se reporta igual; si el XML trae una
 *                    firma, {@code FIRMA-INTEGRIDAD} y {@code FIRMA-XADES} la revisan.
 */
public record OpcionesValidacion(BigDecimal tolerancia, boolean exigirFirma) {

    public static final BigDecimal TOLERANCIA_POR_DEFECTO = new BigDecimal("0.01");

    public OpcionesValidacion {
        Objects.requireNonNull(tolerancia, "La tolerancia no puede ser nula");
        if (tolerancia.signum() < 0) {
            throw new IllegalArgumentException("La tolerancia no puede ser negativa");
        }
    }

    public static OpcionesValidacion porDefecto() {
        return new OpcionesValidacion(TOLERANCIA_POR_DEFECTO, true);
    }

    public OpcionesValidacion conTolerancia(BigDecimal nueva) {
        return new OpcionesValidacion(nueva, exigirFirma);
    }

    public OpcionesValidacion conExigirFirma(boolean exigir) {
        return new OpcionesValidacion(tolerancia, exigir);
    }
}
