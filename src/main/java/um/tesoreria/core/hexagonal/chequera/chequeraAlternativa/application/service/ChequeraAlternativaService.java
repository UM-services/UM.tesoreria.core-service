package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.exception.ChequeraAlternativaException;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChequeraAlternativaService {

    private final GetChequeraAlternativaByChequeraUseCase getChequeraAlternativaByChequeraUseCase;
    private final GetChequeraAlternativaByChequeraWithoutAlternativaUseCase getChequeraAlternativaByChequeraWithoutAlternativaUseCase;
    private final GetChequeraAlternativaByUniqueUseCase getChequeraAlternativaByUniqueUseCase;
    private final SaveAllChequeraAlternativaUseCase saveAllChequeraAlternativaUseCase;
    private final DeleteAllChequeraAlternativaUseCase deleteAllChequeraAlternativaUseCase;

    public List<ChequeraAlternativa> findAllByChequera(Integer facultadId, Integer tipochequeraId, Long chequeraserieId,
            Integer alternativaId) {
        return getChequeraAlternativaByChequeraUseCase.getChequeraAlternativaByChequera(
                facultadId, tipochequeraId, chequeraserieId, alternativaId);
    }

    public List<ChequeraAlternativa> findAllByChequera(Integer facultadId, Integer tipochequeraId, Long chequeraserieId) {
        return getChequeraAlternativaByChequeraWithoutAlternativaUseCase
                .getChequeraAlternativaByChequeraWithoutAlternativa(facultadId, tipochequeraId, chequeraserieId);
    }

    public ChequeraAlternativa findByUnique(Integer facultadId, Integer tipochequeraId, Long chequeraserieId,
            Integer productoId, Integer alternativaId) {
        return getChequeraAlternativaByUniqueUseCase.getChequeraAlternativaByUnique(
                        facultadId, tipochequeraId, chequeraserieId, productoId, alternativaId)
                .orElseThrow(() -> new ChequeraAlternativaException(facultadId, tipochequeraId, chequeraserieId,
                        productoId, alternativaId));
    }

    @Transactional
    public List<ChequeraAlternativa> saveAll(List<ChequeraAlternativa> chequeraAlternativas) {
        return saveAllChequeraAlternativaUseCase.saveAllChequeraAlternativa(chequeraAlternativas);
    }

    @Transactional
    public void deleteAllByFacultadIdAndTipochequeraIdAndChequeraserieId(Integer facultadId, Integer tipochequeraId,
            Long chequeraserieId) {
        deleteAllChequeraAlternativaUseCase.deleteAllChequeraAlternativa(facultadId, tipochequeraId, chequeraserieId);
    }
}
