package io.github.frandercc1234.comprobantecr.reglas;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.util.EnumSet;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * Datos fijos de una regla que aplica a los cuatro tipos de comprobante, y cómo armar sus hallazgos.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 */
public abstract class ReglaBase implements Regla {

    private static final Set<TipoComprobante> TODOS = Set.copyOf(EnumSet.allOf(TipoComprobante.class));

    private final String id;
    private final Severidad severidad;
    private final Origen origen;
    private final String referencia;

    protected ReglaBase(String id, Severidad severidad, Origen origen, String referencia) {
        this.id = id;
        this.severidad = severidad;
        this.origen = origen;
        this.referencia = referencia;
    }

    @Override
    public final String id() {
        return id;
    }

    @Override
    public final Severidad severidad() {
        return severidad;
    }

    @Override
    public final Set<TipoComprobante> aplicaA() {
        return TODOS;
    }

    @Override
    public final Origen origen() {
        return origen;
    }

    @Override
    public final String referencia() {
        return referencia;
    }

    /** Hallazgo con {@code <id>.mensaje}, ubicado en el elemento. */
    protected final Hallazgo hallazgo(ContextoValidacion ctx, Element elemento, Object... argumentos) {
        return Mensajes.hallazgo(id, severidad, ctx.ubicacion(elemento), referencia, argumentos);
    }

    /** Hallazgo con {@code <id>.<variante>.mensaje}, ubicado en el elemento. */
    protected final Hallazgo hallazgoVariante(String variante, ContextoValidacion ctx, Element elemento,
                                              Object... argumentos) {
        return Mensajes.hallazgoVariante(id, variante, severidad, ctx.ubicacion(elemento), referencia, argumentos);
    }

    /**
     * Si el valor pasa del largo que ya limita el XSD. Las reglas lo omiten para no repetir ese hallazgo
     * y para no trabajar sobre textos sin tope.
     */
    protected static boolean masLargoQue(String valor, int maximo) {
        return valor.length() > maximo; // unidades UTF-16, como cuenta el validador XSD
    }
}
