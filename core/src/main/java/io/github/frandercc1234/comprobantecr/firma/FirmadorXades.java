package io.github.frandercc1234.comprobantecr.firma;

import io.github.frandercc1234.comprobantecr.lectura.DetectorTipo;
import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import io.github.frandercc1234.comprobantecr.lectura.MapaLineas;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CodingErrorAction;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.XMLConstants;
import org.apache.xml.security.Init;
import org.apache.xml.security.signature.ObjectContainer;
import org.apache.xml.security.signature.XMLSignature;
import org.apache.xml.security.transforms.Transforms;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.Text;

/**
 * Firma un comprobante con XAdES-EPES enveloped (Anexo 2 de Anexos y Estructuras 4.4, pp. 84-88).
 *
 * <p>Clase interna: puede cambiar sin aviso. Use {@code Firmador}.
 *
 * <p>La firma: canonicalización C14N 20010315 (la que pide el Anexo, p. 14), RSA-SHA256, digest SHA-256, una
 * referencia al documento completo con enveloped-signature, otra a {@code xades:SignedProperties} con su
 * {@code Type}, {@code ds:KeyInfo} con el certificado y, en {@code ds:Object}, {@code SigningTime},
 * {@code SigningCertificate} (digest SHA-256 del certificado) y {@code SignaturePolicyIdentifier} de
 * {@link PoliticaFirma}.
 *
 * <p>No reescribe el documento: la firma se calcula sobre el DOM y su texto se inserta en los bytes
 * originales justo antes de la etiqueta de cierre de la raíz. Se conservan la declaración XML, la
 * codificación, los comentarios, los saltos de línea y el formato. Al final se relee el resultado y se
 * verifica; si no verifica, se lanza {@link FirmaException} en vez de devolver un XML roto.
 */
public final class FirmadorXades {

    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final Pattern FIN_RAIZ = Pattern.compile("</([^\\s>]+)\\s*>$");

    static {
        Init.init();
    }

    /** Algoritmos de la firma. Los de producción son los de {@link #porDefecto}; los otros son para pruebas. */
    record Algoritmos(String canonicalizacion, String firma, String digest) {
        static final Algoritmos POR_DEFECTO =
                new Algoritmos(VerificadorFirma.C14N, VerificadorFirma.RSA_SHA256, VerificadorFirma.SHA256);
    }

    private final PrivateKey llave;
    private final X509Certificate certificado;
    private final Algoritmos algoritmos;

    FirmadorXades(PrivateKey llave, X509Certificate certificado, Algoritmos algoritmos) {
        this.llave = Objects.requireNonNull(llave, "llave");
        this.certificado = Objects.requireNonNull(certificado, "certificado");
        this.algoritmos = Objects.requireNonNull(algoritmos, "algoritmos");
    }

    /** Firmador con los algoritmos del Anexo. No revisa la llave: eso lo hace {@code Firmador}. */
    public static FirmadorXades porDefecto(PrivateKey llave, X509Certificate certificado) {
        return new FirmadorXades(llave, certificado, Algoritmos.POR_DEFECTO);
    }

    /**
     * Devuelve el XML firmado.
     *
     * @throws FirmaException si el XML no se puede leer, trae DOCTYPE, no es un comprobante 01-04 en 4.4, ya
     *                        tiene una firma o el resultado no verifica
     */
    public byte[] firmar(byte[] xml) {
        Lectura lectura = LectorSeguro.leer(xml);
        if (!lectura.exitosa()) {
            Hallazgo h = lectura.hallazgos().get(0);
            throw new FirmaException("No se puede firmar: el XML no se pudo leer (" + h.reglaId() + "). " + h.mensaje());
        }
        if (DetectorTipo.detectar(lectura).tipo() == null) {
            throw new FirmaException("No se puede firmar: el elemento raíz no es un comprobante 4.4 de tipo 01, 02, 03 o 04.");
        }
        Document documento = lectura.documento();
        if (documento.getElementsByTagNameNS(VerificadorFirma.NAMESPACE_DS, "Signature").getLength() > 0) {
            throw new FirmaException("No se puede firmar: el XML ya tiene un ds:Signature. Firme el documento original sin firmas.");
        }

        String texto = decodificar(xml, lectura.codificacion());
        int insercion = posicionDeInsercion(texto, lectura.mapa(), documento.getDocumentElement());
        Element firma = construirFirma(documento);
        String firmaTexto = representable(serializar(firma), lectura.codificacion());
        byte[] firmado = codificar(texto.substring(0, insercion) + firmaTexto + texto.substring(insercion),
                lectura.codificacion());

        comprobar(firmado);
        return firmado;
    }

    // --------------------------------------------------------- Firma en el DOM

    private Element construirFirma(Document documento) {
        try {
            String base = HexFormat.of().formatHex(aleatorio(16));
            String idFirma = "id-" + base;
            String idReferencia = "r-id-" + base;
            String idPropiedades = "xades-id-" + base;

            XMLSignature firma = new XMLSignature(documento, "", algoritmos.firma(), algoritmos.canonicalizacion());
            firma.setId(idFirma);
            // La declaración del prefijo ds tiene que estar en el DOM: la canonicalización la toma de ahí y el
            // texto insertado la necesita para releerse igual.
            firma.getElement().setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:ds", VerificadorFirma.NAMESPACE_DS);
            documento.getDocumentElement().appendChild(firma.getElement());

            ObjectContainer objeto = new ObjectContainer(documento);
            objeto.appendChild(propiedades(documento, idFirma, idPropiedades, idReferencia));
            firma.appendObject(objeto);

            Transforms alDocumento = new Transforms(documento);
            alDocumento.addTransform(Transforms.TRANSFORM_ENVELOPED_SIGNATURE);
            alDocumento.addTransform(algoritmos.canonicalizacion());
            firma.addDocument("", alDocumento, algoritmos.digest(), idReferencia, null);

            Transforms aPropiedades = new Transforms(documento);
            aPropiedades.addTransform(algoritmos.canonicalizacion());
            firma.addDocument("#" + idPropiedades, aPropiedades, algoritmos.digest(), null,
                    PoliticaFirma.TIPO_SIGNED_PROPERTIES);

            firma.addKeyInfo(certificado);
            firma.sign(llave);
            // Santuario parte el base64 con CR LF, que en el texto insertado quedaría como &#xD;. El valor de
            // la firma y el certificado no están cubiertos por ninguna referencia: se dejan en una línea.
            compactar(firma.getElement(), "SignatureValue");
            compactar(firma.getElement(), "X509Certificate");
            return firma.getElement();
        } catch (FirmaException e) {
            throw e;
        } catch (Exception e) {
            // El mensaje de la causa no trae la llave; igual se da un texto propio.
            throw new FirmaException("No se pudo calcular la firma (" + e.getClass().getSimpleName() + ").", e);
        }
    }

    private Element propiedades(Document d, String idFirma, String idPropiedades, String idReferencia) throws Exception {
        String x = PoliticaFirma.NAMESPACE_XADES;
        Element qp = d.createElementNS(x, "xades:QualifyingProperties");
        qp.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:xades", x);
        qp.setAttributeNS(null, "Target", "#" + idFirma);

        Element sp = agregar(qp, x, "xades:SignedProperties");
        sp.setAttributeNS(null, "Id", idPropiedades);
        sp.setIdAttributeNS(null, "Id", true);

        Element ssp = agregar(sp, x, "xades:SignedSignatureProperties");
        agregar(ssp, x, "xades:SigningTime").setTextContent(
                OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS)
                        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));

        Element cert = agregar(agregar(ssp, x, "xades:SigningCertificate"), x, "xades:Cert");
        Element certDigest = agregar(cert, x, "xades:CertDigest");
        agregar(certDigest, VerificadorFirma.NAMESPACE_DS, "ds:DigestMethod")
                .setAttributeNS(null, "Algorithm", VerificadorFirma.SHA256);
        agregar(certDigest, VerificadorFirma.NAMESPACE_DS, "ds:DigestValue").setTextContent(
                Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(certificado.getEncoded())));
        Element serie = agregar(cert, x, "xades:IssuerSerial");
        agregar(serie, VerificadorFirma.NAMESPACE_DS, "ds:X509IssuerName")
                .setTextContent(certificado.getIssuerX500Principal().getName());
        agregar(serie, VerificadorFirma.NAMESPACE_DS, "ds:X509SerialNumber")
                .setTextContent(certificado.getSerialNumber().toString());

        Element politica = agregar(agregar(ssp, x, "xades:SignaturePolicyIdentifier"), x, "xades:SignaturePolicyId");
        agregar(agregar(politica, x, "xades:SigPolicyId"), x, "xades:Identifier")
                .setTextContent(PoliticaFirma.IDENTIFICADOR);
        Element hash = agregar(politica, x, "xades:SigPolicyHash");
        agregar(hash, VerificadorFirma.NAMESPACE_DS, "ds:DigestMethod")
                .setAttributeNS(null, "Algorithm", PoliticaFirma.ALGORITMO_HASH);
        agregar(hash, VerificadorFirma.NAMESPACE_DS, "ds:DigestValue").setTextContent(PoliticaFirma.HASH);

        Element formato = agregar(agregar(sp, x, "xades:SignedDataObjectProperties"), x, "xades:DataObjectFormat");
        formato.setAttributeNS(null, "ObjectReference", "#" + idReferencia);
        agregar(formato, x, "xades:MimeType").setTextContent("text/xml");
        return qp;
    }

    private static void compactar(Element firma, String nombre) {
        var nodos = firma.getElementsByTagNameNS(VerificadorFirma.NAMESPACE_DS, nombre);
        for (int i = 0; i < nodos.getLength(); i++) {
            nodos.item(i).setTextContent(nodos.item(i).getTextContent().replaceAll("\\s", ""));
        }
    }

    private static Element agregar(Element padre, String namespace, String nombre) {
        Element e = padre.getOwnerDocument().createElementNS(namespace, nombre);
        padre.appendChild(e);
        return e;
    }

    private static byte[] aleatorio(int bytes) {
        byte[] b = new byte[bytes];
        ALEATORIO.nextBytes(b);
        return b;
    }

    // ------------------------------------------------- Inserción en los bytes

    /** Decodifica los bytes y exige que vuelvan a codificarse idénticos, para insertar sin alterar nada más. */
    private static String decodificar(byte[] xml, String codificacion) {
        Charset charset = charset(codificacion);
        try {
            String texto = charset.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(xml)).toString();
            if (!Arrays.equals(texto.getBytes(charset), xml)) {
                throw new FirmaException(sinIdaYVuelta(codificacion));
            }
            return texto;
        } catch (CharacterCodingException e) {
            throw new FirmaException(sinIdaYVuelta(codificacion), e);
        }
    }

    private static String sinIdaYVuelta(String codificacion) {
        return "No se puede firmar sin alterar el archivo: sus bytes no se conservan al leerlo y escribirlo en "
                + codificacion + ". Guárdelo en UTF-8 y vuelva a intentarlo.";
    }

    private static Charset charset(String codificacion) {
        try {
            return Charset.forName(codificacion == null ? "UTF-8" : codificacion);
        } catch (IllegalArgumentException e) {
            throw new FirmaException("No se puede firmar: la codificación " + codificacion + " no está soportada.", e);
        }
    }

    /**
     * Posición (en caracteres) donde empieza la etiqueta de cierre de la raíz. Se parte de la línea y columna
     * que informó el lector al cerrar la raíz (justo después del {@code >}) y se comprueba que lo anterior sea
     * exactamente {@code </nombre-de-la-raíz>}.
     *
     * <p>Con saltos de línea de solo CR, el lector del JDK informa la columna con uno menos en las líneas que
     * siguen a un CR. Por eso también se prueba un carácter más adelante; como se exige que ahí termine
     * justamente la etiqueta de cierre de la raíz, no se puede confundir con otra cosa.
     */
    private static int posicionDeInsercion(String texto, MapaLineas mapa, Element raiz) {
        int fin = desplazamiento(texto, mapa.lineaCierreRaiz(), mapa.columnaCierreRaiz());
        for (int candidato = fin; fin > 0 && candidato <= Math.min(fin + 1, texto.length()); candidato++) {
            if (texto.charAt(candidato - 1) != '>') {
                continue;
            }
            int inicio = texto.lastIndexOf("</", candidato - 1);
            if (inicio >= 0) {
                Matcher m = FIN_RAIZ.matcher(texto.substring(inicio, candidato));
                if (m.matches() && m.group(1).equals(raiz.getTagName())) {
                    return inicio;
                }
            }
        }
        throw new FirmaException("No se puede firmar: no se encontró la etiqueta de cierre del elemento raíz "
                + "(un elemento raíz vacío como <Raiz/> no se puede firmar sin reescribir el documento).");
    }

    /**
     * Convierte línea y columna (desde 1) al índice del carácter, contando los saltos como el lector XML:
     * CR LF, CR y LF valen una línea cada uno. Una marca de orden de bytes inicial no cuenta. -1 si no existe.
     */
    static int desplazamiento(String texto, int linea, int columna) {
        if (linea < 1 || columna < 1) {
            return -1;
        }
        int i = !texto.isEmpty() && texto.charAt(0) == '﻿' ? 1 : 0;
        int l = 1;
        int c = 1;
        while (i <= texto.length()) {
            if (l == linea && c == columna) {
                return i;
            }
            if (i == texto.length()) {
                break;
            }
            char ch = texto.charAt(i++);
            if (ch == '\r') {
                if (i < texto.length() && texto.charAt(i) == '\n') {
                    i++;
                }
                l++;
                c = 1;
            } else if (ch == '\n') {
                l++;
                c = 1;
            } else {
                c++;
            }
        }
        return -1;
    }

    /**
     * Escribe como referencia numérica cada carácter de la firma que la codificación del documento no puede
     * representar (por ejemplo una tilde del nombre del emisor del certificado en un archivo US-ASCII). Al
     * releer, la referencia vuelve a ser el mismo carácter, así que la firma no cambia.
     */
    private static String representable(String firma, String codificacion) {
        CharsetEncoder codificador = charset(codificacion).newEncoder();
        StringBuilder sb = new StringBuilder(firma.length());
        firma.codePoints().forEach(cp -> {
            String s = Character.toString(cp);
            if (codificador.canEncode(s)) {
                sb.append(s);
            } else {
                sb.append("&#x").append(Integer.toHexString(cp)).append(';');
            }
        });
        return sb.toString();
    }

    private static byte[] codificar(String texto, String codificacion) {
        try {
            ByteBuffer b = charset(codificacion).newEncoder().encode(CharBuffer.wrap(texto));
            byte[] bytes = new byte[b.remaining()];
            b.get(bytes);
            return bytes;
        } catch (CharacterCodingException e) {
            throw new FirmaException("No se pudo escribir el XML firmado en " + codificacion + ".", e);
        }
    }

    /**
     * Texto del elemento firma tal como está en el DOM: elementos, atributos (incluidas las declaraciones de
     * namespace) y texto. La firma no tiene otra clase de nodos.
     */
    static String serializar(Element e) {
        StringBuilder sb = new StringBuilder();
        escribir(e, sb);
        return sb.toString();
    }

    private static void escribir(Element e, StringBuilder sb) {
        sb.append('<').append(e.getTagName());
        NamedNodeMap atributos = e.getAttributes();
        for (int i = 0; i < atributos.getLength(); i++) {
            Attr a = (Attr) atributos.item(i);
            sb.append(' ').append(a.getName()).append("=\"");
            escapar(a.getValue(), sb, true);
            sb.append('"');
        }
        if (!e.hasChildNodes()) {
            sb.append("/>");
            return;
        }
        sb.append('>');
        for (Node n = e.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element hijo) {
                escribir(hijo, sb);
            } else if (n instanceof Text t) {
                escapar(t.getData(), sb, false);
            } else {
                throw new FirmaException("Nodo inesperado al escribir la firma: " + n.getNodeType());
            }
        }
        sb.append("</").append(e.getTagName()).append('>');
    }

    private static void escapar(String s, StringBuilder sb, boolean atributo) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '\r' -> sb.append("&#xD;");
                case '"' -> sb.append(atributo ? "&quot;" : "\"");
                case '\t' -> sb.append(atributo ? "&#x9;" : "\t");
                case '\n' -> sb.append(atributo ? "&#xA;" : "\n");
                default -> sb.append(c);
            }
        }
    }

    // ------------------------------------------------------------ Comprobación

    /** Relee el XML firmado y lo verifica. Protege contra un error de inserción o una llave que no corresponde. */
    private void comprobar(byte[] firmado) {
        Lectura relectura = LectorSeguro.leer(firmado, Long.MAX_VALUE);
        if (!relectura.exitosa()) {
            throw new FirmaException("El XML firmado no se pudo releer; no se devuelve. Es un error de comprobante-cr.");
        }
        VerificacionFirma v = VerificadorFirma.verificar(relectura.documento(), relectura.mapa());
        if (!v.valida()) {
            throw new FirmaException("La firma recién hecha no verifica (" + v.hallazgos().get(0).reglaId()
                    + "): revise que la llave privada corresponda al certificado del .p12. Detalle: "
                    + v.hallazgos().get(0).mensaje());
        }
    }
}
