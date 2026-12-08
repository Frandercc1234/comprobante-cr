package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/** Campos que exigen los tipos de cargo 99 (otros) y 04 (cobro de un tercero). */
public final class OtrosCargos extends ReglaBase {

    public OtrosCargos() {
        super("OTROS-CARGOS", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, nodo OtrosCargos (pp. 47-49); nota 16 (p. 80)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element cargo : ctx.camino("OtrosCargos")) {
            String tipo = ctx.hijo(cargo, "TipoDocumentoOC").map(Element::getTextContent).orElse("");
            List<String> exigidos = switch (tipo) {
                case "99" -> List.of("TipoDocumentoOTROS");
                case "04" -> List.of("IdentificacionTercero", "NombreTercero");
                default -> List.of();
            };
            for (String campo : exigidos) {
                if (ctx.hijo(cargo, campo).isEmpty()) {
                    hallazgos.add(hallazgo(ctx, cargo, tipo, campo));
                }
            }
        }
        return hallazgos;
    }
}
