package io.github.frandercc1234.comprobantecr.casos;

import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.Random;

/**
 * Arma comprobantes 4.4 sintéticos y válidos contra el XSD para los tipos 01, 02, 03 y 04.
 *
 * <p>Es determinista: la misma semilla y la misma cantidad de líneas dan el mismo XML byte a byte. No lee
 * el reloj ni usa azar sin semilla. Todos los datos son ficticios: identificaciones inventadas, nombres
 * de ejemplo y correos en dominios reservados (RFC 2606).
 *
 * <p><b>La firma es de relleno.</b> Los XSD exigen un {@code ds:Signature}; el que se incluye tiene la
 * estructura mínima que el esquema acepta y valores ficticios (base64 de ceros). No verifica contra nada:
 * la firma real es el paso 10 y usa un .p12 generado en la prueba.
 */
public final class GeneradorComprobantes {

    /** Semilla de los XML de {@code casos/validos/}. */
    public static final long SEMILLA_CASOS = 20260501L;
    /** Cantidad de líneas de los XML de {@code casos/validos/}. */
    public static final int LINEAS_CASOS = 3;

    // Cédula jurídica ficticia (10 dígitos) y cédula física ficticia (9 dígitos).
    private static final String IDENTIFICACION_EMISOR = "3101000000";
    private static final String IDENTIFICACION_RECEPTOR = "100000000";
    private static final String PROVEEDOR_SISTEMAS = "3102000000";
    private static final String CODIGO_ACTIVIDAD = "471101";
    private static final String CABYS_EJEMPLO = "1234567890123";
    private static final String SUCURSAL = "001";
    private static final String TERMINAL = "00001";
    /** Situación 1: comprobante normal (Anexo 4.4, nota 3). */
    private static final String SITUACION_NORMAL = "1";
    /** Código de tarifa IVA 08: tarifa general 13 % (Anexo 4.4, nota 8.1). */
    private static final String CODIGO_TARIFA_GENERAL = "08";
    private static final BigDecimal TARIFA_GENERAL = new BigDecimal("13.00");
    private static final BigDecimal PORCENTAJE_DESCUENTO = new BigDecimal("0.10");
    private static final int DECIMALES_DINERO = 5;
    private static final String ZONA = "-06:00";
    private static final String NAMESPACE_DS = "http://www.w3.org/2000/09/xmldsig#";
    /** SHA-256 en base64 de 32 bytes en cero: valor ficticio. */
    private static final String DIGEST_FICTICIO = "A".repeat(43) + "=";

    private final TipoComprobante tipo;
    private long semilla = SEMILLA_CASOS;
    private int lineas = LINEAS_CASOS;

    private GeneradorComprobantes(TipoComprobante tipo) {
        this.tipo = tipo;
    }

    public static GeneradorComprobantes de(TipoComprobante tipo) {
        return new GeneradorComprobantes(tipo);
    }

    public static GeneradorComprobantes factura() { return de(TipoComprobante.FACTURA); }

    public static GeneradorComprobantes notaDebito() { return de(TipoComprobante.NOTA_DEBITO); }

    public static GeneradorComprobantes notaCredito() { return de(TipoComprobante.NOTA_CREDITO); }

    public static GeneradorComprobantes tiquete() { return de(TipoComprobante.TIQUETE); }

    public GeneradorComprobantes semilla(long semilla) {
        this.semilla = semilla;
        return this;
    }

    /** Entre 1 y 1000 líneas de detalle (el máximo del XSD). */
    public GeneradorComprobantes lineas(int lineas) {
        if (lineas < 1 || lineas > 1000) {
            throw new IllegalArgumentException("Las líneas deben estar entre 1 y 1000: " + lineas);
        }
        this.lineas = lineas;
        return this;
    }

    public byte[] generarBytes() {
        return generar().getBytes(StandardCharsets.UTF_8);
    }

    public String generar() {
        Random azar = new Random(semilla);
        LocalDate fecha = LocalDate.of(2026, 5, 1).plusDays(Math.floorMod(semilla, 28L));
        String hora = String.format(Locale.ROOT, "%02d:%02d:%02d", 8 + azar.nextInt(10), azar.nextInt(60), azar.nextInt(60));
        String codigoSeguridad = String.format(Locale.ROOT, "%08d", azar.nextInt(100_000_000));
        String numero = String.format(Locale.ROOT, "%010d", Math.floorMod(semilla, 1_000_000L) + 1);

        String consecutivo = consecutivo(tipo, numero);
        String clave = clave(fecha, consecutivo, codigoSeguridad);

        Lineas detalle = new Lineas(lineas, azar);

        Xml x = new Xml();
        x.abrir(tipo.elementoRaiz(), "xmlns=\"" + tipo.namespace() + "\"");
        x.texto("Clave", clave);
        x.texto("ProveedorSistemas", PROVEEDOR_SISTEMAS);
        x.texto("CodigoActividadEmisor", CODIGO_ACTIVIDAD);
        x.texto("NumeroConsecutivo", consecutivo);
        x.texto("FechaEmision", fechaHora(fecha, hora));
        emisor(x);
        if (tipo != TipoComprobante.TIQUETE) {
            receptor(x);
        }
        x.texto("CondicionVenta", "01");
        x.abrir("DetalleServicio");
        detalle.escribir(x);
        x.cerrar();
        resumen(x, detalle);
        if (tipo == TipoComprobante.NOTA_DEBITO || tipo == TipoComprobante.NOTA_CREDITO) {
            referencia(x, fecha, hora, numero, codigoSeguridad);
        }
        firmaDeRelleno(x);
        x.cerrar();
        return x.toString();
    }

    private static String consecutivo(TipoComprobante tipo, String numero) {
        return SUCURSAL + TERMINAL + tipo.codigo() + numero;
    }

    /** País 506, día, mes y año de dos cifras, identificación del emisor en 12, consecutivo, situación, seguridad. */
    private static String clave(LocalDate fecha, String consecutivo, String codigoSeguridad) {
        return "506"
                + String.format(Locale.ROOT, "%02d%02d%02d", fecha.getDayOfMonth(), fecha.getMonthValue(), fecha.getYear() % 100)
                + "0".repeat(12 - IDENTIFICACION_EMISOR.length()) + IDENTIFICACION_EMISOR
                + consecutivo
                + SITUACION_NORMAL
                + codigoSeguridad;
    }

    private static String fechaHora(LocalDate fecha, String hora) {
        return fecha + "T" + hora + ZONA;
    }

    private static void emisor(Xml x) {
        x.abrir("Emisor");
        x.texto("Nombre", "Empresa Ejemplo S.A.");
        x.abrir("Identificacion");
        x.texto("Tipo", "02");
        x.texto("Numero", IDENTIFICACION_EMISOR);
        x.cerrar();
        x.texto("NombreComercial", "Comercio Ejemplo");
        x.abrir("Ubicacion");
        x.texto("Provincia", "1");
        x.texto("Canton", "01");
        x.texto("Distrito", "01");
        x.texto("OtrasSenas", "Direccion ficticia de ejemplo");
        x.cerrar();
        x.abrir("Telefono");
        x.texto("CodigoPais", "506");
        x.texto("NumTelefono", "10000000");
        x.cerrar();
        x.texto("CorreoElectronico", "facturacion@example.com");
        x.cerrar();
    }

    private static void receptor(Xml x) {
        x.abrir("Receptor");
        x.texto("Nombre", "Persona Ejemplo");
        x.abrir("Identificacion");
        x.texto("Tipo", "01");
        x.texto("Numero", IDENTIFICACION_RECEPTOR);
        x.cerrar();
        x.texto("CorreoElectronico", "persona@example.org");
        x.cerrar();
    }

    private void resumen(Xml x, Lineas d) {
        BigDecimal ventaNeta = d.totalVenta.subtract(d.totalDescuentos);
        x.abrir("ResumenFactura");
        x.abrir("CodigoTipoMoneda");
        x.texto("CodigoMoneda", "CRC");
        x.texto("TipoCambio", dinero(BigDecimal.ONE));
        x.cerrar();
        x.texto("TotalMercanciasGravadas", dinero(d.totalVenta));
        x.texto("TotalGravado", dinero(d.totalVenta));
        x.texto("TotalVenta", dinero(d.totalVenta));
        x.texto("TotalDescuentos", dinero(d.totalDescuentos));
        x.texto("TotalVentaNeta", dinero(ventaNeta));
        x.abrir("TotalDesgloseImpuesto");
        x.texto("Codigo", "01");
        x.texto("CodigoTarifaIVA", CODIGO_TARIFA_GENERAL);
        x.texto("TotalMontoImpuesto", dinero(d.totalImpuesto));
        x.cerrar();
        x.texto("TotalImpuesto", dinero(d.totalImpuesto));
        x.abrir("MedioPago");
        x.texto("TipoMedioPago", "01");
        x.texto("TotalMedioPago", dinero(ventaNeta.add(d.totalImpuesto)));
        x.cerrar();
        x.texto("TotalComprobante", dinero(ventaNeta.add(d.totalImpuesto)));
        x.cerrar();
    }

    /** Nota de débito o crédito: referencia a una factura del día anterior del mismo emisor. */
    private void referencia(Xml x, LocalDate fecha, String hora, String numero, String codigoSeguridad) {
        LocalDate fechaFactura = fecha.minusDays(1);
        String claveFactura = clave(fechaFactura, consecutivo(TipoComprobante.FACTURA, numero), codigoSeguridad);
        x.abrir("InformacionReferencia");
        x.texto("TipoDocIR", TipoComprobante.FACTURA.codigo());
        x.texto("Numero", claveFactura);
        x.texto("FechaEmisionIR", fechaHora(fechaFactura, hora));
        // Código de referencia (Anexo 4.4, nota 9): 01 anula el documento, 04 hace referencia a otro documento.
        x.texto("Codigo", tipo == TipoComprobante.NOTA_CREDITO ? "01" : "04");
        x.texto("Razon", "Referencia de ejemplo");
        x.cerrar();
    }

    /** Estructura mínima que acepta el XSD, con valores ficticios. No es una firma real. */
    private static void firmaDeRelleno(Xml x) {
        x.comentario("Firma ficticia de relleno: el XSD la exige. No verifica contra ninguna llave.");
        x.abrir("ds:Signature", "xmlns:ds=\"" + NAMESPACE_DS + "\"");
        x.abrir("ds:SignedInfo");
        x.vacio("ds:CanonicalizationMethod", "Algorithm=\"http://www.w3.org/TR/2001/REC-xml-c14n-20010315\"");
        x.vacio("ds:SignatureMethod", "Algorithm=\"http://www.w3.org/2001/04/xmldsig-more#rsa-sha256\"");
        x.abrir("ds:Reference", "URI=\"\"");
        x.vacio("ds:DigestMethod", "Algorithm=\"http://www.w3.org/2001/04/xmlenc#sha256\"");
        x.texto("ds:DigestValue", DIGEST_FICTICIO);
        x.cerrar();
        x.cerrar();
        x.texto("ds:SignatureValue", "A".repeat(342) + "==");
        x.cerrar();
    }

    private static String dinero(BigDecimal valor) {
        return valor.setScale(DECIMALES_DINERO, RoundingMode.HALF_UP).toPlainString();
    }

    /** Líneas de detalle con sus totales. La segunda línea (si existe) lleva un descuento del 10 %. */
    private static final class Lineas {
        private final int cantidad;
        private final long[] unidades;
        private final long[] precios;
        BigDecimal totalVenta = BigDecimal.ZERO;
        BigDecimal totalDescuentos = BigDecimal.ZERO;
        BigDecimal totalImpuesto = BigDecimal.ZERO;

        Lineas(int cantidad, Random azar) {
            this.cantidad = cantidad;
            this.unidades = new long[cantidad];
            this.precios = new long[cantidad];
            for (int i = 0; i < cantidad; i++) {
                unidades[i] = 1 + azar.nextInt(5);
                precios[i] = 1000 + azar.nextInt(90_000);
            }
        }

        void escribir(Xml x) {
            for (int i = 0; i < cantidad; i++) {
                BigDecimal unidadesLinea = BigDecimal.valueOf(unidades[i]);
                BigDecimal precio = BigDecimal.valueOf(precios[i]).setScale(DECIMALES_DINERO, RoundingMode.HALF_UP);
                BigDecimal montoTotal = (unidadesLinea.multiply(precio)).setScale(DECIMALES_DINERO, RoundingMode.HALF_UP);
                boolean conDescuento = i == 1;
                BigDecimal descuento = conDescuento
                        ? montoTotal.multiply(PORCENTAJE_DESCUENTO).setScale(DECIMALES_DINERO, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                BigDecimal subTotal = montoTotal.subtract(descuento);
                BigDecimal impuesto = subTotal.multiply(TARIFA_GENERAL).movePointLeft(2)
                        .setScale(DECIMALES_DINERO, RoundingMode.HALF_UP);

                x.abrir("LineaDetalle");
                x.texto("NumeroLinea", Integer.toString(i + 1));
                x.texto("CodigoCABYS", CABYS_EJEMPLO);
                x.texto("Cantidad", unidadesLinea.setScale(3).toPlainString());
                x.texto("UnidadMedida", "Unid");
                x.texto("Detalle", "Producto de ejemplo " + (i + 1));
                x.texto("PrecioUnitario", dinero(precio));
                x.texto("MontoTotal", dinero(montoTotal));
                if (conDescuento) {
                    x.abrir("Descuento");
                    x.texto("MontoDescuento", dinero(descuento));
                    // Código de descuento 06: promocional (Anexo 4.4, nota 20).
                    x.texto("CodigoDescuento", "06");
                    x.cerrar();
                }
                x.texto("SubTotal", dinero(subTotal));
                x.texto("BaseImponible", dinero(subTotal));
                x.abrir("Impuesto");
                x.texto("Codigo", "01");
                x.texto("CodigoTarifaIVA", CODIGO_TARIFA_GENERAL);
                x.texto("Tarifa", TARIFA_GENERAL.toPlainString());
                x.texto("Monto", dinero(impuesto));
                x.cerrar();
                x.texto("ImpuestoAsumidoEmisorFabrica", dinero(BigDecimal.ZERO));
                x.texto("ImpuestoNeto", dinero(impuesto));
                x.texto("MontoTotalLinea", dinero(subTotal.add(impuesto)));
                x.cerrar();

                totalVenta = totalVenta.add(montoTotal);
                totalDescuentos = totalDescuentos.add(descuento);
                totalImpuesto = totalImpuesto.add(impuesto);
            }
        }
    }

    /** Escritor mínimo: un elemento por línea, sangría de dos espacios, LF. */
    private static final class Xml {
        private final StringBuilder sb = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        private final ArrayDeque<String> abiertos = new ArrayDeque<>();

        void abrir(String nombre) { abrir(nombre, ""); }

        void abrir(String nombre, String atributos) {
            sangria();
            sb.append('<').append(nombre).append(atributos.isEmpty() ? "" : " " + atributos).append(">\n");
            abiertos.push(nombre);
        }

        void cerrar() {
            String nombre = abiertos.pop();
            sangria();
            sb.append("</").append(nombre).append(">\n");
        }

        void texto(String nombre, String valor) {
            sangria();
            sb.append('<').append(nombre).append('>').append(escapar(valor)).append("</").append(nombre).append(">\n");
        }

        void vacio(String nombre, String atributos) {
            sangria();
            sb.append('<').append(nombre).append(' ').append(atributos).append("/>\n");
        }

        void comentario(String texto) {
            sangria();
            sb.append("<!-- ").append(texto).append(" -->\n");
        }

        private void sangria() {
            sb.append("  ".repeat(abiertos.size()));
        }

        private static String escapar(String s) {
            return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }

        @Override
        public String toString() {
            return sb.toString();
        }
    }
}
