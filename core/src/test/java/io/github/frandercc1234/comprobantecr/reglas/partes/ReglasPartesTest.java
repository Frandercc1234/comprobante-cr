package io.github.frandercc1234.comprobantecr.reglas.partes;

import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.con;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.de;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.factura;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.hallazgos;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.todos;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import io.github.frandercc1234.comprobantecr.casos.Mutaciones;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class ReglasPartesTest {

    private static final String NUMERO = "Receptor/Identificacion/Numero";

    private static String receptor(String tipo, String numero) {
        return con(con(factura(), "Receptor/Identificacion/Tipo", tipo), NUMERO, numero);
    }

    @ParameterizedTest
    @CsvSource({
        "01, 100000000", "01, 900000001",
        "02, 3101000000", "02, 3101ABC000", "02, abcdefghij",
        "03, 10000000000", "03, 100000000000",
        "04, 3101000000", "04, 0000000000",
        "05, A", "05, ABC123def45678901234",
        "06, 1", "06, 12345678901234567890",
    })
    void identificacionesConElFormatoDeSuTipo(String tipo, String numero) {
        assertThat(hallazgos("IDENT-FORMATO", receptor(tipo, numero))).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
        "01, 10000000", "01, 1000000000", "01, 010000000", "01, 10000000A", "01, 1-0000-0000",
        "02, 310100000", "02, 31010000000", "02, 3-101-00000", "02, '3101 00000'", "02, 310100000\u00d1",
        "03, 1000000000", "03, 1000000000000", "03, 01000000000", "03, 1000000000A",
        "04, 310100000", "04, 31010000000", "04, 310100000A",
        "05, ''", "05, AB-12", "06, ''", "06, 'AB 12'",
        "01, ' 100000000'", "01, '100000000 '", "01, ''",
        "01, \u0661\u0660\u0660\u0660\u0660\u0660\u0660\u0660\u0660",
        "02, \u0663\u0661\u0660\u0661\u0660\u0660\u0660\u0660\u0660\u0660",
    })
    void identificacionesMalFormadas(String tipo, String numero) {
        assertThat(hallazgos("IDENT-FORMATO", receptor(tipo, numero))).singleElement().satisfies(h -> {
            assertThat(h.severidad()).isEqualTo(Severidad.ERROR);
            assertThat(h.mensaje()).contains("\"" + numero + "\"").contains("tipo " + tipo);
            assertThat(h.ubicacion().xpath()).isEqualTo("/FacturaElectronica/Receptor/Identificacion/Numero");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"01", "05"})
    void unNumeroDeMasDe20SoloLoReportaElXsd(String tipo) {
        assertThat(todos(receptor(tipo, "1".repeat(21)))).extracting(Hallazgo::reglaId).containsOnly("XSD");
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void identificacionDelEmisorEnCadaTipo(TipoComprobante tipo) {
        String xml = con(de(tipo), "Emisor/Identificacion/Numero", "3-101-000000");

        assertThat(hallazgos("IDENT-FORMATO", xml)).singleElement().satisfies(h -> assertThat(h.ubicacion().xpath())
                .isEqualTo("/" + tipo.elementoRaiz() + "/Emisor/Identificacion/Numero"));
    }

    @Test
    void identificacionDelTerceroYVariosErroresALaVez() {
        String cargo = """
                <OtrosCargos>
                  <TipoDocumentoOC>04</TipoDocumentoOC>
                  <IdentificacionTercero>
                    <Tipo>01</Tipo>
                    <Numero>123</Numero>
                  </IdentificacionTercero>
                </OtrosCargos>""".stripTrailing();
        String xml = Mutaciones.insertarAntes(con(factura(), NUMERO, "1"), "ResumenFactura", cargo);
        xml = Mutaciones.insertarAntes(xml, "ResumenFactura", cargo);

        assertThat(hallazgos("IDENT-FORMATO", xml)).hasSize(3);
        // Con otro tipo de cargo la identificación del tercero no se verifica (Anexo, pp. 48-49).
        assertThat(hallazgos("IDENT-FORMATO",
                xml.replace("<TipoDocumentoOC>04</TipoDocumentoOC>", "<TipoDocumentoOC>01</TipoDocumentoOC>")))
                .hasSize(1);
    }

    @Test
    void losCaracteresNoImprimiblesNoLleganAlMensaje() {
        String marca = Character.toString(0x202E);
        String control = Character.toString(0x9B);
        String reemplazo = Character.toString(0xFFFD);
        String xml = con(factura(), NUMERO, "1" + marca + control + "2");

        assertThat(hallazgos("IDENT-FORMATO", xml)).singleElement().satisfies(h -> assertThat(h.mensaje())
                .contains("1" + reemplazo + reemplazo + "2").doesNotContain(marca, control));
    }

    @Test
    void sinTipoOConTipoDesconocidoSeOmite() {
        String xml = con(factura(), NUMERO, "1-1");

        assertThat(hallazgos("IDENT-FORMATO", Mutaciones.eliminar(xml, "Receptor/Identificacion/Tipo"))).isEmpty();
        assertThat(hallazgos("IDENT-FORMATO", con(xml, "Receptor/Identificacion/Tipo", "07"))).isEmpty();
        assertThat(hallazgos("IDENT-FORMATO", Mutaciones.eliminar(factura(), NUMERO))).isEmpty();
    }

    // ---------- Correo

    private static String correo(String valor) {
        return con(factura(), "Receptor/CorreoElectronico", valor);
    }

    @ParameterizedTest
    @ValueSource(strings = {"a@b.co", "nombre.apellido+etiqueta@sub.example.com", " persona@example.org ",
        "\"con espacio\"@example.com", "a@b.", "a_b-c%d@example.co.cr", "jos\u00e9@ejempl\u00f3.example"})
    void correosQueCumplenElPatron(String valor) {
        assertThat(hallazgos("CORREO-FORMATO", correo(valor))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "persona", "persona.example.org", "persona@example", "@example.com",
        "persona@", "a@@b.com", "a b@example.com", "a..b@example.com", ".a@example.com", "a.@example.com",
        "a@.example.com", "a@example..com", "a@b.com;c@d.com", "a@b.com, c@d.com", "<a@b.com>",
        "a(1)@example.com", "a@[127.0.0.1]", "a\u00a0b@example.com", "\"\"@example.com"})
    void correosQueNoCumplen(String valor) {
        assertThat(hallazgos("CORREO-FORMATO", correo(valor))).singleElement().satisfies(h ->
                assertThat(h.ubicacion().xpath()).isEqualTo("/FacturaElectronica/Receptor/CorreoElectronico"));
    }

    @Test
    void cadaCorreoDelEmisorSeRevisa() {
        String xml = con(factura(), "Emisor/CorreoElectronico", "uno");
        xml = Mutaciones.insertarDespues(xml, "Emisor/CorreoElectronico", "<CorreoElectronico>dos</CorreoElectronico>");

        assertThat(hallazgos("CORREO-FORMATO", xml)).extracting(Hallazgo::mensaje)
                .satisfiesExactly(m -> assertThat(m).contains("uno"), m -> assertThat(m).contains("dos"));
    }

    @Test
    void elLargoDelCorreo() {
        String de160 = "a".repeat(148) + "@example.com";

        assertThat(todos(correo(de160))).isEmpty();
        assertThat(hallazgos("CORREO-FORMATO", correo("a".repeat(161)))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"a.", "a", "\"@", "a@a.", " ", "\"@a."})
    void unaEntradaHostilNoBloquea(String pieza) {
        // Justo en el tope (la expresión sí se aplica) y muy por encima (se descarta por largo).
        for (String valor : new String[] {pieza.repeat(160 / pieza.length()) + "!", pieza.repeat(200_000) + "!"}) {
            assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {
                todos(correo(valor));
            });
        }
    }

    // ---------- Teléfono

    private static String telefono(String valor) {
        return con(factura(), "Receptor/Identificacion/Numero", "100000000")
                .replace("<NumTelefono>10000000</NumTelefono>", "<NumTelefono>" + valor + "</NumTelefono>");
    }

    @ParameterizedTest
    @ValueSource(strings = {"10000000", "10000000000000000000", "00000911", "+10000000", " 10000000 "})
    void telefonosDeOchoAVeinteDigitos(String valor) {
        assertThat(hallazgos("TELEFONO-FORMATO", telefono(valor))).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"911, 3", "1000000, 7", "+1000000, 7", "000000000000000000000911, 24"})
    void telefonosFueraDeRangoSonAviso(String valor, int digitos) {
        assertThat(hallazgos("TELEFONO-FORMATO", telefono(valor))).singleElement().satisfies(h -> {
            assertThat(h.severidad()).isEqualTo(Severidad.ADVERTENCIA);
            assertThat(h.mensaje()).contains("tiene " + digitos + " dígitos");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"99", "0", "100000000000000000000", "1000-000", "abc", "", "-1000000"})
    void loQueElXsdRechazaNoSeRepite(String valor) {
        assertThat(todos(telefono(valor))).extracting(Hallazgo::reglaId).containsOnly("XSD");
    }

    @Test
    void seRevisanElTelefonoDelEmisorYDelReceptor() {
        String xml = con(factura(), "Emisor/Telefono/NumTelefono", "911");
        xml = Mutaciones.insertarAntes(xml, "Receptor/CorreoElectronico",
                "<Telefono>\n  <CodigoPais>506</CodigoPais>\n  <NumTelefono>911</NumTelefono>\n</Telefono>");

        assertThat(hallazgos("TELEFONO-FORMATO", xml)).extracting(h -> h.ubicacion().xpath()).containsExactly(
                "/FacturaElectronica/Emisor/Telefono/NumTelefono",
                "/FacturaElectronica/Receptor/Telefono/NumTelefono");
    }
}
