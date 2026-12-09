package io.github.frandercc1234.comprobantecr.cli;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;
import io.github.frandercc1234.comprobantecr.resultado.Severidad;
import io.github.frandercc1234.comprobantecr.xsd.CargadorEsquemas;
import io.github.frandercc1234.comprobantecr.xsd.EsquemaNoDisponibleException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(name = "validar", description = "Valida uno o varios comprobantes 4.4.",
        footer = "%nSalida: 0 sin errores, 1 con errores, 2 error de uso o de lectura (con varios archivos, el peor).")
final class Validar extends Comando {

    @Parameters(arity = "1..*", paramLabel = "<archivo.xml>", description = "Comprobantes por validar.")
    List<String> archivos;

    @Option(names = "--formato", paramLabel = "texto|json", description = "Formato de la salida (por defecto texto).")
    Formato formato = Formato.texto;

    @Option(names = "--conjunto", paramLabel = "<id>", description = "Conjunto de reglas (por defecto el vigente).")
    String conjunto;

    @Option(names = "--sin-firma", description = "Valida un borrador: no exige la firma.")
    boolean sinFirma;

    @Option(names = "--tolerancia", paramLabel = "<monto>",
            description = "Diferencia aceptada en los cálculos (por defecto 0.01).")
    BigDecimal tolerancia;

    @Option(names = "--xsd-dir", paramLabel = "<directorio>",
            description = "Usa los XSD oficiales de este directorio y no descarga nada.")
    String xsdDir;

    Validar(Entorno entorno) {
        super(entorno);
    }

    @Override
    public Integer call() {
        Validador validador;
        try {
            validador = validador();
        } catch (ErrorDeUso e) {
            if (formato == Formato.json) {
                Json.escribir(entorno.out(), Json.error(null, e.getMessage()));
            }
            throw e;
        }
        boolean varios = archivos.size() > 1;
        List<String> json = new ArrayList<>();
        int peor = VALIDO;
        for (String archivo : archivos) {
            Resultado resultado;
            try {
                resultado = validador.validar(Archivos.leer(archivo));
            } catch (ErrorDeUso | EsquemaNoDisponibleException e) {
                error(e instanceof ErrorDeUso ? e.getMessage() : archivo + ": " + e.getMessage());
                json.add(Json.error(archivo, e.getMessage()));
                peor = ERROR_DE_USO;
                continue;
            }
            if (formato == Formato.json) {
                json.add(Json.resultado(resultado, varios ? archivo : null));
            } else {
                texto(archivo, resultado);
            }
            peor = Math.max(peor, resultado.valido() ? VALIDO : CON_ERRORES);
        }
        if (formato == Formato.json) {
            // Un archivo: un objeto (Resultado o error). Varios: un arreglo, en el orden dado.
            Json.escribir(entorno.out(), varios ? "[\n" + String.join(",\n", json) + "\n]" : json.get(0));
        }
        return peor;
    }

    private Validador validador() {
        CargadorEsquemas cargador;
        if (xsdDir == null) {
            cargador = CargadorEsquemas.porDefecto();
        } else {
            Path directorio = Archivos.ruta(xsdDir);
            if (!Files.isDirectory(directorio)) {
                throw new ErrorDeUso("No existe el directorio de XSD: " + xsdDir);
            }
            cargador = new CargadorEsquemas(directorio);
        }
        try {
            OpcionesValidacion opciones = OpcionesValidacion.porDefecto().conExigirFirma(!sinFirma);
            if (tolerancia != null) {
                opciones = opciones.conTolerancia(tolerancia);
            }
            return Validador.conConjunto(conjunto == null ? Validador.CONJUNTO_VIGENTE : conjunto, cargador)
                    .conOpciones(opciones);
        } catch (IllegalArgumentException e) {
            throw new ErrorDeUso(e.getMessage());
        }
    }

    private void texto(String archivo, Resultado r) {
        PrintStream out = entorno.out();
        boolean color = entorno.color();
        long errores = r.hallazgos().stream().filter(h -> h.severidad() == Severidad.ERROR).count();
        long advertencias = r.hallazgos().size() - errores;
        String estado = r.valido()
                ? Texto.color(color, Texto.VERDE, "SIN ERRORES")
                : Texto.color(color, Texto.ROJO, "CON ERRORES");
        out.println(Texto.limpiar(archivo) + ": " + estado + " (errores: " + errores + ", advertencias: "
                + advertencias + ")");
        out.println("  Tipo: " + (r.tipo() == null ? "no detectado" : r.tipo().elementoRaiz() + " (" + r.tipo().codigo() + ")")
                + " - conjunto " + r.conjuntoReglas() + " - " + r.duracionMs() + " ms");
        if (r.sinFirma()) {
            out.println("  Validado sin exigir la firma: es un borrador, no está listo para enviar.");
        }
        for (Hallazgo h : r.hallazgos()) {
            out.println();
            Texto.hallazgo(out, color, h);
        }
    }
}
