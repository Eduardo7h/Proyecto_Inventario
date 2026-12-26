package domain.exception;

/**
 * Se lanza cuando se intenta usar en una operación un material desactivado.
 *
 * Respalda RF-05 y las precondiciones de CU-01 y CU-02 (solo se pueden
 * operar materiales activos del catálogo).
 */
public class MaterialInactivoException extends DomainException {

    public MaterialInactivoException(String mensaje) {
        super(mensaje);
    }
}
