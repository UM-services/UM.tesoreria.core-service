package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.exception;

public class ValorMovimientoException extends RuntimeException {

    public ValorMovimientoException() {
        super("Valor movimiento no encontrado");
    }

    public ValorMovimientoException(Long valorMovimientoId) {
        super("No se encontró el valor movimiento con id: " + valorMovimientoId);
    }

    public ValorMovimientoException(Integer valorId, Long numero) {
        super("No se encontró el valor movimiento " + valorId + " / " + numero);
    }

    public ValorMovimientoException(java.time.OffsetDateTime fechaContable, Integer ordenContable) {
        super("No se encontró el valor movimiento " + fechaContable + " / " + ordenContable);
    }

    public ValorMovimientoException(Integer valorId, Long numero, Long bancariaId) {
        super("No se encontró el valor movimiento " + valorId + " / " + numero + " / " + bancariaId);
    }
}
