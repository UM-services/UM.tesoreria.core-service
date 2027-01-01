package um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.exception;

public class BancoMovimientoException extends RuntimeException {

    public BancoMovimientoException() {
        super("No se encontró el banco movimiento");
    }

    public BancoMovimientoException(Long bancoMovimientoId) {
        super("No se encontró el banco movimiento con id: " + bancoMovimientoId);
    }
}
