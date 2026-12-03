package io.github.frandercc1234.comprobantecr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Tamaño máximo del XML: se rechaza antes de parsear, con un hallazgo explícito. */
class LimiteTamanoTest {

    private static byte[] xmlDe(int bytes) {
        String base = "<TiqueteElectronico><Relleno>";
        String fin = "</Relleno></TiqueteElectronico>";
        return (base + "a".repeat(bytes - base.length() - fin.length()) + fin).getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void rechazaUnArchivoMasGrandeQueElMaximoSinParsearlo() {
        Resultado r = Validador.sinXsd().conTamanoMaximo(1_000).validar(xmlDe(1_001));

        assertThat(r.valido()).isFalse();
        assertThat(r.tipo()).isNull();
        assertThat(r.hallazgos()).hasSize(1);
        Hallazgo h = r.hallazgos().get(0);
        assertThat(h.reglaId()).isEqualTo("XML-TAMANO");
        assertThat(h.severidad()).isEqualTo(Severidad.ERROR);
        assertThat(h.mensaje()).contains("1001").contains("1000");
    }

    @Test
    void aceptaUnArchivoDeExactamenteElMaximo() {
        Resultado r = Validador.sinXsd().conTamanoMaximo(1_000).validar(xmlDe(1_000));

        assertThat(r.hallazgos()).noneMatch(h -> h.reglaId().equals("XML-TAMANO"));
    }

    @Test
    void elMaximoPorDefectoEs10MiB() {
        Resultado r = Validador.sinXsd().validar(xmlDe(10 * 1024 * 1024 + 1));

        assertThat(r.hallazgos()).extracting(Hallazgo::reglaId).containsExactly("XML-TAMANO");
        assertThat(r.hallazgos().get(0).mensaje()).contains("10485761").contains("10485760");
    }

    @Test
    void rechazaUnMaximoNoPositivo() {
        assertThatThrownBy(() -> Validador.sinXsd().conTamanoMaximo(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
