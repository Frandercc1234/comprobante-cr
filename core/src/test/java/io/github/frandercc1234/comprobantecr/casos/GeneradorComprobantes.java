package io.github.frandercc1234.comprobantecr.casos;

import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Arma comprobantes 4.4 sintéticos y válidos contra el XSD para los tipos 01, 02, 03 y 04.
 *
 * <p>Es determinista: la misma semilla y la misma cantidad de líneas dan el mismo XML byte a byte. No lee
 * el reloj ni usa azar sin semilla. Todos los datos son ficticios: identificaciones inventadas, nombres
 * de ejemplo y correos en dominios reservados (RFC 2606).
 *
 * <p>Por defecto las líneas son al azar, en colones y al IVA general. Con {@link #detalle} se arman otros
 * casos (exoneración, impuestos específicos, surtido...) y el resumen se calcula a partir de ellas.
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
    private static final String SUCURSAL = "001";
    private static final String TERMINAL = "00001";
    /** Situación 1: comprobante normal (Anexo 4.4, nota 3). */
    private static final String SITUACION_NORMAL = "1";
    private static final BigDecimal PORCENTAJE_DESCUENTO = new BigDecimal("0.10");
    private static final int DECIMALES_DINERO = 5;
    private static final String ZONA = "-06:00";
    private static final String NAMESPACE_DS = "http://www.w3.org/2000/09/xmldsig#";
    /** SHA-256 en base64 de 32 bytes en cero: valor ficticio. */
    private static final String DIGEST_FICTICIO = "A".repeat(43) + "=";

    private final TipoComprobante tipo;
    private long semilla = SEMILLA_CASOS;
    private int lineas = LINEAS_CASOS;
    private List<LineaCaso> detalle;
    private String moneda = "CRC";
    private BigDecimal tipoCambio = BigDecimal.ONE;
    private final List<BigDecimal> cargos = new ArrayList<>();
    private BigDecimal ivaDevuelto;
    private BigDecimal montoSegundoMedio;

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

    /** Usa estas líneas en lugar de las generadas al azar. */
    public GeneradorComprobantes detalle(LineaCaso... lineasDeDetalle) {
        this.detalle = List.of(lineasDeDetalle);
        return this;
    }

    public GeneradorComprobantes moneda(String codigo, String cambio) {
        this.moneda = codigo;
        this.tipoCambio = new BigDecimal(cambio);
        return this;
    }

    /** Agrega un nodo OtrosCargos con ese monto. */
    public GeneradorComprobantes cargo(String monto) {
        cargos.add(new BigDecimal(monto));
        return this;
    }

    public GeneradorComprobantes ivaDevuelto(String monto) {
        this.ivaDevuelto = new BigDecimal(monto);
        return this;
    }

    /** Dos medios de pago: este monto con tarjeta y el resto en efectivo. */
    public GeneradorComprobantes conTarjeta(String monto) {
        this.montoSegundoMedio = new BigDecimal(monto);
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

        List<Calculada> calculadas = new ArrayList<>();
        for (LineaCaso linea : detalle != null ? detalle : alAzar(azar)) {
            calculadas.add(new Calculada(linea));
        }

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
        for (int i = 0; i < calculadas.size(); i++) {
            calculadas.get(i).escribir(x, i + 1);
        }
        x.cerrar();
        for (BigDecimal cargo : cargos) {
            x.abrir("OtrosCargos");
            x.texto("TipoDocumentoOC", "06");
            x.texto("Detalle", "Cargo de ejemplo");
            x.texto("MontoCargo", dinero(cargo));
            x.cerrar();
        }
        resumen(x, calculadas);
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

    /** La segunda línea (si existe) lleva un descuento del 10 %. */
    private List<LineaCaso> alAzar(Random azar) {
        List<LineaCaso> generadas = new ArrayList<>();
        for (int i = 0; i < lineas; i++) {
            long unidades = 1 + azar.nextInt(5);
            long precio = 1000 + azar.nextInt(90_000);
            LineaCaso linea = LineaCaso.de(Long.toString(unidades), Long.toString(precio));
            if (i == 1) {
                BigDecimal descuento = BigDecimal.valueOf(unidades * precio).multiply(PORCENTAJE_DESCUENTO);
                // Código de descuento 06: promocional (Anexo 4.4, nota 20).
                linea.descuento(dinero(descuento), "06");
            }
            generadas.add(linea);
        }
        return generadas;
    }

    /** Totales por categoría, en el orden de los elementos del resumen. */
    private static final String[][] CATEGORIAS = {
            {"TotalServGravados", "TotalServExentos", "TotalServExonerado", "TotalServNoSujeto"},
            {"TotalMercanciasGravadas", "TotalMercanciasExentas", "TotalMercExonerada", "TotalMercNoSujeta"}};
    private static final String[] GENERALES = {"TotalGravado", "TotalExento", "TotalExonerado", "TotalNoSujeto"};
    private static final int GRAVADO = 0;
    private static final int EXENTO = 1;
    private static final int EXONERADO = 2;
    private static final int NO_SUJETO = 3;

    private void resumen(Xml x, List<Calculada> calculadas) {
        BigDecimal[][] categorias = new BigDecimal[2][4];
        for (BigDecimal[] fila : categorias) {
            java.util.Arrays.fill(fila, BigDecimal.ZERO);
        }
        Map<List<String>, BigDecimal> desglose = new LinkedHashMap<>();
        BigDecimal descuentos = BigDecimal.ZERO;
        BigDecimal impuesto = BigDecimal.ZERO;
        BigDecimal asumido = BigDecimal.ZERO;
        for (Calculada c : calculadas) {
            int clase = c.linea.cabys.charAt(0) >= '5' ? 0 : 1;
            int categoria = c.categoria();
            if (!(categoria == GRAVADO && "02".equals(c.linea.ivaCobradoFabrica))) {
                BigDecimal exonerada = c.parteExonerada();
                categorias[clase][categoria] = categorias[clase][categoria].add(c.montoTotal.subtract(exonerada));
                categorias[clase][EXONERADO] = categorias[clase][EXONERADO].add(exonerada);
            }
            c.desglosar(desglose);
            descuentos = descuentos.add(c.descuentos);
            impuesto = impuesto.add(c.neto);
            asumido = asumido.add(c.asumido);
        }

        x.abrir("ResumenFactura");
        x.abrir("CodigoTipoMoneda");
        x.texto("CodigoMoneda", moneda);
        x.texto("TipoCambio", dinero(tipoCambio));
        x.cerrar();
        BigDecimal venta = BigDecimal.ZERO;
        for (int clase = 0; clase < 2; clase++) {
            for (int categoria = 0; categoria < 4; categoria++) {
                siNoEsCero(x, CATEGORIAS[clase][categoria], categorias[clase][categoria]);
                venta = venta.add(categorias[clase][categoria]);
            }
        }
        for (int categoria = 0; categoria < 4; categoria++) {
            siNoEsCero(x, GENERALES[categoria], categorias[0][categoria].add(categorias[1][categoria]));
        }
        BigDecimal ventaNeta = venta.subtract(descuentos);
        x.texto("TotalVenta", dinero(venta));
        x.texto("TotalDescuentos", dinero(descuentos));
        x.texto("TotalVentaNeta", dinero(ventaNeta));
        desglose.forEach((par, total) -> {
            x.abrir("TotalDesgloseImpuesto");
            x.texto("Codigo", par.get(0));
            if (!par.get(1).isEmpty()) {
                x.texto("CodigoTarifaIVA", par.get(1));
            }
            x.texto("TotalMontoImpuesto", dinero(total));
            x.cerrar();
        });
        x.texto("TotalImpuesto", dinero(impuesto));
        siNoEsCero(x, "TotalImpAsumEmisorFabrica", asumido);
        BigDecimal otros = cargos.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal comprobante = ventaNeta.add(impuesto).add(otros);
        if (ivaDevuelto != null) {
            x.texto("TotalIVADevuelto", dinero(ivaDevuelto));
            comprobante = comprobante.subtract(ivaDevuelto);
        }
        if (!cargos.isEmpty()) {
            x.texto("TotalOtrosCargos", dinero(otros));
        }
        if (montoSegundoMedio != null) {
            medio(x, "02", montoSegundoMedio);
            medio(x, "01", comprobante.subtract(montoSegundoMedio));
        } else {
            medio(x, "01", comprobante);
        }
        x.texto("TotalComprobante", dinero(comprobante));
        x.cerrar();
    }

    private static void siNoEsCero(Xml x, String nombre, BigDecimal valor) {
        if (valor.signum() != 0) {
            x.texto(nombre, dinero(valor));
        }
    }

    private static void medio(Xml x, String tipoMedio, BigDecimal monto) {
        x.abrir("MedioPago");
        x.texto("TipoMedioPago", tipoMedio);
        x.texto("TotalMedioPago", dinero(monto));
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

    /** Un impuesto con sus montos ya calculados. */
    private static final class ImpuestoCalculado {
        final LineaCaso.Impuesto datos;
        BigDecimal monto = BigDecimal.ZERO;
        BigDecimal exonerado = BigDecimal.ZERO;

        ImpuestoCalculado(LineaCaso.Impuesto datos) {
            this.datos = datos;
        }

        boolean esIvaPorTarifa() {
            return datos.codigo.equals("01") || datos.codigo.equals("07");
        }
    }

    /** Una línea con todos sus montos. */
    private static final class Calculada {
        final LineaCaso linea;
        final BigDecimal montoTotal;
        final BigDecimal descuentos;
        final BigDecimal subTotal;
        final BigDecimal base;
        final List<ImpuestoCalculado> impuestos = new ArrayList<>();
        final BigDecimal asumido;
        final BigDecimal neto;

        Calculada(LineaCaso linea) {
            this.linea = linea;
            boolean surtido = !linea.componentes.isEmpty();
            montoTotal = o(linea.montoTotalDeclarado, redondear(linea.cantidad.multiply(linea.precio)));
            descuentos = linea.descuentos.stream().map(LineaCaso.Descuento::monto).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal subSurtido = linea.componentes.stream().map(Calculada::subTotalDe)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            subTotal = o(linea.subTotalDeclarado,
                    surtido ? redondear(subSurtido.multiply(linea.cantidad)) : montoTotal.subtract(descuentos));

            if (surtido) {
                Map<String, BigDecimal> porCodigo = new LinkedHashMap<>();
                for (LineaCaso.Componente c : linea.componentes) {
                    porCodigo.merge(c.impuesto().codigo, montoDe(c), BigDecimal::add);
                }
                porCodigo.forEach((codigo, suma) -> {
                    ImpuestoCalculado i = new ImpuestoCalculado(LineaCaso.Impuesto.de(codigo));
                    i.monto = redondear(suma.multiply(linea.cantidad));
                    impuestos.add(i);
                });
                // Impuestos agregados a mano en la línea (por ejemplo, para exonerar).
                for (LineaCaso.Impuesto datos : linea.impuestos) {
                    impuestos.removeIf(i -> i.datos.codigo.equals(datos.codigo));
                    ImpuestoCalculado i = new ImpuestoCalculado(datos);
                    i.monto = redondear(porCodigo.get(datos.codigo).multiply(linea.cantidad));
                    impuestos.add(i);
                }
            } else {
                List<LineaCaso.Impuesto> datos =
                        linea.impuestos.isEmpty() ? List.of(LineaCaso.Impuesto.iva()) : linea.impuestos;
                datos.forEach(d -> impuestos.add(new ImpuestoCalculado(d)));
                for (ImpuestoCalculado i : impuestos) {
                    if (!i.esIvaPorTarifa()) {
                        i.monto = o(i.datos.montoDeclarado, especifico(i.datos));
                    }
                }
            }
            BigDecimal enLaBase = impuestos.stream()
                    .filter(i -> List.of("02", "04", "05", "12").contains(i.datos.codigo))
                    .map(i -> i.monto).reduce(BigDecimal.ZERO, BigDecimal::add);
            base = o(linea.baseDeclarada, subTotal.add(enLaBase));
            boolean regalia = linea.descuentos.stream()
                    .anyMatch(d -> d.codigo().equals("01") || d.codigo().equals("03"));
            for (ImpuestoCalculado i : impuestos) {
                if (!surtido && i.esIvaPorTarifa()) {
                    BigDecimal sobre = regalia && i.datos.codigo.equals("01") ? montoTotal : base;
                    BigDecimal calculado = "10".equals(i.datos.codigoTarifa)
                            ? BigDecimal.ZERO
                            : redondear(sobre.multiply(i.datos.tarifa).movePointLeft(2));
                    i.monto = o(i.datos.montoDeclarado, calculado);
                }
                if (i.datos.tarifaExonerada != null) {
                    i.exonerado = o(i.datos.exoneracionDeclarada,
                            redondear(base.multiply(i.datos.tarifaExonerada).movePointLeft(2)));
                }
            }
            BigDecimal montos = impuestos.stream().map(i -> i.monto).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal exonerados = impuestos.stream().map(i -> i.exonerado).reduce(BigDecimal.ZERO, BigDecimal::add);
            asumido = linea.asumirTodo ? montos.subtract(exonerados) : o(linea.asumidoDeclarado, BigDecimal.ZERO);
            neto = o(linea.netoDeclarado, montos.subtract(exonerados).subtract(asumido));
        }

        private BigDecimal especifico(LineaCaso.Impuesto d) {
            return redondear(switch (d.codigo) {
                case "03" -> d.contenido.multiply(d.porUnidad);
                case "04" -> linea.cantidad.multiply(d.proporcion).multiply(d.porUnidad);
                case "05" -> d.jabon
                        ? linea.cantidad.multiply(d.volumen).multiply(d.porUnidad)
                        : linea.cantidad.multiply(d.contenido).multiply(d.porUnidad)
                                .divide(d.volumen, DECIMALES_DINERO, RoundingMode.HALF_UP);
                case "06" -> linea.cantidad.multiply(d.contenido).multiply(d.porUnidad);
                case "08" -> d.factor.multiply(subTotal);
                case "12" -> subTotal.multiply(d.tarifa).movePointLeft(2);
                default -> BigDecimal.ZERO;
            });
        }

        private static BigDecimal subTotalDe(LineaCaso.Componente c) {
            return redondear(new BigDecimal(c.cantidad()).multiply(new BigDecimal(c.precio())));
        }

        private static BigDecimal montoDe(LineaCaso.Componente c) {
            return redondear(subTotalDe(c).multiply(c.impuesto().tarifa).movePointLeft(2));
        }

        /** Según el código de tarifa del primer IVA; sin uno, gravado. */
        int categoria() {
            List<LineaCaso.Impuesto> datos = linea.componentes.isEmpty()
                    ? impuestos.stream().map(i -> i.datos).toList()
                    : linea.componentes.stream().map(LineaCaso.Componente::impuesto).toList();
            for (LineaCaso.Impuesto d : datos) {
                if (d.codigoTarifa != null) {
                    return switch (d.codigoTarifa) {
                        case "01", "11" -> NO_SUJETO;
                        case "10" -> EXENTO;
                        default -> GRAVADO;
                    };
                }
            }
            return GRAVADO;
        }

        BigDecimal parteExonerada() {
            for (ImpuestoCalculado i : impuestos) {
                if (i.datos.tarifaExonerada != null && i.datos.codigo.equals("01") && i.monto.signum() > 0) {
                    return montoTotal.multiply(i.exonerado).divide(i.monto, DECIMALES_DINERO, RoundingMode.HALF_UP);
                }
            }
            return BigDecimal.ZERO;
        }

        void desglosar(Map<List<String>, BigDecimal> desglose) {
            if (!linea.componentes.isEmpty()) {
                for (LineaCaso.Componente c : linea.componentes) {
                    sumar(desglose, c.impuesto(), redondear(montoDe(c).multiply(linea.cantidad)));
                }
                return;
            }
            for (ImpuestoCalculado i : impuestos) {
                sumar(desglose, i.datos, i.monto.subtract(i.exonerado));
            }
        }

        private void sumar(Map<List<String>, BigDecimal> desglose, LineaCaso.Impuesto d, BigDecimal monto) {
            boolean conTarifa = (d.codigo.equals("01") || d.codigo.equals("07")) && d.codigoTarifa != null;
            desglose.merge(List.of(d.codigo, conTarifa ? d.codigoTarifa : ""),
                    linea.asumirTodo ? BigDecimal.ZERO : monto, BigDecimal::add);
        }

        void escribir(Xml x, int numero) {
            x.abrir("LineaDetalle");
            x.texto("NumeroLinea", Integer.toString(numero));
            x.texto("CodigoCABYS", linea.cabys);
            x.texto("Cantidad", linea.cantidad.setScale(3).toPlainString());
            x.texto("UnidadMedida", "Unid");
            x.texto("Detalle", "Producto de ejemplo " + numero);
            if (!linea.componentes.isEmpty()) {
                x.abrir("DetalleSurtido");
                linea.componentes.forEach(c -> componente(x, c));
                x.cerrar();
            }
            x.texto("PrecioUnitario", dinero(linea.precio));
            x.texto("MontoTotal", dinero(montoTotal));
            for (LineaCaso.Descuento d : linea.descuentos) {
                x.abrir("Descuento");
                x.texto("MontoDescuento", dinero(d.monto()));
                x.texto("CodigoDescuento", d.codigo());
                x.cerrar();
            }
            x.texto("SubTotal", dinero(subTotal));
            if (linea.ivaCobradoFabrica != null) {
                x.texto("IVACobradoFabrica", linea.ivaCobradoFabrica);
            }
            x.texto("BaseImponible", dinero(base));
            impuestos.forEach(i -> impuesto(x, i));
            x.texto("ImpuestoAsumidoEmisorFabrica", dinero(asumido));
            x.texto("ImpuestoNeto", dinero(neto));
            x.texto("MontoTotalLinea", dinero(subTotal.add(neto)));
            x.cerrar();
        }

        private static void impuesto(Xml x, ImpuestoCalculado i) {
            LineaCaso.Impuesto d = i.datos;
            x.abrir("Impuesto");
            x.texto("Codigo", d.codigo);
            if (d.codigoTarifa != null) {
                x.texto("CodigoTarifaIVA", d.codigoTarifa);
            }
            if (d.tarifa != null) {
                x.texto("Tarifa", d.tarifa.toPlainString());
            }
            if (d.factor != null) {
                x.texto("FactorCalculoIVA", d.factor.toPlainString());
            }
            if (d.porUnidad != null) {
                x.abrir("DatosImpuestoEspecifico");
                x.texto("CantidadUnidadMedida", d.contenido.toPlainString());
                if (d.proporcion != null) {
                    x.texto("Proporcion", d.proporcion.toPlainString());
                }
                if (d.volumen != null) {
                    x.texto("VolumenUnidadConsumo", d.volumen.toPlainString());
                }
                x.texto("ImpuestoUnidad", dinero(d.porUnidad));
                x.cerrar();
            }
            x.texto("Monto", dinero(i.monto));
            if (d.tarifaExonerada != null) {
                x.abrir("Exoneracion");
                x.texto("TipoDocumentoEX1", "04");
                x.texto("NumeroDocumento", "EXONERACION-DE-EJEMPLO");
                x.texto("NombreInstitucion", "01");
                x.texto("FechaEmisionEX", "2026-01-15T10:00:00-06:00");
                x.texto("TarifaExonerada", d.tarifaExonerada.toPlainString());
                x.texto("MontoExoneracion", dinero(i.exonerado));
                x.cerrar();
            }
            x.cerrar();
        }

        private static void componente(Xml x, LineaCaso.Componente c) {
            BigDecimal total = subTotalDe(c);
            x.abrir("LineaDetalleSurtido");
            x.texto("CodigoCABYSSurtido", "1234567890123");
            x.texto("CantidadSurtido", new BigDecimal(c.cantidad()).setScale(3).toPlainString());
            x.texto("UnidadMedidaSurtido", "Unid");
            x.texto("DetalleSurtido", "Componente de ejemplo");
            x.texto("PrecioUnitarioSurtido", dinero(new BigDecimal(c.precio())));
            x.texto("MontoTotalSurtido", dinero(total));
            x.texto("SubTotalSurtido", dinero(total));
            x.texto("BaseImponibleSurtido", dinero(total));
            x.abrir("ImpuestoSurtido");
            x.texto("CodigoImpuestoSurtido", c.impuesto().codigo);
            x.texto("CodigoTarifaIVASurtido", c.impuesto().codigoTarifa);
            x.texto("TarifaSurtido", c.impuesto().tarifa.toPlainString());
            x.texto("MontoImpuestoSurtido", dinero(montoDe(c)));
            x.cerrar();
            x.cerrar();
        }

        private static BigDecimal o(BigDecimal declarado, BigDecimal calculado) {
            return declarado != null ? declarado : calculado;
        }

        private static BigDecimal redondear(BigDecimal valor) {
            return LineaCaso.redondear(valor);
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
