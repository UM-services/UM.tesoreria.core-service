package um.tesoreria.core.hexagonal.chequera.alcance.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceChequera;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceLock;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.ports.out.AlcanceLockRepository;
import um.tesoreria.core.hexagonal.chequera.alcance.infrastructure.persistence.entity.AlcanceLockEntity;
import um.tesoreria.core.hexagonal.chequera.alcance.infrastructure.persistence.repository.JpaAlcanceLockRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaAlcanceLockRepositoryAdapter implements AlcanceLockRepository {

    private final JpaAlcanceLockRepository repository;

    @Override
    public AlcanceLock crear(AlcanceLock lock) {
        AlcanceLockEntity entity = repository.saveAndFlush(toEntity(lock));
        return toDomain(entity);
    }

    @Override
    public Optional<AlcanceLock> findByAlcance(AlcanceChequera alcance) {
        return repository.findFirstByLectivoIdAndFacultadIdAndGeograficaId(
                        alcance.lectivoId(), alcance.facultadId(), alcance.geograficaId())
                .map(this::toDomain);
    }

    @Override
    @Transactional
    public void eliminar(AlcanceChequera alcance) {
        repository.deleteByLectivoIdAndFacultadIdAndGeograficaId(
                alcance.lectivoId(), alcance.facultadId(), alcance.geograficaId());
    }

    @Override
    public List<AlcanceLock> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    private AlcanceLockEntity toEntity(AlcanceLock lock) {
        return AlcanceLockEntity.builder()
                .lockId(lock.getLockId())
                .lectivoId(lock.getLectivoId())
                .facultadId(lock.getFacultadId())
                .geograficaId(lock.getGeograficaId())
                .tipo(lock.getTipo())
                .refId(lock.getRefId())
                .usuarioLogin(lock.getUsuarioLogin())
                .build();
    }

    private AlcanceLock toDomain(AlcanceLockEntity entity) {
        return AlcanceLock.builder()
                .lockId(entity.getLockId())
                .lectivoId(entity.getLectivoId())
                .facultadId(entity.getFacultadId())
                .geograficaId(entity.getGeograficaId())
                .tipo(entity.getTipo())
                .refId(entity.getRefId())
                .usuarioLogin(entity.getUsuarioLogin())
                .created(entity.getCreated() == null ? null
                        : entity.getCreated().atOffset(java.time.ZoneOffset.UTC))
                .build();
    }
}
