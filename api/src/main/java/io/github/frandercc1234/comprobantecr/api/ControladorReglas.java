package io.github.frandercc1234.comprobantecr.api;

import io.github.frandercc1234.comprobantecr.reglas.CatalogoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ConjuntoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ExportadorCatalogo;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code GET /v1/reglas} (el mismo JSON que {@code reglas.json}, generado por {@link ExportadorCatalogo}) y
 * {@code GET /v1/conjuntos}. Los catálogos se arman una vez al arrancar.
 */
@RestController
final class ControladorReglas {

    /** Elemento de {@code GET /v1/conjuntos}. */
    record Conjunto(String id, boolean vigente, String fecha) {}

    private final Map<String, byte[]> catalogos = CatalogoReglas.conjuntos().stream().collect(Collectors.toUnmodifiableMap(
            ConjuntoReglas::id, c -> ExportadorCatalogo.exportar(c).getBytes(StandardCharsets.UTF_8)));

    private final List<Conjunto> conjuntos = CatalogoReglas.conjuntos().stream()
            .map(c -> new Conjunto(c.id(), c.vigente(), c.fecha().toString()))
            .toList();

    @GetMapping(path = "/v1/reglas", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<byte[]> reglas(HttpServletRequest solicitud) {
        String id = ControladorValidacion.conjuntoPedido(solicitud);
        return ResponseEntity.ok().contentType(new MediaType(MediaType.APPLICATION_JSON, StandardCharsets.UTF_8))
                .body(catalogos.get(id));
    }

    @GetMapping(path = "/v1/conjuntos", produces = MediaType.APPLICATION_JSON_VALUE)
    List<Conjunto> conjuntos() {
        return conjuntos;
    }
}
