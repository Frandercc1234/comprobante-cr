package io.github.frandercc1234.comprobantecr.reglas.clave;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Las posiciones 4-9 de la clave son la fecha local escrita en FechaEmision, sin convertirla de zona. */
public final class ClaveFecha extends ReglaDeClave {

    public ClaveFecha() {
        super("CLAVE-FECHA", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, nota 3, incisos b) a d) (p. 67); campo FechaEmision (p. 19)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        Campo clave = clave(ctx).filter(c -> sonDigitos(c.posiciones(4, 9))).orElse(null);
        LocalDate fecha = ctx.texto("/*/fe:FechaEmision").flatMap(ClaveFecha::fechaLocal).orElse(null);
        if (clave == null || fecha == null || clave.posiciones(4, 9).equals(formato("ddMMyy", fecha))) {
            return List.of();
        }
        String enClave = clave.posiciones(4, 5) + "/" + clave.posiciones(6, 7) + "/" + clave.posiciones(8, 9);
        return hallazgo(ctx, clave, enClave, formato("dd/MM/yyyy", fecha));
    }

    /** La fecha tal como está escrita (los primeros diez caracteres), o vacío si no es una fecha con hora. */
    private static Optional<LocalDate> fechaLocal(String fechaEmision) {
        if (fechaEmision.length() < 11 || fechaEmision.charAt(10) != 'T') {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(fechaEmision.substring(0, 10)));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    private static String formato(String patron, LocalDate fecha) {
        return DateTimeFormatter.ofPattern(patron, Locale.ROOT).format(fecha);
    }
}
