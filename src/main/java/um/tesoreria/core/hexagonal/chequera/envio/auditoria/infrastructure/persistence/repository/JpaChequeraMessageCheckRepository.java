package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.entity.ChequeraMessageCheckEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaChequeraMessageCheckRepository extends JpaRepository<ChequeraMessageCheckEntity, UUID> {

    Optional<ChequeraMessageCheckEntity> findByChequeraMessageCheckId(UUID chequeraMessageCheckId);

    List<ChequeraMessageCheckEntity> findAllByChequeraSerieIdIn(Collection<Long> chequeraSerieIds);

}
