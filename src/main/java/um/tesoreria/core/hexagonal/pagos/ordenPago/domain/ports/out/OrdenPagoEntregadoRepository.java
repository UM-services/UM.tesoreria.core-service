package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEntregado;

import java.util.Optional;

public interface OrdenPagoEntregadoRepository {
    Optional<OrdenPagoEntregado> findByOrdenPagoId(Long ordenPagoId);
}
