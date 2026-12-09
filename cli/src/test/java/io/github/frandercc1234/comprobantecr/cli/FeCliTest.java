package io.github.frandercc1234.comprobantecr.cli;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.Firmador;
import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.reglas.CatalogoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ExportadorCatalogo;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileDescriptor;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import java.util.stream.Stream;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Pruebas de {@code fe} en el mismo proceso. Usan los casos commiteados de core y los XSD de la caché del
 * usuario (se descargan una vez, como en core). El .p12 se crea en un directorio temporal en cada corrida.
 */
class FeCliTest {

    private static final Path CASOS = Path.of("..", "core", "src", "test", "resources", "casos");
    private static final Path VALIDO = CASOS.resolve("validos").resolve("factura.xml");
    private static final Path CON_ERROR = CASOS.resolve("invalidos").resolve("CLAVE-FECHA.xml");
    private static final String CLAVE = "clave-ficticia-de-prueba";

    @TempDir
    static Path temporalComun;

    private static Path p12;

    @TempDir
    Path dir;

    private record Corrida(int codigo, String out, String err) {}

    @BeforeAll
    static void crearP12() throws Exception {
        KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
        generador.initialize(2048);
        KeyPair par = generador.generateKeyPair();
        X500Name nombre = new X500Name("CN=Firmante Ficticio de Prueba (sin validez),C=CR");
        Instant ahora = Instant.now();
        var constructor = new JcaX509v3CertificateBuilder(nombre, BigInteger.ONE,
                Date.from(ahora.minus(Duration.ofDays(1))), Date.from(ahora.plus(Duration.ofDays(1))),
                nombre, par.getPublic());
        X509Certificate certificado = new JcaX509CertificateConverter().getCertificate(
                constructor.build(new JcaContentSignerBuilder("SHA256withRSA").build(par.getPrivate())));
        KeyStore almacen = KeyStore.getInstance("PKCS12");
        almacen.load(null, null);
        almacen.setKeyEntry("firma", par.getPrivate(), CLAVE.toCharArray(), new Certificate[] {certificado});
        p12 = temporalComun.resolve("prueba.p12");
        try (OutputStream out = Files.newOutputStream(p12)) {
            almacen.store(out, CLAVE.toCharArray());
        }
    }

    private static Corrida fe(Map<String, String> variables, Supplier<char[]> consola, boolean color, String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int codigo = FeCli.ejecutar(new Entorno(new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8), variables::get, consola, color), args);
        return new Corrida(codigo, out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
    }

    private static Corrida fe(String... args) {
        return fe(Map.of(), () -> null, false, args);
    }

    private Path escribir(String nombre, String contenido) throws IOException {
        return Files.writeString(dir.resolve(nombre), contenido, StandardCharsets.UTF_8);
    }

    /** El válido sin firma: lo que se le pasa a {@code firmar}. */
    private Path borrador() throws IOException {
        return escribir("factura.xml", Files.readString(VALIDO).replaceAll("(?s)<ds:Signature\\b.*?</ds:Signature>", ""));
    }

    // ------------------------------------------------------------------ validar

    @Test
    void unComprobanteValidoSaleConCero() {
        Corrida c = fe("validar", VALIDO.toString());

        assertThat(c.codigo()).as(c.err()).isZero();
        assertThat(c.out()).contains("SIN ERRORES", "FacturaElectronica (01)", "4.4-2026-04").doesNotContain("\u001B");
        assertThat(c.err()).isEmpty();
    }

    @Test
    void unComprobanteConErroresSaleConUnoYSoloEseError() {
        Corrida c = fe("validar", CON_ERROR.toString());

        assertThat(c.codigo()).isEqualTo(1);
        assertThat(c.out()).contains("errores: 1,", "ERROR CLAVE-FECHA", "línea 3", "Cómo corregir:");
    }

    @Test
    void conVariosArchivosSaleElPeorCodigo() {
        assertThat(fe("validar", VALIDO.toString(), CON_ERROR.toString()).codigo()).isEqualTo(1);

        Corrida c = fe("validar", dir.resolve("no-existe.xml").toString(), CON_ERROR.toString(), VALIDO.toString());

        assertThat(c.codigo()).isEqualTo(2);
        assertThat(c.err()).contains("No existe el archivo");
        assertThat(c.out()).contains("CLAVE-FECHA", "SIN ERRORES");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "", "validar", "otra-cosa", "validar --formato xml a.xml", "validar --conjunto 1.0-2000-01 a.xml",
        "validar --tolerancia -1 a.xml", "validar --tolerancia abc a.xml", "validar --xsd-dir no-existe a.xml",
        "validar no-existe.xml", "validar .", "verificar", "verificar no-existe.xml", "firmar a.xml",
        "reglas --formato yaml"})
    void losErroresDeUsoYDeLecturaSalenConDosSinTraza(String linea) {
        Corrida c = fe(linea.isEmpty() ? new String[0] : linea.split(" "));

        assertThat(c.codigo()).as(c.err()).isEqualTo(2);
        assertThat(c.err()).startsWith("fe: ").doesNotContain("Exception", "\tat ", "error inesperado");
        assertThat(c.out()).isEmpty();
    }

    @Test
    void unArchivoDeMasDeDiezMiBNoSeValida() throws IOException {
        Path grande = dir.resolve("grande.xml");
        try (RandomAccessFile f = new RandomAccessFile(grande.toFile(), "rw")) {
            f.setLength(64L * 1024 * 1024);
        }

        Corrida c = fe("validar", grande.toString());

        assertThat(c.codigo()).isEqualTo(2);
        assertThat(c.err()).contains("supera el máximo");
    }

    @Test
    void sinEsquemasDisponiblesSaleConDos() {
        Corrida c = fe("validar", "--xsd-dir", dir.toString(), VALIDO.toString());

        assertThat(c.codigo()).isEqualTo(2);
        assertThat(c.err()).contains("No se pudo obtener el esquema").doesNotContain("\tat ");
    }

    @Test
    void laOpcionSinFirmaAceptaUnBorradorYLoDice() throws IOException {
        Path borrador = borrador();

        assertThat(fe("validar", borrador.toString()).out()).contains("FIRMA-PRESENTE");
        Corrida c = fe("validar", "--sin-firma", borrador.toString());

        assertThat(c.codigo()).as(c.out()).isZero();
        assertThat(c.out()).contains("es un borrador");
    }

    @Test
    void laToleranciaCambiaElResultado() {
        String descuadrado = CASOS.resolve("invalidos").resolve("RESUMEN-VENTA-NETA.xml").toString();

        // El caso mueve 100: con una tolerancia mayor deja de reportarse esa regla.
        assertThat(fe("validar", descuadrado).out()).contains("ERROR RESUMEN-VENTA-NETA");
        assertThat(fe("validar", "--tolerancia", "100", descuadrado).out()).doesNotContain("ERROR RESUMEN-VENTA-NETA");
    }

    @Test
    void elJsonDeUnArchivoEsElResultado() throws IOException {
        Corrida c = fe("validar", "--formato", "json", "--sin-firma", "--conjunto", "4.4-2026-04",
                CON_ERROR.toString());
        Resultado r = Validador.conConjunto("4.4-2026-04")
                .conOpciones(OpcionesValidacion.porDefecto().conExigirFirma(false))
                .validar(Files.readAllBytes(CON_ERROR));

        assertThat(c.codigo()).isEqualTo(1);
        assertThat(c.out().replaceFirst("\"duracionMs\": \\d+", "\"duracionMs\": " + r.duracionMs()))
                .isEqualTo(Json.resultado(r, null) + "\n");
        assertThat(c.out()).contains("\"valido\": false", "\"tipo\": \"FACTURA\"", "\"version\": \"4.4\"",
                "\"conjuntoReglas\": \"4.4-2026-04\"", "\"sinFirma\": true", "\"reglaId\": \"CLAVE-FECHA\"",
                "\"severidad\": \"ERROR\"", "\"linea\": 3", "\"comoCorregir\":", "\"referencia\":", "\"duracionMs\":");
    }

    @Test
    void elJsonDeVariosArchivosEsUnArregloConElArchivo() {
        Corrida c = fe("validar", "--formato", "json", VALIDO.toString(), "no-existe.xml");

        assertThat(c.codigo()).isEqualTo(2);
        assertThat(c.out()).startsWith("[\n{\n  \"archivo\": ").endsWith("}\n]\n")
                .contains("\"valido\": true", "\"hallazgos\": []", "\"error\": \"No existe el archivo: no-existe.xml\"");
    }

    @Test
    void elTextoDelXmlYDelNombreNoLlegaComoControlALaTerminal() throws IOException {
        // U+009B es el CSI de un byte y U+202E invierte el texto: XML 1.0 los permite tal cual.
        Path malo = escribir("malo\u202Egpj.xml", Files.readString(VALIDO)
                .replace("persona@example.org", "\u009B2J\u202E&#13;"));

        for (String formato : new String[] {"texto", "json"}) {
            Corrida c = fe("validar", "--formato", formato, malo.toString(), malo.toString());

            assertThat(c.codigo()).isEqualTo(1);
            assertThat(c.out()).contains("CORREO-FORMATO", "\\u202e")
                    .doesNotContain("\u009B", "‮", "\r2J", "\u001B");
        }
        // El core ya limpia los valores que repite en sus mensajes; la CLI no depende de eso.
        assertThat(Texto.limpiar("a\u001B[31mb\r\n\u009B")).isEqualTo("a\\u001b[31mb  \\u009b");
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Json.escribir(new PrintStream(salida), "\"\u007F\u009B‮ñ\"");
        assertThat(salida.toString(StandardCharsets.UTF_8)).isEqualTo("\"\\u007f\\u009b\\u202eñ\"\n");
    }

    @Test
    void conColorSoloSiLaTerminalLoAdmite() {
        assertThat(fe(Map.of(), () -> null, true, "validar", VALIDO.toString()).out()).contains("\u001B[32m");

        assertThat(Entorno.admiteColor(Map.<String, String>of()::get, true, false)).isTrue();
        assertThat(Entorno.admiteColor(Map.<String, String>of()::get, false, false)).isFalse();
        assertThat(Entorno.admiteColor(Map.of("NO_COLOR", "1")::get, true, false)).isFalse();
        assertThat(Entorno.admiteColor(Map.of("TERM", "dumb")::get, true, false)).isFalse();
        assertThat(Entorno.admiteColor(Map.<String, String>of()::get, true, true)).isFalse();
        assertThat(Entorno.admiteColor(Map.of("WT_SESSION", "x")::get, true, true)).isTrue();
    }

    // ------------------------------------------------------------------ firmar y verificar

    @Test
    void firmaConLaClaveDeLaVariableYNoTocaLaEntrada() throws IOException {
        Path entrada = borrador();
        byte[] original = Files.readAllBytes(entrada);

        Corrida c = fe(Map.of("FE_P12_CLAVE", CLAVE), () -> {
            throw new AssertionError("no debe pedir la clave por consola");
        }, false, "firmar", entrada.toString(), "--p12", p12.toString());

        Path salida = dir.resolve("factura-firmado.xml");
        assertThat(c.codigo()).as(c.err()).isZero();
        assertThat(c.out() + c.err()).doesNotContain(CLAVE);
        assertThat(Files.readAllBytes(entrada)).isEqualTo(original);
        assertThat(Firmador.verificar(Files.readAllBytes(salida)).valida()).isTrue();
        Corrida v = fe("verificar", salida.toString());
        assertThat(v.codigo()).isZero();
        assertThat(v.out()).contains("LA FIRMA VERIFICA", "Firmante Ficticio de Prueba", "CA del BCCR");
        assertThat(fe("validar", salida.toString()).codigo()).isZero();
    }

    @Test
    void firmaConLaClaveDeConsolaYLaBorra() throws IOException {
        char[] tecleada = CLAVE.toCharArray();
        Path salida = dir.resolve("otra.xml");

        Corrida c = fe(Map.of(), () -> tecleada, false,
                "firmar", borrador().toString(), "--p12", p12.toString(), "--salida", salida.toString());

        assertThat(c.codigo()).as(c.err()).isZero();
        assertThat(salida).exists();
        assertThat(tecleada).containsOnly('\0');
    }

    @Test
    void sinVariableNiConsolaSaleConDos() throws IOException {
        Corrida c = fe("firmar", borrador().toString(), "--p12", p12.toString());

        assertThat(c.codigo()).isEqualTo(2);
        assertThat(c.err()).contains("FE_P12_CLAVE");
    }

    @Test
    void conClaveOP12IncorrectosSaleConDosYNoDejaArchivos() throws IOException {
        Path entrada = borrador();
        Path falso = escribir("falso.p12", "no es un p12");

        Corrida mala = fe(Map.of("FE_P12_CLAVE", "secreto-equivocado"), () -> null, false,
                "firmar", entrada.toString(), "--p12", p12.toString());
        Corrida rota = fe(Map.of("FE_P12_CLAVE", CLAVE), () -> null, false,
                "firmar", entrada.toString(), "--p12", falso.toString());

        assertThat(mala.codigo()).isEqualTo(2);
        assertThat(rota.codigo()).isEqualTo(2);
        assertThat(mala.err()).contains("No se pudo abrir el archivo .p12")
                .doesNotContain("secreto-equivocado", "Exception");
        assertThat(archivos()).containsExactly("factura.xml", "falso.p12");
    }

    @Test
    void noSobrescribeLaEntradaNiOtroArchivo() throws IOException {
        Path entrada = borrador();
        byte[] original = Files.readAllBytes(entrada);
        Path otro = escribir("otro.xml", "no tocar");
        Map<String, String> variables = new HashMap<>(Map.of("FE_P12_CLAVE", CLAVE));

        for (Path destino : new Path[] {entrada, otro}) {
            Corrida c = fe(variables, () -> null, false,
                    "firmar", entrada.toString(), "--p12", p12.toString(), "--salida", destino.toString());

            assertThat(c.codigo()).isEqualTo(2);
            assertThat(c.err()).contains("no se sobrescribe");
        }
        assertThat(Files.readAllBytes(entrada)).isEqualTo(original);
        assertThat(otro).hasContent("no tocar");
        assertThat(archivos()).containsExactly("factura.xml", "otro.xml");
    }

    @Test
    void noFirmaUnXmlYaFirmado() {
        Corrida c = fe(Map.of("FE_P12_CLAVE", CLAVE), () -> null, false,
                "firmar", VALIDO.toString(), "--p12", p12.toString(), "--salida", dir.resolve("x.xml").toString());

        assertThat(c.codigo()).isEqualTo(2);
        assertThat(c.err()).contains("ya tiene un ds:Signature");
        assertThat(dir.resolve("x.xml")).doesNotExist();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "firmar a.xml --p12 b.p12 --clave secreto123", "firmar a.xml --p12 b.p12 --clave=secreto123",
        "firmar a.xml --p12 b.p12 secreto123", "firmar a.xml --p12 b.p12 -psecreto123",
        "firma a.xml --p12 b.p12 secreto123", "Firmar a.xml --p12 b.p12 secreto123",
        "--clave=secreto123 firmar a.xml", "validar a.xml --clave secreto123",
        "firmar a.xml --p12 b.p12 --p12 secreto123", "reglas --formato secreto123",
        "validar a.xml --tolerancia secreto123"})
    void laClaveTecleadaComoArgumentoNoSeRepite(String linea) {
        Corrida c = fe(linea.split(" "));

        assertThat(c.codigo()).isEqualTo(2);
        assertThat(c.out() + c.err()).doesNotContain("secreto123");
    }

    @Test
    void laClavePuestaEnElLugarDelP12NoSeRepite() throws IOException {
        Corrida c = fe("firmar", borrador().toString(), "--p12", "secreto123");

        assertThat(c.codigo()).isEqualTo(2);
        assertThat(c.err()).contains("--p12").doesNotContain("secreto123");
    }

    @Test
    void conJsonUnFalloTambienSaleComoJson() {
        Corrida inexistente = fe("validar", "--formato", "json", "no-existe.xml");
        Corrida sinEsquemas = fe("validar", "--formato", "json", "--xsd-dir", dir.toString(), VALIDO.toString());
        Corrida conjunto = fe("validar", "--formato", "json", "--conjunto", "1.0-2000-01", VALIDO.toString());

        assertThat(inexistente.out())
                .isEqualTo("{\n  \"archivo\": \"no-existe.xml\",\n  \"error\": \"No existe el archivo: no-existe.xml\"\n}\n");
        assertThat(sinEsquemas.out()).startsWith("{\n  \"archivo\": ").contains("\"error\": \"No se pudo obtener");
        assertThat(conjunto.out()).startsWith("{\n  \"error\": \"No existe el conjunto");
        assertThat(Stream.of(inexistente, sinEsquemas, conjunto)).allMatch(c -> c.codigo() == 2);
    }

    @Test
    void unaConfiguracionDeRegistroPropiaNoReactivaSantuario() throws IOException {
        String raiz = "org.apache.xml.security";
        try {
            LogManager.getLogManager().readConfiguration(new ByteArrayInputStream((raiz + ".signature.Reference.level=ALL\n"
                    + raiz + ".c14n.level=ALL\n").getBytes(StandardCharsets.UTF_8)));
            // Uno ya creado antes de fe y otro que se crea después.
            Logger creado = Logger.getLogger(raiz + ".signature.Reference");
            assertThat(creado.isLoggable(Level.FINE)).isTrue();

            assertThat(fe("--version").codigo()).isZero();

            assertThat(creado.isLoggable(Level.SEVERE)).isFalse();
            assertThat(Logger.getLogger(raiz + ".c14n").isLoggable(Level.SEVERE)).isFalse();
        } finally {
            LogManager.getLogManager().readConfiguration();
        }
    }

    @Test
    void redirigidaLaSalidaEsUtf8YEnTerminalSeUsaLaDelSistema() {
        assertThat(Entorno.salida(true, System.out, FileDescriptor.out)).isSameAs(System.out);
        assertThat(Entorno.salida(false, System.out, FileDescriptor.out).charset()).isEqualTo(StandardCharsets.UTF_8);
    }

    @Test
    void verificarUnComprobanteAlteradoSaleConUnoYSinRegistroDeSantuario() throws IOException {
        Path alterado = escribir("alterado.xml",
                Files.readString(VALIDO).replace("Empresa Ejemplo S.A.", "Otra Empresa Ejemplo S.A."));

        Corrida c = fe("verificar", alterado.toString());

        assertThat(c.codigo()).isEqualTo(1);
        assertThat(c.out()).contains("LA FIRMA NO VERIFICA", "FIRMA-INTEGRIDAD");
        assertThat(Logger.getLogger("org.apache.xml.security.signature.Reference").isLoggable(Level.SEVERE)).isFalse();
        assertThat(fe("verificar", borrador().toString()).codigo()).isEqualTo(1);
    }

    // ------------------------------------------------------------------ reglas y versión

    @Test
    void reglasListaElCatalogoEnTextoYEnJson() {
        Corrida texto = fe("reglas");
        Corrida json = fe("reglas", "--formato", "json");

        assertThat(texto.codigo()).isZero();
        assertThat(texto.out()).contains("42 reglas", "CLAVE-FECHA", "FIRMA-XADES");
        assertThat(json.codigo()).isZero();
        assertThat(json.out()).isEqualTo(ExportadorCatalogo.exportar(CatalogoReglas.vigente()));
    }

    @Test
    void versionYAyudaSalenConCero() {
        Corrida version = fe("--version");

        assertThat(version.codigo()).isZero();
        assertThat(version.out()).startsWith("fe 0.").contains("4.4-2026-04").doesNotContain("${");
        assertThat(fe("--help").out()).contains("validar", "firmar", "verificar", "reglas");
        assertThat(fe("firmar", "--help").out()).doesNotContain(String.valueOf((char) 27));
        assertThat(fe("firmar", "--help").codigo()).isZero();
    }

    private java.util.List<String> archivos() throws IOException {
        try (Stream<Path> lista = Files.list(dir)) {
            return lista.map(p -> p.getFileName().toString()).sorted().toList();
        }
    }
}
