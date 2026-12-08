package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Numeros;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/** Con colones el tipo de cambio es exactamente 1; con otra moneda, mayor que cero. Sin tolerancia. */
public final class MonedaTipoCambio extends ReglaBase {

    public MonedaTipoCambio() {
        super("MONEDA-TIPO-CAMBIO", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, CodigoMoneda y TipoCambio (p. 50); notas 13 y 13.1 (p. 76)");
    }

    /** Otra forma de código ya la rechaza el catálogo de monedas del XSD. */
    private static final Pattern MONEDA = Pattern.compile("[A-Z]{3}");

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element tipoMoneda : ctx.camino("ResumenFactura", "CodigoTipoMoneda")) {
            String moneda = ctx.hijo(tipoMoneda, "CodigoMoneda").map(Element::getTextContent).orElse("");
            if (!MONEDA.matcher(moneda).matches()) {
                continue;
            }
            boolean colones = moneda.equals("CRC");
            for (Element tipoCambio : ctx.camino(tipoMoneda, "TipoCambio")) {
                BigDecimal valor = Numeros.decimal(tipoCambio.getTextContent()).orElse(null);
                // El XSD ya rechaza los negativos y lo que no es un número.
                if (valor == null || valor.signum() < 0) {
                    continue;
                }
                if (colones && valor.compareTo(BigDecimal.ONE) != 0) {
                    hallazgos.add(hallazgoVariante("colones", ctx, tipoCambio, valor.toPlainString()));
                } else if (!colones && valor.signum() == 0) {
                    hallazgos.add(hallazgo(ctx, tipoCambio, moneda));
                }
            }
        }
        return hallazgos;
    }
}
