package io.github.frandercc1234.comprobantecr.casos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Una línea de detalle de un comprobante sintético. Solo se describen los datos de entrada: los montos se
 * calculan al armar la línea, con aritmética propia de las pruebas (no usa las reglas).
 *
 * <p>Los métodos {@code declarar...} fijan un valor distinto del calculado. Lo que venga después en la
 * línea y en el resumen se calcula a partir del valor declarado, así el comprobante queda mal en un solo
 * punto.
 */
public final class LineaCaso {

    static final int DECIMALES = 5;

    /** Un impuesto de la línea. */
    public static final class Impuesto {
        final String codigo;
        String codigoTarifa;
        BigDecimal tarifa;
        BigDecimal factor;
        BigDecimal contenido;
        BigDecimal proporcion;
        BigDecimal volumen;
        BigDecimal porUnidad;
        boolean jabon;
        BigDecimal montoDeclarado;
        BigDecimal tarifaExonerada;
        BigDecimal exoneracionDeclarada;

        private Impuesto(String codigo) {
            this.codigo = codigo;
        }

        /** IVA a la tarifa general: código 08, 13 %. */
        public static Impuesto iva() {
            return iva("08", "13.00");
        }

        public static Impuesto iva(String codigoTarifa, String tarifa) {
            return de("01").tarifa(codigoTarifa, tarifa);
        }

        public static Impuesto de(String codigo) {
            return new Impuesto(codigo);
        }

        public Impuesto tarifa(String codigoTarifa, String tarifa) {
            this.codigoTarifa = codigoTarifa;
            this.tarifa = numero(tarifa);
            return this;
        }

        public Impuesto factor(String factor) {
            this.factor = numero(factor);
            return this;
        }

        /** Datos del impuesto específico; los nulos no se escriben (salvo el contenido, que el XSD exige). */
        public Impuesto especifico(String contenido, String proporcion, String volumen, String porUnidad) {
            this.contenido = numero(contenido);
            this.proporcion = numero(proporcion);
            this.volumen = numero(volumen);
            this.porUnidad = numero(porUnidad);
            return this;
        }

        /** Con el código 05, calcula como jabón de tocador y no como bebida. */
        public Impuesto jabon() {
            this.jabon = true;
            return this;
        }

        public Impuesto declararMonto(String monto) {
            this.montoDeclarado = numero(monto);
            return this;
        }

        public Impuesto exonerar(String tarifaExonerada) {
            this.tarifaExonerada = numero(tarifaExonerada);
            return this;
        }

        public Impuesto declararExoneracion(String monto) {
            this.exoneracionDeclarada = numero(monto);
            return this;
        }
    }

    /** Un componente de surtido, con un solo impuesto. */
    public record Componente(String cantidad, String precio, Impuesto impuesto) {}

    record Descuento(BigDecimal monto, String codigo) {}

    String cabys = "1234567890123";
    BigDecimal cantidad;
    BigDecimal precio;
    final List<Descuento> descuentos = new ArrayList<>();
    final List<Impuesto> impuestos = new ArrayList<>();
    final List<Componente> componentes = new ArrayList<>();
    String ivaCobradoFabrica;
    boolean asumirTodo;
    BigDecimal asumidoDeclarado;
    BigDecimal montoTotalDeclarado;
    BigDecimal subTotalDeclarado;
    BigDecimal baseDeclarada;
    BigDecimal netoDeclarado;

    private LineaCaso(String cantidad, String precio) {
        this.cantidad = numero(cantidad);
        this.precio = numero(precio);
    }

    /** Una línea de mercancía. Sin impuestos indicados lleva el IVA general. */
    public static LineaCaso de(String cantidad, String precio) {
        return new LineaCaso(cantidad, precio);
    }

    /** CAByS que empieza con 8: servicio. */
    public LineaCaso servicio() {
        this.cabys = "8234567890123";
        return this;
    }

    public LineaCaso cabys(String codigo) {
        this.cabys = codigo;
        return this;
    }

    public LineaCaso descuento(String monto, String codigo) {
        descuentos.add(new Descuento(numero(monto), codigo));
        return this;
    }

    public LineaCaso impuesto(Impuesto impuesto) {
        impuestos.add(impuesto);
        return this;
    }

    public LineaCaso componente(String cantidad, String precio, Impuesto impuesto) {
        componentes.add(new Componente(cantidad, precio, impuesto));
        return this;
    }

    public LineaCaso ivaCobradoFabrica(String codigo) {
        this.ivaCobradoFabrica = codigo;
        return this;
    }

    /** El emisor asume todos los impuestos de la línea: el neto queda en cero. */
    public LineaCaso asumirTodo() {
        this.asumirTodo = true;
        return this;
    }

    public LineaCaso declararAsumido(String monto) {
        this.asumidoDeclarado = numero(monto);
        return this;
    }

    public LineaCaso declararMontoTotal(String monto) {
        this.montoTotalDeclarado = numero(monto);
        return this;
    }

    public LineaCaso declararSubTotal(String monto) {
        this.subTotalDeclarado = numero(monto);
        return this;
    }

    public LineaCaso declararBase(String monto) {
        this.baseDeclarada = numero(monto);
        return this;
    }

    public LineaCaso declararNeto(String monto) {
        this.netoDeclarado = numero(monto);
        return this;
    }

    static BigDecimal numero(String texto) {
        return texto == null ? null : new BigDecimal(texto);
    }

    static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(DECIMALES, RoundingMode.HALF_UP);
    }
}
