package domain.port;

import domain.port.dto.EjecutarCierreSemanalInput;
import domain.port.dto.PeriodoCerradoResumenOutput;
import domain.port.dto.ResumenPeriodoOutput;
import domain.port.dto.ResultadoCierreSemanalOutput;
import domain.port.dto.ResultadoExportacionPdfOutput;
import java.util.List;

/**
 *Puerto de entrada para la consulta, cierre y exportación de reportes 
 * de periodos semanales 
 *
 * Define el contrato que usara CierreYRespaldosController asi como 
 * la sección HistoryController 
 */
public interface ICierreSemanalUseCase {

    /**
     * Obtiene (solo lectura) la vista previa del periodo semanal abierto actual del
     * establecimiento indicado.
     * 
     * @param establecimientoId identificador del establecimiento activo
     * @return resumen consolidado del periodo abierto
     * @throws domain.exception.EstablecimientoNoSeleccionadoException si el establecimiento existe o 
     * no está activo
     * @throws domain.exception.PeriodoNoAbiertoException si no hay un periodo semanal abierto 
     */
    ResumenPeriodoOutput obtenerResumenPeriodoActual(long establecimientoId);

    /**
     * Ejecuta el cierre semanal del periodo abierto de forma atómica, previa
     * confirmación expresa del Administrador y respaldo verificado obligatorio
     *
     * @param input establecimiento, confirmación expresa y ruta destino del PDF
     * @return resultado completo del cierre(periodo cerrado, nuevo periodo abierto,
     *         respaldo previo, exportación PDF y conteo de operaciones archivadas/activas).
     * @throws domain.exception.AccesoNoAutorizadoException si no hay sesión de Administradorautenticada (RN-02, RNF-06)
     * @throws domain.exception.EstablecimientoNoSeleccionadoException si el establecimiento no existe o no está activo (RF-01,RN-01)
     * @throws domain.exception.PeriodoNoAbiertoException si no hay un periodo semanal abierto (CU-05)
     * @throws domain.exception.RespaldoRequeridoParaCierreException   si falla la generación verificación del respaldo
     *  previo (RF-33, RN-10, CU-05 5a)
     * @throws IllegalArgumentException  si input es nulo o la ruta PDF no es válida
     */
    ResultadoCierreSemanalOutput ejecutarCierreSemanal(EjecutarCierreSemanalInput input);

    /**
     * Lista (solo lectura) los periodos semanales cerrados del establecimiento
     * indicado, ordenados del más reciente al más antiguo
     *
     * @param establecimientoId identificador del establecimiento activo
     * @return lista inmutable de resúmenes de periodos cerrados
     * @throws domain.exception.EstablecimientoNoSeleccionadoException si el establecimiento no existe o no
     *  está activo (RF-01,RN-01)
     */
    List<PeriodoCerradoResumenOutput> listarPeriodosCerrados(long establecimientoId);

    /**
     * Obtiene (solo lectura) el detalle completo de un periodo semanal cerrado,
     * incluyendo el desglose por material, totales pagados y auditoría del cierre
     *
     * @param idPeriodo identificador único del periodo cerrado
     * @return resumen detallado del periodo solicitado
     * @throws IllegalArgumentException si no existe un periodo con idPeriodo
     */
    ResumenPeriodoOutput obtenerDetallePeriodoCerrado(long idPeriodo);

    /**
     * Exporta a formato PDF el reporte correspondiente a un periodo semanal cerrado en
     * la ruta indicada.
     *
     * Operación exclusiva de la sesión de Administrador autenticada.
     *
     * @param idPeriodo      identificador único del periodo a exportar
     * @param rutaDestinoPdf ruta destino del archivo PDF
     * @return resultado indicando si el archivo se generó correctamente o el error
     * @throws domain.exception.AccesoNoAutorizadoException si no hay sesión de Administrador autenticada (RN-02, RNF-06)
     * @throws IllegalArgumentException si no existe un periodo con idPeriodo o @code rutaDestinoPdf} es
     * nula o está en blanco
     */
    ResultadoExportacionPdfOutput exportarReportePeriodoPdf(
            long idPeriodo,
            String rutaDestinoPdf);
}
