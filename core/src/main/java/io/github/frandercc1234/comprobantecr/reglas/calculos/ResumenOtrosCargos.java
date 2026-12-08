package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** Con otros cargos, {@code TotalOtrosCargos} es la suma de sus montos. */
public final class ResumenOtrosCargos extends ReglaDeCalculo {

    public ResumenOtrosCargos() {
        super("RESUMEN-OTROS-CARGOS", Severidad.ERROR, "Anexos y Estructuras 4.4, TotalOtrosCargos (p. 55)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        List<Element> cargos = ctx.camino("OtrosCargos");
        List<Element> montos = ctx.camino("OtrosCargos", "MontoCargo");
        Optional<BigDecimal> suma = Montos.suma(montos);
        if (cargos.isEmpty() || montos.size() < cargos.size() || suma.isEmpty()) {
            return hallazgos;
        }
        for (Element resumen : ctx.camino("ResumenFactura")) {
            compararTotal(ctx, resumen, "TotalOtrosCargos", suma.get(), hallazgos);
        }
        return hallazgos;
    }
}
