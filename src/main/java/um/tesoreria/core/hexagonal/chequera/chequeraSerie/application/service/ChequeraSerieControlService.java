package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieControlException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieControl;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraSerieControlUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieControlRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChequeraSerieControlService implements ChequeraSerieControlUseCase {

    private final ChequeraSerieControlRepository repository;

    @Override
    public ChequeraSerieControl findLastByTipoChequera(Integer facultadId, Integer tipoChequeraId) {
        return repository.findTopByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(facultadId, tipoChequeraId)
                .orElseThrow(() -> new ChequeraSerieControlException(facultadId, tipoChequeraId));
    }

    @Override
    public ChequeraSerieControl findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                        chequeraSerieId)
                .orElseThrow(() -> new ChequeraSerieControlException(facultadId, tipoChequeraId, chequeraSerieId));
    }

    @Override
    public Optional<ChequeraSerieControl> findOptionalByUnique(Integer facultadId, Integer tipoChequeraId,
                                                              Long chequeraSerieId) {
        return repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public ChequeraSerieControl update(ChequeraSerieControl newChequeraSerieControl, Long chequeraSerieControlId) {
        return repository.findByChequeraSerieControlId(chequeraSerieControlId).map(chequeraSerieControl -> {
            chequeraSerieControl.setFacultadId(newChequeraSerieControl.getFacultadId());
            chequeraSerieControl.setTipoChequeraId(newChequeraSerieControl.getTipoChequeraId());
            chequeraSerieControl.setChequeraSerieId(newChequeraSerieControl.getChequeraSerieId());
            chequeraSerieControl.setReemplazada(newChequeraSerieControl.getReemplazada());
            chequeraSerieControl.setFacultadIdNueva(newChequeraSerieControl.getFacultadIdNueva());
            chequeraSerieControl.setTipoChequeraIdNueva(newChequeraSerieControl.getTipoChequeraIdNueva());
            chequeraSerieControl.setChequeraSerieIdNueva(newChequeraSerieControl.getChequeraSerieIdNueva());
            chequeraSerieControl.setEliminada(newChequeraSerieControl.getEliminada());
            return repository.save(chequeraSerieControl);
        }).orElseThrow(() -> new ChequeraSerieControlException(chequeraSerieControlId));
    }

    @Override
    public ChequeraSerieControl add(ChequeraSerieControl chequeraSerieControl) {
        return repository.save(chequeraSerieControl);
    }

    @Override
    public ChequeraSerieControl addControl(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.save(ChequeraSerieControl.builder()
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .reemplazada((byte) 0)
                .eliminada((byte) 0)
                .build());
    }

    @Override
    public ChequeraSerieControl updateControl(Long chequeraSerieControlId, Byte reemplazada,
                                              Integer facultadIdNueva, Integer tipoChequeraIdNueva,
                                              Long chequeraSerieIdNueva, Byte eliminada) {
        return repository.findByChequeraSerieControlId(chequeraSerieControlId).map(control -> {
            control.setReemplazada(reemplazada);
            control.setFacultadIdNueva(facultadIdNueva);
            control.setTipoChequeraIdNueva(tipoChequeraIdNueva);
            control.setChequeraSerieIdNueva(chequeraSerieIdNueva);
            control.setEliminada(eliminada);
            return repository.save(control);
        }).orElseThrow(() -> new ChequeraSerieControlException(chequeraSerieControlId));
    }

    @Override
    public Optional<Long> findLastChequeraSerieIdForUpdate(Integer facultadId, Integer tipoChequeraId) {
        return repository.findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDescForUpdate(facultadId,
                tipoChequeraId).map(ChequeraSerieControl::getChequeraSerieId);
    }

    @Override
    public boolean existsByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.existsByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public ChequeraSerieControl createReservation(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.saveAndFlush(ChequeraSerieControl.builder()
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .reemplazada((byte) 0)
                .facultadIdNueva(0)
                .tipoChequeraIdNueva(0)
                .chequeraSerieIdNueva(0L)
                .eliminada((byte) 0)
                .build());
    }

    @Override
    public ChequeraSerieControl markEliminada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        var control = repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId).orElseGet(() -> ChequeraSerieControl.builder()
                        .facultadId(facultadId)
                        .tipoChequeraId(tipoChequeraId)
                        .chequeraSerieId(chequeraSerieId)
                        .reemplazada((byte) 0)
                        .facultadIdNueva(0)
                        .tipoChequeraIdNueva(0)
                        .chequeraSerieIdNueva(0L)
                        .build());
        control.setEliminada((byte) 1);
        return repository.save(control);
    }

}
