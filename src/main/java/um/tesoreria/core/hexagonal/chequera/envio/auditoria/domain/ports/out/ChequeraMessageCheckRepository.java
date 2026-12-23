package um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.ChequeraMessageCheck;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChequeraMessageCheckRepository {

    Optional<ChequeraMessageCheck> findByChequeraMessageCheckId(UUID chequeraMessageCheckId);

    List<ChequeraMessageCheck> findAllByChequeraSerieIdIn(Collection<Long> chequeraSerieIds);

    ChequeraMessageCheck save(ChequeraMessageCheck chequeraMessageCheck);

}
