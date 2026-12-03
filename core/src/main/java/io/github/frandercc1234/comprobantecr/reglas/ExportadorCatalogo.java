package io.github.frandercc1234.comprobantecr.reglas;

import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Exporta el catálogo de reglas de un conjunto a JSON (el formato de {@code reglas.json}, sección 6 del
 * blueprint más el campo {@code origen}). Sin dependencias: el JSON se escribe a mano.
 *
 * <p>Falla con {@link IllegalStateException} y un mensaje claro si a una regla registrada le falta alguna
 * clave de texto ({@code titulo}, {@code descripcion}, {@code mensaje}, {@code comoCorregir}) o si su
 * referencia no cumple lo que pide su origen. Una regla de origen {@link Origen#ANEXO} debe citar una
 * página: el patrón es {@code p.} o {@code pp.} seguido de un número, sin importar mayúsculas
 * (por ejemplo "p. 12" o "pp. 12-13"). Una de {@link Origen#CRITERIO_PROPIO} solo necesita una
 * referencia no vacía.
 *
 * <p>Por línea de comandos (lo ejecuta {@code exec-maven-plugin} en la fase {@code package}) escribe el
 * archivo que indique la propiedad del sistema {@value #PROPIEDAD_SALIDA}; si no existe, {@code target/reglas.json}.
 */
public final class ExportadorCatalogo {

    public static final String PROPIEDAD_SALIDA = "reglas.salida";

    /** Página citada en la referencia de una regla ANEXO: "p. 12", "pp. 12-13". */
    static final Pattern PAGINA = Pattern.compile("\\bpp?\\.\\s*\\d+", Pattern.CASE_INSENSITIVE);

    private ExportadorCatalogo() {}

    /** Catálogo del conjunto con los textos de {@code mensajes_es.properties}. */
    public static String exportar(ConjuntoReglas conjunto) {
        return exportar(conjunto, Mensajes::textoOpcional);
    }

    /** Como {@link #exportar(ConjuntoReglas)}, con otra fuente de textos (devuelve {@code null} si falta la clave). */
    static String exportar(ConjuntoReglas conjunto, Function<String, String> textos) {
        List<Regla> reglas = conjunto.reglas().stream().sorted(Comparator.comparing(Regla::id)).toList();
        if (reglas.isEmpty()) {
            return "[]\n";
        }
        StringBuilder json = new StringBuilder("[\n");
        for (int i = 0; i < reglas.size(); i++) {
            json.append(regla(reglas.get(i), conjunto.id(), textos));
            json.append(i < reglas.size() - 1 ? ",\n" : "\n");
        }
        return json.append("]\n").toString();
    }

    private static String regla(Regla r, String conjuntoId, Function<String, String> textos) {
        validarReferencia(r);
        String aplicaA = r.aplicaA().stream()
                .sorted(Comparator.comparingInt(TipoComprobante::ordinal))
                .map(t -> cadena(t.codigo()))
                .collect(Collectors.joining(", ", "[", "]"));
        // Se leen todas las claves aunque .mensaje no salga en el JSON: así una regla incompleta falla aquí
        // y no recién cuando produce su primer hallazgo.
        String titulo = texto(r, "titulo", textos);
        String descripcion = texto(r, "descripcion", textos);
        texto(r, "mensaje", textos);
        String comoCorregir = texto(r, "comoCorregir", textos);
        return "  {\n"
                + campo("id", cadena(r.id()), true)
                + campo("severidad", cadena(r.severidad().name()), true)
                + campo("aplicaA", aplicaA, true)
                + campo("titulo", cadena(titulo), true)
                + campo("descripcion", cadena(descripcion), true)
                + campo("comoCorregir", cadena(comoCorregir), true)
                + campo("origen", cadena(r.origen().name()), true)
                + campo("referencia", cadena(r.referencia()), true)
                + campo("conjunto", cadena(conjuntoId), false)
                + "  }";
    }

    private static void validarReferencia(Regla r) {
        if (r.origen() == null) {
            throw new IllegalStateException("La regla " + r.id() + " no declara origen");
        }
        if (r.severidad() == null) {
            throw new IllegalStateException("La regla " + r.id() + " no declara severidad");
        }
        if (r.aplicaA() == null || r.aplicaA().isEmpty()) {
            throw new IllegalStateException("La regla " + r.id() + " no declara a qué tipos de comprobante aplica");
        }
        String ref = r.referencia();
        if (ref == null || ref.isBlank()) {
            throw new IllegalStateException("La regla " + r.id() + " no tiene referencia");
        }
        if (r.origen() == Origen.ANEXO && !PAGINA.matcher(ref).find()) {
            throw new IllegalStateException("La regla " + r.id() + " es de origen ANEXO pero su referencia no cita "
                    + "una página (se espera algo como \"p. 12\"): " + ref);
        }
    }

    private static String texto(Regla r, String sufijo, Function<String, String> textos) {
        String clave = r.id() + "." + sufijo;
        String valor = textos.apply(clave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta la clave " + clave + " en reglas/mensajes_es.properties "
                    + "(la regla " + r.id() + " está registrada y la necesita)");
        }
        return valor;
    }

    private static String campo(String nombre, String valorJson, boolean coma) {
        return "    " + cadena(nombre) + ": " + valorJson + (coma ? ",\n" : "\n");
    }

    /** Cadena JSON con comillas, escapando comillas, barras y caracteres de control. Las tildes quedan como UTF-8. */
    static String cadena(String valor) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20 || c == 0x2028 || c == 0x2029) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

    public static void main(String[] args) throws IOException {
        Path salida = Path.of(System.getProperty(PROPIEDAD_SALIDA, "target/reglas.json"));
        String json = exportar(CatalogoReglas.vigente());
        if (salida.getParent() != null) {
            Files.createDirectories(salida.getParent());
        }
        Files.writeString(salida, json, StandardCharsets.UTF_8);
    }
}
