package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.SpoterData;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.SpoterDataRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper.SpoterDataMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaSpoterDataRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaSpoterDataRepositoryAdapter implements SpoterDataRepository {

    private final JpaSpoterDataRepository jpaRepository;
    private final SpoterDataMapper mapper;

    @Override
    public Optional<SpoterData> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndGeograficaIdAndLectivoId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer geograficaId, Integer lectivoId) {
        return jpaRepository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndGeograficaIdAndLectivoId(
                personaId, documentoId, facultadId, geograficaId, lectivoId).map(mapper::toDomain);
    }

    @Override
    public SpoterData save(SpoterData spoterData) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(spoterData)));
    }
}
