package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** {@code TotalImpuesto} es la suma del impuesto neto de las líneas. */
public final class ResumenImpuesto extends ReglaDeCalculo {

    public ResumenImpuesto() {
        super("RESUMEN-IMPUESTO", Severidad.ERROR, "Anexos y Estructuras 4.4, TotalImpuesto (p. 54)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        List<Element> lineas = Detalle.lineas(ctx);
        List<Element> netos = ctx.camino("DetalleServicio", "LineaDetalle", "ImpuestoNeto");
        Optional<BigDecimal> suma = Montos.suma(netos);
        if (lineas.isEmpty() || netos.size() < lineas.size() || suma.isEmpty()) {
            return hallazgos;
        }
        for (Element resumen : ctx.camino("ResumenFactura")) {
            compararTotal(ctx, resumen, "TotalImpuesto", suma.get(), hallazgos);
        }
        return hallazgos;
    }
}
