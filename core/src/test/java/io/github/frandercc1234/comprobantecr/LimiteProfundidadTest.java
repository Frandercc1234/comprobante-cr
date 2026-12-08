package io.github.frandercc1234.comprobantecr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Un XML con miles de niveles no debe agotar la pila ni volver cuadrática la lectura. */
class LimiteProfundidadTest {

    private static final int MAX = 64; // ConstructorDom.MAX_PROFUNDIDAD
    private static final String NS = TipoComprobante.TIQUETE.namespace();

    /** Tiquete con una Clave y {@code niveles} elementos {@code <a>} anidados dentro de la raíz. */
    private static String tiqueteConAnidamiento(int niveles) {
        String clave = "506" + "0".repeat(38) + "1" + "0".repeat(8); // no dispara reglas de clave
        return "<?xml version=\"1.0\"?>\n<TiqueteElectronico xmlns=\"" + NS + "\">\n<Clave>" + clave
                + "</Clave>\n"+ "<a>".repeat(niveles) + "</a>".repeat(niveles) + "\n</TiqueteElectronico>";
    }

    private static Resultado validar(Validador v, String xml) {
        return v.validar(xml.getBytes(StandardCharsets.UTF_8));
    }

    @ParameterizedTest
    @ValueSource(ints = {10_000, 100_000})
    void anidamientoExtremo_esMalFormadoSinExcepcionYRapido(int niveles) {
        // porDefecto(): la lectura falla antes del paso XSD, así que no se necesita red ni caché.
        Resultado r = assertTimeoutPreemptively(Duration.ofSeconds(1),
                () -> validar(Validador.porDefecto(), tiqueteConAnidamiento(niveles)));

        assertThat(r.hallazgos()).hasSize(1);
        Hallazgo h = r.hallazgos().get(0);
        assertThat(h.reglaId()).isEqualTo("XML-MAL-FORMADO");
        assertThat(h.mensaje()).contains("más de " + MAX + " niveles");
        assertThat(h.ubicacion().linea()).isEqualTo(4);
        assertThat(h.ubicacion().columna()).isPositive();
        assertThat(r.valido()).isFalse();
    }

    @Test
    void anidamientoExactamenteEnElLimite_pasaLaLectura() {
        // La raíz es el nivel 1: la raíz más (MAX - 1) niveles de <a> llega justo a MAX. El XML no trae firma:
        // se valida con la opción "sin firma" para mirar solo la lectura.
        Resultado r = validar(Validador.sinXsd().conOpciones(OpcionesValidacion.porDefecto().conExigirFirma(false)),
                tiqueteConAnidamiento(MAX - 1));

        assertThat(r.hallazgos()).isEmpty();
        assertThat(r.tipo()).isEqualTo(TipoComprobante.TIQUETE);
    }

    @Test
    void unNivelMasQueElLimite_esMalFormado() {
        Resultado r = validar(Validador.sinXsd(), tiqueteConAnidamiento(MAX));

        assertThat(r.hallazgos()).hasSize(1);
        assertThat(r.hallazgos().get(0).reglaId()).isEqualTo("XML-MAL-FORMADO");
    }

    @Test
    void unComprobanteConFirmaYLineasTieneMuchaHolguraRespectoDelLimite() {
        // Un tiquete firmado de verdad con XAdES-EPES: la rama más profunda es la de la firma.
        String xml = FirmaDePrueba.firmar(GeneradorComprobantes.tiquete().generar());

        Resultado r = validar(Validador.sinXsd(), xml);

        assertThat(r.hallazgos()).isEmpty();
        assertThat(profundidad(xml)).isBetween(10, MAX / 4);
    }

    /** Profundidad máxima de elementos, contando etiquetas de apertura y cierre del texto. */
    private static int profundidad(String xml) {
        int actual = 0;
        int maxima = 0;
        var etiqueta = java.util.regex.Pattern.compile("<(/?)[A-Za-z][^>]*?(/?)>").matcher(xml);
        while (etiqueta.find()) {
            if (!etiqueta.group(1).isEmpty()) {
                actual--;
            } else if (etiqueta.group(2).isEmpty()) {
                maxima = Math.max(maxima, ++actual);
            } else {
                maxima = Math.max(maxima, actual + 1);
            }
        }
        return maxima;
    }
}
