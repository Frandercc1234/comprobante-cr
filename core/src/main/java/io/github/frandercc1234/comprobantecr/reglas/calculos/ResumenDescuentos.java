package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** {@code TotalDescuentos} es la suma de los descuentos de las líneas (no los de componentes de surtido). */
public final class ResumenDescuentos extends ReglaDeCalculo {

    public ResumenDescuentos() {
        super("RESUMEN-DESCUENTOS", Severidad.ERROR, "Anexos y Estructuras 4.4, TotalDescuentos (p. 53)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        if (Detalle.lineas(ctx).isEmpty()) {
            return hallazgos;
        }
        Optional<BigDecimal> suma =
                Montos.suma(ctx.camino("DetalleServicio", "LineaDetalle", "Descuento", "MontoDescuento"));
        for (Element resumen : ctx.camino("ResumenFactura")) {
            suma.ifPresent(s -> compararTotal(ctx, resumen, "TotalDescuentos", s, hallazgos));
        }
        return hallazgos;
    }
}
