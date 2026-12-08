package io.github.frandercc1234.comprobantecr.reglas.clave;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.List;
import java.util.regex.Pattern;

/** Las posiciones 10-21 de la clave son la identificación del emisor rellenada a 12 con ceros a la izquierda. */
public final class ClaveEmisor extends ReglaDeClave {

    /** Lo que cabe en la clave. Otro formato (guiones, espacios, más de 12) le toca a IDENT-FORMATO. */
    private static final Pattern IDENTIFICACION = Pattern.compile("[a-zA-Z0-9]{1,12}");

    public ClaveEmisor() {
        super("CLAVE-EMISOR", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, nota 3, inciso e) (p. 67); nota 4.1 (p. 69)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        Campo clave = clave(ctx).orElse(null);
        String numero = ctx.texto("/*/fe:Emisor/fe:Identificacion/fe:Numero")
                .filter(n -> IDENTIFICACION.matcher(n).matches())
                .orElse(null);
        if (clave == null || numero == null) {
            return List.of();
        }
        String esperado = "0".repeat(12 - numero.length()) + numero;
        return clave.posiciones(10, 21).equals(esperado)
                ? List.of()
                : hallazgo(ctx, clave, clave.posiciones(10, 21), esperado);
    }
}
