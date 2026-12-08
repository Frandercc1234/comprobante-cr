package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Numeros;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * Los campos que deben ser mayores que cero. Donde el XSD ya prohíbe los negativos solo se reporta el
 * cero; en {@code PlazoCredito} y {@code Cantidad}, también los negativos.
 */
public final class ValorPositivo extends ReglaBase {

    public ValorPositivo() {
        super("VALOR-POSITIVO", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, PlazoCredito (p. 25), Cantidad (p. 27), CantidadSurtido y "
                        + "PrecioUnitarioSurtido (p. 30), PrecioUnitario (p. 35), MontoCargo (p. 49), "
                        + "TotalMedioPago (p. 56)");
    }

    /** Códigos de la nota 20 para regalías y bonificaciones. */
    private static final Set<String> REGALIA_O_BONIFICACION = Set.of("01", "02", "03");

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        revisar(ctx, ctx.camino("PlazoCredito"), true, hallazgos);
        for (Element linea : ctx.camino("DetalleServicio", "LineaDetalle")) {
            revisar(ctx, ctx.camino(linea, "Cantidad"), true, hallazgos);
            if (!tieneRegaliaEnSurtido(ctx, linea)) {
                revisar(ctx, ctx.camino(linea, "PrecioUnitario"), false, hallazgos);
            }
            for (Element componente : ctx.camino(linea, "DetalleSurtido", "LineaDetalleSurtido")) {
                revisar(ctx, ctx.camino(componente, "CantidadSurtido"), false, hallazgos);
                revisar(ctx, ctx.camino(componente, "PrecioUnitarioSurtido"), false, hallazgos);
            }
        }
        revisar(ctx, ctx.camino("OtrosCargos", "MontoCargo"), false, hallazgos);
        revisar(ctx, ctx.camino("ResumenFactura", "MedioPago", "TotalMedioPago"), false, hallazgos);
        return hallazgos;
    }

    /** El Anexo admite precio cero cuando el surtido de la línea incluye regalías o bonificaciones. */
    private static boolean tieneRegaliaEnSurtido(ContextoValidacion ctx, Element linea) {
        return ctx.camino(linea, "DetalleSurtido", "LineaDetalleSurtido", "DescuentoSurtido", "CodigoDescuentoSurtido")
                .stream()
                .anyMatch(c -> REGALIA_O_BONIFICACION.contains(c.getTextContent()));
    }

    private void revisar(ContextoValidacion ctx, List<Element> elementos, boolean tambienNegativos,
                         List<Hallazgo> hallazgos) {
        for (Element elemento : elementos) {
            Numeros.decimal(elemento.getTextContent())
                    .filter(v -> v.signum() == 0 || tambienNegativos && v.signum() < 0)
                    .ifPresent(v -> hallazgos.add(hallazgo(ctx, elemento, elemento.getLocalName(), v.toPlainString())));
        }
    }
}
