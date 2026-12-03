package io.github.frandercc1234.comprobantecr.xsd;

import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

/**
 * XSD de un conjunto de reglas, con URL y SHA-256 de cada uno, leídos de
 * {@code /xsd/conjunto-<id>.properties}. Las URLs salen solo de ese recurso, nunca de entrada del usuario.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 */
record ConjuntoXsd(String id, Map<TipoComprobante, ArchivoXsd> porTipo, ArchivoXsd xmldsig) {

    /** Conjunto de reglas vigente (debe coincidir con {@code Validador.CONJUNTO_VIGENTE}). */
    static final String ID_VIGENTE = "4.4-2026-04";

    private static final Pattern SHA256 = Pattern.compile("[0-9a-f]{64}");

    /** Un archivo XSD oficial: nombre, URL de descarga y SHA-256 esperado en hexadecimal minúscula. */
    record ArchivoXsd(String nombre, String url, String sha256) {}

    static ConjuntoXsd cargar(String id) {
        String recurso = "/xsd/conjunto-" + id + ".properties";
        Properties p = new Properties();
        try (InputStream in = ConjuntoXsd.class.getResourceAsStream(recurso)) {
            if (in == null) {
                throw new IllegalArgumentException("No existe el conjunto de reglas " + id);
            }
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<TipoComprobante, ArchivoXsd> porTipo = new EnumMap<>(TipoComprobante.class);
        for (TipoComprobante t : TipoComprobante.values()) {
            porTipo.put(t, archivo(p, t.name(), recurso));
        }
        return new ConjuntoXsd(id, Map.copyOf(porTipo), archivo(p, "XMLDSIG", recurso));
    }

    private static ArchivoXsd archivo(Properties p, String prefijo, String recurso) {
        String nombre = requerida(p, prefijo + ".nombre", recurso);
        String url = requerida(p, prefijo + ".url", recurso);
        String sha = requerida(p, prefijo + ".sha256", recurso);
        if (!url.startsWith("https://") || !SHA256.matcher(sha).matches()) {
            throw new IllegalStateException("Valor inválido para " + prefijo + " en " + recurso);
        }
        return new ArchivoXsd(nombre, url, sha);
    }

    private static String requerida(Properties p, String clave, String recurso) {
        String valor = p.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta la clave " + clave + " en " + recurso);
        }
        return valor.trim();
    }
}
