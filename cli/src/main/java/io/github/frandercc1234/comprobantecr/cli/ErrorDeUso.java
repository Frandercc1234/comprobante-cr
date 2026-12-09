package io.github.frandercc1234.comprobantecr.cli;

/** Error de uso o de lectura: se muestra el mensaje, sin traza, y la CLI sale con 2. */
final class ErrorDeUso extends RuntimeException {

    private static final long serialVersionUID = 1L;

    ErrorDeUso(String mensaje) {
        super(mensaje);
    }
}
