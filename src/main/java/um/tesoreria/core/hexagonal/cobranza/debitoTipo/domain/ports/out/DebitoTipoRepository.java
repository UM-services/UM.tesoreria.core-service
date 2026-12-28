package um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.model.DebitoTipo;
import java.util.List;
import java.util.Optional;

public interface DebitoTipoRepository {
    Optional<DebitoTipo> findById(Integer debitoTipoId);
}
