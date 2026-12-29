package domain.port.dto;

/**
 * Resultado del cálculo centralizado de un renglón (RF-12, RNF-04).
 *
 * @param idMaterial             identificador del material
 * @param nombreMaterial         nombre vigente del material en catálogo
 * @param cantidad               cantidad en gramos ({@code "Kg"}) o piezas ({@code "Pz"})
 * @param unidad                 {@code "Kg"} o {@code "Pz"}
 * @param precioUnitarioCentavos precio unitario aplicado en centavos
 * @param subtotalCentavos       importe del renglón en centavos con redondeo único
 * @param precioAcordadoAplicado {@code true} si se aplicó un precio acordado distinto
 *                               al catálogo (solo posible en {@code VENTA} como Admin)
 */
public record DetalleCalculoOutput(
        long idMaterial,
        String nombreMaterial,
        int cantidad,
        String unidad,
        int precioUnitarioCentavos,
        int subtotalCentavos,
        boolean precioAcordadoAplicado
) {
}
