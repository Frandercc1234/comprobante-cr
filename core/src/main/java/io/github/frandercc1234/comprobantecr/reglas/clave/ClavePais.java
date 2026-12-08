package io.github.frandercc1234.comprobantecr.reglas.clave;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.List;

/** Las posiciones 1-3 de la clave son el código de país 506. */
public final class ClavePais extends ReglaDeClave {

    public ClavePais() {
        super("CLAVE-PAIS", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, nota 3, inciso a) (p. 67)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        return clave(ctx)
                .filter(c -> sonDigitos(c.posiciones(1, 3)) && !c.posiciones(1, 3).equals("506"))
                .map(c -> hallazgo(ctx, c, c.posiciones(1, 3), "506"))
                .orElse(List.of());
    }
}
