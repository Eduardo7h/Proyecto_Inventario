package domain.port.dto;

/**
 * Resultado devuelto tras liquidar una operación pendiente, separando el éxito
 * transaccional del pago respecto al resultado opcional de la impresora térmica
 * (RF-18, RF-29, RF-32, RNF-09).
 *
 * @param operacion           operación ya actualizada a {@code PAGADO}, conservando su
 *                            fecha original y registrando {@code fechaPago} y
 *                            {@code responsablePago}
 * @param idPeriodoPago       identificador del periodo semanal abierto en el que se
 *                            imputó financieramente el pago (RF-32, RN-07)
 * @param impresionSolicitada {@code true} si el usuario solicitó imprimir comprobante
 * @param ticketImpreso       {@code true} si el ticket se imprimió correctamente;
 *                            {@code false} si no se solicitó o si falló la impresora
 * @param mensajeImpresion    descripción del fallo si la impresora falló (para indicar
 *                            que puede reimprimirse desde el historial); {@code null}
 *                            si no hubo error o no se solicitó impresión
 */
public record ResultadoLiquidacionPago(
        OperacionOutput operacion,
        long idPeriodoPago,
        boolean impresionSolicitada,
        boolean ticketImpreso,
        String mensajeImpresion
) {
}
