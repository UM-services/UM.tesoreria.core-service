package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieClave;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieClavesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieClavesUseCaseImpl implements GetChequeraSerieClavesUseCase {

    private final ChequeraSerieRepository repository;

    @Override
    public List<ChequeraSerieClave> findByLectivo(Integer lectivoId) {
        return lectivoId == null ? List.of() : repository.findClavesByLectivoId(lectivoId);
    }

    @Override
    public List<ChequeraSerieClave> findByGeografica(Integer geograficaId) {
        return geograficaId == null ? List.of() : repository.findClavesByGeograficaId(geograficaId);
    }

    @Override
    public List<ChequeraSerieClave> findByFacultadAndLectivo(Integer facultadId, Integer lectivoId) {
        return facultadId == null || lectivoId == null ? List.of()
                : repository.findClavesByFacultadIdAndLectivoId(facultadId, lectivoId);
    }

    @Override
    public List<ChequeraSerieClave> findByFacultadAndLectivoAndGeografica(Integer facultadId, Integer lectivoId,
                                                                         Integer geograficaId) {
        return facultadId == null || lectivoId == null || geograficaId == null ? List.of()
                : repository.findClavesByFacultadIdAndLectivoIdAndGeograficaId(facultadId, lectivoId, geograficaId);
    }

    @Override
    public List<ChequeraSerieClave> findByFacultadAndTipoAndLectivoAndGeografica(Integer facultadId,
                                                                                Integer tipoChequeraId,
                                                                                Integer lectivoId,
                                                                                Integer geograficaId) {
        return facultadId == null || tipoChequeraId == null || lectivoId == null || geograficaId == null ? List.of()
                : repository.findClavesByFacultadIdAndTipoChequeraIdAndLectivoIdAndGeograficaId(
                facultadId, tipoChequeraId, lectivoId, geograficaId);
    }

    @Override
    public boolean tienePersonaYDocumento(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return facultadId != null && tipoChequeraId != null && chequeraSerieId != null
                && repository.existsByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndPersonaIdIsNotNullAndDocumentoIdIsNotNull(
                facultadId, tipoChequeraId, chequeraSerieId);
    }
}
