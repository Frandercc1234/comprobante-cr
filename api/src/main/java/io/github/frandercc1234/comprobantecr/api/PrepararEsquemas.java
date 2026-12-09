package io.github.frandercc1234.comprobantecr.api;

import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.xsd.CargadorEsquemas;
import io.github.frandercc1234.comprobantecr.xsd.EsquemaNoDisponibleException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

/**
 * Se usa al construir la imagen Docker, no en tiempo de ejecución: descarga los XSD oficiales con el mecanismo de
 * core (URL de {@code docs/fuentes.md}, User-Agent del proyecto, verificación del SHA-256), los copia a un
 * directorio y los vuelve a verificar desde ahí. Si algo falla, termina con código 1 y el build de la imagen falla.
 * La API arranca después con ese directorio ({@code XSD_DIR}) y nunca descarga nada.
 *
 * <p>Uso: {@code java -Duser.home=<temporal> -Dloader.main=...PrepararEsquemas -cp app.jar
 * org.springframework.boot.loader.launch.PropertiesLauncher <directorio-destino>}
 */
public final class PrepararEsquemas {

    private PrepararEsquemas() {}

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Uso: PrepararEsquemas <directorio-destino>");
            System.exit(2);
        }
        Path destino = Path.of(args[0]);
        try {
            // 1. Descarga a la caché del usuario (user.home) y verifica cada SHA-256.
            CargadorEsquemas descarga = new CargadorEsquemas((Path) null);
            for (TipoComprobante tipo : TipoComprobante.values()) {
                descarga.esquema(tipo);
            }
            // 2. Copia los archivos verificados, sin la carpeta del hash, al directorio de la imagen.
            Path cache = Path.of(System.getProperty("user.home"), ".comprobante-cr", "xsd");
            Files.createDirectories(destino);
            List<Path> archivos;
            try (Stream<Path> recorrido = Files.walk(cache, 2)) {
                archivos = recorrido.filter(p -> p.getFileName().toString().endsWith(".xsd")).toList();
            }
            for (Path archivo : archivos) {
                Files.copy(archivo, destino.resolve(archivo.getFileName().toString()),
                        StandardCopyOption.REPLACE_EXISTING);
            }
            // 3. Comprueba el directorio final como lo usará la API: sin red y verificando de nuevo los hashes.
            CargadorEsquemas final_ = new CargadorEsquemas(destino);
            for (TipoComprobante tipo : TipoComprobante.values()) {
                final_.esquema(tipo);
            }
            System.out.println("XSD del conjunto " + final_.conjunto() + " verificados en " + destino
                    + " (" + archivos.size() + " archivos)");
        } catch (EsquemaNoDisponibleException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
