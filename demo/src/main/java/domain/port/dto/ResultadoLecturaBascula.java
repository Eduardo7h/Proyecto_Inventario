package domain.port.dto;

/**
 * Resultado de intentar leer el peso desde la báscula electrónica (RF-11, RNF-09).
 *
 * @param lecturaExitosa        {@code true} si se obtuvo una lectura estable
 * @param pesoGramos            peso leído en gramos enteros (RNF-04); {@code null}
 *                              si la lectura falló
 * @param requiereCapturaManual {@code true} si debe habilitarse el ingreso manual
 * @param mensajeError          descripción del fallo de hardware o {@code null} si
 *                              tuvo éxito
 */
public record ResultadoLecturaBascula(
        boolean lecturaExitosa,
        Integer pesoGramos,
        boolean requiereCapturaManual,
        String mensajeError
) {
}
