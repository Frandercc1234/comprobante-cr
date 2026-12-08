package io.github.frandercc1234.comprobantecr;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.casos.Mutaciones;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * FIRMA-PRESENTE reemplaza al error XSD por ds:Signature faltante, y la opción "sin firma" quita los dos sin
 * ocultar nada más (ADR 0004).
 */
class ValidadorFirmaTest {

    private static final Validador POR_DEFECTO = Validador.porDefecto();
    private static final Validador SIN_FIRMA =
            Validador.porDefecto().conOpciones(OpcionesValidacion.porDefecto().conExigirFirma(false));

    private static String sinFirma(TipoComprobante tipo) {
        return FirmaDePrueba.sinRelleno(GeneradorComprobantes.de(tipo).generar());
    }

    private static Resultado validar(Validador v, String xml) {
        return v.validar(xml.getBytes(StandardCharsets.UTF_8));
    }

    private static List<String> ids(Resultado r) {
        return r.hallazgos().stream().map(Hallazgo::reglaId).toList();
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void sinFirma_porDefecto_unSoloFirmaPresenteYNingunXsd(TipoComprobante tipo) {
        Resultado r = validar(POR_DEFECTO, sinFirma(tipo));

        assertThat(ids(r)).containsExactly("FIRMA-PRESENTE");
        assertThat(r.valido()).isFalse();
        assertThat(r.sinFirma()).isFalse();
        assertThat(r.hallazgos().get(0).ubicacion().linea()).isEqualTo(2); // la raíz
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void sinFirma_conLaOpcion_ningunHallazgoYElResultadoLoDice(TipoComprobante tipo) {
        Resultado r = validar(SIN_FIRMA, sinFirma(tipo));

        assertThat(r.hallazgos()).isEmpty();
        assertThat(r.valido()).isTrue();
        assertThat(r.sinFirma()).isTrue();
    }

    @Test
    void faltaResumenFacturaJustoAntesDeLaFirma_esteErrorXsdSiempreSale() {
        String xml = Mutaciones.eliminar(sinFirma(TipoComprobante.FACTURA), "ResumenFactura");

        Resultado porDefecto = validar(POR_DEFECTO, xml);
        Resultado sin = validar(SIN_FIRMA, xml);

        List<Hallazgo> xsdPorDefecto = porDefecto.hallazgos().stream().filter(h -> h.reglaId().equals("XSD")).toList();
        assertThat(xsdPorDefecto).singleElement().satisfies(h -> assertThat(h.mensaje()).contains("ResumenFactura"));
        assertThat(ids(porDefecto)).containsOnlyOnce("FIRMA-PRESENTE");
        assertThat(sin.hallazgos()).filteredOn(h -> h.reglaId().equals("XSD")).isEqualTo(xsdPorDefecto);
        assertThat(ids(sin)).doesNotContain("FIRMA-PRESENTE");
        assertThat(sin.valido()).isFalse();
    }

    @Test
    void faltaResumenFacturaConFirma_elErrorXsdTambienSale() {
        String xml = Mutaciones.eliminar(GeneradorComprobantes.factura().generar(), "ResumenFactura");

        assertThat(validar(SIN_FIRMA, xml).hallazgos())
                .anyMatch(h -> h.reglaId().equals("XSD") && h.mensaje().contains("ResumenFactura"));
    }

    @Test
    void otrosErroresXsdSeReportanConLaOpcion() {
        String xml = Mutaciones.reemplazarTexto(sinFirma(TipoComprobante.TIQUETE), "Clave", "123");

        Resultado r = validar(SIN_FIRMA, xml);

        assertThat(r.hallazgos()).anyMatch(h -> h.reglaId().equals("XSD") && h.ubicacion().xpath().endsWith("/Clave"));
        assertThat(ids(r)).doesNotContain("FIRMA-PRESENTE");
    }

    @Test
    void unaFirmaPresentePeroIncompleta_reportaXsdYFirmaIntegridadAunSinExigirla() {
        String xml = GeneradorComprobantes.factura().generar()
                .replaceAll("(?s)<ds:SignatureValue>.*</ds:SignatureValue>", "");

        List<String> ids = ids(validar(SIN_FIRMA, xml));

        assertThat(ids).contains("XSD", "FIRMA-INTEGRIDAD").doesNotContain("FIRMA-PRESENTE");
    }

    @Test
    void laFirmaDeRellenoNoVerifica_niConLaOpcionSinFirma() {
        // Los XML commiteados traen una firma de relleno: con o sin la opción, FIRMA-INTEGRIDAD la rechaza.
        String xml = GeneradorComprobantes.factura().generar();

        assertThat(ids(validar(POR_DEFECTO, xml))).contains("FIRMA-INTEGRIDAD");
        assertThat(ids(validar(SIN_FIRMA, xml))).contains("FIRMA-INTEGRIDAD");
    }

    @Test
    void unaFirmaFueraDeLaRaiz_esErrorXsdFirmaPresenteYFirmaIntegridad() {
        String firmado = FirmaDePrueba.firmar(GeneradorComprobantes.factura().generar());
        int inicio = firmado.indexOf("<ds:Signature");
        int fin = firmado.indexOf("</ds:Signature>") + "</ds:Signature>".length();
        String movido = (firmado.substring(0, inicio) + firmado.substring(fin))
                .replace("</Emisor>", firmado.substring(inicio, fin) + "</Emisor>");

        Resultado r = validar(POR_DEFECTO, movido);

        assertThat(ids(r)).containsOnlyOnce("FIRMA-PRESENTE").containsOnlyOnce("FIRMA-INTEGRIDAD").contains("XSD");
    }
}
