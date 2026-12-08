package io.github.frandercc1234.comprobantecr.firma;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import io.github.frandercc1234.comprobantecr.Firmador;
import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Firma XAdES-EPES y verificación (paso 10). Todo se firma con un .p12 generado en la corrida. */
class FirmaTest {

    private static final Validador VALIDADOR = Validador.porDefecto();

    private static String sinFirma(TipoComprobante tipo) {
        return FirmaDePrueba.sinRelleno(GeneradorComprobantes.de(tipo).generar());
    }

    private static String factura() {
        return sinFirma(TipoComprobante.FACTURA);
    }

    private static String firmar(String xml) {
        return new String(FirmaDePrueba.firmador().firmar(xml.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
    }

    private static List<Hallazgo> validar(String xml) {
        return VALIDADOR.validar(xml.getBytes(StandardCharsets.UTF_8)).hallazgos();
    }

    private static List<Hallazgo> deFirma(String xml) {
        return validar(xml).stream().filter(h -> h.reglaId().startsWith("FIRMA-")).toList();
    }

    /** Texto fijo de la variante (sin los argumentos), para reconocer el hallazgo por su causa. */
    private static String inicio(String id, String variante) {
        String patron = Mensajes.texto(id + "." + variante + ".mensaje");
        int corte = patron.indexOf('{');
        return corte < 0 ? patron : patron.substring(0, corte);
    }

    private static boolean es(Hallazgo h, String id, String variante) {
        return h.reglaId().equals(id) && h.mensaje().startsWith(inicio(id, variante));
    }

    private static String atributo(String xml, String elemento, String atributo) {
        Matcher m = Pattern.compile("<" + elemento + "\\b[^>]*\\s" + atributo + "=\"([^\"]*)\"").matcher(xml);
        assertThat(m.find()).as("%s/@%s", elemento, atributo).isTrue();
        return m.group(1);
    }

    // ------------------------------------------------------------------ Firmar

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void unValidoFirmadoPasaTodoSinHallazgos_conOpcionesPorDefecto(TipoComprobante tipo) {
        Resultado r = VALIDADOR.validar(FirmaDePrueba.firmador().firmar(sinFirma(tipo).getBytes(StandardCharsets.UTF_8)));

        assertThat(r.hallazgos()).isEmpty(); // incluye XSD, reglas de negocio y FIRMA-*
        assertThat(r.valido()).isTrue();
        assertThat(r.sinFirma()).isFalse();
    }

    @Test
    void elFirmadoSeVerificaAlReleerloYTraeElCertificado() {
        byte[] firmado = FirmaDePrueba.firmador().firmar(factura().getBytes(StandardCharsets.UTF_8));

        VerificacionFirma v = Firmador.verificar(firmado);

        assertThat(v.valida()).isTrue();
        assertThat(v.firmas()).isEqualTo(1);
        assertThat(v.certificado()).isEqualTo(FirmaDePrueba.credencial().certificado());
    }

    @Test
    void laFirmaUsaLosAlgoritmosDelAnexoYLaPolitica() {
        String firmado = firmar(factura());

        assertThat(atributo(firmado, "ds:CanonicalizationMethod", "Algorithm")).isEqualTo(VerificadorFirma.C14N);
        assertThat(atributo(firmado, "ds:SignatureMethod", "Algorithm")).isEqualTo(VerificadorFirma.RSA_SHA256);
        assertThat(firmado).contains(VerificadorFirma.ENVELOPED, PoliticaFirma.IDENTIFICADOR, PoliticaFirma.HASH,
                "Type=\"" + PoliticaFirma.TIPO_SIGNED_PROPERTIES + "\"", "<ds:X509Certificate>",
                "<xades:SigningTime>", "<xades:SigningCertificate>");
        assertThat(firmado.indexOf("<ds:Signature")).isGreaterThan(firmado.indexOf("</ResumenFactura>"));
        assertThat(firmado).contains("</ds:Signature></FacturaElectronica>");
    }

    /** El XML firmado es el original más el ds:Signature, sin un byte cambiado. */
    private static void conservaElOriginal(byte[] original, byte[] firmado, Charset charset, String cierre) {
        String o = new String(original, charset);
        int corte = o.lastIndexOf(cierre);
        byte[] antes = o.substring(0, corte).getBytes(charset);
        byte[] despues = o.substring(corte).getBytes(charset);
        assertThat(firmado.length).isGreaterThan(original.length);
        assertThat(java.util.Arrays.copyOfRange(firmado, 0, antes.length)).isEqualTo(antes);
        assertThat(java.util.Arrays.copyOfRange(firmado, firmado.length - despues.length, firmado.length)).isEqualTo(despues);
    }

    @Test
    void conservaAcentosComentariosCrlfYEspacios() {
        String xml = factura()
                .replace("Producto de ejemplo 1", "Café, piña y ñandú — «ejemplo»")
                .replace("<Receptor>", "<!-- comentario del emisor: no se toca -->\n  <Receptor>")
                .replace("\n", "\r\n")
                .replace("</FacturaElectronica>", "</FacturaElectronica   >\r\n<!-- después de la raíz: </FacturaElectronica> -->\r\n");
        byte[] original = xml.getBytes(StandardCharsets.UTF_8);

        byte[] firmado = FirmaDePrueba.firmador().firmar(original);

        conservaElOriginal(original, firmado, StandardCharsets.UTF_8, "</FacturaElectronica   >");
        assertThat(VALIDADOR.validar(firmado).hallazgos()).isEmpty();
    }

    @Test
    void conservaLaCodificacionDeclarada_iso88591() {
        String xml = factura().replace("encoding=\"UTF-8\"", "encoding=\"ISO-8859-1\"")
                .replace("Producto de ejemplo 1", "Café con piña");
        byte[] original = xml.getBytes(StandardCharsets.ISO_8859_1);

        byte[] firmado = FirmaDePrueba.firmador().firmar(original);

        conservaElOriginal(original, firmado, StandardCharsets.ISO_8859_1, "</FacturaElectronica>");
        assertThat(new String(firmado, StandardCharsets.ISO_8859_1)).contains("Café con piña");
        assertThat(VALIDADOR.validar(firmado).hallazgos()).isEmpty();
    }

    @Test
    void enUsAsciiLosCaracteresDelCertificadoVanComoReferenciaNumerica() {
        var conTilde = FirmaDePrueba.credencial(2048, "CN=Firmante Ficticio Ñandú,O=Empresa Ejemplo S.A.,C=CR");
        Firmador firmador = Firmador.con(conTilde.llave(), conTilde.certificado());
        byte[] original = factura().replace("encoding=\"UTF-8\"", "encoding=\"US-ASCII\"").getBytes(StandardCharsets.US_ASCII);

        byte[] firmado = firmador.firmar(original);

        assertThat(new String(firmado, StandardCharsets.US_ASCII)).contains("&#xd1;and&#xfa;");
        conservaElOriginal(original, firmado, StandardCharsets.US_ASCII, "</FacturaElectronica>");
        assertThat(VALIDADOR.validar(firmado).hallazgos()).isEmpty();
    }

    @Test
    void conservaUnaMarcaDeOrdenDeBytesYUnaRaizConPrefijo() {
        String xml = factura()
                .replace("<FacturaElectronica xmlns=", "<fe:FacturaElectronica xmlns:fe=")
                .replace("</FacturaElectronica>", "</fe:FacturaElectronica>");
        // Solo la raíz lleva prefijo: los hijos quedan sin namespace y el XSD los rechaza, pero la firma no depende de eso.
        byte[] original = ("﻿" + xml).getBytes(StandardCharsets.UTF_8);

        byte[] firmado = FirmaDePrueba.firmador().firmar(original);

        conservaElOriginal(original, firmado, StandardCharsets.UTF_8, "</fe:FacturaElectronica>");
        assertThat(Firmador.verificar(firmado).valida()).isTrue();
    }

    @Test
    void rechazaDoctypeYaFirmadoTipoNoSoportadoYMalFormado() {
        Firmador f = FirmaDePrueba.firmador();
        String xml = factura();

        assertThatThrownBy(() -> f.firmar(("<!DOCTYPE x [<!ENTITY a \"b\">]>" + xml.substring(xml.indexOf("?>") + 2))
                .getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(FirmaException.class).hasMessageContaining("XML-DOCTYPE");
        assertThatThrownBy(() -> f.firmar(firmar(xml).getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(FirmaException.class).hasMessageContaining("ya tiene un ds:Signature");
        assertThatThrownBy(() -> f.firmar("<Otro xmlns=\"urn:x\"><a/></Otro>".getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(FirmaException.class).hasMessageContaining("no es un comprobante");
        assertThatThrownBy(() -> f.firmar("<FacturaElectronica>".getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(FirmaException.class).hasMessageContaining("XML-MAL-FORMADO");
    }

    @Test
    void unaRaizVaciaAutocerradaNoSeFirma() {
        String xml = "<FacturaElectronica xmlns=\"" + TipoComprobante.FACTURA.namespace() + "\"/>";

        assertThatThrownBy(() -> FirmaDePrueba.firmador().firmar(xml.getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(FirmaException.class).hasMessageContaining("etiqueta de cierre");
    }

    @Test
    void desplazamientoCuentaLasLineasComoElLector() {
        assertThat(FirmadorXades.desplazamiento("ab\r\ncd\ref\ngh", 4, 2)).isEqualTo(11);
        assertThat(FirmadorXades.desplazamiento("﻿ab", 1, 3)).isEqualTo(3);
        assertThat(FirmadorXades.desplazamiento("ab", 3, 1)).isEqualTo(-1);
    }

    // ------------------------------------------------------------------- P12

    @Nested
    class P12 {

        @Test
        void claveIncorrecta_noAbreYElMensajeNoTraeLaClave() {
            Path p12 = FirmaDePrueba.p12(FirmaDePrueba.credencial(), FirmaDePrueba.CLAVE);
            char[] mala = "otra-clave-secreta-123".toCharArray();

            assertThatThrownBy(() -> Firmador.desdeP12(p12, mala))
                    .isInstanceOf(FirmaException.class)
                    .hasMessageContaining("no es correcta")
                    .hasMessageNotContaining("otra-clave-secreta-123")
                    .hasMessageNotContaining(new String(FirmaDePrueba.CLAVE));
        }

        @Test
        void unaLlaveDe1024BitsSeRechazaAlCrearElFirmador() {
            var debil = FirmaDePrueba.credencial(1024, FirmaDePrueba.SUJETO);
            Path p12 = FirmaDePrueba.p12(debil, FirmaDePrueba.CLAVE);

            assertThatThrownBy(() -> Firmador.desdeP12(p12, FirmaDePrueba.CLAVE))
                    .isInstanceOf(FirmaException.class).hasMessageContaining("1024 bits");
        }

        @Test
        void unArchivoQueNoEsP12_noAbre(@TempDir Path dir) throws Exception {
            Path falso = Files.writeString(dir.resolve("falso.p12"), "no soy un p12");

            assertThatThrownBy(() -> Firmador.desdeP12(falso, FirmaDePrueba.CLAVE))
                    .isInstanceOf(FirmaException.class).hasMessageContaining(".p12");
        }

        @Test
        void unaLlaveDe4096BitsFirmaYVerifica() {
            var fuerte = FirmaDePrueba.credencial(4096, FirmaDePrueba.SUJETO);
            Firmador f = Firmador.desdeP12(FirmaDePrueba.p12(fuerte, FirmaDePrueba.CLAVE), FirmaDePrueba.CLAVE);

            assertThat(VALIDADOR.validar(f.firmar(factura().getBytes(StandardCharsets.UTF_8))).hallazgos()).isEmpty();
        }
    }

    // ------------------------------------------------------- Variantes válidas

    @ParameterizedTest
    @ValueSource(strings = {VerificadorFirma.EXC_C14N, VerificadorFirma.EXC_C14N_COMENTARIOS,
            VerificadorFirma.C14N_COMENTARIOS})
    void otrasCanonicalizacionesPermitidasVerifican(String c14n) {
        var c = FirmaDePrueba.credencial();
        var firmador = new FirmadorXades(c.llave(), c.certificado(),
                new FirmadorXades.Algoritmos(c14n, VerificadorFirma.RSA_SHA256, VerificadorFirma.SHA256));
        byte[] firmado = firmador.firmar(factura().replace("<Receptor>", "<!-- c --><Receptor>").getBytes(StandardCharsets.UTF_8));

        assertThat(VALIDADOR.validar(firmado).hallazgos()).isEmpty();
    }

    @Test
    void rsaSha512YDigestSha512Verifican() {
        var c = FirmaDePrueba.credencial();
        var firmador = new FirmadorXades(c.llave(), c.certificado(),
                new FirmadorXades.Algoritmos(VerificadorFirma.C14N, VerificadorFirma.RSA_SHA512, VerificadorFirma.SHA512));

        assertThat(VALIDADOR.validar(firmador.firmar(factura().getBytes(StandardCharsets.UTF_8))).hallazgos()).isEmpty();
    }

    @Test
    void comoElEjemploDelAnexo_filtroXPathExcC14nYDigestSha1DelCertificado_verifica() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        a.filtroXPathDelAnexo = true;
        a.canonicalizacion = VerificadorFirma.EXC_C14N;
        a.digestCertificado = VerificadorFirma.SHA1;

        assertThat(validar(a.firmar(factura()))).isEmpty();
    }

    @Test
    void contraFirmaDelReceptorConElFiltroDelAnexo_ambasFirmasVerifican() throws Exception {
        FirmaArtesanal emisor = new FirmaArtesanal();
        emisor.filtroXPathDelAnexo = true;
        FirmaArtesanal receptor = new FirmaArtesanal();
        receptor.filtroXPathDelAnexo = true;
        receptor.credencial = FirmaDePrueba.credencial(2048, "CN=Receptor Ficticio,O=Persona Ejemplo,C=CR");

        String dosFirmas = receptor.firmar(emisor.firmar(factura()));

        VerificacionFirma v = Firmador.verificar(dosFirmas.getBytes(StandardCharsets.UTF_8));
        assertThat(v.firmas()).isEqualTo(2);
        assertThat(v.hallazgos()).isEmpty();
        assertThat(v.certificado()).isEqualTo(emisor.credencial.certificado());
    }

    @Test
    void conEnvelopedUnaSegundaFirmaRompeLaPrimera_yAsiSeReporta() throws Exception {
        String dosFirmas = new FirmaArtesanal().firmar(firmar(factura()));

        assertThat(deFirma(dosFirmas)).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "documentoModificado"));
    }

    // ------------------------------------------------------------- Alteraciones

    @Test
    void unMontoAlteradoDespuesDeFirmar_daFirmaIntegridad() {
        String firmado = firmar(factura());
        String total = Pattern.compile("<TotalComprobante>([^<]*)</TotalComprobante>").matcher(firmado)
                .results().findFirst().orElseThrow().group(1);
        String alterado = firmado.replace("<TotalComprobante>" + total, "<TotalComprobante>1" + total);

        List<Hallazgo> hs = deFirma(alterado);

        assertThat(hs).singleElement().satisfies(h -> {
            assertThat(es(h, "FIRMA-INTEGRIDAD", "documentoModificado")).isTrue();
            assertThat(h.severidad()).isEqualTo(Severidad.ERROR);
        });
    }

    @Test
    void elValorDeLaFirmaAlterado_daFirmaIntegridad() {
        String firmado = firmar(factura());
        Matcher m = Pattern.compile("<ds:SignatureValue>(.)").matcher(firmado);
        assertThat(m.find()).isTrue();
        String otro = m.group(1).equals("A") ? "B" : "A";
        String alterado = firmado.substring(0, m.start(1)) + otro + firmado.substring(m.end(1));

        assertThat(deFirma(alterado)).singleElement().satisfies(h -> assertThat(es(h, "FIRMA-INTEGRIDAD", "valorFirma")).isTrue());
    }

    @Test
    void sinSignaturePolicyIdentifier_daFirmaXadesSola() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        a.conPolitica = false;

        assertThat(deFirma(a.firmar(factura()))).singleElement()
                .satisfies(h -> assertThat(es(h, "FIRMA-XADES", "sinPolitica")).isTrue());
    }

    @Test
    void quitarLaPoliticaDeUnaFirmaHecha_daFirmaXadesYFirmaIntegridad() {
        String firmado = firmar(factura());
        String sinPolitica = firmado.replaceAll("<xades:SignaturePolicyIdentifier>.*</xades:SignaturePolicyIdentifier>", "");

        List<Hallazgo> hs = deFirma(sinPolitica);

        assertThat(hs).anyMatch(h -> es(h, "FIRMA-XADES", "sinPolitica"));
        assertThat(hs).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "referenciaModificada"));
    }

    @Test
    void otroHashDePolitica_daFirmaXades() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        a.hashPolitica = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";

        assertThat(deFirma(a.firmar(factura()))).singleElement()
                .satisfies(h -> assertThat(es(h, "FIRMA-XADES", "politicaHash")).isTrue());
    }

    @Test
    void firmaSinId_daFirmaXades() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        a.conIdFirma = false;

        assertThat(deFirma(a.firmar(factura()))).anyMatch(h -> es(h, "FIRMA-XADES", "sinId"));
    }

    @Test
    void signingCertificateDeOtroCertificado_daFirmaXades() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        var otro = FirmaDePrueba.credencial(2048, "CN=Otro Ficticio,C=CR");
        a.antesDeFirmar = firma -> {
            var valor = firma.getElementsByTagNameNS(VerificadorFirma.NAMESPACE_DS, "DigestValue");
            for (int i = 0; i < valor.getLength(); i++) {
                if ("CertDigest".equals(valor.item(i).getParentNode().getLocalName())) {
                    try {
                        valor.item(i).setTextContent(java.util.Base64.getEncoder().encodeToString(
                                java.security.MessageDigest.getInstance("SHA-256").digest(otro.certificado().getEncoded())));
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                }
            }
        };

        assertThat(deFirma(a.firmar(factura()))).singleElement()
                .satisfies(h -> assertThat(es(h, "FIRMA-XADES", "certificadoFirmante")).isTrue());
    }

    // -------------------------------------------------------- Algoritmos débiles

    @Test
    void rsaSha1_seRechazaPorAlgoritmo() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        a.firma = "http://www.w3.org/2000/09/xmldsig#rsa-sha1";

        assertThat(deFirma(a.firmar(factura()))).singleElement()
                .satisfies(h -> assertThat(es(h, "FIRMA-INTEGRIDAD", "algoritmoFirma")).isTrue());
    }

    @Test
    void digestSha1EnLasReferencias_seRechaza() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        a.digest = VerificadorFirma.SHA1;

        assertThat(deFirma(a.firmar(factura()))).hasSize(2)
                .allSatisfy(h -> assertThat(es(h, "FIRMA-INTEGRIDAD", "algoritmoDigest")).isTrue());
    }

    @Test
    void hmac_seRechaza() {
        String firmado = firmar(factura()).replace(VerificadorFirma.RSA_SHA256,
                "http://www.w3.org/2000/09/xmldsig#hmac-sha1");

        assertThat(deFirma(firmado)).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "algoritmoFirma"));
    }

    @Test
    void llaveDe1024Bits_daFirmaIntegridad() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        a.credencial = FirmaDePrueba.credencial(1024, FirmaDePrueba.SUJETO);

        assertThat(deFirma(a.firmar(factura()))).singleElement().satisfies(h -> {
            assertThat(es(h, "FIRMA-INTEGRIDAD", "llave")).isTrue();
            assertThat(h.mensaje()).contains("1024");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://www.w3.org/TR/1999/REC-xslt-19991116",
            "http://www.w3.org/2002/06/xmldsig-filter2", "http://www.w3.org/2000/09/xmldsig#base64"})
    void transformacionesFueraDeLaLista_seRechazanSinEjecutarlas(String algoritmo) {
        String firmado = firmar(factura()).replace(
                "<ds:Transform Algorithm=\"" + VerificadorFirma.ENVELOPED + "\"/>",
                "<ds:Transform Algorithm=\"" + algoritmo + "\"/><ds:Transform Algorithm=\"" + VerificadorFirma.ENVELOPED + "\"/>");

        assertThat(deFirma(firmado)).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "transformacion"));
    }

    @Test
    void unFiltroXPathConOtraExpresion_seRechaza() throws Exception {
        FirmaArtesanal a = new FirmaArtesanal();
        a.filtroXPathDelAnexo = true;
        String firmado = a.firmar(factura()).replace(VerificadorFirma.EXPRESION_XPATH, "true()");

        assertThat(deFirma(firmado)).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "transformacion"));
    }

    // ------------------------------------------------- Wrapping y URIs externas

    @Test
    void idDuplicado_noSeVerificaNada() {
        String firmado = firmar(factura());
        String idPropiedades = atributo(firmado, "xades:SignedProperties", "Id");
        String duplicado = firmado.replace("<Emisor>", "<Emisor Id=\"" + idPropiedades + "\">");

        List<Hallazgo> hs = deFirma(duplicado);

        assertThat(hs).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "idDuplicado") && h.mensaje().contains(idPropiedades));
        assertThat(hs).noneMatch(h -> es(h, "FIRMA-INTEGRIDAD", "valorFirma"));
    }

    @Test
    void referenciaAPropiedadesFueraDeLaFirma_seRechaza() {
        String firmado = firmar(factura());
        String idPropiedades = atributo(firmado, "xades:SignedProperties", "Id");
        String movido = firmado.replace("URI=\"#" + idPropiedades + "\"", "URI=\"#fuera\"")
                .replace("<Emisor>", "<Emisor Id=\"fuera\">");

        List<Hallazgo> hs = deFirma(movido);

        assertThat(hs).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "referenciaFuera"));
        assertThat(hs).anyMatch(h -> es(h, "FIRMA-XADES", "referenciaPropiedades"));
    }

    @Test
    void sinReferenciaAlDocumentoCompleto_seRechaza() {
        String firmado = firmar(factura());
        String idPropiedades = atributo(firmado, "xades:SignedProperties", "Id");
        String parcial = firmado.replace("URI=\"\"", "URI=\"#" + idPropiedades + "\"");

        assertThat(deFirma(parcial)).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "referenciaDocumento"));
    }

    @Test
    void referenciaSinEnveloped_seRechaza() {
        String firmado = firmar(factura()).replace(
                "<ds:Transform Algorithm=\"" + VerificadorFirma.ENVELOPED + "\"/>", "");

        assertThat(deFirma(firmado)).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "referenciaDocumento"));
    }

    @Test
    void laFirmaDentroDeOtroElemento_noCuentaComoFirmaYSeReportaFueraDeLugar() {
        String firmado = firmar(factura());
        int inicio = firmado.indexOf("<ds:Signature");
        int fin = firmado.indexOf("</ds:Signature>") + "</ds:Signature>".length();
        String firma = firmado.substring(inicio, fin);
        String envuelto = (firmado.substring(0, inicio) + firmado.substring(fin))
                .replace("<Receptor>", "<Receptor>" + firma);

        List<Hallazgo> hs = validar(envuelto);

        assertThat(hs).filteredOn(h -> h.reglaId().startsWith("FIRMA-")).extracting(Hallazgo::reglaId)
                .containsExactlyInAnyOrder("FIRMA-PRESENTE", "FIRMA-INTEGRIDAD");
        assertThat(hs).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "firmaFueraDeLugar"));
        assertThat(hs).anyMatch(h -> h.reglaId().equals("XSD")); // la firma fuera de lugar
        assertThat(Firmador.verificar(envuelto.getBytes(StandardCharsets.UTF_8)).valida()).isFalse();
    }

    @Test
    void demasiadasFirmas_seCortaSinVerificar() {
        String firmado = firmar(factura());
        String firma = firmado.substring(firmado.indexOf("<ds:Signature"), firmado.indexOf("</ds:Signature>") + 15);
        String muchas = firmado.replace(firma, firma.repeat(VerificadorFirma.MAX_FIRMAS + 1));

        assertThat(deFirma(muchas)).singleElement()
                .satisfies(h -> assertThat(es(h, "FIRMA-INTEGRIDAD", "demasiadasFirmas")).isTrue());
    }

    @Test
    void demasiadasReferencias_seCortaSinVerificar() {
        String firmado = firmar(factura());
        String extra = "<ds:Reference URI=\"#x\"><ds:DigestMethod Algorithm=\"" + VerificadorFirma.SHA256
                + "\"/><ds:DigestValue>AA==</ds:DigestValue></ds:Reference>";
        String muchas = firmado.replace("</ds:SignedInfo>", extra.repeat(VerificadorFirma.MAX_REFERENCIAS) + "</ds:SignedInfo>");

        assertThat(deFirma(muchas)).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "cantidadReferencias"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"http", "file", "xpointer"})
    void unaUriExternaSeRechazaSinAccederALaRed(String tipo, @TempDir Path dir) throws Exception {
        AtomicInteger peticiones = new AtomicInteger();
        HttpServer servidor = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        servidor.createContext("/", x -> {
            peticiones.incrementAndGet();
            x.sendResponseHeaders(200, -1);
            x.close();
        });
        servidor.start();
        try {
            Path local = Files.writeString(dir.resolve("externo.xml"), "<a/>");
            String uri = switch (tipo) {
                case "http" -> "http://127.0.0.1:" + servidor.getAddress().getPort() + "/externo.xml";
                case "file" -> local.toUri().toString();
                default -> "#xpointer(/)";
            };
            String extra = "<ds:Reference URI=\"" + uri + "\"><ds:DigestMethod Algorithm=\"" + VerificadorFirma.SHA256
                    + "\"/><ds:DigestValue>AA==</ds:DigestValue></ds:Reference>";
            String firmado = firmar(factura()).replace("</ds:SignedInfo>", extra + "</ds:SignedInfo>");

            List<Hallazgo> hs = deFirma(firmado);
            Firmador.verificar(firmado.getBytes(StandardCharsets.UTF_8));

            assertThat(hs).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "uri"));
            assertThat(peticiones.get()).isZero();
        } finally {
            servidor.stop(0);
        }
    }

    @Test
    void unCertificadoIlegibleNoRompeNada() {
        String firmado = firmar(factura()).replaceFirst("<ds:X509Certificate>[^<]*", "<ds:X509Certificate>AAAA");

        assertThat(deFirma(firmado)).anyMatch(h -> es(h, "FIRMA-INTEGRIDAD", "certificadoIlegible"));
    }

    @Test
    void ningunHallazgoDeFirmaFiltraElCertificadoNiLaFirma() {
        String firmado = firmar(factura());
        String valor = firmado.substring(firmado.indexOf("<ds:SignatureValue>") + 19, firmado.indexOf("</ds:SignatureValue>"));
        String alterado = firmado.replace("<TotalComprobante>", "<TotalComprobante>9");

        for (Hallazgo h : validar(alterado)) {
            assertThat(h.mensaje()).doesNotContain(valor.substring(0, 20));
        }
        assertThat(new MessageFormat(Mensajes.texto("FIRMA-INTEGRIDAD.noVerificable.mensaje")).format(new Object[] {"X"}))
                .doesNotContain("Exception:");
    }
}
