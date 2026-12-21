package um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.exception.TipoChequeraSedeException;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.TipoChequeraSedeUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraSedeGateway;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraSedeRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TipoChequeraSedeService implements TipoChequeraSedeUseCase {

    private final TipoChequeraSedeRepository repository;
    private final TipoChequeraSedeGateway gateway;

    @Override
    public List<TipoChequeraSede> findAll() {
        return repository.findAll();
    }

    @Override
    public List<TipoChequeraSede> findAllByGeograficaId(Integer geograficaId, String modulo) {
        if (geograficaId > 0 && !modulo.equals("STesore")) {
            return repository.findAllByGeograficaId(geograficaId);
        }
        return repository.findAll();
    }

    @Override
    public List<TipoChequeraSede> findAllByLectivoIdAndFacultadId(Integer lectivoId, Integer facultadId,
                                                                  Integer geograficaId, String modulo) {
        if (geograficaId > 0 && !modulo.equals("STesore")) {
            return repository.findAllByIds(gateway.findTipoChequeraIdsByLectivoIdAndFacultadIdAndGeograficaId(
                    lectivoId, facultadId, geograficaId));
        }
        return repository.findAllByIds(gateway.findTipoChequeraIdsByLectivoIdAndFacultadId(lectivoId, facultadId));
    }

    @Override
    public List<TipoChequeraSede> findAllByPersonaId(BigDecimal personaId, Integer documentoId, Integer lectivoId,
                                                    Integer facultadId) {
        return repository.findAllByIds(gateway.findTipoChequeraIdsByPersonaIdAndDocumentoIdAndLectivoIdAndFacultadId(
                personaId, documentoId, lectivoId, facultadId));
    }

    @Override
    public List<TipoChequeraSede> findAllByLectivoIdAndGeograficaId(Integer lectivoId, Integer geograficaId) {
        List<Integer> facultadIds = List.of(1, 2, 3, 4, 5, 14, 15);
        List<Integer> lectivoIds = List.of(lectivoId - 1, lectivoId);
        List<Integer> tipoChequeraIds = gateway.findTipoChequeraIdsByGeograficaIdAndFacultadIdInAndLectivoIdIn(
                geograficaId, facultadIds, lectivoIds);
        List<Integer> claseChequeraIds = List.of(2, 5);
        return repository.findAllByTipoChequeraIdInAndClaseChequeraIdIn(tipoChequeraIds, claseChequeraIds);
    }

    @Override
    public TipoChequeraSede findByTipoChequeraId(Integer tipoChequeraId) {
        return repository.findByTipoChequeraId(tipoChequeraId)
                .orElseThrow(() -> new TipoChequeraSedeException(tipoChequeraId));
    }
}
