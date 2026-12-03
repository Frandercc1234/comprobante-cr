package io.github.frandercc1234.comprobantecr.resultado;

public record Hallazgo(
        String reglaId,
        Severidad severidad,
        Ubicacion ubicacion,
        String mensaje,
        String comoCorregir,
        String referencia) {}
