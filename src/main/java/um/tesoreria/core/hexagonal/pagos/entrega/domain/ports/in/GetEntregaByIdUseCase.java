package um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;

import java.util.Optional;

public interface GetEntregaByIdUseCase {
    Optional<Entrega> getEntregaById(Long entregaId);
}
