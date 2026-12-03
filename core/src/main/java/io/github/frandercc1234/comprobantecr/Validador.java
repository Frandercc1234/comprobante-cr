package io.github.frandercc1234.comprobantecr;

import io.github.frandercc1234.comprobantecr.lectura.DetectorTipo;
import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.util.List;

/** Fachada pública. Por ahora ejecuta solo la lectura segura y la detección de tipo. */
public final class Validador {

    public static final String VERSION = "4.4";
    public static final String CONJUNTO_VIGENTE = "4.4-2026-04";

    private Validador() {}

    public static Validador porDefecto() {
        return new Validador();
    }

    public Resultado validar(byte[] xml) {
        long inicio = System.nanoTime();

        Lectura lectura = LectorSeguro.leer(xml);
        if (!lectura.exitosa()) {
            return resultado(null, lectura.hallazgos(), inicio);
        }
        DetectorTipo.Deteccion deteccion = DetectorTipo.detectar(lectura);
        return resultado(deteccion.tipo(), deteccion.hallazgos(), inicio);
    }

    private static Resultado resultado(TipoComprobante tipo, List<Hallazgo> hallazgos, long inicioNanos) {
        boolean valido = hallazgos.stream().noneMatch(h -> h.severidad() == Severidad.ERROR);
        long ms = (System.nanoTime() - inicioNanos) / 1_000_000;
        return new Resultado(valido, tipo, VERSION, CONJUNTO_VIGENTE, hallazgos, ms);
    }
}
