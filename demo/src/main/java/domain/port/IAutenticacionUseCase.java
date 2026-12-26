package domain.port;

import domain.exception.CredencialesInvalidasException;
import domain.exception.CuentaBloqueadaException;
import java.time.LocalDateTime;
import java.util.Optional;

public interface IAutenticacionUseCase throws Exceptions {

 /**
 * RF-03: El sistema deberá solicitar usuario y contraseña para acceder a las funciones
 * administrativas, y permitir las funciones operativas sin cuenta individual.
 * RF-04: Tras 5 intentos fallidos consecutivos de autenticación sobre una misma cuenta de
 * usuario, el sistema deberá impedir nuevos intentos de acceso para dicha cuenta durante 1
 * minuto y notificar el tiempo restante al usuario. El estado de bloqueo deberá persistir
 * ante el cierre o reinicio de la aplicación, y el contador se reiniciará a cero únicamente
 * tras una autenticación exitosa o al cumplirse el tiempo de penalización.
 *
 * @throws CredencialesInvalidasException si el nombre de usuario y/o la contraseña no coinciden
 * @throws CuentaBloqueadaException si la cuenta del admin esta bloqueada(incluye además la hora del termino del bloqueo.
 */
  void autenticarAdministrador(String usuario, String contrasenaHash);

    // Regresa al modo operativo
    void cerrarSesionAdministrador();

    /**
    * RNF-05 (Seguridad - Almacenamiento de credenciales): Las contraseñas de administrador se
    * almacenarán exclusivamente mediante un algoritmo de hash adaptativo con sal, garantizando
    * un tiempo de verificación inferior a 500 milisegundos por intento y prohibiendo su
    * almacenamiento o registro en texto plano.
    */
    boolean esModoAdministrador();
  
   /**
   * RNF-06 (Seguridad - Control de acceso): Ninguna función administrativa será accesible sin
   * autenticación previa; ante cualquier intento de acceso no autorizado o navegación directa
   * entre vistas, el sistema deberá bloquear la acción y redirigir a la pantalla de inicio de
   * sesión en menos de 1 segundo.
   */
   Optional<LocalDateTime> obtenerBloqueadoHasta();

}
