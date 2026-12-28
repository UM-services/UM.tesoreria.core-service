package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in;

public interface ExistsByProveedorMovimientoReferenciaUseCase {
    /** Hay líneas de asiento que referencian al movimiento por {@code proveedormovimiento_id} o {@code proveedormovimiento_id_orden_pago}. */
    boolean existsByProveedorMovimientoReferencia(Long proveedorMovimientoId);
}
