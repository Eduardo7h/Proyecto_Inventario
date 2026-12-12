package infrastructure.persistence.sqlite;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

public class InicializadorBaseDatos {

    private static final String RECURSO_ESQUEMA = "/database/schema.sql";

    private final ConexionSQLite conexionSqlite;

    public InicializadorBaseDatos(ConexionSQLite conexionSqlite) {
        this.conexionSqlite = conexionSqlite;
    }

    public void inicializar() throws SQLException, IOException {
        String[] sentencias = leerEsquema();
        try (Connection conexion = conexionSqlite.abrir()) {
            try (Statement sentencia = conexion.createStatement()) {
                sentencia.execute("PRAGMA journal_mode = WAL");
            }
            conexion.setAutoCommit(false);
            try (Statement sentencia = conexion.createStatement()) {
                for (String sql : sentencias) {
                    sentencia.execute(sql);
                }
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    private String[] leerEsquema() throws IOException {
        try (InputStream entrada = InicializadorBaseDatos.class.getResourceAsStream(RECURSO_ESQUEMA)) {
            if (entrada == null) {
                throw new IOException("No se encontró el recurso " + RECURSO_ESQUEMA);
            }
            String texto = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            StringBuilder sinComentarios = new StringBuilder();
            for (String linea : texto.split("\n")) {
                if (!linea.trim().startsWith("--")) {
                    sinComentarios.append(linea).append('\n');
                }
            }
            return Arrays.stream(sinComentarios.toString().split(";"))
                    .map(String::trim)
                    .filter(sql -> !sql.isEmpty())
                    .toArray(String[]::new);
        }
    }
}
