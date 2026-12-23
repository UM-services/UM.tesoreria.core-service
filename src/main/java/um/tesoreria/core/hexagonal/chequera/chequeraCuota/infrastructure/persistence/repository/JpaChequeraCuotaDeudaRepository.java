package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;

@Repository
public interface JpaChequeraCuotaDeudaRepository extends JpaRepository<ChequeraCuotaEntity, Long>,
        JpaChequeraCuotaDeudaRepositoryCustom {

}
