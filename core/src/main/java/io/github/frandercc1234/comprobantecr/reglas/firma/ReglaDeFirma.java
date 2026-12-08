package io.github.frandercc1234.comprobantecr.reglas.firma;

import io.github.frandercc1234.comprobantecr.firma.VerificacionFirma;
import io.github.frandercc1234.comprobantecr.firma.VerificadorFirma;
import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.List;

/**
 * Base de las reglas que dependen de la verificación de la firma. La verificación corre una sola vez por
 * validación (la comparten {@code FIRMA-INTEGRIDAD} y {@code FIRMA-XADES}) y cada regla toma sus hallazgos.
 * Sin ningún {@code ds:Signature} en el documento no reportan nada: eso es de {@code FIRMA-PRESENTE}. Una
 * firma fuera de lugar (por ejemplo dentro de {@code Receptor}) sí se reporta, aunque la raíz no tenga firma.
 */
abstract class ReglaDeFirma extends ReglaBase {

    ReglaDeFirma(String id, String referencia) {
        super(id, Severidad.ERROR, Origen.ANEXO, referencia);
    }

    @Override
    public final List<Hallazgo> evaluar(ContextoValidacion ctx) {
        if (!VerificadorFirma.hayFirmas(ctx.documento())) {
            return List.of();
        }
        VerificacionFirma v = ctx.unaVez(VerificacionFirma.class,
                () -> VerificadorFirma.verificar(ctx.documento(), ctx.mapa()));
        return v.hallazgos().stream().filter(h -> h.reglaId().equals(id())).toList();
    }
}
