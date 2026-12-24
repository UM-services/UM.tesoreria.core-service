package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out;

import java.util.List;

public interface ProveedorMovimientoComprobanteGateway {

    List<Integer> findComprobanteIdsByOrdenPagoAndTipoTransaccion(Integer tipoTransaccionId);

    List<Integer> findComprobanteIdsByOrdenPago();

    List<Integer> findComprobanteIdsByTipoTransaccion(Integer tipoTransaccionId);

}
