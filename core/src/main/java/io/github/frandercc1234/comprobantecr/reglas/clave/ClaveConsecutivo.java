package io.github.frandercc1234.comprobantecr.reglas.clave;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.List;

/** Las posiciones 22-41 de la clave son el NumeroConsecutivo. */
public final class ClaveConsecutivo extends ReglaDeClave {

    public ClaveConsecutivo() {
        super("CLAVE-CONSECUTIVO", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, nota 3, inciso f) (p. 67)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        Campo clave = clave(ctx).filter(c -> sonDigitos(c.posiciones(22, 41))).orElse(null);
        Campo consecutivo = consecutivoSegunXsd(ctx).orElse(null);
        if (clave == null || consecutivo == null || clave.posiciones(22, 41).equals(consecutivo.valor())) {
            return List.of();
        }
        return hallazgo(ctx, clave, clave.posiciones(22, 41), consecutivo.valor());
    }
}
