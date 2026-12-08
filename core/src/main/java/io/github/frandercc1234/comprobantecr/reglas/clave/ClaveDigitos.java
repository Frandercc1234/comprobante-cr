package io.github.frandercc1234.comprobantecr.reglas.clave;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.List;

/** Fuera de la identificación del emisor (posiciones 10-21), la clave solo lleva dígitos. */
public final class ClaveDigitos extends ReglaDeClave {

    public ClaveDigitos() {
        super("CLAVE-DIGITOS", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, campo Clave (p. 18) y nota 3 (pp. 65-68); "
                        + "bitácora del 22/04/2026, punto 1 (p. 3)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        Campo clave = clave(ctx).orElse(null);
        if (clave == null) {
            return List.of();
        }
        for (int posicion = 1; posicion <= 50; posicion++) {
            String caracter = clave.posiciones(posicion, posicion);
            boolean deIdentificacion = posicion >= 10 && posicion <= 21;
            if (!deIdentificacion && !sonDigitos(caracter)) {
                return hallazgo(ctx, clave, caracter, Integer.toString(posicion));
            }
        }
        return List.of();
    }
}
