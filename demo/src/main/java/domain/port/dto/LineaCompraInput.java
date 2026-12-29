package domain.port.dto;

/**
 * Renglón de entrada para registrar una compra (siempre usa precio del catálogo).
 *
 * @param idMaterial    identificador del material activo
 * @param cantidad      gramos enteros si {@code unidad} es {@code "Kg"}, o piezas
 *                      enteras si es {@code "Pz"} (RNF-04)
 * @param unidad        {@code "Kg"} o {@code "Pz"}
 * @param capturaManual {@code true} si el peso se capturó manualmente por falla de
 *                      báscula (RF-11; se audita en el registro, no en el ticket)
 */
public record LineaCompraInput(
        long idMaterial,
        int cantidad,
        String unidad,
        boolean capturaManual
) {
}
