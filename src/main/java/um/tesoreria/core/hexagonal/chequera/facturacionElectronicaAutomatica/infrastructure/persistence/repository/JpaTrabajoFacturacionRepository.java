package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.entity.TrabajoFacturacionEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaTrabajoFacturacionRepository extends JpaRepository<TrabajoFacturacionEntity, Long> {

    Optional<TrabajoFacturacionEntity> findByChequeraPagoId(Long chequeraPagoId);

    boolean existsByChequeraPagoId(Long chequeraPagoId);

    List<TrabajoFacturacionEntity> findAllByChequeraPagoIdIn(List<Long> chequeraPagoIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TrabajoFacturacionEntity> findFirstByEstadoInAndProximoIntentoLessThanEqualOrderByTrabajoIdAsc(
            List<EstadoTrabajoFacturacion> estados, OffsetDateTime ahora);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TrabajoFacturacionEntity> findWithLockByTrabajoId(Long trabajoId);

    List<TrabajoFacturacionEntity> findAllByEstadoAndLeaseHastaBefore(EstadoTrabajoFacturacion estado,
                                                                      OffsetDateTime limite);

    long countByEstado(EstadoTrabajoFacturacion estado);

    long countByEstadoIn(List<EstadoTrabajoFacturacion> estados);

    List<TrabajoFacturacionEntity> findAllByEstadoInOrderByTrabajoIdAsc(List<EstadoTrabajoFacturacion> estados);

    Optional<TrabajoFacturacionEntity> findFirstByEstadoOrderByEmitidoDesc(EstadoTrabajoFacturacion estado);

    Page<TrabajoFacturacionEntity> findAllByEstadoOrderByTrabajoIdDesc(EstadoTrabajoFacturacion estado,
                                                                        Pageable pageable);

    Page<TrabajoFacturacionEntity> findAllByOrderByTrabajoIdDesc(Pageable pageable);
}
