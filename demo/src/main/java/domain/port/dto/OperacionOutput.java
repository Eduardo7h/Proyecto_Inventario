package domain.port.dto;

import domain.model.EstadoPago;
import domain.model.TipoOperacion;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Representación inmutable de una operación confirmada para vistas e historial.
 *
 * @param idOperacion                identificador único en persistencia
 * @param establecimientoId          identificador del establecimiento dueño
 * @param numeroConsecutivo          folio consecutivo compartido por local (RF-13, RN-12)
 * @param tipo                       {@link TipoOperacion#COMPRA} o {@link TipoOperacion#VENTA}
 * @param fechaRegistro              fecha y hora original de la operación (RF-20, RN-07)
 * @param nombreClienteOProveedor    nombre del cliente (venta) o proveedor (compra)
 * @param nombreTrabajador           nombre del trabajador responsable (RN-13)
 * @param totalCentavos              importe total en centavos (RNF-04)
 * @param estadoPago                 {@link EstadoPago#PAGADO} o {@link EstadoPago#PENDIENTE}
 * @param fechaPago                  fecha y hora de liquidación; {@code null} si sigue pendiente
 * @param responsablePago            nombre de quien liquidó; {@code null} si sigue pendiente
 * @param liquidadaDePeriodoAnterior {@code true} si nació en una semana anterior y se
 *                                   liquidó en la actual (RF-32, RN-07)
 * @param detalles                   lista inmutable de renglones congelados
 */
public record OperacionOutput(
        long idOperacion,
        long establecimientoId,
        int numeroConsecutivo,
        TipoOperacion tipo,
        LocalDateTime fechaRegistro,
        String nombreClienteOProveedor,
        String nombreTrabajador,
        int totalCentavos,
        EstadoPago estadoPago,
        LocalDateTime fechaPago,
        String responsablePago,
        boolean liquidadaDePeriodoAnterior,
        List<RenglonOperacionOutput> detalles
) {
}
