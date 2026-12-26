package domain.exception;

/**
 * Se lanza cuando una venta o un ajuste negativo pide más cantidad de
 * la que hay en existencia. El inventario nunca queda negativo.
 * Las cantidades se expresan en la unidad base del material: gramos para
 * KG y piezas para PIEZA. La pantalla se encarga de mostrarlas con su unidad.
 * Respalda RF-15, RF-24, RN-05, CU-02 (7a) y CU-04 (2a).
 */
public class StockInsuficienteException extends DomainException {

    private final String nombreMaterial;
    private final long existenciaActual;
    private final long cantidadSolicitada;

    public StockInsuficienteException(String nombreMaterial, long existenciaActual, long cantidadSolicitada) {
        super("Existencia insuficiente de " + nombreMaterial
                + ": disponible " + existenciaActual
                + ", solicitado " + cantidadSolicitada);
        this.nombreMaterial = nombreMaterial;
        this.existenciaActual = existenciaActual;
        this.cantidadSolicitada = cantidadSolicitada;
    }

    public String getNombreMaterial() {
        return nombreMaterial;
    }

    public long getExistenciaActual() {
        return existenciaActual;
    }

    public long getCantidadSolicitada() {
        return cantidadSolicitada;
    }
}
