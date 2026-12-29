package domain.port.dto;

import domain.model.EstadoPago;
import java.util.List;

/**
 * Datos de entrada para registrar una venta (RF-10, RF-18, RN-01, RN-13, CU-02).
 *
 * @param establecimientoId identificador del establecimiento activo
 * @param cliente           nombre del cliente o mayorista
 * @param trabajador        nombre del trabajador responsable del registro
 * @param detalles          lista no vacía de renglones de venta
 * @param estadoPago        estado inicial ({@link EstadoPago#PAGADO} o {@link EstadoPago#PENDIENTE})
 * @param responsablePago   nombre de quien realizó/registró el pago; obligatorio si
 *                          {@code estadoPago == PAGADO}
 */
public record RegistrarVentaInput(
        long establecimientoId,
        String cliente,
        String trabajador,
        List<LineaVentaInput> detalles,
        EstadoPago estadoPago,
        String responsablePago
) {
}
