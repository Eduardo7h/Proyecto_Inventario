package domain.port;

import domain.port.dto.InfoRespaldoOutput;
import domain.port.dto.ResultadoRespaldoAutomaticoOutput;
import domain.port.dto.ResultadoRestauracionOutput;
import java.util.List;

/**
 * Puerto de entrada para la gestión de respaldos y restauración de la base de datos
 * local SQLite.
 *
 * <p>
 * Define el contrato que consumen {@code CierreYRespaldosController} y el componente
 * programador de respaldos diarios en segundo plano, manteniendo desacoplado el
 * dominio respecto a SQLite ({@code VACUUM INTO}), el sistema de archivos y la
 * interfaz JavaFX (<strong>RNF-11</strong>).
 * </p>
 *
 * <p>
 * <strong>Trazabilidad SRS:</strong> RF-35 a RF-38, RN-02, RN-10, RNF-06, RNF-08,
 * RNF-10, RNF-11 y CU-06.
 * </p>
 */
public interface IRespaldoUseCase {

    /**
     * Genera manualmente un respaldo consistente de SQLite mediante
     * {@code VACUUM INTO} y verifica su integridad antes de darlo por válido
     * (<strong>RF-35, RN-02, RNF-06, RNF-10</strong>).
     *
     * <p>
     * Operación exclusiva de la sesión de Administrador autenticada.
     * </p>
     *
     * @return metadatos inmutables del respaldo recién creado y verificado
     * @throws domain.exception.AccesoNoAutorizadoException si no hay sesión de
     *                                                      Administrador autenticada
     *                                                      (RN-02, RNF-06)
     * @throws IllegalStateException                        si no fue posible generar o
     *                                                      verificar el respaldo
     */
    InfoRespaldoOutput generarRespaldoManual();

    /**
     * Ejecuta el respaldo automático diario mediante {@code VACUUM INTO}, verifica su
     * integridad y depura los respaldos cuya antigüedad supere los 30 días
     * (<strong>RF-35, RF-36, RNF-08</strong>).
     *
     * <p>
     * Pensado para invocarse desde el programador automático en segundo plano, sin
     * requerir sesión interactiva de Administrador.
     * </p>
     *
     * @return resultado con el nuevo respaldo generado y la cantidad de respaldos
     *         antiguos depurados
     * @throws IllegalStateException si ocurre un fallo al crear o verificar el respaldo
     */
    ResultadoRespaldoAutomaticoOutput ejecutarRespaldoAutomaticoDiario();

    /**
     * Lista (solo lectura) los respaldos válidos disponibles en la carpeta configurada,
     * ordenados del más reciente al más antiguo (<strong>RF-35, RF-36</strong>).
     *
     * @return lista inmutable de respaldos disponibles
     */
    List<InfoRespaldoOutput> listarRespaldosDisponibles();

    /**
     * Configura la carpeta donde se almacenarán y consultarán los respaldos; se
     * recomienda una unidad distinta al disco principal
     * (<strong>RF-38, RN-02, RNF-06</strong>).
     *
     * <p>
     * Operación exclusiva de la sesión de Administrador autenticada.
     * </p>
     *
     * @param nuevaRuta ruta de la carpeta destino de respaldos
     * @throws domain.exception.AccesoNoAutorizadoException si no hay sesión de
     *                                                      Administrador autenticada
     *                                                      (RN-02, RNF-06)
     * @throws IllegalArgumentException                     si {@code nuevaRuta} es nula,
     *                                                      está en blanco o no es una
     *                                                      ruta válida/escribible
     */
    void configurarRutaRespaldos(String nuevaRuta);

    /**
     * Restaura la base de datos a partir de un respaldo seleccionado, exigiendo
     * confirmación expresa y guardando previamente una copia de seguridad del estado
     * actual (<strong>RF-37, RN-02, RNF-06, RNF-08, RNF-10, CU-06</strong>).
     *
     * <p>
     * Si {@code confirmacionExpresa} es {@code false}, no se realiza ningún cambio y se
     * devuelve {@code restaurado = false} (CU-06 3a). Si la restauración falla, se
     * recupera automáticamente la copia del estado previo (CU-06 5a). Al completarse
     * con éxito, el resultado indica {@code requiereReinicio = true} (CU-06 paso 6).
     * </p>
     *
     * @param identificadorRespaldo nombre del respaldo elegido de la lista disponible
     * @param confirmacionExpresa   {@code true} si el Administrador confirmó
     *                              expresamente restaurar el respaldo
     * @return resultado detallando si se restauró, la copia previa generada y si se
     *         requiere reiniciar la aplicación
     * @throws domain.exception.AccesoNoAutorizadoException si no hay sesión de
     *                                                      Administrador autenticada
     *                                                      (RN-02, RNF-06)
     * @throws IllegalArgumentException                     si
     *                                                      {@code identificadorRespaldo}
     *                                                      es nulo, en blanco o no
     *                                                      corresponde a un respaldo
     *                                                      disponible
     * @throws IllegalStateException                        si la restauración falla
     *                                                      (tras intentar revertir con
     *                                                      la copia previa)
     */
    ResultadoRestauracionOutput restaurarRespaldo(
            String identificadorRespaldo,
            boolean confirmacionExpresa);
}
