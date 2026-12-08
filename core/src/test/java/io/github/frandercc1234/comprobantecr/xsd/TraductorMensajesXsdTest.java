package io.github.frandercc1234.comprobantecr.xsd;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.resultado.Ubicacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Los mensajes de Xerces cambian con el idioma de la JVM; el traductor se apoya en el identificador
 * cvc-... y en los textos entre comillas, que son iguales en todos los idiomas.
 */
class TraductorMensajesXsdTest {

    private static final Ubicacion UBICACION = new Ubicacion("/Tiquete/Clave", 7, 12);
    private static final String NS = "\"https://ejemplo.invalido/v4.4/x\":";

    private static Hallazgo traducir(String mensaje) {
        return TraductorMensajesXsd.traducir(mensaje, UBICACION);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '~', textBlock = """
            2.4.a inesperado | cvc-complex-type.2.4.a: Invalid content was found starting with element '{"https://ejemplo.invalido/v4.4/x":Foo}'. One of '{"https://ejemplo.invalido/v4.4/x":Clave}' is expected. | cvc-complex-type.2.4.a: Se ha encontrado contenido no válido a partir del elemento '{"https://ejemplo.invalido/v4.4/x":Foo}'. Se esperaba uno de '{"https://ejemplo.invalido/v4.4/x":Clave}'. | El elemento Foo no puede ir en este lugar
            2.4.b faltante | cvc-complex-type.2.4.b: The content of element 'Raiz' is not complete. One of '{"https://ejemplo.invalido/v4.4/x":A, "https://ejemplo.invalido/v4.4/x":B}' is expected. | cvc-complex-type.2.4.b: El contenido del elemento 'Raiz' no está completo. Se esperaba uno de '{"https://ejemplo.invalido/v4.4/x":A, "https://ejemplo.invalido/v4.4/x":B}'. | Al elemento Raiz le falta contenido obligatorio. Lo que sigue en la estructura es uno de estos elementos: A, B.
            2.4.c no declarado | cvc-complex-type.2.4.c: The matching wildcard is strict, but no declaration can be found for element 'Otro'. | cvc-complex-type.2.4.c: El comodín de coincidencia es estricto, pero no se ha encontrado ninguna declaración para el elemento 'Otro'. | El elemento Otro no existe en la estructura 4.4.
            2.4.d sobrante | cvc-complex-type.2.4.d: Invalid content was found starting with element 'Extra'. No child element is expected at this point. | cvc-complex-type.2.4.d: Se ha encontrado contenido no válido a partir del elemento 'Extra'. No se esperaba ningún elemento hijo en este punto. | El elemento Extra sobra
            patrón | cvc-pattern-valid: Value '123' is not facet-valid with respect to pattern '[0-9]{50}' for type 'ClaveType'. | cvc-pattern-valid: El valor '123' no es de faceta válida con respecto al patrón '[0-9]{50}' para el tipo 'ClaveType'. | El valor "123" no tiene el formato que pide la estructura para el tipo ClaveType. Formato esperado: [0-9]{50}.
            largo máximo | cvc-maxLength-valid: Value 'abcd' with length = '4' is not facet-valid with respect to maxLength '3' for type 'T'. | cvc-maxLength-valid: El valor 'abcd' con longitud = '4' no es de faceta válida con respecto a maxLength '3' para el tipo 'T'. | El valor "abcd" tiene un largo de 4 y el máximo permitido es 3.
            largo mínimo | cvc-minLength-valid: Value 'a' with length = '1' is not facet-valid with respect to minLength '3' for type 'T'. | cvc-minLength-valid: El valor 'a' con longitud = '1' no es de faceta válida con respecto a minLength '3' para el tipo 'T'. | El valor "a" tiene un largo de 1 y el mínimo requerido es 3.
            enumeración | cvc-enumeration-valid: Value 'x' is not facet-valid with respect to enumeration '[01, 02]'. It must be a value from the enumeration. | cvc-enumeration-valid: El valor 'x' no es de faceta válida con respecto a la enumeración '[01, 02]'. Debe ser un valor de la enumeración. | El valor "x" no está entre los permitidos. Los permitidos son: [01, 02].
            tipo de dato | cvc-datatype-valid.1.2.1: 'abc' is not a valid value for 'decimal'. | cvc-datatype-valid.1.2.1: 'abc' no es un valor válido para 'decimal'. | El valor "abc" no es un dato válido de tipo decimal.
            valor del elemento | cvc-type.3.1.3: The value 'abc' of element 'Clave' is not valid. | cvc-type.3.1.3: El valor 'abc' del elemento 'Clave' no es válido. | El valor "abc" del elemento Clave no es válido.
            dígitos | cvc-totalDigits-valid: Value '123.456' has 6 total digits, but the number of total digits has been limited to 5. | cvc-totalDigits-valid: El valor '123.456' tiene 6 dígitos en total, pero el número de dígitos se ha limitado a 5. | El valor "123.456" tiene una cantidad total de dígitos de 6 y el máximo permitido es 5.
            decimales | cvc-fractionDigits-valid: Value '1.234' has 3 fraction digits, but the number of fraction digits has been limited to 2. | cvc-fractionDigits-valid: El valor '1.234' tiene 3 dígitos de fracción, pero el número de dígitos de fracción se ha limitado a 2. | El valor "1.234" tiene una cantidad de decimales de 3 y el máximo permitido es 2.
            """)
    void mismoHallazgoEnInglesYEspanol(String caso, String ingles, String espanol, String esperado) {
        Hallazgo enIngles = traducir(ingles);
        Hallazgo enEspanol = traducir(espanol);

        assertThat(enIngles).isEqualTo(enEspanol);
        assertThat(enIngles.reglaId()).isEqualTo("XSD");
        assertThat(enIngles.severidad()).isEqualTo(Severidad.ERROR);
        assertThat(enIngles.ubicacion()).isEqualTo(UBICACION);
        assertThat(enIngles.referencia()).isEqualTo("Esquema XSD oficial 4.4 de Hacienda");
        assertThat(enIngles.mensaje()).contains(esperado);
        assertThat(enIngles.comoCorregir()).isNotBlank();
    }

    @Test
    void patronNoReconocido_dejaElDetalleCrudoEnElHallazgoGenerico() {
        String crudo = "cvc-inventado.9: algo que el traductor no conoce 'x'.";

        Hallazgo h = traducir(crudo);

        assertThat(h.reglaId()).isEqualTo("XSD");
        assertThat(h.mensaje()).contains(crudo);
        assertThat(h.comoCorregir()).isNotBlank();
    }

    @Test
    void mensajeSinIdentificadorONulo_esGenerico() {
        assertThat(traducir("texto libre").mensaje()).contains("texto libre");
        assertThat(traducir(null).reglaId()).isEqualTo("XSD");
    }

    @Test
    void valorConComillaSimple_noRompeYCaeAlGenerico() {
        Hallazgo h = traducir("cvc-pattern-valid: Value 'a'b' is not facet-valid with respect to pattern 'p' for type 'T'.");

        assertThat(h.reglaId()).isEqualTo("XSD");
        assertThat(h.mensaje()).isNotBlank();
    }

    @Test
    void detalleGenerico_seRecortaA300YNoA80() {
        String crudo = "cvc-inventado.9: " + "d".repeat(200);

        assertThat(traducir(crudo).mensaje()).contains(crudo);
        assertThat(traducir("cvc-inventado.9: " + "d".repeat(500)).mensaje()).contains("…");
    }

    @Test
    void valorMuyLargo_seRecorta() {
        String largo = "x".repeat(500);

        Hallazgo h = traducir("cvc-enumeration-valid: Value '" + largo + "' is not facet-valid with respect to enumeration '[a]'.");

        assertThat(h.mensaje()).doesNotContain(largo).contains("…");
    }

    @Test
    void ningunTextoDeLasVariantesTieneComillaSimple() {
        // MessageFormat usa la comilla simple como escape: un texto con comilla simple perdería marcadores.
        for (String variante : new String[] {"faltante", "inesperado", "noDeclarado", "sobrante", "patron",
                "largoMaximo", "largoMinimo", "enumeracion", "tipo", "valorElemento", "digitos", "decimales", "limite"}) {
            assertThat(io.github.frandercc1234.comprobantecr.resultado.Mensajes.texto("XSD." + variante + ".mensaje"))
                    .doesNotContain("'");
        }
    }

    @Test
    void resolver_soloAceptaElImportDeXmldsigYSuDtd() {
        var dtd = CargadorEsquemas.resolver("http://www.w3.org/TR/REC-xml", null,
                "-//W3C//DTD XMLSchema 200102//EN", "http://www.w3.org/2001/XMLSchema.dtd", new byte[0]);
        assertThat(dtd.getCharacterStream()).isNotNull();

        var xmldsig = CargadorEsquemas.resolver("http://www.w3.org/2001/XMLSchema", "http://www.w3.org/2000/09/xmldsig#",
                null, "../../xmldsig-core-schema.xsd", new byte[] {1});
        assertThat(xmldsig.getByteStream()).isNotNull();

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> CargadorEsquemas.resolver(
                        "http://www.w3.org/2001/XMLSchema", "urn:otro", null, "http://evil.invalid/x.xsd", new byte[0]))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("no permitido");
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> CargadorEsquemas.resolver(
                        "http://www.w3.org/2001/XMLSchema", null, null, "file:///etc/passwd", new byte[0]))
                .isInstanceOf(IllegalStateException.class);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '~', textBlock = """
            solo la firma, inglés | true | cvc-complex-type.2.4.b: The content of element 'FacturaElectronica' is not complete. One of '{"http://www.w3.org/2000/09/xmldsig#":Signature}' is expected.
            solo la firma, español | true | cvc-complex-type.2.4.b: El contenido del elemento 'FacturaElectronica' no está completo. Se esperaba uno de '{"http://www.w3.org/2000/09/xmldsig#":Signature}'.
            firma entre opcionales | true | cvc-complex-type.2.4.b: The content of element 'R' is not complete. One of '{"https://ejemplo.invalido/v4.4/x":Otros, "http://www.w3.org/2000/09/xmldsig#":Signature}' is expected.
            falta otro elemento | false | cvc-complex-type.2.4.b: The content of element 'R' is not complete. One of '{"https://ejemplo.invalido/v4.4/x":ResumenFactura}' is expected.
            Signature de otro namespace | false | cvc-complex-type.2.4.b: The content of element 'R' is not complete. One of '{"https://ejemplo.invalido/v4.4/x":Signature}' is expected.
            elemento parecido | false | cvc-complex-type.2.4.b: The content of element 'R' is not complete. One of '{"http://www.w3.org/2000/09/xmldsig#":SignatureValue}' is expected.
            contenido inesperado | false | cvc-complex-type.2.4.a: Invalid content was found starting with element '{"x":Foo}'. One of '{"http://www.w3.org/2000/09/xmldsig#":Signature}' is expected.
            sin identificador | false | The content is not complete: {"http://www.w3.org/2000/09/xmldsig#":Signature}
            """)
    void reconoceLaFirmaFaltantePorElElementoEsperado(String caso, boolean esperado, String mensaje) {
        assertThat(TraductorMensajesXsd.esFirmaFaltante(mensaje)).isEqualTo(esperado);
    }
}
