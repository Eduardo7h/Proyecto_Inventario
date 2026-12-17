Service es la clase concreta que ejecuta los pasos necesarios para completar un caso de uso de principio a fin (Coordina las piezas siguendo un flujo muy predecible).

* Recibe el `Command` o `Query`: toma los datos limpios que envio la interfaz a través del puerto de entrada.
* Obtiene el estado actual: Usa un puerto de salida para poder cargar las entidades del Dominio desde la base de datos.
* Controla transacciones y flujo: Define dónde empieza y termina la operación.
* Devuelve el resultado: Si el caso de uso regresa información (como una Query), convierte las entidades del Dominio a un DTO de respuesta para no exponer el Dominio hacia la vista.

Nota se dejara a consideración si usar Service Granular (1service = 1Usecase) o agrupado (1service = varios Usecase)  