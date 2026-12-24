package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.infrastructure.persistence.entity.CompraFormalizacionSecuenciaEntity;

import java.util.Optional;

@Repository
public interface JpaCompraFormalizacionSecuenciaRepository
        extends JpaRepository<CompraFormalizacionSecuenciaEntity, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CompraFormalizacionSecuenciaEntity> findWithLockByEjercicioId(Integer ejercicioId);

}
