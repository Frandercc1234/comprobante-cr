package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** Los descuentos de una línea no superan su monto total, y el código 99 trae su detalle. */
public final class LineaDescuento extends ReglaDeCalculo {

    public LineaDescuento() {
        super("LINEA-DESCUENTO", Severidad.ERROR,
                "Anexos y Estructuras 4.4, Descuento, MontoDescuento, CodigoDescuento, CodigoDescuentoOTRO y "
                        + "NaturalezaDescuento (pp. 35-36); nota 20 (p. 81)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : Detalle.lineas(ctx)) {
            Optional<BigDecimal> total = Montos.hijo(ctx, linea, "MontoTotal");
            Optional<BigDecimal> suma = Montos.suma(ctx.camino(linea, "Descuento", "MontoDescuento"));
            List<Element> descuentos = ctx.camino(linea, "Descuento");
            // Sin descuentos no hay nada que comparar, aunque MontoTotal venga negativo.
            if (!descuentos.isEmpty() && total.isPresent() && suma.isPresent()
                    && suma.get().subtract(total.get()).compareTo(ctx.opciones().tolerancia()) > 0) {
                hallazgos.add(hallazgo(ctx, descuentos.get(0), Montos.texto(suma.get()), Montos.texto(total.get())));
            }
            for (Element descuento : descuentos) {
                if (!Detalle.codigo(ctx, descuento, "CodigoDescuento").equals("99")) {
                    continue;
                }
                for (String campo : List.of("CodigoDescuentoOTRO", "NaturalezaDescuento")) {
                    if (ctx.hijo(descuento, campo).isEmpty()) {
                        hallazgos.add(hallazgoVariante("otros", ctx, descuento, campo));
                    }
                }
            }
        }
        return hallazgos;
    }
}
