package domain.exception;
/**
 * Se lanza cuando el precio de compra o de venta de un material es
 * menor o igual a cero.
 * Respalda RF-06.
 */
public class PrecioInvalidoException extends DomainException {

    public PrecioInvalidoException(String mensaje) {
        super(mensaje);
    }
}