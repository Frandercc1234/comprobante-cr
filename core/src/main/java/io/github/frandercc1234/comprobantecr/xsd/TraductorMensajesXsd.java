package io.github.frandercc1234.comprobantecr.xsd;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Convierte un mensaje de error de Xerces en un hallazgo {@code XSD} en español.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 *
 * <p>No depende del idioma del mensaje: reconoce el error por su identificador {@code cvc-...}
 * (que no se traduce) y toma los valores de los textos entre comillas simples, que están en el
 * mismo orden en todos los idiomas. Si no reconoce el patrón, o no encuentra los valores que
 * espera, devuelve el hallazgo genérico con el mensaje crudo.
 */
final class TraductorMensajesXsd {

    static final String ID = "XSD";
    static final String REFERENCIA = "Esquema XSD oficial 4.4 de Hacienda";

    private static final Pattern IDENTIFICADOR = Pattern.compile("^\\s*(cvc-[A-Za-z0-9.\\-]+)\\s*:");
    private static final Pattern ENTRE_COMILLAS = Pattern.compile("'([^']*)'");
    private static final Pattern NUMERO = Pattern.compile("\\d+");
    private static final Pattern NAMESPACE_DE_NOMBRE = Pattern.compile("\"[^\"]*\":");
    /** Un nombre de la lista de esperados: {@code "namespace":local}. */
    private static final Pattern NOMBRE_CALIFICADO = Pattern.compile("\"([^\"]*)\":([^,{}\\s]+)");
    private static final String NAMESPACE_FIRMA = "http://www.w3.org/2000/09/xmldsig#";
    private static final int LARGO_MAXIMO_VALOR = 80;
    /** El detalle crudo del hallazgo genérico es el único dato que tiene el usuario: se deja más largo. */
    private static final int LARGO_MAXIMO_DETALLE = 300;

    private TraductorMensajesXsd() {}

    static Hallazgo traducir(String mensajeXerces, Ubicacion ubicacion) {
        String crudo = mensajeXerces == null ? "" : mensajeXerces;
        Matcher id = IDENTIFICADOR.matcher(crudo);
        if (id.find()) {
            String resto = crudo.substring(id.end());
            List<String> citas = citas(resto);
            Hallazgo h = traducirConocido(id.group(1), resto, citas, ubicacion);
            if (h != null) {
                return h;
            }
        }
        return Mensajes.hallazgo(ID, Severidad.ERROR, ubicacion, REFERENCIA, recortar(crudo, LARGO_MAXIMO_DETALLE));
    }

    /**
     * Verdadero si el error es de contenido incompleto ({@code cvc-complex-type.2.4.b}) y entre los elementos
     * que se esperaban está {@code ds:Signature}, identificado por su namespace y nombre local (no por el
     * texto del mensaje). En una secuencia, la firma solo aparece como esperada cuando todo lo obligatorio
     * anterior ya está; así el error de un elemento faltante antes de la firma nunca entra aquí.
     */
    static boolean esFirmaFaltante(String mensajeXerces) {
        String crudo = mensajeXerces == null ? "" : mensajeXerces;
        Matcher id = IDENTIFICADOR.matcher(crudo);
        if (!id.find() || !id.group(1).equals("cvc-complex-type.2.4.b")) {
            return false;
        }
        List<String> citas = citas(crudo.substring(id.end()));
        if (citas.size() < 2) {
            return false;
        }
        Matcher m = NOMBRE_CALIFICADO.matcher(citas.get(1));
        while (m.find()) {
            if (NAMESPACE_FIRMA.equals(m.group(1)) && "Signature".equals(m.group(2))) {
                return true;
            }
        }
        return false;
    }

    /** Verdadero para el error que Xerces repite sobre un valor que ya falló una faceta o un tipo de dato. */
    static boolean esRepeticionDeValor(String mensajeXerces) {
        Matcher id = IDENTIFICADOR.matcher(mensajeXerces == null ? "" : mensajeXerces);
        return id.find() && id.group(1).equals("cvc-type.3.1.3");
    }

    /** Verdadero para los errores de valor (faceta o tipo de dato) tras los que Xerces repite un {@code cvc-type.3.1.3}. */
    static boolean esErrorDeValor(String mensajeXerces) {
        Matcher id = IDENTIFICADOR.matcher(mensajeXerces == null ? "" : mensajeXerces);
        return id.find() && (id.group(1).endsWith("-valid") || id.group(1).startsWith("cvc-datatype-valid"));
    }

    private static Hallazgo traducirConocido(String codigo, String resto, List<String> citas, Ubicacion u) {
        switch (codigo) {
            case "cvc-complex-type.2.4.a":
                // contenido inesperado: elemento encontrado, lista de esperados
                return citas.size() >= 2 ? variante("inesperado", u, nombres(citas.get(0)), nombres(citas.get(1))) : null;
            case "cvc-complex-type.2.4.b":
                // contenido incompleto: elemento, lista de lo que falta
                return citas.size() >= 2 ? variante("faltante", u, nombres(citas.get(0)), nombres(citas.get(1))) : null;
            case "cvc-complex-type.2.4.c", "cvc-elt.1.a":
                return citas.size() >= 1 ? variante("noDeclarado", u, nombres(citas.get(0))) : null;
            case "cvc-complex-type.2.4.d":
                return citas.size() >= 1 ? variante("sobrante", u, nombres(citas.get(0))) : null;
            case "cvc-pattern-valid":
                return citas.size() >= 3 ? variante("patron", u, valor(citas.get(0)), citas.get(1), citas.get(2)) : null;
            case "cvc-maxLength-valid":
                return citas.size() >= 3 ? variante("largoMaximo", u, valor(citas.get(0)), citas.get(1), citas.get(2)) : null;
            case "cvc-minLength-valid":
                return citas.size() >= 3 ? variante("largoMinimo", u, valor(citas.get(0)), citas.get(1), citas.get(2)) : null;
            case "cvc-enumeration-valid":
                return citas.size() >= 2 ? variante("enumeracion", u, valor(citas.get(0)), citas.get(1)) : null;
            case "cvc-type.3.1.3":
                return citas.size() >= 2 ? variante("valorElemento", u, valor(citas.get(0)), citas.get(1)) : null;
            case "cvc-totalDigits-valid":
                return conNumeros("digitos", u, citas, resto);
            case "cvc-fractionDigits-valid":
                return conNumeros("decimales", u, citas, resto);
            default:
                if (codigo.startsWith("cvc-datatype-valid") && citas.size() >= 2) {
                    return variante("tipo", u, valor(citas.get(0)), citas.get(1));
                }
                return null;
        }
    }

    /** Dígitos totales y decimales: el valor va entre comillas y las dos cantidades van sin comillas. */
    private static Hallazgo conNumeros(String variante, Ubicacion u, List<String> citas, String resto) {
        if (citas.isEmpty()) {
            return null;
        }
        String sinCitas = ENTRE_COMILLAS.matcher(resto).replaceAll("");
        Matcher n = NUMERO.matcher(sinCitas);
        List<String> numeros = new ArrayList<>();
        while (n.find()) {
            numeros.add(n.group());
        }
        return numeros.size() >= 2 ? variante(variante, u, valor(citas.get(0)), numeros.get(0), numeros.get(1)) : null;
    }

    private static Hallazgo variante(String nombre, Ubicacion u, Object... argumentos) {
        return Mensajes.hallazgoVariante(ID, nombre, Severidad.ERROR, u, REFERENCIA, argumentos);
    }

    private static List<String> citas(String texto) {
        List<String> citas = new ArrayList<>();
        Matcher m = ENTRE_COMILLAS.matcher(texto);
        while (m.find()) {
            citas.add(m.group(1));
        }
        return citas;
    }

    /** {@code {"https://...":Clave}} -> {@code Clave}; una lista de varios queda separada por comas. */
    private static String nombres(String cita) {
        return NAMESPACE_DE_NOMBRE.matcher(cita).replaceAll("").replace("{", "").replace("}", "").trim();
    }

    private static String valor(String valor) {
        return "\"" + recortar(valor, LARGO_MAXIMO_VALOR) + "\"";
    }

    private static String recortar(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo) + "…";
    }
}
