package io.github.frandercc1234.comprobantecr.reglas.firma;

import io.github.frandercc1234.comprobantecr.firma.VerificadorFirma;

/**
 * Cada firma verifica (valor y digests) contra el certificado que trae, con los algoritmos que permite el
 * Anexo 2 y una estructura que no admite "signature wrapping". El detalle está en {@link VerificadorFirma}.
 * No valida la cadena del certificado contra la CA del BCCR.
 */
public final class FirmaIntegridad extends ReglaDeFirma {

    public FirmaIntegridad() {
        super(VerificadorFirma.ID_INTEGRIDAD, VerificadorFirma.REFERENCIA_INTEGRIDAD);
    }
}
