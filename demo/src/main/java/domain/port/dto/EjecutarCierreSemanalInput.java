package domain.port.dto;

/**
 * Datos de entrada para ejecutar manualmente el cierre semanal de un establecimiento
 * (RF-33, RF-34, RN-10, CU-05).
 *
 * @param establecimientoId   identificador del establecimiento activo
 * @param confirmacionExpresa {@code true} solo cuando el Administrador confirmó
 *                            expresamente el cierre; si es {@code false} no se modifica
 *                            ningún dato (RN-10, CU-05 3a)
 * @param rutaDestinoPdf      ruta donde se exportará el archivo PDF del corte semanal
 *                            (RF-34a)
 */
public record EjecutarCierreSemanalInput(
        long establecimientoId,
        boolean confirmacionExpresa,
        String rutaDestinoPdf
) {
}
