package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.exception.LectivoAlternativaException;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LectivoAlternativaService {

    private final GetLectivoAlternativaByTipoUseCase getLectivoAlternativaByTipoUseCase;
    private final GetLectivoAlternativaByFacultadLectivoTipoUseCase getLectivoAlternativaByFacultadLectivoTipoUseCase;
    private final GetLectivoAlternativaByUniqueUseCase getLectivoAlternativaByUniqueUseCase;

    public List<LectivoAlternativa> findAllByTipo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
            Integer alternativaId) {
        return getLectivoAlternativaByTipoUseCase.getLectivoAlternativaByTipo(
                facultadId, lectivoId, tipoChequeraId, alternativaId);
    }

    public List<LectivoAlternativa> findAllByFacultadLectivoTipo(Integer facultadId, Integer lectivoId,
            Integer tipoChequeraId) {
        return getLectivoAlternativaByFacultadLectivoTipoUseCase
                .getLectivoAlternativaByFacultadLectivoTipo(facultadId, lectivoId, tipoChequeraId);
    }

    public LectivoAlternativa findByFacultadIdAndLectivoIdAndTipochequeraIdAndProductoIdAndAlternativaId(
            Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId, Integer alternativaId) {
        return getLectivoAlternativaByUniqueUseCase.getLectivoAlternativaByUnique(
                        facultadId, lectivoId, tipoChequeraId, productoId, alternativaId)
                .orElseThrow(() -> new LectivoAlternativaException(facultadId, lectivoId, tipoChequeraId,
                        productoId, alternativaId));
    }
}
