package io.github.frandercc1234.comprobantecr.reglas;

/**
 * De dónde sale una regla. Se publica en el catálogo para que quien lea una regla sepa si Hacienda la
 * exige o si es una decisión de este proyecto.
 *
 * <p>Vive en {@code reglas} y no en {@code resultado} porque describe a la regla, no al hallazgo.
 */
public enum Origen {
    /** La regla sale del Anexo y Estructuras 4.4; su referencia cita sección o nota y página. */
    ANEXO,
    /** Criterio de este proyecto (seguridad, calidad, ayuda al usuario); su referencia lo dice así. */
    CRITERIO_PROPIO
}
