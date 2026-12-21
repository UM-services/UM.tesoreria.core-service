package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraClaseException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraClase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraClaseUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraClaseRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ChequeraClaseUseCaseImpl implements ChequeraClaseUseCase {
    private final ChequeraClaseRepository repository;

    @Override
    public ChequeraClase findChequeraGradoUnica(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                                 Integer lectivoId) {
        return repository
                .findTopByFacultadIdAndPersonaIdAndDocumentoIdAndClaseChequeraIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc(
                        facultadId, personaId, documentoId, 2, lectivoId)
                .orElseThrow(() -> new ChequeraClaseException(facultadId, personaId, documentoId, 2,
                        lectivoId));
    }

    @Override
    public ChequeraClase findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoIdAndClaseChequeraIdIn(
            Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId,
            List<Integer> clases) {
        return repository.findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoIdAndClaseChequeraIdIn(
                        facultadId, personaId, documentoId, lectivoId, clases)
                .orElseThrow(ChequeraClaseException::new);
    }
}
