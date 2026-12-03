package io.github.frandercc1234.comprobantecr.xsd;

/**
 * No se pudo obtener un esquema XSD oficial confiable: la descarga falló, el archivo no existe o su
 * SHA-256 no coincide con el del conjunto de reglas. Nunca se valida con otro esquema.
 *
 * <p>Es un error del entorno, no del comprobante: quien llama decide cómo informarlo (por ejemplo,
 * la API responde 503). El mensaje no contiene datos de ningún comprobante.
 *
 * <p>Parte de la API pública: la CLI y la API la usan.
 */
public final class EsquemaNoDisponibleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String archivo;
    private final String origen;
    private final Integer codigoHttp;
    private final String hashEsperado;
    private final String hashObtenido;

    public EsquemaNoDisponibleException(String archivo, String origen, Integer codigoHttp,
                                        String hashEsperado, String hashObtenido, String detalle, Throwable causa) {
        super(mensaje(archivo, origen, codigoHttp, hashEsperado, hashObtenido, detalle), causa);
        this.archivo = archivo;
        this.origen = origen;
        this.codigoHttp = codigoHttp;
        this.hashEsperado = hashEsperado;
        this.hashObtenido = hashObtenido;
    }

    private static String mensaje(String archivo, String origen, Integer codigoHttp,
                                  String hashEsperado, String hashObtenido, String detalle) {
        StringBuilder sb = new StringBuilder("No se pudo obtener el esquema ").append(archivo)
                .append(" desde ").append(origen).append(": ").append(detalle).append('.');
        if (codigoHttp != null) {
            sb.append(" Código HTTP: ").append(codigoHttp).append('.');
        }
        if (hashEsperado != null) {
            sb.append(" SHA-256 esperado: ").append(hashEsperado).append('.');
        }
        if (hashObtenido != null) {
            sb.append(" SHA-256 obtenido: ").append(hashObtenido).append('.');
        }
        return sb.append(" No se valida con otro esquema.").toString();
    }

    /** Nombre del archivo XSD, por ejemplo {@code FacturaElectronica_V4.4.xsd}. */
    public String archivo() { return archivo; }

    /** URL o ruta de donde se intentó obtener el archivo. */
    public String origen() { return origen; }

    /** Último código HTTP recibido, o {@code null} si no hubo respuesta HTTP. */
    public Integer codigoHttp() { return codigoHttp; }

    /** SHA-256 que se esperaba, o {@code null} si el error no es de hash. */
    public String hashEsperado() { return hashEsperado; }

    /** SHA-256 que se calculó, o {@code null} si no se llegó a calcular. */
    public String hashObtenido() { return hashObtenido; }
}
