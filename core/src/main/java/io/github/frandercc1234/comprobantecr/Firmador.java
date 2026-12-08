package io.github.frandercc1234.comprobantecr;

import io.github.frandercc1234.comprobantecr.firma.FirmaException;
import io.github.frandercc1234.comprobantecr.firma.FirmadorXades;
import io.github.frandercc1234.comprobantecr.firma.VerificacionFirma;
import io.github.frandercc1234.comprobantecr.firma.VerificadorFirma;
import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Collections;
import java.util.Objects;

/**
 * Fachada pública de firma XAdES-EPES y de su verificación.
 *
 * <p>La firma ocurre solo en la máquina de quien usa la librería o la CLI: la llave privada nunca sale de
 * ahí. La contraseña del .p12 se recibe como {@code char[]} y no se guarda: se usa para abrir el archivo y
 * extraer la llave. Quien la pasa puede borrarla ({@code Arrays.fill(clave, '\0')}) apenas vuelve la llamada.
 *
 * <p>La verificación revisa integridad criptográfica y estructura XAdES-EPES. <b>No</b> valida la cadena del
 * certificado contra la CA del BCCR, ni su vigencia ni su revocación. Esta firma se probó solo con las
 * pruebas del proyecto, no contra la plataforma de Hacienda.
 */
public final class Firmador {

    private final FirmadorXades firmador;

    private Firmador(FirmadorXades firmador) {
        this.firmador = firmador;
    }

    /**
     * Abre un .p12 (PKCS#12) con una sola llave privada RSA de 2048 o 4096 bits y su certificado.
     *
     * @throws FirmaException si el archivo no abre (clave incorrecta o archivo dañado), no tiene exactamente
     *                        una llave privada con certificado X.509, o la llave no es RSA de 2048 o 4096 bits
     */
    public static Firmador desdeP12(Path ruta, char[] clave) {
        Objects.requireNonNull(ruta, "ruta");
        Objects.requireNonNull(clave, "clave");
        KeyStore almacen;
        try (InputStream in = Files.newInputStream(ruta)) {
            almacen = KeyStore.getInstance("PKCS12");
            almacen.load(in, clave);
        } catch (IOException | GeneralSecurityException e) {
            // El mensaje nunca incluye la clave; tampoco se copia el de la excepción.
            throw new FirmaException("No se pudo abrir el archivo .p12: la clave no es correcta o el archivo está dañado.", e);
        }
        try {
            PrivateKey llave = null;
            X509Certificate certificado = null;
            int llaves = 0;
            for (String alias : Collections.list(almacen.aliases())) {
                if (!almacen.isKeyEntry(alias)) {
                    continue;
                }
                Certificate c = almacen.getCertificate(alias);
                if (almacen.getKey(alias, clave) instanceof PrivateKey k && c instanceof X509Certificate x) {
                    llaves++;
                    llave = k;
                    certificado = x;
                }
            }
            if (llaves != 1) {
                throw new FirmaException("El archivo .p12 debe tener exactamente una llave privada con su certificado; tiene "
                        + llaves + ".");
            }
            return con(llave, certificado);
        } catch (GeneralSecurityException e) {
            throw new FirmaException("No se pudo leer la llave del archivo .p12: la clave no es correcta o el archivo está dañado.", e);
        }
    }

    /**
     * Firmador con una llave y un certificado ya cargados (por ejemplo desde otro almacén).
     *
     * @throws FirmaException si la llave o el certificado no son RSA de 2048 o 4096 bits (Anexo 2, p. 85)
     */
    public static Firmador con(PrivateKey llave, X509Certificate certificado) {
        Objects.requireNonNull(llave, "llave");
        Objects.requireNonNull(certificado, "certificado");
        if (!(llave instanceof RSAPrivateKey privada) || !(certificado.getPublicKey() instanceof RSAPublicKey publica)) {
            throw new FirmaException("La llave debe ser RSA: el Anexo 2 de Hacienda solo acepta RSA de 2048 o 4096 bits.");
        }
        int bits = publica.getModulus().bitLength();
        if ((bits != 2048 && bits != 4096) || privada.getModulus().bitLength() != bits) {
            throw new FirmaException("La llave RSA tiene " + bits
                    + " bits; el Anexo 2 de Hacienda solo acepta 2048 o 4096 bits.");
        }
        return new Firmador(FirmadorXades.porDefecto(llave, certificado));
    }

    /**
     * Firma el comprobante con XAdES-EPES enveloped y devuelve los bytes firmados. El documento original se
     * conserva tal cual (codificación, comentarios, saltos de línea); solo se agrega el {@code ds:Signature}
     * antes de la etiqueta de cierre de la raíz.
     *
     * @throws FirmaException si el XML está mal formado, trae DOCTYPE, no es un comprobante 01-04 en 4.4 o ya
     *                        tiene una firma
     */
    public byte[] firmar(byte[] xml) {
        return firmador.firmar(Objects.requireNonNull(xml, "xml"));
    }

    /**
     * Verifica las firmas de un XML. El XML se lee con el lector seguro (sin DOCTYPE ni entidades externas,
     * máximo 10 MiB) y nunca se accede a la red. Si no se puede leer, el resultado trae los hallazgos de
     * lectura y ninguna firma.
     *
     * <p>Que verifique no identifica a quien firmó: no se valida la cadena del certificado (vea
     * {@link VerificacionFirma#certificado()}). Apache Santuario puede registrar URIs, digests y, en DEBUG, el
     * comprobante completo bajo el logger {@code org.apache.xml.security}; esta librería no cambia la
     * configuración de registro.
     */
    public static VerificacionFirma verificar(byte[] xml) {
        Lectura lectura = LectorSeguro.leer(xml);
        if (!lectura.exitosa()) {
            return new VerificacionFirma(0, null, lectura.hallazgos());
        }
        return VerificadorFirma.verificar(lectura.documento(), lectura.mapa());
    }
}
