package io.github.frandercc1234.comprobantecr.resultado;

import java.util.Optional;

public enum TipoComprobante {
    FACTURA("01", "FacturaElectronica", "facturaElectronica"),
    NOTA_DEBITO("02", "NotaDebitoElectronica", "notaDebitoElectronica"),
    NOTA_CREDITO("03", "NotaCreditoElectronica", "notaCreditoElectronica"),
    TIQUETE("04", "TiqueteElectronico", "tiqueteElectronico");

    private static final String BASE_NAMESPACE = "https://cdn.comprobanteselectronicos.go.cr/xml-schemas/v4.4/";

    private final String codigo;
    private final String elementoRaiz;
    private final String namespace;

    TipoComprobante(String codigo, String elementoRaiz, String sufijoNamespace) {
        this.codigo = codigo;
        this.elementoRaiz = elementoRaiz;
        this.namespace = BASE_NAMESPACE + sufijoNamespace;
    }

    public String codigo() { return codigo; }

    public String elementoRaiz() { return elementoRaiz; }

    public String namespace() { return namespace; }

    /** Busca el tipo por nombre local y namespace del elemento raíz. */
    public static Optional<TipoComprobante> desde(String nombreLocal, String namespace) {
        for (TipoComprobante t : values()) {
            if (t.elementoRaiz.equals(nombreLocal) && t.namespace.equals(namespace)) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }
}
