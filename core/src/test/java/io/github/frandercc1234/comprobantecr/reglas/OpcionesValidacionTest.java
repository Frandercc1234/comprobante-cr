package io.github.frandercc1234.comprobantecr.reglas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OpcionesValidacionTest {

    @Test
    void porDefecto_esTolerancia0_01yFirmaExigida() {
        OpcionesValidacion o = OpcionesValidacion.porDefecto();

        assertThat(o.tolerancia()).isEqualByComparingTo("0.01");
        assertThat(o.exigirFirma()).isTrue();
    }

    @Test
    void toleranciaNegativaONula_seRechaza() {
        assertThatThrownBy(() -> new OpcionesValidacion(new BigDecimal("-0.01"), true))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new OpcionesValidacion(null, true)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void toleranciaCeroEsValida_yLasCopiasNoCambianElOriginal() {
        OpcionesValidacion base = OpcionesValidacion.porDefecto();

        OpcionesValidacion otra = base.conTolerancia(BigDecimal.ZERO).conExigirFirma(false);

        assertThat(otra.tolerancia()).isEqualByComparingTo("0");
        assertThat(otra.exigirFirma()).isFalse();
        assertThat(base).isEqualTo(OpcionesValidacion.porDefecto());
    }
}
