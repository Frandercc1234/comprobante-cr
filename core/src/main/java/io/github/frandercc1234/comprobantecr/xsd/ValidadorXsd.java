package io.github.frandercc1234.comprobantecr.xsd;

import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import io.github.frandercc1234.comprobantecr.lectura.MapaLineas;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import javax.xml.validation.ValidatorHandler;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.Text;
import org.xml.sax.ErrorHandler;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Valida un documento ya leído (y sin DOCTYPE) contra el esquema oficial de su tipo.
 *
 * <p>Clase interna: puede cambiar sin aviso. Use {@code Validador}.
 *
 * <p>El DOM se reproduce como eventos SAX hacia un {@link ValidatorHandler}, con un {@link Locator} que
 * informa la línea y la columna que {@link MapaLineas} guardó al leer el XML. Así el documento no se
 * vuelve a leer ni a interpretar. La posición de un error es la de la etiqueta de apertura del
 * elemento que lo causa; si el error es de contenido incompleto, es la del elemento padre.
 *
 * <p>Un {@code ValidatorHandler} no es seguro entre hilos: se crea uno por llamada. El {@link Schema} sí
 * se comparte.
 *
 * <p>El error por {@code ds:Signature} faltante no se devuelve (ADR 0004): lo reemplaza la regla
 * {@code FIRMA-PRESENTE}, que la opción "sin firma" desactiva. Se descarta solo si se cumplen las tres
 * condiciones: la raíz no tiene un {@code ds:Signature} como hijo directo, el error ocurre al cerrar la raíz
 * y es de contenido incompleto con {@code ds:Signature} entre los elementos esperados. Cualquier otro error,
 * incluido uno dentro de una firma presente o el de un elemento obligatorio que falta antes de la firma,
 * se devuelve igual.
 */
public final class ValidadorXsd {

    /** Tope de hallazgos XSD por documento, para que un XML enorme y malo no llene la memoria. */
    static final int MAX_HALLAZGOS = 100;

    private static final String NAMESPACE_FIRMA = "http://www.w3.org/2000/09/xmldsig#";
    private static final String IDIOMA_VALIDADOR = "http://apache.org/xml/properties/locale";

    private final CargadorEsquemas cargador;

    public ValidadorXsd(CargadorEsquemas cargador) {
        this.cargador = cargador;
    }

    /**
     * @throws EsquemaNoDisponibleException si no se pudo obtener el esquema oficial (no es culpa del XML)
     */
    public List<Hallazgo> validar(Lectura lectura, TipoComprobante tipo) {
        Schema esquema = cargador.esquema(tipo);
        Element raiz = lectura.documento().getDocumentElement();
        Recolector recolector = new Recolector(lectura.mapa(), raiz, !tieneFirma(raiz));
        try {
            ValidatorHandler manejador = crearManejador(esquema, recolector);
            reproducirDocumento(raiz, manejador, recolector);
        } catch (SAXException e) {
            if (!(e instanceof LimiteAlcanzado) && !(e.getException() instanceof LimiteAlcanzado)) {
                throw new IllegalStateException("Falló la validación contra el esquema oficial", e);
            }
            recolector.hallazgos.add(Mensajes.hallazgoVariante(TraductorMensajesXsd.ID, "limite",
                    Severidad.ADVERTENCIA, null, TraductorMensajesXsd.REFERENCIA, String.valueOf(MAX_HALLAZGOS)));
        }
        return recolector.hallazgos;
    }

    private static boolean tieneFirma(Element raiz) {
        for (Node n = raiz.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e && "Signature".equals(e.getLocalName())
                    && NAMESPACE_FIRMA.equals(e.getNamespaceURI())) {
                return true;
            }
        }
        return false;
    }

    private static ValidatorHandler crearManejador(Schema esquema, Recolector recolector) throws SAXException {
        ValidatorHandler v = esquema.newValidatorHandler();
        v.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        v.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        v.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        // Mensajes del validador siempre en español; igual no se depende de su texto (ver el traductor).
        v.setProperty(IDIOMA_VALIDADOR, Locale.forLanguageTag("es"));
        v.setErrorHandler(recolector);
        v.setDocumentLocator(recolector);
        return v;
    }

    private static void reproducirDocumento(Element raiz, ValidatorHandler v, Recolector recolector) throws SAXException {
        v.startDocument();
        reproducir(raiz, v, recolector);
        v.endDocument();
    }

    private static void reproducir(Element e, ValidatorHandler v, Recolector r) throws SAXException {
        r.actual = e;
        String uri = e.getNamespaceURI() == null ? "" : e.getNamespaceURI();
        String local = e.getLocalName() != null ? e.getLocalName() : e.getNodeName();
        AttributesImpl atributos = new AttributesImpl();
        NamedNodeMap mapa = e.getAttributes();
        List<String[]> prefijos = new ArrayList<>();
        for (int i = 0; i < mapa.getLength(); i++) {
            Attr a = (Attr) mapa.item(i);
            if (XMLConstants.XMLNS_ATTRIBUTE_NS_URI.equals(a.getNamespaceURI())) {
                prefijos.add(new String[] {"xmlns".equals(a.getName()) ? "" : a.getLocalName(), a.getValue()});
            } else {
                atributos.addAttribute(a.getNamespaceURI() == null ? "" : a.getNamespaceURI(),
                        a.getLocalName() != null ? a.getLocalName() : a.getName(), a.getName(), "CDATA", a.getValue());
            }
        }
        for (String[] p : prefijos) {
            v.startPrefixMapping(p[0], p[1]);
        }
        v.startElement(uri, local, e.getTagName(), atributos);
        for (Node hijo = e.getFirstChild(); hijo != null; hijo = hijo.getNextSibling()) {
            if (hijo instanceof Element ce) {
                reproducir(ce, v, r);
            } else if (hijo instanceof Text t) {
                char[] texto = t.getData().toCharArray();
                v.characters(texto, 0, texto.length);
            }
        }
        r.actual = e;
        r.cerrandoRaiz = e == r.raiz;
        v.endElement(uri, local, e.getTagName());
        r.cerrandoRaiz = false;
        for (String[] p : prefijos) {
            v.endPrefixMapping(p[0]);
        }
    }

    /** Corta la reproducción cuando se llega al tope de hallazgos. */
    private static final class LimiteAlcanzado extends SAXException {
        private static final long serialVersionUID = 1L;

        LimiteAlcanzado() {
            super("límite de hallazgos XSD", null);
        }

        @Override
        public synchronized Throwable fillInStackTrace() {
            return this;
        }
    }

    /** Recibe los errores del validador y la posición del elemento que se está reproduciendo. */
    private static final class Recolector implements ErrorHandler, Locator {

        private final MapaLineas mapa;
        private final Element raiz;
        private final boolean raizSinFirma;
        private final List<Hallazgo> hallazgos = new ArrayList<>();
        private Element actual;
        private boolean cerrandoRaiz;
        private Ubicacion ultimoError;

        Recolector(MapaLineas mapa, Element raiz, boolean raizSinFirma) {
            this.mapa = mapa;
            this.raiz = raiz;
            this.raizSinFirma = raizSinFirma;
        }

        @Override
        public void warning(SAXParseException e) {
            // Las advertencias del esquema no son errores del comprobante.
        }

        @Override
        public void error(SAXParseException e) throws SAXException {
            registrar(e);
        }

        @Override
        public void fatalError(SAXParseException e) throws SAXException {
            registrar(e);
        }

        private void registrar(SAXParseException e) throws SAXException {
            String mensaje = e.getMessage();
            if (raizSinFirma && cerrandoRaiz && TraductorMensajesXsd.esFirmaFaltante(mensaje)) {
                return; // lo reemplaza FIRMA-PRESENTE (ADR 0004)
            }
            Ubicacion ubicacion = actual == null ? null : mapa.ubicacion(actual);
            // Tras un error de valor, Xerces agrega un cvc-type.3.1.3 sobre el mismo elemento: es el mismo problema.
            boolean repetido = TraductorMensajesXsd.esRepeticionDeValor(mensaje)
                    && ultimoError != null && ultimoError.equals(ubicacion);
            if (TraductorMensajesXsd.esErrorDeValor(mensaje)) {
                ultimoError = ubicacion;
            }
            if (repetido) {
                return;
            }
            if (hallazgos.size() >= MAX_HALLAZGOS) {
                throw new LimiteAlcanzado();
            }
            hallazgos.add(TraductorMensajesXsd.traducir(mensaje, ubicacion));
        }

        // Locator: posición del elemento en reproducción, tomada de MapaLineas.
        @Override public String getPublicId() { return null; }

        @Override public String getSystemId() { return null; }

        @Override public int getLineNumber() { return actual == null ? -1 : mapa.linea(actual); }

        @Override public int getColumnNumber() { return actual == null ? -1 : mapa.columna(actual); }
    }
}
