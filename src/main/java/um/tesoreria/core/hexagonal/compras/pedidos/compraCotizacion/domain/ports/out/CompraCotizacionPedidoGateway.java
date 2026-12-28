package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.domain.ports.out;

import java.math.BigDecimal;
import java.util.Optional;

/** Puente de la cotización con los trámites de pedido y el mínimo de cotizaciones. */
public interface CompraCotizacionPedidoGateway {

    Optional<Integer> resolverMinimo(Integer ejercicioId, BigDecimal monto);

    void marcarEnCotizacion(Integer compraPedidoId);

    void marcarPendienteAdjudicacion(Integer compraPedidoId);

    void marcarAdjudicado(Integer compraPedidoId);

    void marcarFormalizado(Integer compraPedidoId);

}
