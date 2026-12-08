package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** {@code MontoTotalLinea} es {@code SubTotal + ImpuestoNeto}. */
public final class LineaTotal extends ReglaDeCalculo {

    public LineaTotal() {
        super("LINEA-TOTAL", Severidad.ERROR, "Anexos y Estructuras 4.4, MontoTotalLinea (p. 47)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : Detalle.lineas(ctx)) {
            Optional<BigDecimal> subtotal = Montos.hijo(ctx, linea, "SubTotal");
            Optional<BigDecimal> neto = Montos.hijo(ctx, linea, "ImpuestoNeto");
            if (subtotal.isPresent() && neto.isPresent()) {
                comparar(ctx, linea, "MontoTotalLinea", subtotal.get().add(neto.get()), hallazgos);
            }
        }
        return hallazgos;
    }
}
