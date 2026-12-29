package domain.port.dto;

/**
 * Resultado de intentar restaurar la base de datos desde un respaldo seleccionado
 * (RF-37, RNF-08, CU-06).
 *
 * @param restaurado               {@code true} si la base se restauró y verificó;
 *                                 {@code false} si el usuario no confirmó la acción
 * @param identificadorRestaurado  nombre del respaldo aplicado o seleccionado
 * @param rutaCopiaSeguridadPrevia ruta de la copia del estado anterior creada antes de
 *                                 restaurar; {@code null} si no se ejecutó o no había
 *                                 base de datos previa
 * @param requiereReinicio         {@code true} cuando la restauración finalizó y la
 *                                 aplicación debe reiniciarse (CU-06 paso 6)
 * @param mensaje                  descripción del resultado para notificar en pantalla
 */
public record ResultadoRestauracionOutput(
        boolean restaurado,
        String identificadorRestaurado,
        String rutaCopiaSeguridadPrevia,
        boolean requiereReinicio,
        String mensaje
) {
}
