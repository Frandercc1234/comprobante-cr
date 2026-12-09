package io.github.frandercc1234.comprobantecr.cli;

import io.github.frandercc1234.comprobantecr.Validador;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.IVersionProvider;
import picocli.CommandLine.MissingParameterException;
import picocli.CommandLine.Model.ArgSpec;
import picocli.CommandLine.Model.OptionSpec;
import picocli.CommandLine.Model.PositionalParamSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.UnmatchedArgumentException;

/**
 * La CLI {@code fe}. Códigos de salida: 0 sin errores, 1 hay hallazgos ERROR (o la firma no verifica),
 * 2 error de uso o de lectura. Nunca muestra trazas.
 */
@Command(name = "fe",
        description = "Valida y firma comprobantes electrónicos 4.4 de Costa Rica. Herramienta no oficial: "
                + "no reemplaza la validación del Ministerio de Hacienda.",
        commandListHeading = "%nComandos:%n",
        synopsisSubcommandLabel = "<comando>",
        versionProvider = FeCli.Version.class)
public final class FeCli extends Comando {

    /**
     * Santuario registra URIs y digests en WARNING y el comprobante en DEBUG. Se guarda la referencia para que
     * el recolector no deshaga la configuración.
     */
    private static final Logger SANTUARIO = Logger.getLogger("org.apache.xml.security");

    @Option(names = {"-V", "--version"}, versionHelp = true, description = "Muestra la versión.")
    boolean version;

    private FeCli(Entorno entorno) {
        super(entorno);
    }

    public static void main(String[] args) {
        int codigo;
        try {
            codigo = ejecutar(Entorno.delSistema(), args);
        } catch (Throwable e) {
            // Sin este atrapado, un Error saldría con 1, que significa "el comprobante tiene errores".
            System.err.println("fe: error inesperado (" + e.getClass().getSimpleName() + ").");
            codigo = ERROR_DE_USO;
        }
        System.exit(codigo);
    }

    /**
     * Apaga el registro de Santuario aunque un {@code logging.properties} propio le haya dado nivel o
     * manejadores a un logger hijo: primero se descarta toda su configuración y los hijos heredan OFF.
     */
    private static void apagarRegistroDeSantuario() {
        try {
            LogManager.getLogManager().updateConfiguration(InputStream.nullInputStream(),
                    clave -> clave.startsWith(SANTUARIO.getName())
                            ? (anterior, nuevo) -> null
                            : (anterior, nuevo) -> anterior);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        // Quitar la propiedad no restablece el nivel de un hijo que ya existía.
        for (String nombre : Collections.list(LogManager.getLogManager().getLoggerNames())) {
            Logger hijo = nombre.startsWith(SANTUARIO.getName() + ".") ? LogManager.getLogManager().getLogger(nombre) : null;
            if (hijo != null) {
                hijo.setLevel(null);
            }
        }
        SANTUARIO.setLevel(Level.OFF);
    }

    static int ejecutar(Entorno entorno, String... args) {
        apagarRegistroDeSantuario();
        CommandLine cli = new CommandLine(new FeCli(entorno))
                .addSubcommand(new Validar(entorno))
                .addSubcommand(new Firmar(entorno))
                .addSubcommand(new Verificar(entorno))
                .addSubcommand(new Reglas(entorno));
        cli.setOut(escritor(entorno.out()));
        cli.setErr(escritor(entorno.err()));
        // La ayuda de picocli sigue la misma decisión de color que el resto, no su propia detección.
        cli.setColorScheme(CommandLine.Help.defaultColorScheme(
                entorno.color() ? CommandLine.Help.Ansi.ON : CommandLine.Help.Ansi.OFF));
        // Sin archivos de argumentos: un nombre que empiece con @ es un nombre y nada más.
        cli.setExpandAtFiles(false);
        cli.setParameterExceptionHandler((e, argumentos) -> usoIncorrecto(entorno, e));
        cli.setExecutionExceptionHandler((e, comando, resultado) -> {
            entorno.err().println("fe: " + (e instanceof ErrorDeUso
                    ? Texto.limpiar(e.getMessage())
                    : "error inesperado (" + e.getClass().getSimpleName() + ")."));
            return ERROR_DE_USO;
        });
        int codigo = cli.execute(args);
        entorno.out().flush();
        return codigo;
    }

    @Override
    public Integer call() {
        throw new ErrorDeUso("Falta el comando: validar, firmar, verificar o reglas (vea fe --help).");
    }

    private static PrintWriter escritor(PrintStream salida) {
        return new PrintWriter(new OutputStreamWriter(salida, salida.charset()), true);
    }

    /**
     * Los mensajes de picocli están en inglés y repiten lo tecleado: se arman aquí, solo con los nombres de
     * las opciones declaradas. Lo que sobra nunca se muestra, porque puede ser la contraseña (también con el
     * comando mal escrito o pegada a una opción, como {@code -pClave}).
     */
    private static int usoIncorrecto(Entorno entorno, ParameterException e) {
        String mensaje;
        if (e instanceof MissingParameterException faltan) {
            mensaje = "Falta: " + faltan.getMissing().stream().map(FeCli::nombre).collect(Collectors.joining(", "));
        } else if (e instanceof UnmatchedArgumentException sobran) {
            mensaje = "Argumentos no reconocidos: " + sobran.getUnmatched().size()
                    + " (no se muestran; la contraseña nunca va como argumento).";
        } else if (e.getArgSpec() != null) {
            mensaje = "Valor no válido o repetido para " + nombre(e.getArgSpec()) + ".";
        } else {
            mensaje = "Argumentos no válidos.";
        }
        entorno.err().println("fe: " + Texto.limpiar(mensaje));
        entorno.err().println("Vea: " + e.getCommandLine().getCommandSpec().qualifiedName() + " --help");
        return ERROR_DE_USO;
    }

    private static String nombre(ArgSpec argumento) {
        return argumento instanceof OptionSpec opcion
                ? opcion.longestName()
                : ((PositionalParamSpec) argumento).paramLabel();
    }

    static final class Version implements IVersionProvider {
        @Override
        public String[] getVersion() throws IOException {
            Properties p = new Properties();
            try (InputStream in = FeCli.class.getResourceAsStream("/fe-version.properties")) {
                p.load(in);
            }
            return new String[] {"fe " + p.getProperty("version") + " (conjunto de reglas "
                    + Validador.CONJUNTO_VIGENTE + ")"};
        }
    }
}
