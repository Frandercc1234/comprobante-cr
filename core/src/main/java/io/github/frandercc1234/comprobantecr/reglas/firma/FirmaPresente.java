package io.github.frandercc1234.comprobantecr.reglas.firma;

import io.github.frandercc1234.comprobantecr.firma.VerificadorFirma;
import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.util.List;

/**
 * Hay al menos un {@code ds:Signature} hijo directo de la raíz. Reemplaza al error XSD por la firma faltante,
 * que {@code ValidadorXsd} descarta (ADR 0004). Con la opción "sin firma" no se evalúa.
 */
public final class FirmaPresente extends ReglaBase {

    public FirmaPresente() {
        super(VerificadorFirma.ID_PRESENTE, Severidad.ERROR, Origen.ANEXO, VerificadorFirma.REFERENCIA_PRESENTE);
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        if (!ctx.opciones().exigirFirma() || !VerificadorFirma.firmasDe(ctx.raiz()).isEmpty()) {
            return List.of();
        }
        return List.of(hallazgo(ctx, ctx.raiz()));
    }
}
