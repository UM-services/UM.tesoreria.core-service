package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.domain.model.CompraAdjudicacion;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.domain.model.CompraCotizacion;

import java.util.List;
import java.util.Optional;

/** Fachada pública del proceso de cotización para formalización y otros slices del subdominio. */
public interface CompraCotizacionProcesoUseCase {

    Optional<CompraCotizacion> getById(Long compraCotizacionId);

    List<CompraCotizacion> listarAdjudicadas(Integer ejercicioId);

    Optional<CompraAdjudicacion> adjudicacion(Long compraCotizacionId);

    CompraCotizacion formalizar(Long compraCotizacionId);

    List<Integer> pedidoIdsByProceso(Long compraCotizacionId);

}
