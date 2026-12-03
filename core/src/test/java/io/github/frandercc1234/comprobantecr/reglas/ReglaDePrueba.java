package io.github.frandercc1234.comprobantecr.reglas;

import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/** Regla configurable para probar el motor y el exportador. No es una regla real. */
record ReglaDePrueba(String id, Severidad severidad, Set<TipoComprobante> aplicaA, Origen origen,
                     String referencia, Function<ContextoValidacion, List<Hallazgo>> evaluacion) implements Regla {

    static final Set<TipoComprobante> TODOS = Set.of(TipoComprobante.values());

    static ReglaDePrueba de(String id, Function<ContextoValidacion, List<Hallazgo>> evaluacion) {
        return new ReglaDePrueba(id, Severidad.ERROR, TODOS, Origen.CRITERIO_PROPIO, "Criterio propio de prueba", evaluacion);
    }

    static ReglaDePrueba que(String id, Set<TipoComprobante> aplicaA) {
        return new ReglaDePrueba(id, Severidad.ERROR, aplicaA, Origen.CRITERIO_PROPIO, "Criterio propio de prueba",
                ctx -> List.of(hallazgo(id, ctx)));
    }

    static Hallazgo hallazgo(String id, ContextoValidacion ctx) {
        return new Hallazgo(id, Severidad.ERROR, ctx.ubicacion(ctx.raiz()), "mensaje " + id, "corregir", "ref");
    }

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        return evaluacion.apply(ctx);
    }

    /** Contexto de un XML válido de {@code casos/validos/<archivo>}. */
    static ContextoValidacion contexto(String archivo, TipoComprobante tipo) {
        return contexto(archivo, tipo, OpcionesValidacion.porDefecto());
    }

    static ContextoValidacion contexto(String archivo, TipoComprobante tipo, OpcionesValidacion opciones) {
        try (InputStream in = ReglaDePrueba.class.getResourceAsStream("/casos/validos/" + archivo)) {
            Lectura lectura = LectorSeguro.leer(in.readAllBytes());
            return new ContextoValidacion(lectura.documento(), tipo, lectura.mapa(), opciones);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
