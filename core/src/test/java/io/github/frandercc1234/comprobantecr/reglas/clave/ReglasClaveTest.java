package io.github.frandercc1234.comprobantecr.reglas.clave;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.casos.Mutaciones;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Casos borde de las reglas de clave y consecutivo. */
class ReglasClaveTest {

    private static final Validador VALIDADOR =
            Validador.porDefecto().conOpciones(OpcionesValidacion.porDefecto().conExigirFirma(false));

    private static String factura() {
        return GeneradorComprobantes.factura().generar();
    }

    private static List<Hallazgo> validar(String xml) {
        return VALIDADOR.validar(xml.getBytes(StandardCharsets.UTF_8)).hallazgos();
    }

    /** Ids de los hallazgos que no son del XSD: incluye los de reglas y los INTERNO. */
    private static List<String> deReglas(String xml) {
        return validar(xml).stream().map(Hallazgo::reglaId).filter(id -> !id.equals("XSD")).toList();
    }

    private static String sobrescribir(String xml, String ruta, int posicion, String nuevo) {
        String valor = Mutaciones.leerTexto(xml, ruta);
        return Mutaciones.reemplazarTexto(xml, ruta,
                valor.substring(0, posicion - 1) + nuevo + valor.substring(posicion - 1 + nuevo.length()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Clave", "NumeroConsecutivo", "FechaEmision", "Emisor/Identificacion/Numero",
            "Emisor/Identificacion", "Emisor"})
    void unNodoAusenteNoDisparaNiRompeReglas(String ruta) {
        String xml = Mutaciones.eliminar(factura(), ruta);

        assertThat(validar(xml)).isNotEmpty();
        assertThat(deReglas(xml)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
        "Clave, 123",
        "Clave, ''",
        "Clave, 506010526003101000000001000010100000000011000000009999",
        "NumeroConsecutivo, 001",
        "NumeroConsecutivo, ''",
        "NumeroConsecutivo, 0010000101000000000A",
        "FechaEmision, ayer",
        "FechaEmision, 2026-13-45T10:00:00-06:00",
    })
    void unValorQueElXsdRechazaNoDisparaReglas(String ruta, String valor) {
        String xml = Mutaciones.reemplazarTexto(factura(), ruta, valor);

        assertThat(validar(xml)).isNotEmpty();
        assertThat(deReglas(xml)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 4, 9, 22, 42, 43, 50})
    void unaLetraFueraDeLaIdentificacionSoloLaReportaClaveDigitos(int posicion) {
        String xml = sobrescribir(factura(), "Clave", posicion, "X");

        assertThat(validar(xml)).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("CLAVE-DIGITOS");
            assertThat(h.mensaje()).contains("carácter X").contains("posición " + posicion + ",");
        });
    }

    @Test
    void identificacionAlfanumericaDelEmisor() {
        String clave = Mutaciones.leerTexto(factura(), "Clave");
        String soloEmisor = Mutaciones.reemplazarTexto(factura(), "Emisor/Identificacion/Numero", "3101ABC000");
        String coherente = Mutaciones.reemplazarTexto(soloEmisor, "Clave",
                clave.substring(0, 9) + "003101ABC000" + clave.substring(21));

        assertThat(validar(coherente)).isEmpty();
        assertThat(validar(soloEmisor)).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("CLAVE-EMISOR");
            assertThat(h.mensaje()).contains("003101000000").contains("003101ABC000");
        });
    }

    @Test
    void unConsecutivoConDigitosNoLatinosQueElXsdAceptaNoPasaEnSilencio() {
        String original = Mutaciones.leerTexto(factura(), "NumeroConsecutivo");
        String arabigos = original.chars().map(c -> c - '0' + 0x0660)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
        String xml = Mutaciones.reemplazarTexto(factura(), "NumeroConsecutivo", arabigos);

        assertThat(deReglas(xml)).containsExactly("CLAVE-CONSECUTIVO");
    }

    // CLAVE-EMISOR los omite; el problema lo reporta IDENT-FORMATO.
    @ParameterizedTest
    @ValueSource(strings = {"3-101-000000", "3101000000999"})
    void unaIdentificacionQueNoCabeEnLaClaveNoLaEvaluaClaveEmisor(String numero) {
        String xml = Mutaciones.reemplazarTexto(factura(), "Emisor/Identificacion/Numero", numero);

        assertThat(deReglas(xml)).containsExactly("IDENT-FORMATO");
    }

    @ParameterizedTest
    @ValueSource(strings = {"T23:59:59-06:00", "T00:00:00+14:00", "T23:59:59Z"})
    void laFechaSeTomaComoEstaEscritaSinConvertirDeZona(String horaYZona) {
        String fecha = Mutaciones.leerTexto(factura(), "FechaEmision").substring(0, 10);
        String xml = Mutaciones.reemplazarTexto(factura(), "FechaEmision", fecha + horaYZona);

        assertThat(validar(xml)).isEmpty();
    }

    @Test
    void sinZonaHorariaClaveFechaComparaIgualYSoloAvisaFechaFormato() {
        String fecha = Mutaciones.leerTexto(factura(), "FechaEmision").substring(0, 10);
        String xml = Mutaciones.reemplazarTexto(factura(), "FechaEmision", fecha + "T00:00:00");

        assertThat(validar(xml)).extracting(Hallazgo::reglaId).containsExactly("FECHA-FORMATO");
    }

    @Test
    void claveFechaMuestraLasDosFechasYUbicaLaClave() {
        String xml = Mutaciones.reemplazarTexto(factura(), "FechaEmision", "2026-11-16T10:00:00-06:00");
        String clave = Mutaciones.leerTexto(xml, "Clave");

        assertThat(validar(xml)).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("CLAVE-FECHA");
            assertThat(h.mensaje()).contains("16/11/2026")
                    .contains(clave.substring(3, 5) + "/" + clave.substring(5, 7) + "/" + clave.substring(7, 9));
            assertThat(h.ubicacion().xpath()).isEqualTo("/FacturaElectronica/Clave");
            assertThat(h.ubicacion().linea()).isEqualTo(3);
            assertThat(h.ubicacion().columna()).isPositive();
        });
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void consecTipoComparaContraElElementoRaizDeCadaTipo(TipoComprobante tipo) {
        String otro = tipo == TipoComprobante.FACTURA ? "04" : "01";
        String base = GeneradorComprobantes.de(tipo).generar();
        String xml = sobrescribir(sobrescribir(base, "NumeroConsecutivo", 9, otro), "Clave", 30, otro);

        assertThat(validar(xml)).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("CONSEC-TIPO");
            assertThat(h.mensaje()).contains("tipo " + otro).contains("tipo " + tipo.codigo());
            assertThat(h.ubicacion().xpath()).isEqualTo("/" + tipo.elementoRaiz() + "/NumeroConsecutivo");
        });
    }

    @ParameterizedTest
    @CsvSource({"1, 000, local", "4, 00000, terminal", "11, 0000000000, número"})
    void consecFormatoAdvierteCadaParteEnCero(int posicion, String ceros, String parte) {
        String xml = sobrescribir(sobrescribir(factura(), "NumeroConsecutivo", posicion, ceros),
                "Clave", 21 + posicion, ceros);

        assertThat(validar(xml)).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("CONSEC-FORMATO");
            assertThat(h.mensaje()).contains(parte);
        });
        assertThat(VALIDADOR.validar(xml.getBytes(StandardCharsets.UTF_8)).valido()).isTrue();
    }

    @Test
    void consecFormatoDaUnSoloAvisoConTodasLasPartesEnCero() {
        String ceros = "00000000010000000000";
        String xml = sobrescribir(Mutaciones.reemplazarTexto(factura(), "NumeroConsecutivo", ceros),
                "Clave", 22, ceros);

        assertThat(validar(xml)).singleElement().satisfies(h -> assertThat(h.mensaje())
                .contains("local").contains("terminal").contains("número").contains(ceros));
    }
}
