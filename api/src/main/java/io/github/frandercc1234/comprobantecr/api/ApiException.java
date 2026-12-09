package io.github.frandercc1234.comprobantecr.api;

import java.util.Map;

/**
 * Error que termina la solicitud con un {@code application/problem+json}. El título y el detalle son textos
 * fijos de la API: nunca llevan contenido del XML recibido. Sin traza de pila (no se registra ni se necesita).
 */
final class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int estado;
    private final String titulo;
    private final String detalle;
    private final transient Map<String, String> cabeceras;

    ApiException(int estado, String titulo, String detalle) {
        this(estado, titulo, detalle, Map.of());
    }

    ApiException(int estado, String titulo, String detalle, Map<String, String> cabeceras) {
        super(titulo, null, false, false);
        this.estado = estado;
        this.titulo = titulo;
        this.detalle = detalle;
        this.cabeceras = Map.copyOf(cabeceras);
    }

    int estado() { return estado; }

    String titulo() { return titulo; }

    String detalle() { return detalle; }

    Map<String, String> cabeceras() { return cabeceras; }
}
