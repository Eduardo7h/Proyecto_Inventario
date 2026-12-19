Es un Paquete de datos inmutable que agrupa la información necesaria para poder ejecutar un Usecase, Evita pasar muchos parametros sueltos a un método. 

En palabras simples `Command` representa una intencion de cambiar algo (Crear, registrar, descontar, actualizar).

En esta misma carpeta se incluira `Query` donde se agruparan los filtros o parámetros necesarios para consultar información, con una regla estricta, **no modificar el estado del sistema ni de la base de datos** 

