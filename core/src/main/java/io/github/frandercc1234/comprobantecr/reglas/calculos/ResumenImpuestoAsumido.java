package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** Con impuestos asumidos en alguna línea, {@code TotalImpAsumEmisorFabrica} es su suma. */
public final class ResumenImpuestoAsumido extends ReglaDeCalculo {

    public ResumenImpuestoAsumido() {
        super("RESUMEN-IMPUESTO-ASUMIDO", Severidad.ERROR,
                "Anexos y Estructuras 4.4, TotalImpAsumEmisorFabrica (pp. 54-55)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        List<Element> asumidos = ctx.camino("DetalleServicio", "LineaDetalle", "ImpuestoAsumidoEmisorFabrica");
        Optional<BigDecimal> suma = Montos.suma(asumidos);
        boolean alguno = asumidos.stream().anyMatch(a -> Montos.leer(a).filter(v -> v.signum() > 0).isPresent());
        if (!alguno || suma.isEmpty()) {
            return hallazgos;
        }
        for (Element resumen : ctx.camino("ResumenFactura")) {
            compararTotal(ctx, resumen, "TotalImpAsumEmisorFabrica", suma.get(), hallazgos);
        }
        return hallazgos;
    }
}
