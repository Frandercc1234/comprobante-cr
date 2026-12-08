package io.github.frandercc1234.comprobantecr.firma;

/**
 * Política de firma XAdES-EPES que exige el Anexo 2 de Anexos y Estructuras 4.4 (pp. 84-85): el
 * identificador es la URL del PDF de la resolución en el CDN de Hacienda y el hash es el SHA-256 de ese PDF.
 *
 * <p>Los valores son fijos y salen de {@code docs/fuentes.md}, sección "Política de firma", donde consta que
 * el SHA-256 del PDF descargado coincide con el del ejemplo de firma del Anexo 2 (pp. 86-88). Si Hacienda
 * reemplaza ese PDF, el hash cambia y hay que actualizar esta clase y {@code fuentes.md} juntos.
 */
public final class PoliticaFirma {

    /** Valor de {@code xades:SigPolicyId/xades:Identifier}. */
    public static final String IDENTIFICADOR = "https://cdn.comprobanteselectronicos.go.cr/xml-schemas/"
            + "Resoluci%C3%B3n_General_sobre_disposiciones_t%C3%A9cnicas_comprobantes_electr%C3%B3nicos"
            + "_para_efectos_tributarios.pdf";

    /** Algoritmo de {@code xades:SigPolicyHash/ds:DigestMethod}: SHA-256. */
    public static final String ALGORITMO_HASH = "http://www.w3.org/2001/04/xmlenc#sha256";

    /** Valor de {@code xades:SigPolicyHash/ds:DigestValue}: SHA-256 del PDF de la política, en base64. */
    public static final String HASH = "DWxin1xWOeI8OuWQXazh4VjLWAaCLAA954em7DMh0h8=";

    /** Namespace de XAdES 1.3.2, el que usa el ejemplo del Anexo 2. */
    public static final String NAMESPACE_XADES = "http://uri.etsi.org/01903/v1.3.2#";

    /** {@code Type} de la referencia a {@code xades:SignedProperties}. */
    public static final String TIPO_SIGNED_PROPERTIES = "http://uri.etsi.org/01903#SignedProperties";

    private PoliticaFirma() {}
}
