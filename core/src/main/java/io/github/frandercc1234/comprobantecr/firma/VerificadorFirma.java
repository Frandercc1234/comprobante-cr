package io.github.frandercc1234.comprobantecr.firma;

import io.github.frandercc1234.comprobantecr.lectura.MapaLineas;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import javax.xml.datatype.DatatypeFactory;
import org.apache.xml.security.Init;
import org.apache.xml.security.c14n.Canonicalizer;
import org.apache.xml.security.signature.SignedInfo;
import org.apache.xml.security.signature.XMLSignature;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/**
 * Verifica las firmas de un comprobante ya leído con el lector seguro. El XML se trata como hostil.
 *
 * <p>Clase interna: puede cambiar sin aviso. Use {@code Firmador.verificar} o {@code Validador}.
 *
 * <p>Qué revisa, en este orden:
 * <ol>
 *   <li>Que haya al menos un {@code ds:Signature} hijo directo de la raíz (el XPath que fija el Anexo 2,
 *       p. 84) y no más de {@value #MAX_FIRMAS} (el {@code maxOccurs} del XSD 4.4). Un {@code ds:Signature} en
 *       cualquier otro lugar que no esté dentro de una firma de la raíz es un hallazgo: el filtro XPath del
 *       Anexo excluye del digest todas las firmas, así que ahí se podría esconder contenido sin romper la
 *       firma. Por la misma razón, dentro de una firma de la raíz solo se admiten elementos de XMLDSig, XAdES
 *       y exc-c14n: un elemento de otro namespace (por ejemplo una {@code LineaDetalle} dentro de
 *       {@code ds:Object}) no está firmado y un consumidor podría leerlo como parte del comprobante.</li>
 *   <li>Que ningún atributo {@code Id} (o {@code ID}, {@code id}) se repita en el documento. Con Ids
 *       repetidos no se verifica nada: es la base de los ataques de "signature wrapping".</li>
 *   <li>Por cada firma, antes de tocar la criptografía, una lista cerrada: canonicalización C14N 20010315 o
 *       exc-c14n (con o sin comentarios); firma RSA-SHA256 o RSA-SHA512; digest SHA-256 o SHA-512; de 1 a
 *       {@value #MAX_REFERENCIAS} referencias, cada una con URI vacía o {@code #id} de un elemento de la misma
 *       firma; transformaciones solo enveloped-signature, las canonicalizaciones anteriores y un único filtro
 *       XPath con la expresión exacta del ejemplo del Anexo 2 ({@value #EXPRESION_XPATH}); y exactamente una
 *       referencia con URI vacía que excluya la firma (todo el comprobante queda cubierto).</li>
 *   <li>La criptografía: valor de la firma con JCA contra los certificados de
 *       {@code ds:KeyInfo/ds:X509Data} que tienen llave RSA de 2048 o 4096 bits (los demás se descartan antes
 *       de probarlos) y digest de cada referencia con Apache Santuario en modo de validación seguro. Nunca se
 *       resuelve una URI externa ni se usa {@code RetrievalMethod}. La referencia con el filtro XPath del
 *       Anexo no pasa por el {@code TransformXPath} de Santuario, que evalúa la expresión nodo por nodo con
 *       costo cuadrático (un XML de cientos de KB tardaba minutos): como solo se acepta esa expresión exacta,
 *       su resultado se calcula directamente (copia del documento sin ningún {@code ds:Signature},
 *       canonicalizada con el algoritmo de la referencia).</li>
 *   <li>Las propiedades XAdES-EPES de la primera firma, que es la del emisor.</li>
 * </ol>
 *
 * <p>No valida la cadena del certificado contra la CA del BCCR, ni su vigencia ni su revocación.
 *
 * <p>Registro: Santuario escribe por {@code java.util.logging} (vía SLF4J o JUL, según el classpath) bajo
 * {@code org.apache.xml.security}. En WARNING puede registrar URIs y digests de las referencias que no
 * verifican, y en DEBUG el contenido canonicalizado, es decir el comprobante completo. Esta librería no toca
 * la configuración global de registro: quien la use en un servidor debe subir ese logger a ERROR u OFF.
 *
 * <p>Registra como atributos de tipo ID los {@code Id} del documento (lo necesita la resolución de
 * {@code #id}); eso no cambia el contenido del DOM. Nunca lanza: un error inesperado es un hallazgo
 * {@code FIRMA-INTEGRIDAD}.
 */
public final class VerificadorFirma {

    public static final String ID_PRESENTE = "FIRMA-PRESENTE";
    public static final String ID_INTEGRIDAD = "FIRMA-INTEGRIDAD";
    public static final String ID_XADES = "FIRMA-XADES";

    public static final String REFERENCIA_PRESENTE =
            "Anexos y Estructuras 4.4, nodo ds:Signature (p. 60) y Anexo 2 (p. 84)";
    public static final String REFERENCIA_INTEGRIDAD = "Anexos y Estructuras 4.4, Anexo 2 (pp. 84-85)";
    public static final String REFERENCIA_XADES =
            "Anexos y Estructuras 4.4, Anexo 2 (pp. 84-85) y ejemplo de firma (pp. 86-88)";

    public static final String NAMESPACE_DS = "http://www.w3.org/2000/09/xmldsig#";

    /** Firmas como hijos directos de la raíz: el {@code maxOccurs="5"} de {@code ds:Signature} en los XSD 4.4. */
    static final int MAX_FIRMAS = 5;
    static final int MAX_REFERENCIAS = 5;
    static final int MAX_TRANSFORMACIONES = 3;
    static final int MAX_CERTIFICADOS = 10;
    /** Un certificado real ocupa unos 2 KB en base64; el tope evita decodificar textos enormes. */
    static final int MAX_LARGO_CERTIFICADO = 64 * 1024;
    private static final int LARGO_MAXIMO_VALOR = 80;
    /** Largo máximo de una URI {@code #id}: los Id reales tienen unas decenas de caracteres. */
    static final int MAX_LARGO_URI = 128;

    static final String C14N = "http://www.w3.org/TR/2001/REC-xml-c14n-20010315";
    static final String C14N_COMENTARIOS = C14N + "#WithComments";
    static final String EXC_C14N = "http://www.w3.org/2001/10/xml-exc-c14n#";
    static final String EXC_C14N_COMENTARIOS = EXC_C14N + "WithComments";
    static final String ENVELOPED = "http://www.w3.org/2000/09/xmldsig#enveloped-signature";
    static final String XPATH = "http://www.w3.org/TR/1999/REC-xpath-19991116";
    /** La única expresión XPath aceptada: la del ejemplo de firma del Anexo 2 (p. 86). */
    static final String EXPRESION_XPATH = "not(ancestor-or-self::ds:Signature)";
    static final String RSA_SHA256 = "http://www.w3.org/2001/04/xmldsig-more#rsa-sha256";
    static final String RSA_SHA512 = "http://www.w3.org/2001/04/xmldsig-more#rsa-sha512";
    static final String SHA256 = "http://www.w3.org/2001/04/xmlenc#sha256";
    static final String SHA512 = "http://www.w3.org/2001/04/xmlenc#sha512";
    static final String SHA1 = "http://www.w3.org/2000/09/xmldsig#sha1";

    private static final Set<String> CANONICALIZACIONES = Set.of(C14N, C14N_COMENTARIOS, EXC_C14N, EXC_C14N_COMENTARIOS);
    private static final Map<String, String> FIRMAS = Map.of(RSA_SHA256, "SHA256withRSA", RSA_SHA512, "SHA512withRSA");
    private static final Set<String> DIGESTS = Set.of(SHA256, SHA512);
    /**
     * Digest del certificado en {@code xades:CertDigest}. Se acepta SHA-1 además de SHA-256 y SHA-512 porque
     * el ejemplo de firma del Anexo 2 (p. 88) lo usa ahí; no es el digest de la firma ni de las referencias.
     */
    private static final Map<String, String> DIGESTS_CERTIFICADO =
            Map.of(SHA1, "SHA-1", SHA256, "SHA-256", SHA512, "SHA-512");
    private static final Set<Integer> BITS_PERMITIDOS = Set.of(2048, 4096);
    private static final Pattern URI_FRAGMENTO = Pattern.compile("#[A-Za-z_][A-Za-z0-9._-]*");
    private static final Pattern ESPACIOS = Pattern.compile("\\s+");
    /** Namespaces que pueden aparecer dentro de una firma de la raíz. */
    private static final Set<String> NAMESPACES_DE_FIRMA = Set.of(NAMESPACE_DS, PoliticaFirma.NAMESPACE_XADES,
            "http://uri.etsi.org/01903/v1.4.1#", "http://www.w3.org/2009/xmldsig11#", EXC_C14N);

    static {
        Init.init();
    }

    private VerificadorFirma() {}

    /** Verifica las firmas del documento. Nunca lanza. */
    public static VerificacionFirma verificar(Document documento, MapaLineas mapa) {
        Verificacion v = new Verificacion(documento, mapa);
        try {
            return v.ejecutar();
        } catch (RuntimeException e) {
            // Falla cerrada: si algo inesperado impide verificar, la firma no se da por buena.
            v.hallazgos.add(v.integridad("noVerificable", v.raiz, e.getClass().getSimpleName()));
            return new VerificacionFirma(v.firmas.size(), null, v.hallazgos);
        }
    }

    /** Si hay algún {@code ds:Signature} en el documento, en cualquier lugar. */
    public static boolean hayFirmas(Document documento) {
        return documento.getElementsByTagNameNS(NAMESPACE_DS, "Signature").getLength() > 0;
    }

    /** Hijos directos {@code ds:Signature} del elemento: las firmas del comprobante. */
    public static List<Element> firmasDe(Element raiz) {
        return hijos(raiz, NAMESPACE_DS, "Signature");
    }

    /** Estado de una verificación. No es seguro entre hilos: se crea uno por llamada. */
    private static final class Verificacion {

        private final MapaLineas mapa;
        private final Element raiz;
        private final List<Element> firmas;
        private final List<Hallazgo> hallazgos = new ArrayList<>();
        private final Map<String, Element> ids = new HashMap<>();
        private final Set<String> duplicados = new LinkedHashSet<>();
        /** Referencias con URI vacía que usan el filtro XPath del Anexo: su digest se calcula aparte. */
        private final Set<Element> conFiltroDelAnexo = new HashSet<>();
        private final Document documento;

        Verificacion(Document documento, MapaLineas mapa) {
            this.documento = documento;
            this.mapa = mapa;
            this.raiz = documento.getDocumentElement();
            this.firmas = firmasDe(raiz);
        }

        VerificacionFirma ejecutar() {
            if (firmas.isEmpty()) {
                hallazgos.add(Mensajes.hallazgo(ID_PRESENTE, Severidad.ERROR, mapa.ubicacion(raiz), REFERENCIA_PRESENTE));
                recorrer(false); // una firma fuera de lugar también se reporta
                return new VerificacionFirma(0, null, hallazgos);
            }
            if (firmas.size() > MAX_FIRMAS) {
                hallazgos.add(integridad("demasiadasFirmas", raiz, String.valueOf(firmas.size()),
                        String.valueOf(MAX_FIRMAS)));
                return new VerificacionFirma(firmas.size(), null, hallazgos);
            }
            recorrer(true);
            X509Certificate certificadoEmisor = null;
            for (int i = 0; i < firmas.size(); i++) {
                X509Certificate c = verificarIntegridad(firmas.get(i));
                if (i == 0) {
                    certificadoEmisor = c;
                }
            }
            verificarXades(firmas.get(0), certificadoEmisor);
            return new VerificacionFirma(firmas.size(), certificadoEmisor, hallazgos);
        }

        // ------------------------------------------------------------------ Ids

        /**
         * Recorre el documento una vez, sin recursión. Anota las firmas fuera de lugar y el contenido ajeno
         * dentro de las firmas de la raíz (un hallazgo de cada tipo, como mucho) y, si {@code conIds}, registra
         * los Id y anota los repetidos.
         */
        private void recorrer(boolean conIds) {
            Deque<Element> pendientes = new ArrayDeque<>();
            Deque<Boolean> enFirma = new ArrayDeque<>();
            pendientes.push(raiz);
            enFirma.push(false);
            boolean fueraDeLugar = false;
            boolean contenidoAjeno = false;
            while (!pendientes.isEmpty()) {
                Element e = pendientes.pop();
                boolean dentro = enFirma.pop();
                if (!dentro && es(e, NAMESPACE_DS, "Signature")) {
                    if (e.getParentNode() == raiz) {
                        dentro = true;
                    } else if (!fueraDeLugar) {
                        hallazgos.add(integridad("firmaFueraDeLugar", e));
                        fueraDeLugar = true;
                    }
                } else if (dentro && !contenidoAjeno
                        && (e.getNamespaceURI() == null || !NAMESPACES_DE_FIRMA.contains(e.getNamespaceURI()))) {
                    hallazgos.add(integridad("contenidoEnFirma", e, corto(e.getLocalName() == null ? e.getTagName() : e.getLocalName())));
                    contenidoAjeno = true;
                }
                if (conIds) {
                    registrarIds(e);
                }
                for (Node n = e.getLastChild(); n != null; n = n.getPreviousSibling()) {
                    if (n instanceof Element hijo) {
                        pendientes.push(hijo);
                        enFirma.push(dentro);
                    }
                }
            }
        }

        private void registrarIds(Element e) {
            NamedNodeMap atributos = e.getAttributes();
            for (int i = 0; i < atributos.getLength(); i++) {
                Attr a = (Attr) atributos.item(i);
                if (a.getNamespaceURI() == null && esNombreDeId(a.getLocalName() != null ? a.getLocalName() : a.getName())) {
                    if (ids.putIfAbsent(a.getValue(), e) != null) {
                        if (duplicados.add(a.getValue())) {
                            hallazgos.add(integridad("idDuplicado", e, corto(a.getValue())));
                        }
                    } else {
                        e.setIdAttributeNode(a, true);
                    }
                }
            }
        }

        private static boolean esNombreDeId(String nombre) {
            return nombre.equals("Id") || nombre.equals("ID") || nombre.equals("id");
        }

        // ------------------------------------------------------------ Integridad

        /** Devuelve el certificado con el que verificó el valor de la firma, o nulo. */
        private X509Certificate verificarIntegridad(Element firma) {
            int antes = hallazgos.size();
            Element signedInfo = primerHijo(firma);
            if (signedInfo == null || !es(signedInfo, NAMESPACE_DS, "SignedInfo")) {
                hallazgos.add(integridad("estructura", firma));
                return null;
            }
            revisarAlgoritmos(signedInfo);
            revisarReferencias(firma, signedInfo);
            List<X509Certificate> certificados = certificados(firma);
            if (hallazgos.size() > antes || !duplicados.isEmpty() || certificados.isEmpty()) {
                return null; // no se toca la criptografía con una estructura que no pasa la lista cerrada
            }
            return verificarCriptografia(firma, certificados);
        }

        private void revisarAlgoritmos(Element signedInfo) {
            Element c14n = hijo(signedInfo, NAMESPACE_DS, "CanonicalizationMethod");
            String algoritmoC14n = c14n == null ? "" : c14n.getAttribute("Algorithm");
            if (!CANONICALIZACIONES.contains(algoritmoC14n)) {
                hallazgos.add(integridad("canonicalizacion", c14n == null ? signedInfo : c14n, corto(algoritmoC14n)));
            }
            Element metodo = hijo(signedInfo, NAMESPACE_DS, "SignatureMethod");
            String algoritmoFirma = metodo == null ? "" : metodo.getAttribute("Algorithm");
            if (!FIRMAS.containsKey(algoritmoFirma) || (metodo != null && primerHijo(metodo) != null)) {
                hallazgos.add(integridad("algoritmoFirma", metodo == null ? signedInfo : metodo, corto(algoritmoFirma)));
            }
        }

        private void revisarReferencias(Element firma, Element signedInfo) {
            List<Element> referencias = hijos(signedInfo, NAMESPACE_DS, "Reference");
            if (referencias.isEmpty() || referencias.size() > MAX_REFERENCIAS) {
                hallazgos.add(integridad("cantidadReferencias", signedInfo, String.valueOf(referencias.size()),
                        String.valueOf(MAX_REFERENCIAS)));
                return;
            }
            int alDocumento = 0;
            boolean documentoExcluyeFirma = false;
            for (Element ref : referencias) {
                Element digest = hijo(ref, NAMESPACE_DS, "DigestMethod");
                String algoritmo = digest == null ? "" : digest.getAttribute("Algorithm");
                if (!DIGESTS.contains(algoritmo)) {
                    hallazgos.add(integridad("algoritmoDigest", digest == null ? ref : digest, corto(algoritmo)));
                }
                String uri = ref.hasAttribute("URI") ? ref.getAttribute("URI") : null;
                boolean excluyeFirma = revisarTransformaciones(ref, "".equals(uri));
                if ("".equals(uri) && excluyeFirma && esFiltroDelAnexo(primeraTransformacion(ref))) {
                    conFiltroDelAnexo.add(ref);
                }
                if ("".equals(uri)) {
                    alDocumento++;
                    documentoExcluyeFirma = excluyeFirma;
                } else if (uri != null && uri.length() <= MAX_LARGO_URI && URI_FRAGMENTO.matcher(uri).matches()) {
                    Element destino = ids.get(uri.substring(1));
                    if (destino == null) {
                        hallazgos.add(integridad("idInexistente", ref, corto(uri)));
                    } else if (!esDescendiente(destino, firma)) {
                        hallazgos.add(integridad("referenciaFuera", ref, corto(uri)));
                    }
                } else {
                    hallazgos.add(integridad("uri", ref, uri == null ? "(sin URI)" : corto(uri)));
                }
            }
            if (alDocumento != 1 || !documentoExcluyeFirma) {
                hallazgos.add(integridad("referenciaDocumento", signedInfo, String.valueOf(alDocumento)));
            }
        }

        /** Revisa la lista cerrada de transformaciones. Devuelve si alguna excluye la firma del digest. */
        private boolean revisarTransformaciones(Element ref, boolean alDocumento) {
            Element contenedor = hijo(ref, NAMESPACE_DS, "Transforms");
            if (contenedor == null) {
                return false;
            }
            List<Element> transformaciones = hijos(contenedor, NAMESPACE_DS, "Transform");
            if (transformaciones.size() > MAX_TRANSFORMACIONES) {
                hallazgos.add(integridad("demasiadasTransformaciones", contenedor,
                        String.valueOf(transformaciones.size()), String.valueOf(MAX_TRANSFORMACIONES)));
                return false;
            }
            boolean excluye = false;
            boolean filtro = false;
            for (int i = 0; i < transformaciones.size(); i++) {
                Element t = transformaciones.get(i);
                String algoritmo = t.getAttribute("Algorithm");
                boolean ultima = i == transformaciones.size() - 1;
                if (ENVELOPED.equals(algoritmo) && primerHijo(t) == null) {
                    excluye = true;
                } else if (XPATH.equals(algoritmo) && alDocumento && i == 0 && esFiltroDelAnexo(t)) {
                    excluye = true;
                    filtro = true;
                } else if (!CANONICALIZACIONES.contains(algoritmo) || !soloPrefijosInclusivos(t, algoritmo)
                        || (filtro && !ultima)) {
                    // Tras el filtro del Anexo, la canonicalización solo puede ir al final: es lo que el
                    // cálculo directo de ese digest sabe reproducir.
                    hallazgos.add(integridad("transformacion", t, corto(algoritmo)));
                }
            }
            return excluye;
        }

        private static Element primeraTransformacion(Element ref) {
            Element contenedor = hijo(ref, NAMESPACE_DS, "Transforms");
            return contenedor == null ? null : hijo(contenedor, NAMESPACE_DS, "Transform");
        }

        /** El filtro XPath del ejemplo del Anexo 2: un único ds:XPath, con la expresión exacta y ds ligado al namespace de la firma. */
        private static boolean esFiltroDelAnexo(Element transformacion) {
            if (transformacion == null || !XPATH.equals(transformacion.getAttribute("Algorithm"))) {
                return false;
            }
            List<Element> hijos = hijosElemento(transformacion);
            if (hijos.size() != 1 || !es(hijos.get(0), NAMESPACE_DS, "XPath")) {
                return false;
            }
            Element xpath = hijos.get(0);
            return EXPRESION_XPATH.equals(xpath.getTextContent().strip())
                    && NAMESPACE_DS.equals(xpath.lookupNamespaceURI("ds"));
        }

        /** Las canonicalizaciones no llevan hijos, salva exc-c14n con su lista de prefijos inclusivos. */
        private static boolean soloPrefijosInclusivos(Element t, String algoritmo) {
            List<Element> hijos = hijosElemento(t);
            if (hijos.isEmpty()) {
                return true;
            }
            boolean exclusiva = EXC_C14N.equals(algoritmo) || EXC_C14N_COMENTARIOS.equals(algoritmo);
            return exclusiva && hijos.size() == 1 && EXC_C14N.equals(hijos.get(0).getNamespaceURI())
                    && "InclusiveNamespaces".equals(hijos.get(0).getLocalName());
        }

        private List<X509Certificate> certificados(Element firma) {
            List<Element> nodos = new ArrayList<>();
            Element keyInfo = hijo(firma, NAMESPACE_DS, "KeyInfo");
            if (keyInfo != null) {
                for (Element datos : hijos(keyInfo, NAMESPACE_DS, "X509Data")) {
                    nodos.addAll(hijos(datos, NAMESPACE_DS, "X509Certificate"));
                }
            }
            if (nodos.isEmpty()) {
                hallazgos.add(integridad("sinCertificado", keyInfo == null ? firma : keyInfo));
                return List.of();
            }
            List<X509Certificate> certificados = new ArrayList<>();
            for (Element nodo : nodos.subList(0, Math.min(nodos.size(), MAX_CERTIFICADOS))) {
                X509Certificate c = leerCertificado(nodo.getTextContent());
                if (c == null) {
                    hallazgos.add(integridad("certificadoIlegible", nodo));
                    return List.of();
                }
                certificados.add(c);
            }
            return certificados;
        }

        private X509Certificate verificarCriptografia(Element firma, List<X509Certificate> certificados) {
            // Solo se prueban llaves RSA de 2048 o 4096 bits: una llave enorme haría cara cada verificación.
            List<X509Certificate> utiles = certificados.stream().filter(c -> bitsRsa(c) > 0).toList();
            if (utiles.isEmpty()) {
                int bits = certificados.stream().mapToInt(VerificadorFirma::largoRsa).filter(b -> b > 0).findFirst().orElse(0);
                hallazgos.add(bits > 0 ? integridad("llave", firma, String.valueOf(bits)) : integridad("llaveNoRsa", firma));
                return null;
            }
            try {
                XMLSignature xmlSignature = new XMLSignature(firma, "", true);
                SignedInfo signedInfo = xmlSignature.getSignedInfo();
                byte[] firmado = signedInfo.getCanonicalizedOctetStream();
                byte[] valor = xmlSignature.getSignatureValue();
                String algoritmo = FIRMAS.get(signedInfo.getSignatureMethodURI());
                Element elementoValor = hijo(firma, NAMESPACE_DS, "SignatureValue");

                X509Certificate firmante = null;
                for (X509Certificate c : utiles) {
                    if (verificaValor(algoritmo, c.getPublicKey(), firmado, valor)) {
                        firmante = c;
                        break;
                    }
                }
                if (firmante == null) {
                    hallazgos.add(integridad("valorFirma", elementoValor == null ? firma : elementoValor));
                    return null;
                }
                List<Element> referencias = hijos(primerHijo(firma), NAMESPACE_DS, "Reference");
                boolean todas = true;
                for (int i = 0; i < referencias.size(); i++) {
                    Element ref = referencias.get(i);
                    boolean verifica = conFiltroDelAnexo.contains(ref)
                            ? verificaFiltroDelAnexo(documento, ref)
                            : signedInfo.item(i).verify();
                    if (!verifica) {
                        todas = false;
                        String uri = ref.getAttribute("URI");
                        hallazgos.add(uri.isEmpty()
                                ? integridad("documentoModificado", ref)
                                : integridad("referenciaModificada", ref, corto(uri)));
                    }
                }
                return todas ? firmante : null;
            } catch (Exception e) {
                // Nunca se copia el mensaje de la excepción: puede traer datos del XML.
                hallazgos.add(integridad("noVerificable", firma, e.getClass().getSimpleName()));
                return null;
            }
        }

        private static boolean verificaValor(String algoritmo, PublicKey llave, byte[] firmado, byte[] valor) {
            try {
                Signature s = Signature.getInstance(algoritmo);
                s.initVerify(llave);
                s.update(firmado);
                return s.verify(valor);
            } catch (java.security.GeneralSecurityException e) {
                return false; // valor mal formado o de otro largo: no verifica con esta llave
            }
        }

        private static X509Certificate leerCertificado(String base64) {
            if (base64.length() > MAX_LARGO_CERTIFICADO) {
                return null;
            }
            try {
                byte[] der = Base64.getMimeDecoder().decode(base64);
                return (X509Certificate) CertificateFactory.getInstance("X.509")
                        .generateCertificate(new ByteArrayInputStream(der));
            } catch (Exception e) {
                return null;
            }
        }

        // ---------------------------------------------------------------- XAdES

        private void verificarXades(Element firma, X509Certificate firmante) {
            String idFirma = firma.getAttribute("Id");
            if (idFirma.isEmpty()) {
                hallazgos.add(xades("sinId", firma));
            }
            List<Element> propiedades = new ArrayList<>();
            for (Element objeto : hijos(firma, NAMESPACE_DS, "Object")) {
                propiedades.addAll(hijos(objeto, PoliticaFirma.NAMESPACE_XADES, "QualifyingProperties"));
            }
            if (propiedades.size() != 1) {
                hallazgos.add(xades(propiedades.isEmpty() ? "sinPropiedades" : "variasPropiedades", firma));
                return;
            }
            Element qp = propiedades.get(0);
            if (!idFirma.isEmpty() && !("#" + idFirma).equals(qp.getAttribute("Target"))) {
                hallazgos.add(xades("target", qp, corto(qp.getAttribute("Target")), corto("#" + idFirma)));
            }
            Element sp = hijo(qp, PoliticaFirma.NAMESPACE_XADES, "SignedProperties");
            if (sp == null || sp.getAttribute("Id").isEmpty()) {
                hallazgos.add(xades("sinSignedProperties", sp == null ? qp : sp));
                return;
            }
            revisarReferenciaPropiedades(firma, sp);
            Element ssp = hijo(sp, PoliticaFirma.NAMESPACE_XADES, "SignedSignatureProperties");
            Element ubicacion = ssp == null ? sp : ssp;
            revisarFechaFirma(ssp == null ? null : hijo(ssp, PoliticaFirma.NAMESPACE_XADES, "SigningTime"), ubicacion);
            revisarCertificadoFirmante(ssp == null ? null : hijo(ssp, PoliticaFirma.NAMESPACE_XADES, "SigningCertificate"),
                    ubicacion, firmante);
            revisarPolitica(ssp == null ? null : hijo(ssp, PoliticaFirma.NAMESPACE_XADES, "SignaturePolicyIdentifier"),
                    ubicacion);
        }

        private void revisarReferenciaPropiedades(Element firma, Element sp) {
            Element signedInfo = primerHijo(firma);
            List<Element> aPropiedades = new ArrayList<>();
            if (signedInfo != null && es(signedInfo, NAMESPACE_DS, "SignedInfo")) {
                for (Element ref : hijos(signedInfo, NAMESPACE_DS, "Reference")) {
                    if (PoliticaFirma.TIPO_SIGNED_PROPERTIES.equals(ref.getAttribute("Type"))) {
                        aPropiedades.add(ref);
                    }
                }
            }
            String esperada = "#" + sp.getAttribute("Id");
            if (aPropiedades.size() != 1 || !esperada.equals(aPropiedades.get(0).getAttribute("URI"))) {
                hallazgos.add(xades("referenciaPropiedades", signedInfo == null ? firma : signedInfo, corto(esperada)));
            }
        }

        private void revisarFechaFirma(Element fecha, Element ubicacion) {
            if (fecha == null) {
                hallazgos.add(xades("sinFechaFirma", ubicacion));
                return;
            }
            String texto = fecha.getTextContent().strip();
            try {
                if (texto.length() > 64) {
                    throw new IllegalArgumentException();
                }
                DatatypeFactory.newDefaultInstance().newXMLGregorianCalendar(texto);
            } catch (IllegalArgumentException e) {
                hallazgos.add(xades("fechaFirma", fecha, corto(texto)));
            }
        }

        private void revisarCertificadoFirmante(Element signingCertificate, Element ubicacion, X509Certificate firmante) {
            if (signingCertificate == null) {
                hallazgos.add(xades("sinCertificadoFirmante", ubicacion));
                return;
            }
            if (firmante == null) {
                return; // sin certificado verificado no hay contra qué comparar; FIRMA-INTEGRIDAD ya lo reporta
            }
            List<Element> certs = hijos(signingCertificate, PoliticaFirma.NAMESPACE_XADES, "Cert");
            for (Element cert : certs.subList(0, Math.min(certs.size(), MAX_CERTIFICADOS))) {
                if (coincideDigest(cert, firmante)) {
                    Element serie = hijo(hijo(cert, PoliticaFirma.NAMESPACE_XADES, "IssuerSerial"),
                            NAMESPACE_DS, "X509SerialNumber");
                    if (serie != null && !mismaSerie(serie.getTextContent(), firmante.getSerialNumber())) {
                        hallazgos.add(xades("serie", serie));
                    }
                    return;
                }
            }
            hallazgos.add(xades("certificadoFirmante", signingCertificate));
        }

        private static boolean coincideDigest(Element cert, X509Certificate firmante) {
            Element certDigest = hijo(cert, PoliticaFirma.NAMESPACE_XADES, "CertDigest");
            Element metodo = hijo(certDigest, NAMESPACE_DS, "DigestMethod");
            Element valor = hijo(certDigest, NAMESPACE_DS, "DigestValue");
            if (metodo == null || valor == null) {
                return false;
            }
            String algoritmo = DIGESTS_CERTIFICADO.get(metodo.getAttribute("Algorithm"));
            if (algoritmo == null || valor.getTextContent().length() > 1024) {
                return false;
            }
            try {
                byte[] esperado = MessageDigest.getInstance(algoritmo).digest(firmante.getEncoded());
                byte[] declarado = Base64.getMimeDecoder().decode(valor.getTextContent());
                return MessageDigest.isEqual(esperado, declarado);
            } catch (NoSuchAlgorithmException | java.security.cert.CertificateEncodingException
                     | IllegalArgumentException e) {
                return false;
            }
        }

        private static boolean mismaSerie(String texto, BigInteger serie) {
            String limpio = texto.strip();
            try {
                return limpio.length() <= 100 && new BigInteger(limpio).equals(serie);
            } catch (NumberFormatException e) {
                return false;
            }
        }

        private void revisarPolitica(Element identificador, Element ubicacion) {
            String x = PoliticaFirma.NAMESPACE_XADES;
            Element politica = hijo(identificador, x, "SignaturePolicyId");
            if (politica == null) {
                hallazgos.add(xades("sinPolitica", identificador == null ? ubicacion : identificador));
                return;
            }
            Element id = hijo(hijo(politica, x, "SigPolicyId"), x, "Identifier");
            String valorId = id == null ? "" : id.getTextContent().strip();
            if (!PoliticaFirma.IDENTIFICADOR.equals(valorId)) {
                hallazgos.add(xades("politicaIdentificador", id == null ? politica : id, corto(valorId)));
            }
            Element hash = hijo(politica, x, "SigPolicyHash");
            Element metodo = hijo(hash, NAMESPACE_DS, "DigestMethod");
            Element valor = hijo(hash, NAMESPACE_DS, "DigestValue");
            boolean correcto = metodo != null && valor != null
                    && PoliticaFirma.ALGORITMO_HASH.equals(metodo.getAttribute("Algorithm"))
                    && PoliticaFirma.HASH.equals(ESPACIOS.matcher(valor.getTextContent()).replaceAll(""));
            if (!correcto) {
                hallazgos.add(xades("politicaHash", hash == null ? politica : hash));
            }
        }

        // ------------------------------------------------------------ Hallazgos

        Hallazgo integridad(String variante, Element elemento, Object... argumentos) {
            return Mensajes.hallazgoVariante(ID_INTEGRIDAD, variante, Severidad.ERROR, mapa.ubicacion(elemento),
                    REFERENCIA_INTEGRIDAD, argumentos);
        }

        private Hallazgo xades(String variante, Element elemento, Object... argumentos) {
            return Mensajes.hallazgoVariante(ID_XADES, variante, Severidad.ERROR, mapa.ubicacion(elemento),
                    REFERENCIA_XADES, argumentos);
        }
    }

    // ------------------------------------------------------- Filtro del Anexo

    /** Bits de la llave RSA si está permitida (2048 o 4096); 0 si no. */
    private static int bitsRsa(X509Certificate c) {
        int bits = largoRsa(c);
        return BITS_PERMITIDOS.contains(bits) ? bits : 0;
    }

    /** Bits de la llave si es RSA; 0 si no lo es. */
    private static int largoRsa(X509Certificate c) {
        return c.getPublicKey() instanceof RSAPublicKey k ? k.getModulus().bitLength() : 0;
    }

    private static boolean verificaFiltroDelAnexo(Document documento, Element referencia) throws Exception {
        Element valor = hijo(referencia, NAMESPACE_DS, "DigestValue");
        if (valor == null) {
            return false;
        }
        byte[] esperado;
        try {
            esperado = Base64.getMimeDecoder().decode(valor.getTextContent());
        } catch (IllegalArgumentException e) {
            return false;
        }
        return MessageDigest.isEqual(digestDelFiltroDelAnexo(documento, referencia), esperado);
    }

    /**
     * Digest de una referencia {@code URI=""} cuya primera transformación es el filtro XPath del Anexo, sin
     * evaluar el XPath: el conjunto de nodos que deja {@code not(ancestor-or-self::ds:Signature)} sobre el
     * documento sin comentarios es el documento sin ningún {@code ds:Signature} ni nada de lo que contienen.
     * Se canonicaliza una copia así, con la canonicalización de la referencia (sin comentarios, porque
     * {@code URI=""} ya los excluye) o C14N 20010315 si no trae ninguna, y se calcula el digest.
     */
    static byte[] digestDelFiltroDelAnexo(Document documento, Element referencia) throws Exception {
        Element metodo = hijo(referencia, NAMESPACE_DS, "DigestMethod");
        String jca = SHA512.equals(metodo == null ? "" : metodo.getAttribute("Algorithm")) ? "SHA-512" : "SHA-256";
        String canonicalizacion = C14N;
        String prefijos = null;
        Element contenedor = hijo(referencia, NAMESPACE_DS, "Transforms");
        for (Element t : contenedor == null ? List.<Element>of() : hijos(contenedor, NAMESPACE_DS, "Transform")) {
            String algoritmo = t.getAttribute("Algorithm");
            if (CANONICALIZACIONES.contains(algoritmo)) {
                canonicalizacion = algoritmo.startsWith(EXC_C14N) ? EXC_C14N : C14N;
                Element inclusivos = hijo(t, EXC_C14N, "InclusiveNamespaces");
                prefijos = inclusivos == null ? null : inclusivos.getAttribute("PrefixList");
            }
        }
        Document copia = (Document) documento.cloneNode(true);
        for (Element firma : firmasEn(copia.getDocumentElement())) {
            firma.getParentNode().removeChild(firma);
        }
        MessageDigest digest = MessageDigest.getInstance(jca);
        try (OutputStream salida = new DigestOutputStream(OutputStream.nullOutputStream(), digest)) {
            Canonicalizer c = Canonicalizer.getInstance(canonicalizacion);
            if (prefijos != null && canonicalizacion.equals(EXC_C14N)) {
                c.canonicalizeSubtree(copia, prefijos, salida);
            } else {
                c.canonicalizeSubtree(copia, salida);
            }
        }
        return digest.digest();
    }

    /** Todos los {@code ds:Signature} que no están dentro de otro, sin recursión. */
    private static List<Element> firmasEn(Element raiz) {
        List<Element> firmas = new ArrayList<>();
        Deque<Element> pendientes = new ArrayDeque<>();
        pendientes.push(raiz);
        while (!pendientes.isEmpty()) {
            Element e = pendientes.pop();
            if (es(e, NAMESPACE_DS, "Signature")) {
                firmas.add(e);
                continue;
            }
            for (Node n = e.getFirstChild(); n != null; n = n.getNextSibling()) {
                if (n instanceof Element hijo) {
                    pendientes.push(hijo);
                }
            }
        }
        return firmas;
    }

    // ------------------------------------------------------------------- DOM

    private static boolean es(Element e, String namespace, String local) {
        return namespace.equals(e.getNamespaceURI()) && local.equals(e.getLocalName());
    }

    private static Element primerHijo(Element padre) {
        for (Node n = padre.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e) {
                return e;
            }
        }
        return null;
    }

    /** Primer hijo directo con ese nombre, o nulo (también si el padre es nulo). */
    private static Element hijo(Element padre, String namespace, String local) {
        if (padre == null) {
            return null;
        }
        for (Node n = padre.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e && es(e, namespace, local)) {
                return e;
            }
        }
        return null;
    }

    private static List<Element> hijos(Element padre, String namespace, String local) {
        List<Element> lista = new ArrayList<>();
        for (Node n = padre.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e && es(e, namespace, local)) {
                lista.add(e);
            }
        }
        return lista;
    }

    private static List<Element> hijosElemento(Element padre) {
        List<Element> lista = new ArrayList<>();
        for (Node n = padre.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e) {
                lista.add(e);
            }
        }
        return lista;
    }

    private static boolean esDescendiente(Element nodo, Element ancestro) {
        for (Node n = nodo; n != null; n = n.getParentNode()) {
            if (n == ancestro) {
                return true;
            }
        }
        return false;
    }

    private static String corto(String valor) {
        return valor.length() <= LARGO_MAXIMO_VALOR ? valor : valor.substring(0, LARGO_MAXIMO_VALOR) + "…";
    }
}
