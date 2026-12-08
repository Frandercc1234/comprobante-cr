package io.github.frandercc1234.comprobantecr.reglas.clave;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.List;

/** La posición 42 de la clave (situación del comprobante) es 1, 2 o 3. */
public final class ClaveSituacion extends ReglaDeClave {

    public ClaveSituacion() {
        super("CLAVE-SITUACION", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, nota 3, inciso g) (pp. 67-68)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        return clave(ctx)
                .filter(c -> sonDigitos(c.posiciones(42, 42)) && !"123".contains(c.posiciones(42, 42)))
                .map(c -> hallazgo(ctx, c, c.posiciones(42, 42), "1, 2 o 3"))
                .orElse(List.of());
    }
}
