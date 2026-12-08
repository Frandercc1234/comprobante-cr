package io.github.frandercc1234.comprobantecr.reglas.firma;

import io.github.frandercc1234.comprobantecr.firma.VerificadorFirma;

/**
 * La primera firma (la del emisor) tiene las propiedades XAdES-EPES: referencia a {@code SignedProperties},
 * {@code SigningTime}, {@code SigningCertificate} que corresponde al certificado firmante y
 * {@code SignaturePolicyIdentifier} con el identificador y el hash de la política de {@code fuentes.md}.
 */
public final class FirmaXades extends ReglaDeFirma {

    public FirmaXades() {
        super(VerificadorFirma.ID_XADES, VerificadorFirma.REFERENCIA_XADES);
    }
}
