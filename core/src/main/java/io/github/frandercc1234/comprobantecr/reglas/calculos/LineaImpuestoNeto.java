package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** {@code ImpuestoNeto} es la suma de los impuestos menos lo exonerado y lo asumido. */
public final class LineaImpuestoNeto extends ReglaDeCalculo {

    public LineaImpuestoNeto() {
        super("LINEA-IMPUESTO-NETO", Severidad.ERROR,
                "Anexos y Estructuras 4.4, ImpuestoAsumidoEmisorFabrica (p. 46), ImpuestoNeto (p. 47)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : Detalle.lineas(ctx)) {
            List<Element> impuestos = ctx.camino(linea, "Impuesto");
            List<Element> montos = ctx.camino(linea, "Impuesto", "Monto");
            List<Element> exoneraciones = ctx.camino(linea, "Impuesto", "Exoneracion");
            List<Element> exonerados = ctx.camino(linea, "Impuesto", "Exoneracion", "MontoExoneracion");
            if (impuestos.isEmpty() || montos.size() < impuestos.size() || exonerados.size() < exoneraciones.size()) {
                continue;
            }
            Optional<BigDecimal> monto = Montos.suma(montos);
            Optional<BigDecimal> exonerado = Montos.suma(exonerados);
            Optional<BigDecimal> asumido = Montos.hijoOCero(ctx, linea, "ImpuestoAsumidoEmisorFabrica");
            if (monto.isPresent() && exonerado.isPresent() && asumido.isPresent()) {
                comparar(ctx, linea, "ImpuestoNeto",
                        monto.get().subtract(exonerado.get()).subtract(asumido.get()), hallazgos);
            }
        }
        return hallazgos;
    }
}
