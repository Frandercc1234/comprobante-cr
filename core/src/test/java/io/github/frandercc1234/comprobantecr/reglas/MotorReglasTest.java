package io.github.frandercc1234.comprobantecr.reglas;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MotorReglasTest {

    private static ConjuntoReglas conjunto(Regla... reglas) {
        return new ConjuntoReglas("prueba", YearMonth.of(2026, 4), false, List.of(reglas));
    }

    private static ContextoValidacion facturaCtx() {
        return ReglaDePrueba.contexto("factura.xml", TipoComprobante.FACTURA);
    }

    @Test
    void ejecutaSoloLasReglasDelTipoDetectado() {
        var soloTiquete = ReglaDePrueba.que("T-SOLO-TIQUETE", Set.of(TipoComprobante.TIQUETE));
        var facturaYNota = ReglaDePrueba.que("T-FACTURA-NOTA", Set.of(TipoComprobante.FACTURA, TipoComprobante.NOTA_CREDITO));

        List<Hallazgo> hallazgos = new MotorReglas(conjunto(soloTiquete, facturaYNota)).ejecutar(facturaCtx());

        assertThat(hallazgos).extracting(Hallazgo::reglaId).containsExactly("T-FACTURA-NOTA");
    }

    @Test
    void cadaReglaAportaComoMaximoCienHallazgosMasUnAviso() {
        var ruidosa = ReglaDePrueba.de("T-RUIDOSA",
                ctx -> java.util.Collections.nCopies(250, ReglaDePrueba.hallazgo("T-RUIDOSA", ctx)));
        var justa = ReglaDePrueba.de("T-JUSTA",
                ctx -> java.util.Collections.nCopies(100, ReglaDePrueba.hallazgo("T-JUSTA", ctx)));

        List<Hallazgo> hallazgos = new MotorReglas(conjunto(ruidosa, justa)).ejecutar(facturaCtx());

        assertThat(hallazgos).filteredOn(h -> h.reglaId().equals("T-JUSTA")).hasSize(100);
        assertThat(hallazgos).filteredOn(h -> h.reglaId().equals("T-RUIDOSA")).hasSize(101);
        assertThat(hallazgos).filteredOn(h -> h.severidad() == Severidad.ADVERTENCIA).singleElement()
                .satisfies(aviso -> {
                    assertThat(aviso.ubicacion()).isNull();
                    assertThat(aviso.mensaje()).contains("100", "T-RUIDOSA");
                });
    }

    @Test
    void conjuntoVacio_noProduceHallazgos() {
        assertThat(new MotorReglas(conjunto()).ejecutar(facturaCtx())).isEmpty();
    }

    @Test
    void reglaQueLanzaExcepcion_produceInternoAdvertenciaYNoDetieneLasDemas() {
        var mala = ReglaDePrueba.de("T-MALA", ctx -> {
            throw new IllegalStateException("secreto 3101000000");
        });
        var buena = ReglaDePrueba.que("T-ZZZ-BUENA", ReglaDePrueba.TODOS);

        List<Hallazgo> hallazgos = new MotorReglas(conjunto(mala, buena)).ejecutar(facturaCtx());

        assertThat(hallazgos).extracting(Hallazgo::reglaId).containsExactlyInAnyOrder("INTERNO-T-MALA", "T-ZZZ-BUENA");
        Hallazgo interno = hallazgos.stream().filter(h -> h.reglaId().startsWith("INTERNO")).findFirst().orElseThrow();
        assertThat(interno.severidad()).isEqualTo(Severidad.ADVERTENCIA);
        assertThat(interno.mensaje()).contains("T-MALA", "IllegalStateException").doesNotContain("secreto", "3101000000");
        assertThat(interno.comoCorregir()).isNotBlank();
        assertThat(interno.ubicacion().linea()).isPositive();
    }

    @Test
    void reglaQueDevuelveHallazgoConOtroId_seTrataComoInterna() {
        var ajena = ReglaDePrueba.de("T-AJENA",
                ctx -> List.of(new Hallazgo("OTRA", Severidad.ERROR, null, "m", "c", "r")));

        List<Hallazgo> hallazgos = new MotorReglas(conjunto(ajena)).ejecutar(facturaCtx());

        assertThat(hallazgos).extracting(Hallazgo::reglaId).containsExactly("INTERNO-T-AJENA");
        assertThat(hallazgos.get(0).severidad()).isEqualTo(Severidad.ADVERTENCIA);
    }

    @Test
    void reglaQueDevuelveNuloOListaConNulo_seTrataComoInterna() {
        var nula = ReglaDePrueba.de("T-NULA", ctx -> null);
        var conNulo = ReglaDePrueba.de("T-CON-NULO", ctx -> java.util.Collections.singletonList(null));

        List<Hallazgo> hallazgos = new MotorReglas(conjunto(nula, conNulo)).ejecutar(facturaCtx());

        assertThat(hallazgos).extracting(Hallazgo::reglaId).containsExactlyInAnyOrder("INTERNO-T-NULA", "INTERNO-T-CON-NULO");
    }

    /** Regla cuyas consultas de metadatos fallan o devuelven nulo. */
    private record ReglaRota(String idValor, java.util.concurrent.atomic.AtomicBoolean idLanza, boolean aplicaALanza, boolean aplicaANulo) implements Regla {
        public String id() {
            if (idLanza.get()) {
                throw new IllegalStateException("id secreto 3101000000");
            }
            return idValor;
        }

        public Severidad severidad() {
            return Severidad.ERROR;
        }

        public Set<TipoComprobante> aplicaA() {
            if (aplicaALanza) {
                throw new IllegalStateException("aplicaA secreto 3101000000");
            }
            return aplicaANulo ? null : ReglaDePrueba.TODOS;
        }

        public Origen origen() {
            return Origen.CRITERIO_PROPIO;
        }

        public String referencia() {
            return "r";
        }

        public List<Hallazgo> evaluar(ContextoValidacion ctx) {
            return List.of();
        }
    }

    @Test
    void aplicaALanzaONulo_produceInternoYNoDetieneLasDemas() {
        var lanza = new ReglaRota("T-LANZA", new java.util.concurrent.atomic.AtomicBoolean(), true, false);
        var nulo = new ReglaRota("T-NULO", new java.util.concurrent.atomic.AtomicBoolean(), false, true);
        var buena = ReglaDePrueba.que("T-ZZZ-BUENA", ReglaDePrueba.TODOS);

        List<Hallazgo> hallazgos = new MotorReglas(conjunto(lanza, nulo, buena)).ejecutar(facturaCtx());

        assertThat(hallazgos).extracting(Hallazgo::reglaId)
                .containsExactlyInAnyOrder("INTERNO-T-LANZA", "INTERNO-T-NULO", "T-ZZZ-BUENA");
        assertThat(hallazgos).filteredOn(h -> h.reglaId().startsWith("INTERNO"))
                .allSatisfy(h -> {
                    assertThat(h.severidad()).isEqualTo(Severidad.ADVERTENCIA);
                    assertThat(h.mensaje()).doesNotContain("secreto", "3101000000");
                });
    }

    @Test
    void idQueLanzaONulo_usaIdGenericoSinDatosDelXml() {
        // ConjuntoReglas valida los ids al construirse; el id falla después, ya registrada la regla.
        var rota = new java.util.concurrent.atomic.AtomicBoolean();
        var lanza = new ReglaRota("T-LANZA", rota, false, false);
        var otra = new ReglaRota("T-OTRA", rota, false, false);
        var conjunto = conjunto(lanza, otra);
        rota.set(true);

        List<Hallazgo> hallazgos = new MotorReglas(conjunto).ejecutar(facturaCtx());

        assertThat(hallazgos).hasSize(2);
        assertThat(hallazgos).allSatisfy(h -> {
            assertThat(h.reglaId()).isEqualTo("INTERNO-DESCONOCIDA");
            assertThat(h.severidad()).isEqualTo(Severidad.ADVERTENCIA);
            assertThat(h.mensaje()).doesNotContain("secreto", "3101000000");
        });
    }

    @Test
    void hallazgoConSeveridadDistintaALaDeclarada_seTrataComoInternoYNoInvalida() {
        var advertencia = new ReglaDePrueba("T-ADV", Severidad.ADVERTENCIA, ReglaDePrueba.TODOS, Origen.CRITERIO_PROPIO, "r",
                ctx -> List.of(ReglaDePrueba.hallazgo("T-ADV", ctx))); // el hallazgo es ERROR

        List<Hallazgo> hallazgos = new MotorReglas(conjunto(advertencia)).ejecutar(facturaCtx());

        assertThat(hallazgos).extracting(Hallazgo::reglaId).containsExactly("INTERNO-T-ADV");
        assertThat(hallazgos).extracting(Hallazgo::severidad).containsOnly(Severidad.ADVERTENCIA);
        assertThat(hallazgos.get(0).mensaje()).contains("SeveridadAjena");
    }

    @Test
    void ordenaPorLineaLuegoPorId_yLosSinLineaVanAlFinal() {
        ContextoValidacion ctx = facturaCtx();
        Ubicacion arriba = ctx.ubicacion(ctx.raiz());
        Ubicacion abajo = ctx.ubicacionDe("/fe:FacturaElectronica/fe:ResumenFactura");
        assertThat(abajo.linea()).isGreaterThan(arriba.linea());

        var r1 = ReglaDePrueba.de("T-B", c -> List.of(h("T-B", abajo)));
        var r2 = ReglaDePrueba.de("T-A", c -> List.of(h("T-A", abajo)));
        var r3 = ReglaDePrueba.de("T-C", c -> List.of(h("T-C", arriba)));
        var r4 = ReglaDePrueba.de("T-0", c -> List.of(h("T-0", null), h("T-0", new Ubicacion("/x", null, null))));

        List<Hallazgo> hallazgos = new MotorReglas(conjunto(r1, r2, r3, r4)).ejecutar(ctx);

        assertThat(hallazgos).extracting(Hallazgo::reglaId).containsExactly("T-C", "T-A", "T-B", "T-0", "T-0");
        // Estable: sin línea, conserva el orden en que la regla los produjo.
        assertThat(hallazgos.get(3).ubicacion()).isNull();
    }

    @Test
    void reglasConIgualLineaEId_conservanElOrdenDeProduccion() {
        var regla = ReglaDePrueba.de("T-X", c -> List.of(
                new Hallazgo("T-X", Severidad.ERROR, null, "primero", "c", "r"),
                new Hallazgo("T-X", Severidad.ERROR, null, "segundo", "c", "r")));

        List<Hallazgo> hallazgos = new MotorReglas(conjunto(regla)).ejecutar(facturaCtx());

        assertThat(hallazgos).extracting(Hallazgo::mensaje).containsExactly("primero", "segundo");
    }

    private static Hallazgo h(String id, Ubicacion u) {
        return new Hallazgo(id, Severidad.ERROR, u, "m", "c", "r");
    }
}
