package infrastructure.backup;

import infrastructure.persistence.sqlite.ConexionSQLite;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class RespaldoSqlite {

    private final Path carpetaRespaldos;
    private final Path carpetaSeguridad;
    private final CreacionRespaldo creacion;
    private final AlmacenRespaldos almacen;
    private final RestauracionRespaldo restauracion;

    public RespaldoSqlite(ConexionSQLite conexion, Path rutaBaseDatos, Path carpetaRespaldos) {
        this.carpetaRespaldos = carpetaRespaldos;
        this.carpetaSeguridad = carpetaRespaldos.resolve("antes_de_restaurar");
        this.creacion = new CreacionRespaldo(conexion);
        this.almacen = new AlmacenRespaldos();
        this.restauracion = new RestauracionRespaldo(conexion, rutaBaseDatos);
    }

    public Path crearRespaldo() throws SQLException, IOException {
        return creacion.crear(carpetaRespaldos);
    }

    public List<Path> listarRespaldos() throws IOException {
        return almacen.listar(carpetaRespaldos);
    }

    public Optional<LocalDateTime> fechaUltimoRespaldo() throws IOException {
        return listarRespaldos().stream().findFirst().map(almacen::fechaDe);
    }

    public void eliminarRespaldo(Path respaldo) throws IOException {
        almacen.eliminar(respaldo);
    }

    public Path copiarRespaldo(Path respaldo, Path carpetaDestino) throws IOException {
        return almacen.copiar(respaldo, carpetaDestino);
    }

    public void restaurarRespaldo(Path respaldo) throws SQLException, IOException {
        restauracion.restaurar(respaldo, carpetaSeguridad);
    }
}
