package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraClase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraClaseRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper.ChequeraViewMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraClaseRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraClaseRepositoryAdapter implements ChequeraClaseRepository {
    private final JpaChequeraClaseRepository repository;
    private final ChequeraViewMapper mapper;

    @Override
    public Optional<ChequeraClase> findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoIdAndClaseChequeraIdIn(
            Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId,
            List<Integer> clases) {
        return repository.findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoIdAndClaseChequeraIdIn(
                facultadId, personaId, documentoId, lectivoId, clases).map(mapper::toDomain);
    }

    @Override
    public Optional<ChequeraClase> findTopByFacultadIdAndPersonaIdAndDocumentoIdAndClaseChequeraIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc(
            Integer facultadId, BigDecimal personaId, Integer documentoId, Integer claseChequeraId,
            Integer lectivoId) {
        return repository
                .findTopByFacultadIdAndPersonaIdAndDocumentoIdAndClaseChequeraIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc(
                        facultadId, personaId, documentoId, claseChequeraId, lectivoId)
                .map(mapper::toDomain);
    }
}
