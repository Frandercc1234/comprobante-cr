package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** {@code MontoTotal} es {@code Cantidad × PrecioUnitario}. */
public final class LineaMontoTotal extends ReglaDeCalculo {

    public LineaMontoTotal() {
        super("LINEA-MONTO-TOTAL", Severidad.ERROR,
                "Anexos y Estructuras 4.4, MontoTotal (p. 35); validaciones generales, punto 3 (p. 17)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : Detalle.lineas(ctx)) {
            Optional<BigDecimal> cantidad = Montos.hijo(ctx, linea, "Cantidad");
            Optional<BigDecimal> precio = Montos.hijo(ctx, linea, "PrecioUnitario");
            if (cantidad.isPresent() && precio.isPresent()) {
                comparar(ctx, linea, "MontoTotal", cantidad.get().multiply(precio.get()), hallazgos);
            }
        }
        return hallazgos;
    }
}
