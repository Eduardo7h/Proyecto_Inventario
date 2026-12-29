# Definición de `domain/port` (Puertos de Entrada)

> Decisión arquitectónica del proyecto:  
> La carpeta `domain/port` alojará los **Puertos de Entrada** (*Driving / Primary Ports*) del sistema, alineándose con los diagramas de las Secciones 5.1 y 5.2 del `SRS.pdf`.  
> Los controladores de JavaFX (`infrastructure/pagina_inicial`) y cualquier otro actor externo únicamente conocen e invocan estas interfaces, mientras que los servicios de `application/service` las implementan.

---

## 1. Observaciones y ajustes de estructura necesarios

Al ubicar los **Puertos de Entrada** en `domain/port` (y dando por implementados los modelos de `domain/model` y excepciones de `domain/exception`), deben considerarse los siguientes puntos para mantener limpia la arquitectura hexagonal (**RNF-11**)

1. Relación con `application/usecase/`:

   - Actualmente `application/usecase/info.md` también describe los puertos de entrada. Al definir `domain/port` como la carpeta oficial de Puertos de Entrada, **no deben duplicarse interfaces** en `application/usecase/` (conviene retirar o reasignar esa carpeta para evitar ambigüedad).
1. **Cuidado con la dirección de dependencias (`domain` vs `application`)**:

   - Para que el paquete `domain` no dependa de `application`, las firmas de los puertos en `domain/port` deben usar tipos propios del dominio (`domain/model`), tipos estándar de Java, o contratos de entrada/salida (`record`/DTOs de entrada y salida) ubicados dentro del propio dominio (por ejemplo `domain/port/dto` o dentro de `domain/port`), evitando importar clases desde `application/command` hacia `domain`.
   - Si el equipo decide conservar los `Command`/`Query` en `application/command`, entonces será necesario cuidar que las interfaces de `domain/port` no creen dependencias circulares con `application/service`.
1. **Separación respecto a los Puertos de Salida**:

   - No mezclar en la misma carpeta plana las interfaces que **expone** la aplicación hacia JavaFX (Puertos de Entrada) con las interfaces que **necesita** el dominio hacia SQLite, báscula, impresora o respaldos (Puertos de Salida).
   - Se recomienda mantener `domain/port` exclusivamente para los **Puertos de Entrada** (o subdividir en `domain/port/in` y `domain/port/out` si también se desean aquí los de salida).
1. **Seguridad y permisos transversales (RNF-06 / RN-02)**:

   - La validación de permisos de Administrador no debe depender solo de ocultar botones en JavaFX; los puertos de entrada administrativos deben verificar la sesión autenticada antes de ejecutar el caso de uso.

---

## 2. Puertos de Entrada definidos y su justificación

Se definen **8 Puertos de Entrada** (siguiendo la nomenclatura de las Secciones 5.1 y 5.2 del `SRS.pdf`), separados por **responsabilidad de negocio, actor autorizado y ciclo de vida** para lograr alta cohesión y bajo acoplamiento.

### 1. `IGestionEstablecimientoUseCase`

- **Requisitos / Casos de Uso:** RF-01, RF-02, RF-25, RN-01.
- Por qué se define:  
  El sistema administra dos establecimientos cuyos inventarios, operaciones, folios y cierres son completamente independientes (`RN-01`). Este puerto aísla la selección inicial del local y el contexto activo antes de habilitar cualquier flujo operativo, garantizando que toda pantalla muestre siempre en qué establecimiento se está trabajando (`RF-02`).
- **Quién lo consume:** Pantalla inicial de selección de establecimiento y barra superior (`Navbar`) del controlador principal.
- **Operaciones propuestas:**
    - `listarEstablecimientos()`
    - `seleccionarEstablecimiento(idEstablecimiento)` *(carga estado del periodo abierto y verifica si falta capturar inventario inicial)*
    - `obtenerEstablecimientoActivo()`

---

### 2. `IAutenticacionUseCase`

- **Requisitos / Casos de Uso:** RF-03, RF-04, RN-02, RNF-05, RNF-06.
- Por qué se define:  
  El sistema opera con dos perfiles muy distintos: trabajador en sesión abierta sin contraseña y una cuenta única de Administrador protegida con hash adaptativo (`RNF-05`) y bloqueo persistente de 1 minuto tras 5 intentos fallidos (`RF-04`). Separar la autenticación en su propio puerto evita mezclar seguridad, conteo de intentos y tiempos de bloqueo con las operaciones comerciales.
- **Quién lo consume:** `LoginAdminController` y `PrincipalController` (para verificar permisos y cambiar de perfil).
- **Operaciones propuestas:**
    - `autenticarAdministrador(usuario, passwordPlano)` *(lanza `CredencialesInvalidasException` o `CuentaBloqueadaException` con segundos restantes)*
    - `cerrarSesionAdministrador()` *(regresa a modo operativo trabajador)*
    - `esModoAdministrador()` / `obtenerEstadoBloqueo()`

---

### 3. `ICatalogoUseCase`

- **Requisitos / Casos de Uso:** RF-05, RF-06, RF-07, RN-02.
- Por qué se define:  
  A diferencia del inventario (que es por establecimiento), el catálogo de materiales y sus precios es **compartido para ambos establecimientos** (`RF-07`) y solo puede ser administrado por el Administrador (`RN-02`). Separarlo de `IInventarioUseCase` refleja fielmente esa diferencia de alcance (global vs. local) y protege las reglas de nombre único, precios `> 0` (`RF-06`) y desactivación lógica sin borrado cuando existe historial (`RF-05`).
- **Quién lo consume:** `CatalogoMaterialesController` / `PriceController` (gestión completa) y pantallas operativas (solo lectura de materiales activos).
- **Operaciones propuestas:**
    - `crearMaterial(nombre, precioCompraCentavos, precioVentaCentavos, unidad)`
    - `editarMaterial(idMaterial, nombre, precioCompraCentavos, precioVentaCentavos, unidad)`
    - `cambiarEstadoMaterial(idMaterial, activo)` *(desactiva en lugar de eliminar si hay historial)*
    - `listarMaterialesActivos()`
    - `buscarMateriales(filtroTexto, incluirInactivos)`

---

### 4. `IGestionOperacionesUseCase`

- **Requisitos / Casos de Uso:** RF-08 a RF-16, RF-26 a RF-30, RF-32, RN-03, RN-04, RN-05, RN-12, RN-13, RNF-04, RNF-09, CU-01, CU-02.
- Por qué se define:  
  Concentra el núcleo transaccional de compras y ventas para asegurar que **ninguna pantalla JavaFX calcule importes por su cuenta (`RF-12`) ni modifique inventario fuera de una transacción atómica (`RF-14`)**. Unifica tanto las compras de mostrador como las salidas/ventas (ya sea desde la vista principal o desde inventario) bajo las mismas invariantes: precios congelados al momento (`RF-08`; en `COMPRA` siempre del catálogo y en `VENTA` con opción de precio acordado `> 0` **solo en sesión Administrador** sin mutar el catálogo), folio consecutivo compartido por local (`RF-13`), lectura de báscula con respaldo manual (`RF-11`), validación de stock no negativo en ventas (`RF-15`), inmutabilidad tras confirmar (`RF-16`) e impresión/reimpresión de tickets tolerante a fallos (`RF-28`, `RF-29`).
- **Quién lo consume:** `PrimaryController` / `RegistroOperacionController`, `InventoryController` (panel de salida/venta) y `HistoryController` (consulta semanal y reimpresión).
- **Operaciones propuestas:**
    - `leerPesoDesdeBascula()` *(timeout `< 3 s` según `RNF-09`; informa si debe habilitarse captura manual)*
    - `calcularImporteRenglon(idMaterial, tipoOperacion, cantidad, precioAcordadoOpcional)` *(aplica única regla de redondeo `RNF-04`; si `precioAcordadoOpcional` viene informado, **solo se acepta en `VENTA`**, con **sesión Administrador autenticada** y valor `> 0` — en `COMPRA` o sin permisos lanza `AccesoNoAutorizadoException` / `PrecioInvalidoException`)*
    - `registrarCompra(establecimientoId, proveedor, trabajador, detalles, estadoPago, responsablePagoOpcional)` *(siempre toma `Material.precioCompraCentavos` del catálogo; ignora/rechaza precios acordados)*
    - `registrarVenta(establecimientoId, cliente, trabajador, detalles, estadoPago, responsablePagoOpcional)` *(usa `Material.precioVentaCentavos` por defecto; permite `precioAcordado` `> 0` por renglón **solo en sesión Administrador** y lo congela en `DetalleOperacion` sin modificar el catálogo)*
    - `consultarHistorialSemanaActual(establecimientoId, filtroFolioOCliente, fechaOpcional)`
    - `consultarUltimasOperaciones(establecimientoId, limite)`
    - `reimprimirTicket(idOperacion)` *(imprime con estado de pago vigente y marca de copia)*

---

### 5. `IGestionPagosUseCase`

- **Requisitos / Casos de Uso:** RF-17 a RF-21, RF-32, RN-06, RN-07, CU-03.
- Por qué se define:  
  Las operaciones confirmadas son inmutables en sus materiales y cantidades (`RF-16`), pero su estado de pago puede cambiar **una única vez** de `PENDIENTE` a `PAGADO` (`RF-21`), incluso semanas después de haberse registrado (`RF-20`, `RF-32`). Separar la gestión de pagos en un puerto propio protege la inmutabilidad del registro comercial y encapsula la regla financiera de sumar el monto al periodo donde se liquida (`idPeriodoPago`) sin volver a afectar el inventario.
- **Quién lo consume:** `PendientesController` y `HistoryController` (acción de liquidar desde el historial).
- **Operaciones propuestas:**
    - `listarOperacionesPendientes(establecimientoId)` *(incluye operaciones de semanas anteriores mostrando su fecha original)*
    - `liquidarOperacionPendiente(idOperacion, responsablePago, montoRecibidoCentavos, imprimirTicket)` *(valida pago completo `RF-19`, registra fecha/hora y periodo de pago `RF-32`)*

---

### 6. `IInventarioUseCase`

- **Requisitos / Casos de Uso:** RF-22 a RF-25, RF-30, RN-01, RN-02, RN-05, RN-08, RN-09, CU-04.
- Por qué se define:  
  El inventario pertenece a cada establecimiento (`RN-01`) y es continuo entre semanas (`RN-08`). Este puerto separa las operaciones directas sobre existencias (consulta de stock, métricas de bodega, carga inicial en instalación y ajustes manuales del administrador con motivo obligatorio) del flujo comercial de compra/venta. Además garantiza que todo ajuste quede auditado en `Movimientos_Inventario` y nunca deje existencias negativas (`RF-24`).
- **Quién lo consume:** `InventoryController` (trabajador para consulta; administrador para ajustes e inventario inicial).
- **Operaciones propuestas:**
    - `consultarInventarioEstablecimiento(establecimientoId)` *(existencias por material, volumen total en kg/pz, valor estimado y material de mayor volumen)*
    - `capturarInventarioInicial(establecimientoId, listaExistenciasIniciales)` *(requiere sesión admin, `RF-25`)*
    - `registrarAjusteInventario(establecimientoId, idMaterial, tipoAjuste, cantidad, motivo)` *(requiere sesión admin, `RF-24`)*
    - `consultarMovimientosInventario(establecimientoId, idMaterialOpcional, rangoFechasOpcional)` *(kardex inmutable, `RF-23`, `RN-09`)*

---

### 7. `ICierreSemanalUseCase`

- **Requisitos / Casos de Uso:** RF-30 a RF-34, RN-02, RN-07, RN-08, RN-10, RN-11, RNF-10, CU-05.
- Por qué se define:  
  El cierre semanal es el proceso de mayor impacto operativo y financiero del sistema, exclusivo del Administrador (RN-02). Justifica un puerto dedicado porque orquesta de forma atómica (RF-34): verificación de respaldo previo obligatorio (RF-33, RN-10), cálculo de resumen por material (`final = inicial + comprado - vendido ± ajustes`, RF-31), archivo de operaciones liquidadas conservando pendientes (RF-34c/d), traslado de existencias al nuevo periodo (RF-34b) y generación/exportación del corte en PDF (RF-34a).
- **Quién lo consume:** `CierreYRespaldosController` y la sección de reportes de `HistoryController`.
- **Operaciones propuestas:**
    - `obtenerResumenPeriodoActual(establecimientoId)` *(vista previa antes de cerrar: tabla por material, totales pagados y material de mayor volumen)*
    - `ejecutarCierreSemanal(establecimientoId, confirmacionExpresa, rutaDestinoPdf)` *(requiere admin; cancela sin cambios si falla el respaldo previo)*
    - `listarPeriodosCerrados(establecimientoId)` *(consulta histórica de semanas cerradas)*
    - `obtenerDetallePeriodoCerrado(idPeriodo)` y `exportarReportePeriodoPdf(idPeriodo, rutaDestinoPdf)`

---

### 8. `IRespaldoUseCase`

- **Requisitos / Casos de Uso:** RF-35 a RF-38, RN-02, RN-10, RNF-08, CU-06.
- Por qué se define:  
  La continuidad operativa ante fallos locales (RNF-08) exige respaldos consistentes mediante `VACUUM INTO` (RF-35), retención automática de 30 días (RF-36), carpeta configurable (RF-38) y restauración protegida por copia de seguridad previa (RF-37). Al aislarlo como puerto de entrada, puede ser invocado tanto manualmente por el Administrador desde la UI como por el planificador diario automático en segundo plano.
- **Quién lo consume:** `CierreYRespaldosController` y el componente programador de respaldos diarios.
- **Operaciones propuestas:**
    - `generarRespaldoManual()` *(requiere admin)*
    - `ejecutarRespaldoAutomaticoDiario()` *(genera respaldo y depura respaldos con más de 30 días)*
    - `listarRespaldosDisponibles()`
    - `configurarRutaRespaldos(nuevaRuta)` *(requiere admin, `RF-38`)*
    - `restaurarRespaldo(identificadorRespaldo, confirmacionExpresa)` *(requiere admin; guarda copia del estado actual antes de restaurar y revierte si falla, `CU-06`)*

---

## 3. Mejoras y criterios recomendados al implementar los `.java`

1. **Contratos de entrada/salida inmutables (`record` en Java 21)**:

   - Usar `record` de Java 21 para agrupar parámetros de entrada (ej. `RegistrarOperacionInput`, `AjusteInventarioInput`) y respuestas (ej. `ResumenPeriodoOutput`, `ResultadoLecturaBascula`) cuando un método requiera más de 3 argumentos, evitando métodos con listas largas de parámetros sueltos.
1. **Convención de nombres uniforme**:

   - Mantener un único estilo para todos los puertos de entrada: o bien el prefijo `I...UseCase` del SRS (ej. `IGestionOperacionesUseCase`), o bien sufijo `Port` (ej. `GestionOperacionesPort`), evitando mezclar ambos criterios.
1. **Documentación Javadoc por método**:

   - Documentar en cada método del puerto qué excepciones de `domain/exception` puede lanzar (ej. `StockInsuficienteException`, `CuentaBloqueadaException`, `AccesoNoAutorizadoException`) para que los controladores JavaFX sepan exactamente qué alertas mostrar sin inspeccionar la implementación en `application/service`.