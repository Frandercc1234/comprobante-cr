package io.github.frandercc1234.comprobantecr.api;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import java.time.Duration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * Un bucket de Bucket4j por cliente, en memoria, con la memoria acotada.
 *
 * <p>Cada bucket admite {@code limite} solicitudes y se rellena entero al cumplirse cada ventana (por defecto un
 * minuto), así que un cliente que no pidió nada durante una ventana completa ya tiene su bucket lleno: borrarlo no
 * cambia nada. Por eso:
 * <ul>
 *   <li>en cada consulta se borran los clientes inactivos por más de una ventana (el mapa está en orden de acceso,
 *       así que basta con mirar los más viejos);</li>
 *   <li>y si aun así hay más de {@code maxClientes}, se borra el menos reciente. Un atacante que rota direcciones
 *       solo puede hacer que se olviden clientes; nunca que crezca la memoria. Cada entrada ocupa unos cientos de
 *       bytes: 10.000 clientes son unos pocos MB.</li>
 * </ul>
 * Las operaciones son cortas y van bajo un único candado.
 */
final class LimitadorPorIp {

    private final int limite;
    private final Duration ventana;
    private final long ventanaNanos;
    private final int maxClientes;
    private final LongSupplier relojNanos;
    private final LinkedHashMap<String, Entrada> clientes = new LinkedHashMap<>(256, 0.75f, true);

    private static final class Entrada {
        final Bucket bucket;
        long ultimoAcceso;

        Entrada(Bucket bucket, long ahora) {
            this.bucket = bucket;
            this.ultimoAcceso = ahora;
        }
    }

    LimitadorPorIp(int limite, Duration ventana, int maxClientes) {
        this(limite, ventana, maxClientes, System::nanoTime);
    }

    LimitadorPorIp(int limite, Duration ventana, int maxClientes, LongSupplier relojNanos) {
        this.limite = limite;
        this.ventana = ventana;
        this.ventanaNanos = ventana.toNanos();
        this.maxClientes = maxClientes;
        this.relojNanos = relojNanos;
    }

    /** Consume un permiso del cliente. Si no hay, la prueba dice cuántos nanosegundos faltan para el siguiente. */
    synchronized ConsumptionProbe consumir(String cliente) {
        return consumir(cliente, 1);
    }

    /** Consume {@code fichas} permisos (entre 1 y el límite) del cliente, o ninguno si no alcanzan. */
    synchronized ConsumptionProbe consumir(String cliente, long fichas) {
        long ahora = relojNanos.getAsLong();
        purgarInactivos(ahora);
        Entrada entrada = clientes.get(cliente);
        if (entrada == null) {
            entrada = new Entrada(nuevoBucket(), ahora);
            clientes.put(cliente, entrada);
            while (clientes.size() > maxClientes) {
                Iterator<Map.Entry<String, Entrada>> it = clientes.entrySet().iterator();
                it.next();
                it.remove();
            }
        }
        entrada.ultimoAcceso = ahora;
        return entrada.bucket.tryConsumeAndReturnRemaining(Math.max(1, Math.min(fichas, limite)));
    }

    synchronized int clientesEnMemoria() {
        return clientes.size();
    }

    private void purgarInactivos(long ahora) {
        Iterator<Map.Entry<String, Entrada>> it = clientes.entrySet().iterator();
        while (it.hasNext()) {
            Entrada mas = it.next().getValue();
            if (ahora - mas.ultimoAcceso <= ventanaNanos) {
                break; // orden de acceso: los siguientes son más recientes
            }
            it.remove();
        }
    }

    private Bucket nuevoBucket() {
        Bandwidth banda = Bandwidth.builder().capacity(limite).refillIntervally(limite, ventana).build();
        return Bucket.builder().addLimit(banda).build();
    }
}
