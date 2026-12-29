package domain.port.dto;

/**
 * Renglón de entrada para registrar una venta (permite precio acordado solo como Admin).
 *
 * @param idMaterial             identificador del material activo
 * @param cantidad               gramos enteros si {@code unidad} es {@code "Kg"}, o
 *                               piezas enteras si es {@code "Pz"} (RNF-04)
 * @param unidad                 {@code "Kg"} o {@code "Pz"}
 * @param capturaManual          {@code true} si el peso se capturó manualmente por
 *                               falla de báscula (RF-11; no se imprime en el ticket)
 * @param precioAcordadoCentavos precio unitario acordado opcional en centavos (&gt; 0);
 *                               si es {@code null} se usa {@code Material.precioVentaCentavos}
 */
public record LineaVentaInput(
        long idMaterial,
        int cantidad,
        String unidad,
        boolean capturaManual,
        Integer precioAcordadoCentavos
) {
}
