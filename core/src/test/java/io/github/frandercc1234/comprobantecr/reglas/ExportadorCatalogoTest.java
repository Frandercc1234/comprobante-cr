package io.github.frandercc1234.comprobantecr.reglas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class ExportadorCatalogoTest {

    private static final Function<String, String> TEXTOS = clave -> switch (clave) {
        case "T-UNO.titulo" -> "Título con \"comillas\" y tildes: ñandú";
        case "T-UNO.descripcion" -> "Línea 1\nLínea 2\ty barra \\ final";
        case "T-UNO.mensaje" -> "m {0}";
        case "T-UNO.comoCorregir" -> "Corrija\u0001 esto";
        case "T-DOS.titulo" -> "Dos";
        case "T-DOS.descripcion" -> "Descripción dos";
        case "T-DOS.mensaje" -> "m";
        case "T-DOS.comoCorregir" -> "c";
        default -> null;
    };

    private static ReglaDePrueba regla(String id, Origen origen, String referencia, Set<TipoComprobante> aplicaA) {
        return new ReglaDePrueba(id, Severidad.ADVERTENCIA, aplicaA, origen, referencia, c -> List.of());
    }

    private static ConjuntoReglas conjunto(Regla... reglas) {
        return new ConjuntoReglas("4.4-2099-01", YearMonth.of(2099, 1), false, List.of(reglas));
    }

    @Test
    void catalogoVacio_esUnArregloJsonVacio() {
        assertThat(ExportadorCatalogo.exportar(conjunto(), TEXTOS).trim()).isEqualTo("[]");
    }

    @Test
    @SuppressWarnings("unchecked")
    void elCatalogoVigenteExportaSusReglasConTodosLosTextos() {
        List<Object> lista = (List<Object>) new JsonMinimo(ExportadorCatalogo.exportar(CatalogoReglas.vigente())).leer();

        assertThat(lista).extracting(r -> ((Map<String, Object>) r).get("id")).containsExactly(
                "CABYS-FORMATO", "CLAVE-CONSECUTIVO", "CLAVE-DIGITOS", "CLAVE-EMISOR", "CLAVE-FECHA", "CLAVE-PAIS",
                "CLAVE-SITUACION", "CONDICION-VENTA", "CONDICION-VENTA-13", "CONSEC-FORMATO", "CONSEC-TIPO",
                "CORREO-FORMATO", "FECHA-FORMATO", "FECHA-FUTURA", "FIRMA-INTEGRIDAD", "FIRMA-PRESENTE",
                "FIRMA-XADES", "IDENT-FORMATO", "LINEA-BASE-IMPONIBLE",
                "LINEA-DESCUENTO", "LINEA-EXONERACION", "LINEA-IMPUESTO", "LINEA-IMPUESTO-NETO", "LINEA-MONTO-TOTAL",
                "LINEA-SUBTOTAL", "LINEA-TARIFA-CODIGO", "LINEA-TOTAL", "MEDIO-PAGO", "MONEDA-TIPO-CAMBIO",
                "OTROS-CARGOS", "REFERENCIA-DATOS", "RESUMEN-COMPROBANTE", "RESUMEN-DESCUENTOS",
                "RESUMEN-DESGLOSE-IMPUESTO", "RESUMEN-EXONERACION", "RESUMEN-IMPUESTO", "RESUMEN-IMPUESTO-ASUMIDO",
                "RESUMEN-OTROS-CARGOS", "RESUMEN-TOTALES-VENTA", "RESUMEN-VENTA-NETA", "TELEFONO-FORMATO",
                "VALOR-POSITIVO");
        assertThat(lista).hasSize(42);
        Set<String> propias = Set.of("CONSEC-FORMATO", "FECHA-FUTURA");
        Set<String> advertencias = Set.of("CONSEC-FORMATO", "FECHA-FUTURA", "CONDICION-VENTA-13",
                "TELEFONO-FORMATO", "LINEA-EXONERACION", "RESUMEN-EXONERACION");
        assertThat(lista).allSatisfy(r -> {
            Map<String, Object> regla = (Map<String, Object>) r;
            assertThat(regla)
                    .containsEntry("severidad", advertencias.contains(regla.get("id")) ? "ADVERTENCIA" : "ERROR")
                    .containsEntry("origen", propias.contains(regla.get("id")) ? "CRITERIO_PROPIO" : "ANEXO")
                    .containsEntry("aplicaA", List.of("01", "02", "03", "04"))
                    .containsEntry("conjunto", "4.4-2026-04");
        });
    }

    @Test
    @SuppressWarnings("unchecked")
    void generaJsonValidoConTodosLosCampos_yEscapaLosCaracteresEspeciales() {
        var uno = regla("T-UNO", Origen.ANEXO, "Anexos y Estructuras 4.4, Nota 4, p. 12",
                Set.of(TipoComprobante.TIQUETE, TipoComprobante.FACTURA));
        var dos = regla("T-DOS", Origen.CRITERIO_PROPIO, "Criterio propio \"citado\"", Set.of(TipoComprobante.NOTA_CREDITO));

        String json = ExportadorCatalogo.exportar(conjunto(dos, uno), TEXTOS);

        List<Object> lista = (List<Object>) new JsonMinimo(json).leer();
        assertThat(lista).hasSize(2);
        Map<String, Object> primero = (Map<String, Object>) lista.get(1);
        assertThat(primero.keySet()).containsExactly("id", "severidad", "aplicaA", "titulo", "descripcion",
                "comoCorregir", "origen", "referencia", "conjunto");
        assertThat(primero).containsEntry("id", "T-UNO")
                .containsEntry("severidad", "ADVERTENCIA")
                .containsEntry("aplicaA", List.of("01", "04"))
                .containsEntry("titulo", "Título con \"comillas\" y tildes: ñandú")
                .containsEntry("descripcion", "Línea 1\nLínea 2\ty barra \\ final")
                .containsEntry("comoCorregir", "Corrija\u0001 esto")
                .containsEntry("origen", "ANEXO")
                .containsEntry("referencia", "Anexos y Estructuras 4.4, Nota 4, p. 12")
                .containsEntry("conjunto", "4.4-2099-01");
        Map<String, Object> segundo = (Map<String, Object>) lista.get(0);
        assertThat(segundo).containsEntry("id", "T-DOS").containsEntry("origen", "CRITERIO_PROPIO")
                .containsEntry("referencia", "Criterio propio \"citado\"");
        // El catálogo sale ordenado por id (T-DOS antes que T-UNO). Sin saltos de línea ni caracteres de control crudos dentro de las cadenas.
        assertThat(json).contains("\\n").contains("\\u0001").contains("\\\"comillas\\\"").contains("ñandú");
    }

    @Test
    void fallaSiFaltaUnaClaveDeTexto() {
        var uno = regla("T-UNO", Origen.CRITERIO_PROPIO, "Criterio propio", Set.of(TipoComprobante.FACTURA));
        for (String sufijo : List.of("titulo", "descripcion", "mensaje", "comoCorregir")) {
            Function<String, String> sin = clave -> clave.equals("T-UNO." + sufijo) ? null : TEXTOS.apply(clave);

            assertThatThrownBy(() -> ExportadorCatalogo.exportar(conjunto(uno), sin))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("T-UNO." + sufijo);
        }
    }

    @Test
    void reglaAnexoSinPagina_falla_yConPaginaPasa() {
        for (String mala : List.of("Anexos y Estructuras 4.4, Nota 4", "Nota 4, página", "p. xx", "Anexo 4.4 sección p")) {
            var r = regla("T-UNO", Origen.ANEXO, mala, Set.of(TipoComprobante.FACTURA));
            assertThatThrownBy(() -> ExportadorCatalogo.exportar(conjunto(r), TEXTOS))
                    .as(mala).isInstanceOf(IllegalStateException.class).hasMessageContaining("T-UNO").hasMessageContaining("página");
        }
        for (String buena : List.of("Anexos 4.4, Nota 4, p. 12", "Sección 3, pp. 12-13", "Nota 2 (P.7)")) {
            var r = regla("T-UNO", Origen.ANEXO, buena, Set.of(TipoComprobante.FACTURA));
            assertThat(ExportadorCatalogo.exportar(conjunto(r), TEXTOS)).as(buena).contains("T-UNO");
        }
    }

    @Test
    void referenciaVacia_fallaEnCualquierOrigen() {
        var r = regla("T-UNO", Origen.CRITERIO_PROPIO, "  ", Set.of(TipoComprobante.FACTURA));

        assertThatThrownBy(() -> ExportadorCatalogo.exportar(conjunto(r), TEXTOS))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("referencia");
    }

    @Test
    void origenSeveridadOAplicaANulosOVacio_fallanConElIdDeLaRegla() {
        var sinOrigen = new ReglaDePrueba("T-UNO", Severidad.ERROR, Set.of(TipoComprobante.FACTURA), null, "r", c -> List.of());
        var sinSeveridad = new ReglaDePrueba("T-UNO", null, Set.of(TipoComprobante.FACTURA), Origen.CRITERIO_PROPIO, "r", c -> List.of());
        var aplicaANulo = new ReglaDePrueba("T-UNO", Severidad.ERROR, null, Origen.CRITERIO_PROPIO, "r", c -> List.of());
        var aplicaAVacio = regla("T-UNO", Origen.CRITERIO_PROPIO, "r", Set.of());

        for (Regla r : List.of(sinOrigen, sinSeveridad, aplicaANulo, aplicaAVacio)) {
            assertThatThrownBy(() -> ExportadorCatalogo.exportar(conjunto(r), TEXTOS))
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("T-UNO");
        }
    }

    @Test
    void cadena_escapaControlesYSeparadoresDeLinea() {
        assertThat(ExportadorCatalogo.cadena("a\"b\\c\n\r\t\b\f\u0000 ")).isEqualTo(
                "\"a\\\"b\\\\c\\n\\r\\t\\b\\f\\u0000\\u2028\"");
    }

    /** Lector JSON mínimo solo para las pruebas: objetos (en orden), arreglos, cadenas. */
    private static final class JsonMinimo {
        private final String s;
        private int i;

        JsonMinimo(String s) { this.s = s; }

        Object leer() {
            Object v = valor();
            blancos();
            assertThat(i).as("basura al final").isEqualTo(s.length());
            return v;
        }

        private void blancos() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        }

        private Object valor() {
            blancos();
            char c = s.charAt(i);
            if (c == '{') {
                i++;
                Map<String, Object> m = new LinkedHashMap<>();
                blancos();
                while (s.charAt(i) != '}') {
                    blancos();
                    String k = cadena();
                    blancos();
                    esperar(':');
                    m.put(k, valor());
                    blancos();
                    if (s.charAt(i) == ',') i++;
                    blancos();
                }
                i++;
                return m;
            }
            if (c == '[') {
                i++;
                List<Object> l = new ArrayList<>();
                blancos();
                while (s.charAt(i) != ']') {
                    l.add(valor());
                    blancos();
                    if (s.charAt(i) == ',') i++;
                    blancos();
                }
                i++;
                return l;
            }
            return cadena();
        }

        private void esperar(char c) {
            assertThat(s.charAt(i++)).isEqualTo(c);
        }

        private String cadena() {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (s.charAt(i) != '"') {
                char c = s.charAt(i++);
                assertThat(c).as("carácter de control sin escapar").isGreaterThanOrEqualTo(' ');
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char e = s.charAt(i++);
                switch (e) {
                    case '"', '\\', '/' -> sb.append(e);
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'u' -> {
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                    }
                    default -> throw new AssertionError("escape inválido \\" + e);
                }
            }
            i++;
            return sb.toString();
        }
    }
}
