package um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.ports.in;

import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.model.DebitoTipo;
import java.util.Optional;

public interface GetDebitoTipoByIdUseCase {
    Optional<DebitoTipo> getDebitoTipoById(Integer debitoTipoId);
}
