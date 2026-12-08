package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** {@code SubTotal} es el monto total menos los descuentos o, con surtido, la suma de sus componentes. */
public final class LineaSubtotal extends ReglaDeCalculo {

    public LineaSubtotal() {
        super("LINEA-SUBTOTAL", Severidad.ERROR, "Anexos y Estructuras 4.4, SubTotal (p. 36)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : Detalle.lineas(ctx)) {
            if (Detalle.conSurtido(ctx, linea)) {
                surtido(ctx, linea, hallazgos);
                continue;
            }
            Optional<BigDecimal> total = Montos.hijo(ctx, linea, "MontoTotal");
            Optional<BigDecimal> descuentos = Montos.suma(ctx.camino(linea, "Descuento", "MontoDescuento"));
            if (total.isPresent() && descuentos.isPresent()) {
                comparar(ctx, linea, "SubTotal", total.get().subtract(descuentos.get()), hallazgos);
            }
        }
        return hallazgos;
    }

    private void surtido(ContextoValidacion ctx, Element linea, List<Hallazgo> hallazgos) {
        List<Element> componentes = ctx.camino(linea, "DetalleSurtido", "LineaDetalleSurtido");
        List<Element> subtotales = ctx.camino(linea, "DetalleSurtido", "LineaDetalleSurtido", "SubTotalSurtido");
        Optional<BigDecimal> suma = Montos.suma(subtotales);
        Optional<BigDecimal> cantidad = Montos.hijo(ctx, linea, "Cantidad");
        if (componentes.isEmpty() || subtotales.size() != componentes.size() || suma.isEmpty() || cantidad.isEmpty()) {
            return;
        }
        BigDecimal esperado = suma.get().multiply(cantidad.get());
        for (Element subtotal : ctx.camino(linea, "SubTotal")) {
            Montos.leer(subtotal)
                    .filter(v -> !Montos.cuadra(v, esperado, ctx.opciones().tolerancia()))
                    .ifPresent(v -> hallazgos.add(hallazgoVariante(
                            "surtido", ctx, subtotal, Montos.texto(v), Montos.texto(esperado))));
        }
    }
}
