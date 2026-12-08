package io.github.frandercc1234.comprobantecr.reglas.clave;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * Base de las reglas de clave y consecutivo: datos fijos de cada regla y lectura de los dos campos.
 *
 * <p>Las posiciones de la nota 3 del Anexo se cuentan desde 1. Clave (50): país 1-3, fecha 4-9 (ddmmaa),
 * identificación del emisor 10-21, consecutivo 22-41, situación 42, código de seguridad 43-50.
 * Consecutivo (20): local 1-3, terminal 4-8, tipo 9-10, número 11-20.
 *
 * <p>Si un campo falta o no tiene la forma que exige el XSD, la regla se omite: el XSD ya lo reporta.
 * Si una posición de la clave que debe ser numérica no lo es, solo lo reporta {@code CLAVE-DIGITOS}.
 */
abstract class ReglaDeClave extends ReglaBase {

    private static final Pattern CLAVE = Pattern.compile("[a-zA-Z0-9]{50}");
    private static final Pattern CONSECUTIVO = Pattern.compile("[0-9]{20}");
    /** Como el XSD: su {@code \d} acepta dígitos Unicode, no solo del 0 al 9. */
    private static final Pattern CONSECUTIVO_SEGUN_XSD = Pattern.compile("\\p{Nd}{20}");

    ReglaDeClave(String id, Severidad severidad, Origen origen, String referencia) {
        super(id, severidad, origen, referencia);
    }

    /** Un campo ya comprobado: su elemento (para la ubicación) y su valor. */
    record Campo(Element elemento, String valor) {

        /** Posiciones {@code desde} a {@code hasta}, contadas desde 1 e incluidas ambas. */
        String posiciones(int desde, int hasta) {
            return valor.substring(desde - 1, hasta);
        }
    }

    static Optional<Campo> clave(ContextoValidacion ctx) {
        return campo(ctx, "/*/fe:Clave", CLAVE);
    }

    static Optional<Campo> consecutivo(ContextoValidacion ctx) {
        return campo(ctx, "/*/fe:NumeroConsecutivo", CONSECUTIVO);
    }

    /** El consecutivo que el XSD deja pasar, aunque traiga dígitos que no son del 0 al 9. */
    static Optional<Campo> consecutivoSegunXsd(ContextoValidacion ctx) {
        return campo(ctx, "/*/fe:NumeroConsecutivo", CONSECUTIVO_SEGUN_XSD);
    }

    static boolean sonDigitos(String valor) {
        return valor.chars().allMatch(c -> c >= '0' && c <= '9');
    }

    final List<Hallazgo> hallazgo(ContextoValidacion ctx, Campo campo, Object... argumentos) {
        return List.of(hallazgo(ctx, campo.elemento(), argumentos));
    }

    private static Optional<Campo> campo(ContextoValidacion ctx, String ruta, Pattern forma) {
        return ctx.elemento(ruta)
                .map(e -> new Campo(e, e.getTextContent().trim()))
                .filter(c -> forma.matcher(c.valor()).matches());
    }
}
