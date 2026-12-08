package io.github.frandercc1234.comprobantecr;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.casos.GeneradorComprobantes;
import io.github.frandercc1234.comprobantecr.reglas.ConjuntoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Regla;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/** Integración del motor de reglas en {@link Validador} con reglas de prueba inyectadas. */
class ValidadorReglasTest {

    /** Regla de prueba: marca la Clave de todo comprobante. */
    private static Regla reglaClave(AtomicReference<ContextoValidacion> visto) {
        return new Regla() {
            public String id() { return "T-CLAVE"; }
            public Severidad severidad() { return Severidad.ERROR; }
            public Set<TipoComprobante> aplicaA() { return Set.of(TipoComprobante.values()); }
            public Origen origen() { return Origen.CRITERIO_PROPIO; }
            public String referencia() { return "Criterio propio de prueba"; }
            public List<Hallazgo> evaluar(ContextoValidacion ctx) {
                visto.set(ctx);
                return List.of(new Hallazgo("T-CLAVE", Severidad.ERROR, ctx.ubicacionDe("/fe:" + ctx.tipo().elementoRaiz() + "/fe:Clave"),
                        "mensaje", "corregir", "ref"));
            }
        };
    }

    private static ConjuntoReglas conjunto(Regla r) {
        return new ConjuntoReglas("4.4-prueba", YearMonth.of(2026, 4), false, List.of(r));
    }

    private static byte[] tiquete() {
        // Firma real en lugar de la de relleno: las reglas FIRMA-* del conjunto vigente también corren.
        return FirmaDePrueba.firmar(GeneradorComprobantes.tiquete().generarBytes());
    }

    @Test
    void reglaInyectada_produceSuHallazgoConUbicacion_yElResultadoLlevaElIdDelConjunto() {
        var visto = new AtomicReference<ContextoValidacion>();

        Resultado r = Validador.sinXsd().conReglas(conjunto(reglaClave(visto))).validar(tiquete());

        assertThat(r.valido()).isFalse();
        assertThat(r.tipo()).isEqualTo(TipoComprobante.TIQUETE);
        assertThat(r.conjuntoReglas()).isEqualTo("4.4-prueba");
        assertThat(r.hallazgos()).hasSize(1);
        Hallazgo h = r.hallazgos().get(0);
        assertThat(h.reglaId()).isEqualTo("T-CLAVE");
        assertThat(h.ubicacion().xpath()).isEqualTo("/TiqueteElectronico/Clave");
        assertThat(h.ubicacion().linea()).isEqualTo(3);
    }

    @Test
    void sinReglas_elComportamientoNoCambia() {
        Resultado r = Validador.sinXsd().validar(tiquete());

        assertThat(r.valido()).isTrue();
        assertThat(r.hallazgos()).isEmpty();
        assertThat(r.conjuntoReglas()).isEqualTo("4.4-2026-04");
    }

    @Test
    void sinTipoDetectado_noSeEjecutaElMotor() {
        var visto = new AtomicReference<ContextoValidacion>();

        Resultado r = Validador.sinXsd().conReglas(conjunto(reglaClave(visto)))
                .validar("<Otro xmlns=\"urn:x\"/>".getBytes(StandardCharsets.UTF_8));

        assertThat(r.hallazgos()).extracting(Hallazgo::reglaId).containsExactly("TIPO-NO-SOPORTADO");
        assertThat(visto.get()).isNull();
    }

    @Test
    void lasOpcionesLlegamAlContexto_conPorDefectoPorOmision() {
        var visto = new AtomicReference<ContextoValidacion>();
        Validador base = Validador.sinXsd().conReglas(conjunto(reglaClave(visto)));

        base.validar(tiquete());
        assertThat(visto.get().opciones()).isEqualTo(OpcionesValidacion.porDefecto());

        var opciones = new OpcionesValidacion(new BigDecimal("0.05"), false);
        base.conOpciones(opciones).validar(tiquete());
        assertThat(visto.get().opciones()).isEqualTo(opciones);
    }

    @Test
    void conTamanoMaximo_conservaReglasYOpciones() {
        var visto = new AtomicReference<ContextoValidacion>();
        var opciones = OpcionesValidacion.porDefecto().conExigirFirma(false);

        Resultado r = Validador.sinXsd().conReglas(conjunto(reglaClave(visto))).conOpciones(opciones)
                .conTamanoMaximo(1_000_000).validar(tiquete());

        assertThat(r.hallazgos()).hasSize(1);
        assertThat(visto.get().opciones()).isEqualTo(opciones);
    }
}
