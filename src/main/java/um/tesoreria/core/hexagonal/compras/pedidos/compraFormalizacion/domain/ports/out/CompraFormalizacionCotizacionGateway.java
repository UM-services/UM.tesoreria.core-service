package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionAdjudicacionDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionProcesoDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.PedidoItemDatos;

import java.util.List;
import java.util.Optional;

public interface CompraFormalizacionCotizacionGateway {

    Optional<CotizacionAdjudicacionDatos> findAdjudicacion(Long compraCotizacionId);

    List<CotizacionProcesoDatos> listarAdjudicadas(Integer ejercicioId);

    Optional<CotizacionProcesoDatos> findById(Long compraCotizacionId);

    void formalizarCotizacion(Long compraCotizacionId);

    List<Integer> findPedidoIdsByProceso(Long compraCotizacionId);

    List<PedidoItemDatos> findPedidoItems(Integer compraPedidoId);

}
