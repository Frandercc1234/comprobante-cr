package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/**
 * FechaEmision sigue el formato del Anexo (RFC 3339, date-time): año de cuatro cifras, hora hasta 23 y
 * zona horaria. {@code xs:dateTime} admite lo contrario en los tres casos.
 */
public final class FechaFormato extends ReglaBase {

    public FechaFormato() {
        super("FECHA-FORMATO", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, campo FechaEmision (p. 19)");
    }

    /** Largo máximo del valor que se repite en el mensaje: los decimales de los segundos no tienen tope. */
    private static final int MAXIMO_EN_MENSAJE = 40;

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element elemento : ctx.camino("FechaEmision")) {
            String valor = elemento.getTextContent().trim();
            FechaHora fecha = FechaHora.leer(valor).orElse(null);
            if (fecha == null) {
                continue;
            }
            List<String> problemas = new ArrayList<>();
            if (!fecha.anioDeCuatroCifras()) {
                problemas.add("el año debe tener cuatro cifras");
            }
            if (fecha.horaVeinticuatro()) {
                problemas.add("la hora 24 no se admite");
            }
            if (fecha.zona().isEmpty()) {
                problemas.add("falta la zona horaria");
            }
            if (!problemas.isEmpty()) {
                String visible = valor.length() > MAXIMO_EN_MENSAJE
                        ? valor.substring(0, MAXIMO_EN_MENSAJE) + "..." : valor;
                hallazgos.add(hallazgo(ctx, elemento, visible, String.join("; ", problemas)));
            }
        }
        return hallazgos;
    }
}
