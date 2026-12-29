package domain.port.dto;

import domain.model.EstadoPeriodo;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Resumen consolidado de un periodo semanal (abierto como vista previa o cerrado
 * para consulta histórica) (RF-30 a RF-34, RN-07, RN-08, RNF-04, RNF-10).
 *
 * @param idPeriodo                     identificador único del periodo semanal
 * @param establecimientoId             identificador del establecimiento dueño
 * @param estado                        {@link EstadoPeriodo#ABIERTO} o {@link EstadoPeriodo#CERRADO}
 * @param fechaInicio                   fecha y hora de apertura del periodo
 * @param fechaFin                      fecha y hora de fin del periodo; {@code null} si
 *                                      sigue abierto
 * @param fechaCierre                   fecha y hora en que se ejecutó el cierre;
 *                                      {@code null} si sigue abierto
 * @param totalComprasCentavos          total pagado de compras imputado a este periodo
 *                                      según {@code idPeriodoPago} (RF-32, RNF-04)
 * @param totalVentasCentavos           total pagado de ventas imputado a este periodo
 *                                      según {@code idPeriodoPago} (RF-32, RNF-04)
 * @param idMaterialMayorVolumen        identificador del material de mayor volumen o
 *                                      {@code null} si no hay movimientos
 * @param nombreMaterialMayorVolumen    nombre del material de mayor volumen o
 *                                      {@code null} si no hay movimientos
 * @param cantidadOperacionesPendientes número de operaciones pendientes activas (RF-34c)
 * @param idAdministradorCierre         identificador del administrador que ejecutó el
 *                                      cierre (RNF-10); {@code null} si sigue abierto
 * @param detallesPorMaterial           lista inmutable con el desglose por material
 */
public record ResumenPeriodoOutput(
        long idPeriodo,
        long establecimientoId,
        EstadoPeriodo estado,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        LocalDateTime fechaCierre,
        int totalComprasCentavos,
        int totalVentasCentavos,
        Long idMaterialMayorVolumen,
        String nombreMaterialMayorVolumen,
        int cantidadOperacionesPendientes,
        Long idAdministradorCierre,
        List<DetalleMaterialPeriodoOutput> detallesPorMaterial
) {
}
