package io.github.frandercc1234.comprobantecr;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;

class MapaLineasTest {

    @Test
    void devuelveLineaYColumnaDeUnElementoAnidado() {
        String xml = "<?xml version=\"1.0\"?>\n"
                + "<FacturaElectronica xmlns=\"urn:ejemplo\">\n"
                + "  <Emisor>\n"
                + "    <Identificacion>\n"
                + "      <Numero>3101000000</Numero>\n"
                + "    </Identificacion>\n"
                + "  </Emisor>\n"
                + "</FacturaElectronica>\n";

        Lectura lectura = LectorSeguro.leer(xml.getBytes(StandardCharsets.UTF_8));

        assertThat(lectura.exitosa()).isTrue();
        Element numero = (Element) lectura.documento()
                .getElementsByTagNameNS("urn:ejemplo", "Numero").item(0);
        assertThat(numero.getTextContent()).isEqualTo("3101000000");
        assertThat(lectura.mapa().linea(numero)).isEqualTo(5);
        assertThat(lectura.mapa().columna(numero)).isPositive();
        assertThat(lectura.mapa().ubicacion(numero)).isEqualTo(
                new Ubicacion("/FacturaElectronica/Emisor/Identificacion/Numero",
                        5, lectura.mapa().columna(numero)));
    }

    @Test
    void elementoNoRegistrado_devuelveMenosUno() throws Exception {
        Lectura lectura = LectorSeguro.leer("<a/>".getBytes(StandardCharsets.UTF_8));
        Element ajeno = lectura.documento().createElement("x");

        assertThat(lectura.mapa().linea(ajeno)).isEqualTo(-1);
    }

    @Test
    void laColumnaEsLaPosicionSiguienteAlCierreDeLaEtiquetaDeApertura() {
        Lectura lectura = LectorSeguro.leer("<a>\n  <bb x=\"1\">t</bb>\n</a>".getBytes(StandardCharsets.UTF_8));
        Element bb = (Element) lectura.documento().getElementsByTagName("bb").item(0);

        assertThat(lectura.mapa().linea(bb)).isEqualTo(2);
        assertThat(lectura.mapa().columna(bb)).isEqualTo(13);
    }
}
