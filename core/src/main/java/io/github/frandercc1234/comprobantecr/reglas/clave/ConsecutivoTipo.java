package io.github.frandercc1234.comprobantecr.reglas.clave;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.List;

/** Las posiciones 9-10 del consecutivo son el código del tipo que indica el elemento raíz. */
public final class ConsecutivoTipo extends ReglaDeClave {

    public ConsecutivoTipo() {
        super("CONSEC-TIPO", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, nota 3, inciso c) (p. 66)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        return consecutivo(ctx)
                .filter(c -> !c.posiciones(9, 10).equals(ctx.tipo().codigo()))
                .map(c -> hallazgo(ctx, c, c.posiciones(9, 10), ctx.tipo().codigo()))
                .orElse(List.of());
    }
}
