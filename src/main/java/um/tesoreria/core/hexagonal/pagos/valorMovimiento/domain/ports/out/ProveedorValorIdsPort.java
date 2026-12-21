package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out;

import java.util.List;

/** Resuelve los valores que integran una orden de pago sin exponer el modelo del slice dueño. */
public interface ProveedorValorIdsPort {

    List<Long> findValorMovimientoIdsByProveedorMovimientoId(Long proveedorMovimientoId);
}
