package io.github.frandercc1234.comprobantecr.resultado;

import java.util.List;

public record Resultado(
        boolean valido,
        TipoComprobante tipo,
        String version,
        String conjuntoReglas,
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
