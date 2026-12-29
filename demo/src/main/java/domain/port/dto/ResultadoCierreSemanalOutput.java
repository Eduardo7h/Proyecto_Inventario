package domain.port.dto;

/**
 * Resultado integral tras ejecutar (o cancelar por falta de confirmación) el cierre
 * semanal de un establecimiento (RF-33, RF-34, RN-08, RN-10, RN-11, CU-05).
 *
 * @param cierreEjecutado                 {@code true} si el cierre se ejecutó de forma
 *                                        atómica; {@code false} si faltó confirmación
 *                                        expresa
 * @param periodoCerrado                  resumen consolidado del periodo cerrado;
 *                                        {@code null} si no se ejecutó
 * @param idNuevoPeriodoAbierto           identificador del nuevo periodo abierto con el
 *                                        inventario trasladado (RF-34b); {@code null}
 *                                        si no se ejecutó
 * @param respaldoPrevioVerificado        metadatos del respaldo obligatorio verificado
 *                                        antes del cierre (RF-33, RN-10); {@code null}
 *                                        si no se ejecutó
 * @param exportacionPdf                  resultado de exportar el corte en PDF (RF-34a);
 *                                        {@code null} si no se ejecutó
 * @param operacionesLiquidadasArchivadas cantidad de operaciones pagadas archivadas
 *                                        sin eliminarse (RF-34d, RN-11)
 * @param operacionesPendientesConservadas cantidad de operaciones pendientes que
 *                                        permanecen activas (RF-34c, RN-11)
 * @param mensaje                         resumen descriptivo para mostrar al usuario
 */
public record ResultadoCierreSemanalOutput(
        boolean cierreEjecutado,
        ResumenPeriodoOutput periodoCerrado,
        Long idNuevoPeriodoAbierto,
        InfoRespaldoOutput respaldoPrevioVerificado,
        ResultadoExportacionPdfOutput exportacionPdf,
        int operacionesLiquidadasArchivadas,
        int operacionesPendientesConservadas,
        String mensaje
) {
}
