package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.entity.CuentaSearchEntity;

import java.math.BigDecimal;

@Repository
public interface JpaCuentaSearchRepository extends JpaRepository<CuentaSearchEntity, BigDecimal>,
        JpaCuentaSearchRepositoryCustom {
}
