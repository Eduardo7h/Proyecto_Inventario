package domain.port.dto;

import java.time.LocalDateTime;

/**
 * Información inmutable de un respaldo disponible en la carpeta configurada
 * (RF-35, RF-36, RNF-08).
 *
 * @param identificador nombre único del archivo de respaldo (por ejemplo,
 *                      {@code respaldo_2026-12-26_20-00-00.db})
 * @param rutaCompleta  ruta absoluta del archivo en disco
 * @param fechaCreacion fecha y hora en que se generó el respaldo
 * @param tamanoBytes   tamaño del archivo en bytes
 */
public record InfoRespaldoOutput(
        String identificador,
        String rutaCompleta,
        LocalDateTime fechaCreacion,
        long tamanoBytes
) {
}
