package io.github.frandercc1234.comprobantecr.reglas;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.casos.Mutaciones;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Apoyo de las pruebas de reglas: valida sin exigir firma y mira los hallazgos de una regla. */
public final class Pruebas {

    private static final Validador VALIDADOR =
            Validador.porDefecto().conOpciones(OpcionesValidacion.porDefecto().conExigirFirma(false));

    private Pruebas() {}

    public static String factura() {
        return GeneradorComprobantes.factura().generar();
    }

    public static String de(TipoComprobante tipo) {
        return GeneradorComprobantes.de(tipo).generar();
    }

    public static String con(String xml, String ruta, String valor) {
        return Mutaciones.reemplazarTexto(xml, ruta, valor);
    }

    /** Todos los hallazgos, comprobando que ninguna regla falló por dentro. */
    public static List<Hallazgo> todos(String xml) {
        List<Hallazgo> hallazgos = VALIDADOR.validar(xml.getBytes(StandardCharsets.UTF_8)).hallazgos();
        assertThat(hallazgos).extracting(Hallazgo::reglaId).noneMatch(id -> id.startsWith("INTERNO"));
        return hallazgos;
    }

    public static List<Hallazgo> hallazgos(String regla, String xml) {
        return todos(xml).stream().filter(h -> h.reglaId().equals(regla)).toList();
    }
}
