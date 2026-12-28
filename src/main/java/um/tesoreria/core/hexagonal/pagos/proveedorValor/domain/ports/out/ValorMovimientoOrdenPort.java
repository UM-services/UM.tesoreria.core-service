package um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out;

import java.util.List;
import java.util.Map;

/** Datos mínimos del valor movimiento para ordenar el detalle como el legacy. */
public interface ValorMovimientoOrdenPort {

    Map<Long, ValorOrden> findOrdenByValorMovimientoIds(List<Long> valorMovimientoIds);

    record ValorOrden(Integer valorId, Long numero) {
    }
}
