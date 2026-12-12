package infrastructure.backup;

import infrastructure.persistence.sqlite.ConexionSQLite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class CreacionRespaldo {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private final ConexionSQLite conexionOrigen;

    public CreacionRespaldo(ConexionSQLite conexionOrigen) {
        this.conexionOrigen = conexionOrigen;
    }

    public Path crear(Path carpetaDestino) throws SQLException, IOException {
        Files.createDirectories(carpetaDestino);

        String fecha = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).format(FORMATO_FECHA);
        Path respaldo = carpetaDestino.resolve("respaldo_" + fecha + ".db");

        try (Connection conexion = conexionOrigen.abrir();
             PreparedStatement sentencia = conexion.prepareStatement("VACUUM INTO ?")) {
            sentencia.setString(1, respaldo.toAbsolutePath().toString());
            sentencia.execute();
        }

        if (!esValido(respaldo)) {
            Files.deleteIfExists(respaldo);
            throw new IOException("El respaldo no superó la verificación de integridad");
        }
        return respaldo;
    }

    public static boolean esValido(Path respaldo) throws SQLException, IOException {
        if (!Files.exists(respaldo) || Files.size(respaldo) == 0) {
            return false;
        }
        try (Connection conexion = new ConexionSQLite(respaldo).abrir();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery("PRAGMA integrity_check")) {
            return resultado.next() && "ok".equals(resultado.getString(1));
        }
    }
}
