package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequera;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoEstado;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.out.ProcesoChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.persistence.entity.ProcesoChequeraEntity;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.persistence.mapper.ProcesoChequeraMapper;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.persistence.repository.JpaProcesoChequeraRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaProcesoChequeraRepositoryAdapter implements ProcesoChequeraRepository {

    private final JpaProcesoChequeraRepository repository;
    private final ProcesoChequeraMapper mapper;

    @Override
    public ProcesoChequera create(ProcesoChequera proceso) {
        return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(proceso)));
    }

    @Override
    public Optional<ProcesoChequera> findByProcesoId(Long procesoId) {
        return repository.findById(procesoId).map(mapper::toDomain);
    }

    @Override
    public Optional<ProcesoChequera> findWithLockByProcesoId(Long procesoId) {
        return repository.findWithLockByProcesoId(procesoId).map(mapper::toDomain);
    }

    @Override
    public List<ProcesoChequera> findAvanzables() {
        return repository.findAllByEstadoInOrderByProcesoIdAsc(ProcesoEstado.noTerminales()).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<ProcesoChequera> findPendientes() {
        return findAvanzables();
    }

    @Override
    public Optional<ProcesoChequera> findActivoByAlcance(Integer lectivoId, Integer facultadId,
                                                         Integer geograficaId) {
        return repository.findFirstByLectivoIdAndFacultadIdAndGeograficaIdAndEstadoInOrderByProcesoIdDesc(
                        lectivoId, facultadId, geograficaId, ProcesoEstado.noTerminales())
                .map(mapper::toDomain);
    }

    @Override
    public ProcesoChequera update(ProcesoChequera proceso) {
        return mapper.toDomain(repository.save(mapper.toEntity(proceso)));
    }

    @Override
    public int deleteFinalizedBefore(OffsetDateTime finalizadoLimite) {
        List<ProcesoChequeraEntity> viejos = repository.findAllByEstadoInAndFinalizadoBefore(
                List.of(ProcesoEstado.COMPLETADO, ProcesoEstado.CANCELADO, ProcesoEstado.ERROR),
                finalizadoLimite);
        repository.deleteAll(viejos);
        return viejos.size();
    }

    @Override
    public List<ProcesoChequera> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<ProcesoChequera> findRecentByLectivo(Integer lectivoId) {
        return repository.findTop50ByLectivoIdOrderByProcesoIdDesc(lectivoId).stream()
                .map(mapper::toDomain).toList();
    }
}
