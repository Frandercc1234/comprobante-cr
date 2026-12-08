package io.github.frandercc1234.comprobantecr.reglas.calculos;

import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.factura;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.hallazgos;
import static io.github.frandercc1234.comprobantecr.reglas.Pruebas.todos;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.casos.LineaCaso;
import io.github.frandercc1234.comprobantecr.casos.LineaCaso.Impuesto;
import io.github.frandercc1234.comprobantecr.casos.Mutaciones;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class ReglasCalculoTest {

    private static final String LINEA = "DetalleServicio/LineaDetalle[1]/";
    private static final String RESUMEN = "ResumenFactura/";

    // ---------------------------------------------------------------- apoyos

    private static LineaCaso linea() {
        return LineaCaso.de("2", "1000.00000");
    }

    private static String con(LineaCaso... lineas) {
        return GeneradorComprobantes.factura().detalle(lineas).generar();
    }

    private static String mas(String xml, String ruta, String delta) {
        return Mutaciones.reemplazarTexto(xml, ruta,
                new BigDecimal(Mutaciones.leerTexto(xml, ruta)).add(new BigDecimal(delta)).toPlainString());
    }

    private static LineaCaso combustible() {
        return LineaCaso.de("100", "600.00000")
                .impuesto(Impuesto.de("03").especifico("100.00", null, null, "270.50000"))
                .impuesto(Impuesto.iva());
    }

    private static LineaCaso licor() {
        return LineaCaso.de("12", "5000.00000")
                .impuesto(Impuesto.de("04").especifico("750.00", "300.00000", null, "3.57000"))
                .impuesto(Impuesto.iva());
    }

    /** Cociente 20/330 sin representación exacta. */
    private static LineaCaso refresco() {
        return LineaCaso.de("1000", "500.00000")
                .impuesto(Impuesto.de("05").especifico("600.00", null, "330.00", "20.00000"))
                .impuesto(Impuesto.iva());
    }

    private static LineaCaso jabon() {
        return LineaCaso.de("10", "700.00000")
                .impuesto(Impuesto.de("05").especifico("1.00", null, "125.00", "0.25000").jabon())
                .impuesto(Impuesto.iva());
    }

    private static LineaCaso tabaco() {
        return LineaCaso.de("5", "2000.00000")
                .impuesto(Impuesto.de("06").especifico("20.00", null, null, "24.00000"))
                .impuesto(Impuesto.iva());
    }

    private static LineaCaso usado() {
        return linea().impuesto(Impuesto.de("08").factor("0.1000"));
    }

    private static LineaCaso cemento() {
        return LineaCaso.de("40", "6000.00000")
                .impuesto(Impuesto.de("12").tarifa(null, "5.00"))
                .impuesto(Impuesto.iva());
    }

    private static LineaCaso regalia() {
        return linea().descuento("2000.00000", "01").asumirTodo();
    }

    private static LineaCaso surtido() {
        return LineaCaso.de("2", "3000.00000")
                .componente("1", "1000.00000", Impuesto.iva())
                .componente("2", "1000.00000", Impuesto.iva("04", "4.00"));
    }

    // ---------------------------------------------------------------- comprobantes válidos

    static Stream<Arguments> validos() {
        return Stream.of(
                caso("servicios, exentos y no sujetos", con(
                        linea(), linea().servicio(),
                        linea().impuesto(Impuesto.iva("10", "0.00")),
                        linea().servicio().impuesto(Impuesto.iva("10", "0.00")),
                        linea().impuesto(Impuesto.iva("01", "0.00")),
                        linea().servicio().impuesto(Impuesto.iva("11", "0.00")))),
                caso("tarifas reducidas", con(
                        linea().impuesto(Impuesto.iva("02", "1.00")), linea().impuesto(Impuesto.iva("03", "2.00")),
                        linea().impuesto(Impuesto.iva("04", "4.00")), linea().impuesto(Impuesto.iva("09", "0.50")))),
                caso("tarifas transitorias en nota de crédito", GeneradorComprobantes.notaCredito().detalle(
                        linea().impuesto(Impuesto.iva("05", "0.00")), linea().impuesto(Impuesto.iva("06", "4.00")),
                        linea().impuesto(Impuesto.iva("07", "8.00"))).generar()),
                caso("varios descuentos", con(linea().descuento("100.00000", "06").descuento("95.00000", "04")
                        .descuento("0.12345", "05"))),
                caso("descuento total", con(linea(), linea().descuento("2000.00000", "07"))),
                caso("exoneración parcial y total", con(
                        linea().impuesto(Impuesto.iva().exonerar("4.00")),
                        linea().servicio().impuesto(Impuesto.iva().exonerar("13.00")),
                        linea(), linea().impuesto(Impuesto.iva("10", "0.00")))),
                caso("moneda extranjera", GeneradorComprobantes.factura().moneda("USD", "512.34000")
                        .detalle(LineaCaso.de("1.333", "19.99000")).generar()),
                caso("combustible", con(combustible())),
                caso("bebidas alcohólicas", con(licor())),
                caso("bebidas envasadas", con(refresco())),
                caso("jabón de tocador", con(jabon())),
                caso("tabaco", con(tabaco())),
                caso("bienes usados", con(usado())),
                caso("cemento", con(cemento())),
                caso("IVA cálculo especial con base editada", con(
                        linea().impuesto(Impuesto.de("07").tarifa("08", "13.00")).declararBase("5000.00000"))),
                caso("IVA cobrado en fábrica 01 con base editada", con(
                        linea().ivaCobradoFabrica("01").declararBase("1500.00000"))),
                caso("IVA cobrado en fábrica 01 asumido", con(linea(), linea().ivaCobradoFabrica("01").asumirTodo())),
                caso("IVA cobrado en fábrica 02", con(
                        linea(), linea().ivaCobradoFabrica("02").impuesto(Impuesto.iva("10", "0.00")))),
                caso("regalía con impuesto asumido", con(linea(), regalia())),
                caso("bonificación con impuesto asumido", con(linea(), linea().descuento("2000.00000", "03").asumirTodo())),
                caso("otros cargos, IVA devuelto y dos medios de pago", GeneradorComprobantes.factura()
                        .cargo("500.00000").cargo("0.50000").ivaDevuelto("80.00000").conTarjeta("1000.00000")
                        .detalle(linea().servicio().impuesto(Impuesto.iva("04", "4.00"))).generar()),
                caso("surtido", con(surtido(), linea())),
                caso("surtido de servicios en tiquete", GeneradorComprobantes.tiquete()
                        .detalle(surtido().servicio()).generar()));
    }

    private static Arguments caso(String nombre, String xml) {
        return Arguments.of(nombre, xml);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validos")
    void unComprobanteValidoNoTieneNingunHallazgo(String nombre, String xml) {
        assertThat(todos(xml)).isEmpty();
    }

    // ---------------------------------------------------------------- tolerancia

    @ParameterizedTest
    @CsvSource({
            "LINEA-MONTO-TOTAL, DetalleServicio/LineaDetalle[1]/MontoTotal",
            "LINEA-SUBTOTAL, DetalleServicio/LineaDetalle[1]/SubTotal",
            "LINEA-BASE-IMPONIBLE, DetalleServicio/LineaDetalle[1]/BaseImponible",
            "LINEA-IMPUESTO, DetalleServicio/LineaDetalle[1]/Impuesto/Monto",
            "LINEA-IMPUESTO-NETO, DetalleServicio/LineaDetalle[1]/ImpuestoNeto",
            "LINEA-TOTAL, DetalleServicio/LineaDetalle[1]/MontoTotalLinea",
            "RESUMEN-TOTALES-VENTA, ResumenFactura/TotalMercanciasGravadas",
            "RESUMEN-DESCUENTOS, ResumenFactura/TotalDescuentos",
            "RESUMEN-VENTA-NETA, ResumenFactura/TotalVentaNeta",
            "RESUMEN-IMPUESTO, ResumenFactura/TotalImpuesto",
            "RESUMEN-DESGLOSE-IMPUESTO, ResumenFactura/TotalDesgloseImpuesto/TotalMontoImpuesto",
            "RESUMEN-COMPROBANTE, ResumenFactura/TotalComprobante"})
    void laToleranciaEsDeUnCentimoInclusive(String regla, String ruta) {
        for (String dentro : List.of("0.01", "-0.01")) {
            assertThat(hallazgos(regla, mas(factura(), ruta, dentro))).as("diferencia %s", dentro).isEmpty();
        }
        for (String fuera : List.of("0.01001", "-0.01001")) {
            assertThat(hallazgos(regla, mas(factura(), ruta, fuera))).as("diferencia %s", fuera).isNotEmpty();
        }
    }

    @Test
    void laToleranciaSeConfigura() {
        String xml = mas(factura(), LINEA + "MontoTotalLinea", "0.50000");
        Validador amplio = Validador.porDefecto().conOpciones(
                OpcionesValidacion.porDefecto().conTolerancia(BigDecimal.ONE));
        Validador estricto = Validador.porDefecto().conOpciones(
                OpcionesValidacion.porDefecto().conTolerancia(BigDecimal.ZERO));

        assertThat(amplio.validar(FirmaDePrueba.firmar(xml.getBytes(StandardCharsets.UTF_8))).hallazgos()).isEmpty();
        assertThat(estricto.validar(FirmaDePrueba.firmar(xml.getBytes(StandardCharsets.UTF_8))).hallazgos())
                .extracting(Hallazgo::reglaId).containsExactly("LINEA-TOTAL");
        // Sin tolerancia, un producto de 8 decimales redondeado a 5 sigue cuadrando.
        String redondeado = con(LineaCaso.de("1.333", "10.00001"));
        assertThat(estricto.validar(FirmaDePrueba.firmar(redondeado.getBytes(StandardCharsets.UTF_8))).hallazgos()).isEmpty();
    }

    @Test
    void elHallazgoDiceElValorEncontradoYElEsperadoSinNotacionCientifica() {
        String xml = Mutaciones.reemplazarTexto(
                con(LineaCaso.de("1000", "100000.00000")), LINEA + "MontoTotal", "100000000.50000");

        Hallazgo h = hallazgos("LINEA-MONTO-TOTAL", xml).get(0);

        assertThat(h.mensaje()).contains("100000000.5").contains("100000000").doesNotContain("E+");
        assertThat(h.ubicacion().xpath()).isEqualTo("/FacturaElectronica/DetalleServicio/LineaDetalle/MontoTotal");
    }

    // ---------------------------------------------------------------- reglas de línea

    @Test
    void descuentosQueSuperanElMontoTotal() {
        String ruta = "DetalleServicio/LineaDetalle[1]/Descuento[2]/MontoDescuento";
        String xml = con(linea().descuento("1500.00000", "06").descuento("500.00000", "06"));

        assertThat(hallazgos("LINEA-DESCUENTO", xml)).isEmpty();
        assertThat(hallazgos("LINEA-DESCUENTO", Mutaciones.reemplazarTexto(xml, ruta, "500.01000"))).isEmpty();
        assertThat(hallazgos("LINEA-DESCUENTO", Mutaciones.reemplazarTexto(xml, ruta, "500.02000"))).hasSize(1);
    }

    @Test
    void descuento99SinDetalleReportaCadaCampoQueFalta() {
        String xml = con(linea().descuento("1.00000", "99"));

        assertThat(hallazgos("LINEA-DESCUENTO", xml)).extracting(Hallazgo::mensaje)
                .satisfiesExactly(
                        m -> assertThat(m).contains("CodigoDescuentoOTRO"),
                        m -> assertThat(m).contains("NaturalezaDescuento"));
    }

    @Test
    void subtotalDeSurtidoSaleDeSusComponentes() {
        String xml = con(surtido());

        assertThat(hallazgos("LINEA-SUBTOTAL", Mutaciones.reemplazarTexto(xml, LINEA + "SubTotal", "5999.00000")))
                .hasSize(1);
        assertThat(hallazgos("LINEA-SUBTOTAL", Mutaciones.reemplazarTexto(xml,
                LINEA + "DetalleSurtido/LineaDetalleSurtido[1]/SubTotalSurtido", "900.00000"))).hasSize(1);
    }

    @Test
    void impuestoDeSurtidoSumaLosComponentesPorLaCantidad() {
        String xml = con(surtido());

        List<Hallazgo> h = hallazgos("LINEA-IMPUESTO",
                Mutaciones.reemplazarTexto(xml, LINEA + "Impuesto/Monto", "210.00000"));

        assertThat(h).singleElement().satisfies(x -> assertThat(x.mensaje()).contains("210").contains("420"));
    }

    @Test
    void baseImponibleIncluyeLosImpuestosQueLaIntegran() {
        for (LineaCaso conImpuesto : List.of(licor(), refresco(), cemento(),
                linea().impuesto(Impuesto.de("02").tarifa(null, "10.00").declararMonto("200.00000"))
                        .impuesto(Impuesto.iva()))) {
            String xml = con(conImpuesto);
            String subtotal = Mutaciones.leerTexto(xml, LINEA + "SubTotal");

            assertThat(todos(xml)).isEmpty();
            assertThat(hallazgos("LINEA-BASE-IMPONIBLE",
                    Mutaciones.reemplazarTexto(xml, LINEA + "BaseImponible", subtotal))).hasSize(1);
        }
    }

    @Test
    void combustibleYTabacoNoSumanALaBase() {
        for (LineaCaso conImpuesto : List.of(combustible(), tabaco())) {
            String xml = con(conImpuesto);
            String conElImpuesto = new BigDecimal(Mutaciones.leerTexto(xml, LINEA + "SubTotal"))
                    .add(new BigDecimal(Mutaciones.leerTexto(xml, LINEA + "Impuesto[1]/Monto")))
                    .toPlainString();

            assertThat(hallazgos("LINEA-BASE-IMPONIBLE", xml)).isEmpty();
            assertThat(hallazgos("LINEA-BASE-IMPONIBLE",
                    Mutaciones.reemplazarTexto(xml, LINEA + "BaseImponible", conElImpuesto))).hasSize(1);
        }
    }

    @Test
    void conIvaDeFabricaLaBaseNoPuedeSerCero() {
        assertThat(hallazgos("LINEA-BASE-IMPONIBLE", con(linea().ivaCobradoFabrica("01").declararBase("0.00000"))))
                .hasSize(1);
    }

    @Test
    void enRegaliasLaBasePuedeSerElMontoTotal() {
        String xml = con(linea(), regalia());

        assertThat(hallazgos("LINEA-BASE-IMPONIBLE", Mutaciones.reemplazarTexto(xml,
                "DetalleServicio/LineaDetalle[2]/BaseImponible", "2000.00000"))).isEmpty();
        assertThat(hallazgos("LINEA-BASE-IMPONIBLE", Mutaciones.reemplazarTexto(xml,
                "DetalleServicio/LineaDetalle[2]/BaseImponible", "1000.00000"))).hasSize(1);
    }

    @Test
    void conRegaliaDeIvaCobradoTambienValeElMontoTotalComoBase() {
        LineaCaso cobrado = linea().descuento("2000.00000", "02").declararBase("2000.00000");
        String xml = con(cobrado);
        String sinBase = con(linea().descuento("2000.00000", "02")
                .impuesto(Impuesto.iva().declararMonto("260.00000")));
        String exonerada = con(linea().descuento("2000.00000", "02")
                .impuesto(Impuesto.iva().declararMonto("260.00000").exonerar("13.00")
                        .declararExoneracion("260.00000")));

        assertThat(todos(xml)).isEmpty();
        assertThat(hallazgos("LINEA-IMPUESTO", sinBase)).isEmpty();
        assertThat(hallazgos("LINEA-EXONERACION", exonerada)).isEmpty();
        assertThat(hallazgos("LINEA-BASE-IMPONIBLE",
                Mutaciones.reemplazarTexto(xml, LINEA + "BaseImponible", "1000.00000"))).hasSize(1);
    }

    @Test
    void unMontoNegativoSinDescuentosNoRompeLaRegla() {
        String xml = Mutaciones.reemplazarTexto(factura(), LINEA + "MontoTotal", "-5.00000");

        assertThat(hallazgos("LINEA-DESCUENTO", xml)).isEmpty();
        todos(xml);
    }

    @Test
    void conTodosLosMontosNegativosNingunaReglaFalla() {
        String xml = GeneradorComprobantes.factura().cargo("500.00000").ivaDevuelto("80.00000")
                .conTarjeta("1000.00000")
                .detalle(linea().impuesto(Impuesto.iva().exonerar("4.00")), regalia(), surtido(), refresco())
                .generar();

        todos(xml.replaceAll(">([0-9]+\\.[0-9]+)<", ">-$1<"));
        todos(xml.replaceAll(">([0-9]+\\.[0-9]+)<", ">0<"));
        todos(xml.replaceAll(">([0-9]+\\.[0-9]+)<", "><"));
    }

    @ParameterizedTest
    @CsvSource({"10", "01", "11"})
    void enExentasYNoSujetasLaBaseTambienPuedeSerCero(String codigoTarifa) {
        String xml = con(linea().impuesto(Impuesto.iva(codigoTarifa, "0.00")).declararBase("0.00000"));

        assertThat(todos(xml)).isEmpty();
        assertThat(hallazgos("LINEA-BASE-IMPONIBLE",
                Mutaciones.reemplazarTexto(xml, LINEA + "BaseImponible", "5.00000"))).hasSize(1);
        assertThat(hallazgos("LINEA-BASE-IMPONIBLE", con(linea().declararBase("0.00000")))).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource({"01,0", "02,1", "03,2", "04,4", "05,0", "06,4", "07,8", "08,13", "09,0.5", "11,0"})
    void cadaCodigoDeTarifaTieneSuPorcentaje(String codigo, String porcentaje) {
        String bien = GeneradorComprobantes.notaCredito()
                .detalle(linea().impuesto(Impuesto.iva(codigo, porcentaje))).generar();
        String mal = GeneradorComprobantes.notaCredito()
                .detalle(linea().impuesto(Impuesto.iva(codigo, "7.00"))).generar();

        assertThat(hallazgos("LINEA-TARIFA-CODIGO", bien)).isEmpty();
        assertThat(hallazgos("LINEA-TARIFA-CODIGO", mal)).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource({"05,0.00", "06,4.00", "07,8.00"})
    void lasTarifasTransitoriasSoloVanEnNotas(String codigo, String porcentaje) {
        LineaCaso transitoria = linea().impuesto(Impuesto.iva(codigo, porcentaje));

        assertThat(hallazgos("LINEA-TARIFA-CODIGO", con(transitoria))).hasSize(1);
        assertThat(hallazgos("LINEA-TARIFA-CODIGO",
                GeneradorComprobantes.tiquete().detalle(transitoria).generar())).hasSize(1);
        assertThat(hallazgos("LINEA-TARIFA-CODIGO",
                GeneradorComprobantes.notaDebito().detalle(transitoria).generar())).isEmpty();
    }

    @Test
    void ivaSinCodigoDeTarifaYCementoConOtraTarifa() {
        assertThat(hallazgos("LINEA-TARIFA-CODIGO",
                Mutaciones.eliminar(factura(), "DetalleServicio/LineaDetalle[1]/Impuesto/CodigoTarifaIVA")))
                .hasSize(1);
        assertThat(hallazgos("LINEA-TARIFA-CODIGO",
                con(linea().impuesto(Impuesto.de("12").tarifa(null, "13.00")).impuesto(Impuesto.iva()))))
                .hasSize(1);
    }

    static Stream<LineaCaso> especificos() {
        return Stream.of(combustible(), licor(), refresco(), jabon(), tabaco(), usado(), cemento(),
                linea().impuesto(Impuesto.de("07").tarifa("08", "13.00")));
    }

    @ParameterizedTest
    @MethodSource("especificos")
    void cadaFormulaDeImpuestoDetectaUnMontoDistinto(LineaCaso conImpuesto) {
        String xml = con(conImpuesto);
        String ruta = LINEA + "Impuesto[1]/Monto";

        assertThat(hallazgos("LINEA-IMPUESTO", xml)).isEmpty();
        assertThat(hallazgos("LINEA-IMPUESTO", mas(xml, ruta, "1.00000"))).hasSize(1);
    }

    @Test
    void enBebidasSeAdmiteElCocienteRedondeado() {
        // 20/330 = 0,06061 a 5 decimales; por 600 000 unidades da 36 366.
        assertThat(hallazgos("LINEA-IMPUESTO", Mutaciones.reemplazarTexto(con(refresco()),
                LINEA + "Impuesto[1]/Monto", "36366.00000"))).isEmpty();
    }

    @Test
    void sinLosDatosDeLaFormulaNoSeCompara() {
        String sinDatos = Mutaciones.eliminar(con(combustible()), LINEA + "Impuesto[1]/DatosImpuestoEspecifico");
        String volumenCero = Mutaciones.reemplazarTexto(con(refresco()),
                LINEA + "Impuesto[1]/DatosImpuestoEspecifico/VolumenUnidadConsumo", "0.00");
        String otros = con(linea().impuesto(Impuesto.de("99").declararMonto("77.00000")).impuesto(Impuesto.iva()));

        assertThat(hallazgos("LINEA-IMPUESTO", sinDatos)).isEmpty();
        assertThat(hallazgos("LINEA-IMPUESTO", volumenCero)).isEmpty();
        assertThat(hallazgos("LINEA-IMPUESTO", otros)).isEmpty();
    }

    @Test
    void tarifaExentaExigeMontoCero() {
        String xml = con(linea().impuesto(Impuesto.iva("10", "13.00").declararMonto("260.00000")));

        assertThat(hallazgos("LINEA-IMPUESTO", xml)).hasSize(1);
    }

    @Test
    void enRegaliaElIvaSaleDelMontoTotal() {
        String xml = con(linea(), regalia());

        assertThat(hallazgos("LINEA-IMPUESTO", Mutaciones.reemplazarTexto(xml,
                "DetalleServicio/LineaDetalle[2]/Impuesto/Monto", "0.00000"))).hasSize(1);
    }

    @Test
    void conMontoDeExportacionNoSeComparaEseImpuesto() {
        String xml = GeneradorComprobantes.notaCredito().detalle(linea()).generar();
        xml = Mutaciones.reemplazarTexto(xml, LINEA + "Impuesto/Monto", "1.00000");
        xml = Mutaciones.insertarDespues(xml, LINEA + "Impuesto/Monto",
                "<MontoExportacion>260.00000</MontoExportacion>");

        assertThat(hallazgos("LINEA-IMPUESTO", xml)).isEmpty();
    }

    @Test
    void exoneracionQueNoCuadraOQueSuperaElImpuesto() {
        String xml = con(linea().impuesto(Impuesto.iva().exonerar("4.00")));
        String ruta = LINEA + "Impuesto/Exoneracion/MontoExoneracion";

        assertThat(hallazgos("LINEA-EXONERACION", mas(xml, ruta, "0.01000"))).isEmpty();
        assertThat(hallazgos("LINEA-EXONERACION", mas(xml, ruta, "0.02000"))).hasSize(1);
        assertThat(hallazgos("LINEA-EXONERACION", Mutaciones.reemplazarTexto(xml, ruta, "261.00000")))
                .singleElement().satisfies(h -> assertThat(h.mensaje()).contains("más que el impuesto"));
    }

    @Test
    void exoneracionEnSurtidoSoloTieneTope() {
        String xml = con(surtido().impuesto(Impuesto.de("01").exonerar("0.00").declararExoneracion("100.00000")));
        String ruta = LINEA + "Impuesto/Exoneracion/MontoExoneracion";

        assertThat(hallazgos("LINEA-EXONERACION", xml)).isEmpty();
        assertThat(hallazgos("RESUMEN-DESGLOSE-IMPUESTO", xml)).isEmpty();
        assertThat(hallazgos("LINEA-EXONERACION", Mutaciones.reemplazarTexto(xml, ruta, "421.00000"))).hasSize(1);
    }

    @Test
    void impuestoNetoRestaExoneracionYAsumido() {
        for (String xml : List.of(con(linea().impuesto(Impuesto.iva().exonerar("4.00"))), con(linea(), regalia()))) {
            String ruta = xml.contains("Exoneracion") ? LINEA + "ImpuestoNeto"
                    : "DetalleServicio/LineaDetalle[2]/ImpuestoNeto";

            assertThat(hallazgos("LINEA-IMPUESTO-NETO", xml)).isEmpty();
            assertThat(hallazgos("LINEA-IMPUESTO-NETO", Mutaciones.reemplazarTexto(xml, ruta, "260.00000")))
                    .hasSize(1);
        }
    }

    // ---------------------------------------------------------------- reglas de resumen

    @Test
    void totalesPorServicioYMercanciaYTotalAusente() {
        String xml = con(linea(), linea().servicio());

        assertThat(hallazgos("RESUMEN-TOTALES-VENTA", Mutaciones.eliminar(xml, RESUMEN + "TotalServGravados")))
                .extracting(Hallazgo::mensaje)
                .anySatisfy(m -> assertThat(m).contains("Falta TotalServGravados").contains("2000"));
        assertThat(hallazgos("RESUMEN-TOTALES-VENTA", mas(xml, RESUMEN + "TotalVenta", "1.00000"))).hasSize(1);
    }

    @Test
    void unTotalExoneradoSinExoneracionesSeReporta() {
        String xml = Mutaciones.insertarAntes(factura(), RESUMEN + "TotalGravado",
                "<TotalMercExonerada>5.00000</TotalMercExonerada>");

        assertThat(hallazgos("RESUMEN-TOTALES-VENTA", xml)).extracting(Hallazgo::mensaje)
                .anySatisfy(m -> assertThat(m).startsWith("TotalMercExonerada es 5"));
    }

    /** Mueve el gravado de mercancías junto con los totales que lo suman. */
    private static String masGravado(String xml, String delta) {
        for (String total : List.of("TotalMercanciasGravadas", "TotalGravado", "TotalVenta")) {
            xml = mas(xml, RESUMEN + total, delta);
        }
        return xml;
    }

    private static List<String> mensajesDeTotales(String xml) {
        return hallazgos("RESUMEN-TOTALES-VENTA", xml).stream().map(Hallazgo::mensaje).toList();
    }

    static Stream<LineaCaso> sinClasificar() {
        return Stream.of(usado(),
                linea().impuesto(Impuesto.de("99").declararMonto("77.00000")),
                linea().cabys("12345678901AB"));
    }

    @ParameterizedTest
    @MethodSource("sinClasificar")
    void unaLineaSinClasificarAcotaElTotalEntreLoConocidoYConElla(LineaCaso rara) {
        // Una línea gravada de 2000 y otra de 2000 que no se sabe dónde va.
        String xml = con(linea(), rara);
        BigDecimal actual = new BigDecimal(Mutaciones.leerTexto(xml, RESUMEN + "TotalMercanciasGravadas"));

        for (String dentro : List.of("1999.99", "2000", "3000", "4000", "4000.01")) {
            String delta = new BigDecimal(dentro).subtract(actual).toPlainString();
            assertThat(mensajesDeTotales(masGravado(xml, delta))).as("gravado %s", dentro).isEmpty();
        }
        for (String fuera : List.of("1999.98", "4000.02", "104000")) {
            String delta = new BigDecimal(fuera).subtract(actual).toPlainString();
            assertThat(mensajesDeTotales(masGravado(xml, delta))).as("gravado %s", fuera)
                    .singleElement().asString().contains("TotalMercanciasGravadas").contains("2000").contains("4000");
        }
    }

    @Test
    void sinElMontoTotalDeUnaLineaNoSeAcota() {
        String xml = con(linea(), linea());
        xml = Mutaciones.reemplazarTexto(xml, "DetalleServicio/LineaDetalle[2]/MontoTotal", "mil");

        assertThat(mensajesDeTotales(masGravado(xml, "100000"))).isEmpty();
    }

    // ---------------------------------------------------------------- totales con exoneración

    @ParameterizedTest
    @CsvSource({"false,TotalMercanciasGravadas", "true,TotalServGravados"})
    void conExoneracionUnGravadoInfladoSigueSiendoError(boolean servicio, String total) {
        LineaCaso exonerada = linea().impuesto(Impuesto.iva().exonerar("4.00"));
        LineaCaso otra = linea();
        String xml = servicio ? con(exonerada.servicio(), otra.servicio()) : con(exonerada, otra);
        for (String ruta : List.of(total, "TotalGravado", "TotalVenta", "TotalVentaNeta", "TotalComprobante",
                "MedioPago/TotalMedioPago")) {
            xml = mas(xml, RESUMEN + ruta, "100000");
        }

        assertThat(todos(xml)).filteredOn(h -> h.severidad() == Severidad.ERROR)
                .extracting(Hallazgo::reglaId).containsExactly("RESUMEN-TOTALES-VENTA");
    }

    @Test
    void conExoneracionElRepartoDistintoSoloEsAviso() {
        String xml = con(linea().impuesto(Impuesto.iva().exonerar("4.00")));
        xml = mas(mas(xml, RESUMEN + "TotalMercanciasGravadas", "-100"), RESUMEN + "TotalMercExonerada", "100");
        xml = mas(mas(xml, RESUMEN + "TotalGravado", "-100"), RESUMEN + "TotalExonerado", "100");

        assertThat(todos(xml)).extracting(Hallazgo::reglaId)
                .containsExactly("RESUMEN-EXONERACION", "RESUMEN-EXONERACION");
    }

    @Test
    void elRedondeoPorLineaDeLaExoneracionNoSeAcumulaComoError() {
        LineaCaso[] lineas = new LineaCaso[300];
        for (int i = 0; i < lineas.length; i++) {
            lineas[i] = LineaCaso.de("1", "0.27000").impuesto(Impuesto.iva().exonerar("6.50"));
        }
        // 40,5 gravados y 40,5 exonerados; a 2 decimales por línea salen 39 y 42.
        String exacto = con(lineas);
        String redondeado = mas(mas(exacto, RESUMEN + "TotalMercanciasGravadas", "-1.5"),
                RESUMEN + "TotalMercExonerada", "1.5");
        redondeado = mas(mas(redondeado, RESUMEN + "TotalGravado", "-1.5"), RESUMEN + "TotalExonerado", "1.5");

        assertThat(todos(exacto)).isEmpty();
        assertThat(todos(redondeado)).isEmpty();
        assertThat(hallazgos("RESUMEN-EXONERACION", mas(exacto, RESUMEN + "TotalMercExonerada", "3.01")))
                .hasSize(1);
        // Cada línea con las dos partes redondeadas hacia arriba: la suma sobra un céntimo por línea.
        assertThat(todos(masGravado(exacto, "3"))).extracting(Hallazgo::reglaId)
                .doesNotContain("RESUMEN-TOTALES-VENTA");
    }

    @Test
    void unMontoIlegibleNoProduceSumasParciales() {
        String xml = Mutaciones.reemplazarTexto(factura(), LINEA + "MontoTotal", "mil");
        xml = Mutaciones.reemplazarTexto(xml, LINEA + "ImpuestoNeto", "1e9");
        xml = Mutaciones.reemplazarTexto(xml, LINEA + "Impuesto/Monto", "9".repeat(5000));

        assertThat(todos(xml)).extracting(Hallazgo::reglaId).containsOnly("XSD");
    }

    @Test
    void resumenDeExoneracionRepartePorLinea() {
        String xml = con(linea().impuesto(Impuesto.iva().exonerar("4.00")), linea(),
                linea().servicio().impuesto(Impuesto.iva().exonerar("13.00")));

        assertThat(todos(xml)).isEmpty();
        assertThat(hallazgos("RESUMEN-EXONERACION", mas(xml, RESUMEN + "TotalServExonerado", "1.00000")))
                .hasSize(1);
        assertThat(hallazgos("RESUMEN-EXONERACION", Mutaciones.eliminar(xml, RESUMEN + "TotalMercExonerada")))
                .singleElement().satisfies(h -> assertThat(h.mensaje()).contains("Falta TotalMercExonerada"));
    }

    @Test
    void sumasDeDescuentosImpuestoAsumidoYCargosAusentes() {
        assertThat(hallazgos("RESUMEN-DESCUENTOS", Mutaciones.eliminar(factura(), RESUMEN + "TotalDescuentos")))
                .hasSize(1);
        assertThat(hallazgos("RESUMEN-IMPUESTO", Mutaciones.eliminar(factura(), RESUMEN + "TotalImpuesto")))
                .hasSize(1);
        assertThat(hallazgos("RESUMEN-IMPUESTO-ASUMIDO",
                Mutaciones.eliminar(con(linea(), regalia()), RESUMEN + "TotalImpAsumEmisorFabrica"))).hasSize(1);
        assertThat(hallazgos("RESUMEN-OTROS-CARGOS", Mutaciones.eliminar(
                GeneradorComprobantes.factura().cargo("10.00000").generar(), RESUMEN + "TotalOtrosCargos")))
                .hasSize(1);
    }

    @Test
    void sinImpuestoAsumidoEnLasLineasNoSeRevisaSuTotal() {
        String xml = Mutaciones.insertarAntes(factura(), RESUMEN + "MedioPago",
                "<TotalImpAsumEmisorFabrica>5.00000</TotalImpAsumEmisorFabrica>");

        assertThat(todos(xml)).isEmpty();
    }

    @Test
    void desgloseAusenteDeMasYDeMenos() {
        String xml = con(linea(), linea().impuesto(Impuesto.iva("04", "4.00")));
        String sinUno = Mutaciones.eliminar(xml, RESUMEN + "TotalDesgloseImpuesto[2]");

        assertThat(hallazgos("RESUMEN-DESGLOSE-IMPUESTO", sinUno))
                .singleElement().satisfies(h -> assertThat(h.mensaje()).contains("01 con tarifa 04"));
        assertThat(hallazgos("RESUMEN-DESGLOSE-IMPUESTO",
                Mutaciones.eliminar(sinUno, RESUMEN + "TotalDesgloseImpuesto")))
                .singleElement().satisfies(h -> assertThat(h.mensaje()).contains("falta TotalDesgloseImpuesto"));
        assertThat(hallazgos("RESUMEN-DESGLOSE-IMPUESTO", Mutaciones.reemplazarTexto(xml,
                RESUMEN + "TotalDesgloseImpuesto[2]/CodigoTarifaIVA", "02")))
                .extracting(Hallazgo::mensaje)
                .anySatisfy(m -> assertThat(m).contains("Falta el desglose"))
                .anySatisfy(m -> assertThat(m).contains("ninguna línea usa"));
    }

    @Test
    void unParConMontoCeroPuedeFaltarEnElDesglose() {
        String xml = con(linea(), linea().impuesto(Impuesto.iva("10", "0.00")));

        assertThat(todos(Mutaciones.eliminar(xml, RESUMEN + "TotalDesgloseImpuesto[2]"))).isEmpty();
    }

    @Test
    void elDesgloseRestaLaExoneracionYPoneEnCeroLoAsumido() {
        String exonerado = con(linea().impuesto(Impuesto.iva().exonerar("4.00")));
        String asumido = con(linea(), regalia());
        String ruta = RESUMEN + "TotalDesgloseImpuesto/TotalMontoImpuesto";

        assertThat(Mutaciones.leerTexto(exonerado, ruta)).isEqualTo("180.00000");
        assertThat(Mutaciones.leerTexto(asumido, ruta)).isEqualTo("260.00000");
        assertThat(hallazgos("RESUMEN-DESGLOSE-IMPUESTO",
                Mutaciones.reemplazarTexto(exonerado, ruta, "260.00000"))).hasSize(1);
        assertThat(hallazgos("RESUMEN-DESGLOSE-IMPUESTO",
                Mutaciones.reemplazarTexto(asumido, ruta, "520.00000"))).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource({"260.00000,0", "520.00000,0", "400.00000,0", "259.00000,1", "521.00000,1"})
    void conImpuestoAsumidoEnParteElDesgloseAdmiteUnRango(String declarado, int esperados) {
        String xml = con(linea(), linea().declararAsumido("100.00000"));

        assertThat(hallazgos("RESUMEN-DESGLOSE-IMPUESTO", Mutaciones.reemplazarTexto(xml,
                RESUMEN + "TotalDesgloseImpuesto/TotalMontoImpuesto", declarado))).hasSize(esperados);
    }

    @Test
    void elDesgloseDeSurtidoUsaLosImpuestosDeLosComponentes() {
        String xml = con(surtido());

        assertThat(Mutaciones.leerTexto(xml, RESUMEN + "TotalDesgloseImpuesto[1]/TotalMontoImpuesto"))
                .isEqualTo("260.00000");
        assertThat(hallazgos("RESUMEN-DESGLOSE-IMPUESTO",
                mas(xml, RESUMEN + "TotalDesgloseImpuesto[1]/TotalMontoImpuesto", "1.00000"))).hasSize(1);
    }

    @Test
    void elTotalDelComprobanteCuadraConLosMediosDePago() {
        String xml = GeneradorComprobantes.factura().detalle(linea()).conTarjeta("1000.00000").generar();

        List<Hallazgo> h = hallazgos("RESUMEN-COMPROBANTE",
                mas(xml, RESUMEN + "MedioPago[1]/TotalMedioPago", "5.00000"));

        assertThat(h).singleElement().satisfies(x -> assertThat(x.mensaje()).contains("2260").contains("2265"));
    }

    @Test
    void elIvaDevueltoSeRestaComoViene() {
        String xml = GeneradorComprobantes.factura().detalle(linea()).ivaDevuelto("100.00000").generar();

        assertThat(todos(xml)).isEmpty();
        assertThat(hallazgos("RESUMEN-COMPROBANTE",
                Mutaciones.reemplazarTexto(xml, RESUMEN + "TotalIVADevuelto", "50.00000"))).hasSize(1);
    }

    // ---------------------------------------------------------------- robustez

    @Test
    void nodosRepetidosSeRevisanTodos() {
        String xml = Mutaciones.insertarDespues(factura(), LINEA + "MontoTotalLinea",
                "<MontoTotalLinea>1.00000</MontoTotalLinea>");

        assertThat(hallazgos("LINEA-TOTAL", xml)).hasSize(1);
    }

    @Test
    void sinDetalleNiResumenNoHayHallazgosDeCalculo() {
        String xml = Mutaciones.eliminar(Mutaciones.eliminar(factura(), "DetalleServicio"), "ResumenFactura");

        assertThat(todos(xml)).extracting(Hallazgo::reglaId)
                .noneMatch(id -> id.startsWith("LINEA-") || id.startsWith("RESUMEN-"));
    }

    @Test
    void milesDeLineasEImpuestosSeRevisanEnTiempoRazonable() {
        LineaCaso[] lineas = new LineaCaso[8000];
        for (int i = 0; i < lineas.length; i++) {
            lineas[i] = linea().declararMontoTotal("1.00000").declararNeto("7.00000");
        }
        LineaCaso cargada = linea();
        for (int i = 0; i < 8000; i++) {
            cargada.impuesto(Impuesto.iva().exonerar("4.00")).descuento("0.00001", "99");
        }
        String muchas = con(lineas);
        String ancha = con(cargada);

        assertTimeoutPreemptively(Duration.ofSeconds(30), () -> {
            assertThat(hallazgos("LINEA-MONTO-TOTAL", muchas)).hasSize(101);
            todos(ancha);
        });
    }
}
