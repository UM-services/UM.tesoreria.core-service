package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraSerieReemplazoNoEncontradaException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraYaReemplazadaException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ReemplazoInvalidoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ControlReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ReemplazoChequeraSolicitud;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoGateway;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ChequeraReemplazoService {

    private final ChequeraReemplazoStore store;
    private final ChequeraReemplazoGateway gateway;

    @Transactional
    public void reemplazar(ReemplazoChequeraSolicitud request) {
        ChequeraSerieReemplazo origen = gateway.findSerie(request.facultadId(), request.tipoChequeraId(),
                        request.chequeraSerieId())
                .orElseThrow(() -> new ChequeraSerieReemplazoNoEncontradaException(request.facultadId(),
                        request.tipoChequeraId(), request.chequeraSerieId()));
        ChequeraSerieReemplazo destino = gateway.findSerie(request.facultadIdNueva(),
                        request.tipoChequeraIdNueva(), request.chequeraSerieIdNueva())
                .orElseThrow(() -> new ChequeraSerieReemplazoNoEncontradaException(request.facultadIdNueva(),
                        request.tipoChequeraIdNueva(), request.chequeraSerieIdNueva()));
        validar(origen, destino);

        if (store.findSerieReemplazo(origen.getFacultadId(), origen.getTipoChequeraId(),
                origen.getChequeraSerieId()).isPresent()) {
            throw new ChequeraYaReemplazadaException(origen.getFacultadId(), origen.getTipoChequeraId(),
                    origen.getChequeraSerieId());
        }

        store.copiar(origen);

        ControlReemplazo control = gateway.findOrCreateControl(origen.getFacultadId(), origen.getTipoChequeraId(),
                origen.getChequeraSerieId());
        control.setReemplazada((byte) 1);
        control.setFacultadIdNueva(destino.getFacultadId());
        control.setTipoChequeraIdNueva(destino.getTipoChequeraId());
        control.setChequeraSerieIdNueva(destino.getChequeraSerieId());
        control.setEliminada((byte) 0);
        gateway.updateControl(control);

        // Borra las filas reales sin marcarla como eliminada: el reemplazo es reversible.
        gateway.deleteRowsByChequera(origen.getFacultadId(), origen.getTipoChequeraId(),
                origen.getChequeraSerieId());
    }

    @Transactional
    public void deshacer(Long chequeraReemplazoId) {
        ChequeraSerieReemplazo reemplazo = store.findSerieReemplazoById(chequeraReemplazoId);
        store.restaurar(reemplazo);

        ControlReemplazo control = gateway.findOrCreateControl(reemplazo.getFacultadId(),
                reemplazo.getTipoChequeraId(), reemplazo.getChequeraSerieId());
        control.setReemplazada((byte) 0);
        control.setFacultadIdNueva(null);
        control.setTipoChequeraIdNueva(null);
        control.setChequeraSerieIdNueva(null);
        control.setEliminada((byte) 0);
        gateway.updateControl(control);
    }

    public List<ChequeraSerieReemplazo> reemplazadas(BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        return store.findReemplazadas(personaId, documentoId, lectivoId);
    }

    public ChequeraSerieReemplazo findReemplazo(Long chequeraReemplazoId) {
        return store.findSerieReemplazoById(chequeraReemplazoId);
    }

    private void validar(ChequeraSerieReemplazo origen, ChequeraSerieReemplazo destino) {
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
}
