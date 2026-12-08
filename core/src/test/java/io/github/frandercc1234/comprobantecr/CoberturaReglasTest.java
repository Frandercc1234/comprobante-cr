package io.github.frandercc1234.comprobantecr;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.casos.FirmaDePrueba;
import io.github.frandercc1234.comprobantecr.reglas.CatalogoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ConjuntoReglas;
import io.github.frandercc1234.comprobantecr.reglas.Origen;
import io.github.frandercc1234.comprobantecr.reglas.Regla;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Ninguna regla del conjunto vigente queda sin demostrar: cada una tiene un XML en
 * {@code casos/invalidos/<ID>.xml} que la dispara, y {@code docs/reglas.md} corresponde al catálogo.
 *
 * <p>Lee los archivos commiteados, no los genera (de eso se encarga {@code CasosInvalidosTest}). Antes de
 * validar con las opciones por defecto, {@link FirmaDePrueba} cambia la firma de relleno por una firma real
 * hecha con un .p12 creado en la corrida; así las reglas {@code FIRMA-*} también corren sobre cada caso y
 * no pueden aparecer. Solo quedan fuera de la exigencia de un archivo por regla: tienen pruebas propias
 * en {@code FirmaTest} y {@code ValidadorFirmaTest}.
 *
 * <p>Para regenerar el documento:
 * {@code mvn -pl core test -Dtest=CoberturaReglasTest -Dreglas.regenerar=true}.
 */
class CoberturaReglasTest {

    private static final Validador VALIDADOR = Validador.porDefecto();
    private static final Path CASOS = Path.of("src", "test", "resources", "casos");
    private static final Path DOCUMENTO = Path.of("..", "docs", "reglas.md");

    static Stream<String> reglas() {
        return ordenadas().stream().map(Regla::id).filter(id -> !id.startsWith("FIRMA-"));
    }

    @Test
    void cadaReglaTieneSuCasoYNoSobraNinguno() throws IOException {
        List<String> casos;
        try (Stream<Path> archivos = Files.list(CASOS.resolve("invalidos"))) {
            casos = archivos.map(p -> p.getFileName().toString()).sorted().toList();
        }

        assertThat(casos)
                .as("casos/invalidos debe tener exactamente un <ID>.xml por regla del conjunto vigente")
                .containsExactlyInAnyOrderElementsOf(reglas().map(id -> id + ".xml").toList());
    }

    @ParameterizedTest
    @MethodSource("reglas")
    void cadaCasoDisparaSuReglaSinOtrosErrores(String reglaId) throws IOException {
        List<Hallazgo> hallazgos = validar(CASOS.resolve("invalidos").resolve(reglaId + ".xml"));

        assertThat(hallazgos).extracting(Hallazgo::reglaId).contains(reglaId);
        assertThat(hallazgos)
                .filteredOn(h -> h.severidad() == Severidad.ERROR && !h.reglaId().equals(reglaId))
                .as("errores ajenos en el caso de %s", reglaId)
                .isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"factura.xml", "nota-debito.xml", "nota-credito.xml", "tiquete.xml"})
    void losValidosNoTienenErrores(String archivo) throws IOException {
        assertThat(validar(CASOS.resolve("validos").resolve(archivo)))
                .filteredOn(h -> h.severidad() == Severidad.ERROR)
                .isEmpty();
    }

    @Test
    void elDocumentoDeReglasEstaAlDia() throws IOException {
        String generado = documento(CatalogoReglas.vigente());
        if (Boolean.getBoolean("reglas.regenerar")) {
            Files.writeString(DOCUMENTO, generado, StandardCharsets.UTF_8);
        }

        assertThat(Files.readString(DOCUMENTO, StandardCharsets.UTF_8))
                .as("docs/reglas.md está desactualizado: regenerar con -Dreglas.regenerar=true")
                .isEqualTo(generado);
    }

    private static List<Hallazgo> validar(Path xml) throws IOException {
        List<Hallazgo> hallazgos = VALIDADOR.validar(FirmaDePrueba.firmar(Files.readAllBytes(xml))).hallazgos();
        // Una regla que lanza sale como advertencia INTERNO-<ID>: aquí también tiene que fallar.
        assertThat(hallazgos).extracting(Hallazgo::reglaId).noneMatch(id -> id.startsWith("INTERNO-"));
        return hallazgos;
    }

    private static List<Regla> ordenadas() {
        return CatalogoReglas.vigente().reglas().stream().sorted(Comparator.comparing(Regla::id)).toList();
    }

    private static String documento(ConjuntoReglas conjunto) {
        List<Regla> reglas = ordenadas();
        StringBuilder md = new StringBuilder("# Catálogo de reglas\n\n")
                .append("Archivo generado desde el código por `CoberturaReglasTest`. No lo edite a mano.\n")
                .append("Conjunto `").append(conjunto.id()).append("`: ").append(reglas.size())
                .append(" reglas. Las fórmulas y las decisiones de interpretación están en ")
                .append("[catalogo-reglas.md](catalogo-reglas.md).\n\n")
                .append("| Regla | Severidad | Qué verifica |\n|---|---|---|\n");
        for (Regla r : reglas) {
            md.append("| [").append(r.id()).append("](#").append(r.id().toLowerCase(java.util.Locale.ROOT))
                    .append(") | ").append(r.severidad()).append(" | ")
                    .append(texto(r, "titulo").replace("|", "\\|")).append(" |\n");
        }
        for (Regla r : reglas) {
            md.append("\n## ").append(r.id()).append("\n\n")
                    .append("**").append(texto(r, "titulo")).append("**\n\n")
                    .append("- Severidad: ").append(r.severidad()).append('\n')
                    .append("- Aplica a: ").append(r.aplicaA().stream()
                            .sorted().map(TipoComprobante::codigo).collect(Collectors.joining(", "))).append('\n')
                    .append("- Origen: ").append(r.origen() == Origen.ANEXO ? "Anexo" : "criterio propio").append('\n')
                    .append("- Referencia: ").append(r.referencia()).append("\n\n")
                    .append(texto(r, "descripcion")).append("\n\n")
                    .append("Cómo corregir: ").append(texto(r, "comoCorregir")).append('\n');
        }
        return md.toString();
    }

    /** Texto de la regla, sin que un nombre de elemento entre {@code <>} se lea como HTML. */
    private static String texto(Regla regla, String sufijo) {
        return Mensajes.texto(regla.id() + "." + sufijo).replace("<", "&lt;");
    }
}
