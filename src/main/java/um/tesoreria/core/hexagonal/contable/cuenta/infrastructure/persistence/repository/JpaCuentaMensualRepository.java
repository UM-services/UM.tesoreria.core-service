package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.entity.CuentaMensualEntity;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.entity.CuentaMensualEntityId;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface JpaCuentaMensualRepository extends JpaRepository<CuentaMensualEntity, CuentaMensualEntityId> {
    List<CuentaMensualEntity> findAllByAnhoAndMesAndCuentaBetween(Integer anho, Integer mes, BigDecimal desde,
                                                                 BigDecimal hasta);
}
