package infrastructure.persistence.sqlite;

import java.nio.file.Path;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionSQLite {

    private final String url;

    public ConexionSQLite(Path rutaBaseDatos) {
        this.url = "jdbc:sqlite:" + rutaBaseDatos.toAbsolutePath();
    }

    public Connection abrir() throws SQLException {
        Connection conexion = DriverManager.getConnection(url);
        try (Statement sentencia = conexion.createStatement()) {
	    // Activa las llaves foráneas 
            sentencia.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conexion.close();
            throw e;
        }
        return conexion;
    }
}
