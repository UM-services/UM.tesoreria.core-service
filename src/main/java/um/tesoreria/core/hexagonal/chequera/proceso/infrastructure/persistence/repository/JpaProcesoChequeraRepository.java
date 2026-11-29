package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoEstado;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.persistence.entity.ProcesoChequeraEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaProcesoChequeraRepository extends JpaRepository<ProcesoChequeraEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ProcesoChequeraEntity> findWithLockByProcesoId(Long procesoId);

    List<ProcesoChequeraEntity> findAllByEstadoInOrderByProcesoIdAsc(List<ProcesoEstado> estados);

    Optional<ProcesoChequeraEntity> findFirstByLectivoIdAndFacultadIdAndGeograficaIdAndEstadoInOrderByProcesoIdDesc(
            Integer lectivoId, Integer facultadId, Integer geograficaId, List<ProcesoEstado> estados);

    List<ProcesoChequeraEntity> findAllByEstadoInAndFinalizadoBefore(List<ProcesoEstado> estados,
                                                                     OffsetDateTime finalizadoLimite);

    List<ProcesoChequeraEntity> findTop50ByLectivoIdOrderByProcesoIdDesc(Integer lectivoId);
}
