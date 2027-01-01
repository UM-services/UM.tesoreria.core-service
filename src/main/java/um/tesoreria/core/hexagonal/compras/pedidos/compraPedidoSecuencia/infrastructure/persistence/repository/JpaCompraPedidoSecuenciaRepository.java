package um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoSecuencia.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoSecuencia.infrastructure.persistence.entity.CompraPedidoSecuenciaEntity;

import java.util.Optional;

@Repository
public interface JpaCompraPedidoSecuenciaRepository
        extends JpaRepository<CompraPedidoSecuenciaEntity, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CompraPedidoSecuenciaEntity> findWithLockByEjercicioId(Integer ejercicioId);

}
