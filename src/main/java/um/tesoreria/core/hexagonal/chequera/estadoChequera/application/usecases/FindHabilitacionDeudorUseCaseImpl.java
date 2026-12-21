package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.ChequeraSerieEstadoException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ChequeraSerieEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.FindHabilitacionDeudorUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.EstadoChequeraGateway;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class FindHabilitacionDeudorUseCaseImpl implements FindHabilitacionDeudorUseCase {

    private final EstadoChequeraGateway gateway;

    @Override
    public HabilitacionDeudor find(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        ChequeraSerieEstado serie = gateway.findSerie(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new ChequeraSerieEstadoException(facultadId, tipoChequeraId, chequeraSerieId));
        BigDecimal deudaActual = gateway.calcularDeuda(serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId());
        return gateway.findHabilitacion(serie.getFacultadId(), serie.getPersonaId(), serie.getDocumentoId())
                .map(estado -> new HabilitacionDeudor(
                        true,
                        estado.getTesoreriaEstadoId(),
                        deudaActual,
                        estado.getManual() != null && estado.getManual() == 1,
                        estado.getFechaTope() == null ? null : estado.getFechaTope().toLocalDate(),
                        estado.getObservaciones() == null ? "" : estado.getObservaciones()))
                .orElseGet(() -> new HabilitacionDeudor(false, null, deudaActual, false, null, ""));
    }
}
