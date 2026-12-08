package io.github.frandercc1234.comprobantecr.reglas.calculos;

import io.github.frandercc1234.comprobantecr.reglas.ContextoValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * Un desglose por cada par de código de impuesto y código de tarifa de las líneas, ninguno de más, y con
 * su monto. El código de tarifa solo distingue pares en los impuestos 01 y 07.
 *
 * <p>Donde no se puede saber cuánto aporta una línea (impuesto asumido en parte, o cobrado en fábrica),
 * se acepta cualquier monto entre no contarla y contarla entera.
 */
public final class ResumenDesgloseImpuesto extends ReglaDeCalculo {

    public ResumenDesgloseImpuesto() {
        super("RESUMEN-DESGLOSE-IMPUESTO", Severidad.ERROR,
                "Anexos y Estructuras 4.4, TotalDesgloseImpuesto, Codigo, CodigoTarifaIVA y TotalMontoImpuesto "
                        + "(pp. 53-54)");
    }

    /** Muy por encima de las combinaciones de las notas 8 y 8.1: más que esto es una entrada sin sentido. */
    private static final int MAXIMO_PARES = 200;

    /** Código de impuesto y código de tarifa (vacío cuando no distingue). */
    private record Par(String codigo, String tarifa) {
        String descripcion() {
            return tarifa.isEmpty() ? codigo : codigo + " con tarifa " + tarifa;
        }
    }

    /** Lo que las líneas dicen de un par: el monto está entre {@code minimo} y {@code maximo}. */
    private static final class Uso {
        BigDecimal minimo = BigDecimal.ZERO;
        BigDecimal maximo = BigDecimal.ZERO;
        boolean exigeDesglose;
        boolean montoDesconocido;
    }

    /** Lo que dice el resumen de un par. */
    private static final class Declarado {
        final Element primero;
        BigDecimal total = BigDecimal.ZERO;
        boolean ilegible;

        Declarado(Element primero) {
            this.primero = primero;
        }
    }

    private static final class Lectura {
        final Map<Par, Uso> usos = new LinkedHashMap<>();
        /** Impuestos de los que no se puede saber qué pares corresponden. */
        final Set<String> omitidos = new HashSet<>();
        boolean imposible;
    }

    /** Un impuesto de una línea o de un componente de surtido. El neto es nulo si no se puede leer. */
    private record Aporte(Par par, BigDecimal monto, BigDecimal neto) {}

    @Override
    public List<Hallazgo> evaluar(ContextoValidacion ctx) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        List<Element> lineas = Detalle.lineas(ctx);
        if (lineas.isEmpty()) {
            return hallazgos;
        }
        Lectura lectura = new Lectura();
        for (Element linea : lineas) {
            if (Detalle.conSurtido(ctx, linea)) {
                deSurtido(ctx, linea, lectura);
            } else {
                deLinea(ctx, linea, lectura);
            }
        }
        if (lectura.imposible || lectura.usos.size() > MAXIMO_PARES) {
            return hallazgos;
        }
        for (Element resumen : ctx.camino("ResumenFactura")) {
            comparar(ctx, resumen, lectura, hallazgos);
        }
        return hallazgos;
    }

    private static void deLinea(ContextoValidacion ctx, Element linea, Lectura lectura) {
        List<Aporte> aportes = new ArrayList<>();
        for (Element impuesto : ctx.camino(linea, "Impuesto")) {
            par(ctx, impuesto, "Codigo", "CodigoTarifaIVA", lectura).ifPresent(par -> {
                BigDecimal monto = Montos.hijo(ctx, impuesto, "Monto").orElse(null);
                Optional<BigDecimal> exonerado = Optional.of(BigDecimal.ZERO);
                for (Element exoneracion : ctx.camino(impuesto, "Exoneracion")) {
                    exonerado = Montos.hijo(ctx, exoneracion, "MontoExoneracion");
                }
                BigDecimal neto = monto == null || exonerado.isEmpty() ? null : monto.subtract(exonerado.get());
                aportes.add(new Aporte(par, monto, neto));
            });
        }
        boolean fabrica = Detalle.codigo(ctx, linea, "IVACobradoFabrica").equals("01");
        acumular(ctx, linea, aportes, fabrica, lectura);
    }

    /** Con surtido cuentan los impuestos de los componentes, por la cantidad de la línea. */
    private static void deSurtido(ContextoValidacion ctx, Element linea, Lectura lectura) {
        Optional<BigDecimal> cantidad = Montos.hijo(ctx, linea, "Cantidad");
        // Con exoneración, el Anexo manda usar otra tarifa en el desglose: no se compara el IVA.
        if (!ctx.camino(linea, "Impuesto", "Exoneracion").isEmpty()) {
            lectura.omitidos.add(Detalle.IVA);
            lectura.omitidos.add(Detalle.IVA_CALCULO_ESPECIAL);
        }
        boolean fabrica = Detalle.codigo(ctx, linea, "IVACobradoFabrica").equals("01");
        List<Aporte> aportes = new ArrayList<>();
        Set<String> codigos = new HashSet<>();
        for (Element componente : ctx.camino(linea, "DetalleSurtido", "LineaDetalleSurtido")) {
            fabrica |= Detalle.codigo(ctx, componente, "IVACobradoFabricaSurtido").equals("01");
            for (Element impuesto : ctx.camino(componente, "ImpuestoSurtido")) {
                par(ctx, impuesto, "CodigoImpuestoSurtido", "CodigoTarifaIVASurtido", lectura).ifPresent(par -> {
                    BigDecimal monto = Montos.hijo(ctx, impuesto, "MontoImpuestoSurtido")
                            .flatMap(m -> cantidad.map(m::multiply))
                            .orElse(null);
                    codigos.add(par.codigo());
                    aportes.add(new Aporte(par, monto, monto));
                });
            }
        }
        for (Element impuesto : ctx.camino(linea, "Impuesto")) {
            String codigo = Detalle.codigo(ctx, impuesto, "Codigo");
            if (!codigos.contains(codigo)) {
                lectura.omitidos.add(codigo);
            }
        }
        acumular(ctx, linea, aportes, fabrica, lectura);
    }

    /** El par de un impuesto, o vacío si le falta el código o la tarifa que lo distingue. */
    private static Optional<Par> par(ContextoValidacion ctx, Element impuesto, String nombreCodigo,
                                     String nombreTarifa, Lectura lectura) {
        String codigo = Detalle.codigo(ctx, impuesto, nombreCodigo);
        if (codigo.length() != 2) {
            lectura.imposible = true;
            return Optional.empty();
        }
        if (!distingueTarifa(codigo)) {
            return Optional.of(new Par(codigo, ""));
        }
        String tarifa = Detalle.codigo(ctx, impuesto, nombreTarifa);
        if (tarifa.length() != 2) {
            lectura.omitidos.add(codigo);
            return Optional.empty();
        }
        return Optional.of(new Par(codigo, tarifa));
    }

    private static boolean distingueTarifa(String codigo) {
        return codigo.equals(Detalle.IVA) || codigo.equals(Detalle.IVA_CALCULO_ESPECIAL);
    }

    private static void acumular(ContextoValidacion ctx, Element linea, List<Aporte> aportes, boolean fabrica,
                                 Lectura lectura) {
        Optional<BigDecimal> asumido = Montos.hijoOCero(ctx, linea, "ImpuestoAsumidoEmisorFabrica");
        BigDecimal netos = BigDecimal.ZERO;
        boolean completo = true;
        for (Aporte aporte : aportes) {
            if (aporte.neto() == null) {
                completo = false;
            } else {
                netos = netos.add(aporte.neto());
            }
        }
        boolean hayAsumido = asumido.filter(a -> a.signum() > 0).isPresent();
        boolean todoAsumido = completo && hayAsumido
                && netos.subtract(asumido.get()).compareTo(ctx.opciones().tolerancia()) <= 0;
        boolean incierto = !todoAsumido && (hayAsumido || asumido.isEmpty() || fabrica);

        for (Aporte aporte : aportes) {
            Uso uso = lectura.usos.computeIfAbsent(aporte.par(), p -> new Uso());
            // Un par cuyo monto es cero en todas las líneas puede quedar fuera del desglose.
            uso.exigeDesglose |= aporte.monto() == null || aporte.monto().signum() > 0;
            if (todoAsumido) {
                continue;
            }
            if (aporte.neto() == null) {
                uso.montoDesconocido = true;
            } else if (incierto) {
                uso.minimo = uso.minimo.add(aporte.neto().min(BigDecimal.ZERO));
                uso.maximo = uso.maximo.add(aporte.neto().max(BigDecimal.ZERO));
            } else {
                uso.minimo = uso.minimo.add(aporte.neto());
                uso.maximo = uso.maximo.add(aporte.neto());
            }
        }
    }

    private void comparar(ContextoValidacion ctx, Element resumen, Lectura lectura, List<Hallazgo> hallazgos) {
        List<Element> desgloses = ctx.camino(resumen, "TotalDesgloseImpuesto");
        Map<Par, Declarado> declarados = new LinkedHashMap<>();
        for (Element desglose : desgloses) {
            String codigo = Detalle.codigo(ctx, desglose, "Codigo");
            String tarifa = distingueTarifa(codigo) ? Detalle.codigo(ctx, desglose, "CodigoTarifaIVA") : "";
            if (codigo.length() != 2 || tarifa.length() > 2) {
                return;
            }
            Declarado declarado = declarados.computeIfAbsent(new Par(codigo, tarifa), p -> new Declarado(desglose));
            Optional<BigDecimal> monto = Montos.hijo(ctx, desglose, "TotalMontoImpuesto");
            if (monto.isEmpty()) {
                declarado.ilegible = true;
            } else {
                declarado.total = declarado.total.add(monto.get());
            }
        }

        boolean falta = lectura.usos.entrySet().stream()
                .anyMatch(u -> u.getValue().exigeDesglose && !lectura.omitidos.contains(u.getKey().codigo()));
        if (desgloses.isEmpty()) {
            if (falta) {
                hallazgos.add(hallazgoVariante("ausente", ctx, resumen));
            }
            return;
        }
        lectura.usos.forEach((par, uso) -> {
            if (uso.exigeDesglose && !declarados.containsKey(par) && !lectura.omitidos.contains(par.codigo())) {
                hallazgos.add(hallazgoVariante("falta", ctx, resumen, par.descripcion()));
            }
        });
        declarados.forEach((par, declarado) -> {
            if (lectura.omitidos.contains(par.codigo())) {
                return;
            }
            Uso uso = lectura.usos.get(par);
            if (uso == null) {
                hallazgos.add(hallazgoVariante("sobra", ctx, declarado.primero, par.descripcion()));
            } else if (!uso.montoDesconocido && !declarado.ilegible) {
                revisarMonto(ctx, par, uso, declarado, hallazgos);
            }
        });
    }

    private void revisarMonto(ContextoValidacion ctx, Par par, Uso uso, Declarado declarado,
                              List<Hallazgo> hallazgos) {
        BigDecimal tolerancia = ctx.opciones().tolerancia();
        boolean dentro = declarado.total.compareTo(uso.minimo) >= 0 && declarado.total.compareTo(uso.maximo) <= 0;
        if (dentro || Montos.cuadra(declarado.total, uso.minimo, tolerancia)
                || Montos.cuadra(declarado.total, uso.maximo, tolerancia)) {
            return;
        }
        String esperado = uso.minimo.compareTo(uso.maximo) == 0
                ? Montos.texto(uso.minimo)
                : "entre " + Montos.texto(uso.minimo) + " y " + Montos.texto(uso.maximo);
        Element ubicacion = ctx.hijo(declarado.primero, "TotalMontoImpuesto").orElse(declarado.primero);
        hallazgos.add(hallazgo(ctx, ubicacion, par.descripcion(), Montos.texto(declarado.total), esperado));
    }
}
