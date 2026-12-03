package io.github.frandercc1234.comprobantecr;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import java.nio.charset.StandardCharsets;
import javax.xml.XMLConstants;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.ProcessingInstruction;

/** Pruebas del DOM que arma el lector, a través de {@link LectorSeguro}. */
class ConstructorDomTest {

    private static Lectura leer(String xml) {
        Lectura lectura = LectorSeguro.leer(xml.getBytes(StandardCharsets.UTF_8));
        assertThat(lectura.exitosa()).isTrue();
        return lectura;
    }

    @Test
    void textoContiguoConEntidadYCdata_quedaEnUnSoloNodo() {
        Element n = leer("<N>A&amp;B<![CDATA[C]]>D</N>").documento().getDocumentElement();

        assertThat(n.getChildNodes().getLength()).isEqualTo(1);
        assertThat(n.getFirstChild().getNodeType()).isEqualTo(Node.TEXT_NODE);
        assertThat(n.getFirstChild().getNodeValue()).isEqualTo("A&BCD");
    }

    @Test
    void textoSeparadoPorUnElemento_quedaEnDosNodos() {
        Element n = leer("<N>a<b/>c</N>").documento().getDocumentElement();

        assertThat(n.getChildNodes().getLength()).isEqualTo(3);
    }

    @Test
    void atributosConYSinPrefijo_conservanSuNamespace() {
        Element r = leer("<r xmlns:p=\"urn:p\" sin=\"1\" p:con=\"2\"/>").documento().getDocumentElement();

        assertThat(r.getAttributeNS(null, "sin")).isEqualTo("1");
        assertThat(r.getAttributeNodeNS(null, "sin").getNamespaceURI()).isNull();
        assertThat(r.getAttributeNS("urn:p", "con")).isEqualTo("2");
        assertThat(r.getAttributeNodeNS("urn:p", "con").getPrefix()).isEqualTo("p");
    }

    @Test
    void declaracionesXmlns_quedanComoAtributos() {
        Element r = leer("<d:r xmlns:d=\"urn:d\" xmlns=\"urn:por-defecto\"><h/></d:r>")
                .documento().getDocumentElement();

        assertThat(r.getNamespaceURI()).isEqualTo("urn:d");
        assertThat(r.getPrefix()).isEqualTo("d");
        assertThat(r.getAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "d")).isEqualTo("urn:d");
        assertThat(r.getAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns")).isEqualTo("urn:por-defecto");
        assertThat(((Element) r.getFirstChild()).getNamespaceURI()).isEqualTo("urn:por-defecto");
    }

    @Test
    void instruccionesDeProceso_seConservan() {
        Lectura lectura = leer("<?xml-stylesheet href=\"a.xsl\"?>\n<r><?destino datos?></r>");

        ProcessingInstruction enRaiz = (ProcessingInstruction) lectura.documento().getFirstChild();
        assertThat(enRaiz.getTarget()).isEqualTo("xml-stylesheet");
        assertThat(enRaiz.getData()).isEqualTo("href=\"a.xsl\"");
        ProcessingInstruction interna =
                (ProcessingInstruction) lectura.documento().getDocumentElement().getFirstChild();
        assertThat(interna.getTarget()).isEqualTo("destino");
        assertThat(interna.getData()).isEqualTo("datos");
    }
}
