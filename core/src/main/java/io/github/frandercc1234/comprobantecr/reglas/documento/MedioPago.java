package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.w3c.dom.Element;

/** Presencia del medio de pago según la condición de venta y campos que exige cada medio. */
public final class MedioPago extends ReglaBase {

    public MedioPago() {
        super("MEDIO-PAGO", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, MedioPago, TipoMedioPago, MedioPagoOtros y TotalMedioPago (pp. 55-56); "
                        + "nota 6 (p. 71)");
    }

    /** Condiciones de venta a crédito, que no exigen medio de pago. */
    private static final Set<String> SIN_MEDIO_OBLIGATORIO = Set.of("02", "08", "10");

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        String condicion = ctx.hijo(ctx.raiz(), "CondicionVenta").map(Element::getTextContent).orElse(null);
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element resumen : ctx.camino("ResumenFactura")) {
            List<Element> medios = ctx.camino(resumen, "MedioPago");
            if (medios.isEmpty() && condicion != null && !SIN_MEDIO_OBLIGATORIO.contains(condicion)) {
                hallazgos.add(hallazgo(ctx, resumen));
            }
            for (Element medio : medios) {
                boolean sinOtros = ctx.hijo(medio, "MedioPagoOtros").isEmpty();
                for (Element tipo : ctx.camino(medio, "TipoMedioPago")) {
                    if (sinOtros && tipo.getTextContent().equals("99")) {
                        hallazgos.add(hallazgoVariante("otros", ctx, medio));
                    }
                }
                if (medios.size() > 1 && ctx.hijo(medio, "TotalMedioPago").isEmpty()) {
                    hallazgos.add(hallazgoVariante("total", ctx, medio));
                }
            }
        }
        return hallazgos;
    }
}
