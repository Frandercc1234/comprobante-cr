package io.github.frandercc1234.comprobantecr.api;

import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.xsd.EsquemaNoDisponibleException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ejecuta las validaciones con un tiempo máximo y con trabajo acotado.
 *
 * <p>core no es interrumpible: una validación ya empezada sigue hasta terminar aunque se cancele (su costo está
 * acotado por el tamaño máximo del XML). Por eso el tiempo máximo no basta con un {@code Future.get} con espera:
 * si cada solicitud lenta dejara un hilo calculando, N solicitudes apilarían N cálculos. Aquí:
 * <ul>
 *   <li>hay un número fijo de hilos de validación y una cola corta; si los dos están llenos, la solicitud recibe
 *       503 al instante, sin encolar más trabajo;</li>
 *   <li>el tiempo máximo cuenta desde que la solicitud entra a la cola. Al vencer se cancela la tarea: si todavía
 *       no había empezado, nunca corre; si ya corría, termina en su hilo y su resultado se descarta. El hilo de
 *       Tomcat queda libre y responde 503 enseguida.</li>
 * </ul>
 * Así el CPU y la memoria que puede ocupar la validación son, como mucho, {@code hilos + cola} validaciones a la
 * vez, por más solicitudes lentas que lleguen.
 */
final class ServicioValidacion implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(ServicioValidacion.class);
    private static final String REINTENTO_SEGUNDOS = "5";

    private final MotorValidacion motor;
    private final Duration tiempoMaximo;
    private final ThreadPoolExecutor hilos;

    ServicioValidacion(MotorValidacion motor, Duration tiempoMaximo, int cantidadHilos, int cola) {
        this.motor = motor;
        this.tiempoMaximo = tiempoMaximo;
        BlockingQueue<Runnable> espera = cola == 0 ? new SynchronousQueue<>() : new ArrayBlockingQueue<>(cola);
        AtomicInteger numero = new AtomicInteger();
        this.hilos = new ThreadPoolExecutor(cantidadHilos, cantidadHilos, 0, TimeUnit.MILLISECONDS, espera, r -> {
            Thread t = new Thread(r, "validacion-" + numero.incrementAndGet());
            t.setDaemon(true);
            return t;
        }, new ThreadPoolExecutor.AbortPolicy());
    }

    Resultado validar(String conjunto, byte[] xml) {
        Future<Resultado> tarea;
        try {
            tarea = hilos.submit(() -> motor.validar(conjunto, xml));
        } catch (RejectedExecutionException e) {
            throw new ApiException(503, Problemas.titulo(503),
                    "El servidor está atendiendo demasiadas validaciones. Intente de nuevo en unos segundos.",
                    Map.of("Retry-After", REINTENTO_SEGUNDOS));
        }
        try {
            return tarea.get(tiempoMaximo.toNanos(), TimeUnit.NANOSECONDS);
        } catch (TimeoutException e) {
            tarea.cancel(true);
            throw new ApiException(503, Problemas.titulo(503),
                    "La validación superó el tiempo máximo de " + segundos(tiempoMaximo) + ". Intente de nuevo.",
                    Map.of("Retry-After", REINTENTO_SEGUNDOS));
        } catch (InterruptedException e) {
            tarea.cancel(true);
            Thread.currentThread().interrupt();
            throw new ApiException(503, Problemas.titulo(503), Problemas.detalle(503));
        } catch (ExecutionException e) {
            throw traducir(e.getCause());
        }
    }

    private static ApiException traducir(Throwable causa) {
        if (causa instanceof ApiException api) {
            return api;
        }
        if (causa instanceof EsquemaNoDisponibleException esquema) {
            // Solo el nombre del archivo: el origen (URL o ruta interna) y los hashes no salen ni al registro.
            LOG.warn("Esquema XSD oficial no disponible: {}", esquema.archivo());
            return new ApiException(503, Problemas.titulo(503),
                    "Los esquemas oficiales de Hacienda no están disponibles en el servidor. Intente más tarde.",
                    Map.of("Retry-After", "60"));
        }
        // Solo la clase: el mensaje de una excepción podría citar contenido del XML.
        LOG.error("Error inesperado al validar: {}", causa == null ? "desconocido" : causa.getClass().getName());
        return new ApiException(500, Problemas.titulo(500), Problemas.detalle(500));
    }

    private static String segundos(Duration d) {
        long ms = d.toMillis();
        return ms % 1000 == 0 ? (ms / 1000) + " segundos" : ms + " ms";
    }

    /** Tareas en curso o en cola (para pruebas). */
    int ocupadas() {
        return hilos.getActiveCount() + hilos.getQueue().size();
    }

    @Override
    public void close() {
        hilos.shutdownNow();
    }
}
