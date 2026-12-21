package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieControlException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieControl;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraSerieControlUseCase;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraYaReemplazadaException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ReemplazoInvalidoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.dto.ReemplazoChequeraRequest;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ChequeraReemplazoService {

    private final ChequeraReemplazoStore store;
    private final ChequeraSerieService chequeraSerieService;
    private final ChequeraSerieControlUseCase chequeraSerieControlUseCase;
    private final ChequeraFacadeUseCase chequeraService;

    @Transactional
    public void reemplazar(ReemplazoChequeraRequest request) {
        ChequeraSerie origen = chequeraSerieService.findByUnique(request.getFacultadId(),
                request.getTipoChequeraId(), request.getChequeraSerieId());
        ChequeraSerie destino = chequeraSerieService.findByUnique(request.getFacultadIdNueva(),
                request.getTipoChequeraIdNueva(), request.getChequeraSerieIdNueva());
        validar(origen, destino);

        if (store.findSerieReemplazo(origen.getFacultadId(), origen.getTipoChequeraId(),
                origen.getChequeraSerieId()).isPresent()) {
            throw new ChequeraYaReemplazadaException(origen.getFacultadId(), origen.getTipoChequeraId(),
                    origen.getChequeraSerieId());
        }

        store.copiar(origen);

        ChequeraSerieControl control = findOrCreateControl(origen);
        control.setReemplazada((byte) 1);
        control.setFacultadIdNueva(destino.getFacultadId());
        control.setTipoChequeraIdNueva(destino.getTipoChequeraId());
        control.setChequeraSerieIdNueva(destino.getChequeraSerieId());
        control.setEliminada((byte) 0);
        chequeraSerieControlUseCase.update(control, control.getChequeraSerieControlId());

        // Borra las filas reales sin marcarla como eliminada: el reemplazo es reversible.
        chequeraService.deleteRowsByChequera(origen.getFacultadId(), origen.getTipoChequeraId(),
                origen.getChequeraSerieId());
    }

    @Transactional
    public void deshacer(Long chequeraReemplazoId) {
        ChequeraSerieReemplazo reemplazo = store.findSerieReemplazoById(chequeraReemplazoId);
        store.restaurar(reemplazo);

        ChequeraSerieControl control = findOrCreateControl(reemplazo.getFacultadId(),
                reemplazo.getTipoChequeraId(), reemplazo.getChequeraSerieId());
        control.setReemplazada((byte) 0);
        control.setFacultadIdNueva(null);
        control.setTipoChequeraIdNueva(null);
        control.setChequeraSerieIdNueva(null);
        control.setEliminada((byte) 0);
        chequeraSerieControlUseCase.update(control, control.getChequeraSerieControlId());
    }

    public List<ChequeraSerieReemplazo> reemplazadas(BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        return store.findReemplazadas(personaId, documentoId, lectivoId);
    }

    public ChequeraSerieReemplazo findReemplazo(Long chequeraReemplazoId) {
        return store.findSerieReemplazoById(chequeraReemplazoId);
    }

    private void validar(ChequeraSerie origen, ChequeraSerie destino) {
        if (Objects.equals(origen.getFacultadId(), destino.getFacultadId())
                && Objects.equals(origen.getTipoChequeraId(), destino.getTipoChequeraId())
                && Objects.equals(origen.getChequeraSerieId(), destino.getChequeraSerieId())) {
            throw new ReemplazoInvalidoException("La chequera de origen y la de destino no pueden ser la misma");
        }
        if (!Objects.equals(origen.getPersonaId(), destino.getPersonaId())
                || !Objects.equals(origen.getDocumentoId(), destino.getDocumentoId())) {
            throw new ReemplazoInvalidoException("Las chequeras deben pertenecer a la misma persona");
        }
        if (!Objects.equals(origen.getLectivoId(), destino.getLectivoId())) {
            throw new ReemplazoInvalidoException("Las chequeras deben pertenecer al mismo lectivo");
        }
    }

    private ChequeraSerieControl findOrCreateControl(ChequeraSerie serie) {
        return findOrCreateControl(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId());
    }

    private ChequeraSerieControl findOrCreateControl(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId) {
        try {
            return chequeraSerieControlUseCase.findByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        } catch (ChequeraSerieControlException e) {
            return chequeraSerieControlUseCase.add(new ChequeraSerieControl(null, facultadId, tipoChequeraId,
                    chequeraSerieId, (byte) 0, null, null, null, (byte) 0));
        }
    }

}
