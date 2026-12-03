package io.github.frandercc1234.comprobantecr.reglas;

import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Conjunto de reglas versionado por fecha (por ejemplo {@code 4.4-2026-04}).
 *
 * @param id      identificador, como {@code 4.4-2026-04}
 * @param fecha   mes del conjunto
 * @param vigente si es el conjunto que se usa por defecto
 * @param reglas  reglas del conjunto; copia inmutable, sin ids repetidos
 */
public record ConjuntoReglas(String id, YearMonth fecha, boolean vigente, List<Regla> reglas) {

    public ConjuntoReglas {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(fecha, "fecha");
        reglas = List.copyOf(reglas);
        Set<String> vistos = new HashSet<>();
        for (Regla r : reglas) {
            if (!vistos.add(r.id())) {
                throw new IllegalArgumentException("La regla " + r.id() + " está repetida en el conjunto " + id);
            }
        }
    }
}
