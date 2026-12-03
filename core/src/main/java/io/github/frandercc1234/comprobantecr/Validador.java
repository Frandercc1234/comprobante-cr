package io.github.frandercc1234.comprobantecr;

import io.github.frandercc1234.comprobantecr.lectura.DetectorTipo;
import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import io.github.frandercc1234.comprobantecr.lectura.Lectura;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.xsd.CargadorEsquemas;
import io.github.frandercc1234.comprobantecr.xsd.EsquemaNoDisponibleException;
import io.github.frandercc1234.comprobantecr.xsd.ValidadorXsd;
import java.util.ArrayList;
import java.util.List;

/**
 * Fachada pública. Ejecuta la lectura segura, la detección de tipo y la validación contra el XSD oficial.
 *
 * <p>Si no se puede obtener el esquema oficial (sin red y sin caché, o hash distinto), {@link #validar}
 * lanza {@link EsquemaNoDisponibleException}: no es un hallazgo porque no es culpa del XML.
 */
public final class Validador {

    public static final String VERSION = "4.4";
    public static final String CONJUNTO_VIGENTE = "4.4-2026-04";

    /** Nulo cuando se arma sin el paso XSD (solo pruebas internas). */
    private final ValidadorXsd validadorXsd;
    private final long tamanoMaximo;

    private Validador(ValidadorXsd validadorXsd, long tamanoMaximo) {
        this.validadorXsd = validadorXsd;
        this.tamanoMaximo = tamanoMaximo;
    }

    /** Copia de este validador que rechaza XML de más de {@code maxBytes} bytes (por defecto 10 MiB). */
    public Validador conTamanoMaximo(long maxBytes) {
        if (maxBytes <= 0) {
            throw new IllegalArgumentException("El tamaño máximo debe ser mayor que cero");
        }
        return new Validador(validadorXsd, maxBytes);
    }

    /** Valida con los esquemas del cargador por defecto ({@link CargadorEsquemas#porDefecto()}). */
    public static Validador porDefecto() {
        return con(CargadorEsquemas.porDefecto());
    }

    /** Valida con los esquemas de un cargador propio, por ejemplo uno con directorio manual de XSD. */
    public static Validador con(CargadorEsquemas cargador) {
        return new Validador(new ValidadorXsd(cargador), LectorSeguro.TAMANO_MAXIMO_POR_DEFECTO);
    }

    /** Sin el paso XSD: para pruebas de los pasos anteriores que no deben depender de la red. */
    static Validador sinXsd() {
        return new Validador(null, LectorSeguro.TAMANO_MAXIMO_POR_DEFECTO);
    }

    public Resultado validar(byte[] xml) {
        long inicio = System.nanoTime();

        Lectura lectura = LectorSeguro.leer(xml, tamanoMaximo);
        if (!lectura.exitosa()) {
            return resultado(null, lectura.hallazgos(), inicio);
        }
        DetectorTipo.Deteccion deteccion = DetectorTipo.detectar(lectura);
        if (deteccion.tipo() == null || validadorXsd == null) {
            return resultado(deteccion.tipo(), deteccion.hallazgos(), inicio);
        }
        List<Hallazgo> hallazgos = new ArrayList<>(deteccion.hallazgos());
        hallazgos.addAll(validadorXsd.validar(lectura, deteccion.tipo()));
        return resultado(deteccion.tipo(), hallazgos, inicio);
    }

    private static Resultado resultado(TipoComprobante tipo, List<Hallazgo> hallazgos, long inicioNanos) {
        boolean valido = hallazgos.stream().noneMatch(h -> h.severidad() == Severidad.ERROR);
        long ms = (System.nanoTime() - inicioNanos) / 1_000_000;
        return new Resultado(valido, tipo, VERSION, CONJUNTO_VIGENTE, hallazgos, ms);
    }
}
