package um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.infrastructure.persistence.entity.CompraRecepcionSecuenciaEntity;

import java.util.Optional;

@Repository
public interface JpaCompraRecepcionSecuenciaRepository
        extends JpaRepository<CompraRecepcionSecuenciaEntity, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CompraRecepcionSecuenciaEntity> findWithLockByEjercicioId(Integer ejercicioId);

}
