package um.tesoreria.core.hexagonal.compras.compra.application.exception;

/** La orden de pago no existe (o ya fue eliminada). */
public class OrdenPagoNoEncontradaException extends RuntimeException {

    private static final long serialVersionUID = -2716409873360950174L;

    public OrdenPagoNoEncontradaException(Long proveedorMovimientoId) {
        super("La orden de pago " + proveedorMovimientoId + " no existe o ya fue eliminada");
    }
}
