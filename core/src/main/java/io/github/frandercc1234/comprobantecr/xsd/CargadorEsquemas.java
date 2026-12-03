package io.github.frandercc1234.comprobantecr.xsd;

import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.xsd.ConjuntoXsd.ArchivoXsd;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import org.w3c.dom.ls.LSInput;
import org.xml.sax.SAXException;

/**
 * Entrega el {@link Schema} compilado de cada tipo de comprobante del conjunto de reglas vigente.
 *
 * <p>Los XSD oficiales no viven en el repositorio (ADR 0002). Cada archivo se busca así:
 * <ol>
 *   <li>en el directorio manual, si se indicó (propiedad de sistema {@value #PROPIEDAD_DIRECTORIO} o
 *       constructor); en ese caso nunca se descarga nada;</li>
 *   <li>si no, en {@code ~/.comprobante-cr/xsd/<sha256>/<nombre>} (el hash esperado va en el nombre del
 *       directorio, así un XSD nuevo con el mismo nombre no choca con uno viejo);</li>
 *   <li>y si falta ahí, se descarga de la URL oficial y se guarda en esa caché.</li>
 * </ol>
 * El SHA-256 de cada archivo se verifica siempre al usarlo (descarga, caché o directorio manual). Un
 * archivo con hash distinto produce {@link EsquemaNoDisponibleException}: no se sobrescribe ni se ignora.
 *
 * <p>Cada esquema se compila una sola vez por instancia; la clase es segura entre hilos. El resto de
 * las clases del paquete {@code xsd} son internas y pueden cambiar sin aviso.
 */
public final class CargadorEsquemas {

    /** Propiedad de sistema con el directorio manual de XSD (la CLI la expone como {@code --xsd-dir}). */
    public static final String PROPIEDAD_DIRECTORIO = "comprobantecr.xsd.dir";

    private static final String NAMESPACE_XMLDSIG = "http://www.w3.org/2000/09/xmldsig#";
    private static final String TIPO_XSD = "http://www.w3.org/2001/XMLSchema";
    // El XSD de firma del W3C declara este DTD externo, que solo define entidades de su propio DTD.
    private static final String PUBLIC_ID_DTD_XMLSCHEMA = "-//W3C//DTD XMLSchema 200102//EN";

    private static CargadorEsquemas porDefecto;
    private static String directorioDelPorDefecto;

    private final ConjuntoXsd conjunto;
    private final Path directorioManual;
    private final Path directorioCache;
    private final Descargador descargador;
    private final Map<TipoComprobante, Schema> esquemas = new ConcurrentHashMap<>();
    private final AtomicInteger compilaciones = new AtomicInteger();

    /** Usa el directorio de la propiedad {@value #PROPIEDAD_DIRECTORIO} si existe; si no, la caché del usuario. */
    public CargadorEsquemas() {
        this(directorioDePropiedad());
    }

    /** Usa solo los archivos de {@code directorioManual} (sin descargar). Con {@code null}, usa la caché del usuario. */
    public CargadorEsquemas(Path directorioManual) {
        this(ConjuntoXsd.cargar(ConjuntoXsd.ID_VIGENTE), directorioManual, cacheDelUsuario(), new Descargador());
    }

    CargadorEsquemas(ConjuntoXsd conjunto, Path directorioManual, Path directorioCache, Descargador descargador) {
        this.conjunto = conjunto;
        this.directorioManual = directorioManual;
        this.directorioCache = directorioCache;
        this.descargador = descargador;
    }

    /**
     * Instancia compartida que respeta la propiedad {@value #PROPIEDAD_DIRECTORIO}. Si la propiedad
     * cambia entre llamadas, se crea otra instancia.
     */
    public static synchronized CargadorEsquemas porDefecto() {
        Path manual = directorioDePropiedad();
        String clave = manual == null ? "" : manual.toString();
        if (porDefecto == null || !clave.equals(directorioDelPorDefecto)) {
            porDefecto = new CargadorEsquemas(manual);
            directorioDelPorDefecto = clave;
        }
        return porDefecto;
    }

    /** Id del conjunto de reglas al que pertenecen los esquemas, por ejemplo {@code 4.4-2026-04}. */
    public String conjunto() {
        return conjunto.id();
    }

    /**
     * Esquema compilado del tipo dado.
     *
     * @throws EsquemaNoDisponibleException si el archivo no se pudo obtener o su hash no coincide
     */
    public Schema esquema(TipoComprobante tipo) {
        Schema listo = esquemas.get(tipo);
        if (listo != null) {
            return listo;
        }
        synchronized (this) {
            listo = esquemas.get(tipo);
            if (listo == null) {
                listo = compilar(tipo);
                esquemas.put(tipo, listo);
            }
            return listo;
        }
    }

    /** Cantidad de compilaciones hechas por esta instancia (para pruebas). */
    int compilaciones() {
        return compilaciones.get();
    }

    private Schema compilar(TipoComprobante tipo) {
        ArchivoXsd archivo = conjunto.porTipo().get(tipo);
        byte[] xsd = obtener(archivo);
        byte[] xmldsig = obtener(conjunto.xmldsig());
        try {
            SchemaFactory fabrica = SchemaFactory.newDefaultInstance();
            fabrica.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            fabrica.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            fabrica.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            fabrica.setResourceResolver((tipoRecurso, namespace, publicId, systemId, baseUri) ->
                    resolver(tipoRecurso, namespace, publicId, systemId, xmldsig));
            Schema schema = fabrica.newSchema(new StreamSource(new ByteArrayInputStream(xsd), archivo.nombre()));
            compilaciones.incrementAndGet();
            return schema;
        } catch (SAXException e) {
            throw new IllegalStateException("No se pudo compilar el esquema " + archivo.nombre()
                    + " (su hash coincide con el del conjunto " + conjunto.id() + "): " + e.getMessage(), e);
        }
    }

    /**
     * Único recurso externo permitido: el import de xmldsig, que se responde con el archivo del W3C ya
     * verificado. Su DOCTYPE pide un DTD externo; se responde con un DTD vacío (sin red ni archivos), así
     * {@code ACCESS_EXTERNAL_DTD} y {@code ACCESS_EXTERNAL_SCHEMA} siguen en vacío. Cualquier otro recurso
     * es un error.
     */
    static LSInput resolver(String tipoRecurso, String namespace, String publicId, String systemId,
                                    byte[] xmldsig) {
        if (publicId != null && publicId.equals(PUBLIC_ID_DTD_XMLSCHEMA)) {
            return new EntradaLs(publicId, systemId, null, "");
        }
        if (TIPO_XSD.equals(tipoRecurso) && NAMESPACE_XMLDSIG.equals(namespace)) {
            return new EntradaLs(null, "urn:comprobante-cr:xmldsig-core-schema.xsd", xmldsig, null);
        }
        throw new IllegalStateException("El esquema pide un recurso no permitido (tipo=" + tipoRecurso
                + ", namespace=" + namespace + ", systemId=" + systemId + "). No se accede a la red ni a archivos.");
    }

    /** Bytes del archivo, ya verificados contra su SHA-256. */
    byte[] obtener(ArchivoXsd archivo) {
        if (directorioManual != null) {
            return leerVerificado(directorioManual.resolve(archivo.nombre()), archivo);
        }
        Path enCache = directorioCache.resolve(archivo.sha256()).resolve(archivo.nombre());
        if (Files.exists(enCache)) {
            return leerVerificado(enCache, archivo);
        }
        byte[] bytes = descargador.descargar(archivo);
        verificar(bytes, archivo, archivo.url());
        guardarEnCache(enCache, bytes, archivo);
        return bytes;
    }

    private static byte[] leerVerificado(Path ruta, ArchivoXsd archivo) {
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(ruta);
        } catch (NoSuchFileException e) {
            throw new EsquemaNoDisponibleException(archivo.nombre(), ruta.toString(), null, archivo.sha256(), null,
                    "el archivo no existe", e);
        } catch (IOException e) {
            throw new EsquemaNoDisponibleException(archivo.nombre(), ruta.toString(), null, archivo.sha256(), null,
                    "no se pudo leer el archivo", e);
        }
        verificar(bytes, archivo, ruta.toString());
        return bytes;
    }

    private static void verificar(byte[] bytes, ArchivoXsd archivo, String origen) {
        String obtenido = sha256(bytes);
        if (!obtenido.equals(archivo.sha256())) {
            throw new EsquemaNoDisponibleException(archivo.nombre(), origen, null, archivo.sha256(), obtenido,
                    "el contenido no coincide con el esquema oficial del conjunto de reglas", null);
        }
    }

    /**
     * Escribe a un temporal y mueve: la caché nunca contiene un archivo a medias ni con hash incorrecto.
     * Si no se puede escribir (sin permisos, ruta ocupada), no es un error: los bytes ya verificados se
     * usan desde memoria y la próxima instancia volverá a descargar.
     */
    private void guardarEnCache(Path destino, byte[] bytes, ArchivoXsd archivo) {
        Path temporal = null;
        try {
            Path directorio = destino.getParent();
            Files.createDirectories(directorio);
            temporal = Files.createTempFile(directorio, archivo.nombre() + ".", ".tmp");
            Files.write(temporal, bytes);
            try {
                Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException e) {
            // Sin caché escribible se sigue con los bytes verificados en memoria.
        } finally {
            if (temporal != null) {
                try {
                    Files.deleteIfExists(temporal);
                } catch (IOException ignorada) {
                    // un temporal huérfano no afecta a la caché: nunca se lee
                }
            }
        }
    }

    static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("El JDK no trae SHA-256", e);
        }
    }

    private static Path directorioDePropiedad() {
        String valor = System.getProperty(PROPIEDAD_DIRECTORIO);
        return valor == null || valor.isBlank() ? null : Path.of(valor);
    }

    private static Path cacheDelUsuario() {
        return Path.of(Objects.requireNonNull(System.getProperty("user.home")), ".comprobante-cr", "xsd");
    }

    /** {@link LSInput} mínimo: contenido en bytes o en texto, sin base URI. */
    private record EntradaLs(String publicId, String systemId, byte[] bytes, String texto) implements LSInput {
        @Override public Reader getCharacterStream() { return texto == null ? null : new StringReader(texto); }
        @Override public void setCharacterStream(Reader r) { throw new UnsupportedOperationException(); }
        @Override public InputStream getByteStream() { return bytes == null ? null : new ByteArrayInputStream(bytes); }
        @Override public void setByteStream(InputStream in) { throw new UnsupportedOperationException(); }
        @Override public String getStringData() { return null; }
        @Override public void setStringData(String s) { throw new UnsupportedOperationException(); }
        @Override public String getSystemId() { return systemId; }
        @Override public void setSystemId(String s) { throw new UnsupportedOperationException(); }
        @Override public String getPublicId() { return publicId; }
        @Override public void setPublicId(String s) { throw new UnsupportedOperationException(); }
        @Override public String getBaseURI() { return null; }
        @Override public void setBaseURI(String s) { throw new UnsupportedOperationException(); }
        @Override public String getEncoding() { return null; }
        @Override public void setEncoding(String s) { throw new UnsupportedOperationException(); }
        @Override public boolean getCertifiedText() { return false; }
        @Override public void setCertifiedText(boolean b) { throw new UnsupportedOperationException(); }
    }
}
