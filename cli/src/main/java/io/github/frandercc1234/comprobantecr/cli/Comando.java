package io.github.frandercc1234.comprobantecr.cli;

import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/** Base de los subcomandos: la ayuda en español y el entorno. */
@Command(synopsisHeading = "Uso: ", descriptionHeading = "%n", parameterListHeading = "%nArgumentos:%n",
        optionListHeading = "%nOpciones:%n")
abstract class Comando implements Callable<Integer> {

    static final int VALIDO = 0;
    static final int CON_ERRORES = 1;
    static final int ERROR_DE_USO = 2;

    final Entorno entorno;

    @Option(names = {"-h", "--help"}, usageHelp = true, description = "Muestra esta ayuda.")
    boolean ayuda;

    Comando(Entorno entorno) {
        this.entorno = entorno;
    }

    /** Escribe un error en la salida de errores, sin traza. */
    void error(String mensaje) {
        entorno.err().println("fe: " + Texto.limpiar(mensaje));
    }
}
