package io.github.frandercc1234.comprobantecr.lectura;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import java.util.List;
import org.w3c.dom.Document;

/**
 * Resultado de leer un XML: o hay documento, o hay hallazgos que explican por qué no.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 *
 * @param codificacion codificación con que se decodificó el documento (por ejemplo UTF-8), o nula si la
 *                     lectura falló o el lector no la informó
 */
public record Lectura(Document documento, MapaLineas mapa, List<Hallazgo> hallazgos, String codificacion) {

    public Lectura(Document documento, MapaLineas mapa, List<Hallazgo> hallazgos) {
        this(documento, mapa, hallazgos, null);
    }

    public boolean exitosa() {
        return documento != null;
    }
}
