package domain.port.dto;

import domain.model.TipoOperacion;

/**
 * Datos necesarios para cotizar un renglón sin efectos secundarios (RF-12, RNF-04).
 *
 * @param idMaterial             identificador del material del catálogo compartido
 * @param tipoOperacion          {@link TipoOperacion#COMPRA} o {@link TipoOperacion#VENTA}
 * @param cantidad               gramos enteros si {@code unidad} es {@code "Kg"}, o
 *                               piezas enteras si es {@code "Pz"} (debe ser &gt; 0)
 * @param unidad                 {@code "Kg"} o {@code "Pz"}
 * @param precioAcordadoCentavos precio unitario acordado opcional en centavos; solo
 *                               admitido en {@code VENTA} (&gt; 0) con sesión Admin
 */
public record CalcularImporteInput(
        long idMaterial,
        TipoOperacion tipoOperacion,
        int cantidad,
        String unidad,
        Integer precioAcordadoCentavos
) {
}
