package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.entity.PoliticaArancelariaJobEntity;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaPoliticaArancelariaJobRepository extends JpaRepository<PoliticaArancelariaJobEntity, Long> {

    Optional<PoliticaArancelariaJobEntity> findFirstByEstadoOrderByJobIdAsc(PoliticaArancelariaJobEstado estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PoliticaArancelariaJobEntity> findFirstWithLockByEstadoOrderByJobIdAsc(
            PoliticaArancelariaJobEstado estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PoliticaArancelariaJobEntity> findWithLockByJobId(Long jobId);

    List<PoliticaArancelariaJobEntity> findAllByEstadoOrderByJobIdAsc(PoliticaArancelariaJobEstado estado);

    List<PoliticaArancelariaJobEntity> findAllByEstadoInOrderByJobIdAsc(List<PoliticaArancelariaJobEstado> estados);

    List<PoliticaArancelariaJobEntity> findAllByEstadoAndHeartbeatBefore(PoliticaArancelariaJobEstado estado,
                                                                         OffsetDateTime heartbeatLimite);

    List<PoliticaArancelariaJobEntity> findAllByEstadoInAndFinalizadoBefore(List<PoliticaArancelariaJobEstado> estados,
                                                                           OffsetDateTime finalizadoLimite);

    boolean existsByEstadoIn(List<PoliticaArancelariaJobEstado> estados);

    boolean existsByLectivoIdAndDryRunFalseAndCreatedGreaterThanEqual(Integer lectivoId, LocalDateTime desde);
}
