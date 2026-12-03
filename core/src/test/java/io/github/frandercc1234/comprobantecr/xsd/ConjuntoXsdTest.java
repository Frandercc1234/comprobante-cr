package io.github.frandercc1234.comprobantecr.xsd;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.xsd.ConjuntoXsd.ArchivoXsd;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ConjuntoXsdTest {

    /** El directorio de trabajo de Surefire es core/. */
    private static final Path FUENTES = Path.of("..", "docs", "fuentes.md");

    /** Filas de tablas de fuentes.md cuya URL es un .xsd: {@code | ... | `https://...xsd` | ... | `<sha256>` |}. */
    private static final Pattern FILA = Pattern.compile("`(https://[^`]+\\.xsd)`.*`([0-9a-f]{64})`");

    private static Map<String, String> hashesDeFuentes() throws IOException {
        assertThat(FUENTES).as("docs/fuentes.md").exists();
        Map<String, String> hashes = new HashMap<>();
        for (String linea : Files.readAllLines(FUENTES, StandardCharsets.UTF_8)) {
            if (!linea.startsWith("|")) {
                continue;
            }
            Matcher m = FILA.matcher(linea);
            if (m.find()) {
                hashes.put(m.group(1), m.group(2));
            }
        }
        return hashes;
    }

    @Test
    void urlsYHashesDelRecurso_coincidenConLaTablaDeFuentes() throws IOException {
        Map<String, String> fuentes = hashesDeFuentes();
        ConjuntoXsd conjunto = ConjuntoXsd.cargar(ConjuntoXsd.ID_VIGENTE);
        List<ArchivoXsd> archivos = Stream.concat(conjunto.porTipo().values().stream(), Stream.of(conjunto.xmldsig()))
                .toList();

        assertThat(archivos).hasSize(5);
        for (ArchivoXsd a : archivos) {
            assertThat(fuentes).as("fuentes.md debe listar " + a.url()).containsKey(a.url());
            assertThat(a.sha256()).as("SHA-256 de " + a.nombre()).isEqualTo(fuentes.get(a.url()));
            assertThat(a.url()).startsWith("https://").endsWith("/" + a.nombre());
        }
        assertThat(fuentes).as("la tabla no debe tener XSD que el conjunto ignora")
                .hasSize(archivos.size());
    }

    @Test
    void elConjuntoVigente_coincideConElDeLaFachadaYConFuentes() throws IOException {
        assertThat(ConjuntoXsd.ID_VIGENTE).isEqualTo(Validador.CONJUNTO_VIGENTE);
        assertThat(Files.readString(FUENTES, StandardCharsets.UTF_8)).contains("`" + ConjuntoXsd.ID_VIGENTE + "`");
    }

    @Test
    void conjuntoInexistente_esError() {
        assertThatThrownBy(() -> ConjuntoXsd.cargar("0.0-1999-01")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ningunXsdNiPdfDentroDelModulo() throws IOException {
        try (Stream<Path> archivos = Files.walk(Path.of("src"))) {
            assertThat(archivos.map(p -> p.getFileName().toString().toLowerCase())
                    .filter(n -> n.endsWith(".xsd") || n.endsWith(".pdf")))
                    .as("los documentos de Hacienda no se redistribuyen (ADR 0002)")
                    .isEmpty();
        }
    }
}
