package io.github.frandercc1234.comprobantecr.bench;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;

/**
 * Costo de la primera validación en una JVM nueva (carga y compilación de los XSD, clases sin calentar).
 * Imprime una sola línea con los milisegundos de la primera y de la segunda validación de una factura de
 * una línea. El XML ya está generado y firmado antes de medir, así que parte de Santuario queda cargada.
 * Se corre varias veces desde {@code bench/correr.sh}.
 */
public final class PrimeraValidacion {

    private PrimeraValidacion() {}

    public static void main(String[] args) {
        byte[] xml = FirmaDePrueba.firmar(GeneradorComprobantes.de(TipoComprobante.FACTURA)
                .semilla(GeneradorComprobantes.SEMILLA_CASOS)
                .lineas(1)
                .generarBytes());
        Validador validador = Validador.porDefecto();

        long t0 = System.nanoTime();
        var primera = validador.validar(xml);
        long t1 = System.nanoTime();
        var segunda = validador.validar(xml);
        long t2 = System.nanoTime();

        ValidacionBench.exigirSinErrores(primera, 1);
        ValidacionBench.exigirSinErrores(segunda, 1);
        System.out.printf(java.util.Locale.ROOT, "primera=%.1f ms segunda=%.1f ms%n", (t1 - t0) / 1e6, (t2 - t1) / 1e6);
    }
}
