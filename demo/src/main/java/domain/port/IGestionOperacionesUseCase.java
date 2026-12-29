package domain.port;

import domain.model.EstadoPago;
import domain.model.TipoOperacion;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public interface IGestionOperacionesUseCase {

        /**
         * verificamos el peso actual desde la báscula electrónica con un tiempo máximo
         * de espera
         *
         * @return resultado inmutable con el peso leído en gramos (si tuvo éxito) o el
         *         indicador de captura manual y mensaje descriptivo del fallo
         */
        ResultadoLecturaBascula leerPesoDesdeBascula();

        /**
         * Calcula el precio unitario aplicable y el subtotal de un renglón
         *
         * Para TipoOperacion #COMPRA, el precio siempre proviene del catálogo
         * vigente y no se admite precioAcordadoCentavos. Para TipoOperacion #VENTA,
         * si precioAcordadoCentavos viene informado,
         * se valida que sea mayor a cero y que exista una sesión de Administrador
         * autenticada; de lo contrario se rechaza.
         * 
         *
         * @param input datos del renglón a cotizar (material, tipo, cantidad, unidad y precio acordado
         * opcional solo para ventas autorizadas)
         * 
         * @return detalle calculado con precio unitario vigente/acordado y subtotal en
         * centavos
         * @throws domain.exception.MaterialInactivoException  si el material está desactivado (RF-05)
         * @throws domain.exception.PesoInvalidoException si la cantidad es &lt;= 0 o inválida respecto a la unidad indicada (RNF-04)
         * @throws domain.exception.PrecioInvalidoException si se envía un precio acordado en una compra o con valor &lt;= 0 (RF-06)
         * @throws domain.exception.AccesoNoAutorizadoException si se intenta fijar un precio acordado en venta sin sesión de Administrador 
         * autenticada (RN-02,RNF-06)
         * @throws IllegalArgumentException si input es nulo o la unidad no es válida "Kg" o "Pz"
         */
        DetalleCalculoOutput calcularImporteRenglon(CalcularImporteInput input);

        /**
         * Registra una operación de compra en el establecimiento indicado,
         * asignando automáticamente fecha/hora y el siguiente folio consecutivo compartido,
         * calculando los importes desde el catálogo vigente, aumentando el inventario y
         * generando el movimiento {@code ENTRADA_COMPRA} en una sola transacción
         * (RF-08, RF-09, RF-12, RF-13, RF-14, RN-03, RN-04, CU-01
         *
         * @param input datos de la compra (establecimiento, proveedor, trabajador,renglones, estado de pago
         *  y responsable de pago si nace PAGADO
         * @return resultado con la operación inmutable registrada y el estado de la impresión
         * @throws domain.exception.EstablecimientoNoSeleccionadoException si no existe un establecimiento activo válido (RF-01,RN-01)
         * @throws domain.exception.PeriodoNoAbiertoException  si no hay un periodo semanal abierto en el establecimiento (CU-05)
         * @throws domain.exception.DatosOperacionIncompletosException     si falta el proveedor, el trabajador o el responsable de pago 
         * cuando nace PAGADO (RF-09,RF-18, RN-13,CU-01 6a)
         * @throws domain.exception.OperacionSinDetallesException si la lista de renglones está vacío (RF-09)
         * @throws domain.exception.MaterialInactivoException si algún material está desactivado (RF-05)
         * @throws domain.exception.InventarioNoInicializadoException si algún material aún no tiene registro en el inventario del establecimiento (RF-25)
         * @throws domain.exception.PesoInvalidoException  si alguna cantidad es &lt;= 0 o inválida para su unidad (RNF-04)
         */
        ResultadoRegistroOperacion registrarCompra(RegistrarCompraInput input);

        /**
         * Registra una operación de venta
         * validando existencias suficientes, asignando fecha/hora y folio consecutivo
         * compartido, descontando el inventario y generando el movimiento
         * SALIDA_VENTA en una sola transacción atómica
         * 
         * @param input datos de la venta (establecimiento, cliente, trabajador,renglones, estado de pago y responsable de pago 
         * si nace PAGADO
         * @return resultado con la operación inmutable registrada y el estado de la impresión
         * @throws domain.exception.EstablecimientoNoSeleccionadoException si no existe un establecimiento activo válido (RF-01,RN-01)
         * @throws domain.exception.PeriodoNoAbiertoException si no hay un periodo semanal abierto en el establecimiento (CU-05)
         * @throws domain.exception.DatosOperacionIncompletosException si falta el cliente, el trabajador o el responsable de pago cuando nace PAGADO (RF-10,RF-18, RN-13,CU-02 6a)
         * @throws domain.exception.OperacionSinDetallesException si la lista de renglones está vacía (RF-10)
         * @throws domain.exception.MaterialInactivoException si algún material está desactivado (RF-05)
         * @throws domain.exception.InventarioNoInicializadoException si algún material aún no tiene registro en el inventario del establecimiento (RF-25)
         * @throws domain.exception.PesoInvalidoException si alguna cantidad es &lt;= 0 o inválida para su unidad (RNF-04)
         * @throws domain.exception.PrecioInvalidoException si algún precio acordado es &lt;= 0 (RF-06)
         * @throws domain.exception.AccesoNoAutorizadoException si algún renglón incluye precio acordado sin sesión de Administrador autenticada (RN-02,RNF-06)
         * @throws domain.exception.StockInsuficienteException si la cantidad solicitada de algún material supera las existencias disponibles; la excepción
         * expone material,existencia actual y cantidad solicitada (RF-15,RN-05, CU-02,7a)
         */
        ResultadoRegistroOperacion registrarVenta(RegistrarVentaInput input);

        /**
         * Consulta (solo lectura) las operaciones visibles en el historial de la semana
         * actual del establecimiento indicado, aplicando filtros opcionales.
         *
         * @param establecimientoId   identificador del establecimiento activo (RN-01)
         * @param filtroFolioOCliente texto opcional para filtrar por número consecutivo
         * (folio) o nombre de cliente/proveedor; null o en blanco para no filtrar
         * @param fechaOpcional, fecha opcional para filtrar operaciones; null para incluir todo el periodo actual
         * @return lista inmutable de operaciones que cumplen los criterios de búsqueda
         * @throws domain.exception.EstablecimientoNoSeleccionadoException si el establecimiento no existe o no está activo (RF-01,RN-01)
         * @throws domain.exception.PeriodoNoAbiertoException si no existe un periodo semanal abierto para el establecimiento (CU-05)
         */
        List<OperacionOutput> consultarHistorialSemanaActual(
                        long establecimientoId,
                        String filtroFolioOCliente,
                        LocalDate fechaOpcional);

        /**
         * Obtiene (solo lectura) las operaciones más recientes del establecimiento
         * activo, ordenadas de la más nueva a la más antigua, para alimentar el resumen rápido
         * en la pantalla principal ({@code Tabla_UltimasVentas} / últimos registros).
         *
         * @param establecimientoId identificador del establecimiento activo (RN-01)
         * @param cantidad máxima de operaciones a devolver (debe ser &gt; 0)
         * @return lista inmutable con hasta {@code limite} operaciones recientes
         * @throws domain.exception.EstablecimientoNoSeleccionadoException si el
         * establecimiento no existe o no está activo (RF-01,RN-01)
         * @throws IllegalArgumentException si limite <= 0
         */
        List<OperacionOutput> consultarUltimasOperaciones(long establecimientoId, int limite);

        /**
         * Reimprime el ticket térmico de una operación previamente registrada,
         * mostrando su EstadoPago vigente y una marca explícita de COPIA, además
         * de la leyenda obligatoria y el espacio para sello y firma
         * (<strong>RF-26, RF-27, RF-28, RF-29, RNF-09</strong>).
         *
         * @param idOperacion identificador único de la operación a reimprimir
         * @return resultado de la impresión indicando éxito/fallo, estado de pago vigente y marca de copia
         * @throws IllegalArgumentException si no existe una operación con idOperacion
         */
        ResultadoImpresionTicket reimprimirTicket(long idOperacion);


    /**
     * Resultado de intentar leer el peso desde la báscula electrónica (RF-11, RNF-09).
     *
     * @param lecturaExitosa        {@code true} si se obtuvo una lectura estable
     * @param pesoGramos            peso leído en gramos enteros (RNF-04); {@code null}
     *                              si la lectura falló
     * @param requiereCapturaManual {@code true} si debe habilitarse el ingreso manual
     * @param mensajeError          descripción del fallo de hardware o {@code null} si
     *                              tuvo éxito
     */
    record ResultadoLecturaBascula(
            boolean lecturaExitosa,
            Integer pesoGramos,
            boolean requiereCapturaManual,
            String mensajeError
    ) {
    }

    /**
     * Datos necesarios para cotizar un renglón sin efectos secundarios (RF-12, RNF-04).
     *
     * @param idMaterial             identificador del material del catálogo compartido
     * @param tipoOperacion          {@link TipoOperacion#COMPRA} o {@link TipoOperacion#VENTA}
     * @param cantidad               gramos enteros si {@code unidad} es {@code "Kg"}, o
     *                               piezas enteras si es {@code "Pz"} (debe ser &gt; 0)
     * @param unidad                 {@code "Kg"} o {@code "Pz"}
     * @param precioAcordadoCentavos precio unitario acordado opcional en centavos; solo
     *                               admitido en {@code VENTA} (&gt; 0) con sesión Admin
     */
    record CalcularImporteInput(
            long idMaterial,
            TipoOperacion tipoOperacion,
            int cantidad,
            String unidad,
            Integer precioAcordadoCentavos
    ) {
    }

    /**
     * Resultado del cálculo centralizado de un renglón (RF-12, RNF-04).
     *
     * @param idMaterial             identificador del material
     * @param nombreMaterial         nombre vigente del material en catálogo
     * @param cantidad               cantidad en gramos ({@code "Kg"}) o piezas ({@code "Pz"})
     * @param unidad                 {@code "Kg"} o {@code "Pz"}
     * @param precioUnitarioCentavos precio unitario aplicado en centavos
     * @param subtotalCentavos       importe del renglón en centavos con redondeo único
     * @param precioAcordadoAplicado {@code true} si se aplicó un precio acordado distinto
     *                               al catálogo (solo posible en {@code VENTA} como Admin)
     */
    record DetalleCalculoOutput(
            long idMaterial,
            String nombreMaterial,
            int cantidad,
            String unidad,
            int precioUnitarioCentavos,
            int subtotalCentavos,
            boolean precioAcordadoAplicado
    ) {
    }

    /**
     * Renglón de entrada para registrar una compra (siempre usa precio del catálogo).
     *
     * @param idMaterial    identificador del material activo
     * @param cantidad      gramos enteros si {@code unidad} es {@code "Kg"}, o piezas
     *                      enteras si es {@code "Pz"} (RNF-04)
     * @param unidad        {@code "Kg"} o {@code "Pz"}
     * @param capturaManual {@code true} si el peso se capturó manualmente por falla de
     *                      báscula (RF-11; se audita en el registro, no en el ticket)
     */
    record LineaCompraInput(
            long idMaterial,
            int cantidad,
            String unidad,
            boolean capturaManual
    ) {
    }

    /**
     * Renglón de entrada para registrar una venta (permite precio acordado solo como Admin).
     *
     * @param idMaterial             identificador del material activo
     * @param cantidad               gramos enteros si {@code unidad} es {@code "Kg"}, o
     *                               piezas enteras si es {@code "Pz"} (RNF-04)
     * @param unidad                 {@code "Kg"} o {@code "Pz"}
     * @param capturaManual          {@code true} si el peso se capturó manualmente por
     *                               falla de báscula (RF-11; no se imprime en el ticket)
     * @param precioAcordadoCentavos precio unitario acordado opcional en centavos (&gt; 0);
     *                               si es {@code null} se usa {@code Material.precioVentaCentavos}
     */
    record LineaVentaInput(
            long idMaterial,
            int cantidad,
            String unidad,
            boolean capturaManual,
            Integer precioAcordadoCentavos
    ) {
    }

    /**
     * Datos de entrada para registrar una compra (RF-09, RF-18, RN-01, RN-13, CU-01).
     *
     * @param establecimientoId identificador del establecimiento activo
     * @param proveedor         nombre del proveedor o recolector
     * @param trabajador        nombre del trabajador responsable del registro
     * @param detalles          lista no vacía de renglones de compra
     * @param estadoPago        estado inicial ({@link EstadoPago#PAGADO} o {@link EstadoPago#PENDIENTE})
     * @param responsablePago   nombre de quien realizó/registró el pago; obligatorio si
     *                          {@code estadoPago == PAGADO}
     */
    record RegistrarCompraInput(
            long establecimientoId,
            String proveedor,
            String trabajador,
            List<LineaCompraInput> detalles,
            EstadoPago estadoPago,
            String responsablePago
    ) {
    }

    /**
     * Datos de entrada para registrar una venta (RF-10, RF-18, RN-01, RN-13, CU-02).
     *
     * @param establecimientoId identificador del establecimiento activo
     * @param cliente           nombre del cliente o mayorista
     * @param trabajador        nombre del trabajador responsable del registro
     * @param detalles          lista no vacía de renglones de venta
     * @param estadoPago        estado inicial ({@link EstadoPago#PAGADO} o {@link EstadoPago#PENDIENTE})
     * @param responsablePago   nombre de quien realizó/registró el pago; obligatorio si
     *                          {@code estadoPago == PAGADO}
     */
    record RegistrarVentaInput(
            long establecimientoId,
            String cliente,
            String trabajador,
            List<LineaVentaInput> detalles,
            EstadoPago estadoPago,
            String responsablePago
    ) {
    }

    /**
     * Representación inmutable de un renglón ya registrado dentro de una operación.
     *
     * @param idMaterial             identificador del material
     * @param nombreMaterial         nombre histórico congelado del material
     * @param cantidad               gramos ({@code "Kg"}) o piezas ({@code "Pz"})
     * @param unidad                 {@code "Kg"} o {@code "Pz"}
     * @param precioUnitarioCentavos precio unitario congelado en centavos (RF-08, RN-03)
     * @param subtotalCentavos       subtotal congelado en centavos (RNF-04)
     * @param capturaManual          indica captura manual para auditoría interna;
     *                               <strong>no debe imprimirse en el ticket (RF-11)</strong>
     * @param precioAcordadoAplicado {@code true} si se usó un precio acordado en venta
     */
    record RenglonOperacionOutput(
            long idMaterial,
            String nombreMaterial,
            int cantidad,
            String unidad,
            int precioUnitarioCentavos,
            int subtotalCentavos,
            boolean capturaManual,
            boolean precioAcordadoAplicado
    ) {
    }

    /**
     * Representación inmutable de una operación confirmada para vistas e historial.
     *
     * @param idOperacion                identificador único en persistencia
     * @param establecimientoId          identificador del establecimiento dueño
     * @param numeroConsecutivo          folio consecutivo compartido por local (RF-13, RN-12)
     * @param tipo                       {@link TipoOperacion#COMPRA} o {@link TipoOperacion#VENTA}
     * @param fechaRegistro              fecha y hora original de la operación (RF-20, RN-07)
     * @param nombreClienteOProveedor    nombre del cliente (venta) o proveedor (compra)
     * @param nombreTrabajador           nombre del trabajador responsable (RN-13)
     * @param totalCentavos              importe total en centavos (RNF-04)
     * @param estadoPago                 {@link EstadoPago#PAGADO} o {@link EstadoPago#PENDIENTE}
     * @param fechaPago                  fecha y hora de liquidación; {@code null} si sigue pendiente
     * @param responsablePago            nombre de quien liquidó; {@code null} si sigue pendiente
     * @param liquidadaDePeriodoAnterior {@code true} si nació en una semana anterior y se
     *                                   liquidó en la actual (RF-32, RN-07)
     * @param detalles                   lista inmutable de renglones congelados
     */
    record OperacionOutput(
            long idOperacion,
            long establecimientoId,
            int numeroConsecutivo,
            TipoOperacion tipo,
            LocalDateTime fechaRegistro,
            String nombreClienteOProveedor,
            String nombreTrabajador,
            int totalCentavos,
            EstadoPago estadoPago,
            LocalDateTime fechaPago,
            String responsablePago,
            boolean liquidadaDePeriodoAnterior,
            List<RenglonOperacionOutput> detalles
    ) {
    }

    /**
     * Resultado devuelto tras confirmar una compra o venta, separando el éxito
     * transaccional del resultado de la impresora térmica (RF-29, RNF-09).
     *
     * @param operacion        operación ya persistida de forma atómica e inmutable
     * @param ticketImpreso    {@code true} si el ticket físico se imprimió correctamente
     * @param mensajeImpresion detalle de error si falló la impresora (para indicar que
     *                         puede reimprimirse desde historial); {@code null} si tuvo éxito
     */
    record ResultadoRegistroOperacion(
            OperacionOutput operacion,
            boolean ticketImpreso,
            String mensajeImpresion
    ) {
    }

    /**
     * Resultado de la solicitud de reimpresión de un ticket desde el historial
     * (RF-28, RF-29, RNF-09).
     *
     * @param exito             {@code true} si la impresora emitió la copia correctamente
     * @param idOperacion       identificador de la operación solicitada
     * @param numeroConsecutivo folio consecutivo impreso en el ticket
     * @param estadoPagoVigente estado de pago actual reflejado en el comprobante
     * @param esCopia           siempre {@code true} al tratarse de una reimpresión
     * @param mensajeError      descripción del fallo si {@code exito == false}; {@code null}
     *                          en caso contrario
     */
    record ResultadoImpresionTicket(
            boolean exito,
            long idOperacion,
            int numeroConsecutivo,
            EstadoPago estadoPagoVigente,
            boolean esCopia,
            String mensajeError
    ) {
    }
}
