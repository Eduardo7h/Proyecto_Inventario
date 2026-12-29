# Análisis de __domain/model__ frente al SRS

Este documento analiza el estado actual de `domain/model`, contrastándolo con el `SRS.pdf` (Secciones 3, 4.1, 5.2, 5.4, 5.5, 5.6) y con `src/main/resources/database/schema.sql`.

---

## 1. Observaciones sobre lo existente

Actualmente __domain/model/__ únicamente contiene 5 enumeraciones:

- `EstadoPago`: PAGADO, PENDIENTE
- `EstadoPeriodo`: ABIERTO, CERRADO
- `TipoAjuste`: AGREGAR, DESCONTAR
- `TipoMovimiento`: ENTRADA_COMPRA, SALIDA_VENTA, AJUSTE_ENTRADA, AJUSTE_SALIDA
- `TipoOperacion`: COMPRA, VENTA;

Hallazgos principales:

1. **Ausencia total de entidades y objetos de valor**: No existe ninguna de las entidades descritas en el diagrama de lógica de negocios del SRS (Sección 5.2): Usuario/Administrador, Material, InventarioItem, Operacion, DetalleOperacion, AjusteInventario/MovimientoInventario, PeriodoSemanal y Establecimiento.
2. Inconsistencia entre __TipoMovimiento__ y __schema.sql__:

   - `TipoMovimiento.java` define 4 valores alineados con **RF-23** (ENTRADA_COMPRA, SALIDA_VENTA, AJUSTE_ENTRADA, AJUSTE_SALIDA).
   - En cambio, `schema.sql` (tabla Movimientos_Inventario) y la Sección 5.4 del SRS restringen tipo_movimiento a CHECK("tipo_movimiento" IN ('AGREGAR', 'DESCONTAR')), que en realidad corresponde a `TipoAjuste`. Habrá que alinear la tabla con `TipoMovimiento` (o agregar columna de origen) para no perder trazabilidad entre compras, ventas y ajustes manuales.
3. **Inconsistencia sobre unidad de medida (`Kg` vs `Pz`)**:

   - Varios requisitos (RF-06, RF-09, RF-22, RNF-04) asumen todo en kilogramos/gramos.
   - Sin embargo, la Sección 5.4 (Inventario, Detalle_Operacion), schema.sql (`CHECK("unidad" IN ('Kg', 'Pz'))`), la Sección 5.5 (pantallas de principal y precios) y la Sección 5.6 contemplan `Kg` y `Pz`.
   - Además, en `schema.sql` la tabla `Materiales` no tiene columna `unidad`, aunque la pantalla *"Editar Material"* (SRS pág. 29) y el flujo 3.4 (pág. 31) sí configuran la unidad por material.
4. **Falta de campo para captura manual de peso (RF-11)**:

   - **RF-11** exige registrar si el peso se capturó manualmente por falla de la báscula (indicándolo en el registro y no en el ticket). Este atributo no aparece en el diagrama 5.2 ni en `Detalle_Operacion` de `schema.sql`.
5. **Diferencia entre flujo de Venta en RF vs Sección 5.6 (resuelta — Opción B):**

   - **RF-06 / RF-08** establecen precios de compra y venta definidos en el catálogo por el administrador.
   - **Sección 5.6 (flujo 2, pág. 30)** describe una salida/venta a mayorista donde se captura un precio de venta acordado.
   - **Decisión adoptada (Opción B):**
     - En **`COMPRA`**, `DetalleOperacion` toma **siempre** `Material.precioCompraCentavos` del catálogo vigente.
     - En **`VENTA`** (salida a mayorista o vaciado), por defecto usa `Material.precioVentaCentavos`, pero **se permite un precio acordado opcional (`> 0`)** únicamente si el usuario tiene **sesión de Administrador autenticada** (respetando **RN-02** / **RNF-06**).
     - En ambos casos, el precio aplicado se guarda copiado como `precioUnitarioCentavos` histórico en el renglón (**RF-08**, **RN-03**) sin modificar el catálogo `Material`.
     - *(Pendiente de alinear en `SRS.pdf`: actualizar RF-06/RF-07/RF-08, RN-02/RN-03 y CU-02 para formalizar esta excepción y definir si se auditará el precio de catálogo original cuando difiera, según **RNF-10**.)*
6. **Inconsistencias menores en schema.sql que impactan el modelo**:

   - `Detalle_Cierre_Semanal` en el SRS (pág. 25) incluye `cantidad_movimiento` (ajustes, necesarios para **RF-31**: `final = inicial + comprado - vendido ± ajustes`), pero en `schema.sql` (líneas 81-89) esa columna fue omitida.
   - `Materiales.nombre` debe ser único (**RF-05**), pero en `schema.sql` no tiene `UNIQUE`.
   - `Administradores` en `schema.sql` tiene un typo en `intento_fallidos` y un `CHECK ('intentos_fallidos' >= 0)` con comillas simples (cadena literal).
   - `TipoOperacion.java` tiene un `;` innecesario después de `VENTA`.

---

## 2. Mejoras recomendadas a lo existente

1. Agregar el enum `UnidadMedida`:

   - Valores: KG, PZ (o Kg, Pz según mapeo de persistencia), para alinear el dominio con las vistas FXML, flujos 5.6 y `schema.sql`.
1. Aclarar el uso de __TipoAjuste__ vs __TipoMovimiento__:

   - `TipoAjuste` (AGREGAR, DESCONTAR) representa la intención del administrador en el caso de uso de ajuste manual (CU-04).
   - `TipoMovimiento` representa el registro histórico inmutable en el kardex (ENTRADA_COMPRA, SALIDA_VENTA, AJUSTE_ENTRADA, AJUSTE_SALIDA), pudiendo exponer un método `esEntrada()` / `signo()` para simplificar cálculos.
1. Limpiar `TipoOperacion.java`:

   - Remover `;` sobrante y añadir Javadoc indicando si el cálculo usa precio de compra o venta según el tipo.
1. **Centralizar la aritmética entera exigida por RNF-04**:

   - **RNF-04** prohíbe `double` y `float` en el 100 % de cálculos monetarios y de pesaje, exigiendo `int` en Java (centavos para dinero, gramos para peso en `Kg`) y una **única regla centralizada de redondeo a 2 decimales**.
   - Se recomienda encapsular esta regla en objetos de valor o métodos del dominio (por ejemplo, redondeo entero mitad arriba `(cantidadGramos * precioCentavosPorKg + 500) / 1000` usando aritmética segura contra desbordamiento antes de retornar `int`), garantizando así el >80 % de cobertura unitaria exigido por **RNF-11**.

---

## 3. Propuestas para modelar la lógica de negocio

Para evitar un *modelo anémico* (clases solo con getters/setters y toda la lógica dispersa en servicios), las entidades en `domain/model` deben encapsular sus invariantes y reglas de negocio:

### A. Objetos de Valor (Value Objects) sugeridos

- **`OrigenPeso` (enum)**: `BASCULA`, `MANUAL` — cubre **RF-11** de manera explícita.
- **`UnidadMedida` (enum)**: `KG`, `PZ`.
- `Dinero` / `CalculadoraImportes `(o value object `MontoCentavos` + `PesoGramos`): encapsula el `int` en centavos/gramos, prohíbe valores negativos cuando no corresponden y centraliza la única regla de cálculo de subtotales y redondeo (**RNF-04**, **RF-12**).

### B. Entidades del Dominio y sus responsabilidades

1. `Establecimiento`(RN-01, RF-01, RF-02):

   - Atributos: id, nombre, direccion.
   - Invariantes: nombre y direccion no vacíos.
1. `Administrador` (o Usuario, RF-03, RF-04, RNF-05):

   - Atributos: id, username, passwordHash, intentosFallidos, bloqueadoHasta (`LocalDateTime`).
   - Comportamiento:
       - `estaBloqueado(LocalDateTime ahora)`: evalúa si `bloqueadoHasta != null && ahora.isBefore(bloqueadoHasta)`.
       - `segundosRestantesBloqueo(LocalDateTime ahora)`: para notificar al usuario (**RF-04**).
       - `registrarIntentoFallido(LocalDateTime ahora)`: incrementa contador; al llegar a 5, fija `bloqueadoHasta = ahora.plusMinutes(1)`.
       - `registrarAutenticacionExitosa()`: reinicia `intentosFallidos = 0` y limpia `bloqueadoHasta = null`.
1. `Material` (RF-05, RF-06, RF-07, RF-08):

   - Atributos: id, nombre, precioCompraCentavos (int), precioVentaCentavos (`int`), unidadPorDefecto (UnidadMedida, opcional a confirmar en catálogo), activo (`boolean`).
   - Comportamiento:
       - Validar en creación/edición que nombre no sea blanco y ambos precios sean `> 0` (**RF-06** -> `PrecioInvalidoException`).
       - `desactivar()` / `activar()` (nunca eliminar si tiene historial, **RF-05**).
       - `validarActivo()`: lanza `MaterialInactivoException` si `activo == false`.
       - `obtenerPrecioUnitarioVigente(TipoOperacion tipo)`: devuelve precio de compra o de venta.
1. *`InventarioItem`* (RF-15, RF-22, RF-24, RN-01, RN-04, RN-05, RN-08):

   - Atributos: establecimientoId, materialId, cantidad (int: gramos si KG, unidades si PZ), unidad (UnidadMedida).
   - Comportamiento:
       - `agregar(int cantidad)`: valida `cantidad > 0` (`PesoInvalidoException`) y suma de forma segura.
       - `descontar(int cantidad)`: valida `cantidad > 0`; si `cantidad > this.cantidad`, lanza `StockInsuficienteException` con existencia actual y solicitada (**RF-15**, **RN-05**).
       - `aplicarAjuste(TipoAjuste tipo, int cantidad)`: delega en `agregar` o `descontar`.
       - `calcularValorEstimadoCentavos(int precioCompraCentavos)`: para métricas del panel de control de inventario (Sección 5.5/5.6).
1. `Operacion` y `DetalleOperacion`(RF-08 a RF-21, RF-32, RN-03, RN-06, RN-07, RN-12, RN-13):

   - `DetalleOperacion`:
       - Atributos: materialId, nombreMaterialSnapshot (útil para ticket/inmutabilidad), cantidad (`int`), unidad (`UnidadMedida`), precioUnitarioCentavos (`int` congelado al momento; en `COMPRA` siempre proviene de `Material`, en `VENTA` proviene de `Material` o del precio acordado `> 0` autorizado por Administrador), subtotalCentavos (`int`), origenPeso (`OrigenPeso`: báscula o manual, **RF-11**).
       - *(Opcional a confirmar para auditoría **RNF-10**: conservar también `precioCatalogoCentavos` o indicador de precio acordado en ventas cuyo precio difiera del catálogo.)*
       - Calcula `subtotalCentavos` al construirse mediante la regla única (**RF-12**, **RNF-04**).
   - `Operacion`:
       - Atributos: id, establecimientoId, idPeriodoCreacion, idPeriodoPago (nullable hasta pagarse), numeroConsecutivo (único por establecimiento compartido entre compras y ventas, **RF-13**, **RN-12**), tipo (`TipoOperacion`), fechaRegistro, `nombreClienteOProveedor`, nombreTrabajador, detalles (lista inmutable, mínimo 1), totalCentavos (`int`), estadoPago (`EstadoPago`), fechaPago (nullable), responsablePago (nullable), archivada (`boolean` o derivada de `estadoPago == PAGADO` y `idPeriodoPago` cerrado, **RF-34d**).
       - Comportamiento:
           - Si nace `PAGADO`, exige `responsablePago` y fija `fechaPago` e `idPeriodoPago`.
           - `liquidarPago(String responsablePago, LocalDateTime fechaPago, long idPeriodoPago)`: si ya es `PAGADO`, lanza `OperacionYaPagadaException` (**RF-21**); valida `responsablePago` no vacío (**RF-18**) y marca `PAGADO` por el monto total (**RF-19**, **RN-06**).
           - No expone setters para modificar renglones, cantidades, precios ni volver a `PENDIENTE` (**RF-16**, **RF-21**).
1. `MovimientoInventario` (RF-23, RF-24, RN-09, RNF-10):

   - Entidad inmutable (kardex) que registra toda variación de stock:
   - Atributos: id, establecimientoId, materialId, tipoMovimiento (`TipoMovimiento`), cantidad (`int > 0`), motivo, fechaMovimiento, nombreEmpleado (si viene de operación), idAdministrador (si viene de ajuste manual), `idOperacion` (nullable).
   - Garantiza que ninguna existencia cambie sin dejar rastro histórico (**RN-09**).
1. *`PeriodoSemanal` y `DetalleCierreSemanal`*(RF-30 a RF-34, RN-07, RN-08, RN-10, RN-11):

   - `PeriodoSemanal`:
       - Atributos: id, establecimientoId, fechaInicio, fechaFin, fechaCierre, estado (`EstadoPeriodo`), totalVentasCentavos (`int`), totalComprasCentavos (`int`), `idMaterialMayorVolumen` / `nombreMaterialMayorVolumen`, `idAdministradorCierre` (**RNF-10**), detallesCierre (`List<DetalleCierreSemanal>`).
       - Comportamiento:
           - `cerrar(...)`: valida que `estado == ABIERTO`, recibe el resumen consolidado (operaciones pagadas en el periodo según `idPeriodoPago`, movimientos del periodo) y pasa a `CERRADO`.
           - `crearSiguientePeriodo(LocalDateTime inicio)`: abre el nuevo periodo trasladando cada `existenciaFinal` del cierre como `existenciaInicial` (**RF-34b**), manteniendo continuo el inventario (**RN-08**).
   - `DetalleCierreSemanal`:
       - Atributos: idPeriodo, idMaterial, existenciaInicial, cantidadComprada, cantidadVendida, cantidadAjustes (neto positivo/negativo), existenciaFinal.
       - Calcula y valida la fórmula de **RF-31**: `existenciaFinal = existenciaInicial + cantidadComprada - cantidadVendida + cantidadAjustes`.

