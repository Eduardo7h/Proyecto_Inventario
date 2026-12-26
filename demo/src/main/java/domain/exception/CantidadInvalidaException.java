package domain.exception;
/**
 * Se lanza cuando una cantidad es inválida: cero, negativa o incompatible
 * con la unidad de medida del material (gramos enteros para KG, piezas
 * enteras para PIEZA).
 * Respalda RF-09, RF-10 y RNF-04.
 */
public class CantidadInvalidaException extends DomainException {

    public CantidadInvalidaException(String mensaje) {
        super(mensaje);
    }
}