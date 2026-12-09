package io.github.frandercc1234.comprobantecr.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class LimitadorPorIpTest {

    @Test
    void permiteElLimiteYLuegoNiega() {
        LimitadorPorIp l = new LimitadorPorIp(2, Duration.ofMinutes(1), 100);

        assertThat(l.consumir("a").isConsumed()).isTrue();
        assertThat(l.consumir("a").isConsumed()).isTrue();
        assertThat(l.consumir("a").isConsumed()).isFalse();
        assertThat(l.consumir("a").getNanosToWaitForRefill()).isPositive().isLessThanOrEqualTo(Duration.ofMinutes(1).toNanos());
        assertThat(l.consumir("b").isConsumed()).isTrue();
    }

    @Test
    void rotarDireccionesNoHaceCrecerLaMemoriaMasAllaDelTope() {
        LimitadorPorIp l = new LimitadorPorIp(30, Duration.ofMinutes(1), 1_000);

        for (int i = 0; i < 50_000; i++) {
            l.consumir("10." + (i >> 16) + "." + ((i >> 8) & 255) + "." + (i & 255));
        }

        assertThat(l.clientesEnMemoria()).isEqualTo(1_000);
    }

    @Test
    void losClientesInactivosPorMasDeUnaVentanaSeBorran() {
        AtomicLong reloj = new AtomicLong();
        LimitadorPorIp l = new LimitadorPorIp(5, Duration.ofSeconds(60), 100, reloj::get);
        l.consumir("a");
        l.consumir("b");
        reloj.addAndGet(Duration.ofSeconds(30).toNanos());
        l.consumir("b");

        reloj.addAndGet(Duration.ofSeconds(31).toNanos()); // "a" lleva 61 s sin pedir; "b", 31 s
        l.consumir("c");

        assertThat(l.clientesEnMemoria()).isEqualTo(2);
    }
}
