package io.github.frandercc1234.comprobantecr.reglas;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Registro de los conjuntos de reglas. Las reglas se listan a mano, sin reflexión ni escaneo del classpath:
 * agregar una regla es agregar su clase a la lista de su conjunto.
 *
 * <p>Los pasos 6 a 8 y 10 agregan las reglas de clave, partes, documento, cálculo y firma.
 */
public final class CatalogoReglas {

    public static final String ID_VIGENTE = "4.4-2026-04";

    private static final List<Regla> REGLAS_4_4_2026_04 = List.of(
            // Se llena en los pasos 6 a 8 y 10.
    );

    private static final List<ConjuntoReglas> CONJUNTOS = List.of(
            new ConjuntoReglas(ID_VIGENTE, YearMonth.of(2026, 4), true, REGLAS_4_4_2026_04));

    private CatalogoReglas() {}

    public static List<ConjuntoReglas> conjuntos() {
        return CONJUNTOS;
    }

    public static ConjuntoReglas vigente() {
        return CONJUNTOS.stream().filter(ConjuntoReglas::vigente).findFirst().orElseThrow();
    }

    public static Optional<ConjuntoReglas> porId(String id) {
        return CONJUNTOS.stream().filter(c -> c.id().equals(id)).findFirst();
    }
}
