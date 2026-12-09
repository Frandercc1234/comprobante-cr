package io.github.frandercc1234.comprobantecr.cli;

import java.io.Console;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Lo que la CLI toma del sistema, para poder probarla sin terminal.
 *
 * @param consola lee la contraseña sin eco; devuelve {@code null} si no hay consola o no se escribió nada
 */
record Entorno(
        PrintStream out,
        PrintStream err,
        Function<String, String> variables,
        Supplier<char[]> consola,
        boolean color) {

    static Entorno delSistema() {
        boolean windows = System.getProperty("os.name", "").startsWith("Windows");
        boolean terminal = salidaEsTerminal();
        return new Entorno(salida(terminal, System.out, FileDescriptor.out),
                salida(terminal, System.err, FileDescriptor.err), System::getenv, Entorno::leerClave,
                admiteColor(System::getenv, terminal, windows));
    }

    /**
     * Hacia una terminal se usa el flujo del sistema, con la codificación de la consola. Redirigido se escribe
     * en UTF-8: Java usaría la página de códigos de Windows y las tildes se perderían.
     */
    static PrintStream salida(boolean terminal, PrintStream delSistema, FileDescriptor descriptor) {
        return terminal
                ? delSistema
                : new PrintStream(new FileOutputStream(descriptor), true, StandardCharsets.UTF_8);
    }

    /**
     * Colores solo hacia una terminal, sin {@code NO_COLOR} ni {@code TERM=dumb}. En Windows la consola
     * clásica no interpreta ANSI por sí sola: se exige una terminal que lo anuncie.
     */
    static boolean admiteColor(Function<String, String> variables, boolean terminal, boolean windows) {
        String sinColor = variables.apply("NO_COLOR");
        if (!terminal || (sinColor != null && !sinColor.isEmpty()) || "dumb".equals(variables.apply("TERM"))) {
            return false;
        }
        return !windows || variables.apply("WT_SESSION") != null || variables.apply("TERM") != null
                || variables.apply("ANSICON") != null || "ON".equals(variables.apply("ConEmuANSI"));
    }

    private static boolean salidaEsTerminal() {
        Console consola = System.console();
        if (consola == null) {
            return false;
        }
        try {
            // Desde Java 22 hay consola aunque la salida esté redirigida; isTerminal() lo distingue.
            return (Boolean) Console.class.getMethod("isTerminal").invoke(consola);
        } catch (NoSuchMethodException e) {
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static char[] leerClave() {
        Console consola = System.console();
        return consola == null ? null : consola.readPassword("Contraseña del archivo .p12: ");
    }
}
