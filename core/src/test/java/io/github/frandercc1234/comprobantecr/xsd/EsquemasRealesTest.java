package io.github.frandercc1234.comprobantecr.xsd;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.xsd.ConjuntoXsd.ArchivoXsd;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.xml.validation.Schema;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Pruebas con los XSD reales de Hacienda. Se descargan (una vez) a ~/.comprobante-cr/xsd/; sin red y
 * sin caché estas pruebas fallan con EsquemaNoDisponibleException, no se saltan.
 */
class EsquemasRealesTest {

    /** Pasa el XSD y las reglas de clave que no dependen de otros nodos: país 506 y situación 1. */
    private static final String CLAVE_50 = "506" + "0".repeat(38) + "1" + "0".repeat(8);

    private static String tiquete(String hijos) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<TiqueteElectronico xmlns=\""
                + TipoComprobante.TIQUETE.namespace() + "\">\n" + hijos + "</TiqueteElectronico>";
    }

    /**
     * Estos XML no traen firma y aquí se prueba solo el XSD: se validan con la opción "sin firma" para que
     * no aparezca {@code FIRMA-PRESENTE} (ADR 0004). La supresión del error de firma tiene su propia prueba
     * en {@code ValidadorFirmaTest}.
     */
    private static Resultado validar(Validador v, String xml) {
        return v.conOpciones(OpcionesValidacion.porDefecto().conExigirFirma(false))
                .validar(xml.getBytes(StandardCharsets.UTF_8));
    }

    private static List<Hallazgo> xsd(Resultado r) {
        assertThat(r.hallazgos()).allMatch(h -> h.reglaId().equals("XSD"));
        return r.hallazgos();
    }

    /** Descarga 5 archivos en cada corrida: por defecto no corre (grupo excluido en core/pom.xml). */
    @Test
    @Tag("descarga-real")
    void descargaLosCincoArchivosReales_loshashesCoincidenYLosCuatroEsquemasCompilanEnElJdk(@TempDir Path cache)
            throws Exception {
        ConjuntoXsd conjunto = ConjuntoXsd.cargar(ConjuntoXsd.ID_VIGENTE);
        CargadorEsquemas c = new CargadorEsquemas(conjunto, null, cache, new Descargador());

        for (TipoComprobante t : TipoComprobante.values()) {
            assertThat(c.esquema(t)).as(t.name()).isNotNull();
        }

        List<ArchivoXsd> archivos = new ArrayList<>(conjunto.porTipo().values());
        archivos.add(conjunto.xmldsig());
        for (ArchivoXsd a : archivos) {
            byte[] bytes = Files.readAllBytes(cache.resolve(a.sha256()).resolve(a.nombre()));
            assertThat(CargadorEsquemas.sha256(bytes)).as(a.nombre()).isEqualTo(a.sha256());
        }
        assertThat(c.compilaciones()).isEqualTo(4);
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void losCuatroTiposCargan_yUnRaizVacioDaHallazgosXsdSinExcepcion(TipoComprobante tipo) {
        Validador v = Validador.porDefecto();
        String xml = "<" + tipo.elementoRaiz() + " xmlns=\"" + tipo.namespace() + "\"/>";

        Resultado r = validar(v, xml);

        assertThat(r.tipo()).isEqualTo(tipo);
        assertThat(xsd(r)).isNotEmpty();
        assertThat(r.valido()).isFalse();
    }

    @Test
    void elementoObligatorioFaltante_dicePadreYLoQueFalta() {
        Resultado r = validar(Validador.porDefecto(), tiquete("  <Clave>" + CLAVE_50 + "</Clave>\n"));

        List<Hallazgo> hs = xsd(r);
        assertThat(hs).hasSize(1);
        Hallazgo h = hs.get(0);
        assertThat(h.mensaje()).contains("TiqueteElectronico", "falta contenido obligatorio", "ProveedorSistemas");
        assertThat(h.ubicacion().xpath()).isEqualTo("/TiqueteElectronico");
        assertThat(h.ubicacion().linea()).isEqualTo(2); // etiqueta de apertura del padre
        assertThat(h.referencia()).isEqualTo("Esquema XSD oficial 4.4 de Hacienda");
    }

    @Test
    void elementoInesperado_tieneLaLineaDelElemento() {
        Resultado r = validar(Validador.porDefecto(), tiquete("  <Clave>" + CLAVE_50 + "</Clave>\n\n  <Foo/>\n"));

        Hallazgo h = xsd(r).get(0);
        assertThat(h.mensaje()).contains("El elemento Foo no puede ir en este lugar", "ProveedorSistemas");
        assertThat(h.ubicacion().xpath()).isEqualTo("/TiqueteElectronico/Foo");
        assertThat(h.ubicacion().linea()).isEqualTo(5);
    }

    @Test
    void claveDe49Caracteres_violaElPatronConLineaYSinDuplicado() {
        Resultado r = validar(Validador.porDefecto(), tiquete("  <Clave>" + "5".repeat(49) + "</Clave>\n"));

        List<Hallazgo> patron = xsd(r).stream().filter(h -> h.mensaje().contains("formato")).toList();
        assertThat(patron).hasSize(1); // el cvc-type.3.1.3 repetido se descarta
        Hallazgo h = patron.get(0);
        assertThat(h.mensaje()).contains("\"" + "5".repeat(49) + "\"", "ClaveType", "{50,50}");
        assertThat(h.ubicacion().xpath()).isEqualTo("/TiqueteElectronico/Clave");
        assertThat(h.ubicacion().linea()).isEqualTo(3);
        assertThat(h.ubicacion().columna()).isPositive();
    }

    @Test
    void elEsquemaSeCompilaUnaSolaVez_aunqueSeValide1000Veces() {
        CargadorEsquemas c = new CargadorEsquemas();
        Validador v = Validador.con(c);
        String xml = tiquete("  <Clave>" + "5".repeat(49) + "</Clave>\n");

        Schema primero = c.esquema(TipoComprobante.TIQUETE);
        long inicio = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            assertThat(validar(v, xml).valido()).isFalse();
        }
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        System.out.println("1000 validaciones XSD de un tiquete mínimo: " + ms + " ms");

        assertThat(c.compilaciones()).isEqualTo(1);
        assertThat(c.esquema(TipoComprobante.TIQUETE)).isSameAs(primero);
    }

    @Test
    void validacionesConcurrentes_compilanUnaSolaVez() throws Exception {
        CargadorEsquemas c = new CargadorEsquemas();
        Validador v = Validador.con(c);
        String xml = tiquete("  <Clave>" + CLAVE_50 + "</Clave>\n");
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Future<Integer>> futuros = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                futuros.add(pool.submit(() -> validar(v, xml).hallazgos().size()));
            }
            for (Future<Integer> f : futuros) {
                assertThat(f.get()).isEqualTo(1);
            }
        } finally {
            pool.shutdownNow();
        }
        assertThat(c.compilaciones()).isEqualTo(1);
    }

    @Test
    void mismosHallazgosYMismoTextoConLocaleEsCrYEnUs() {
        String xml = tiquete("  <Clave>" + "5".repeat(49) + "</Clave>\n  <Foo/>\n");
        Locale anterior = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("es-CR"));
            List<Hallazgo> es = validar(Validador.porDefecto(), xml).hallazgos();
            Locale.setDefault(Locale.forLanguageTag("en-US"));
            List<Hallazgo> en = validar(Validador.porDefecto(), xml).hallazgos();

            assertThat(es).isNotEmpty().isEqualTo(en);
            // El texto es el nuestro en español, no el de Xerces en el idioma de la JVM.
            assertThat(es).anyMatch(h -> h.mensaje().contains("no tiene el formato que pide la estructura"));
            assertThat(es).anyMatch(h -> h.mensaje().contains("El elemento Foo no puede ir en este lugar"));
        } finally {
            Locale.setDefault(anterior);
        }
    }

    @Test
    void conMuchosErrores_sePoneUnTopeYUnAviso() {
        StringBuilder sb = new StringBuilder();
        // Cada <Clave> repetida (y con valor fuera de patrón) da su propio error de esquema.
        for (int i = 0; i < 300; i++) {
            sb.append("  <Clave>").append("5".repeat(49)).append("</Clave>\n");
        }
        Resultado r = validar(Validador.porDefecto(), tiquete(sb.toString()));

        List<Hallazgo> hs = xsd(r);
        assertThat(hs.size()).isLessThanOrEqualTo(ValidadorXsd.MAX_HALLAZGOS + 1);
        assertThat(hs.get(hs.size() - 1).mensaje()).contains("primeros " + ValidadorXsd.MAX_HALLAZGOS);
    }

    @Test
    void sinEsquemaDisponible_laValidacionLanzaLaExcepcionYNoUnHallazgo(@TempDir Path vacio) {
        Validador v = Validador.con(new CargadorEsquemas(vacio));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> validar(v, tiquete("")))
                .isInstanceOf(EsquemaNoDisponibleException.class);
    }
}
