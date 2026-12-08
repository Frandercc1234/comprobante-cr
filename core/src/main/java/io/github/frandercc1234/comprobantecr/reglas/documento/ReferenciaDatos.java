package io.github.frandercc1234.comprobantecr.reglas.documento;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/** Campos obligatorios de cada referencia, forma de clave en Numero y el tipo 16, que no va en 01-04. */
public final class ReferenciaDatos extends ReglaBase {

    public ReferenciaDatos() {
        super("REFERENCIA-DATOS", Severidad.ERROR, Origen.ANEXO,
                "Anexos y Estructuras 4.4, InformacionReferencia (pp. 57-58); notas 9 y 10 (pp. 73-74)");
    }

    /** Tipos de documento cuyo Numero es la clave de un comprobante. */
    private static final Set<String> CON_CLAVE =
            Set.of("01", "02", "03", "04", "09", "11", "12", "15", "17", "18", "19", "20");
    /** País 506, fecha (4-9), identificación alfanumérica (10-21) y 29 dígitos más: 50 posiciones. */
    private static final Pattern CLAVE = Pattern.compile("506[0-9]{6}[a-zA-Z0-9]{12}[0-9]{29}");
    /** El máximo que pone el XSD. */
    private static final int MAXIMO_NUMERO = 50;

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Element referencia : ctx.camino("InformacionReferencia")) {
            Element tipoDoc = ctx.hijo(referencia, "TipoDocIR").orElse(null);
            String tipo = tipoDoc == null ? null : tipoDoc.getTextContent();
            // Sin TipoDocIR no se sabe si aplica la excepción del 13: el XSD ya reporta el faltante.
            if (tipo != null && !tipo.equals("13")) {
                for (String campo : List.of("Numero", "Codigo", "Razon")) {
                    exigir(ctx, referencia, campo, "salvo con TipoDocIR 13", hallazgos);
                }
            }
            if (ctx.camino(referencia, "Codigo").stream().anyMatch(c -> c.getTextContent().equals("99"))) {
                exigir(ctx, referencia, "CodigoReferenciaOTRO", "porque Codigo es 99", hallazgos);
            }
            if (tipo == null) {
                continue;
            }
            if (tipo.equals("99")) {
                exigir(ctx, referencia, "TipoDocRefOTRO", "porque TipoDocIR es 99", hallazgos);
            }
            if (tipo.equals("16")) {
                hallazgos.add(hallazgoVariante("tipo16", ctx, tipoDoc));
            }
            if (CON_CLAVE.contains(tipo)) {
                for (Element numero : ctx.camino(referencia, "Numero")) {
                    String valor = numero.getTextContent();
                    if (!masLargoQue(valor, MAXIMO_NUMERO) && !CLAVE.matcher(valor).matches()) {
                        hallazgos.add(hallazgoVariante("clave", ctx, numero, valor, tipo));
                    }
                }
            }
        }
        return hallazgos;
    }

    private void exigir(ContextoValidacion ctx, Element referencia, String campo, String motivo,
                        List<Hallazgo> hallazgos) {
        if (ctx.hijo(referencia, campo).isEmpty()) {
            hallazgos.add(hallazgo(ctx, referencia, campo, motivo));
        }
    }
}
