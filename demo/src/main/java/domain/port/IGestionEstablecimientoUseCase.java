package domain.port;

import domain.model.Establecimiento;
import java.util.List;

public interface IGestionEstablecimientoUseCase {
  
   /**
   * RF-01: Al iniciar, el sistema deberá solicitar mediante una pantalla la selección de un
   * establecimiento y cargar únicamente sus datos operativos.
   */  
   List<Establecimiento> listarEstablecimientos();

   /**
   * RF-02: El sistema deberá mostrar en todo momento el establecimiento activo.
   */
   Establecimiento seleccionarEstablecimiento(long idEstablecimiento);

   /**
   * RN-01 (Establecimientos): Cada operación, ajuste y periodo pertenece a un único
   * establecimiento, y los inventarios de ambos establecimientos son independientes.
   */
    Establecimiento obtenerEstablecimientoActivo();

}
