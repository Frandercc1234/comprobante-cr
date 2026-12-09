package io.github.frandercc1234.comprobantecr.cli;

import io.github.frandercc1234.comprobantecr.Firmador;
import io.github.frandercc1234.comprobantecr.firma.FirmaException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(name = "firmar", description = "Firma un comprobante con XAdES-EPES, en esta máquina.",
        footer = {"%nLa contraseña del .p12 se toma de la variable FE_P12_CLAVE o se pide por consola sin eco.",
            "Nunca se pasa como argumento. No se sobrescriben archivos existentes."})
final class Firmar extends Comando {

    static final String VARIABLE_CLAVE = "FE_P12_CLAVE";

    @Parameters(index = "0", paramLabel = "<entrada.xml>", description = "Comprobante sin firma.")
    String entrada;

    @Option(names = "--p12", required = true, paramLabel = "<archivo.p12>", description = "Llave y certificado.")
    String p12;

    @Option(names = "--salida", paramLabel = "<firmado.xml>",
            description = "Archivo nuevo (por defecto <entrada>-firmado.xml).")
    String salida;

    Firmar(Entorno entorno) {
        super(entorno);
    }

    @Override
    public Integer call() {
        byte[] xml = Archivos.leer(entrada);
        Path llave = Archivos.ruta(p12);
        if (!Files.isRegularFile(llave)) {
            // Sin repetir el valor: quien confunda --p12 con la contraseña no debe verla en los registros.
            throw new ErrorDeUso("No existe el archivo .p12 indicado en --p12.");
        }
        Path destino = destino();
        // Se comprueba antes de pedir la contraseña; la entrada ya existe, así que tampoco se puede pisar.
        Archivos.exigirDestinoLibre(destino);
        try {
            Archivos.crear(destino, firmador(llave).firmar(xml));
        } catch (FirmaException e) {
            throw new ErrorDeUso(e.getMessage());
        }
        entorno.out().println("Firmado: " + Texto.limpiar(destino.toString()));
        return VALIDO;
    }

    private Path destino() {
        if (salida != null) {
            return Archivos.ruta(salida);
        }
        Path origen = Archivos.ruta(entrada);
        String nombre = origen.getFileName().toString();
        if (nombre.toLowerCase(Locale.ROOT).endsWith(".xml")) {
            nombre = nombre.substring(0, nombre.length() - ".xml".length());
        }
        return origen.resolveSibling(nombre + "-firmado.xml");
    }

    /** Abre el .p12 y borra la contraseña apenas se usa. */
    private Firmador firmador(Path llave) {
        String variable = entorno.variables().apply(VARIABLE_CLAVE);
        char[] clave = variable != null ? variable.toCharArray() : entorno.consola().get();
        if (clave == null) {
            throw new ErrorDeUso("No hay consola para pedir la contraseña: defina la variable " + VARIABLE_CLAVE + ".");
        }
        try {
            return Firmador.desdeP12(llave, clave);
        } finally {
            Arrays.fill(clave, '\0');
        }
    }
}
