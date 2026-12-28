package um.tesoreria.core.hexagonal.chequera.impresion.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.*;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChequeraImpresionCabeceraService {

    private final CreateChequeraImpresionCabeceraUseCase createChequeraImpresionCabeceraUseCase;
    private final GetLastChequeraImpresionCabeceraByUniqueUseCase getLastChequeraImpresionCabeceraByUniqueUseCase;
    private final GetAllChequeraImpresionCabeceraByChequeraUseCase getAllChequeraImpresionCabeceraByChequeraUseCase;
    private final TouchChequeraImpresionCabeceraUseCase touchChequeraImpresionCabeceraUseCase;
    private final DeleteAllChequeraImpresionCabeceraByIdsUseCase deleteAllChequeraImpresionCabeceraByIdsUseCase;

    public ChequeraImpresionCabecera add(ChequeraImpresionCabecera cabecera) {
        return createChequeraImpresionCabeceraUseCase.createChequeraImpresionCabecera(cabecera);
    }

    public Optional<ChequeraImpresionCabecera> findLastByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getLastChequeraImpresionCabeceraByUniqueUseCase
                .getLastChequeraImpresionCabeceraByUnique(facultadId, tipoChequeraId, chequeraSerieId);
    }

    public List<ChequeraImpresionCabecera> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getAllChequeraImpresionCabeceraByChequeraUseCase
                .getAllChequeraImpresionCabeceraByChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

    public ChequeraImpresionCabecera touch(ChequeraImpresionCabecera cabecera, OffsetDateTime fecha) {
        return touchChequeraImpresionCabeceraUseCase.touchChequeraImpresionCabecera(cabecera, fecha);
    }

    public void deleteAllByIds(List<Long> chequeraImpresionCabeceraIds) {
        deleteAllChequeraImpresionCabeceraByIdsUseCase
                .deleteAllChequeraImpresionCabeceraByIds(chequeraImpresionCabeceraIds);
    }
}
