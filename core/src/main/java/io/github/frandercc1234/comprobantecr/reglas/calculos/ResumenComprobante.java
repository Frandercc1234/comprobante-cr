package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** {@code TotalComprobante} cuadra con el resumen y, con varios medios de pago, con su suma. */
public final class ResumenComprobante extends ReglaDeCalculo {

    public ResumenComprobante() {
        super("RESUMEN-COMPROBANTE", Severidad.ERROR, "Anexos y Estructuras 4.4, TotalComprobante (p. 56)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element resumen : ctx.camino("ResumenFactura")) {
            Optional<BigDecimal> neta = Montos.hijo(ctx, resumen, "TotalVentaNeta");
            Optional<BigDecimal> impuesto = Montos.hijoOCero(ctx, resumen, "TotalImpuesto");
            Optional<BigDecimal> cargos = Montos.hijoOCero(ctx, resumen, "TotalOtrosCargos");
            Optional<BigDecimal> devuelto = Montos.hijoOCero(ctx, resumen, "TotalIVADevuelto");
            if (neta.isPresent() && impuesto.isPresent() && cargos.isPresent() && devuelto.isPresent()) {
                comparar(ctx, resumen, "TotalComprobante",
                        neta.get().add(impuesto.get()).add(cargos.get()).subtract(devuelto.get()), hallazgos);
            }
            medios(ctx, resumen, hallazgos);
        }
        return hallazgos;
    }

    private void medios(ContextoValidacion ctx, Element resumen, List<Hallazgo> hallazgos) {
        List<Element> medios = ctx.camino(resumen, "MedioPago");
        List<Element> montos = ctx.camino(resumen, "MedioPago", "TotalMedioPago");
        Optional<BigDecimal> suma = Montos.suma(montos);
        if (medios.size() < 2 || montos.size() < medios.size() || suma.isEmpty()) {
            return;
        }
        for (Element total : ctx.camino(resumen, "TotalComprobante")) {
            Montos.leer(total)
                    .filter(v -> !Montos.cuadra(v, suma.get(), ctx.opciones().tolerancia()))
                    .ifPresent(v -> hallazgos.add(hallazgoVariante(
                            "medios", ctx, total, Montos.texto(v), Montos.texto(suma.get()))));
        }
    }
}
