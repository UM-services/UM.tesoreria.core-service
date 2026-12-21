package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.entity.CuentaMovimientoAsientoEntity;

import java.util.List;

@Repository
public interface JpaCuentaMovimientoAsientoRepository
        extends JpaRepository<CuentaMovimientoAsientoEntity, Long> {
    List<CuentaMovimientoAsientoEntity> findAllByAsientoIn(List<String> asientos);
}
