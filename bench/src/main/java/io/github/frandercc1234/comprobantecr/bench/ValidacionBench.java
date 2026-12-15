package io.github.frandercc1234.comprobantecr.bench;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * Tiempo de {@code Validador.validar} sobre una factura sintética firmada de 1, 50 y 500 líneas, con la
 * configuración por defecto (XSD, reglas de negocio y firma). SampleTime da los percentiles p50 y p95;
 * AverageTime, el promedio. El XML se genera y se firma en {@code @Setup}, fuera de lo medido, y el
 * benchmark falla ahí si el resultado trae algún ERROR, para no medir el camino de error.
 */
@State(Scope.Benchmark)
@BenchmarkMode({Mode.SampleTime, Mode.AverageTime})
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 5, time = 2)
@Measurement(iterations = 10, time = 3)
@Fork(2)
public class ValidacionBench {

    @Param({"1", "50", "500"})
    public int lineas;

    private Validador validador;
    private byte[] xml;

    @Setup
    public void preparar() {
        byte[] generado = GeneradorComprobantes.de(TipoComprobante.FACTURA)
                .semilla(GeneradorComprobantes.SEMILLA_CASOS)
                .lineas(lineas)
                .generarBytes();
        xml = FirmaDePrueba.firmar(generado);
        validador = Validador.porDefecto();
        exigirSinErrores(validador.validar(xml), lineas);
    }

    @Benchmark
    public Resultado validar() {
        return validador.validar(xml);
    }

    static void exigirSinErrores(Resultado r, int lineas) {
        if (!r.valido() || r.hallazgos().stream().anyMatch(h -> h.severidad() == Severidad.ERROR)) {
            throw new IllegalStateException("El comprobante de " + lineas + " líneas no es válido: " + r.hallazgos());
        }
    }
}
