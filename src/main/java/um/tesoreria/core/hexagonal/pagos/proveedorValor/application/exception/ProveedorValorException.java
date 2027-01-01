package um.tesoreria.core.hexagonal.pagos.proveedorValor.application.exception;

public class ProveedorValorException extends RuntimeException {

    public ProveedorValorException(Long valorMovimientoId) {
        super("No se encontró el proveedor valor con valor movimiento " + valorMovimientoId);
    }

    public ProveedorValorException() {
        super("No se encontró el proveedor valor");
    }
}
