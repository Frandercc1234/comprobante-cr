package io.github.frandercc1234.comprobantecr.firma;

import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import javax.xml.XMLConstants;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.apache.xml.security.Init;
import org.apache.xml.security.signature.ObjectContainer;
import org.apache.xml.security.signature.XMLSignature;
import org.apache.xml.security.transforms.Transforms;
import org.apache.xml.security.transforms.params.XPathContainer;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Firmas hechas a mano con Santuario para las pruebas: con algoritmos, llaves o propiedades que el firmador
 * del proyecto no produce (o rechaza), pero criptográficamente correctas. Así cada prueba demuestra que el
 * verificador rechaza por la razón buscada y no porque la firma dejó de cuadrar.
 */
final class FirmaArtesanal {

    static {
        Init.init();
    }

    String canonicalizacion = VerificadorFirma.C14N;
    /** Canonicalización de la referencia al documento, si difiere de la de SignedInfo. */
    String canonicalizacionDocumento;
    String firma = VerificadorFirma.RSA_SHA256;
    String digest = VerificadorFirma.SHA256;
    String digestCertificado = VerificadorFirma.SHA256;
    /** Filtro XPath del ejemplo del Anexo 2 en lugar de enveloped-signature. */
    boolean filtroXPathDelAnexo;
    /** Agrega enveloped-signature después del filtro XPath (redundante, pero válido). */
    boolean envelopedTrasFiltro;
    boolean conPolitica = true;
    boolean conIdFirma = true;
    String hashPolitica = PoliticaFirma.HASH;
    FirmaDePrueba.Credencial credencial = FirmaDePrueba.credencial();
    /** Cambios sobre la firma ya armada, antes de calcularla. */
    Consumer<Element> antesDeFirmar = f -> {};

    /** Agrega una firma como último hijo de la raíz (puede ya haber otras) y devuelve el XML serializado. */
    String firmar(String xml) throws Exception {
        Lectura lectura = LectorSeguro.leer(xml.getBytes(StandardCharsets.UTF_8));
        Document d = lectura.documento();
        String base = HexFormat.of().formatHex(
                java.nio.ByteBuffer.allocate(8).putLong(ThreadLocalRandom.current().nextLong()).array());
        String idFirma = "id-" + base;
        String idPropiedades = "xades-id-" + base;

        XMLSignature s = new XMLSignature(d, "", firma, canonicalizacion);
        if (conIdFirma) {
            s.setId(idFirma);
        }
        s.getElement().setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:ds", VerificadorFirma.NAMESPACE_DS);
        d.getDocumentElement().appendChild(s.getElement());

        ObjectContainer objeto = new ObjectContainer(d);
        objeto.appendChild(propiedades(d, idFirma, idPropiedades));
        s.appendObject(objeto);

        Transforms alDocumento = new Transforms(d);
        if (filtroXPathDelAnexo) {
            XPathContainer x = new XPathContainer(d);
            x.setXPath(VerificadorFirma.EXPRESION_XPATH);
            x.getElement().setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:ds", VerificadorFirma.NAMESPACE_DS);
            alDocumento.addTransform(Transforms.TRANSFORM_XPATH, x.getElementPlusReturns());
            if (envelopedTrasFiltro) {
                alDocumento.addTransform(Transforms.TRANSFORM_ENVELOPED_SIGNATURE);
            }
        } else {
            alDocumento.addTransform(Transforms.TRANSFORM_ENVELOPED_SIGNATURE);
        }
        alDocumento.addTransform(canonicalizacionDocumento == null ? canonicalizacion : canonicalizacionDocumento);
        s.addDocument("", alDocumento, digest);
        Transforms aPropiedades = new Transforms(d);
        aPropiedades.addTransform(canonicalizacion);
        s.addDocument("#" + idPropiedades, aPropiedades, digest, null, PoliticaFirma.TIPO_SIGNED_PROPERTIES);
        s.addKeyInfo(credencial.certificado());
        antesDeFirmar.accept(s.getElement());
        s.sign(credencial.llave());
        return serializar(d);
    }

    private Element propiedades(Document d, String idFirma, String idPropiedades) throws Exception {
        String x = PoliticaFirma.NAMESPACE_XADES;
        String ds = VerificadorFirma.NAMESPACE_DS;
        Element qp = d.createElementNS(x, "xades:QualifyingProperties");
        qp.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:xades", x);
        qp.setAttributeNS(null, "Target", "#" + idFirma);
        Element sp = hijo(qp, x, "xades:SignedProperties");
        sp.setAttributeNS(null, "Id", idPropiedades);
        sp.setIdAttributeNS(null, "Id", true);
        Element ssp = hijo(sp, x, "xades:SignedSignatureProperties");
        hijo(ssp, x, "xades:SigningTime").setTextContent("2026-04-30T10:15:00-06:00");
        Element certDigest = hijo(hijo(hijo(ssp, x, "xades:SigningCertificate"), x, "xades:Cert"), x, "xades:CertDigest");
        hijo(certDigest, ds, "ds:DigestMethod").setAttributeNS(null, "Algorithm", digestCertificado);
        String jca = digestCertificado.equals(VerificadorFirma.SHA1) ? "SHA-1"
                : digestCertificado.equals(VerificadorFirma.SHA512) ? "SHA-512" : "SHA-256";
        hijo(certDigest, ds, "ds:DigestValue").setTextContent(Base64.getEncoder().encodeToString(
                MessageDigest.getInstance(jca).digest(credencial.certificado().getEncoded())));
        if (conPolitica) {
            Element p = hijo(hijo(ssp, x, "xades:SignaturePolicyIdentifier"), x, "xades:SignaturePolicyId");
            hijo(hijo(p, x, "xades:SigPolicyId"), x, "xades:Identifier").setTextContent(PoliticaFirma.IDENTIFICADOR);
            Element h = hijo(p, x, "xades:SigPolicyHash");
            hijo(h, ds, "ds:DigestMethod").setAttributeNS(null, "Algorithm", PoliticaFirma.ALGORITMO_HASH);
            hijo(h, ds, "ds:DigestValue").setTextContent(hashPolitica);
        }
        return qp;
    }

    private static Element hijo(Element padre, String ns, String nombre) {
        Element e = padre.getOwnerDocument().createElementNS(ns, nombre);
        padre.appendChild(e);
        return e;
    }

    static String serializar(Document d) throws Exception {
        TransformerFactory f = TransformerFactory.newDefaultInstance();
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer t = f.newTransformer();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        t.transform(new DOMSource(d), new StreamResult(out));
        return out.toString(StandardCharsets.UTF_8);
    }
}
