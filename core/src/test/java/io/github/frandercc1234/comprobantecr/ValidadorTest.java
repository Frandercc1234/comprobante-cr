package io.github.frandercc1234.comprobantecr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorTest {

    private static final String NS_BASE = "https://cdn.comprobanteselectronicos.go.cr/xml-schemas/v4.4/";

    // Estas pruebas cubren lectura y detección de tipo: no dependen de la red ni de los XSD. Sus XML no traen
    // firma, así que se validan con la opción "sin firma" (ADR 0004); FIRMA-PRESENTE se prueba en
    // ValidadorFirmaTest.
    private final Validador validador =
            Validador.sinXsd().conOpciones(OpcionesValidacion.porDefecto().conExigirFirma(false));

    private Resultado validar(String xml) {
        return validador.validar(xml.getBytes(StandardCharsets.UTF_8));
    }

    private static Hallazgo unico(Resultado r) {
        assertThat(r.hallazgos()).hasSize(1);
        return r.hallazgos().get(0);
    }

    @Test
    void xmlMalFormado_produceHallazgoConLaLineaDelError() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<FacturaElectronica>\n"
                + "  <Clave>123\n"
                + "</FacturaElectronica>\n";

        Resultado r = validar(xml);

        Hallazgo h = unico(r);
        assertThat(h.reglaId()).isEqualTo("XML-MAL-FORMADO");
        assertThat(h.severidad()).isEqualTo(Severidad.ERROR);
        assertThat(h.ubicacion().linea()).isEqualTo(4);
        assertThat(h.ubicacion().columna()).isPositive();
        assertThat(r.valido()).isFalse();
        assertThat(r.tipo()).isNull();
        assertThat(r.version()).isEqualTo("4.4");
        assertThat(r.conjuntoReglas()).isEqualTo("4.4-2026-04");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "no es xml"})
    void contenidoVacioONoXml_esMalFormadoSinExcepcion(String texto) {
        assertThat(unico(validar(texto)).reglaId()).isEqualTo("XML-MAL-FORMADO");
    }

    @Test
    void entradaNula_esMalFormadoSinExcepcion() {
        assertThat(unico(validador.validar(null)).reglaId()).isEqualTo("XML-MAL-FORMADO");
    }

    @Test
    void doctypeConEntidadExterna_noResuelveLaEntidad(@TempDir Path dir) throws IOException {
        String secreto = "SECRETO-NO-DEBE-APARECER-42";
        Path archivo = Files.writeString(dir.resolve("secreto.txt"), secreto);
        String xml = "<?xml version=\"1.0\"?>\n"
                + "<!DOCTYPE FacturaElectronica [<!ENTITY x SYSTEM \"" + archivo.toUri() + "\">]>\n"
                + "<FacturaElectronica xmlns=\"" + NS_BASE + "facturaElectronica\">&x;</FacturaElectronica>";

        Resultado r = validar(xml);

        assertThat(unico(r).reglaId()).isEqualTo("XML-DOCTYPE");
        assertThat(r.valido()).isFalse();
        assertThat(r.toString()).doesNotContain(secreto);
    }

    @Test
    void billionLaughs_seRechazaEnMenosDeUnSegundo() {
        String xml = "<?xml version=\"1.0\"?>\n"
                + "<!DOCTYPE lolz [\n"
                + "<!ENTITY lol \"lol\">\n"
                + "<!ENTITY lol2 \"&lol;&lol;&lol;&lol;&lol;&lol;&lol;&lol;&lol;&lol;\">\n"
                + "<!ENTITY lol3 \"&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;&lol2;\">\n"
                + "<!ENTITY lol4 \"&lol3;&lol3;&lol3;&lol3;&lol3;&lol3;&lol3;&lol3;&lol3;&lol3;\">\n"
                + "<!ENTITY lol5 \"&lol4;&lol4;&lol4;&lol4;&lol4;&lol4;&lol4;&lol4;&lol4;&lol4;\">\n"
                + "]>\n<lolz>&lol5;</lolz>";

        Resultado r = assertTimeoutPreemptively(Duration.ofSeconds(1), () -> validar(xml));

        assertThat(unico(r).reglaId()).isEqualTo("XML-DOCTYPE");
    }

    @ParameterizedTest
    @ValueSource(strings = {"es-CR", "en-US"})
    void doctypeYMalFormado_seDetectanIgualConCualquierIdiomaPorDefecto(String etiqueta) {
        Locale anterior = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag(etiqueta));

            assertThat(unico(validar("<!DOCTYPE a [<!ENTITY e \"x\">]><a>&e;</a>")).reglaId())
                    .isEqualTo("XML-DOCTYPE");
            Hallazgo malFormado = unico(validar("<a>\n<b>\n</a>"));
            assertThat(malFormado.reglaId()).isEqualTo("XML-MAL-FORMADO");
            assertThat(malFormado.ubicacion().linea()).isEqualTo(3);
        } finally {
            Locale.setDefault(anterior);
        }
    }

    @Test
    void raizDesconocida_esTipoNoSoportado() {
        Resultado r = validar("<Otra xmlns=\"urn:otro\">\n  <Clave>1</Clave>\n</Otra>");

        Hallazgo h = unico(r);
        assertThat(h.reglaId()).isEqualTo("TIPO-NO-SOPORTADO");
        assertThat(h.severidad()).isEqualTo(Severidad.ERROR);
        assertThat(h.referencia()).isEqualTo("Anexos y Estructuras 4.4, Anexo 1, Nota 2");
        assertThat(h.ubicacion().xpath()).isEqualTo("/Otra");
        assertThat(h.ubicacion().linea()).isEqualTo(1);
        assertThat(h.mensaje()).contains("Otra", "FacturaElectronica");
        assertThat(r.tipo()).isNull();
        assertThat(r.valido()).isFalse();
    }

    @Test
    void raizCorrectaConNamespaceDeLaVersion43_esTipoNoSoportado() {
        String ns43 = "https://cdn.comprobanteselectronicos.go.cr/xml-schemas/v4.3/facturaElectronica";

        assertThat(unico(validar("<FacturaElectronica xmlns=\"" + ns43 + "\"/>")).reglaId())
                .isEqualTo("TIPO-NO-SOPORTADO");
    }

    @Test
    void raizSinNamespace_esTipoNoSoportado() {
        assertThat(unico(validar("<FacturaElectronica/>")).reglaId()).isEqualTo("TIPO-NO-SOPORTADO");
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void lasCuatroRaices44_seDetectanSinHallazgos(TipoComprobante tipo) {
        String xml = "<" + tipo.elementoRaiz() + " xmlns=\"" + tipo.namespace() + "\">\n"
                + "  <Clave>50600000000000000000000000000000000000000100000000</Clave>\n"
                + "</" + tipo.elementoRaiz() + ">";

        Resultado r = validar(xml);

        assertThat(r.tipo()).isEqualTo(tipo);
        assertThat(r.hallazgos()).isEmpty();
        assertThat(r.valido()).isTrue();
    }

    @Test
    void raizConPrefijoDeNamespace_seDetecta() {
        TipoComprobante t = TipoComprobante.TIQUETE;
        Resultado r = validar("<p:" + t.elementoRaiz() + " xmlns:p=\"" + t.namespace() + "\"/>");

        assertThat(r.tipo()).isEqualTo(t);
    }

    @Test
    void xml11ConNombreQueElDomRechaza_esMalFormadoConUbicacionSinExcepcion() {
        Resultado r = validar("<?xml version=\"1.1\"?><\u2070/>");

        Hallazgo h = unico(r);
        assertThat(h.reglaId()).isEqualTo("XML-MAL-FORMADO");
        assertThat(h.ubicacion().linea()).isEqualTo(1);
        assertThat(h.ubicacion().columna()).isPositive();
        assertThat(h.mensaje()).contains("no es válido en XML 1.0").doesNotContain("INVALID_CHARACTER_ERR");
    }

    @Test
    void codificacionNoSoportada_tieneDetalleClaro() {
        Hallazgo h = unico(validar("<?xml version=\"1.0\" encoding=\"UTF-7\"?><a/>"));

        assertThat(h.reglaId()).isEqualTo("XML-MAL-FORMADO");
        assertThat(h.mensaje()).contains("codificación", "UTF-8");
        assertThat(h.referencia()).startsWith("Buena formación según XML 1.0");
    }

    @Test
    void doctype_mantieneLaReferenciaDeSeguridad() {
        assertThat(unico(validar("<!DOCTYPE a><a/>")).referencia())
                .isEqualTo("Regla de seguridad de comprobante-cr (no proviene del Anexo)");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "<!DOCTYPE a SYSTEM \"http://127.0.0.1:{PUERTO}/x\"><a/>",
            "<!DOCTYPE a [<!ENTITY % p SYSTEM \"http://127.0.0.1:{PUERTO}/y\"> %p;]><a/>",
            "<!DOCTYPE a [<!ENTITY e SYSTEM \"http://127.0.0.1:{PUERTO}/z\">]><a>&e;</a>"})
    void doctypeConReferenciaDeRed_noAbreNingunaConexion(String plantilla) throws Exception {
        AtomicInteger conexiones = new AtomicInteger();
        try (ServerSocket servidor = new ServerSocket(0, 5, InetAddress.getByName("127.0.0.1"))) {
            servidor.setSoTimeout(100);
            AtomicBoolean seguir = new AtomicBoolean(true);
            Thread escucha = new Thread(() -> {
                while (seguir.get()) {
                    try (Socket s = servidor.accept()) {
                        conexiones.incrementAndGet();
                    } catch (SocketTimeoutException e) {
                        // sigue esperando
                    } catch (IOException e) {
                        return;
                    }
                }
            });
            escucha.start();

            Resultado r = validar(plantilla.replace("{PUERTO}", String.valueOf(servidor.getLocalPort())));
            Thread.sleep(300);
            seguir.set(false);
            escucha.join();

            assertThat(unico(r).reglaId()).isEqualTo("XML-DOCTYPE");
            assertThat(conexiones).hasValue(0);
        }
    }

    @Test
    void resultado_exigeQueValidoCoincidaConLosHallazgosError() {
        Hallazgo error = new Hallazgo("X", Severidad.ERROR, null, "m", "c", "r");
        Hallazgo aviso = new Hallazgo("Y", Severidad.ADVERTENCIA, null, "m", "c", "r");

        assertThatThrownBy(() -> new Resultado(true, null, "4.4", "c", false, List.of(error), 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Resultado(false, null, "4.4", "c", false, List.of(aviso), 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(new Resultado(true, null, "4.4", "c", false, List.of(aviso), 0).valido()).isTrue();
        assertThat(new Resultado(false, null, "4.4", "c", false, List.of(error), 0).valido()).isFalse();
    }
}
