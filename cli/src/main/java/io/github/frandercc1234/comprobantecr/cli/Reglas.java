package io.github.frandercc1234.comprobantecr.cli;

import io.github.frandercc1234.comprobantecr.reglas.CatalogoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ConjuntoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ExportadorCatalogo;
import io.github.frandercc1234.comprobantecr.reglas.Regla;
import io.github.frandercc1234.comprobantecr.resultado.Mensajes;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import java.util.Comparator;
import java.util.stream.Collectors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "reglas", description = "Lista las reglas del conjunto vigente.")
final class Reglas extends Comando {

    @Option(names = "--formato", paramLabel = "texto|json", description = "Formato de la salida (por defecto texto).")
    Formato formato = Formato.texto;

    Reglas(Entorno entorno) {
        super(entorno);
    }

    @Override
    public Integer call() {
        ConjuntoReglas conjunto = CatalogoReglas.vigente();
        if (formato == Formato.json) {
            // El mismo contenido que reglas.json.
            Json.escribir(entorno.out(), ExportadorCatalogo.exportar(conjunto));
            return VALIDO;
        }
        entorno.out().println("Conjunto " + conjunto.id() + ": " + conjunto.reglas().size() + " reglas.");
        conjunto.reglas().stream().sorted(Comparator.comparing(Regla::id)).forEach(r -> entorno.out().println(
                String.format("%-27s %-11s %-12s %s", r.id(), r.severidad(),
                        r.aplicaA().stream().sorted().map(TipoComprobante::codigo).collect(Collectors.joining(",")),
                        Mensajes.texto(r.id() + ".titulo"))));
        return VALIDO;
    }
}
