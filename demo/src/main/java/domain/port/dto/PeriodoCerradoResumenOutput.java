package domain.port.dto;

import java.time.LocalDateTime;

/**
 * Vista resumida de un periodo semanal ya cerrado para el listado histórico
 * (RF-30, RF-34, RNF-04, RNF-10).
 *
 * @param idPeriodo                  identificador único del periodo cerrado
 * @param establecimientoId          identificador del establecimiento dueño
 * @param fechaInicio                fecha y hora de inicio del periodo
 * @param fechaFin                   fecha y hora de fin del periodo
 * @param fechaCierre                fecha y hora exacta en que se cerró el periodo
 * @param totalComprasCentavos       total pagado de compras del periodo en centavos
 * @param totalVentasCentavos        total pagado de ventas del periodo en centavos
 * @param nombreMaterialMayorVolumen nombre del material con mayor volumen o {@code null}
 * @param idAdministradorCierre      identificador del administrador responsable del cierre
 */
public record PeriodoCerradoResumenOutput(
        long idPeriodo,
        long establecimientoId,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        LocalDateTime fechaCierre,
        int totalComprasCentavos,
        int totalVentasCentavos,
        String nombreMaterialMayorVolumen,
        Long idAdministradorCierre
) {
}
