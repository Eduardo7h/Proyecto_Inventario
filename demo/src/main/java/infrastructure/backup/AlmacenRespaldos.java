package infrastructure.backup;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class AlmacenRespaldos {

    private static final String PREFIJO = "respaldo_";
    private static final String EXTENSION = ".db";
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    // Devuelve los respaldos de la carpeta, del más reciente al más antiguo.
    public List<Path> listar(Path carpeta) throws IOException {
        if (!Files.isDirectory(carpeta)) {
            return List.of();
        }
        try (Stream<Path> archivos = Files.list(carpeta)) {
            return archivos
                    .filter(this::esRespaldo)
                    .sorted(Comparator.comparing(this::fechaDe).reversed())
                    .toList();
        }
    }

    // Un archivo cuenta como respaldo solo si su nombre tiene el formato esperado.
    public boolean esRespaldo(Path archivo) {
        try {
            fechaDe(archivo);
            return Files.isRegularFile(archivo);
        } catch (DateTimeParseException | StringIndexOutOfBoundsException e) {
            return false;
        }
    }

    public LocalDateTime fechaDe(Path archivo) {
        String nombre = archivo.getFileName().toString();
        if (!nombre.startsWith(PREFIJO) || !nombre.endsWith(EXTENSION)) {
            throw new DateTimeParseException("Nombre no válido", nombre, 0);
        }
        String texto = nombre.substring(PREFIJO.length(), nombre.length() - EXTENSION.length());
        return LocalDateTime.parse(texto, FORMATO_FECHA);
    }

    public void eliminar(Path respaldo) throws IOException {
        Files.deleteIfExists(respaldo);
    }

    // Copia el respaldo a otra carpeta (por ejemplo, una USB) y devuelve la copia.
    public Path copiar(Path respaldo, Path carpetaDestino) throws IOException {
        Files.createDirectories(carpetaDestino);
        Path destino = carpetaDestino.resolve(respaldo.getFileName());
        Path temporal = carpetaDestino.resolve(respaldo.getFileName() + ".parcial");
        Files.copy(respaldo, temporal, StandardCopyOption.REPLACE_EXISTING);
        Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }
}
