package io.github.frandercc1234.comprobantecr.cli;

import io.github.frandercc1234.comprobantecr.lectura.LectorSeguro;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

/** Lectura con tope y escritura sin archivos a medias. */
final class Archivos {

    private Archivos() {}

    static Path ruta(String texto) {
        try {
            return Path.of(texto);
        } catch (InvalidPathException e) {
            throw new ErrorDeUso("La ruta no es válida: " + texto);
        }
    }

    /** Lee como máximo el límite de la librería (10 MiB) más un byte: un archivo gigante no se carga entero. */
    static byte[] leer(String texto) {
        Path ruta = ruta(texto);
        if (Files.isDirectory(ruta)) {
            throw new ErrorDeUso("Es un directorio, no un archivo: " + texto);
        }
        int maximo = Math.toIntExact(LectorSeguro.TAMANO_MAXIMO_POR_DEFECTO);
        byte[] bytes;
        try (InputStream in = Files.newInputStream(ruta)) {
            bytes = in.readNBytes(maximo + 1);
        } catch (NoSuchFileException e) {
            throw new ErrorDeUso("No existe el archivo: " + texto);
        } catch (AccessDeniedException e) {
            throw new ErrorDeUso("Sin permiso para leer: " + texto);
        } catch (IOException e) {
            throw new ErrorDeUso("No se pudo leer el archivo: " + texto);
        }
        if (bytes.length > maximo) {
            throw new ErrorDeUso("El archivo supera el máximo de " + maximo + " bytes: " + texto);
        }
        return bytes;
    }

    /** Falla si no se puede crear {@code destino}: ya existe (nunca se sobrescribe) o falta su directorio. */
    static void exigirDestinoLibre(Path destino) {
        if (Files.exists(destino, LinkOption.NOFOLLOW_LINKS)) {
            throw new ErrorDeUso("Ya existe y no se sobrescribe: " + destino + ". Use --salida con otro nombre.");
        }
        if (!Files.isDirectory(destino.toAbsolutePath().getParent())) {
            throw new ErrorDeUso("No existe el directorio de salida de: " + destino);
        }
    }

    /** Escribe a un temporal del mismo directorio y lo renombra: el destino queda completo o no existe. */
    static void crear(Path destino, byte[] contenido) {
        Path temporal = destino.toAbsolutePath().resolveSibling(".fe-" + UUID.randomUUID() + ".tmp");
        try {
            try {
                Files.write(temporal, contenido, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                // Sin REPLACE_EXISTING ni ATOMIC_MOVE: si el destino apareció entretanto, falla.
                Files.move(temporal, destino);
            } finally {
                Files.deleteIfExists(temporal);
            }
        } catch (FileAlreadyExistsException e) {
            throw new ErrorDeUso("Ya existe y no se sobrescribe: " + destino);
        } catch (IOException e) {
            throw new ErrorDeUso("No se pudo escribir: " + destino);
        }
    }
}
