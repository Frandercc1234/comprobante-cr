package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/**
 * El monto exonerado es la tarifa exonerada sobre la base y nunca supera el impuesto. La fórmula solo se
 * compara en el IVA (códigos 01 y 07) de líneas sin surtido; el tope, en cualquier impuesto.
 */
public final class LineaExoneracion extends ReglaDeCalculo {

    public LineaExoneracion() {
        super("LINEA-EXONERACION", Severidad.ADVERTENCIA,
                "Anexos y Estructuras 4.4, Exoneracion, TarifaExonerada y MontoExoneracion (pp. 44-46)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : Detalle.lineas(ctx)) {
            boolean surtido = Detalle.conSurtido(ctx, linea);
            Optional<BigDecimal> base = ctx.hijo(linea, "BaseImponible").isPresent()
                    ? Montos.hijo(ctx, linea, "BaseImponible")
                    : Montos.hijo(ctx, linea, "SubTotal");
            // En regalías y bonificaciones el IVA sale de MontoTotal: también se acepta como base.
            Optional<BigDecimal> alterna = Detalle.admiteMontoTotalComoBase(ctx, linea)
                    ? Montos.hijo(ctx, linea, "MontoTotal")
                    : Optional.empty();
            for (Element impuesto : ctx.camino(linea, "Impuesto")) {
                String codigo = Detalle.codigo(ctx, impuesto, "Codigo");
                boolean formula = !surtido
                        && (codigo.equals(Detalle.IVA) || codigo.equals(Detalle.IVA_CALCULO_ESPECIAL));
                Optional<BigDecimal> monto = Montos.hijo(ctx, impuesto, "Monto");
                for (Element exoneracion : ctx.camino(impuesto, "Exoneracion")) {
                    revisar(ctx, exoneracion, monto, formula ? base : Optional.empty(), alterna, hallazgos);
                }
            }
        }
        return hallazgos;
    }

    private void revisar(ContextoValidacion ctx, Element exoneracion, Optional<BigDecimal> monto,
                         Optional<BigDecimal> base, Optional<BigDecimal> alterna, List<Hallazgo> hallazgos) {
        Optional<Element> campo = ctx.hijo(exoneracion, "MontoExoneracion");
        Optional<BigDecimal> exonerado = campo.flatMap(Montos::leer);
        if (exonerado.isEmpty()) {
            return;
        }
        BigDecimal valor = exonerado.get();
        BigDecimal tolerancia = ctx.opciones().tolerancia();
        if (monto.isPresent() && valor.subtract(monto.get()).compareTo(tolerancia) > 0) {
            hallazgos.add(hallazgoVariante("excede", ctx, campo.get(),
                    Montos.texto(valor), Montos.texto(monto.get())));
            return;
        }
        Optional<BigDecimal> tarifa = Montos.hijo(ctx, exoneracion, "TarifaExonerada");
        if (base.isEmpty() || tarifa.isEmpty()) {
            return;
        }
        BigDecimal esperado = Montos.porcentaje(base.get(), tarifa.get());
        boolean cuadraAlterna = alterna
                .filter(a -> Montos.cuadra(valor, Montos.porcentaje(a, tarifa.get()), tolerancia))
                .isPresent();
        if (!Montos.cuadra(valor, esperado, tolerancia) && !cuadraAlterna) {
            hallazgos.add(hallazgo(ctx, campo.get(), "MontoExoneracion", Montos.texto(valor), Montos.texto(esperado)));
        }
    }
}
