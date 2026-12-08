package io.github.frandercc1234.comprobantecr.firma;

/**
 * No se pudo firmar: el .p12 no abre, la llave no es aceptable o el XML no se puede firmar (mal formado,
 * con DOCTYPE, de un tipo no soportado o ya firmado). El mensaje está en español y nunca incluye la
 * contraseña ni la llave.
 */
public class FirmaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public FirmaException(String mensaje) {
        super(mensaje);
    }

    public FirmaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
