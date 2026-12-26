package domain.exception;
/**
 * Raíz de todas las excepciones de reglas de negocio del dominio.
 * Permite a la capa de aplicación y a los controladores JavaFX distinguir
 * un rechazo de negocio (que se muestra al usuario) de un fallo técnico
 * (SQLite, entrada/salida, hardware), que se trata aparte.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String mensaje) {
        super(mensaje);
    }
}