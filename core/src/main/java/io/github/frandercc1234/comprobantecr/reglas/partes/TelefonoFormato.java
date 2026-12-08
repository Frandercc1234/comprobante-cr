package io.github.frandercc1234.comprobantecr.reglas.partes;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/** El número de teléfono tiene de 8 a 20 dígitos. Es aviso: el Anexo admite números especiales. */
public final class TelefonoFormato extends ReglaBase {

    public TelefonoFormato() {
        super("TELEFONO-FORMATO", Severidad.ADVERTENCIA, Origen.ANEXO,
                "Anexos y Estructuras 4.4, campo NumTelefono del emisor (p. 22) y del receptor (p. 24); "
                        + "bitácora del 22/04/2026, punto 2 (p. 3)");
    }

    /** Un entero positivo como lo admite el XSD; el grupo 2 son los dígitos sin los ceros iniciales. */
    private static final Pattern ENTERO = Pattern.compile("\\+?+(0*+([0-9]*+))");

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Element> telefonos = new ArrayList<>(ctx.camino("Emisor", "Telefono", "NumTelefono"));
        telefonos.addAll(ctx.camino("Receptor", "Telefono", "NumTelefono"));

        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element telefono : telefonos) {
            Matcher m = ENTERO.matcher(telefono.getTextContent().trim());
            // El XSD ya rechaza lo que no es un entero y los valores fuera de 100 a veinte nueves.
            if (!m.matches() || m.group(2).length() < 3 || m.group(2).length() > 20) {
                continue;
            }
            int digitos = m.group(1).length();
            if (digitos < 8 || digitos > 20) {
                hallazgos.add(hallazgo(ctx, telefono, String.valueOf(digitos)));
            }
        }
        return hallazgos;
    }
}
