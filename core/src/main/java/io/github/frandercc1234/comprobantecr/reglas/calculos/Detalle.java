package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/** Lo que varias reglas de cálculo preguntan sobre las líneas de detalle. */
final class Detalle {

    static final String IVA = "01";
    static final String IVA_CALCULO_ESPECIAL = "07";
    static final String IVA_BIENES_USADOS = "08";
    static final String TARIFA_EXENTA = "10";

    private static final Pattern CABYS = Pattern.compile("[0-9]{13}");
    /** Códigos de la nota 20 para regalía y bonificación sin IVA cobrado al cliente. */
    private static final Set<String> REGALIA_O_BONIFICACION = Set.of("01", "03");
    /** Regalía o bonificación con el IVA cobrado al cliente (nota 20). */
    private static final String REGALIA_CON_IVA_COBRADO = "02";

    /** Servicio o mercancía, según el primer dígito del CAByS. */
    enum Clase { SERVICIO, MERCANCIA }

    /** Cómo queda una línea respecto del IVA, según su código de tarifa. */
    enum Categoria { GRAVADO, EXENTO, NO_SUJETO }

    private Detalle() {}

    static List<Element> lineas(ContextoValidacion ctx) {
        return ctx.camino("DetalleServicio", "LineaDetalle");
    }

    /** Texto del primer hijo con ese nombre, o cadena vacía. */
    static String codigo(ContextoValidacion ctx, Element padre, String nombre) {
        return ctx.hijo(padre, nombre).map(Element::getTextContent).orElse("");
    }

    static boolean conSurtido(ContextoValidacion ctx, Element linea) {
        return ctx.hijo(linea, "DetalleSurtido").isPresent();
    }

    /** Regalía o bonificación en la que el Anexo calcula el IVA sobre {@code MontoTotal}. */
    static boolean esRegaliaOBonificacion(ContextoValidacion ctx, Element linea) {
        return ctx.camino(linea, "Descuento", "CodigoDescuento").stream()
                .anyMatch(c -> REGALIA_O_BONIFICACION.contains(c.getTextContent()));
    }

    static boolean esRegaliaConIvaCobrado(ContextoValidacion ctx, Element linea) {
        return ctx.camino(linea, "Descuento", "CodigoDescuento").stream()
                .anyMatch(c -> REGALIA_CON_IVA_COBRADO.equals(c.getTextContent()));
    }

    /** Líneas en las que {@code MontoTotal} también se acepta como base del IVA. */
    static boolean admiteMontoTotalComoBase(ContextoValidacion ctx, Element linea) {
        return esRegaliaOBonificacion(ctx, linea) || esRegaliaConIvaCobrado(ctx, linea);
    }

    static boolean esIva(String codigo) {
        return codigo.equals(IVA) || codigo.equals(IVA_CALCULO_ESPECIAL) || codigo.equals(IVA_BIENES_USADOS);
    }

    static boolean hayExoneracion(ContextoValidacion ctx, List<Element> lineas) {
        return lineas.stream().anyMatch(l -> exonerada(ctx, l));
    }

    static boolean exonerada(ContextoValidacion ctx, Element linea) {
        return !ctx.camino(linea, "Impuesto", "Exoneracion").isEmpty();
    }

    /** Cuántas líneas con exoneración tiene cada clase. Las de clase desconocida no cuentan. */
    static Map<Clase, Integer> exoneradasPorClase(ContextoValidacion ctx, List<Element> lineas) {
        Map<Clase, Integer> cuenta = new EnumMap<>(Clase.class);
        for (Element linea : lineas) {
            if (exonerada(ctx, linea)) {
                clase(ctx, linea).ifPresent(c -> cuenta.merge(c, 1, Integer::sum));
            }
        }
        return cuenta;
    }

    /** La tolerancia por la cantidad de líneas exoneradas (al menos una). */
    static BigDecimal escalar(BigDecimal tolerancia, Integer lineas) {
        return lineas == null ? tolerancia : tolerancia.multiply(BigDecimal.valueOf(lineas));
    }

    /** Vacío si el CAByS falta o no tiene 13 dígitos. */
    static Optional<Clase> clase(ContextoValidacion ctx, Element linea) {
        String cabys = codigo(ctx, linea, "CodigoCABYS");
        if (cabys.length() != 13 || !CABYS.matcher(cabys).matches()) {
            return Optional.empty();
        }
        return Optional.of(cabys.charAt(0) >= '5' ? Clase.SERVICIO : Clase.MERCANCIA);
    }

    /**
     * Categoría de la línea según el código de tarifa de su IVA. Vacío si no se puede saber: línea con
     * surtido, sin impuesto de IVA, con IVA sin código de tarifa o con tarifas de categorías distintas.
     */
    static Optional<Categoria> categoria(ContextoValidacion ctx, Element linea) {
        if (conSurtido(ctx, linea)) {
            return Optional.empty();
        }
        Categoria categoria = null;
        for (Element impuesto : ctx.camino(linea, "Impuesto")) {
            if (!esIva(codigo(ctx, impuesto, "Codigo"))) {
                continue;
            }
            Categoria propia = switch (codigo(ctx, impuesto, "CodigoTarifaIVA")) {
                case "01", "11" -> Categoria.NO_SUJETO;
                case TARIFA_EXENTA -> Categoria.EXENTO;
                case "02", "03", "04", "05", "06", "07", "08", "09" -> Categoria.GRAVADO;
                default -> null;
            };
            if (propia == null || categoria != null && categoria != propia) {
                return Optional.empty();
            }
            categoria = propia;
        }
        return Optional.ofNullable(categoria);
    }
}
