package io.github.frandercc1234.comprobantecr.xsd;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.frandercc1234.comprobantecr.xsd.ConjuntoXsd.ArchivoXsd;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Descarga, caché y directorio manual, con un servidor local y archivos sintéticos (sin red externa). */
class DescargaYCacheTest {

    private static final byte[] CONTENIDO = "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"/>"
            .getBytes(StandardCharsets.UTF_8);
    private static final long[] SIN_ESPERA = {5, 5};

    private static ArchivoXsd archivo(byte[] contenido) {
        return new ArchivoXsd("Prueba_V4.4.xsd", "https://www.hacienda.go.cr/docs/Prueba_V4.4.xsd",
                CargadorEsquemas.sha256(contenido));
    }

    private static Descargador descargadorLocal(ServidorLocal servidor, long[] esperas, int maxBytes) {
        return new Descargador(url -> URI.create("http://127.0.0.1:" + servidor.puerto() + "/Prueba_V4.4.xsd"),
                true, esperas, maxBytes);
    }

    private static CargadorEsquemas cargador(Path manual, Path cache, Descargador descargador) {
        return new CargadorEsquemas(ConjuntoXsd.cargar(ConjuntoXsd.ID_VIGENTE), manual, cache, descargador);
    }

    /** Cantidad de archivos (no directorios) bajo {@code dir}, en cualquier nivel. */
    private static long archivosEn(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            return 0;
        }
        try (Stream<Path> s = Files.walk(dir)) {
            return s.filter(Files::isRegularFile).count();
        }
    }

    /** Ruta de un archivo en la caché: {@code <cache>/<sha256 esperado>/<nombre>}. */
    private static Path enCache(Path cache, byte[] contenido) {
        return cache.resolve(CargadorEsquemas.sha256(contenido)).resolve("Prueba_V4.4.xsd");
    }

    // --- descarga y caché ---

    @Test
    void descargaCorrecta_seGuardaEnLaCacheYLaSegundaVezNoPideNada(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(CONTENIDO))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThat(c.obtener(archivo(CONTENIDO))).isEqualTo(CONTENIDO);
            assertThat(Files.readAllBytes(enCache(cache, CONTENIDO))).isEqualTo(CONTENIDO);
            assertThat(archivosEn(cache)).isEqualTo(1); // ni temporales

            assertThat(c.obtener(archivo(CONTENIDO))).isEqualTo(CONTENIDO);
            assertThat(servidor.peticiones()).isEqualTo(1);
        }
    }

    @Test
    void descarga_mandaElUserAgentDelProyecto(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(CONTENIDO))) {
            cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES))
                    .obtener(archivo(CONTENIDO));

            assertThat(servidor.userAgents()).containsExactly(Descargador.USER_AGENT);
            assertThat(Descargador.USER_AGENT)
                    .matches("comprobante-cr/\\S+ \\(\\+https://github\\.com/Frandercc1234/comprobante-cr\\)");
            assertThat(Descargador.VERSION).isNotBlank();
        }
    }

    @Test
    void hashIncorrecto_esErrorExplicitoYNadaQuedaEnLaCache(@TempDir Path cache) throws Exception {
        byte[] otro = "otro contenido".getBytes(StandardCharsets.UTF_8);
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(otro))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));
            ArchivoXsd esperado = archivo(CONTENIDO);

            assertThatThrownBy(() -> c.obtener(esperado))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class, e -> {
                        assertThat(e.archivo()).isEqualTo("Prueba_V4.4.xsd");
                        assertThat(e.origen()).isEqualTo(esperado.url());
                        assertThat(e.hashEsperado()).isEqualTo(CargadorEsquemas.sha256(CONTENIDO));
                        assertThat(e.hashObtenido()).isEqualTo(CargadorEsquemas.sha256(otro));
                        assertThat(e.getMessage()).contains(e.hashEsperado(), e.hashObtenido(), "otro esquema");
                    });
            assertThat(archivosEn(cache)).isZero();
        }
    }

    @Test
    void reintenta_ante400Y503_yDespuesRespondeBien(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> switch (n) {
            case 1 -> ServidorLocal.Respuesta.codigo(400);
            case 2 -> ServidorLocal.Respuesta.codigo(503);
            default -> ServidorLocal.Respuesta.ok(CONTENIDO);
        })) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThat(c.obtener(archivo(CONTENIDO))).isEqualTo(CONTENIDO);
            assertThat(servidor.peticiones()).isEqualTo(3);
        }
    }

    @Test
    void siempreFalla_agotaLosReintentosYReportaElCodigoHttp(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.codigo(503))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class, e -> {
                        assertThat(e.codigoHttp()).isEqualTo(503);
                        assertThat(e.getMessage()).contains("503", "Prueba_V4.4.xsd", "127.0.0.1");
                        assertThat(e.hashObtenido()).isNull();
                    });
            assertThat(servidor.peticiones()).isEqualTo(3); // 1 intento + 2 reintentos
            assertThat(archivosEn(cache)).isZero();
        }
    }

    @Test
    void error404_noSeReintenta(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.codigo(404))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class,
                            e -> assertThat(e.codigoHttp()).isEqualTo(404));
            assertThat(servidor.peticiones()).isEqualTo(1);
        }
    }

    @Test
    void errorDeRed_seReintentaYAlFinalSeReportaSinCodigoHttp(@TempDir Path cache) throws Exception {
        int puertoCerrado;
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(CONTENIDO))) {
            puertoCerrado = servidor.puerto();
        }
        Descargador d = new Descargador(url -> URI.create("http://127.0.0.1:" + puertoCerrado + "/x"), true,
                SIN_ESPERA, Descargador.MAX_BYTES);

        assertThatThrownBy(() -> cargador(null, cache, d).obtener(archivo(CONTENIDO)))
                .isInstanceOfSatisfying(EsquemaNoDisponibleException.class, e -> {
                    assertThat(e.codigoHttp()).isNull();
                    assertThat(e.getMessage()).contains("error de red");
                    assertThat(e.getCause()).isInstanceOf(IOException.class);
                });
    }

    @Test
    void cacheNoEscribible_seUsanLosBytesVerificadosSinFallar(@TempDir Path base) throws Exception {
        Path archivoEnVezDeDirectorio = Files.writeString(base.resolve("ocupado"), "no soy un directorio");
        Path cache = archivoEnVezDeDirectorio.resolve("xsd"); // createDirectories falla: el padre es un archivo
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(CONTENIDO))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThat(c.obtener(archivo(CONTENIDO))).isEqualTo(CONTENIDO);
            assertThat(Files.readString(archivoEnVezDeDirectorio)).isEqualTo("no soy un directorio");
        }
    }

    @Test
    void cacheNoEscribible_perohashIncorrectoSigueSiendoErrorExplicito(@TempDir Path base) throws Exception {
        Path ocupado = Files.writeString(base.resolve("ocupado"), "x");
        byte[] otro = "otro".getBytes(StandardCharsets.UTF_8);
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(otro))) {
            CargadorEsquemas c = cargador(null, ocupado.resolve("xsd"),
                    descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class,
                            e -> assertThat(e.hashObtenido()).isEqualTo(CargadorEsquemas.sha256(otro)));
        }
    }

    @Test
    void laCacheSeIdentificaPorElHashEsperado_unXsdNuevoConElMismoNombreNoChocaConElViejo(@TempDir Path cache)
            throws Exception {
        byte[] viejo = "version vieja".getBytes(StandardCharsets.UTF_8);
        byte[] nuevo = "version nueva".getBytes(StandardCharsets.UTF_8);
        Path rutaVieja = enCache(cache, viejo);
        Files.createDirectories(rutaVieja.getParent());
        Files.write(rutaVieja, viejo);
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(nuevo))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThat(c.obtener(archivo(nuevo))).isEqualTo(nuevo);
            assertThat(Files.readAllBytes(enCache(cache, nuevo))).isEqualTo(nuevo);
            assertThat(Files.readAllBytes(rutaVieja)).isEqualTo(viejo);
        }
    }

    @Test
    void redireccionMalFormada_esErrorExplicitoSinExcepcionCruda(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.redireccion("http://[mal"))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class,
                            e -> assertThat(e.getMessage()).contains("mal formada"));
        }
    }

    @Test
    void lasEsperasYElTopeDeProduccion_sonLosDocumentados() {
        assertThat(Descargador.ESPERAS_MS).containsExactly(1_000, 3_000);
        assertThat(Descargador.MAX_BYTES).isEqualTo(5 * 1024 * 1024);
    }

    // --- redirecciones, esquema y tamaño ---

    @Test
    void redireccionAHttpNoLocal_seRechazaSinSeguirla(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(
                n -> ServidorLocal.Respuesta.redireccion("http://example.com/Prueba_V4.4.xsd"))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class, e -> {
                        assertThat(e.origen()).startsWith("http://example.com");
                        assertThat(e.getMessage()).contains("https");
                    });
            assertThat(servidor.peticiones()).isEqualTo(1);
            assertThat(archivosEn(cache)).isZero();
        }
    }

    @Test
    void redireccionALaMismaMaquina_seSigueEnModoDePruebas(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> n == 1
                ? ServidorLocal.Respuesta.redireccion("/otro")
                : ServidorLocal.Respuesta.ok(CONTENIDO))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThat(c.obtener(archivo(CONTENIDO))).isEqualTo(CONTENIDO);
            assertThat(servidor.peticiones()).isEqualTo(2);
        }
    }

    @Test
    void demasiadasRedirecciones_seRechazan(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.redireccion("/vuelta"))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class,
                            e -> assertThat(e.getMessage()).contains("redirecciones"));
            assertThat(servidor.peticiones()).isEqualTo(4); // la primera y 3 redirecciones
        }
    }

    @Test
    void descargadorDeProduccion_noAceptaHttpAunqueSeaLocal(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(CONTENIDO))) {
            ArchivoXsd http = new ArchivoXsd("Prueba_V4.4.xsd", "http://127.0.0.1:" + servidor.puerto() + "/x",
                    CargadorEsquemas.sha256(CONTENIDO));

            assertThatThrownBy(() -> cargador(null, cache, new Descargador()).obtener(http))
                    .isInstanceOf(EsquemaNoDisponibleException.class)
                    .hasMessageContaining("https");
            assertThat(servidor.peticiones()).isZero();
        }
    }

    @Test
    void topeDeTamano_conContentLength(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(new byte[1000]))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, 100));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOf(EsquemaNoDisponibleException.class)
                    .hasMessageContaining("tope");
            assertThat(servidor.peticiones()).isEqualTo(1);
            assertThat(archivosEn(cache)).isZero();
        }
    }

    @Test
    void topeDeTamano_sinContentLength(@TempDir Path cache) throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.okSinLargo(new byte[1000]))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, 100));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOf(EsquemaNoDisponibleException.class)
                    .hasMessageContaining("tope");
            assertThat(archivosEn(cache)).isZero();
        }
    }

    // --- caché alterada ---

    @Test
    void cacheConArchivoAlterado_esErrorYNoSeSobrescribe(@TempDir Path cache) throws Exception {
        byte[] alterado = "alterado".getBytes(StandardCharsets.UTF_8);
        Path plantado = enCache(cache, CONTENIDO);
        Files.createDirectories(plantado.getParent());
        Path enCache = Files.write(plantado, alterado);
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(CONTENIDO))) {
            CargadorEsquemas c = cargador(null, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class, e -> {
                        assertThat(e.origen()).isEqualTo(enCache.toString());
                        assertThat(e.hashEsperado()).isEqualTo(CargadorEsquemas.sha256(CONTENIDO));
                        assertThat(e.hashObtenido()).isEqualTo(CargadorEsquemas.sha256(alterado));
                    });
            assertThat(Files.readAllBytes(enCache)).isEqualTo(alterado);
            assertThat(servidor.peticiones()).isZero();
        }
    }

    // --- directorio manual ---

    @Test
    void directorioManualConArchivoBueno_noHaceNingunaPeticion(@TempDir Path manual, @TempDir Path cache)
            throws Exception {
        Files.write(manual.resolve("Prueba_V4.4.xsd"), CONTENIDO);
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(CONTENIDO))) {
            CargadorEsquemas c = cargador(manual, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThat(c.obtener(archivo(CONTENIDO))).isEqualTo(CONTENIDO);
            assertThat(servidor.peticiones()).isZero();
            assertThat(archivosEn(cache)).isZero();
        }
    }

    @Test
    void directorioManualConArchivoAlterado_esError(@TempDir Path manual, @TempDir Path cache) throws Exception {
        byte[] alterado = "alterado".getBytes(StandardCharsets.UTF_8);
        Files.write(manual.resolve("Prueba_V4.4.xsd"), alterado);
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(CONTENIDO))) {
            CargadorEsquemas c = cargador(manual, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class, e -> {
                        assertThat(e.hashObtenido()).isEqualTo(CargadorEsquemas.sha256(alterado));
                        assertThat(e.origen()).startsWith(manual.toString());
                    });
            assertThat(servidor.peticiones()).isZero();
        }
    }

    @Test
    void directorioManualSinElArchivo_esErrorYNoDescargaNada(@TempDir Path manual, @TempDir Path cache)
            throws Exception {
        try (ServidorLocal servidor = new ServidorLocal(n -> ServidorLocal.Respuesta.ok(CONTENIDO))) {
            CargadorEsquemas c = cargador(manual, cache, descargadorLocal(servidor, SIN_ESPERA, Descargador.MAX_BYTES));

            assertThatThrownBy(() -> c.obtener(archivo(CONTENIDO)))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class,
                            e -> assertThat(e.getMessage()).contains("no existe"));
            assertThat(servidor.peticiones()).isZero();
            assertThat(archivosEn(cache)).isZero();
        }
    }

    // --- propiedad de sistema ---

    @Test
    void laPropiedadDeSistemaIndicaElDirectorioManual(@TempDir Path manual) throws Exception {
        String anterior = System.getProperty(CargadorEsquemas.PROPIEDAD_DIRECTORIO);
        try {
            System.setProperty(CargadorEsquemas.PROPIEDAD_DIRECTORIO, manual.toString());
            // Con directorio manual vacío no se descarga nada: falla con "no existe".
            assertThatThrownBy(() -> new CargadorEsquemas()
                    .esquema(io.github.frandercc1234.comprobantecr.resultado.TipoComprobante.FACTURA))
                    .isInstanceOfSatisfying(EsquemaNoDisponibleException.class, e -> {
                        assertThat(e.origen()).startsWith(manual.toString());
                        assertThat(e.getMessage()).contains("no existe");
                    });
            CargadorEsquemas a = CargadorEsquemas.porDefecto();
            assertThat(CargadorEsquemas.porDefecto()).isSameAs(a);
        } finally {
            if (anterior == null) {
                System.clearProperty(CargadorEsquemas.PROPIEDAD_DIRECTORIO);
            } else {
                System.setProperty(CargadorEsquemas.PROPIEDAD_DIRECTORIO, anterior);
            }
        }
    }

    @Test
    void listaDeArchivosDelConjunto_tieneLosCuatroTiposMasXmldsig() {
        ConjuntoXsd c = ConjuntoXsd.cargar(ConjuntoXsd.ID_VIGENTE);

        List<String> nombres = c.porTipo().values().stream().map(ArchivoXsd::nombre).sorted().toList();
        assertThat(nombres).containsExactly("FacturaElectronica_V4.4.xsd", "NotaCreditoElectronica_V4.4.xsd",
                "NotaDebitoElectronica_V4.4.xsd", "TiqueteElectronico_V4.4.xsd");
        assertThat(c.xmldsig().nombre()).isEqualTo("xmldsig-core-schema.xsd");
    }
}
