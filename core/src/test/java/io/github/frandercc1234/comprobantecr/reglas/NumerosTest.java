package io.github.frandercc1234.comprobantecr.reglas;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class NumerosTest {

    @ParameterizedTest
    @CsvSource({"0, 0", "1.00000, 1", "-3, -3", "+2.5, 2.5", ".5, 0.5", "7., 7", "' 12 ', 12", "-0, 0",
        "0000000000000000000000000000000000000000000000000001.5000000000000000000000000000000000000000000, 1.5"})
    void leeLosDecimalesDelXsd(String texto, String esperado) {
        assertThat(Numeros.decimal(texto)).hasValueSatisfying(v -> assertThat(v).isEqualByComparingTo(esperado));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", ".", "+", "1e5", "1,5", "abc", "1.2.3", "--1", "\u0661"})
    void loQueNoEsUnDecimalDaVacio(String texto) {
        assertThat(Numeros.decimal(texto)).isEmpty();
    }

    @Test
    void elTopeDeDigitosSignificativosEs40() {
        assertThat(Numeros.decimal("1".repeat(40))).contains(new BigDecimal("1".repeat(40)));
        assertThat(Numeros.decimal("1".repeat(41))).isEmpty();
    }

    @Test
    void unTextoEnormeNoSeConvierte() {
        String enorme = "9".repeat(5_000_000);

        assertThat(org.junit.jupiter.api.Assertions.assertTimeoutPreemptively(Duration.ofSeconds(2),
                () -> Numeros.decimal(enorme))).isEmpty();
    }
}
