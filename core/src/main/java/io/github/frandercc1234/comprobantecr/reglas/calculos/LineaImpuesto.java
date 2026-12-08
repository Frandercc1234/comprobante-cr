package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * El monto de cada impuesto según la fórmula de su código. Si falta un dato de la fórmula, no se compara.
 * Los códigos 02 y 99 no tienen fórmula; un impuesto con {@code MontoExportacion} tampoco se compara.
 */
public final class LineaImpuesto extends ReglaDeCalculo {

    /** Impuestos para los que el Anexo define el monto de una línea con surtido como suma de componentes. */
    private static final Set<String> SUMA_DE_SURTIDO = Set.of("01", "02", "04", "05", "06");

    public LineaImpuesto() {
        super("LINEA-IMPUESTO", Severidad.ERROR,
                "Anexos y Estructuras 4.4, Codigo del impuesto (p. 37), FactorCalculoIVA (p. 39), Monto del "
                        + "impuesto (pp. 42-44)");
    }

    /** Datos de la línea que usan las fórmulas, leídos una sola vez. */
    private record Linea(Optional<BigDecimal> cantidad, Optional<BigDecimal> montoTotal,
                         Optional<BigDecimal> subTotal, Optional<BigDecimal> base, boolean regalia,
                         boolean regaliaConIvaCobrado) {}

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : Detalle.lineas(ctx)) {
            if (Detalle.conSurtido(ctx, linea)) {
                surtido(ctx, linea, hallazgos);
                continue;
            }
            Linea datos = new Linea(
                    Montos.hijo(ctx, linea, "Cantidad"),
                    Montos.hijo(ctx, linea, "MontoTotal"),
                    Montos.hijo(ctx, linea, "SubTotal"),
                    Montos.hijo(ctx, linea, "BaseImponible"),
                    Detalle.esRegaliaOBonificacion(ctx, linea),
                    Detalle.esRegaliaConIvaCobrado(ctx, linea));
            for (Element impuesto : ctx.camino(linea, "Impuesto")) {
                if (ctx.hijo(impuesto, "MontoExportacion").isEmpty()) {
                    revisar(ctx, impuesto, datos, hallazgos);
                }
            }
        }
        return hallazgos;
    }

    private void revisar(ContextoValidacion ctx, Element impuesto, Linea linea, List<Hallazgo> hallazgos) {
        String codigo = Detalle.codigo(ctx, impuesto, "Codigo");
        // Los montos que admite la fórmula. El primero es el que muestra el mensaje.
        List<BigDecimal> admitidos = codigo.equals("05")
                ? bebidaOJabon(ctx, impuesto, linea)
                : formula(ctx, impuesto, codigo, linea).map(List::of).orElse(List.of());
        // En una regalía con el IVA cobrado al cliente vale tanto la base como MontoTotal.
        if (linea.regaliaConIvaCobrado() && codigo.equals(Detalle.IVA) && !admitidos.isEmpty()) {
            Optional<BigDecimal> sobreTotal = linea.montoTotal().flatMap(m ->
                    Montos.hijo(ctx, impuesto, "Tarifa").map(t -> Montos.porcentaje(m, t)));
            if (sobreTotal.isPresent()) {
                admitidos = List.of(admitidos.get(0), sobreTotal.get());
            }
        }
        if (admitidos.isEmpty()) {
            return;
        }
        List<BigDecimal> validos = admitidos;
        for (Element monto : ctx.camino(impuesto, "Monto")) {
            Optional<BigDecimal> valor = Montos.leer(monto);
            if (valor.isEmpty() || validos.stream()
                    .anyMatch(e -> Montos.cuadra(valor.get(), e, ctx.opciones().tolerancia()))) {
                continue;
            }
            if (codigo.equals("05")) {
                hallazgos.add(hallazgoVariante("bebidas", ctx, monto, Montos.texto(valor.get()),
                        Montos.texto(admitidos.get(0)), Montos.texto(admitidos.get(admitidos.size() - 1))));
            } else {
                hallazgos.add(hallazgo(ctx, monto, codigo, Montos.texto(valor.get()),
                        Montos.texto(admitidos.get(0))));
            }
        }
    }

    private Optional<BigDecimal> formula(ContextoValidacion ctx, Element impuesto, String codigo, Linea linea) {
        Optional<BigDecimal> tarifa = Montos.hijo(ctx, impuesto, "Tarifa");
        return switch (codigo) {
            case Detalle.IVA, Detalle.IVA_CALCULO_ESPECIAL -> {
                if (Detalle.codigo(ctx, impuesto, "CodigoTarifaIVA").equals(Detalle.TARIFA_EXENTA)) {
                    yield Optional.of(BigDecimal.ZERO);
                }
                Optional<BigDecimal> base =
                        linea.regalia() && codigo.equals(Detalle.IVA) ? linea.montoTotal() : linea.base();
                yield base.flatMap(b -> tarifa.map(t -> Montos.porcentaje(b, t)));
            }
            case Detalle.IVA_BIENES_USADOS ->
                    producto(Montos.hijo(ctx, impuesto, "FactorCalculoIVA"), linea.subTotal());
            case "03" -> producto(dato(ctx, impuesto, "CantidadUnidadMedida"), dato(ctx, impuesto, "ImpuestoUnidad"));
            case "04" -> producto(linea.cantidad(), dato(ctx, impuesto, "Proporcion"),
                    dato(ctx, impuesto, "ImpuestoUnidad"));
            case "06" -> producto(linea.cantidad(), dato(ctx, impuesto, "CantidadUnidadMedida"),
                    dato(ctx, impuesto, "ImpuestoUnidad"));
            case "12" -> linea.subTotal().flatMap(s -> tarifa.map(t -> Montos.porcentaje(s, t)));
            default -> Optional.empty();
        };
    }

    /**
     * El código 05 cubre bebidas envasadas y jabones y el XML no dice cuál es: se admite cualquiera de las
     * dos fórmulas. En la de bebidas, también con el cociente ya redondeado a 5 decimales.
     */
    private static List<BigDecimal> bebidaOJabon(ContextoValidacion ctx, Element impuesto, Linea linea) {
        Optional<BigDecimal> contenido = dato(ctx, impuesto, "CantidadUnidadMedida");
        Optional<BigDecimal> volumen = dato(ctx, impuesto, "VolumenUnidadConsumo");
        Optional<BigDecimal> unidad = dato(ctx, impuesto, "ImpuestoUnidad");
        if (linea.cantidad().isEmpty() || contenido.isEmpty() || volumen.isEmpty() || unidad.isEmpty()
                || volumen.get().signum() == 0) {
            return List.of();
        }
        BigDecimal cantidad = linea.cantidad().get();
        BigDecimal unidades = cantidad.multiply(contenido.get());
        BigDecimal exacto = unidades.multiply(unidad.get())
                .divide(volumen.get(), Montos.DECIMALES_DIVISION, RoundingMode.HALF_UP);
        BigDecimal cocienteRedondeado = unidad.get()
                .divide(volumen.get(), Montos.DECIMALES, RoundingMode.HALF_UP);
        BigDecimal jabon = cantidad.multiply(volumen.get()).multiply(unidad.get());
        return List.of(exacto, unidades.multiply(cocienteRedondeado), jabon);
    }

    private static Optional<BigDecimal> dato(ContextoValidacion ctx, Element impuesto, String nombre) {
        return ctx.hijo(impuesto, "DatosImpuestoEspecifico").flatMap(d -> Montos.hijo(ctx, d, nombre));
    }

    @SafeVarargs
    private static Optional<BigDecimal> producto(Optional<BigDecimal>... factores) {
        BigDecimal producto = BigDecimal.ONE;
        for (Optional<BigDecimal> factor : factores) {
            if (factor.isEmpty()) {
                return Optional.empty();
            }
            producto = producto.multiply(factor.get());
        }
        return Optional.of(producto);
    }

    /** Por código: los montos de la línea suman los de los componentes por la cantidad de la línea. */
    private void surtido(ContextoValidacion ctx, Element linea, List<Hallazgo> hallazgos) {
        Optional<BigDecimal> cantidad = Montos.hijo(ctx, linea, "Cantidad");
        if (cantidad.isEmpty()) {
            return;
        }
        Map<String, List<Element>> componentes = new LinkedHashMap<>();
        for (Element impuesto : ctx.camino(linea, "DetalleSurtido", "LineaDetalleSurtido", "ImpuestoSurtido")) {
            agrupar(ctx, impuesto, "CodigoImpuestoSurtido", "MontoImpuestoSurtido", componentes);
        }
        Map<String, List<Element>> propios = new LinkedHashMap<>();
        for (Element impuesto : ctx.camino(linea, "Impuesto")) {
            agrupar(ctx, impuesto, "Codigo", "Monto", propios);
        }
        propios.forEach((codigo, montos) -> {
            if (!SUMA_DE_SURTIDO.contains(codigo) || !componentes.containsKey(codigo)) {
                return;
            }
            Optional<BigDecimal> declarado = Montos.suma(montos);
            Optional<BigDecimal> suma = Montos.suma(componentes.get(codigo));
            if (declarado.isEmpty() || suma.isEmpty()) {
                return;
            }
            BigDecimal esperado = suma.get().multiply(cantidad.get());
            if (!Montos.cuadra(declarado.get(), esperado, ctx.opciones().tolerancia())) {
                hallazgos.add(hallazgoVariante("surtido", ctx, montos.get(0), codigo,
                        Montos.texto(declarado.get()), Montos.texto(esperado)));
            }
        });
    }

    /**
     * Reúne los elementos de monto por código de impuesto. Un impuesto sin monto aporta su propio
     * elemento, que no es un número: así la suma de ese código queda sin comparar.
     */
    private static void agrupar(ContextoValidacion ctx, Element impuesto, String nombreCodigo, String nombreMonto,
                                Map<String, List<Element>> grupos) {
        grupos.computeIfAbsent(Detalle.codigo(ctx, impuesto, nombreCodigo), c -> new ArrayList<>())
                .add(ctx.hijo(impuesto, nombreMonto).orElse(impuesto));
    }
}
