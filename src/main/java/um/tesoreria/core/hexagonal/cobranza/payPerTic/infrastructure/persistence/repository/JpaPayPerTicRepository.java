package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.entity.PayPerTicEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaPayPerTicRepository extends JpaRepository<PayPerTicEntity, String> {

    List<PayPerTicEntity> findAllByPaymentdateBetween(OffsetDateTime desde, OffsetDateTime hasta);

    Optional<PayPerTicEntity> findByPayperticId(String payperticId);

}
