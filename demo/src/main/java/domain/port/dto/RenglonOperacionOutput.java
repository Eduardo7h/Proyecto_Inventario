package domain.port.dto;

/**
 * Representación inmutable de un renglón ya registrado dentro de una operación.
 *
 * @param idMaterial             identificador del material
 * @param nombreMaterial         nombre histórico congelado del material
 * @param cantidad               gramos ({@code "Kg"}) o piezas ({@code "Pz"})
 * @param unidad                 {@code "Kg"} o {@code "Pz"}
 * @param precioUnitarioCentavos precio unitario congelado en centavos (RF-08, RN-03)
 * @param subtotalCentavos       subtotal congelado en centavos (RNF-04)
 * @param capturaManual          indica captura manual para auditoría interna;
 *                               <strong>no debe imprimirse en el ticket (RF-11)</strong>
 * @param precioAcordadoAplicado {@code true} si se usó un precio acordado en venta
 */
public record RenglonOperacionOutput(
        long idMaterial,
        String nombreMaterial,
        int cantidad,
        String unidad,
        int precioUnitarioCentavos,
        int subtotalCentavos,
        boolean capturaManual,
        boolean precioAcordadoAplicado
) {
}
