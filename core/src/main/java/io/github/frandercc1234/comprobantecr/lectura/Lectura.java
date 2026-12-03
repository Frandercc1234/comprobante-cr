package io.github.frandercc1234.comprobantecr.lectura;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import java.util.List;
import org.w3c.dom.Document;

/**
 * Resultado de leer un XML: o hay documento, o hay hallazgos que explican por qué no.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 */
public record Lectura(Document documento, MapaLineas mapa, List<Hallazgo> hallazgos) {

    public boolean exitosa() {
        return documento != null;
    }
}
