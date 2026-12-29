package domain.port;

import domain.model.EstadoPago;
import domain.port.dto.LiquidarOperacionInput;
import domain.port.dto.OperacionOutput;
import domain.port.dto.ResultadoLiquidacionPago;
import java.util.List;

/**
 * Puerto de entrada para la gestión de pagos de operaciones previamente registradas.
 *
 * Define el contrato que consumen PendientesController y HistoryController y que deberá 
 * implementar el servicio correspondiente en application/service, garantizando independencia respecto a JavaFX, SQLite y
 * el hardware de impresión.
 *
 */
public interface IGestionPagosUseCase {

    /**
     * Lista (solo lectura) todas las operaciones con estado
     * EstadoPago #PENDIENTE pertenecientes al establecimiento indicado,
     * incluyendo las de semanas anteriores y conservando su fecha original
     * (RF-20, RN-01, RN-07, CU-03).
     *
     * @param establecimientoId identificador del establecimiento activo
     * @return lista inmutable de operaciones pendientes con su fecha original de registro
     * @throws domain.exception.EstablecimientoNoSeleccionadoException si el establecimiento no existe o no está activo (RF-01,RN-01)
     */
    List<OperacionOutput> listarOperacionesPendientes(long establecimientoId);

    /**
     * Liquida una operación pendiente cambiándola de forma definitiva e irreversible de
     * EstadoPago #PENDIENTE a EstadoPago #PAGADO, registrando el
     * responsable del pago, la fecha/hora exacta y el periodo semanal abierto en que se
     * realiza el pago idPeriodoPago
     * (<strong>RF-17 a RF-21, RF-32, RN-06, RN-07, RNF-10, CU-03</strong>).
     *
     * @param input datos de liquidación (operación, responsable, monto exacto en centavos e indicador de impresión opcional)
     * @return resultado con la operación actualizada, el periodo de imputación y el estado de la impresión solicitada
     * @throws domain.exception.PeriodoNoAbiertoException si no existe un periodo semanal abierto para registrar el pago (RF-32, CU-05)
     * @throws domain.exception.OperacionYaPagadaException si la operación ya se encontraba en estado PAGADO (RF-21,RN-06)
     * @throws domain.exception.DatosOperacionIncompletosException si falta el nombre del responsable de pago (RF-18)
     * @throws domain.exception.PagoParcialNoPermitidoException si el monto recibido en
     * centavos es menor (o no cubre) el total exacto de la operación (RF-19,RN-06, CU-03 2a)
     * @throws IllegalArgumentException si input es nulo o no existe una operación con idOperacion
     */
    ResultadoLiquidacionPago liquidarOperacionPendiente(LiquidarOperacionInput input);
}
