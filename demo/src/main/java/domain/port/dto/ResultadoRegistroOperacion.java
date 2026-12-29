package domain.port.dto;

/**
 * Resultado devuelto tras confirmar una compra o venta, separando el éxito
 * transaccional del resultado de la impresora térmica (RF-29, RNF-09).
 *
 * @param operacion        operación ya persistida de forma atómica e inmutable
 * @param ticketImpreso    {@code true} si el ticket físico se imprimió correctamente
 * @param mensajeImpresion detalle de error si falló la impresora (para indicar que
 *                         puede reimprimirse desde historial); {@code null} si tuvo éxito
 */
public record ResultadoRegistroOperacion(
        OperacionOutput operacion,
        boolean ticketImpreso,
        String mensajeImpresion
) {
}
