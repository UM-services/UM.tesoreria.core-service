package um.tesoreria.core.hexagonal.dependencias.facultad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadPersona;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadPersonasByPersonaUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out.FacultadPersonaRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetFacultadPersonasByPersonaUseCaseImpl implements GetFacultadPersonasByPersonaUseCase {

    private final FacultadPersonaRepository repository;

    @Override
    public List<FacultadPersona> getByPersona(BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        return repository.findAllByPersonaIdAndDocumentoIdAndLectivoId(personaId, documentoId, lectivoId);
    }
}
