package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/** Los códigos CAByS, de línea y de componentes de surtido, tienen 13 dígitos del 0 al 9. */
public final class CabysFormato extends ReglaBase {

    public CabysFormato() {
        super("CABYS-FORMATO", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, CodigoCABYS (p. 26), CodigoCABYSSurtido (p. 29); nota 17 (p. 80)");
    }

    private static final Pattern CABYS = Pattern.compile("[0-9]{13}");
    /** El largo que exige el XSD. */
    private static final int LARGO = 13;

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element linea : ctx.camino("DetalleServicio", "LineaDetalle")) {
            List<Element> codigos = new ArrayList<>(ctx.camino(linea, "CodigoCABYS"));
            codigos.addAll(ctx.camino(linea, "DetalleSurtido", "LineaDetalleSurtido", "CodigoCABYSSurtido"));
            for (Element codigo : codigos) {
                String valor = codigo.getTextContent();
                // Otro largo ya lo reporta el XSD.
                if (valor.length() == LARGO && !CABYS.matcher(valor).matches()) {
                    hallazgos.add(hallazgo(ctx, codigo, valor));
                }
            }
        }
        return hallazgos;
    }
}
