package io.github.frandercc1234.comprobantecr;

import io.github.frandercc1234.comprobantecr.lectura.DetectorTipo;
import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import io.github.frandercc1234.comprobantecr.reglas.CatalogoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ConjuntoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.reglas.MotorReglas;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.xsd.CargadorEsquemas;
import io.github.frandercc1234.comprobantecr.xsd.EsquemaNoDisponibleException;
import io.github.frandercc1234.comprobantecr.xsd.ValidadorXsd;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Fachada pública. Ejecuta la lectura segura, la detección de tipo, la validación contra el XSD oficial y las
 * reglas de negocio del conjunto vigente.
 *
 * <p>Si no se puede obtener el esquema oficial (sin red y sin caché, o hash distinto), {@link #validar}
 * lanza {@link EsquemaNoDisponibleException}: no es un hallazgo porque no es culpa del XML.
 */
public final class Validador {

    public static final String VERSION = "4.4";
    public static final String CONJUNTO_VIGENTE = CatalogoReglas.ID_VIGENTE;

    /** Nulo cuando se arma sin el paso XSD (solo pruebas internas). */
    private final ValidadorXsd validadorXsd;
    private final long tamanoMaximo;
    private final ConjuntoReglas conjunto;
    private final OpcionesValidacion opciones;

    private Validador(ValidadorXsd validadorXsd, long tamanoMaximo, ConjuntoReglas conjunto,
                      OpcionesValidacion opciones) {
        this.validadorXsd = validadorXsd;
        this.tamanoMaximo = tamanoMaximo;
        this.conjunto = conjunto;
        this.opciones = opciones;
    }

    /** Copia de este validador que rechaza XML de más de {@code maxBytes} bytes (por defecto 10 MiB). */
    public Validador conTamanoMaximo(long maxBytes) {
        if (maxBytes <= 0) {
            throw new IllegalArgumentException("El tamaño máximo debe ser mayor que cero");
        }
        return new Validador(validadorXsd, maxBytes, conjunto, opciones);
    }

    /** Copia de este validador con otras opciones (tolerancia de redondeo, exigir o no la firma). */
    public Validador conOpciones(OpcionesValidacion nuevas) {
        return new Validador(validadorXsd, tamanoMaximo, conjunto, Objects.requireNonNull(nuevas));
    }

    /** Copia con otro conjunto de reglas: para {@link #conConjunto} y para pruebas con reglas inyectadas. */
    Validador conReglas(ConjuntoReglas otro) {
        return new Validador(validadorXsd, tamanoMaximo, Objects.requireNonNull(otro), opciones);
    }

    /** Valida con los esquemas del cargador por defecto ({@link CargadorEsquemas#porDefecto()}). */
    public static Validador porDefecto() {
        return con(CargadorEsquemas.porDefecto());
    }

    /** Valida con los esquemas de un cargador propio, por ejemplo uno con directorio manual de XSD. */
    public static Validador con(CargadorEsquemas cargador) {
        return new Validador(new ValidadorXsd(cargador), LectorSeguro.TAMANO_MAXIMO_POR_DEFECTO,
                CatalogoReglas.vigente(), OpcionesValidacion.porDefecto());
    }

    /**
     * Valida con un conjunto de reglas concreto, por ejemplo {@code 4.4-2026-04}, y el cargador de esquemas
     * por defecto.
     *
     * @throws IllegalArgumentException si no existe un conjunto con ese id
     */
    public static Validador conConjunto(String id) {
        return conConjunto(id, CargadorEsquemas.porDefecto());
    }

    /** Como {@link #conConjunto(String)}, con un cargador de esquemas propio. */
    public static Validador conConjunto(String id, CargadorEsquemas cargador) {
        ConjuntoReglas conjunto = CatalogoReglas.porId(Objects.requireNonNull(id, "id")).orElseThrow(
                () -> new IllegalArgumentException("No existe el conjunto de reglas pedido. Disponibles: "
                        + CatalogoReglas.conjuntos().stream().map(ConjuntoReglas::id)
                                .collect(Collectors.joining(", "))));
        return con(cargador).conReglas(conjunto);
    }

    /** Sin el paso XSD: para pruebas de los pasos anteriores que no deben depender de la red. */
    static Validador sinXsd() {
        return new Validador(null, LectorSeguro.TAMANO_MAXIMO_POR_DEFECTO,
                CatalogoReglas.vigente(), OpcionesValidacion.porDefecto());
    }

    public Resultado validar(byte[] xml) {
        long inicio = System.nanoTime();

        Lectura lectura = LectorSeguro.leer(xml, tamanoMaximo);
        if (!lectura.exitosa()) {
            return resultado(null, lectura.hallazgos(), inicio);
        }
        DetectorTipo.Deteccion deteccion = DetectorTipo.detectar(lectura);
        TipoComprobante tipo = deteccion.tipo();
        if (tipo == null) {
            return resultado(null, deteccion.hallazgos(), inicio);
        }
        List<Hallazgo> hallazgos = new ArrayList<>(deteccion.hallazgos());
        if (validadorXsd != null) {
            hallazgos.addAll(validadorXsd.validar(lectura, tipo));
        }
        // Las reglas corren aunque haya errores XSD: toleran nodos ausentes.
        ContextoValidacion ctx = new ContextoValidacion(lectura.documento(), tipo, lectura.mapa(), opciones);
        hallazgos.addAll(new MotorReglas(conjunto).ejecutar(ctx));
        return resultado(tipo, hallazgos, inicio);
    }

    private Resultado resultado(TipoComprobante tipo, List<Hallazgo> hallazgos, long inicioNanos) {
        boolean valido = hallazgos.stream().noneMatch(h -> h.severidad() == Severidad.ERROR);
        long ms = (System.nanoTime() - inicioNanos) / 1_000_000;
        return new Resultado(valido, tipo, VERSION, conjunto.id(), !opciones.exigirFirma(), hallazgos, ms);
    }
}
