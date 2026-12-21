package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadPersona;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out.FacultadPersonaRepository;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.mapper.FacultadPersonaMapper;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.repository.JpaFacultadPersonaRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaFacultadPersonaRepositoryAdapter implements FacultadPersonaRepository {

    private final JpaFacultadPersonaRepository jpaRepository;
    private final FacultadPersonaMapper mapper;

    @Override
    public List<FacultadPersona> findAllByPersonaIdAndDocumentoIdAndLectivoId(BigDecimal personaId, Integer documentoId,
                                                                              Integer lectivoId) {
        return jpaRepository.findAllByPersonaIdAndDocumentoIdAndLectivoId(personaId, documentoId, lectivoId)
                .stream().map(mapper::toDomain).toList();
    }
}
