package domain.port.dto;

import domain.model.EstadoPago;

/**
 * Resultado de la solicitud de reimpresión de un ticket desde el historial
 * (RF-28, RF-29, RNF-09).
 *
 * @param exito             {@code true} si la impresora emitió la copia correctamente
 * @param idOperacion       identificador de la operación solicitada
 * @param numeroConsecutivo folio consecutivo impreso en el ticket
 * @param estadoPagoVigente estado de pago actual reflejado en el comprobante
 * @param esCopia           siempre {@code true} al tratarse de una reimpresión
 * @param mensajeError      descripción del fallo si {@code exito == false}; {@code null}
 *                          en caso contrario
 */
public record ResultadoImpresionTicket(
        boolean exito,
        long idOperacion,
        int numeroConsecutivo,
        EstadoPago estadoPagoVigente,
        boolean esCopia,
        String mensajeError
) {
}
