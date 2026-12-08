package io.github.frandercc1234.comprobantecr.reglas.partes;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * Cada correo cumple una expresión equivalente a la que publica el Anexo: parte local (átomos separados
 * por puntos, o texto entre comillas), arroba y un dominio con al menos un punto; se admiten espacios en
 * los extremos.
 */
public final class CorreoFormato extends ReglaBase {

    public CorreoFormato() {
        super("CORREO-FORMATO", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, campo CorreoElectronico del emisor (p. 22) y del receptor (p. 24)");
    }

    /** El máximo que pone el XSD. Se revisa antes de aplicar la expresión. */
    private static final int MAXIMO = 160;

    /** Un carácter de un átomo: ni espacio ni ninguno de los signos reservados. */
    private static final String ATOMO = "[^<>()\\[\\]\\.,;:\\s@\"]";
    /** Los cuantificadores posesivos evitan el retroceso: cada punto separa los átomos sin ambigüedad. */
    private static final Pattern CORREO = Pattern.compile(
            "\\s*+(?:X++(?:\\.X++)*+|\".+\")@(?:X++\\.)++X*+\\s*+".replace("X", ATOMO),
            Pattern.UNICODE_CHARACTER_CLASS);

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Element> correos = new ArrayList<>(ctx.camino("Emisor", "CorreoElectronico"));
        correos.addAll(ctx.camino("Receptor", "CorreoElectronico"));

        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element correo : correos) {
            String valor = correo.getTextContent();
            if (!masLargoQue(valor, MAXIMO) && !CORREO.matcher(valor).matches()) {
                hallazgos.add(hallazgo(ctx, correo, valor));
            }
        }
        return hallazgos;
    }
}
