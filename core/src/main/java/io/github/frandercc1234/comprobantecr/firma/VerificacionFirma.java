package io.github.frandercc1234.comprobantecr.firma;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import java.security.cert.X509Certificate;
import java.util.List;

/**
 * Resultado de verificar las firmas de un comprobante.
 *
 * <p>Revisa la integridad criptográfica de cada firma (hijo directo de la raíz) y las propiedades
 * XAdES-EPES de la primera, que es la del emisor. <b>No</b> valida la cadena del certificado contra la CA
 * del BCCR, ni su vigencia ni su revocación: que una firma verifique solo dice que el documento no cambió
 * desde que se firmó con la llave del certificado incluido.
 *
 * @param firmas      cantidad de {@code ds:Signature} hijos directos de la raíz
 * @param certificado certificado incluido en la primera firma del documento, con el que verificó su valor, o
 *                    nulo si no verificó. <b>No identifica al emisor</b>: no se valida su cadena y es
 *                    simplemente el que trae la primera firma, así que cualquiera puede firmar con un
 *                    certificado propio con el nombre que quiera. Para saber quién firmó hay que validar la
 *                    cadena contra la CA del BCCR fuera de esta librería.
 * @param hallazgos   problemas encontrados, con ids {@code FIRMA-PRESENTE}, {@code FIRMA-INTEGRIDAD},
 *                    {@code FIRMA-XADES} o, si el XML no se pudo leer, los de lectura ({@code XML-*})
 */
public record VerificacionFirma(int firmas, X509Certificate certificado, List<Hallazgo> hallazgos) {

    public VerificacionFirma {
        hallazgos = List.copyOf(hallazgos);
    }

    /** Verdadero si hay al menos una firma y no hay ningún hallazgo. */
    public boolean valida() {
        return firmas > 0 && hallazgos.isEmpty();
    }
}
