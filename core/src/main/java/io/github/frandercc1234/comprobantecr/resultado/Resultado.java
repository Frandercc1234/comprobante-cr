package io.github.frandercc1234.comprobantecr.resultado;

import java.util.List;

/**
 * Resultado de validar un XML.
 *
 * @param sinFirma verdadero si se validó con la opción "sin firma" (un borrador): no se exigió la firma, así
 *                 que un resultado válido no significa que el comprobante esté listo para enviar (ADR 0004)
 */
public record Resultado(
        boolean valido,
        TipoComprobante tipo,
        String version,
        String conjuntoReglas,
        boolean sinFirma,
        List<Hallazgo> hallazgos,
        long duracionMs) {

    public Resultado {
        boolean sinErrores = hallazgos.stream().noneMatch(h -> h.severidad() == Severidad.ERROR);
        if (valido != sinErrores) {
            throw new IllegalArgumentException("valido debe ser verdadero solo si no hay hallazgos ERROR");
        }
        hallazgos = List.copyOf(hallazgos);
    }
}
