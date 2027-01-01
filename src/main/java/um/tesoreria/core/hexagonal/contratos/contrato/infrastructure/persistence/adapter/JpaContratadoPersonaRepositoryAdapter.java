package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratadoPersonaRepository;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper.ContratadoPersonaMapper;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository.JpaContratadoPersonaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaContratadoPersonaRepositoryAdapter implements ContratadoPersonaRepository {

    private final JpaContratadoPersonaRepository jpaRepository;
    private final ContratadoPersonaMapper mapper;

    @Override
    public List<ContratadoPersona> findAll() {
        return jpaRepository.findAll(Sort.by("apellido").ascending().and(Sort.by("nombre").ascending()))
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<ContratadoPersona> findByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId) {
        return jpaRepository.findFirstByPersonaIdAndDocumentoId(personaId, documentoId)
                .map(mapper::toDomain);
    }

}
