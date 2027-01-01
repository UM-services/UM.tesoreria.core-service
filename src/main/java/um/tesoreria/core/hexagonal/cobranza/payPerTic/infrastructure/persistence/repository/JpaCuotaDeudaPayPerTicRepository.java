package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.entity.CuotaDeudaPayPerTicEntity;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface JpaCuotaDeudaPayPerTicRepository extends JpaRepository<CuotaDeudaPayPerTicEntity, Long> {

    List<CuotaDeudaPayPerTicEntity> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta);

}
