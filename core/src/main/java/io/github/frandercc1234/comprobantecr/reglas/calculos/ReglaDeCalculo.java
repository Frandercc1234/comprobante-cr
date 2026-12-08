package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.ReglaBase;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Regla que compara un monto declarado con el que sale de otros campos. Los mensajes reciben el nombre
 * del campo, el valor encontrado y el esperado.
 */
abstract class ReglaDeCalculo extends ReglaBase {

    ReglaDeCalculo(String id, Severidad severidad, String referencia) {
        super(id, severidad, Origen.ANEXO, referencia);
    }

    /** Compara cada {@code padre/nombre} con el esperado. Si falta o no es un número, no dice nada. */
    final void comparar(ContextoValidacion ctx, Element padre, String nombre, BigDecimal esperado,
                        List<Hallazgo> hallazgos) {
        comparar(ctx, padre, nombre, esperado, ctx.opciones().tolerancia(), hallazgos);
    }

    private void comparar(ContextoValidacion ctx, Element padre, String nombre, BigDecimal esperado,
                          BigDecimal tolerancia, List<Hallazgo> hallazgos) {
        for (Element elemento : ctx.camino(padre, nombre)) {
            Montos.leer(elemento)
                    .filter(v -> !Montos.cuadra(v, esperado, tolerancia))
                    .ifPresent(v -> hallazgos.add(
                            hallazgo(ctx, elemento, nombre, Montos.texto(v), Montos.texto(esperado))));
        }
    }

    /**
     * Como {@link #comparar}, para los totales que solo se escriben cuando hay algo que sumar: ausente
     * vale cero, y se reporta (variante {@code ausente}) si lo esperado no es cero.
     */
    final void compararTotal(ContextoValidacion ctx, Element resumen, String nombre, BigDecimal esperado,
                             List<Hallazgo> hallazgos) {
        compararTotal(ctx, resumen, nombre, esperado, ctx.opciones().tolerancia(), hallazgos);
    }

    /** Como el anterior, con otra tolerancia. */
    final void compararTotal(ContextoValidacion ctx, Element resumen, String nombre, BigDecimal esperado,
                             BigDecimal tolerancia, List<Hallazgo> hallazgos) {
        if (ctx.hijo(resumen, nombre).isPresent()) {
            comparar(ctx, resumen, nombre, esperado, tolerancia, hallazgos);
        } else if (!Montos.cuadra(BigDecimal.ZERO, esperado, tolerancia)) {
            hallazgos.add(hallazgoVariante("ausente", ctx, resumen, nombre, Montos.texto(esperado)));
        }
    }
}
