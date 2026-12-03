package io.github.frandercc1234.comprobantecr.reglas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ContextoValidacionTest {

    private static final String ARCHIVO = "factura.xml";

    @Test
    void textoDeNodoExistente_ysuUbicacionTienenLineaYColumna() {
        ContextoValidacion ctx = ReglaDePrueba.contexto(ARCHIVO, TipoComprobante.FACTURA);

        assertThat(ctx.texto("/fe:FacturaElectronica/fe:Clave")).contains("50610052600310100000000100001010000260502154451259");
        Ubicacion u = ctx.ubicacionDe("/fe:FacturaElectronica/fe:Clave");
        assertThat(u.xpath()).isEqualTo("/FacturaElectronica/Clave");
        assertThat(u.linea()).isEqualTo(3);
        assertThat(u.columna()).isPositive();
    }

    @Test
    void nodoAusente_devuelveVacioYLaUbicacionDeLaRaizSinLanzar() {
        ContextoValidacion ctx = ReglaDePrueba.contexto(ARCHIVO, TipoComprobante.FACTURA);

        assertThat(ctx.elemento("/fe:FacturaElectronica/fe:NoExiste")).isEmpty();
        assertThat(ctx.texto("/fe:FacturaElectronica/fe:NoExiste")).isEmpty();
        assertThat(ctx.elementos("//fe:NoExiste")).isEmpty();
        assertThat(ctx.ubicacionDe("//fe:NoExiste")).isEqualTo(ctx.ubicacion(ctx.raiz()));
        assertThat(ctx.ubicacionDe("//fe:NoExiste").xpath()).isEqualTo("/FacturaElectronica");
    }

    @Test
    void elementosDevuelveTodosEnOrdenDeDocumento() {
        ContextoValidacion ctx = ReglaDePrueba.contexto(ARCHIVO, TipoComprobante.FACTURA);

        var lineas = ctx.elementos("//fe:LineaDetalle/fe:NumeroLinea");

        assertThat(lineas).hasSize(3);
        assertThat(lineas).extracting(e -> e.getTextContent().trim()).containsExactly("1", "2", "3");
    }

    @Test
    void elNamespaceDependeDelTipo() {
        for (String[] caso : new String[][] {{"factura.xml", "FACTURA"}, {"nota-debito.xml", "NOTA_DEBITO"},
                {"nota-credito.xml", "NOTA_CREDITO"}, {"tiquete.xml", "TIQUETE"}}) {
            TipoComprobante tipo = TipoComprobante.valueOf(caso[1]);
            ContextoValidacion ctx = ReglaDePrueba.contexto(caso[0], tipo);

            assertThat(ctx.elemento("/fe:" + tipo.elementoRaiz() + "/fe:Clave")).as(caso[0]).isPresent();
            assertThat(ctx.raiz().getNamespaceURI()).isEqualTo(tipo.namespace());
        }
    }

    @Test
    void conTipoDeOtroNamespace_losNodosNoSeEncuentranPeroNoLanza() {
        ContextoValidacion ctx = ReglaDePrueba.contexto(ARCHIVO, TipoComprobante.TIQUETE);

        assertThat(ctx.elemento("//fe:Clave")).isEmpty();
    }

    @Test
    void prefijoDeFirmaEstaDisponible() {
        ContextoValidacion ctx = ReglaDePrueba.contexto(ARCHIVO, TipoComprobante.FACTURA);

        assertThat(ctx.elemento("/fe:FacturaElectronica/ds:Signature")).isPresent();
    }

    @Test
    void expresionInvalida_lanzaIllegalArgument() {
        ContextoValidacion ctx = ReglaDePrueba.contexto(ARCHIVO, TipoComprobante.FACTURA);

        assertThatThrownBy(() -> ctx.elemento("//[")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void exponeLasOpciones() {
        var opciones = new OpcionesValidacion(new BigDecimal("0.05"), false);
        ContextoValidacion ctx = ReglaDePrueba.contexto(ARCHIVO, TipoComprobante.FACTURA, opciones);

        assertThat(ctx.opciones()).isSameAs(opciones);
        assertThat(ctx.tipo()).isEqualTo(TipoComprobante.FACTURA);
    }
}
