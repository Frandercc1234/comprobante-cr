package io.github.frandercc1234.comprobantecr.reglas.documento;

import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.con;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.de;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.factura;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.hallazgos;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.todos;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import io.github.frandercc1234.comprobantecr.casos.Mutaciones;
import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class ReglasDocumentoTest {

    private static final String LINEA1 = "DetalleServicio/LineaDetalle[1]/";

    // ---------- Fechas

    private static String fecha(String valor) {
        return con(factura(), "FechaEmision", valor);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-05-10T12:00:00Z", "2026-05-10T00:00:00-06:00", "2026-05-10T23:59:59+14:00",
        "2026-05-10T12:00:00.123456789012-06:00", " 2026-05-10T12:00:00-06:00 "})
    void fechasConElFormatoCompleto(String valor) {
        assertThat(hallazgos("FECHA-FORMATO", fecha(valor))).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
        "2026-05-10T12:00:00, zona horaria",
        "2026-05-10T12:00:00.5, zona horaria",
        "12026-05-10T12:00:00-06:00, cuatro cifras",
        "-2026-05-10T12:00:00-06:00, cuatro cifras",
        "2026-05-10T24:00:00-06:00, hora 24",
    })
    void fechasQueXsDateTimeAceptaYElAnexoNo(String valor, String problema) {
        // Solo FECHA-FORMATO: el XSD las deja pasar.
        assertThat(todos(fecha(valor))).filteredOn(h -> !h.reglaId().startsWith("CLAVE"))
                .singleElement().satisfies(h -> {
                    assertThat(h.reglaId()).isEqualTo("FECHA-FORMATO");
                    assertThat(h.mensaje()).contains(problema);
                });
    }

    @Test
    void variosProblemasEnUnSoloHallazgoYUnValorLargoSeRecorta() {
        assertThat(hallazgos("FECHA-FORMATO", fecha("12026-05-10T24:00:00"))).singleElement()
                .satisfies(h -> assertThat(h.mensaje())
                        .contains("cuatro cifras").contains("hora 24").contains("zona horaria"));
        assertThat(hallazgos("FECHA-FORMATO", fecha("2026-05-10T12:00:00." + "1".repeat(100_000))))
                .singleElement().satisfies(h -> assertThat(h.mensaje()).hasSizeLessThan(200));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ayer", "", "2026-05-10", "2026-05-10T12:00"})
    void loQueNoEsUnaFechaConHoraLoReportaElXsd(String valor) {
        assertThat(hallazgos("FECHA-FORMATO", fecha(valor))).isEmpty();
        assertThat(hallazgos("FECHA-FUTURA", fecha(valor))).isEmpty();
    }

    /** Reloj fijo en 2026-05-10T18:00:00Z, que son las 12:00 de Costa Rica. */
    private static List<Hallazgo> futura(String valor) {
        Lectura lectura = LectorSeguro.leer(fecha(valor).getBytes(StandardCharsets.UTF_8));
        ContextoValidacion ctx = new ContextoValidacion(lectura.documento(), TipoComprobante.FACTURA, lectura.mapa(),
                OpcionesValidacion.porDefecto());
        return new FechaFutura(Clock.fixed(Instant.parse("2026-05-10T18:00:00Z"), ZoneOffset.UTC)).evaluar(ctx);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-05-10T12:00:00-06:00", "2026-05-10T12:05:00-06:00", "2026-05-10T18:05:00Z",
        "2026-05-11T08:00:00+14:00", "2020-01-01T00:00:00Z",
        // Las que no se evalúan aquí: sin zona, y las que reporta FECHA-FORMATO.
        "2099-01-01T00:00:00", "12099-01-01T00:00:00Z", "2099-01-01T24:00:00Z", "2099-13-01T00:00:00Z"})
    void fechasQueNoSonFuturas(String valor) {
        assertThat(futura(valor)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-05-10T12:05:01-06:00", "2026-05-10T18:05:00.000000001Z",
        "2026-05-10T18:05:00.100000000000000Z", "2026-05-10T12:06:00-06:00", "2026-05-10T12:00:00-07:00",
        "2099-01-01T00:00:00Z"})
    void fechasFuturasComparandoInstantes(String valor) {
        assertThat(futura(valor)).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("FECHA-FUTURA");
            assertThat(h.severidad()).isEqualTo(Severidad.ADVERTENCIA);
            assertThat(h.ubicacion().xpath()).isEqualTo("/FacturaElectronica/FechaEmision");
        });
    }

    @Test
    void porDefectoUsaElRelojDelSistema() {
        assertThat(hallazgos("FECHA-FUTURA", fecha("2999-01-01T00:00:00Z"))).hasSize(1);
        assertThat(hallazgos("FECHA-FUTURA", factura())).isEmpty();
    }

    // ---------- Condición de venta

    private static String condicion(TipoComprobante tipo, String codigo) {
        return con(de(tipo), "CondicionVenta", codigo);
    }

    @ParameterizedTest
    @CsvSource({"NOTA_DEBITO, 09", "NOTA_DEBITO, 11", "NOTA_DEBITO, 12",
        "NOTA_CREDITO, 09", "NOTA_CREDITO, 11", "NOTA_CREDITO, 12"})
    void codigosQueNoVanEnLasNotas(TipoComprobante tipo, String codigo) {
        assertThat(todos(condicion(tipo, codigo))).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("CONDICION-VENTA");
            assertThat(h.mensaje()).contains(codigo);
        });
    }

    @Test
    void elDoceSiVaEnLaFacturaYEnFacturaYTiqueteElXsdYaExcluyeLosDemas() {
        assertThat(todos(condicion(TipoComprobante.FACTURA, "12"))).isEmpty();
        for (String codigo : new String[] {"09", "11"}) {
            assertThat(todos(condicion(TipoComprobante.FACTURA, codigo))).extracting(Hallazgo::reglaId)
                    .containsOnly("XSD");
        }
        assertThat(todos(condicion(TipoComprobante.TIQUETE, "12"))).extracting(Hallazgo::reglaId).containsOnly("XSD");
    }

    @ParameterizedTest
    @CsvSource({"99, CondicionVentaOtros", "02, PlazoCredito", "10, PlazoCredito"})
    void codigosQueExigenUnCampo(String codigo, String campo) {
        String valor = campo.equals("PlazoCredito") ? "30" : "Condicion de ejemplo";
        for (TipoComprobante tipo : TipoComprobante.values()) {
            String xml = condicion(tipo, codigo);
            assertThat(hallazgos("CONDICION-VENTA", xml)).as(tipo.name()).singleElement()
                    .satisfies(h -> assertThat(h.mensaje()).contains(campo));
            String completo = Mutaciones.insertarDespues(xml, "CondicionVenta",
                    "<" + campo + ">" + valor + "</" + campo + ">");
            assertThat(todos(completo)).as(tipo.name()).isEmpty();
        }
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void elTreceEsAvisoEnTodos(TipoComprobante tipo) {
        assertThat(todos(condicion(tipo, "13"))).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("CONDICION-VENTA-13");
            assertThat(h.severidad()).isEqualTo(Severidad.ADVERTENCIA);
        });
        assertThat(hallazgos("CONDICION-VENTA-13", condicion(tipo, "01"))).isEmpty();
    }

    // ---------- Moneda

    private static String moneda(String codigo, String tipoCambio) {
        String ruta = "ResumenFactura/CodigoTipoMoneda/";
        return con(con(factura(), ruta + "CodigoMoneda", codigo), ruta + "TipoCambio", tipoCambio);
    }

    @ParameterizedTest
    @CsvSource({"CRC, 1", "CRC, 1.00000", "CRC, 0001", "CRC, +1.0", "USD, 0.00001", "USD, 505.5", "EUR, 1"})
    void tiposDeCambioCorrectos(String codigo, String cambio) {
        assertThat(todos(moneda(codigo, cambio))).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"CRC, 1.00001", "CRC, 0.99999", "CRC, 0", "CRC, 505", "USD, 0", "USD, 0.00000", "EUR, -0"})
    void tiposDeCambioIncorrectosSinTolerancia(String codigo, String cambio) {
        assertThat(todos(moneda(codigo, cambio))).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("MONEDA-TIPO-CAMBIO");
            assertThat(h.mensaje()).contains(codigo);
        });
    }

    @ParameterizedTest
    @CsvSource({"CRC, -1", "USD, abc", "CRC, ''", "XYZW, 0", "' CRC', 2"})
    void loQueElXsdRechazaNoSeRepiteEnMoneda(String codigo, String cambio) {
        assertThat(todos(moneda(codigo, cambio))).extracting(Hallazgo::reglaId).containsOnly("XSD");
    }

    @Test
    void unTipoDeCambioEnormeNoBloquea() {
        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {
            assertThat(hallazgos("MONEDA-TIPO-CAMBIO", moneda("CRC", "9".repeat(2_000_000)))).isEmpty();
        });
    }

    // ---------- CAByS

    private static String surtido(String cabys, String cantidad, String precio, String descuento) {
        String codigo = descuento.isEmpty() ? "" : "<DescuentoSurtido>\n      <MontoDescuentoSurtido>1</MontoDescuentoSurtido>\n"
                + "      <CodigoDescuentoSurtido>" + descuento + "</CodigoDescuentoSurtido>\n    </DescuentoSurtido>";
        return "<DetalleSurtido>\n  <LineaDetalleSurtido>\n    <CodigoCABYSSurtido>" + cabys + "</CodigoCABYSSurtido>\n"
                + "    <CantidadSurtido>" + cantidad + "</CantidadSurtido>\n    <PrecioUnitarioSurtido>" + precio
                + "</PrecioUnitarioSurtido>\n    " + codigo + "\n  </LineaDetalleSurtido>\n</DetalleSurtido>";
    }

    private static String conSurtido(String xml, String surtido) {
        return Mutaciones.insertarAntes(xml, LINEA1 + "PrecioUnitario", surtido);
    }

    @ParameterizedTest
    @ValueSource(strings = {"123456789012A", "123456789012 ", "-123456789012", "123456.789012",
        "\u0661234567890123"})
    void cabysDeTreceCaracteresQueNoSonDigitos(String codigo) {
        String xml = con(factura(), LINEA1 + "CodigoCABYS", codigo);

        assertThat(todos(xml)).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("CABYS-FORMATO");
            assertThat(h.mensaje()).contains(codigo);
        });
    }

    @Test
    void cabysConUnCaracterFueraDelPlanoBasicoSeReporta() {
        // Son 13 unidades UTF-16, que es como cuenta el XSD, pero 12 caracteres.
        String codigo = "12345678901" + Character.toString(0x1F600);

        assertThat(todos(con(factura(), LINEA1 + "CodigoCABYS", codigo))).extracting(Hallazgo::reglaId)
                .containsExactly("CABYS-FORMATO");
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "12345678901234", ""})
    void cabysDeOtroLargoSoloLoReportaElXsd(String codigo) {
        assertThat(todos(con(factura(), LINEA1 + "CodigoCABYS", codigo))).extracting(Hallazgo::reglaId)
                .containsOnly("XSD");
    }

    @Test
    void cadaLineaYCadaComponenteDeSurtidoSeRevisa() {
        String xml = con(factura(), LINEA1 + "CodigoCABYS", "A234567890123");
        xml = con(xml, "DetalleServicio/LineaDetalle[3]/CodigoCABYS", "B234567890123");
        xml = conSurtido(xml, surtido("C234567890123", "1", "1", ""));

        assertThat(hallazgos("CABYS-FORMATO", xml)).extracting(h -> h.ubicacion().xpath()).containsExactly(
                "/FacturaElectronica/DetalleServicio/LineaDetalle/CodigoCABYS",
                "/FacturaElectronica/DetalleServicio/LineaDetalle/DetalleSurtido/LineaDetalleSurtido/CodigoCABYSSurtido",
                "/FacturaElectronica/DetalleServicio/LineaDetalle/CodigoCABYS");
    }

    // ---------- Medio de pago

    @ParameterizedTest
    @CsvSource({"01, true", "03, true", "99, true", "02, false", "08, false", "10, false"})
    void medioDePagoObligatorioSegunLaCondicion(String codigo, boolean obligatorio) {
        String xml = Mutaciones.eliminar(con(factura(), "CondicionVenta", codigo), "ResumenFactura/MedioPago");

        assertThat(hallazgos("MEDIO-PAGO", xml)).hasSize(obligatorio ? 1 : 0);
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void faltaDeMedioDePagoEnCadaTipo(TipoComprobante tipo) {
        assertThat(todos(Mutaciones.eliminar(de(tipo), "ResumenFactura/MedioPago"))).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("MEDIO-PAGO");
            assertThat(h.ubicacion().xpath()).endsWith("/ResumenFactura");
        });
    }

    @Test
    void medioOtrosExigeSuDescripcion() {
        String xml = con(factura(), "ResumenFactura/MedioPago/TipoMedioPago", "99");
        String completo = Mutaciones.insertarDespues(xml, "ResumenFactura/MedioPago/TipoMedioPago",
                "<MedioPagoOtros>Medio de ejemplo</MedioPagoOtros>");

        assertThat(hallazgos("MEDIO-PAGO", xml)).singleElement()
                .satisfies(h -> assertThat(h.mensaje()).contains("MedioPagoOtros"));
        assertThat(todos(completo)).isEmpty();
    }

    @Test
    void conVariosMediosCadaUnoLlevaSuTotal() {
        String sinTotal = "<MedioPago>\n  <TipoMedioPago>02</TipoMedioPago>\n</MedioPago>";
        String xml = Mutaciones.insertarDespues(factura(), "ResumenFactura/MedioPago", sinTotal);
        xml = Mutaciones.insertarDespues(xml, "ResumenFactura/MedioPago[2]", sinTotal);

        assertThat(hallazgos("MEDIO-PAGO", xml)).hasSize(2)
                .allSatisfy(h -> assertThat(h.mensaje()).contains("TotalMedioPago"));
        // Con un solo medio el total es opcional.
        assertThat(todos(Mutaciones.eliminar(factura(), "ResumenFactura/MedioPago/TotalMedioPago"))).isEmpty();
    }

    // ---------- Otros cargos

    private static String cargo(String contenido) {
        return Mutaciones.insertarAntes(factura(), "ResumenFactura", "<OtrosCargos>" + contenido + "</OtrosCargos>");
    }

    @Test
    void cargoDeTipo99() {
        String base = "<TipoDocumentoOC>99</TipoDocumentoOC>";

        assertThat(hallazgos("OTROS-CARGOS", cargo(base))).singleElement()
                .satisfies(h -> assertThat(h.mensaje()).contains("TipoDocumentoOTROS"));
        assertThat(hallazgos("OTROS-CARGOS",
                cargo(base + "<TipoDocumentoOTROS>Cargo de ejemplo</TipoDocumentoOTROS>"))).isEmpty();
    }

    @Test
    void cargoDeUnTercero() {
        String base = "<TipoDocumentoOC>04</TipoDocumentoOC>";
        String identificacion = "<IdentificacionTercero><Tipo>01</Tipo><Numero>100000000</Numero></IdentificacionTercero>";
        String nombre = "<NombreTercero>Tercero Ejemplo</NombreTercero>";

        assertThat(hallazgos("OTROS-CARGOS", cargo(base))).hasSize(2);
        assertThat(hallazgos("OTROS-CARGOS", cargo(base + identificacion))).singleElement()
                .satisfies(h -> assertThat(h.mensaje()).contains("NombreTercero"));
        assertThat(hallazgos("OTROS-CARGOS", cargo(base + nombre))).singleElement()
                .satisfies(h -> assertThat(h.mensaje()).contains("IdentificacionTercero"));
        assertThat(hallazgos("OTROS-CARGOS", cargo(base + identificacion + nombre))).isEmpty();
        assertThat(hallazgos("OTROS-CARGOS", cargo("<TipoDocumentoOC>01</TipoDocumentoOC>"))).isEmpty();
    }

    // ---------- Referencias

    private static final String CLAVE = "506" + "010526" + "003101ABC000" + "00100001010000000001" + "1" + "12345678";

    private static String etiqueta(String nombre, String valor) {
        return valor == null ? "" : "<" + nombre + ">" + valor + "</" + nombre + ">";
    }

    private static String referencia(String tipo, String numero, String codigo, String razon, String extra) {
        return "<InformacionReferencia>" + etiqueta("TipoDocIR", tipo) + extra + etiqueta("Numero", numero)
                + etiqueta("FechaEmisionIR", "2026-04-30T10:00:00-06:00") + etiqueta("Codigo", codigo)
                + etiqueta("Razon", razon) + "</InformacionReferencia>";
    }

    private static List<Hallazgo> referencias(String... referencias) {
        String xml = Mutaciones.insertarDespues(factura(), "ResumenFactura", String.join("\n", referencias));
        return hallazgos("REFERENCIA-DATOS", xml);
    }

    @ParameterizedTest
    @ValueSource(strings = {"01", "02", "03", "04", "09", "11", "12", "15", "17", "18", "19", "20"})
    void tiposQueExigenClave(String tipo) {
        assertThat(referencias(referencia(tipo, CLAVE, "04", "Razon", ""))).isEmpty();
        assertThat(referencias(referencia(tipo, "123", "04", "Razon", ""))).singleElement()
                .satisfies(h -> assertThat(h.mensaje()).contains("123").contains("TipoDocIR " + tipo));
    }

    @ParameterizedTest
    @ValueSource(strings = {"05", "06", "07", "08", "10", "14"})
    void tiposConNumeroLibre(String tipo) {
        assertThat(referencias(referencia(tipo, "CONTRATO-1", "04", "Razon", ""))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "5060105260031010000000010000101000000000111234567",
        "505010526003101000000001000010100000000011" + "12345678",
        "506A10526003101000000001000010100000000011" + "12345678",
        "506010526003101000000A01000010100000000011" + "12345678",
        "506010526003101000000001000010100000000011" + "1234567A",
        "506010526003101-00000001000010100000000011" + "12345678",
        "50601052\u0666003101000000001000010100000000011" + "12345678",
    })
    void numerosSinFormaDeClave(String numero) {
        assertThat(referencias(referencia("01", numero, "04", "Razon", ""))).hasSize(1);
    }

    @Test
    void unNumeroDeMasDe50NoRepiteElHallazgoDelXsd() {
        assertThat(referencias(referencia("01", "1".repeat(51), "04", "Razon", ""))).isEmpty();
    }

    @Test
    void camposObligatoriosSalvoConElTipo13() {
        assertThat(referencias(referencia("06", null, null, null, ""))).extracting(Hallazgo::mensaje)
                .satisfiesExactly(m -> assertThat(m).contains("Numero"), m -> assertThat(m).contains("Codigo"),
                        m -> assertThat(m).contains("Razon"));
        assertThat(referencias(referencia("13", null, null, null, ""))).isEmpty();
        assertThat(referencias(referencia(null, null, null, null, ""))).isEmpty();
    }

    @Test
    void losCodigos99ExigenSuDetalle() {
        assertThat(referencias(referencia("06", "1", "99", "Razon", ""))).singleElement()
                .satisfies(h -> assertThat(h.mensaje()).contains("CodigoReferenciaOTRO"));
        assertThat(referencias(referencia("99", "1", "04", "Razon", ""))).singleElement()
                .satisfies(h -> assertThat(h.mensaje()).contains("TipoDocRefOTRO"));
        String completa = referencia("99", "1", "99", "Razon", etiqueta("TipoDocRefOTRO", "Documento de ejemplo"))
                .replace("</Codigo>", "</Codigo><CodigoReferenciaOTRO>Codigo de ejemplo</CodigoReferenciaOTRO>");
        assertThat(referencias(completa)).isEmpty();
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void elTipo16NoSeUsaEnNingunoDeLosCuatro(TipoComprobante tipo) {
        String nota = referencia("16", "1", "04", "Razon", "");
        String base = de(tipo);
        String xml = tipo == TipoComprobante.NOTA_CREDITO || tipo == TipoComprobante.NOTA_DEBITO
                ? con(base, "InformacionReferencia/TipoDocIR", "16")
                : Mutaciones.insertarDespues(base, "ResumenFactura", nota);

        assertThat(todos(xml)).singleElement().satisfies(h -> {
            assertThat(h.reglaId()).isEqualTo("REFERENCIA-DATOS");
            assertThat(h.mensaje()).contains("16");
        });
    }

    @Test
    void cadaReferenciaSeRevisa() {
        String mala = referencia("01", "123", "04", "Razon", "");

        assertThat(referencias(mala, referencia("01", CLAVE, "04", "Razon", ""), mala)).hasSize(2);
    }

    // ---------- Valores positivos

    @ParameterizedTest
    @CsvSource({
        "DetalleServicio/LineaDetalle[1]/Cantidad, 0",
        "DetalleServicio/LineaDetalle[1]/Cantidad, -1",
        "DetalleServicio/LineaDetalle[1]/PrecioUnitario, 0.00000",
        "ResumenFactura/MedioPago/TotalMedioPago, 0",
    })
    void camposDeLineaYResumenEnCeroONegativos(String ruta, String valor) {
        assertThat(hallazgos("VALOR-POSITIVO", con(factura(), ruta, valor))).singleElement().satisfies(h -> {
            String campo = ruta.substring(ruta.lastIndexOf('/') + 1);
            assertThat(h.mensaje()).startsWith(campo + " es ");
            assertThat(h.ubicacion().xpath()).endsWith("/" + campo);
        });
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "-5, 1", "1, 0", "30, 0"})
    void plazoDeCredito(String plazo, int esperados) {
        String xml = Mutaciones.insertarDespues(factura(), "CondicionVenta", "<PlazoCredito>" + plazo + "</PlazoCredito>");

        assertThat(hallazgos("VALOR-POSITIVO", xml)).hasSize(esperados);
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "0.01, 0", "-1, 0"})
    void montoDelCargo(String monto, int esperados) {
        // El negativo ya lo rechaza el XSD.
        String xml = cargo("<TipoDocumentoOC>01</TipoDocumentoOC><MontoCargo>" + monto + "</MontoCargo>");

        assertThat(hallazgos("VALOR-POSITIVO", xml)).hasSize(esperados);
    }

    @Test
    void losNegativosQueElXsdYaRechazaNoSeRepiten() {
        String xml = con(factura(), LINEA1 + "PrecioUnitario", "-1");

        assertThat(hallazgos("VALOR-POSITIVO", xml)).isEmpty();
        assertThat(todos(xml)).extracting(Hallazgo::reglaId).contains("XSD");
    }

    @Test
    void componentesDeSurtido() {
        String xml = conSurtido(factura(), surtido("1234567890123", "0", "0", ""));

        assertThat(hallazgos("VALOR-POSITIVO", xml)).extracting(Hallazgo::mensaje).satisfiesExactly(
                m -> assertThat(m).startsWith("CantidadSurtido"),
                m -> assertThat(m).startsWith("PrecioUnitarioSurtido"));
    }

    @ParameterizedTest
    @CsvSource({"01, 0", "02, 0", "03, 0", "06, 1", "99, 1", "'', 1"})
    void precioCeroSoloConRegaliaOBonificacionEnElSurtido(String codigo, int esperados) {
        String xml = conSurtido(con(factura(), LINEA1 + "PrecioUnitario", "0"),
                surtido("1234567890123", "1", "1", codigo));

        assertThat(hallazgos("VALOR-POSITIVO", xml)).hasSize(esperados);
    }

    @Test
    void laExcepcionEsSoloDeLaLineaConSurtidoYNoCubreLaCantidad() {
        String xml = con(factura(), LINEA1 + "PrecioUnitario", "0");
        xml = con(xml, LINEA1 + "Cantidad", "0");
        xml = con(xml, "DetalleServicio/LineaDetalle[2]/PrecioUnitario", "0");
        xml = conSurtido(xml, surtido("1234567890123", "1", "1", "01"));

        assertThat(hallazgos("VALOR-POSITIVO", xml)).extracting(Hallazgo::mensaje).satisfiesExactly(
                m -> assertThat(m).startsWith("Cantidad"), m -> assertThat(m).startsWith("PrecioUnitario"));
    }

    // ---------- Robustez

    @ParameterizedTest
    @ValueSource(strings = {"FechaEmision", "CondicionVenta", "ResumenFactura", "DetalleServicio", "Emisor",
            "Receptor", "ResumenFactura/CodigoTipoMoneda", "ResumenFactura/CodigoTipoMoneda/TipoCambio",
            "ResumenFactura/CodigoTipoMoneda/CodigoMoneda"})
    void unNodoAusenteNoDisparaNiRompe(String ruta) {
        // El XSD reporta el faltante cuando el nodo es obligatorio (DetalleServicio no lo es).
        assertThat(todos(Mutaciones.eliminar(factura(), ruta))).extracting(Hallazgo::reglaId).allMatch("XSD"::equals);
    }
}
