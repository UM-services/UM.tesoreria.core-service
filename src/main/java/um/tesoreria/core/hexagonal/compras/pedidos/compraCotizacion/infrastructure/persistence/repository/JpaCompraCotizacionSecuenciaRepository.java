package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.infrastructure.persistence.entity.CompraCotizacionSecuenciaEntity;

import java.util.Optional;

@Repository
public interface JpaCompraCotizacionSecuenciaRepository
        extends JpaRepository<CompraCotizacionSecuenciaEntity, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CompraCotizacionSecuenciaEntity> findWithLockByEjercicioId(Integer ejercicioId);

}
