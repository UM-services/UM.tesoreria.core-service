package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.ChequeraSerieEstadoException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.HabilitacionDeudorException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ChequeraSerieEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudorSolicitud;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaSolicitud;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.SaveHabilitacionDeudorUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.EstadoChequeraGateway;

import java.math.BigDecimal;
import java.time.ZoneOffset;

@Component
@RequiredArgsConstructor
public class SaveHabilitacionDeudorUseCaseImpl implements SaveHabilitacionDeudorUseCase {

    private final EstadoChequeraGateway gateway;

    @Override
    public HabilitacionDeudor save(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                    HabilitacionDeudorSolicitud solicitud) {
        ChequeraSerieEstado serie = gateway.findSerie(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new ChequeraSerieEstadoException(facultadId, tipoChequeraId, chequeraSerieId));
        validar(solicitud);
        BigDecimal deudaActual = gateway.calcularDeuda(serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId());

        HabilitacionTesoreriaSolicitud request = HabilitacionTesoreriaSolicitud.builder()
                .facultadId(serie.getFacultadId())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .deuda(deudaActual)
                .manual(solicitud.manual() ? (byte) 1 : (byte) 0)
                .observaciones(solicitud.observaciones().trim())
                .fechaTope(solicitud.fechaTope().atStartOfDay().atOffset(ZoneOffset.UTC))
                .build();

        HabilitacionTesoreriaEstado guardado = gateway.saveHabilitacion(request);
        return new HabilitacionDeudor(
                true,
                guardado.getTesoreriaEstadoId(),
                deudaActual,
                guardado.getManual() != null && guardado.getManual() == 1,
                guardado.getFechaTope() == null ? solicitud.fechaTope() : guardado.getFechaTope().toLocalDate(),
                guardado.getObservaciones() == null ? solicitud.observaciones().trim() : guardado.getObservaciones());
    }

    private void validar(HabilitacionDeudorSolicitud solicitud) {
        if (solicitud == null) {
            throw new HabilitacionDeudorException("Faltan los datos de la habilitación");
        }
        if (solicitud.observaciones() == null || solicitud.observaciones().trim().isEmpty()) {
            throw new HabilitacionDeudorException("Faltan OBSERVACIONES");
        }
        if (solicitud.fechaTope() == null) {
            throw new HabilitacionDeudorException("Fecha NO Válida");
        }
    }
}
