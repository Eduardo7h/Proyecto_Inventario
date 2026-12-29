# Análisis de __domain/exception__ frente al SRS

Este documento recoge observaciones, mejoras y propuestas sobre las excepciones de dominio existentes, tomando como referencia el archivo `SRS.pdf` (Secciones 3.1, 3.2, 3.3 y 3.4).

---

## 1. Observaciones sobre lo existente

Actualmente existen tres clases en __domain/exception/__:

- `MaterialInactivoException.java`
- `OperacionYaPagadaException.java`
- `PesoInvalidoException.java`

Hallazgos detectados:

1. Sin clase base de dominio: Las tres clases heredan directamente de `RuntimeException`. No hay una excepción padre del dominio que permita a la capa de aplicación o a los controladores JavaFX distinguir errores de reglas de negocio frente a fallos técnicos (SQLite, E/S, hardware).
2. Solo transportan un __String mensaje__: Varios requisitos del SRS exigen mostrar datos específicos al usuario cuando ocurre un rechazo de negocio:

   - __RF-15 / CU-02 (7a)__: Al rechazar una venta por falta de stock, el sistema debe informar *el material en cuestión, la existencia actual y la cantidad solicitada*.
   - __RF-04__: Al bloquear la cuenta de administrador tras 5 intentos fallidos, el sistema debe notificar *el tiempo restante de bloqueo*.
3. **Inconsistencia menor de estilo y trazabilidad**:

   - `MaterialInactivoException` y `OperacionYaPagadaException` tienen un comentario de línea antes de `package`, mientras `PesoInvalidoException` no tiene ninguno.
   - Ninguna incluye Javadoc que indique qué Regla de Negocio (`RN-XX`) o Requisito Funcional (`RF-XX`) respalda.
4. **Cobertura incompleta**: Solo se cubren 3 escenarios de error, mientras el SRS define más de una decena de restricciones críticas que deben protegerse en el dominio (stock negativo, precios `<= 0`, inmutabilidad de operaciones, pagos parciales, bloqueo de acceso, permisos de administrador, cierre sin respaldo, etc.).

---

## 2. Mejoras recomendadas a lo existente

1. **Introducir una raíz común `DomainException` (o `ReglaNegocioException`)**:

   - Que extienda de `RuntimeException` y sea heredada por todas las excepciones de `domain/exception`.
   - Opcionalmente incluir un código de error de dominio (enum o string corto, ej. `STOCK_INSUFICIENTE`) para facilitar el mapeo a alertas en JavaFX y pruebas unitarias (RNF-11).
1. Enriquecer `PesoInvalidoException`:

   - Alinearla con **RNF-04** (pesos manejados como `int` en gramos para `Kg`, o entero para `Pz`): documentar que aplica para cantidades `<= 0` o inválidas respecto a la unidad de medida.
   - Permitir opcionalmente exponer el material o el valor recibido para generar mensajes claros al usuario.
1. Estandarizar Javadoc en lugar de comentarios previos a `package`:

   - Mover los comentarios explicativos a Javadoc sobre la clase, indicando el requisito del SRS correspondiente (ej. `MaterialInactivoException` -> RF-05; `OperacionYaPagadaException` -> RF-21, RN-06).

---

## 3. Propuestas de nuevas excepciones de dominio

Se propone organizar las excepciones faltantes según las reglas de negocio del SRS:

### A. Inventario y Stock

| Excepción propuesta                 | Sustento en SRS                                 | Datos recomendados / Observación                                                                     |
| ----------------------------------- | ----------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| `StockInsuficienteException`        | **RF-15, RF-24, RN-05, CU-02 (7a), CU-04 (2a)** | Incluir `nombreMaterial`, `existenciaActual` y `cantidadSolicitada` para mostrar el detalle exacto en pantalla sin que el inventario sea negativo nunca. |
| `InventarioNoInicializadoException` | **RF-25**                                       | Cuando se intenta operar un material que aún no tiene registro en el inventario del establecimiento activo. |

### B. Catálogo y Precios

| Excepción propuesta             | Sustento en SRS | Datos recomendados / Observación                                        |
| ------------------------------- | --------------- | ----------------------------------------------------------------------- |
| `PrecioInvalidoException`       | **RF-06**       | Cuando `precioCompra <= 0`, `precioVenta <= 0` o un precio acordado en venta es `<= 0` (o se envía en una compra). |
| `MaterialDuplicadoException`    | **RF-05**       | El nombre del material debe ser único en el catálogo compartido.        |
| `MaterialNoEliminableException` | **RF-05**       | Si un material tiene historial, no puede eliminarse; solo desactivarse. |

### C. Operaciones y Pagos

| Excepción propuesta                  | Sustento en SRS                                      | Datos recomendados / Observación                                                                    |
| ------------------------------------ | ---------------------------------------------------- | --------------------------------------------------------------------------------------------------- |
| `OperacionInmutableException`        | **RF-16**                                            | Toda operación confirmada es inmutable: no puede editarse ni eliminarse bajo ninguna circunstancia. |
| `OperacionSinDetallesException`      | **RF-09, RF-10**                                     | Toda compra o venta debe tener al menos un renglón.                                                 |
| `PagoParcialNoPermitidoException`    | **RF-19, RN-06, CU-03 (2a)**                         | Solo se aceptan liquidaciones por el importe total; no hay abonos parciales.                        |
| `DatosOperacionIncompletosException` | **RF-09, RF-10, RF-18, RF-24, RN-13, CU-01/02 (6a)** | Falta cliente/proveedor, trabajador responsable, responsable de pago o motivo de ajuste.            |

### D. Establecimiento, Seguridad y Permisos

| Excepción propuesta                      | Sustento en SRS                                      | Datos recomendados / Observación                                                                     |
| ---------------------------------------- | ---------------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| `EstablecimientoNoSeleccionadoException` | **RF-01, RN-01**                                     | Impide ejecutar operaciones sin establecimiento activo seleccionado.                                 |
| `CredencialesInvalidasException`         | **RF-03, RF-04**                                     | Usuario o contraseña incorrectos (sin filtrar información sensible).                                 |
| `CuentaBloqueadaException`               | **RF-04**                                            | Tras 5 intentos fallidos consecutivos, bloqueo por 1 minuto. Debe exponer `segundosRestantes` (o `bloqueadoHasta`) para notificar al usuario. |
| `AccesoNoAutorizadoException`            | **RN-02, RF-05, RF-06, RF-24, RF-33, RF-37, RNF-06** | Cuando se intenta ejecutar una función administrativa sin sesión de administrador autenticada (incluyendo fijar un precio acordado en venta). |

### E. Periodos y Cierre Semanal

| Excepción propuesta                    | Sustento en SRS              | Datos recomendados / Observación                                                                     |
| -------------------------------------- | ---------------------------- | ---------------------------------------------------------------------------------------------------- |
| `PeriodoNoAbiertoException`            | **CU-05**                    | No existe un periodo semanal abierto para el establecimiento activo o ya fue cerrado.                |
| `RespaldoRequeridoParaCierreException` | **RF-33, RN-10, CU-05 (5a)** | Si el respaldo previo falla o no se verifica, el cierre semanal debe cancelarse sin modificar datos. |

> Nota de frontera arquitectónica (RNF-09 / RF-11 / RF-29):  
> Las fallas de **báscula** o **impresora** no deben abortar una compra/venta como error fatal de negocio; si se modelan excepciones técnicas en los puertos de salida (`DispositivoNoDisponibleException` o similar), la capa de aplicación debe capturarlas para habilitar la captura manual de peso o la reimpresión posterior desde historial.