package um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.model.PersonaSuspendido;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.out.PersonaSuspendidoRepository;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.persistence.mapper.PersonaSuspendidoMapper;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.persistence.repository.JpaPersonaSuspendidoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPersonaSuspendidoRepositoryAdapter implements PersonaSuspendidoRepository {

    private final JpaPersonaSuspendidoRepository jpaRepository;
    private final PersonaSuspendidoMapper mapper;

    @Override
    public List<PersonaSuspendido> findAllByFacultadIdAndGeograficaId(Integer facultadId, Integer geograficaId) {
        return jpaRepository.findAllByFacultadIdAndGeograficaId(facultadId, geograficaId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public Optional<PersonaSuspendido> findByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId) {
        return jpaRepository.findByPersonaIdAndDocumentoId(personaId, documentoId).map(mapper::toDomain);
    }

    @Override
    public Optional<PersonaSuspendido> findByPersonaSuspendidoId(Long personaSuspendidoId) {
        return jpaRepository.findByPersonaSuspendidoId(personaSuspendidoId).map(mapper::toDomain);
    }

    @Override
    public PersonaSuspendido save(PersonaSuspendido personaSuspendido) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(personaSuspendido)));
    }

    @Override
    public void deleteByPersonaSuspendidoId(Long personaSuspendidoId) {
        jpaRepository.deleteByPersonaSuspendidoId(personaSuspendidoId);
    }

}
