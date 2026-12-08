package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.w3c.dom.Element;

/**
 * Reparto entre gravado y exonerado cuando el documento tiene exoneraciones. El Anexo no dice si el
 * porcentaje de exoneración es por línea o por documento: se calcula por línea (ADR 0004), y por eso es
 * una advertencia.
 *
 * <p>La tolerancia se multiplica por la cantidad de líneas exoneradas de la clase, porque quien redondea
 * cada línea acumula una diferencia por cada una.
 */
public final class ResumenExoneracion extends ReglaDeCalculo {

    public ResumenExoneracion() {
        super("RESUMEN-EXONERACION", Severidad.ADVERTENCIA,
                "Anexos y Estructuras 4.4, TotalServGravados, TotalServExonerado, TotalMercanciasGravadas y "
                        + "TotalMercExonerada (pp. 50-52); interpretación del proyecto (ADR 0004)");
    }

    /** Parte gravada y parte exonerada de una clase de líneas. */
    private record Reparto(BigDecimal gravado, BigDecimal exonerado) {
        private static final Reparto CERO = new Reparto(BigDecimal.ZERO, BigDecimal.ZERO);

        Reparto mas(Reparto otro) {
            return new Reparto(gravado.add(otro.gravado), exonerado.add(otro.exonerado));
        }
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Element> lineas = Detalle.lineas(ctx);
        List<Hallazgo> hallazgos = new ArrayList<>();
        if (!Detalle.hayExoneracion(ctx, lineas)) {
            return hallazgos;
        }
        Map<Detalle.Clase, Reparto> repartos = new EnumMap<>(Detalle.Clase.class);
        EnumSet<Detalle.Clase> indeterminadas = EnumSet.noneOf(Detalle.Clase.class);
        Map<Detalle.Clase, Integer> exoneradas = Detalle.exoneradasPorClase(ctx, lineas);
        for (Element linea : lineas) {
            Optional<Detalle.Clase> clase = Detalle.clase(ctx, linea);
            if (clase.isEmpty()) {
                indeterminadas.addAll(EnumSet.allOf(Detalle.Clase.class));
                continue;
            }
            Optional<Reparto> reparto = repartir(ctx, linea);
            if (reparto.isEmpty()) {
                indeterminadas.add(clase.get());
            } else {
                repartos.merge(clase.get(), reparto.get(), Reparto::mas);
            }
        }
        for (Element resumen : ctx.camino("ResumenFactura")) {
            for (Detalle.Clase clase : Detalle.Clase.values()) {
                if (indeterminadas.contains(clase)) {
                    continue;
                }
                Reparto reparto = repartos.getOrDefault(clase, Reparto.CERO);
                boolean servicio = clase == Detalle.Clase.SERVICIO;
                BigDecimal tolerancia = Detalle.escalar(ctx.opciones().tolerancia(), exoneradas.get(clase));
                compararTotal(ctx, resumen, servicio ? "TotalServGravados" : "TotalMercanciasGravadas",
                        reparto.gravado(), tolerancia, hallazgos);
                compararTotal(ctx, resumen, servicio ? "TotalServExonerado" : "TotalMercExonerada",
                        reparto.exonerado(), tolerancia, hallazgos);
            }
        }
        return hallazgos;
    }

    /** Vacío si no se puede saber cuánto de la línea es gravado y cuánto exonerado. */
    private static Optional<Reparto> repartir(ContextoValidacion ctx, Element linea) {
        Optional<Detalle.Categoria> categoria = Detalle.categoria(ctx, linea);
        if (categoria.isEmpty()) {
            return Optional.empty();
        }
        BigDecimal impuesto = BigDecimal.ZERO;
        BigDecimal exonerado = BigDecimal.ZERO;
        for (Element iva : ctx.camino(linea, "Impuesto")) {
            if (!Detalle.esIva(Detalle.codigo(ctx, iva, "Codigo"))) {
                continue;
            }
            Optional<BigDecimal> monto = Montos.hijo(ctx, iva, "Monto");
            Optional<BigDecimal> parte = Optional.of(BigDecimal.ZERO);
            for (Element exoneracion : ctx.camino(iva, "Exoneracion")) {
                parte = Montos.hijo(ctx, exoneracion, "MontoExoneracion");
            }
            if (monto.isEmpty() || parte.isEmpty()) {
                return Optional.empty();
            }
            impuesto = impuesto.add(monto.get());
            exonerado = exonerado.add(parte.get());
        }
        if (categoria.get() != Detalle.Categoria.GRAVADO) {
            return exonerado.signum() == 0 ? Optional.of(Reparto.CERO) : Optional.empty();
        }
        if (Detalle.codigo(ctx, linea, "IVACobradoFabrica").equals("02")) {
            return Optional.of(Reparto.CERO);
        }
        Optional<BigDecimal> total = Montos.hijo(ctx, linea, "MontoTotal");
        if (total.isEmpty()) {
            return Optional.empty();
        }
        if (exonerado.signum() == 0) {
            return Optional.of(new Reparto(total.get(), BigDecimal.ZERO));
        }
        if (impuesto.signum() <= 0 || exonerado.signum() < 0 || exonerado.compareTo(impuesto) > 0) {
            return Optional.empty();
        }
        BigDecimal parteExonerada = total.get().multiply(exonerado)
                .divide(impuesto, Montos.DECIMALES_DIVISION, RoundingMode.HALF_UP);
        return Optional.of(new Reparto(total.get().subtract(parteExonerada), parteExonerada));
    }
}
