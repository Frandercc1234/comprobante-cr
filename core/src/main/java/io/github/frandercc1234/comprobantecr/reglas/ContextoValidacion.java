package io.github.frandercc1234.comprobantecr.reglas;

import io.github.frandercc1234.comprobantecr.lectura.MapaLineas;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactoryConfigurationException;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Lo que una regla necesita para evaluar: el documento, el tipo detectado, las posiciones y las opciones.
 *
 * <p>En las expresiones XPath, el prefijo {@code fe} es el namespace del comprobante (el del tipo
 * detectado) y {@code ds} es el de la firma XML. Ejemplo: {@code /fe:FacturaElectronica/fe:Clave}.
 *
 * <p>Los helpers nunca lanzan porque un nodo no exista: devuelven vacío. Una expresión mal escrita sí
 * lanza {@link IllegalArgumentException}, porque es un error de programación de la regla.
 *
 * <p>No es seguro entre hilos: se crea uno por validación.
 */
public final class ContextoValidacion {

    public static final String PREFIJO_COMPROBANTE = "fe";
    public static final String PREFIJO_FIRMA = "ds";
    public static final String NAMESPACE_FIRMA = "http://www.w3.org/2000/09/xmldsig#";

    private final Document documento;
    private final TipoComprobante tipo;
    private final MapaLineas mapa;
    private final OpcionesValidacion opciones;
    private XPath xpath;
    private final Map<Class<?>, Object> calculados = new HashMap<>();

    public ContextoValidacion(Document documento, TipoComprobante tipo, MapaLineas mapa,
                              OpcionesValidacion opciones) {
        this.documento = Objects.requireNonNull(documento, "documento");
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.mapa = Objects.requireNonNull(mapa, "mapa");
        this.opciones = Objects.requireNonNull(opciones, "opciones");
    }

    public Document documento() { return documento; }

    public TipoComprobante tipo() { return tipo; }

    public MapaLineas mapa() { return mapa; }

    public OpcionesValidacion opciones() { return opciones; }

    /**
     * Devuelve el dato de ese tipo calculado una sola vez en esta validación. Sirve para que varias reglas
     * compartan un cálculo caro (por ejemplo, la verificación de la firma) sin guardar estado en la regla.
     * El cálculo no debe lanzar: si lanza, no se guarda y la regla que lo pidió sale como {@code INTERNO}.
     */
    public <T> T unaVez(Class<T> tipo, Supplier<T> calculo) {
        Object valor = calculados.get(tipo);
        if (valor == null) {
            valor = Objects.requireNonNull(calculo.get(), "calculo");
            calculados.put(tipo, valor);
        }
        return tipo.cast(valor);
    }

    public Element raiz() {
        return documento.getDocumentElement();
    }

    /** Elementos que devuelve la expresión, en orden del documento. Lista vacía si no hay ninguno. */
    public List<Element> elementos(String expresion) {
        NodeList nodos = evaluar(expresion);
        List<Element> elementos = new ArrayList<>();
        for (int i = 0; i < nodos.getLength(); i++) {
            if (nodos.item(i) instanceof Element e) {
                elementos.add(e);
            }
        }
        return elementos;
    }

    /** Primer elemento que devuelve la expresión, o vacío. */
    public Optional<Element> elemento(String expresion) {
        return elementos(expresion).stream().findFirst();
    }

    /** Texto sin espacios en los extremos del primer elemento que devuelve la expresión, o vacío si no existe. */
    public Optional<String> texto(String expresion) {
        return elemento(expresion).map(e -> e.getTextContent().trim());
    }

    /**
     * Elementos que se alcanzan bajando desde {@code desde} por hijos directos con esos nombres, en el
     * namespace del comprobante y en orden del documento. Recorre el DOM sin XPath: se puede usar dentro
     * de bucles por línea sin que el costo crezca con el tamaño de todo el documento.
     */
    public List<Element> camino(Element desde, String... nombres) {
        List<Element> actuales = List.of(desde);
        for (String nombre : nombres) {
            List<Element> siguientes = new ArrayList<>();
            for (Element padre : actuales) {
                for (Node n = padre.getFirstChild(); n != null; n = n.getNextSibling()) {
                    if (esDelComprobante(n, nombre)) {
                        siguientes.add((Element) n);
                    }
                }
            }
            actuales = siguientes;
        }
        return actuales;
    }

    /** Como {@link #camino(Element, String...)}, desde el elemento raíz. */
    public List<Element> camino(String... nombres) {
        return camino(raiz(), nombres);
    }

    /** Primer hijo directo con ese nombre, o vacío. */
    public Optional<Element> hijo(Element padre, String nombre) {
        for (Node n = padre.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (esDelComprobante(n, nombre)) {
                return Optional.of((Element) n);
            }
        }
        return Optional.empty();
    }

    private boolean esDelComprobante(Node n, String nombre) {
        return n instanceof Element && nombre.equals(n.getLocalName()) && tipo.namespace().equals(n.getNamespaceURI());
    }

    /** Línea, columna y XPath simple del elemento, para armar un hallazgo. */
    public Ubicacion ubicacion(Element elemento) {
        return mapa.ubicacion(elemento);
    }

    /** Ubicación del primer elemento de la expresión; si no existe, la del elemento raíz. Nunca es nula. */
    public Ubicacion ubicacionDe(String expresion) {
        return ubicacion(elemento(expresion).orElseGet(this::raiz));
    }

    private NodeList evaluar(String expresion) {
        try {
            return (NodeList) xpath().evaluate(expresion, documento, XPathConstants.NODESET);
        } catch (XPathExpressionException e) {
            throw new IllegalArgumentException("Expresión XPath no válida: " + expresion, e);
        }
    }

    private XPath xpath() {
        if (xpath == null) {
            try {
                XPathFactory fabrica = XPathFactory.newInstance();
                fabrica.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                xpath = fabrica.newXPath();
            } catch (XPathFactoryConfigurationException e) {
                throw new IllegalStateException("No se pudo crear el evaluador XPath", e);
            }
            xpath.setNamespaceContext(new Prefijos(tipo.namespace()));
        }
        return xpath;
    }

    private record Prefijos(String namespaceComprobante) implements NamespaceContext {
        @Override
        public String getNamespaceURI(String prefijo) {
            if (prefijo == null) {
                throw new IllegalArgumentException("Prefijo nulo");
            }
            return switch (prefijo) {
                case PREFIJO_COMPROBANTE -> namespaceComprobante;
                case PREFIJO_FIRMA -> NAMESPACE_FIRMA;
                case XMLConstants.XML_NS_PREFIX -> XMLConstants.XML_NS_URI;
                default -> XMLConstants.NULL_NS_URI;
            };
        }

        @Override
        public String getPrefix(String namespace) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> getPrefixes(String namespace) {
            throw new UnsupportedOperationException();
        }
    }
}
