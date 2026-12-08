package io.github.frandercc1234.comprobantecr.lectura;

import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import java.text.MessageFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import javax.xml.XMLConstants;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.Text;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.ext.Locator2;
import org.xml.sax.helpers.DefaultHandler;

/** Construye el DOM desde SAX y anota la posición de cada elemento en un {@link MapaLineas}. */
final class ConstructorDom extends DefaultHandler {

    /**
     * Profundidad máxima de elementos anidados. Un comprobante 4.4 real no pasa de unos 15 niveles,
     * firma XAdES incluida; 64 deja mucho margen y evita que un XML con miles de niveles agote la pila
     * de los recorridos recursivos o vuelva cuadrática la lectura.
     */
    static final int MAX_PROFUNDIDAD = 64;

    private final Document documento;
    private final MapaLineas mapa;
    private final Deque<Node> pila = new ArrayDeque<>();
    private final List<String[]> prefijosPendientes = new ArrayList<>();
    private Locator locator;
    private String codificacion;

    ConstructorDom(Document documento, MapaLineas mapa) {
        this.documento = documento;
        this.mapa = mapa;
        pila.push(documento);
    }

    @Override
    public void setDocumentLocator(Locator locator) {
        this.locator = locator;
    }

    @Override
    public void startPrefixMapping(String prefijo, String uri) {
        prefijosPendientes.add(new String[] {prefijo, uri});
    }

    @Override
    public void startElement(String uri, String local, String qName, Attributes atributos) throws SAXException {
        // La pila trae el documento más los elementos abiertos: su tamaño es la profundidad del nuevo elemento.
        if (pila.size() > MAX_PROFUNDIDAD) {
            throw new SAXParseException(
                    new MessageFormat(Mensajes.texto("XML-MAL-FORMADO.profundidad")).format(new Object[] {MAX_PROFUNDIDAD}),
                    locator);
        }
        try {
            Element e = documento.createElementNS(vacioANulo(uri), qName);
            for (String[] declaracion : prefijosPendientes) {
                String prefijo = declaracion[0];
                e.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI,
                        prefijo.isEmpty() ? "xmlns" : "xmlns:" + prefijo, declaracion[1]);
            }
            prefijosPendientes.clear();
            for (int i = 0; i < atributos.getLength(); i++) {
                e.setAttributeNS(vacioANulo(atributos.getURI(i)), atributos.getQName(i), atributos.getValue(i));
            }
            mapa.registrar(e, locator.getLineNumber(), locator.getColumnNumber());
            pila.peek().appendChild(e);
            pila.push(e);
        } catch (DOMException ex) {
            throw errorDeDom(ex);
        }
    }

    @Override
    public void endElement(String uri, String local, String qName) {
        pila.pop();
        if (pila.size() == 1) { // solo queda el documento: se cerró la raíz
            mapa.registrarCierreRaiz(locator.getLineNumber(), locator.getColumnNumber());
            if (locator instanceof Locator2 l2) {
                codificacion = l2.getEncoding();
            }
        }
    }

    /** Codificación con que el lector decodificó el documento (por ejemplo UTF-8), o nulo si no se conoce. */
    String codificacion() {
        return codificacion;
    }

    @Override
    public void characters(char[] texto, int inicio, int largo) throws SAXException {
        Node actual = pila.peek();
        if (!(actual instanceof Element)) {
            return;
        }
        try {
            // El texto contiguo (entidades predefinidas, CDATA) llega en trozos: se junta en un solo nodo.
            if (actual.getLastChild() instanceof Text previo) {
                previo.appendData(new String(texto, inicio, largo));
            } else {
                actual.appendChild(documento.createTextNode(new String(texto, inicio, largo)));
            }
        } catch (DOMException ex) {
            throw errorDeDom(ex);
        }
    }

    @Override
    public void processingInstruction(String destino, String datos) throws SAXException {
        try {
            pila.peek().appendChild(documento.createProcessingInstruction(destino, datos));
        } catch (DOMException ex) {
            throw errorDeDom(ex);
        }
    }

    /** El DOM rechaza algunos nombres que SAX acepta (por ejemplo en XML 1.1): se informa como error de lectura. */
    private SAXParseException errorDeDom(DOMException e) {
        // El mensaje del DOMException sale en el idioma de la JVM: se usa un texto propio.
        return new SAXParseException(Mensajes.texto("XML-MAL-FORMADO.nombreInvalido"), locator, e);
    }

    private static String vacioANulo(String s) {
        return s == null || s.isEmpty() ? null : s;
    }
}
