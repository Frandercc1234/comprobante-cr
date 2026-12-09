package io.github.frandercc1234.comprobantecr.api;

import io.github.frandercc1234.comprobantecr.resultado.Resultado;

/**
 * Valida un XML con un conjunto de reglas que ya se sabe que existe. La implementación normal usa
 * {@code Validador} de core; las pruebas la reemplazan para simular validaciones lentas.
 */
@FunctionalInterface
public interface MotorValidacion {

    Resultado validar(String conjunto, byte[] xml);
}
