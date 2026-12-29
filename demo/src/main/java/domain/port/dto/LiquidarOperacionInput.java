package domain.port.dto;

/**
 * Datos de entrada para liquidar una operación pendiente de pago
 * (RF-18, RF-19, RN-06, RNF-04, CU-03).
 *
 * @param idOperacion           identificador único de la operación a liquidar
 * @param responsablePago       nombre de quien realizó o registró el pago (obligatorio)
 * @param montoRecibidoCentavos monto recibido en centavos enteros (RNF-04); debe cubrir
 *                              el importe total exacto de la operación (sin abonos parciales)
 * @param imprimirTicket        {@code true} si se desea imprimir un ticket con el nuevo
 *                              estado {@code PAGADO}
 */
public record LiquidarOperacionInput(
        long idOperacion,
        String responsablePago,
        int montoRecibidoCentavos,
        boolean imprimirTicket
) {
}
