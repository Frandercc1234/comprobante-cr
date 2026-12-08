package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/** Aviso por el código 13, que el Anexo habilita en un lugar y restringe en otro. */
public final class CondicionVentaTrece extends ReglaBase {

    public CondicionVentaTrece() {
        super("CONDICION-VENTA-13", Severidad.ADVERTENCIA, Origen.ANEXO,
                "Anexos y Estructuras 4.4, bitácora 4.4.0, punto 21 (p. 5); nota 5, nota al pie 24 (p. 70)");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element condicion : ctx.camino("CondicionVenta")) {
            if (condicion.getTextContent().equals("13")) {
                hallazgos.add(hallazgo(ctx, condicion));
            }
        }
        return hallazgos;
    }
}
