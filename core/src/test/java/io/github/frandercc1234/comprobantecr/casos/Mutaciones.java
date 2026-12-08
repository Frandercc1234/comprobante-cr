package io.github.frandercc1234.comprobantecr.casos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Altera o inserta UN nodo de un XML generado, sin tocar nada más. Trabaja sobre el texto: no vuelve a serializar el
 * documento ni recalcula clave, consecutivo o totales, así una prueba de regla rompe un campo a la vez.
 *
 * <p>Una ruta es relativa a la raíz y separa los elementos con {@code /}, por ejemplo
 * {@code Emisor/Identificacion/Numero}. Cuando un elemento se repite hay que indicar cuál con un índice desde
 * 1: {@code DetalleServicio/LineaDetalle[2]/Cantidad}. Si la ruta no identifica exactamente un elemento se
 * lanza {@link IllegalArgumentException}. Está pensado para los XML de {@link GeneradorComprobantes}
 * (sin CDATA ni {@code >} dentro de atributos).
 */
public final class Mutaciones {

    private static final Pattern ETIQUETA =
            Pattern.compile("<!--.*?-->|<\\?.*?\\?>|<(/?)([^\\s/>]+)([^>]*?)(/?)>", Pattern.DOTALL);

    private Mutaciones() {}

    /** Cambia el texto de un elemento hoja (o vacío). */
    public static String reemplazarTexto(String xml, String ruta, String nuevoTexto) {
        Elemento e = buscar(xml, ruta);
        String contenido = e.autocerrado ? "" : xml.substring(e.finApertura, e.inicioCierre);
        if (contenido.contains("<")) {
            throw new IllegalArgumentException("El elemento " + ruta + " tiene hijos; solo se reemplaza texto de hojas");
        }
        String nombre = e.nombre;
        String apertura = e.autocerrado
                ? xml.substring(e.inicio, e.finApertura - 2).stripTrailing() + ">"
                : xml.substring(e.inicio, e.finApertura);
        return xml.substring(0, e.inicio) + apertura + escapar(nuevoTexto) + "</" + nombre + ">" + xml.substring(e.fin);
    }

    /** Quita el elemento con todo su contenido y la sangría que lo precede. */
    public static String eliminar(String xml, String ruta) {
        Elemento e = buscar(xml, ruta);
        int desde = e.inicio;
        while (desde > 0 && Character.isWhitespace(xml.charAt(desde - 1))) {
            desde--;
        }
        return xml.substring(0, desde) + xml.substring(e.fin);
    }

    /** Inserta un fragmento antes del elemento, con la sangría de ese elemento. */
    public static String insertarAntes(String xml, String ruta, String fragmento) {
        Elemento e = buscar(xml, ruta);
        String sangria = sangria(xml, e.inicio);
        return xml.substring(0, e.inicio) + fragmento.replace("\n", "\n" + sangria) + "\n" + sangria
                + xml.substring(e.inicio);
    }

    /** Inserta un fragmento después del elemento, con la sangría de ese elemento. */
    public static String insertarDespues(String xml, String ruta, String fragmento) {
        Elemento e = buscar(xml, ruta);
        String sangria = sangria(xml, e.inicio);
        return xml.substring(0, e.fin) + "\n" + sangria + fragmento.replace("\n", "\n" + sangria)
                + xml.substring(e.fin);
    }

    private static String sangria(String xml, int inicio) {
        return xml.substring(xml.lastIndexOf('\n', inicio) + 1, inicio);
    }

    /** Pone o cambia un atributo del elemento. */
    public static String establecerAtributo(String xml, String ruta, String atributo, String valor) {
        Elemento e = buscar(xml, ruta);
        String apertura = xml.substring(e.inicio, e.finApertura);
        Matcher m = Pattern.compile("(\\s" + Pattern.quote(atributo) + "\\s*=\\s*)\"[^\"]*\"").matcher(apertura);
        String nueva;
        if (m.find()) {
            nueva = apertura.substring(0, m.start()) + m.group(1) + "\"" + escaparAtributo(valor) + "\""
                    + apertura.substring(m.end());
        } else {
            int cierre = apertura.length() - (e.autocerrado ? 2 : 1);
            nueva = apertura.substring(0, cierre).stripTrailing() + " " + atributo + "=\"" + escaparAtributo(valor) + "\""
                    + apertura.substring(cierre);
        }
        return xml.substring(0, e.inicio) + nueva + xml.substring(e.finApertura);
    }

    /** Texto actual de un elemento hoja, para armar mutaciones a partir del valor original. */
    public static String leerTexto(String xml, String ruta) {
        Elemento e = buscar(xml, ruta);
        if (e.autocerrado) {
            return "";
        }
        return desescapar(xml.substring(e.finApertura, e.inicioCierre));
    }

    private record Elemento(String nombre, int inicio, int finApertura, int inicioCierre, int fin, boolean autocerrado) {}

    private static final class Abierto {
        final String nombre;
        final int inicio;
        final int finApertura;
        final String ruta;
        final Map<String, Integer> hijos = new HashMap<>();

        Abierto(String nombre, int inicio, int finApertura, String ruta) {
            this.nombre = nombre;
            this.inicio = inicio;
            this.finApertura = finApertura;
            this.ruta = ruta;
        }
    }

    private static Elemento buscar(String xml, String ruta) {
        List<String[]> pedido = new ArrayList<>();
        for (String parte : ruta.split("/")) {
            Matcher m = Pattern.compile("([^\\[\\]]+)(?:\\[(\\d+)])?").matcher(parte);
            if (!m.matches()) {
                throw new IllegalArgumentException("Ruta inválida: " + ruta);
            }
            pedido.add(new String[] {m.group(1), m.group(2)});
        }

        List<Elemento> encontrados = new ArrayList<>();
        Deque<Abierto> pila = new ArrayDeque<>();
        Matcher m = ETIQUETA.matcher(xml);
        while (m.find()) {
            String nombre = m.group(2);
            if (nombre == null) {
                continue; // comentario o instrucción de proceso
            }
            boolean cierra = !m.group(1).isEmpty();
            boolean autocerrado = !m.group(4).isEmpty();
            if (cierra) {
                Abierto a = pila.pop();
                if (coincide(a.ruta, pedido)) {
                    encontrados.add(new Elemento(a.nombre, a.inicio, a.finApertura, m.start(), m.end(), false));
                }
                continue;
            }
            String ruta2 = componerRuta(pila, nombre);
            Abierto a = new Abierto(nombre, m.start(), m.end(), ruta2);
            if (autocerrado) {
                if (coincide(a.ruta, pedido)) {
                    encontrados.add(new Elemento(nombre, m.start(), m.end(), m.end(), m.end(), true));
                }
            } else {
                pila.push(a);
            }
        }

        if (encontrados.size() != 1) {
            throw new IllegalArgumentException(
                    (encontrados.isEmpty() ? "No existe " : "Ruta ambigua (" + encontrados.size() + " elementos): ") + ruta);
        }
        return encontrados.get(0);
    }

    /** Ruta con índice (desde 1) entre hermanos del mismo nombre: {@code Raiz/A[1]/B[2]}. */
    private static String componerRuta(Deque<Abierto> pila, String nombre) {
        if (pila.isEmpty()) {
            return nombre;
        }
        Abierto padre = pila.peek();
        int n = padre.hijos.merge(nombre, 1, Integer::sum);
        return padre.ruta + "/" + nombre + "[" + n + "]";
    }

    /** La ruta real (con la raíz y los índices) coincide con la pedida (sin raíz, índice opcional). */
    private static boolean coincide(String rutaReal, List<String[]> pedido) {
        String[] partes = rutaReal.split("/");
        if (partes.length != pedido.size() + 1) {
            return false;
        }
        for (int i = 0; i < pedido.size(); i++) {
            Matcher m = Pattern.compile("([^\\[]+)\\[(\\d+)]").matcher(partes[i + 1]);
            if (!m.matches()) {
                return false;
            }
            String[] p = pedido.get(i);
            if (!p[0].equals(m.group(1)) || (p[1] != null && !p[1].equals(m.group(2)))) {
                return false;
            }
        }
        return true;
    }

    private static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String escaparAtributo(String s) {
        return escapar(s).replace("\"", "&quot;");
    }

    private static String desescapar(String s) {
        return s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&");
    }
}
