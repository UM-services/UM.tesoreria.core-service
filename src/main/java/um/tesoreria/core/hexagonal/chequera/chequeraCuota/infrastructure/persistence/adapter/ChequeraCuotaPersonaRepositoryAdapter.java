package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaPersonaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.mapper.ChequeraCuotaPersonaMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository.JpaChequeraCuotaPersonaRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraCuotaPersonaRepositoryAdapter implements ChequeraCuotaPersonaRepository {
    private final JpaChequeraCuotaPersonaRepository repository;
    private final ChequeraCuotaPersonaMapper mapper;

    @Override
    public Optional<ChequeraCuotaPersona> findTopByPersonaIdAndDocumentoIdAndFacultadIdAndAnhoAndMes(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer anho, Integer mes) {
        return repository.findTopByPersonaIdAndDocumentoIdAndFacultadIdAndAnhoAndMes(personaId,
                documentoId, facultadId, anho, mes).map(mapper::toDomain);
    }
}
