package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CompraFormalizacion;

import java.util.List;
import java.util.Optional;

/** Contrato público de consulta de órdenes de compra para los slices del subdominio. */
public interface CompraFormalizacionProcesoUseCase {

    Optional<CompraFormalizacion> getById(Long compraFormalizacionId);

    List<CompraFormalizacion> listarPorEjercicio(Integer ejercicioId);

}
