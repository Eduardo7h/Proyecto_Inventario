package domain.port;

import domain.model.Material;
import java.util.List;

public inteface ICatalogoUseCase {

    /** 
    * RF-05: El administrador deberá poder crear y editar materiales (nombre único y estado
    * activo/inactivo). Un material con historial no podrá eliminarse, solo desactivarse.
    * RF-06: El administrador deberá poder definir y modificar el precio de compra y el precio
    * de venta, el material tiene unidad (kg o pieza) y el precio es por esa unidad, no solo
    * por kilogramo. Ambos deberán ser mayores que cero.
    */
    Material crearMaterial(String nombre, long precioCompra, long precioVenta, String unidad);
 
    // Se edita un material ya existente y regresa el material cambiado
    Material editarMaterial(long idMaterial, String nombre, long precioCompra, long precioVenta, String unidad);

    /**
    * RN-02 (Permisos): Solo el administrador puede modificar materiales y precios, ajustar el
    * inventario, cerrar la semana y gestionar respaldos. Los trabajadores registran operaciones,
    * cambian el estado de pago y consultan información.
    */
    void cambiarEstadoMaterial(long idMaterial, boolean activo);

    // Lista los materiales que estan activos.
    List<Material> listarMaterialesActivos();

    // Busca los materiales segun el filtro de texto que se utilice.
    Material buscarMateriales(String filtro);

    // Actualiza el precio de un material
    void actualizarPrecios(long idMaterial, long precioCompra, long precioVenta);
    
}

