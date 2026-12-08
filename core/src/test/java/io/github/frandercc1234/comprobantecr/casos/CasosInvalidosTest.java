package io.github.frandercc1234.comprobantecr.casos;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Un XML inválido por regla en {@code casos/invalidos/<ID>.xml}: la factura de semilla fija con la menor
 * cantidad de mutaciones que dispara esa regla y ninguna otra. Se valida sin exigir firma (ADR 0004).
 *
 * <p>Para regenerar los archivos:
 * {@code mvn -pl core test -Dtest=CasosInvalidosTest -Dcasos.regenerar=true}.
 */
class CasosInvalidosTest {

    private static final Validador VALIDADOR =
            Validador.porDefecto().conOpciones(OpcionesValidacion.porDefecto().conExigirFirma(false));
    private static final Path CASOS = Path.of("src", "test", "resources", "casos");

    private static final Map<String, UnaryOperator<String>> MUTACIONES = new TreeMap<>(Map.ofEntries(
            // Letra en el código de seguridad (posición 50).
            entry("CLAVE-DIGITOS", xml -> enClave(xml, 50, "A")),
            entry("CLAVE-PAIS", xml -> enClave(xml, 1, "505")),
            // Día 28: la factura de la semilla fija no se emite ese día.
            entry("CLAVE-FECHA", xml -> enClave(xml, 4, "28")),
            entry("CLAVE-EMISOR", xml -> enClave(xml, 10, "003101999999")),
            // Otro número en NumeroConsecutivo; la clave conserva el original.
            entry("CLAVE-CONSECUTIVO",
                    xml -> Mutaciones.reemplazarTexto(xml, "NumeroConsecutivo", "00100001019999999999")),
            entry("CLAVE-SITUACION", xml -> enClave(xml, 42, "4")),
            // Dos mutaciones: consecutivo y clave cambian a la vez para no disparar CLAVE-CONSECUTIVO.
            entry("CONSEC-TIPO", xml -> consecutivoYClave(xml, 9, "04")),
            // Dos mutaciones, por la misma razón: local en cero.
            entry("CONSEC-FORMATO", xml -> consecutivoYClave(xml, 1, "000")),
            // El receptor y no el emisor: así la clave no entra en juego.
            entry("IDENT-FORMATO",
                    xml -> Mutaciones.reemplazarTexto(xml, "Receptor/Identificacion/Numero", "1-0000-0000")),
            entry("CORREO-FORMATO",
                    xml -> Mutaciones.reemplazarTexto(xml, "Receptor/CorreoElectronico", "persona.example.org")),
            entry("TELEFONO-FORMATO",
                    xml -> Mutaciones.reemplazarTexto(xml, "Emisor/Telefono/NumTelefono", "1000000")),
            entry("FECHA-FORMATO", xml -> Mutaciones.reemplazarTexto(xml, "FechaEmision",
                    Mutaciones.leerTexto(xml, "FechaEmision").replace("-06:00", ""))),
            // Año 2099 en la fecha y en la clave, para que sigan coincidiendo.
            entry("FECHA-FUTURA", xml -> enClave(Mutaciones.reemplazarTexto(xml, "FechaEmision",
                    "2099" + Mutaciones.leerTexto(xml, "FechaEmision").substring(4)), 8, "99")),
            // Código 99 sin CondicionVentaOtros.
            entry("CONDICION-VENTA", xml -> Mutaciones.reemplazarTexto(xml, "CondicionVenta", "99")),
            entry("CONDICION-VENTA-13", xml -> Mutaciones.reemplazarTexto(xml, "CondicionVenta", "13")),
            entry("MONEDA-TIPO-CAMBIO", xml -> Mutaciones.reemplazarTexto(xml,
                    "ResumenFactura/CodigoTipoMoneda/TipoCambio", "2.00000")),
            // El primer dígito se conserva: la línea sigue siendo mercancía.
            entry("CABYS-FORMATO", xml -> Mutaciones.reemplazarTexto(xml,
                    "DetalleServicio/LineaDetalle[1]/CodigoCABYS", "123456789012A")),
            entry("MEDIO-PAGO",
                    xml -> Mutaciones.reemplazarTexto(xml, "ResumenFactura/MedioPago/TipoMedioPago", "99")),
            entry("OTROS-CARGOS", CasosInvalidosTest::cargoOtrosSinDetalle),
            // Referencia completa cuyo Numero no es una clave.
            entry("REFERENCIA-DATOS", xml -> Mutaciones.insertarDespues(xml, "ResumenFactura", """
                    <InformacionReferencia>
                      <TipoDocIR>01</TipoDocIR>
                      <Numero>123</Numero>
                      <FechaEmisionIR>2026-04-30T10:00:00-06:00</FechaEmisionIR>
                      <Codigo>04</Codigo>
                      <Razon>Referencia de ejemplo</Razon>
                    </InformacionReferencia>""".stripTrailing())),
            // Venta a crédito con plazo cero.
            entry("VALOR-POSITIVO", xml -> Mutaciones.insertarAntes(
                    Mutaciones.reemplazarTexto(xml, "CondicionVenta", "02"),
                    "DetalleServicio", "<PlazoCredito>0</PlazoCredito>"))));

    /** Un cargo de tipo 99 sin su descripción, con los totales ajustados para que el resumen siga cuadrando. */
    private static String cargoOtrosSinDetalle(String xml) {
        BigDecimal cargo = new BigDecimal("100.00000");
        String total = new BigDecimal(Mutaciones.leerTexto(xml, "ResumenFactura/TotalComprobante"))
                .add(cargo).toPlainString();
        String conCargo = Mutaciones.insertarAntes(xml, "ResumenFactura", """
                <OtrosCargos>
                  <TipoDocumentoOC>99</TipoDocumentoOC>
                  <Detalle>Cargo de ejemplo</Detalle>
                  <MontoCargo>100.00000</MontoCargo>
                </OtrosCargos>""".stripTrailing());
        conCargo = Mutaciones.insertarAntes(conCargo, "ResumenFactura/MedioPago",
                "<TotalOtrosCargos>" + cargo.toPlainString() + "</TotalOtrosCargos>");
        conCargo = Mutaciones.reemplazarTexto(conCargo, "ResumenFactura/MedioPago/TotalMedioPago", total);
        return Mutaciones.reemplazarTexto(conCargo, "ResumenFactura/TotalComprobante", total);
    }

    /** Escribe {@code nuevo} en la clave a partir de la posición indicada, contada desde 1. */
    private static String enClave(String xml, int posicion, String nuevo) {
        return Mutaciones.reemplazarTexto(xml, "Clave",
                sobrescribir(Mutaciones.leerTexto(xml, "Clave"), posicion, nuevo));
    }

    /** Cambia el consecutivo desde la posición dada y lleva el resultado a las posiciones 22-41 de la clave. */
    private static String consecutivoYClave(String xml, int posicion, String nuevo) {
        String consecutivo = sobrescribir(Mutaciones.leerTexto(xml, "NumeroConsecutivo"), posicion, nuevo);
        return enClave(Mutaciones.reemplazarTexto(xml, "NumeroConsecutivo", consecutivo), 22, consecutivo);
    }

    private static String sobrescribir(String valor, int posicion, String nuevo) {
        return valor.substring(0, posicion - 1) + nuevo + valor.substring(posicion - 1 + nuevo.length());
    }

    static Stream<String> reglas() {
        return MUTACIONES.keySet().stream();
    }

    private static byte[] generar(String reglaId) {
        String base = GeneradorComprobantes.factura()
                .semilla(GeneradorComprobantes.SEMILLA_CASOS)
                .lineas(GeneradorComprobantes.LINEAS_CASOS)
                .generar();
        return MUTACIONES.get(reglaId).apply(base).getBytes(StandardCharsets.UTF_8);
    }

    private static Path archivo(String reglaId) {
        return CASOS.resolve("invalidos").resolve(reglaId + ".xml");
    }

    @ParameterizedTest
    @MethodSource("reglas")
    void elArchivoCommiteadoEsIdenticoALoGenerado(String reglaId) throws Exception {
        byte[] generado = generar(reglaId);
        if (Boolean.getBoolean("casos.regenerar")) {
            Files.createDirectories(archivo(reglaId).getParent());
            Files.write(archivo(reglaId), generado);
        }

        assertThat(Files.readAllBytes(archivo(reglaId)))
                .as("%s esta desactualizado: regenerar con -Dcasos.regenerar=true", archivo(reglaId))
                .isEqualTo(generado);
    }

    @ParameterizedTest
    @MethodSource("reglas")
    void cadaCasoDisparaSuReglaYNadaMas(String reglaId) {
        // Se valida lo generado, que la otra prueba compara byte a byte con el archivo: así no importa el orden.
        assertThat(VALIDADOR.validar(generar(reglaId)).hallazgos()).extracting(Hallazgo::reglaId).containsExactly(reglaId);
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void losValidosNoDisparanNada(TipoComprobante tipo) throws Exception {
        String nombre = switch (tipo) {
            case FACTURA -> "factura.xml";
            case NOTA_DEBITO -> "nota-debito.xml";
            case NOTA_CREDITO -> "nota-credito.xml";
            case TIQUETE -> "tiquete.xml";
        };

        assertThat(VALIDADOR.validar(Files.readAllBytes(CASOS.resolve("validos").resolve(nombre))).hallazgos())
                .isEmpty();
    }
}
