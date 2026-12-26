package domain.exception;

/**
 * Se lanza cuando se intenta liquidar una operación que ya está pagada.
 * Una operación pagada nunca vuelve a estar pendiente.
 *
 * Respalda RF-21 y RN-06.
 */
public class OperacionYaPagadaException extends DomainException {

    public OperacionYaPagadaException(String mensaje) {
        super(mensaje);
    }
}