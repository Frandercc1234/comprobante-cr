package io.github.frandercc1234.comprobantecr.reglas;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.util.List;
import java.util.Set;

/**
 * Una regla de negocio. Los textos (título, descripción, mensaje y cómo corregir) no van en la clase:
 * están en {@code reglas/mensajes_es.properties} con las claves {@code <id>.titulo}, {@code <id>.descripcion},
 * {@code <id>.mensaje} y {@code <id>.comoCorregir}.
 *
 * <p>Contrato de {@link #evaluar}: debe tolerar nodos ausentes (el XML puede haber fallado el XSD) y
 * devolver solo hallazgos con {@code reglaId} igual a {@link #id()}. Si lanza una excepción o devuelve
 * un hallazgo de otro id o con una severidad distinta de {@link #severidad()}, el motor lo convierte en un hallazgo {@code INTERNO-<id>} y sigue con las demás.
 *
 * <p>Requisitos para quien implemente una regla:
 * <ul>
 *   <li>Debe ser sin estado y segura entre hilos: las instancias se comparten entre validaciones
 *       concurrentes. Todo dato de una validación va en el {@link ContextoValidacion}, no en campos.</li>
 *   <li>No debe concatenar valores del XML dentro de expresiones XPath (inyección de XPath): use
 *       los helpers del contexto o compare los valores en Java.</li>
 * </ul>
 */
public interface Regla {

    String id();

    Severidad severidad();

    Set<TipoComprobante> aplicaA();

    /** Si la regla sale del Anexo o es criterio propio. Define cómo se valida {@link #referencia()}. */
    Origen origen();

    /**
     * Fuente de la regla. Con {@link Origen#ANEXO}: sección o nota del Anexo y página (por ejemplo
     * "Anexos y Estructuras 4.4, Nota 4, p. 12"). Con {@link Origen#CRITERIO_PROPIO}: una frase que
     * aclare que no proviene del Anexo.
     */
    String referencia();

    List<Hallazgo> evaluar(ContextoValidacion ctx);
}
