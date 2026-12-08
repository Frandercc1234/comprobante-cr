package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.w3c.dom.Element;

/** El código de tarifa del IVA está presente y su porcentaje coincide (nota 8.1). No revisa surtidos. */
public final class LineaTarifaCodigo extends ReglaDeCalculo {

    private static final String CEMENTO = "12";
    private static final BigDecimal TARIFA_CEMENTO = BigDecimal.valueOf(5);
    /** Porcentaje de cada código de tarifa. El 10 (exenta) no tiene porcentaje fijado. */
    private static final Map<String, BigDecimal> PORCENTAJES = Map.of(
            "01", BigDecimal.ZERO,
            "02", BigDecimal.ONE,
            "03", BigDecimal.valueOf(2),
            "04", BigDecimal.valueOf(4),
            "05", BigDecimal.ZERO,
            "06", BigDecimal.valueOf(4),
            "07", BigDecimal.valueOf(8),
            "08", BigDecimal.valueOf(13),
            "09", new BigDecimal("0.5"),
            "11", BigDecimal.ZERO);
    /** Tarifas transitorias: solo para notas de crédito y débito. */
    private static final Set<String> SOLO_NOTAS = Set.of("05", "06", "07");

    public LineaTarifaCodigo() {
        super("LINEA-TARIFA-CODIGO", Severidad.ERROR,
                "Anexos y Estructuras 4.4, Codigo del impuesto (p. 37), CodigoTarifaIVA y Tarifa (pp. 38-39); "
                        + "nota 8.1 y sus notas al pie (p. 72)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        boolean esNota = ctx.tipo() == TipoComprobante.NOTA_DEBITO || ctx.tipo() == TipoComprobante.NOTA_CREDITO;
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : Detalle.lineas(ctx)) {
            if (Detalle.conSurtido(ctx, linea)) {
                continue;
            }
            for (Element impuesto : ctx.camino(linea, "Impuesto")) {
                String codigo = Detalle.codigo(ctx, impuesto, "Codigo");
                if (codigo.equals(CEMENTO)) {
                    tarifa(ctx, impuesto, TARIFA_CEMENTO).ifPresent(t -> hallazgos.add(hallazgoVariante(
                            "cemento", ctx, t, Montos.texto(Montos.leer(t).orElseThrow()))));
                }
                if (!codigo.equals(Detalle.IVA) && !codigo.equals(Detalle.IVA_CALCULO_ESPECIAL)) {
                    continue;
                }
                Optional<Element> codigoTarifa = ctx.hijo(impuesto, "CodigoTarifaIVA");
                if (codigoTarifa.isEmpty()) {
                    hallazgos.add(hallazgoVariante("falta", ctx, impuesto, codigo));
                    continue;
                }
                String valor = codigoTarifa.get().getTextContent();
                if (!esNota && SOLO_NOTAS.contains(valor)) {
                    hallazgos.add(hallazgoVariante("soloNotas", ctx, codigoTarifa.get(), valor));
                }
                BigDecimal porcentaje = codigo.equals(Detalle.IVA) ? PORCENTAJES.get(valor) : null;
                if (porcentaje != null) {
                    tarifa(ctx, impuesto, porcentaje).ifPresent(t -> hallazgos.add(hallazgo(
                            ctx, t, valor, Montos.texto(Montos.leer(t).orElseThrow()), Montos.texto(porcentaje))));
                }
            }
        }
        return hallazgos;
    }

    /** El elemento {@code Tarifa} si es un número distinto del esperado. La comparación es exacta. */
    private static Optional<Element> tarifa(ContextoValidacion ctx, Element impuesto, BigDecimal esperada) {
        return ctx.hijo(impuesto, "Tarifa")
                .filter(t -> Montos.leer(t).filter(v -> v.compareTo(esperada) != 0).isPresent());
    }
}
