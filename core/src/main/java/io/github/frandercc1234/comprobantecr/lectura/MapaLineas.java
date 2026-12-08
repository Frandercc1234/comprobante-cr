package io.github.frandercc1234.comprobantecr.lectura;

import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.util.IdentityHashMap;
import java.util.Map;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * Línea y columna de cada elemento del documento. La posición es la que informa el lector SAX al
 * terminar de leer la etiqueta de apertura, así que en una etiqueta repartida en varias líneas
 * corresponde a la última. Por ejemplo, para {@code <bb x="1">} que empieza en la columna 3, la columna
 * informada es 13: la posición siguiente al {@code >}.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 */
public final class MapaLineas {

    private record Posicion(int linea, int columna) {}

    private final Map<Element, Posicion> posiciones = new IdentityHashMap<>();
    private Posicion cierreRaiz;

    void registrar(Element elemento, int linea, int columna) {
        posiciones.put(elemento, new Posicion(linea, columna));
    }

    void registrarCierreRaiz(int linea, int columna) {
        cierreRaiz = new Posicion(linea, columna);
    }

    /**
     * Línea de la etiqueta de cierre del elemento raíz, como la informa el lector SAX: la posición
     * siguiente al {@code >} de {@code </Raiz>}. -1 si no se conoce. La usa el firmador para insertar la
     * firma sin reescribir el resto del documento.
     */
    public int lineaCierreRaiz() {
        return cierreRaiz == null ? -1 : cierreRaiz.linea();
    }

    /** Columna de la etiqueta de cierre del elemento raíz (ver {@link #lineaCierreRaiz()}), o -1. */
    public int columnaCierreRaiz() {
        return cierreRaiz == null ? -1 : cierreRaiz.columna();
    }

    /** Línea (desde 1) del elemento, o -1 si no se conoce. */
    public int linea(Element elemento) {
        Posicion p = posiciones.get(elemento);
        return p == null ? -1 : p.linea();
    }

    /** Columna (desde 1) del elemento, o -1 si no se conoce. */
    public int columna(Element elemento) {
        Posicion p = posiciones.get(elemento);
        return p == null ? -1 : p.columna();
    }

    /** Ubicación completa con un XPath simple por nombres locales, por ejemplo /FacturaElectronica/Clave. */
    public Ubicacion ubicacion(Element elemento) {
        StringBuilder xpath = new StringBuilder();
        for (Node n = elemento; n instanceof Element e; n = n.getParentNode()) {
            xpath.insert(0, "/" + (e.getLocalName() != null ? e.getLocalName() : e.getNodeName()));
        }
        Posicion p = posiciones.get(elemento);
        return new Ubicacion(xpath.toString(), p == null ? null : p.linea(), p == null ? null : p.columna());
    }
}
