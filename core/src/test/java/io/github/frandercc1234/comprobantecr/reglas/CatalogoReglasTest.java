package io.github.frandercc1234.comprobantecr.reglas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.frandercc1234.comprobantecr.Validador;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class CatalogoReglasTest {

    @Test
    void elConjuntoVigenteEs4_4_2026_04() {
        ConjuntoReglas c = CatalogoReglas.vigente();

        assertThat(c.id()).isEqualTo("4.4-2026-04").isEqualTo(Validador.CONJUNTO_VIGENTE);
        assertThat(c.vigente()).isTrue();
        assertThat(CatalogoReglas.porId("4.4-2026-04")).containsSame(c);
        assertThat(CatalogoReglas.porId("no-existe")).isEmpty();
        assertThat(CatalogoReglas.conjuntos().stream().filter(ConjuntoReglas::vigente)).hasSize(1);
    }

    @Test
    void conjuntoRechazaIdsRepetidos_yCopiaLaLista() {
        var a = ReglaDePrueba.que("T-A", ReglaDePrueba.TODOS);

        assertThatThrownBy(() -> new ConjuntoReglas("x", YearMonth.of(2026, 4), false, List.of(a, a)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("T-A");
        var mutable = new java.util.ArrayList<Regla>(List.of(a));
        var c = new ConjuntoReglas("x", YearMonth.of(2026, 4), false, mutable);
        mutable.clear();
        assertThat(c.reglas()).hasSize(1);
        assertThatThrownBy(() -> c.reglas().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
}
