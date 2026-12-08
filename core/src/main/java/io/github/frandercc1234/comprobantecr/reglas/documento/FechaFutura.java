package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.w3c.dom.Element;

/**
 * FechaEmision no es posterior al reloj de quien valida más cinco minutos. Se comparan instantes, con el
 * desfase que declara la fecha. Sin zona horaria o con una forma que reporta {@code FECHA-FORMATO}, se omite.
 */
public final class FechaFutura extends ReglaBase {

    private static final Duration MARGEN = Duration.ofMinutes(5);

    /** {@link Clock} es inmutable: la regla sigue sin estado mutable. */
    private final Clock reloj;

    public FechaFutura() {
        this(Clock.systemUTC());
    }

    public FechaFutura(Clock reloj) {
        super("FECHA-FUTURA", Severidad.ADVERTENCIA, Origen.CRITERIO_PROPIO,
                "Criterio propio de comprobante-cr: el Anexo no admite fechas posteriores a la generación "
                        + "(campo FechaEmision, p. 19) pero no da margen; los 5 minutos son del proyecto.");
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        Instant limite = reloj.instant().plus(MARGEN);
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element elemento : ctx.camino("FechaEmision")) {
            FechaHora fecha = FechaHora.leer(elemento.getTextContent()).orElse(null);
            if (fecha != null && instante(fecha).filter(i -> i.isAfter(limite)).isPresent()) {
                // Sin los decimales el texto tiene un largo acotado.
                hallazgos.add(hallazgo(ctx, elemento, fecha.fecha() + "T" + fecha.hora() + fecha.zona()));
            }
        }
        return hallazgos;
    }

    private static Optional<Instant> instante(FechaHora f) {
        if (!f.anioDeCuatroCifras() || f.horaVeinticuatro() || f.zona().isEmpty()) {
            return Optional.empty();
        }
        // java.time admite hasta nueve decimales; xs:dateTime no tiene tope.
        String fraccion = f.fraccion().length() > 10 ? f.fraccion().substring(0, 10) : f.fraccion();
        try {
            return Optional.of(OffsetDateTime.parse(f.fecha() + "T" + f.hora() + fraccion + f.zona()).toInstant());
        } catch (DateTimeException e) {
            return Optional.empty();
        }
    }
}
