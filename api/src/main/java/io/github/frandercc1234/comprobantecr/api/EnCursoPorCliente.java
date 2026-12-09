package io.github.frandercc1234.comprobantecr.api;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Cuántas solicitudes HTTP tiene abiertas cada cliente. Un cliente con conexiones lentas (que manda el cuerpo de a
 * poco) no puede ocupar más de {@code maximo} hilos de Tomcat a la vez, así que no deja sin servicio a los demás ni a
 * {@code /actuator/health}. Limita solicitudes abiertas, no lugares del pool de validación: tras un 503 por tiempo la
 * solicitud se cierra, pero core sigue calculando en el pool hasta terminar. Ese trabajo lo acota el costo por tamaño
 * del límite de uso ({@link FiltroLimiteUso}).
 *
 * <p>Una entrada existe solo mientras el cliente tiene solicitudes abiertas: el mapa nunca tiene más entradas que
 * conexiones abiertas (como mucho {@code server.tomcat.max-connections}).
 */
final class EnCursoPorCliente {

    private final int maximo;
    private final ConcurrentHashMap<String, Integer> abiertas = new ConcurrentHashMap<>();

    EnCursoPorCliente(int maximo) {
        this.maximo = maximo;
    }

    /** Registra una solicitud más del cliente; {@code false} si ya tiene el máximo (y no registra nada). */
    boolean entrar(String cliente) {
        boolean[] admitida = {false};
        abiertas.compute(cliente, (c, n) -> {
            int actuales = n == null ? 0 : n;
            if (actuales >= maximo) {
                return n;
            }
            admitida[0] = true;
            return actuales + 1;
        });
        return admitida[0];
    }

    void salir(String cliente) {
        abiertas.computeIfPresent(cliente, (c, n) -> n <= 1 ? null : n - 1);
    }

    int clientes() {
        return abiertas.size();
    }
}
