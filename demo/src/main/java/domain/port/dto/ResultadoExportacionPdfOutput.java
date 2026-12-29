package domain.port.dto;

/**
 * Resultado de intentar exportar a PDF el reporte de un periodo semanal cerrado
 * (RF-33, RF-34a).
 *
 * @param exportado      {@code true} si el PDF se generó y guardó correctamente
 * @param idPeriodo      identificador del periodo exportado
 * @param rutaArchivoPdf ruta final del archivo PDF generado
 * @param mensajeError   descripción del fallo si {@code exportado == false};
 *                       {@code null} si tuvo éxito
 */
public record ResultadoExportacionPdfOutput(
        boolean exportado,
        long idPeriodo,
        String rutaArchivoPdf,
        String mensajeError
) {
}
