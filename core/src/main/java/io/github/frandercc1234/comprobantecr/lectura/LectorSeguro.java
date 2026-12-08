package io.github.frandercc1234.comprobantecr.lectura;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Locale;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.ext.DefaultHandler2;

/**
 * Lee un XML con el parser endurecido que exige la sección 7 del blueprint. Nunca resuelve
 * entidades externas ni accede a la red.
 *
 * <p>Clase interna: puede cambiar sin aviso. Use {@code Validador}.
 *
 * <p>Un DOCTYPE se detecta de forma estructural: si la lectura estricta (con DOCTYPE prohibido)
 * falla, una segunda lectura sin expandir nada se detiene en el primer evento {@code startDTD}.
 * No depende del texto ni del idioma del mensaje del parser.
 *
 * <p>Un error al configurar el parser no es culpa del XML: se lanza {@link IllegalStateException}.
 */
public final class LectorSeguro {

    static final String REFERENCIA_SEGURIDAD = "Regla de seguridad de comprobante-cr (no proviene del Anexo)";
    static final String REFERENCIA_XML = "Buena formación según XML 1.0 (W3C); requisito de lectura de comprobante-cr";

    private static final String DOCTYPE_PROHIBIDO = "http://apache.org/xml/features/disallow-doctype-decl";
    private static final String ENTIDADES_GENERALES = "http://xml.org/sax/features/external-general-entities";
    private static final String ENTIDADES_PARAMETRO = "http://xml.org/sax/features/external-parameter-entities";
    private static final String CARGAR_DTD_EXTERNO = "http://apache.org/xml/features/nonvalidating/load-external-dtd";
    private static final String LEXICAL_HANDLER = "http://xml.org/sax/properties/lexical-handler";
    private static final String IDIOMA_PARSER = "http://apache.org/xml/properties/locale";

    // Se fija la implementación del JDK aunque haya otro Xerces en el classpath del usuario.
    // Las fábricas se crean una vez; los parsers (no son thread-safe) se crean en cada llamada.
    private static final SAXParserFactory FABRICA_ESTRICTA = fabricaSax(true);
    private static final SAXParserFactory FABRICA_DETECTOR = fabricaSax(false);
    private static final DocumentBuilderFactory FABRICA_DOM = fabricaDom();

    /**
     * Tamaño máximo por defecto del XML: 10 MiB. Un comprobante real pesa decenas de KB; el DOM ocupa
     * varias veces el tamaño del archivo, así que el tope evita agotar la memoria con un archivo enorme.
     */
    public static final long TAMANO_MAXIMO_POR_DEFECTO = 10L * 1024 * 1024;

    static final String REFERENCIA_TAMANO = "Límite de lectura de comprobante-cr (no proviene del Anexo)";

    private LectorSeguro() {}

    public static Lectura leer(byte[] xml) {
        return leer(xml, TAMANO_MAXIMO_POR_DEFECTO);
    }

    /** Igual que {@link #leer(byte[])}, pero rechaza (sin parsear) un XML de más de {@code maxBytes} bytes. */
    public static Lectura leer(byte[] xml, long maxBytes) {
        if (maxBytes <= 0) {
            throw new IllegalArgumentException("El tamaño máximo debe ser mayor que cero");
        }
        byte[] contenido = xml == null ? new byte[0] : xml;
        if (contenido.length > maxBytes) {
            return fallida(Mensajes.hallazgo("XML-TAMANO", Severidad.ERROR, null, REFERENCIA_TAMANO,
                    String.valueOf(contenido.length), String.valueOf(maxBytes)));
        }
        SAXParser parser = crearParser(FABRICA_ESTRICTA);
        Document documento = crearDocumentoVacio();
        MapaLineas mapa = new MapaLineas();
        try {
            ConstructorDom constructor = new ConstructorDom(documento, mapa);
            parser.parse(new ByteArrayInputStream(contenido), constructor);
            return new Lectura(documento, mapa, List.of(), constructor.codificacion());
        } catch (SAXParseException e) {
            return fallida(hayDoctype(contenido) ? doctype(e) : malFormado(ubicacion(e), e.getMessage()));
        } catch (UnsupportedEncodingException e) {
            return fallida(malFormado(null, Mensajes.texto("XML-MAL-FORMADO.codificacion")));
        } catch (SAXException | IOException e) {
            return fallida(malFormado(null, e.getMessage()));
        }
    }

    private static Lectura fallida(Hallazgo hallazgo) {
        return new Lectura(null, null, List.of(hallazgo));
    }

    private static Hallazgo doctype(SAXParseException e) {
        return Mensajes.hallazgo("XML-DOCTYPE", Severidad.ERROR, ubicacion(e), REFERENCIA_SEGURIDAD);
    }

    private static Hallazgo malFormado(Ubicacion ubicacion, String detalle) {
        return Mensajes.hallazgo("XML-MAL-FORMADO", Severidad.ERROR, ubicacion, REFERENCIA_XML,
                detalle == null ? "" : detalle);
    }

    private static Ubicacion ubicacion(SAXParseException e) {
        return new Ubicacion(null,
                e.getLineNumber() > 0 ? e.getLineNumber() : null,
                e.getColumnNumber() > 0 ? e.getColumnNumber() : null);
    }

    /** Fábrica SAX con todas las medidas del blueprint; con {@code prohibirDoctype=false} solo sirve para detectarlo. */
    private static SAXParserFactory fabricaSax(boolean prohibirDoctype) {
        try {
            SAXParserFactory f = SAXParserFactory.newDefaultInstance();
            f.setNamespaceAware(true);
            f.setXIncludeAware(false);
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            f.setFeature(DOCTYPE_PROHIBIDO, prohibirDoctype);
            f.setFeature(ENTIDADES_GENERALES, false);
            f.setFeature(ENTIDADES_PARAMETRO, false);
            f.setFeature(CARGAR_DTD_EXTERNO, false);
            return f;
        } catch (ParserConfigurationException | SAXException e) {
            throw new IllegalStateException("No se pudo configurar el parser SAX seguro", e);
        }
    }

    /** Fábrica DOM endurecida; solo se usa para crear el documento vacío que llena el lector SAX. */
    private static DocumentBuilderFactory fabricaDom() {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newDefaultInstance();
            f.setNamespaceAware(true);
            f.setXIncludeAware(false);
            f.setExpandEntityReferences(false);
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            f.setFeature(DOCTYPE_PROHIBIDO, true);
            f.setFeature(ENTIDADES_GENERALES, false);
            f.setFeature(ENTIDADES_PARAMETRO, false);
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            return f;
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException("No se pudo configurar el parser DOM seguro", e);
        }
    }

    private static SAXParser crearParser(SAXParserFactory fabrica) {
        try {
            SAXParser parser;
            synchronized (fabrica) {
                parser = fabrica.newSAXParser();
            }
            parser.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            parser.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            // El detalle del parser sale en español sin importar el idioma de la JVM.
            parser.getXMLReader().setProperty(IDIOMA_PARSER, Locale.forLanguageTag("es"));
            return parser;
        } catch (ParserConfigurationException | SAXException e) {
            throw new IllegalStateException("No se pudo crear el parser SAX seguro", e);
        }
    }

    private static Document crearDocumentoVacio() {
        try {
            synchronized (FABRICA_DOM) {
                return FABRICA_DOM.newDocumentBuilder().newDocument();
            }
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException("No se pudo crear el constructor DOM seguro", e);
        }
    }

    private static final class DoctypeEncontrado extends SAXException {
        private static final long serialVersionUID = 1L;

        DoctypeEncontrado() {
            super("DOCTYPE", null);
        }

        @Override
        public synchronized Throwable fillInStackTrace() {
            return this;
        }
    }

    /** Segunda lectura: se corta en el evento startDTD, antes de procesar el subconjunto interno. */
    private static boolean hayDoctype(byte[] contenido) {
        SAXParser parser = crearParser(FABRICA_DETECTOR);
        DefaultHandler2 detector = new DefaultHandler2() {
            @Override
            public void startDTD(String nombre, String publicId, String systemId) throws SAXException {
                throw new DoctypeEncontrado();
            }
        };
        try {
            parser.setProperty(LEXICAL_HANDLER, detector);
        } catch (SAXException e) {
            throw new IllegalStateException("No se pudo configurar el detector de DOCTYPE", e);
        }
        try {
            parser.parse(new ByteArrayInputStream(contenido), detector);
            return false;
        } catch (DoctypeEncontrado e) {
            return true;
        } catch (SAXException | IOException e) {
            return false;
        }
    }
}
