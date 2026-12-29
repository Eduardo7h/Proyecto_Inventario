package domain.port.dto;

import java.time.LocalDateTime;

/**
 * Resultado de la ejecución del respaldo automático diario y su depuración
 * por retención de 30 días (RF-35, RF-36, RNF-08).
 *
 * @param respaldoGenerado   metadatos del nuevo respaldo verificado
 * @param respaldosDepurados cantidad de respaldos antiguos eliminados (&gt; 30 días)
 * @param fechaEjecucion     fecha y hora en que finalizó la tarea
 */
public record ResultadoRespaldoAutomaticoOutput(
        InfoRespaldoOutput respaldoGenerado,
        int respaldosDepurados,
        LocalDateTime fechaEjecucion
) {
}
