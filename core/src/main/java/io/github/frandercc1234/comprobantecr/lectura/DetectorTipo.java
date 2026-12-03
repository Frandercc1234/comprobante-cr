package io.github.frandercc1234.comprobantecr.lectura;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.w3c.dom.Element;

/**
 * Identifica el tipo de comprobante por el nombre local y el namespace del elemento raíz.
 *
 * <p>Clase interna: puede cambiar sin aviso.
 */
public final class DetectorTipo {

    static final String REFERENCIA = "Anexos y Estructuras 4.4, Anexo 1, Nota 2";

    /** Tipo detectado, o la lista con el hallazgo TIPO-NO-SOPORTADO cuando no lo hay. */
    public record Deteccion(TipoComprobante tipo, List<Hallazgo> hallazgos) {}

    private DetectorTipo() {}

    public static Deteccion detectar(Lectura lectura) {
        Element raiz = lectura.documento().getDocumentElement();
        String local = raiz.getLocalName() != null ? raiz.getLocalName() : raiz.getNodeName();
        String namespace = raiz.getNamespaceURI();

        Optional<TipoComprobante> tipo = TipoComprobante.desde(local, namespace);
        if (tipo.isPresent()) {
            return new Deteccion(tipo.get(), List.of());
        }
        String encontrado = "{" + (namespace == null ? "" : namespace) + "}" + local;
        String esperados = Arrays.stream(TipoComprobante.values())
                .map(t -> t.elementoRaiz())
                .collect(Collectors.joining(", "));
        Hallazgo h = Mensajes.hallazgo("TIPO-NO-SOPORTADO", Severidad.ERROR,
                lectura.mapa().ubicacion(raiz), REFERENCIA, encontrado, esperados);
        return new Deteccion(null, List.of(h));
    }
}
