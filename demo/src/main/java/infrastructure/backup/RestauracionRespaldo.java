package infrastructure.backup;

import infrastructure.persistence.sqlite.ConexionSQLite;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class RestauracionRespaldo {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private final ConexionSQLite conexion;
    private final Path rutaBaseDatos;

    public RestauracionRespaldo(ConexionSQLite conexion, Path rutaBaseDatos) {
        this.conexion = conexion;
        this.rutaBaseDatos = rutaBaseDatos;
    }

    // Quien llame debe haber cerrado antes todas las conexiones a la base.
    // Devuelve la copia de seguridad del estado anterior (null si no había base).
    public Path restaurar(Path respaldo, Path carpetaSeguridad) throws SQLException, IOException {
        if (!CreacionRespaldo.esValido(respaldo)) {
            throw new IOException("El respaldo elegido no es válido; no se modificó nada");
        }
        Path copiaSeguridad = guardarCopiaDeSeguridad(carpetaSeguridad);
        try {
            reemplazarBaseDatos(respaldo);
            if (!CreacionRespaldo.esValido(rutaBaseDatos)) {
                throw new IOException("La base restaurada no pasó la verificación");
            }
        } catch (IOException | SQLException e) {
            if (copiaSeguridad != null) {
                reemplazarBaseDatos(copiaSeguridad);
            }
            throw e;
        }
        return copiaSeguridad;
    }

    private Path guardarCopiaDeSeguridad(Path carpetaSeguridad) throws IOException {
        if (!Files.exists(rutaBaseDatos)) {
            return null;
        }
        Files.createDirectories(carpetaSeguridad);
        String fecha = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).format(FORMATO_FECHA);
        Path destino = carpetaSeguridad.resolve("antes_de_restaurar_" + fecha + ".db");
        try (Connection c = conexion.abrir();
             PreparedStatement s = c.prepareStatement("VACUUM INTO ?")) {
            s.setString(1, destino.toAbsolutePath().toString());
            s.execute();
        } catch (SQLException e) {
            // Si la base actual está dañada (quizá por eso se restaura), copia el archivo tal cual.
            Files.deleteIfExists(destino);
            Files.copy(rutaBaseDatos, destino);
        }
        return destino;
    }

    private void reemplazarBaseDatos(Path origen) throws IOException {
        Path temporal = rutaBaseDatos.resolveSibling(rutaBaseDatos.getFileName() + ".restaurando");
        Files.copy(origen, temporal, StandardCopyOption.REPLACE_EXISTING);
        Files.deleteIfExists(rutaBaseDatos.resolveSibling(rutaBaseDatos.getFileName() + "-wal"));
        Files.deleteIfExists(rutaBaseDatos.resolveSibling(rutaBaseDatos.getFileName() + "-shm"));
        Files.move(temporal, rutaBaseDatos, StandardCopyOption.REPLACE_EXISTING);
    }
}
