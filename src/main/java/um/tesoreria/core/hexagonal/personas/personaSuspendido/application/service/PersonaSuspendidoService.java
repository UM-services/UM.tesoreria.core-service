package um.tesoreria.core.hexagonal.personas.personaSuspendido.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.application.exception.PersonaSuspendidoException;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.model.PersonaSuspendido;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.in.PersonaSuspendidoUseCase;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.out.PersonaSuspendidoRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonaSuspendidoService implements PersonaSuspendidoUseCase {

    private final PersonaSuspendidoRepository repository;

    @Override
    public List<PersonaSuspendido> findAllBySede(Integer facultadId, Integer geograficaId) {
        return repository.findAllByFacultadIdAndGeograficaId(facultadId, geograficaId);
    }

    @Override
    public PersonaSuspendido findByPersonaSuspendidoId(Long personaSuspendidoId) {
        return repository.findByPersonaSuspendidoId(personaSuspendidoId)
                .orElseThrow(() -> new PersonaSuspendidoException(personaSuspendidoId));
    }

    @Override
    public PersonaSuspendido findByUnique(BigDecimal personaId, Integer documentoId) {
        return repository.findByPersonaIdAndDocumentoId(personaId, documentoId)
                .orElseThrow(() -> new PersonaSuspendidoException(personaId, documentoId));
    }

    @Override
    public PersonaSuspendido add(PersonaSuspendido personaSuspendido) {
        return repository.save(personaSuspendido);
    }

    @Override
    public PersonaSuspendido update(PersonaSuspendido newPersonaSuspendido, Long personaSuspendidoId) {
        return repository.findByPersonaSuspendidoId(personaSuspendidoId).map(personaSuspendido -> {
            PersonaSuspendido updated = PersonaSuspendido.builder()
                    .personaSuspendidoId(personaSuspendidoId)
                    .personaId(newPersonaSuspendido.getPersonaId())
                    .documentoId(newPersonaSuspendido.getDocumentoId())
                    .facultadId(newPersonaSuspendido.getFacultadId())
                    .geograficaId(newPersonaSuspendido.getGeograficaId())
                    .notificado(newPersonaSuspendido.getNotificado())
                    .build();
            return repository.save(updated);
        }).orElseThrow(() -> new PersonaSuspendidoException(personaSuspendidoId));
    }

    @Override
    @Transactional
    public void delete(Long personaSuspendidoId) {
        repository.deleteByPersonaSuspendidoId(personaSuspendidoId);
    }

}
