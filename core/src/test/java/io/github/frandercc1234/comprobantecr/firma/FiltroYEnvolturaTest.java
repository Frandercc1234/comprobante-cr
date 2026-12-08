package io.github.frandercc1234.comprobantecr.firma;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import io.github.frandercc1234.comprobantecr.Firmador;
import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.apache.xml.security.signature.XMLSignature;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;

/**
 * Revisión del paso 10: el digest del filtro XPath del Anexo se calcula sin el {@code TransformXPath} de
 * Santuario (que es cuadrático) y da lo mismo que él; las firmas fuera de lugar y el contenido ajeno dentro
 * de una firma se reportan; y otros detalles de robustez.
 */
class FiltroYEnvolturaTest {

    private static final String NS_FACTURA = TipoComprobante.FACTURA.namespace();

    private static String factura() {
        return FirmaDePrueba.sinRelleno(GeneradorComprobantes.factura().generar());
    }

    private static FirmaArtesanal conFiltro() {
        FirmaArtesanal a = new FirmaArtesanal();
        a.filtroXPathDelAnexo = true;
        return a;
    }

    private static VerificacionFirma verificar(String xml) {
        return Firmador.verificar(xml.getBytes(StandardCharsets.UTF_8));
    }

    private static boolean es(Hallazgo h, String id, String variante) {
        String patron = Mensajes.texto(id + "." + variante + ".mensaje");
        int corte = patron.indexOf('{');
        return h.reglaId().equals(id) && h.mensaje().startsWith(corte < 0 ? patron : patron.substring(0, corte));
    }

    // ------------------------------------------------- Equivalencia con Santuario

    /** DOM con comentarios, como lo arma un parser común: así se prueba también que URI="" los excluye. */
    private static Document dom(String xml) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return f.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }

    private static Element primero(Element padre, String local) {
        for (Node n = padre.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e && VerificadorFirma.NAMESPACE_DS.equals(e.getNamespaceURI())
                    && local.equals(e.getLocalName())) {
                return e;
            }
        }
        return null;
    }

    /**
     * Para cada firma de la raíz, el digest de la referencia URI="" calculado a mano coincide con el que
     * calcula Santuario ejecutando el TransformXPath, y ambos dan {@code esperado}.
     */
    private static void mismoResultadoQueSantuario(String xml, boolean esperado) throws Exception {
        Document d = dom(xml);
        List<Element> firmas = VerificadorFirma.firmasDe(d.getDocumentElement());
        assertThat(firmas).isNotEmpty();
        for (Element firma : firmas) {
            Element referencia = primero(primero(firma, "SignedInfo"), "Reference");
            boolean santuario = new XMLSignature(firma, "", false).getSignedInfo().item(0).verify();
            byte[] declarado = Base64.getMimeDecoder().decode(primero(referencia, "DigestValue").getTextContent());
            boolean propio = MessageDigest.isEqual(VerificadorFirma.digestDelFiltroDelAnexo(d, referencia), declarado);
            assertThat(propio).as("cálculo propio igual a Santuario").isEqualTo(santuario);
            assertThat(propio).isEqualTo(esperado);
        }
    }

    @Test
    void elFiltroCalculadoAMano_daLoMismoQueSantuario_c14n() throws Exception {
        String firmado = conFiltro().firmar(factura());

        mismoResultadoQueSantuario(firmado, true);
        assertThat(verificar(firmado).hallazgos()).isEmpty();
    }

    @Test
    void elFiltroCalculadoAMano_daLoMismoQueSantuario_variasTransformacionesYExcC14nConComentarios() throws Exception {
        FirmaArtesanal a = conFiltro();
        a.canonicalizacion = VerificadorFirma.EXC_C14N;
        a.canonicalizacionDocumento = VerificadorFirma.EXC_C14N_COMENTARIOS;
        a.envelopedTrasFiltro = true;
        // Una instrucción de procesamiento dentro de la raíz sí queda firmada.
        String xml = factura().replace("<Clave>", "<?proceso dato=\"1\"?>\n  <Clave>");

        String firmado = a.firmar(xml);

        assertThat(firmado).contains(VerificadorFirma.XPATH, VerificadorFirma.ENVELOPED, VerificadorFirma.EXC_C14N_COMENTARIOS);
        mismoResultadoQueSantuario(firmado, true);
        assertThat(verificar(firmado).hallazgos()).isEmpty();
        mismoResultadoQueSantuario(firmado.replace("dato=\"1\"", "dato=\"2\""), false);
    }

    @Test
    void elFiltroCalculadoAMano_daLoMismoQueSantuario_dosFirmas() throws Exception {
        FirmaArtesanal receptor = conFiltro();
        receptor.credencial = FirmaDePrueba.credencial(2048, "CN=Receptor Ficticio,O=Persona Ejemplo,C=CR");

        String dos = receptor.firmar(conFiltro().firmar(factura()));

        mismoResultadoQueSantuario(dos, true);
        assertThat(verificar(dos).hallazgos()).isEmpty();
    }

    @Test
    void elFiltroCalculadoAMano_daLoMismoQueSantuario_comentariosEInstruccionesFueraDeLaRaiz() throws Exception {
        String firmado = conFiltro().firmar(factura());
        int raiz = firmado.indexOf("<FacturaElectronica");

        // Los comentarios no cuentan con URI="" (en ningún lugar): ambos siguen verificando.
        String conComentarios = firmado.substring(0, raiz) + "<!-- antes -->\n" + firmado.substring(raiz)
                .replace("<Receptor>", "<!-- dentro --><Receptor>") + "\n<!-- después -->";
        mismoResultadoQueSantuario(conComentarios, true);
        // Una instrucción de procesamiento antes de la raíz sí es parte del documento: ambos fallan.
        mismoResultadoQueSantuario(firmado.substring(0, raiz) + "<?agregada x?>\n" + firmado.substring(raiz), false);
    }

    @Test
    void elFiltroCalculadoAMano_daLoMismoQueSantuario_espaciosAlrededorYDentroDeLaFirma() throws Exception {
        String firmado = conFiltro().firmar(factura());

        // Los espacios junto a la firma son texto del comprobante: cambiarlos rompe el digest en ambos.
        mismoResultadoQueSantuario(firmado.replace("<ds:Signature", "\n    <ds:Signature"), false);
        mismoResultadoQueSantuario(firmado.replace("</ds:Signature>", "</ds:Signature>\n"), false);
        // Dentro de la firma, fuera de lo firmado (después de KeyInfo), no cuentan.
        mismoResultadoQueSantuario(firmado.replace("</ds:KeyInfo>", "</ds:KeyInfo>\n   "), true);
        // Un monto alterado.
        mismoResultadoQueSantuario(firmado.replaceFirst("<TotalComprobante>\\d", "<TotalComprobante>9"), false);
    }

    @Test
    void elFiltroConUnaTransformacionDespuesDeLaCanonicalizacion_seRechaza() throws Exception {
        FirmaArtesanal a = conFiltro();
        a.antesDeFirmar = firma -> {
            Element transforms = primero(primero(primero(firma, "SignedInfo"), "Reference"), "Transforms");
            Element extra = firma.getOwnerDocument().createElementNS(VerificadorFirma.NAMESPACE_DS, "ds:Transform");
            extra.setAttributeNS(null, "Algorithm", VerificadorFirma.ENVELOPED);
            transforms.appendChild(extra);
        };

        String firmado = a.firmar(factura());

        assertThat(verificar(firmado).hallazgos()).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "transformacion"));
    }

    // -------------------------------------------------------------- Tiempos

    /** Repite la primera LineaDetalle hasta que el XML pase de {@code bytes}. */
    private static String inflado(String xml, int bytes) {
        int inicio = xml.indexOf("<LineaDetalle>");
        int fin = xml.indexOf("</LineaDetalle>") + "</LineaDetalle>".length();
        String linea = xml.substring(inicio, fin);
        StringBuilder relleno = new StringBuilder();
        while (relleno.length() + xml.length() < bytes) {
            relleno.append(linea).append('\n');
        }
        return xml.substring(0, inicio) + relleno + xml.substring(inicio);
    }

    @Test
    void unMegaConElFiltroDelAnexo_seRechazaEnMenosDeDosSegundos() throws Exception {
        String firmado = conFiltro().firmar(factura());
        verificar(firmado); // calentamiento
        String atacado = inflado(firmado, 1024 * 1024);

        long inicio = System.nanoTime();
        VerificacionFirma v = assertTimeoutPreemptively(Duration.ofSeconds(2), () -> verificar(atacado));
        long ms = (System.nanoTime() - inicio) / 1_000_000;

        System.out.printf("[tiempos] filtro del Anexo, %d bytes alterados: %d ms%n", atacado.length(), ms);
        assertThat(v.hallazgos()).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "documentoModificado"));

        // La validación completa (XSD, reglas y firma) del mismo XML, como lo haría la API.
        long t0 = System.nanoTime();
        List<Hallazgo> completa = assertTimeoutPreemptively(Duration.ofSeconds(10),
                () -> Validador.porDefecto().validar(atacado.getBytes(StandardCharsets.UTF_8)).hallazgos());
        System.out.printf("[tiempos] validación completa del mismo XML: %d ms%n", (System.nanoTime() - t0) / 1_000_000);
        assertThat(completa).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "documentoModificado"));
    }

    @Test
    void unMegaFirmadoConEnveloped_seFirmaYVerificaRapido() {
        String grande = inflado(factura(), 1024 * 1024);
        Firmador firmador = FirmaDePrueba.firmador();
        firmador.firmar(factura().getBytes(StandardCharsets.UTF_8)); // calentamiento

        long t0 = System.nanoTime();
        byte[] firmado = assertTimeoutPreemptively(Duration.ofSeconds(3),
                () -> firmador.firmar(grande.getBytes(StandardCharsets.UTF_8)));
        long t1 = System.nanoTime();
        VerificacionFirma v = assertTimeoutPreemptively(Duration.ofSeconds(2), () -> Firmador.verificar(firmado));
        long t2 = System.nanoTime();
        byte[] alterado = new String(firmado, StandardCharsets.UTF_8)
                .replaceFirst("<Detalle>", "<Detalle>X").getBytes(StandardCharsets.UTF_8);
        VerificacionFirma malo = assertTimeoutPreemptively(Duration.ofSeconds(2), () -> Firmador.verificar(alterado));
        long t3 = System.nanoTime();

        System.out.printf("[tiempos] enveloped, %d bytes: firmar %d ms, verificar %d ms, verificar alterado %d ms%n",
                firmado.length, (t1 - t0) / 1_000_000, (t2 - t1) / 1_000_000, (t3 - t2) / 1_000_000);
        assertThat(v.hallazgos()).isEmpty();
        assertThat(malo.hallazgos()).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "documentoModificado"));
    }

    @Test
    void unMegaConElFiltroYMuchasFirmasAnidadas_esRapido() throws Exception {
        String firmado = conFiltro().firmar(factura());
        String firmaVacia = "<ds:Signature xmlns:ds=\"" + VerificadorFirma.NAMESPACE_DS + "\"><x/></ds:Signature>";
        StringBuilder muchas = new StringBuilder();
        while (muchas.length() < 1024 * 1024) {
            muchas.append(firmaVacia);
        }
        String atacado = firmado.replace("<DetalleServicio>", "<DetalleServicio>" + muchas);
        verificar(firmado);

        long inicio = System.nanoTime();
        VerificacionFirma v = assertTimeoutPreemptively(Duration.ofSeconds(2), () -> verificar(atacado));
        System.out.printf("[tiempos] filtro del Anexo con %d bytes de firmas anidadas: %d ms%n", atacado.length(),
                (System.nanoTime() - inicio) / 1_000_000);
        assertThat(v.valida()).isFalse();
        assertThat(v.hallazgos()).filteredOn(h -> es(h, "FIRMA-INTEGRIDAD", "firmaFueraDeLugar")).hasSize(1);
    }

    // ------------------------------------------------------------- Envoltura

    @Test
    void contenidoEnvueltoEnUnaFirmaAnidada_trasFirmarConElFiltro_noEsValido() throws Exception {
        String firmado = conFiltro().firmar(factura());
        int inicio = firmado.indexOf("<LineaDetalle>");
        int fin = firmado.indexOf("</LineaDetalle>") + "</LineaDetalle>".length();
        String linea = firmado.substring(inicio, fin).replace("Producto de ejemplo 1", "Linea escondida");
        String escondida = "<ds:Signature xmlns:ds=\"" + VerificadorFirma.NAMESPACE_DS + "\">" + linea + "</ds:Signature>";

        for (String atacado : List.of(
                firmado.replace("</DetalleServicio>", escondida + "</DetalleServicio>"),
                firmado.replace("</Receptor>", escondida + "</Receptor>"))) {
            mismoResultadoQueSantuario(atacado, true); // el digest no lo nota: por eso hace falta la regla
            VerificacionFirma v = verificar(atacado);
            assertThat(v.valida()).isFalse();
            assertThat(v.hallazgos()).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "firmaFueraDeLugar"));
            List<Hallazgo> validacion = Validador.porDefecto().validar(atacado.getBytes(StandardCharsets.UTF_8)).hallazgos();
            assertThat(validacion).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "firmaFueraDeLugar"));
        }
    }

    @Test
    void contenidoDelComprobanteDentroDeLaFirmaDeLaRaiz_noEsValido() throws Exception {
        for (FirmaArtesanal a : List.of(conFiltro(), new FirmaArtesanal())) {
            String firmado = a.firmar(factura());
            String escondida = "<ds:Object><LineaDetalle xmlns=\"" + NS_FACTURA + "\"><NumeroLinea>9</NumeroLinea>"
                    + "</LineaDetalle></ds:Object>";

            VerificacionFirma v = verificar(firmado.replace("</ds:Signature>", escondida + "</ds:Signature>"));

            assertThat(v.valida()).isFalse();
            assertThat(v.hallazgos()).singleElement()
                    .satisfies(h -> assertThat(es(h, "FIRMA-INTEGRIDAD", "contenidoEnFirma")).isTrue())
                    .satisfies(h -> assertThat(h.mensaje()).contains("LineaDetalle"));
        }
    }

    @Test
    void sinNamespaceDentroDeLaFirma_tambienSeReporta() throws Exception {
        String firmado = conFiltro().firmar(factura());

        VerificacionFirma v = verificar(firmado.replace("</ds:Signature>",
                "<ds:Object><TotalComprobante xmlns=\"\">1</TotalComprobante></ds:Object></ds:Signature>"));

        assertThat(v.hallazgos()).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "contenidoEnFirma"));
    }

    // ---------------------------------------------------------------- Menores

    @Test
    void unCertificadoNoPermitidoAntesDelBueno_seDescartaYLaFirmaVerifica() throws Exception {
        String firmado = new FirmaArtesanal().firmar(factura());
        String chico = Base64.getEncoder().encodeToString(
                FirmaDePrueba.credencial(1024, "CN=Otro Ficticio,C=CR").certificado().getEncoded());

        String conDos = firmado.replaceFirst("(<ds:KeyInfo[^>]*>)",
                "$1<ds:X509Data><ds:X509Certificate>" + chico + "</ds:X509Certificate></ds:X509Data>");

        assertThat(conDos).isNotEqualTo(firmado);
        assertThat(verificar(conDos).hallazgos()).isEmpty();
    }

    @Test
    void soloCertificadosNoPermitidos_diceLaLlaveSinProbarla() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        a.credencial = FirmaDePrueba.credencial(1024, "CN=Chico Ficticio,C=CR");

        assertThat(verificar(a.firmar(factura())).hallazgos())
                .anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "llave") && h.mensaje().contains("1024"));
    }

    @Test
    void unaUriDeIdDemasiadoLarga_seRechaza() throws Exception {
        String firmado = new FirmaArtesanal().firmar(factura());
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("URI=\"#([^\"]+)\"").matcher(firmado);
        assertThat(m.find()).isTrue();
        String id = m.group(1);
        String largo = "x" + "a".repeat(VerificadorFirma.MAX_LARGO_URI + 10);

        assertThat(verificar(firmado.replace(id, largo)).hallazgos()).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "uri"));
    }

    @Test
    void unXmlConFinDeLineaSoloCr_seFirmaYConservaElOriginal() {
        String original = factura().replace("\r\n", "\n").replace('\n', '\r');

        byte[] firmado = FirmaDePrueba.firmador().firmar(original.getBytes(StandardCharsets.UTF_8));

        String texto = new String(firmado, StandardCharsets.UTF_8);
        int corte = original.lastIndexOf("</FacturaElectronica>");
        assertThat(texto).startsWith(original.substring(0, corte)).endsWith(original.substring(corte));
        assertThat(Validador.porDefecto().validar(firmado).hallazgos()).isEmpty();
    }
}
