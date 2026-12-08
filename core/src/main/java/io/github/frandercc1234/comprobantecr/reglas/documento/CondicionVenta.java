package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/** Códigos de condición de venta que no van en las notas, y campos que exigen algunos códigos. */
public final class CondicionVenta extends ReglaBase {

    public CondicionVenta() {
        super("CONDICION-VENTA", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, CondicionVenta (p. 24), CondicionVentaOtros y PlazoCredito (p. 25); "
                        + "nota 5 (p. 70)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        // En factura y tiquete el XSD ya excluye los códigos que no les corresponden.
        boolean esNota = ctx.tipo() == TipoComprobante.NOTA_DEBITO || ctx.tipo() == TipoComprobante.NOTA_CREDITO;
        boolean sinOtros = ctx.hijo(ctx.raiz(), "CondicionVentaOtros").isEmpty();
        boolean sinPlazo = ctx.hijo(ctx.raiz(), "PlazoCredito").isEmpty();

        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element condicion : ctx.camino("CondicionVenta")) {
            String codigo = condicion.getTextContent();
            switch (codigo) {
                case "09", "11", "12" -> {
                    if (esNota) {
                        hallazgos.add(hallazgoVariante("noPermitido", ctx, condicion, codigo));
                    }
                }
                case "99" -> {
                    if (sinOtros) {
                        hallazgos.add(hallazgo(ctx, condicion, codigo, "CondicionVentaOtros"));
                    }
                }
                case "02", "10" -> {
                    if (sinPlazo) {
                        hallazgos.add(hallazgo(ctx, condicion, codigo, "PlazoCredito"));
                    }
                }
                default -> {
                    // El catálogo de códigos lo valida el XSD.
                }
            }
        }
        return hallazgos;
    }
}
