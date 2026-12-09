package io.github.frandercc1234.comprobantecr.casos;

import io.github.frandercc1234.comprobantecr.Firmador;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.regex.Pattern;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

/**
 * Firma de verdad los XML de prueba (decisión del autor para el paso 10): reemplaza la firma de relleno del
 * generador por una XAdES-EPES hecha con un .p12 que se crea en cada corrida, en un directorio temporal
 * fuera del repositorio. El certificado es autofirmado y sus datos son ficticios.
 *
 * <p>Los XML commiteados en {@code casos/} están firmados de verdad con un certificado de esos: su llave
 * privada se genera en memoria al regenerarlos y se descarta; en el repositorio queda solo el XML firmado.
 */
public final class FirmaDePrueba {

    /** Contraseña ficticia del .p12 temporal: no protege nada real. */
    public static final char[] CLAVE = "clave-ficticia-de-prueba".toCharArray();
    public static final String SUJETO = "CN=Firmante Ficticio de Prueba (sin validez),O=Empresa Ejemplo S.A.,C=CR";

    /** Firma de relleno del generador, con su comentario. */
    private static final Pattern RELLENO =
            Pattern.compile("(?s)(<!-- Firma ficticia de relleno.*?-->\\s*)?<ds:Signature\\b.*?</ds:Signature>");

    /** Firma de relleno completa, con el espacio que la rodea; el grupo 1 es el espacio antes del elemento. */
    private static final Pattern RELLENO_CON_ESPACIO = Pattern.compile(
            "(?s)<!-- Firma ficticia de relleno[^>]*-->(\\s*)<ds:Signature\\b.*?</ds:Signature>\\s*");
    private static final Pattern FIRMA = Pattern.compile("(?s)<ds:Signature\\b.*?</ds:Signature>");
    private static final String COMENTARIO_COMMITEADO =
            "<!-- Firma de un certificado ficticio y desechable, solo para pruebas: no tiene validez. -->";

    private static Credencial credencial;
    private static Firmador firmador;

    /** Llave y certificado autofirmado. */
    public record Credencial(PrivateKey llave, X509Certificate certificado) {}

    private FirmaDePrueba() {}

    /** Credencial RSA de 2048 bits, creada una vez por corrida. */
    public static synchronized Credencial credencial() {
        if (credencial == null) {
            credencial = credencial(2048, SUJETO);
        }
        return credencial;
    }

    /** Firmador abierto desde un .p12 temporal, como lo usaría la CLI. */
    public static synchronized Firmador firmador() {
        if (firmador == null) {
            firmador = Firmador.desdeP12(p12(credencial(), CLAVE), CLAVE);
        }
        return firmador;
    }

    public static Credencial credencial(int bits, String sujeto) {
        try {
            KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
            generador.initialize(bits);
            KeyPair par = generador.generateKeyPair();
            X500Name nombre = new X500Name(sujeto);
            Instant ahora = Instant.now();
            var constructor = new JcaX509v3CertificateBuilder(nombre, BigInteger.valueOf(ahora.toEpochMilli()),
                    Date.from(ahora.minus(Duration.ofDays(1))), Date.from(ahora.plus(Duration.ofDays(365))),
                    nombre, par.getPublic());
            var firmante = new JcaContentSignerBuilder("SHA256withRSA").build(par.getPrivate());
            X509Certificate certificado = new JcaX509CertificateConverter().getCertificate(constructor.build(firmante));
            return new Credencial(par.getPrivate(), certificado);
        } catch (GeneralSecurityException | OperatorCreationException e) {
            throw new IllegalStateException("No se pudo crear la credencial de prueba", e);
        }
    }

    /** Escribe la credencial en un .p12 de un directorio temporal que se borra al salir. */
    public static Path p12(Credencial c, char[] clave) {
        try {
            Path dir = Files.createTempDirectory("comprobante-cr-p12-");
            Path archivo = dir.resolve("prueba.p12");
            KeyStore almacen = KeyStore.getInstance("PKCS12");
            almacen.load(null, null);
            almacen.setKeyEntry("firma", c.llave(), clave, new Certificate[] {c.certificado()});
            try (OutputStream out = Files.newOutputStream(archivo)) {
                almacen.store(out, clave);
            }
            archivo.toFile().deleteOnExit();
            dir.toFile().deleteOnExit();
            return archivo;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo escribir el .p12 de prueba", e);
        }
    }

    /** Quita la firma de relleno (si la hay) sin tocar nada más. */
    public static String sinRelleno(String xml) {
        return RELLENO.matcher(xml).replaceFirst("");
    }

    /**
     * Texto que debe tener un XML commiteado si se le quita la firma: el generado, sin la firma de relleno y
     * con el comentario que aclara de qué certificado es la firma. La firma se inserta justo antes de la
     * etiqueta de cierre de la raíz.
     */
    public static String sinFirmaEsperado(byte[] generado) {
        String xml = new String(generado, StandardCharsets.UTF_8);
        String base = RELLENO_CON_ESPACIO.matcher(xml).replaceFirst(COMENTARIO_COMMITEADO + "$1");
        if (base.equals(xml)) {
            throw new IllegalStateException("El XML generado no trae la firma de relleno");
        }
        return base;
    }

    /** El XML sin sus {@code ds:Signature}; todo lo demás queda byte a byte. */
    public static String quitarFirma(String xml) {
        return FIRMA.matcher(xml).replaceAll("");
    }

    /**
     * Escribe y firma el archivo commiteado solo si hace falta: no existe, cambió su contenido fuera de la
     * firma o su firma ya no verifica. Así regenerar no toca los archivos que siguen al día.
     */
    public static void regenerar(Path archivo, byte[] generado) throws IOException {
        String esperado = sinFirmaEsperado(generado);
        if (Files.exists(archivo)) {
            byte[] actual = Files.readAllBytes(archivo);
            if (quitarFirma(new String(actual, StandardCharsets.UTF_8)).equals(esperado)
                    && Firmador.verificar(actual).valida()) {
                return;
            }
        }
        Files.createDirectories(archivo.getParent());
        Credencial c = credencial();
        Files.write(archivo, Firmador.con(c.llave(), c.certificado())
                .firmar(esperado.getBytes(StandardCharsets.UTF_8)));
    }

    /** Reemplaza la firma de relleno por una firma real. */
    public static String firmar(String xml) {
        return new String(firmar(xml.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
    }

    /** Igual que {@link #firmar(String)}, para bytes UTF-8. */
    public static byte[] firmar(byte[] xml) {
        String sin = sinRelleno(new String(xml, StandardCharsets.UTF_8));
        return firmador().firmar(sin.getBytes(StandardCharsets.UTF_8));
    }
}
