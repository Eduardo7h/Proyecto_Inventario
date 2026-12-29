package domain.port.dto;

/**
 * Resumen de inventario por material dentro de un periodo semanal (RF-31, RNF-04).
 *
 * <p>
 * Cumple la fórmula:
 * {@code existenciaFinal = existenciaInicial + cantidadComprada - cantidadVendida + cantidadAjustes}.
 * </p>
 *
 * @param idMaterial        identificador del material
 * @param nombreMaterial    nombre del material
 * @param unidad            {@code "Kg"} o {@code "Pz"}
 * @param existenciaInicial existencia al inicio del periodo (gramos o piezas enteras)
 * @param cantidadComprada  total comprado en el periodo (gramos o piezas enteras)
 * @param cantidadVendida   total vendido en el periodo (gramos o piezas enteras)
 * @param cantidadAjustes   ajuste neto con signo del periodo (positivo o negativo)
 * @param existenciaFinal   existencia al cierre o proyectada (gramos o piezas enteras)
 */
public record DetalleMaterialPeriodoOutput(
        long idMaterial,
        String nombreMaterial,
        String unidad,
        int existenciaInicial,
        int cantidadComprada,
        int cantidadVendida,
        int cantidadAjustes,
        int existenciaFinal
) {
}
