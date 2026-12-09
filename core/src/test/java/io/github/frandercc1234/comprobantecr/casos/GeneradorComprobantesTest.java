package io.github.frandercc1234.comprobantecr.casos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.frandercc1234.comprobantecr.Firmador;
import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Pruebas del generador de comprobantes sintéticos y de las mutaciones. Los XSD reales se descargan una
 * vez a ~/.comprobante-cr/xsd/ (ver EsquemasRealesTest).
 *
 * <p>Para regenerar los XML de {@code casos/validos/} después de cambiar el generador:
 * {@code mvn -pl core test -Dtest=GeneradorComprobantesTest -Dcasos.regenerar=true}.
 */
class GeneradorComprobantesTest {

    private static final Validador VALIDADOR = Validador.porDefecto();
    private static final Path CASOS_VALIDOS = Path.of("src", "test", "resources", "casos", "validos");

    private static String nombreArchivo(TipoComprobante tipo) {
        return switch (tipo) {
            case FACTURA -> "factura.xml";
            case NOTA_DEBITO -> "nota-debito.xml";
            case NOTA_CREDITO -> "nota-credito.xml";
            case TIQUETE -> "tiquete.xml";
        };
    }

    private static GeneradorComprobantes caso(TipoComprobante tipo) {
        return GeneradorComprobantes.de(tipo)
                .semilla(GeneradorComprobantes.SEMILLA_CASOS)
                .lineas(GeneradorComprobantes.LINEAS_CASOS);
    }

    // ---------------------------------------------------------------- XSD

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void cadaTipoGeneradoPasaElXsdSinHallazgos(TipoComprobante tipo) {
        Resultado r = VALIDADOR.validar(FirmaDePrueba.firmar(GeneradorComprobantes.de(tipo).generarBytes()));

        assertThat(r.hallazgos()).isEmpty();
        assertThat(r.valido()).isTrue();
        assertThat(r.tipo()).isEqualTo(tipo);
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void variasSemillasYCantidadesDeLineasPasanElXsd(TipoComprobante tipo) {
        for (long semilla : new long[] {0, 1, 27, 28, -5, Long.MAX_VALUE, Long.MIN_VALUE}) {
            for (int lineas : new int[] {1, 2, 50}) {
                Resultado r = VALIDADOR.validar(FirmaDePrueba.firmar(GeneradorComprobantes.de(tipo).semilla(semilla).lineas(lineas).generarBytes()));
                assertThat(r.hallazgos()).as("%s semilla %d con %d lineas", tipo, semilla, lineas).isEmpty();
            }
        }
    }

    @Test
    void elGeneradorRechazaCantidadesDeLineasFueraDelXsd() {
        assertThatThrownBy(() -> GeneradorComprobantes.factura().lineas(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GeneradorComprobantes.factura().lineas(1001)).isInstanceOf(IllegalArgumentException.class);
    }

    // ---------------------------------------------------------------- determinismo

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void mismaSemillaDaElMismoXmlByteAByte(TipoComprobante tipo) {
        byte[] a = GeneradorComprobantes.de(tipo).semilla(7).lineas(4).generarBytes();
        byte[] b = GeneradorComprobantes.de(tipo).semilla(7).lineas(4).generarBytes();

        assertThat(a).isEqualTo(b);
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void semillasDistintasDanClaveConsecutivoYMontosDistintos(TipoComprobante tipo) throws Exception {
        Document a = leer(GeneradorComprobantes.de(tipo).semilla(1).generar());
        Document b = leer(GeneradorComprobantes.de(tipo).semilla(2).generar());

        assertThat(xp(a, "/*/*[local-name()='Clave']")).isNotEqualTo(xp(b, "/*/*[local-name()='Clave']"));
        assertThat(xp(a, "/*/*[local-name()='NumeroConsecutivo']"))
                .isNotEqualTo(xp(b, "/*/*[local-name()='NumeroConsecutivo']"));
        assertThat(xp(a, "//*[local-name()='TotalComprobante']")).isNotEqualTo(xp(b, "//*[local-name()='TotalComprobante']"));
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void elArchivoCommiteadoEsIgualALoQueGeneraLaSemillaFijaYSuFirmaVerifica(TipoComprobante tipo) throws Exception {
        Path archivo = CASOS_VALIDOS.resolve(nombreArchivo(tipo));
        byte[] generado = caso(tipo).generarBytes();
        if (Boolean.getBoolean("casos.regenerar")) {
            FirmaDePrueba.regenerar(archivo, generado);
        }

        byte[] commiteado = Files.readAllBytes(archivo);
        assertThat(FirmaDePrueba.quitarFirma(new String(commiteado, StandardCharsets.UTF_8)))
                .as("%s esta desactualizado: regenerar con -Dcasos.regenerar=true", archivo)
                .isEqualTo(FirmaDePrueba.sinFirmaEsperado(generado));
        assertThat(Firmador.verificar(commiteado).valida()).as("firma de %s", archivo).isTrue();
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void losArchivosCommiteadosPasanElXsd(TipoComprobante tipo) throws Exception {
        Resultado r = VALIDADOR.validar(Files.readAllBytes(CASOS_VALIDOS.resolve(nombreArchivo(tipo))));

        assertThat(r.hallazgos()).isEmpty();
        assertThat(r.tipo()).isEqualTo(tipo);
    }

    // ---------------------------------------------------------------- coherencia interna

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void claveYConsecutivoSonCoherentes(TipoComprobante tipo) throws Exception {
        Document d = leer(caso(tipo).generar());
        String clave = xp(d, "/*/*[local-name()='Clave']");
        String consecutivo = xp(d, "/*/*[local-name()='NumeroConsecutivo']");
        String fecha = xp(d, "/*/*[local-name()='FechaEmision']"); // 2026-05-01T08:00:00-06:00
        String emisor = xp(d, "/*/*[local-name()='Emisor']/*[local-name()='Identificacion']/*[local-name()='Numero']");

        assertThat(clave).matches("\\d{50}");
        assertThat(clave.substring(0, 3)).isEqualTo("506");
        assertThat(clave.substring(3, 9))
                .isEqualTo(fecha.substring(8, 10) + fecha.substring(5, 7) + fecha.substring(2, 4));
        assertThat(clave.substring(9, 21)).isEqualTo("0".repeat(12 - emisor.length()) + emisor);
        assertThat(clave.substring(21, 41)).isEqualTo(consecutivo);
        assertThat(consecutivo.substring(8, 10)).isEqualTo(tipo.codigo());
        assertThat(clave.charAt(41)).isEqualTo('1');
        assertThat(fecha).matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}-06:00");
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void lasLineasYElResumenCuadranCalculadosPorSeparado(TipoComprobante tipo) throws Exception {
        Document d = leer(GeneradorComprobantes.de(tipo).semilla(99).lineas(7).generar());
        NodeList lineas = nodos(d, "//*[local-name()='LineaDetalle']");
        assertThat(lineas.getLength()).isEqualTo(7);

        BigDecimal venta = BigDecimal.ZERO;
        BigDecimal descuentos = BigDecimal.ZERO;
        BigDecimal impuestos = BigDecimal.ZERO;
        BigDecimal totalLineas = BigDecimal.ZERO;
        for (int i = 0; i < lineas.getLength(); i++) {
            Node l = lineas.item(i);
            assertThat(xp(l, "*[local-name()='NumeroLinea']")).isEqualTo(Integer.toString(i + 1));
            BigDecimal cantidad = num(l, "Cantidad");
            BigDecimal precio = num(l, "PrecioUnitario");
            BigDecimal montoTotal = num(l, "MontoTotal");
            BigDecimal descuento = BigDecimal.ZERO;
            NodeList ds = nodos(l, "*[local-name()='Descuento']/*[local-name()='MontoDescuento']");
            for (int j = 0; j < ds.getLength(); j++) {
                descuento = descuento.add(new BigDecimal(ds.item(j).getTextContent()));
            }
            BigDecimal subTotal = num(l, "SubTotal");
            BigDecimal base = num(l, "BaseImponible");
            BigDecimal tarifa = new BigDecimal(xp(l, "*[local-name()='Impuesto']/*[local-name()='Tarifa']"));
            BigDecimal monto = new BigDecimal(xp(l, "*[local-name()='Impuesto']/*[local-name()='Monto']"));
            BigDecimal neto = num(l, "ImpuestoNeto");

            assertThat(montoTotal).isEqualByComparingTo(cantidad.multiply(precio));
            assertThat(subTotal).isEqualByComparingTo(montoTotal.subtract(descuento));
            assertThat(base).isEqualByComparingTo(subTotal);
            assertThat(monto).isEqualByComparingTo(base.multiply(tarifa).movePointLeft(2).setScale(5, RoundingMode.HALF_UP));
            assertThat(neto).isEqualByComparingTo(monto);
            assertThat(num(l, "MontoTotalLinea")).isEqualByComparingTo(subTotal.add(neto));

            venta = venta.add(montoTotal);
            descuentos = descuentos.add(descuento);
            impuestos = impuestos.add(neto);
            totalLineas = totalLineas.add(num(l, "MontoTotalLinea"));
        }

        assertThat(descuentos).isGreaterThan(BigDecimal.ZERO);
        assertThat(resumen(d, "TotalVenta")).isEqualByComparingTo(venta);
        assertThat(resumen(d, "TotalMercanciasGravadas")).isEqualByComparingTo(venta);
        assertThat(resumen(d, "TotalGravado")).isEqualByComparingTo(venta);
        assertThat(resumen(d, "TotalDescuentos")).isEqualByComparingTo(descuentos);
        assertThat(resumen(d, "TotalVentaNeta")).isEqualByComparingTo(venta.subtract(descuentos));
        assertThat(resumen(d, "TotalImpuesto")).isEqualByComparingTo(impuestos);
        assertThat(new BigDecimal(xp(d, "//*[local-name()='TotalDesgloseImpuesto']/*[local-name()='TotalMontoImpuesto']")))
                .isEqualByComparingTo(impuestos);
        assertThat(resumen(d, "TotalComprobante")).isEqualByComparingTo(totalLineas);
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void lasNotasLlevanReferenciaYElTiqueteNoLlevaReceptor(TipoComprobante tipo) throws Exception {
        Document d = leer(caso(tipo).generar());
        boolean esNota = tipo == TipoComprobante.NOTA_DEBITO || tipo == TipoComprobante.NOTA_CREDITO;

        assertThat(nodos(d, "/*/*[local-name()='InformacionReferencia']").getLength()).isEqualTo(esNota ? 1 : 0);
        assertThat(nodos(d, "/*/*[local-name()='Receptor']").getLength())
                .isEqualTo(tipo == TipoComprobante.TIQUETE ? 0 : 1);
        if (esNota) {
            String ref = "/*/*[local-name()='InformacionReferencia']/*[local-name()='";
            String claveReferida = xp(d, ref + "Numero']");
            assertThat(claveReferida).matches("\\d{50}").isNotEqualTo(xp(d, "/*/*[local-name()='Clave']"));
            // La clave referida es de una factura: tipo 01 dentro de su consecutivo.
            assertThat(claveReferida.substring(21, 41).substring(8, 10)).isEqualTo("01");
            assertThat(xp(d, ref + "TipoDocIR']")).isEqualTo("01");
            assertThat(xp(d, ref + "Codigo']")).isEqualTo(tipo == TipoComprobante.NOTA_CREDITO ? "01" : "04");
        }
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void losDatosSonFicticios(TipoComprobante tipo) throws Exception {
        Document d = leer(GeneradorComprobantes.de(tipo).lineas(5).generar());

        NodeList correos = nodos(d, "//*[local-name()='CorreoElectronico']");
        assertThat(correos.getLength()).isPositive();
        for (int i = 0; i < correos.getLength(); i++) {
            assertThat(correos.item(i).getTextContent()).matches(".+@example\\.(com|org)");
        }
        NodeList telefonos = nodos(d, "//*[local-name()='NumTelefono']");
        for (int i = 0; i < telefonos.getLength(); i++) {
            assertThat(telefonos.item(i).getTextContent()).startsWith("1");
        }
        NodeList nombres = nodos(d, "//*[local-name()='Nombre']");
        for (int i = 0; i < nombres.getLength(); i++) {
            assertThat(nombres.item(i).getTextContent()).contains("Ejemplo");
        }
        NodeList numeros = nodos(d, "//*[local-name()='Identificacion']/*[local-name()='Numero']");
        for (int i = 0; i < numeros.getLength(); i++) {
            assertThat(numeros.item(i).getTextContent()).matches("(3101000000|100000000)");
        }
    }

    // ---------------------------------------------------------------- mutaciones

    @Test
    void reemplazarTextoCambiaExactamenteUnNodoYElRestoQuedaIgual() throws Exception {
        String original = caso(TipoComprobante.FACTURA).generar();

        String mutado = Mutaciones.reemplazarTexto(original, "Emisor/Identificacion/Numero", "3101000001");

        Map<String, String> antes = aplanar(original);
        Map<String, String> despues = aplanar(mutado);
        assertThat(despues.keySet()).isEqualTo(antes.keySet());
        assertThat(diferencias(antes, despues)).containsExactly("Emisor[1]/Identificacion[1]/Numero[1]");
        assertThat(despues.get("Emisor[1]/Identificacion[1]/Numero[1]")).endsWith("|3101000001");
        // No recalcula nada: clave y consecutivo siguen como estaban aunque ya no coincidan con el emisor.
        assertThat(despues.get("Clave[1]")).isEqualTo(antes.get("Clave[1]"));
        assertThat(despues.get("NumeroConsecutivo[1]")).isEqualTo(antes.get("NumeroConsecutivo[1]"));
        // Y el texto fuera del nodo es idéntico.
        assertThat(mutado.replace("3101000001", "3101000000")).isEqualTo(original);
    }

    @ParameterizedTest
    @EnumSource(TipoComprobante.class)
    void reemplazarTextoEnUnTotalNoTocaLasLineasNiLaClave(TipoComprobante tipo) throws Exception {
        String original = caso(tipo).generar();

        String mutado = Mutaciones.reemplazarTexto(original, "ResumenFactura/TotalComprobante", "1.00000");

        assertThat(diferencias(aplanar(original), aplanar(mutado))).containsExactly("ResumenFactura[1]/TotalComprobante[1]");
    }

    @Test
    void laRutaConIndiceAlcanzaUnaLineaConcreta() throws Exception {
        String original = caso(TipoComprobante.FACTURA).generar();

        String mutado = Mutaciones.reemplazarTexto(original, "DetalleServicio/LineaDetalle[2]/Cantidad", "9.000");

        assertThat(diferencias(aplanar(original), aplanar(mutado)))
                .containsExactly("DetalleServicio[1]/LineaDetalle[2]/Cantidad[1]");
        assertThat(Mutaciones.leerTexto(mutado, "DetalleServicio/LineaDetalle[2]/Cantidad")).isEqualTo("9.000");
        assertThat(Mutaciones.leerTexto(mutado, "DetalleServicio/LineaDetalle[1]/Cantidad")).isNotEqualTo("9.000");
    }

    @Test
    void eliminarQuitaSoloEseElemento() throws Exception {
        String original = caso(TipoComprobante.FACTURA).generar();

        String mutado = Mutaciones.eliminar(original, "ResumenFactura/TotalVenta");

        Map<String, String> antes = aplanar(original);
        Map<String, String> despues = aplanar(mutado);
        assertThat(despues.keySet()).doesNotContain("ResumenFactura[1]/TotalVenta[1]");
        assertThat(antes.keySet()).containsAll(despues.keySet());
        assertThat(antes.size() - despues.size()).isEqualTo(1);
        assertThat(diferencias(antes, despues)).isEmpty();
    }

    @Test
    void eliminarUnElementoConHijosQuitaSoloSuSubarbol() throws Exception {
        String original = caso(TipoComprobante.NOTA_CREDITO).generar();

        String mutado = Mutaciones.eliminar(original, "InformacionReferencia");

        Map<String, String> antes = aplanar(original);
        Map<String, String> despues = aplanar(mutado);
        List<String> quitados = new ArrayList<>(antes.keySet());
        quitados.removeAll(despues.keySet());
        assertThat(quitados).isNotEmpty().allMatch(k -> k.startsWith("InformacionReferencia[1]"));
        assertThat(diferencias(antes, despues)).isEmpty();
        assertThat(VALIDADOR.validar(FirmaDePrueba.firmar(mutado.getBytes(StandardCharsets.UTF_8))).hallazgos()).isNotEmpty();
    }

    @Test
    void establecerAtributoCambiaUnoExistenteYAgregaUnoNuevo() throws Exception {
        String original = caso(TipoComprobante.FACTURA).generar();

        String cambiado = Mutaciones.establecerAtributo(original, "ds:Signature/ds:SignedInfo/ds:Reference", "URI", "#otro");
        String agregado = Mutaciones.establecerAtributo(original, "Emisor/Nombre", "idioma", "es");
        String vacio = Mutaciones.establecerAtributo(original, "ds:Signature/ds:SignedInfo/ds:CanonicalizationMethod", "x", "1");

        assertThat(diferencias(aplanar(original), aplanar(cambiado)))
                .containsExactly("ds:Signature[1]/ds:SignedInfo[1]/ds:Reference[1]");
        assertThat(diferencias(aplanar(original), aplanar(agregado))).containsExactly("Emisor[1]/Nombre[1]");
        assertThat(diferencias(aplanar(original), aplanar(vacio)))
                .containsExactly("ds:Signature[1]/ds:SignedInfo[1]/ds:CanonicalizationMethod[1]");
        assertThat(cambiado).contains("URI=\"#otro\"").doesNotContain("URI=\"\"");
        assertThat(vacio).contains("x=\"1\"/>");
    }

    @Test
    void reemplazarTextoEscapaLosCaracteresEspeciales() throws Exception {
        String mutado = Mutaciones.reemplazarTexto(caso(TipoComprobante.FACTURA).generar(), "Emisor/Nombre", "A & B <C>");

        assertThat(aplanar(mutado).get("Emisor[1]/Nombre[1]")).endsWith("|A & B <C>");
        assertThat(Mutaciones.leerTexto(mutado, "Emisor/Nombre")).isEqualTo("A & B <C>");
    }

    @Test
    void unaRutaAmbiguaOInexistenteFalla() {
        String xml = caso(TipoComprobante.FACTURA).generar();

        assertThatThrownBy(() -> Mutaciones.reemplazarTexto(xml, "DetalleServicio/LineaDetalle/Cantidad", "1"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("ambigua");
        assertThatThrownBy(() -> Mutaciones.reemplazarTexto(xml, "Emisor/NoExiste", "1"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("No existe");
        assertThatThrownBy(() -> Mutaciones.reemplazarTexto(xml, "DetalleServicio/LineaDetalle[9]/Cantidad", "1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Mutaciones.reemplazarTexto(xml, "Emisor", "texto"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("hijos");
    }

    @Test
    void unaMutacionEstructuralSeDetectaConElMismoValidador() {
        String xml = caso(TipoComprobante.FACTURA).generar();

        Resultado sinClave = VALIDADOR.validar(FirmaDePrueba.firmar(Mutaciones.eliminar(xml, "Clave").getBytes(StandardCharsets.UTF_8)));
        Resultado claveCorta = VALIDADOR.validar(FirmaDePrueba.firmar(Mutaciones.reemplazarTexto(xml, "Clave", "123").getBytes(StandardCharsets.UTF_8)));

        assertThat(sinClave.valido()).isFalse();
        assertThat(claveCorta.valido()).isFalse();
        assertThat(claveCorta.hallazgos()).allMatch(h -> h.reglaId().equals("XSD"));
    }

    // ---------------------------------------------------------------- utilidades

    private static Document leer(String xml) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return f.newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }

    private static String xp(Object nodo, String expresion) throws Exception {
        XPath xpath = XPathFactory.newInstance().newXPath();
        return ((String) xpath.evaluate(expresion, nodo, XPathConstants.STRING)).trim();
    }

    private static NodeList nodos(Object nodo, String expresion) throws Exception {
        return (NodeList) XPathFactory.newInstance().newXPath().evaluate(expresion, nodo, XPathConstants.NODESET);
    }

    private static BigDecimal num(Node linea, String nombre) throws Exception {
        return new BigDecimal(xp(linea, "*[local-name()='" + nombre + "']"));
    }

    private static BigDecimal resumen(Document d, String nombre) throws Exception {
        return new BigDecimal(xp(d, "/*/*[local-name()='ResumenFactura']/*[local-name()='" + nombre + "']"));
    }

    /**
     * Un nodo por elemento: ruta con índice entre hermanos del mismo nombre (sin la raíz) a
     * {@code atributos|texto propio}. Sirve para comparar documentos nodo a nodo.
     */
    private static Map<String, String> aplanar(String xml) throws Exception {
        Map<String, String> salida = new LinkedHashMap<>();
        Element raiz = leer(xml).getDocumentElement();
        salida.put("", descripcion(raiz));
        recorrer(raiz, "", salida);
        salida.remove("");
        return salida;
    }

    private static void recorrer(Element padre, String ruta, Map<String, String> salida) {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (Node n = padre.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e) {
                int indice = conteo.merge(e.getTagName(), 1, Integer::sum);
                String clave = (ruta.isEmpty() ? "" : ruta + "/") + e.getTagName() + "[" + indice + "]";
                salida.put(clave, descripcion(e));
                recorrer(e, clave, salida);
            }
        }
    }

    private static String descripcion(Element e) {
        TreeSet<String> atributos = new TreeSet<>();
        NamedNodeMap mapa = e.getAttributes();
        for (int i = 0; i < mapa.getLength(); i++) {
            atributos.add(mapa.item(i).getNodeName() + "=" + mapa.item(i).getNodeValue());
        }
        StringBuilder texto = new StringBuilder();
        for (Node n = e.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n.getNodeType() == Node.TEXT_NODE) {
                texto.append(n.getNodeValue());
            }
        }
        return String.join(",", atributos) + "|" + texto.toString().strip();
    }

    /** Claves presentes en los dos mapas cuyo valor cambió. */
    private static List<String> diferencias(Map<String, String> antes, Map<String, String> despues) {
        List<String> cambiadas = new ArrayList<>();
        for (Map.Entry<String, String> e : antes.entrySet()) {
            String nuevo = despues.get(e.getKey());
            if (nuevo != null && !nuevo.equals(e.getValue())) {
                cambiadas.add(e.getKey());
            }
        }
        return cambiadas;
    }
}
