package io.github.frandercc1234.comprobantecr.reglas.clave;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;

/** El local, la terminal y el número del consecutivo no son solo ceros. */
public final class ConsecutivoFormato extends ReglaDeClave {

    public ConsecutivoFormato() {
        super("CONSEC-FORMATO", Severidad.ADVERTENCIA, Origen.CRITERIO_PROPIO,
                "Criterio propio de comprobante-cr: el Anexo describe cómo se numera (nota 3, incisos a, b y d, "
                        + "p. 66) pero no dice que los valores en cero se rechacen.");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        Campo consecutivo = consecutivo(ctx).orElse(null);
        if (consecutivo == null) {
            return List.of();
        }
        List<String> enCero = new ArrayList<>();
        if (consecutivo.posiciones(1, 3).equals("000")) {
            enCero.add("local (posiciones 1 a 3)");
        }
        if (consecutivo.posiciones(4, 8).equals("00000")) {
            enCero.add("terminal (posiciones 4 a 8)");
        }
        if (consecutivo.posiciones(11, 20).equals("0000000000")) {
            enCero.add("número (posiciones 11 a 20)");
        }
        return enCero.isEmpty()
                ? List.of()
                : hallazgo(ctx, consecutivo, consecutivo.valor(), String.join(", ", enCero));
    }
}
