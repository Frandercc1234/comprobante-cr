package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** {@code TotalVentaNeta} es {@code TotalVenta − TotalDescuentos}. */
public final class ResumenVentaNeta extends ReglaDeCalculo {

    public ResumenVentaNeta() {
        super("RESUMEN-VENTA-NETA", Severidad.ERROR, "Anexos y Estructuras 4.4, TotalVentaNeta (p. 53)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element resumen : ctx.camino("ResumenFactura")) {
            Optional<BigDecimal> venta = Montos.hijo(ctx, resumen, "TotalVenta");
            Optional<BigDecimal> descuentos = Montos.hijoOCero(ctx, resumen, "TotalDescuentos");
            if (venta.isPresent() && descuentos.isPresent()) {
                comparar(ctx, resumen, "TotalVentaNeta", venta.get().subtract(descuentos.get()), hallazgos);
            }
        }
        return hallazgos;
    }
}
