package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * La base imponible del IVA es el subtotal más los impuestos que la integran. No se compara cuando el
 * Anexo permite editarla (IVA cobrado en fábrica 01 o impuesto 07) ni en líneas con surtido.
 *
 * <p>En líneas exentas o no sujetas también se acepta cero: el Anexo pide la base cuando hay gravamen
 * (p. 37), pero el XSD exige el elemento siempre (criterio propio).
 */
public final class LineaBaseImponible extends ReglaDeCalculo {

    /** Selectivo de consumo, bebidas alcohólicas, bebidas envasadas y jabones, y cemento. */
    private static final Set<String> SUMAN_A_LA_BASE = Set.of("02", "04", "05", "12");
    /** Códigos de tarifa de no sujeto (01 y 11) y exento (10). */
    private static final Set<String> SIN_GRAVAMEN = Set.of("01", "10", "11");

    public LineaBaseImponible() {
        super("LINEA-BASE-IMPONIBLE", Severidad.ERROR, "Anexos y Estructuras 4.4, BaseImponible (p. 37)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : Detalle.lineas(ctx)) {
            if (Detalle.codigo(ctx, linea, "IVACobradoFabrica").equals("01")) {
                for (Element base : ctx.camino(linea, "BaseImponible")) {
                    Montos.leer(base).filter(v -> v.signum() == 0)
                            .ifPresent(v -> hallazgos.add(hallazgoVariante("fabrica", ctx, base)));
                }
            } else if (!Detalle.conSurtido(ctx, linea)) {
                formula(ctx, linea, hallazgos);
            }
        }
        return hallazgos;
    }

    private void formula(ContextoValidacion ctx, Element linea, List<Hallazgo> hallazgos) {
        boolean conIva = false;
        boolean gravada = false;
        List<Element> montos = new ArrayList<>();
        for (Element impuesto : ctx.camino(linea, "Impuesto")) {
            String codigo = Detalle.codigo(ctx, impuesto, "Codigo");
            if (codigo.equals(Detalle.IVA_CALCULO_ESPECIAL)) {
                return;
            }
            if (codigo.equals(Detalle.IVA)) {
                conIva = true;
                gravada |= !SIN_GRAVAMEN.contains(Detalle.codigo(ctx, impuesto, "CodigoTarifaIVA"));
            }
            if (SUMAN_A_LA_BASE.contains(codigo)) {
                Optional<Element> monto = ctx.hijo(impuesto, "Monto");
                if (monto.isEmpty()) {
                    return;
                }
                montos.add(monto.get());
            }
        }
        Optional<BigDecimal> subtotal = Montos.hijo(ctx, linea, "SubTotal");
        Optional<BigDecimal> otros = Montos.suma(montos);
        if (!conIva || subtotal.isEmpty() || otros.isEmpty()) {
            return;
        }
        BigDecimal esperado = subtotal.get().add(otros.get());
        // En regalías y bonificaciones el IVA se calcula sobre MontoTotal: esa base también se acepta.
        Optional<BigDecimal> alterno = Detalle.admiteMontoTotalComoBase(ctx, linea)
                ? Montos.hijo(ctx, linea, "MontoTotal").map(t -> t.add(otros.get()))
                : Optional.empty();
        for (Element base : ctx.camino(linea, "BaseImponible")) {
            Optional<BigDecimal> valor = Montos.leer(base);
            BigDecimal tolerancia = ctx.opciones().tolerancia();
            if (valor.isPresent() && !gravada && Montos.cuadra(valor.get(), BigDecimal.ZERO, tolerancia)) {
                continue;
            }
            if (valor.isPresent() && !Montos.cuadra(valor.get(), esperado, tolerancia)
                    && alterno.filter(a -> Montos.cuadra(valor.get(), a, tolerancia)).isEmpty()) {
                hallazgos.add(hallazgo(ctx, base, "BaseImponible", Montos.texto(valor.get()), Montos.texto(esperado)));
            }
        }
    }
}
