package domain.port;

import domain.model.MovimientoInventario;
import java.util.List;

public interface IInventarioUseCase {

    /**
    * Consulta los materiales existentes en el inventario por medio de un record
    * Mostrando principalmente las existencias, la cantidsad total, el precio y 
    * el material con más cantidad dentro del inventario de cada local.
    */
    ResumenInventario consultarInventarioEstablecimiento(long establecimientoId);
 
    // Verifica si el local aun no tiene un inventario inicial
    boolean requiereInventarioInicial(long establecimientoId);
 
    /**
    * RF-25: El sistema deberá permitir capturar el inventario inicial de cada establecimiento
    * al momento de la instalación únicamente para el administrador de otro modo no se permitirá.
    */ 
    void capturarInventarioInicial(long establecimientoId, List<ExistenciaInicial> listaExistenciasIniciales);

    /**
    * RF-24: El sistema deberá permitir al administrador ajustar las existencias de un material
    * especificando el tipo de movimiento (entrada/agregar o salida/descontar), la cantidad y
    * el motivo. Si el ajuste resulta en un inventario negativo (menor a cero), el sistema
    * deberá rechazar la operación y notificar el error. Por cada ajuste exitoso, el sistema
    * registrará automáticamente la fecha, la hora y el nombre del usuario que realizó la modificación. 
    * También es necesaria la sesión administrativa.
    */
    void registrarAjusteInventario(AjusteInverarioInput datos);

    /**
    * RF-23: El sistema deberá registrar cada cambio de existencias como un movimiento con
    * material, cantidad, operación relacionada y fecha y hora.
    * RN-09 (Trazabilidad): Los movimientos de inventario nunca se eliminan, para poder 
    * explicar cualquier existencia registrada.
    * Además de implementar el kardex inmutable
    */
    List<MovimientoInventario> consultarMovimientosInventario(long idEstablecimiento, FiltroMovimientos filtro); 

}


