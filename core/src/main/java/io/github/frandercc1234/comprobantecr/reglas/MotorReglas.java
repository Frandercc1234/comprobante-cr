package io.github.frandercc1234.comprobantecr.reglas;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Ejecuta las reglas de un conjunto que aplican al tipo detectado, en orden de id.
 *
 * <p>Ninguna regla lanza hacia afuera: si una falla (lanza una {@link Exception}, devuelve nulo o
 * devuelve un hallazgo con otro id), el motor produce un hallazgo {@code INTERNO-<ID>} de severidad
 * ADVERTENCIA y sigue con las demás. Eso incluye fallos al consultar {@code id()}, {@code aplicaA()} o
 * {@code severidad()}; si el propio id falla se usa {@value #ID_DESCONOCIDO}. Un hallazgo cuya severidad
 * difiere de la que declara la regla también se trata como error interno. El hallazgo interno nombra la clase de la excepción pero nunca copia
 * su mensaje, que podría traer datos del XML.
 *
 * <p>Cada regla aporta como máximo {@value #MAX_HALLAZGOS_POR_REGLA} hallazgos; si produce más, se agrega un aviso
 * ADVERTENCIA con su id y sin ubicación. Así un XML con un nodo repetido miles de veces no produce una
 * respuesta enorme.
 *
 * <p>La librería no impone un tope de tiempo por regla: una regla que no termina bloquea la validación.
 * El límite de tiempo lo pone la API (sección 7 del blueprint), no este motor.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 */
public final class MotorReglas {

    static final int MAX_HALLAZGOS_POR_REGLA = 100;
    static final String REFERENCIA_LIMITE = "Aviso de comprobante-cr (no proviene del Anexo)";
    static final String REFERENCIA_INTERNO = "Aviso interno de comprobante-cr (no proviene del Anexo)";
    static final String CAUSA_ID_AJENO = "HallazgoConIdAjeno";
    static final String CAUSA_SEVERIDAD_AJENA = "SeveridadAjena";
    static final String ID_DESCONOCIDO = "DESCONOCIDA";
    static final String CAUSA_RESULTADO_NULO = "ResultadoNulo";

    /** Línea y luego id. Los hallazgos sin línea (nula o menor que 1) van al final. */
    private static final Comparator<Hallazgo> ORDEN =
            Comparator.comparingInt(MotorReglas::linea).thenComparing(Hallazgo::reglaId);

    private final List<Regla> reglas;

    public MotorReglas(ConjuntoReglas conjunto) {
        this.reglas = conjunto.reglas().stream().sorted(Comparator.comparing(MotorReglas::idSeguro)).toList();
    }

    public List<Hallazgo> ejecutar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        for (Regla regla : reglas) {
            hallazgos.addAll(ejecutar(regla, ctx));
        }
        hallazgos.sort(ORDEN); // estable: a igual línea e id conserva el orden en que la regla los produjo
        return hallazgos;
    }

    private static List<Hallazgo> ejecutar(Regla regla, ContextoValidacion ctx) {
        try {
            var aplicaA = regla.aplicaA();
            if (aplicaA == null) {
                return List.of(interno(regla, ctx, CAUSA_RESULTADO_NULO));
            }
            if (!aplicaA.contains(ctx.tipo())) {
                return List.of();
            }
            String id = regla.id();
            Severidad severidad = regla.severidad();
            List<Hallazgo> producidos = regla.evaluar(ctx);
            if (producidos == null) {
                return List.of(interno(regla, ctx, CAUSA_RESULTADO_NULO));
            }
            List<Hallazgo> copia = new ArrayList<>(producidos);
            for (Hallazgo h : copia) {
                if (h == null || id == null || !id.equals(h.reglaId())) {
                    return List.of(interno(regla, ctx, CAUSA_ID_AJENO));
                }
                if (h.severidad() != severidad) {
                    return List.of(interno(regla, ctx, CAUSA_SEVERIDAD_AJENA));
                }
            }
            return acotar(id, copia);
        } catch (Exception e) {
            return List.of(interno(regla, ctx, e.getClass().getSimpleName()));
        }
    }

    private static List<Hallazgo> acotar(String id, List<Hallazgo> hallazgos) {
        if (hallazgos.size() <= MAX_HALLAZGOS_POR_REGLA) {
            return hallazgos;
        }
        List<Hallazgo> acotados = new ArrayList<>(hallazgos.subList(0, MAX_HALLAZGOS_POR_REGLA));
        String mensaje = new MessageFormat(Mensajes.texto("LIMITE.mensaje"))
                .format(new Object[] {String.valueOf(MAX_HALLAZGOS_POR_REGLA), id});
        acotados.add(new Hallazgo(id, Severidad.ADVERTENCIA, null, mensaje,
                Mensajes.texto("LIMITE.comoCorregir"), REFERENCIA_LIMITE));
        return acotados;
    }

    /** Id de la regla, o {@value #ID_DESCONOCIDO} si lanza o devuelve nulo o vacío. Nunca lanza. */
    private static String idSeguro(Regla regla) {
        try {
            String id = regla.id();
            return id == null || id.isBlank() ? ID_DESCONOCIDO : id;
        } catch (Exception e) {
            return ID_DESCONOCIDO;
        }
    }

    private static Hallazgo interno(Regla regla, ContextoValidacion ctx, String causa) {
        String id = idSeguro(regla);
        Ubicacion ubicacion = ctx.ubicacion(ctx.raiz());
        String mensaje = new MessageFormat(Mensajes.texto("INTERNO.mensaje")).format(new Object[] {id, causa});
        return new Hallazgo("INTERNO-" + id, Severidad.ADVERTENCIA, ubicacion, mensaje,
                Mensajes.texto("INTERNO.comoCorregir"), REFERENCIA_INTERNO);
    }

    private static int linea(Hallazgo h) {
        Ubicacion u = h.ubicacion();
        return u == null || u.linea() == null || u.linea() < 1 ? Integer.MAX_VALUE : u.linea();
    }
}
