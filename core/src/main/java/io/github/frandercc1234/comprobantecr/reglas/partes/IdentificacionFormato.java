package io.github.frandercc1234.comprobantecr.reglas.partes;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * El número de identificación tiene el formato de su tipo. El texto se toma sin recortar: los espacios y
 * los guiones son error. Solo revisa el formato, no si el tipo está permitido en ese nodo.
 */
public final class IdentificacionFormato extends ReglaBase {

    public IdentificacionFormato() {
        super("IDENT-FORMATO", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, identificación del emisor (p. 20), del receptor (p. 23) y del tercero "
                        + "de OtrosCargos (p. 48); nota 4 (p. 69); bitácora del 22/04/2026, punto 1 (p. 3)");
    }

    /** El máximo que pone el XSD. */
    private static final int MAXIMO = 20;

    private record Formato(String nombre, Pattern patron, String esperado) {}

    private static final Pattern ALFANUMERICO = Pattern.compile("[a-zA-Z0-9]{1,20}");
    private static final Map<String, Formato> FORMATOS = Map.of(
            "01", new Formato("01 (cédula física)", Pattern.compile("[1-9][0-9]{8}"),
                    "9 dígitos sin cero al inicio"),
            "02", new Formato("02 (cédula jurídica)", Pattern.compile("[a-zA-Z0-9]{10}"),
                    "10 letras o dígitos"),
            "03", new Formato("03 (DIMEX)", Pattern.compile("[1-9][0-9]{10,11}"),
                    "11 o 12 dígitos sin cero al inicio"),
            "04", new Formato("04 (NITE)", Pattern.compile("[0-9]{10}"), "10 dígitos"),
            "05", new Formato("05 (extranjero no domiciliado)", ALFANUMERICO, "de 1 a 20 letras o dígitos"),
            "06", new Formato("06 (no contribuyente)", ALFANUMERICO, "de 1 a 20 letras o dígitos"));

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Element> identificaciones = new ArrayList<>(ctx.camino("Emisor", "Identificacion"));
        identificaciones.addAll(ctx.camino("Receptor", "Identificacion"));
        // El Anexo (pp. 48-49) pide verificar la del tercero solo en el cobro de un tercero (04).
        for (Element cargo : ctx.camino("OtrosCargos")) {
            if (ctx.hijo(cargo, "TipoDocumentoOC").filter(t -> t.getTextContent().equals("04")).isPresent()) {
                identificaciones.addAll(ctx.camino(cargo, "IdentificacionTercero"));
            }
        }

        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element identificacion : identificaciones) {
            Formato formato = ctx.hijo(identificacion, "Tipo")
                    .map(t -> FORMATOS.get(t.getTextContent()))
                    .orElse(null);
            if (formato == null) {
                continue;
            }
            for (Element numero : ctx.camino(identificacion, "Numero")) {
                String valor = numero.getTextContent();
                if (!masLargoQue(valor, MAXIMO) && !formato.patron().matcher(valor).matches()) {
                    hallazgos.add(hallazgo(ctx, numero, valor, formato.nombre(), formato.esperado()));
                }
            }
        }
        return hallazgos;
    }
}
