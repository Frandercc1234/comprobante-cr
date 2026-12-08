package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.w3c.dom.Element;

/**
 * Totales por servicio y mercancía (gravado, exento, no sujeto), sus sumas y {@code TotalVenta}.
 *
 * <p>Una línea que no se puede clasificar puede estar o no en cada total al que podría pertenecer: el
 * total se acepta entre lo que suman las líneas conocidas y eso más las dudosas. Solo si no se puede
 * leer el {@code MontoTotal} de una línea se dejan de comparar los totales de su clase.
 *
 * <p>Con exoneraciones el reparto entre gravado y exonerado lo revisa {@code RESUMEN-EXONERACION}; aquí
 * se sigue exigiendo que los dos juntos sumen las líneas gravadas.
 */
public final class ResumenTotalesVenta extends ReglaDeCalculo {

    public ResumenTotalesVenta() {
        super("RESUMEN-TOTALES-VENTA", Severidad.ERROR,
                "Anexos y Estructuras 4.4, Resumen del comprobante (pp. 50-53)");
    }

    /** Los totales de una clase de línea y las sumas por categoría de las líneas. */
    private record Nombres(String gravado, String exento, String exonerado, String noSujeto) {}

    private static final Map<Detalle.Clase, Nombres> NOMBRES = new EnumMap<>(Map.of(
            Detalle.Clase.SERVICIO, new Nombres("TotalServGravados", "TotalServExentos", "TotalServExonerado",
                    "TotalServNoSujeto"),
            Detalle.Clase.MERCANCIA, new Nombres("TotalMercanciasGravadas", "TotalMercanciasExentas",
                    "TotalMercExonerada", "TotalMercNoSujeta")));

    /** Cada total general con los dos que suma. */
    private static final List<List<String>> GENERALES = List.of(
            List.of("TotalGravado", "TotalServGravados", "TotalMercanciasGravadas"),
            List.of("TotalExento", "TotalServExentos", "TotalMercanciasExentas"),
            List.of("TotalExonerado", "TotalServExonerado", "TotalMercExonerada"),
            List.of("TotalNoSujeto", "TotalServNoSujeto", "TotalMercNoSujeta"));

    /** Un monto que se sabe que está entre {@code minimo} y {@code maximo}. */
    private static final class Rango {
        BigDecimal minimo = BigDecimal.ZERO;
        BigDecimal maximo = BigDecimal.ZERO;

        void seguro(BigDecimal monto) {
            minimo = minimo.add(monto);
            maximo = maximo.add(monto);
        }

        void dudoso(BigDecimal monto) {
            minimo = minimo.add(monto.min(BigDecimal.ZERO));
            maximo = maximo.add(monto.max(BigDecimal.ZERO));
        }

        boolean admite(BigDecimal valor, BigDecimal tolerancia) {
            return valor.compareTo(minimo) >= 0 && valor.compareTo(maximo) <= 0
                    || Montos.cuadra(valor, minimo, tolerancia) || Montos.cuadra(valor, maximo, tolerancia);
        }

        boolean exacto() {
            return minimo.compareTo(maximo) == 0;
        }
    }

    /** Lo que las líneas de una clase aportan a cada categoría. */
    private static final class Suma {
        final Map<Detalle.Categoria, Rango> categorias = new EnumMap<>(Detalle.Categoria.class);
        /** Lo que deben sumar gravado y exonerado juntos. */
        final Rango gravadoYExonerado = new Rango();
        boolean ilegible;

        Suma() {
            for (Detalle.Categoria categoria : Detalle.Categoria.values()) {
                categorias.put(categoria, new Rango());
            }
        }
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Element> lineas = Detalle.lineas(ctx);
        boolean exoneracion = Detalle.hayExoneracion(ctx, lineas);
        Map<Detalle.Clase, Suma> sumas = new EnumMap<>(Detalle.Clase.class);
        for (Detalle.Clase clase : Detalle.Clase.values()) {
            sumas.put(clase, new Suma());
        }
        for (Element linea : lineas) {
            sumar(ctx, linea, sumas);
        }
        Map<Detalle.Clase, Integer> exoneradas = Detalle.exoneradasPorClase(ctx, lineas);

        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element resumen : ctx.camino("ResumenFactura")) {
            if (!lineas.isEmpty()) {
                NOMBRES.forEach((clase, nombres) -> {
                    if (!exoneracion) {
                        compararTotal(ctx, resumen, nombres.exonerado(), BigDecimal.ZERO, hallazgos);
                    }
                    Suma suma = sumas.get(clase);
                    if (suma.ilegible) {
                        return;
                    }
                    if (exoneracion) {
                        juntos(ctx, resumen, nombres, suma.gravadoYExonerado,
                                Detalle.escalar(ctx.opciones().tolerancia(), exoneradas.get(clase)), hallazgos);
                    } else {
                        acotar(ctx, resumen, nombres.gravado(),
                                suma.categorias.get(Detalle.Categoria.GRAVADO), hallazgos);
                    }
                    acotar(ctx, resumen, nombres.exento(),
                            suma.categorias.get(Detalle.Categoria.EXENTO), hallazgos);
                    acotar(ctx, resumen, nombres.noSujeto(),
                            suma.categorias.get(Detalle.Categoria.NO_SUJETO), hallazgos);
                });
            }
            generales(ctx, resumen, hallazgos);
        }
        return hallazgos;
    }

    private static void sumar(ContextoValidacion ctx, Element linea, Map<Detalle.Clase, Suma> sumas) {
        Optional<Detalle.Clase> clase = Detalle.clase(ctx, linea);
        Optional<BigDecimal> total = Montos.hijo(ctx, linea, "MontoTotal");
        if (total.isEmpty()) {
            sumas.forEach((c, suma) -> suma.ilegible |= clase.isEmpty() || clase.get() == c);
            return;
        }
        BigDecimal monto = total.get();
        Optional<Detalle.Categoria> categoria = Detalle.categoria(ctx, linea);
        // Con IVA cobrado en fábrica 02 la línea no entra en los gravados.
        boolean fabrica = Detalle.codigo(ctx, linea, "IVACobradoFabrica").equals("02");
        if (clase.isEmpty() || categoria.isEmpty()) {
            sumas.forEach((c, suma) -> {
                if (clase.isEmpty() || clase.get() == c) {
                    suma.categorias.values().forEach(rango -> rango.dudoso(monto));
                    suma.gravadoYExonerado.dudoso(monto);
                }
            });
            return;
        }
        Suma suma = sumas.get(clase.get());
        if (categoria.get() != Detalle.Categoria.GRAVADO) {
            suma.categorias.get(categoria.get()).seguro(monto);
            // Una exoneración sobre una línea sin gravamen: no se sabe si además la cuentan como exonerada.
            if (Detalle.exonerada(ctx, linea)) {
                suma.gravadoYExonerado.dudoso(monto);
            }
        } else if (!fabrica) {
            suma.categorias.get(Detalle.Categoria.GRAVADO).seguro(monto);
            suma.gravadoYExonerado.seguro(monto);
        }
    }

    /** Un total ausente vale cero. */
    private void acotar(ContextoValidacion ctx, Element resumen, String nombre, Rango rango,
                        List<Hallazgo> hallazgos) {
        if (rango.exacto()) {
            compararTotal(ctx, resumen, nombre, rango.minimo, hallazgos);
            return;
        }
        BigDecimal tolerancia = ctx.opciones().tolerancia();
        for (Element elemento : ctx.camino(resumen, nombre)) {
            Montos.leer(elemento)
                    .filter(v -> !rango.admite(v, tolerancia))
                    .ifPresent(v -> hallazgos.add(hallazgoVariante("rango", ctx, elemento, nombre,
                            Montos.texto(v), Montos.texto(rango.minimo), Montos.texto(rango.maximo))));
        }
        if (ctx.hijo(resumen, nombre).isEmpty() && !rango.admite(BigDecimal.ZERO, tolerancia)) {
            hallazgos.add(hallazgoVariante("ausenteRango", ctx, resumen, nombre,
                    Montos.texto(rango.minimo), Montos.texto(rango.maximo)));
        }
    }

    /** Gravado más exonerado de una clase. Un total ausente vale cero; uno ilegible no se compara. */
    private void juntos(ContextoValidacion ctx, Element resumen, Nombres nombres, Rango rango,
                        BigDecimal tolerancia, List<Hallazgo> hallazgos) {
        Optional<BigDecimal> gravado = Montos.hijoOCero(ctx, resumen, nombres.gravado());
        Optional<BigDecimal> exonerado = Montos.hijoOCero(ctx, resumen, nombres.exonerado());
        if (gravado.isEmpty() || exonerado.isEmpty()) {
            return;
        }
        BigDecimal juntos = gravado.get().add(exonerado.get());
        if (!rango.admite(juntos, tolerancia)) {
            Element donde = ctx.hijo(resumen, nombres.gravado()).orElse(resumen);
            hallazgos.add(hallazgoVariante("reparto", ctx, donde, nombres.gravado(), nombres.exonerado(),
                    Montos.texto(juntos), rango.exacto() ? Montos.texto(rango.minimo)
                            : "entre " + Montos.texto(rango.minimo) + " y " + Montos.texto(rango.maximo)));
        }
    }

    private void generales(ContextoValidacion ctx, Element resumen, List<Hallazgo> hallazgos) {
        BigDecimal venta = BigDecimal.ZERO;
        boolean ventaCalculable = true;
        for (List<String> nombres : GENERALES) {
            Optional<BigDecimal> servicios = Montos.hijoOCero(ctx, resumen, nombres.get(1));
            Optional<BigDecimal> mercancias = Montos.hijoOCero(ctx, resumen, nombres.get(2));
            Optional<BigDecimal> suma = servicios.flatMap(s -> mercancias.map(s::add));
            suma.ifPresent(s -> compararTotal(ctx, resumen, nombres.get(0), s, hallazgos));
            // Para TotalVenta vale el total general escrito; si falta, la suma de sus dos partes.
            Optional<BigDecimal> general = ctx.hijo(resumen, nombres.get(0)).isPresent()
                    ? Montos.hijo(ctx, resumen, nombres.get(0))
                    : suma;
            if (general.isEmpty()) {
                ventaCalculable = false;
            } else {
                venta = venta.add(general.get());
            }
        }
        if (ventaCalculable) {
            comparar(ctx, resumen, "TotalVenta", venta, hallazgos);
        }
    }
}
