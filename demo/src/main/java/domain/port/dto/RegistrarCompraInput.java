package domain.port.dto;

import domain.model.EstadoPago;
import java.util.List;

/**
 * Datos de entrada para registrar una compra (RF-09, RF-18, RN-01, RN-13, CU-01).
 *
 * @param establecimientoId identificador del establecimiento activo
 * @param proveedor         nombre del proveedor o recolector
 * @param trabajador        nombre del trabajador responsable del registro
 * @param detalles          lista no vacía de renglones de compra
 * @param estadoPago        estado inicial ({@link EstadoPago#PAGADO} o {@link EstadoPago#PENDIENTE})
 * @param responsablePago   nombre de quien realizó/registró el pago; obligatorio si
 *                          {@code estadoPago == PAGADO}
 */
public record RegistrarCompraInput(
        long establecimientoId,
        String proveedor,
        String trabajador,
        List<LineaCompraInput> detalles,
        EstadoPago estadoPago,
        String responsablePago
) {
}
