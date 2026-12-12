package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.HabilitacionDeudorException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudorSolicitud;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.SaveHabilitacionDeudorUseCase;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.application.service.TesoreriaEstadoFacultadService;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.model.TesoreriaEstadoFacultad;

import java.math.BigDecimal;
import java.time.ZoneOffset;

@Component
@RequiredArgsConstructor
public class SaveHabilitacionDeudorUseCaseImpl implements SaveHabilitacionDeudorUseCase {

    private final ChequeraSerieService chequeraSerieService;
    private final CalculateDeudaUseCase calculateDeudaUseCase;
    private final TesoreriaEstadoFacultadService tesoreriaEstadoFacultadService;

    @Override
    public HabilitacionDeudor save(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                    HabilitacionDeudorSolicitud solicitud) {
        ChequeraSerie serie = chequeraSerieService.findByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        validar(solicitud);
        BigDecimal deudaActual = deuda(serie);

        TesoreriaEstadoFacultad estado = TesoreriaEstadoFacultad.builder()
                .facultadId(serie.getFacultadId())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .deuda(deudaActual)
                .manual(solicitud.manual() ? (byte) 1 : (byte) 0)
                .observaciones(solicitud.observaciones().trim())
                .fechaTope(solicitud.fechaTope().atStartOfDay().atOffset(ZoneOffset.UTC))
                .build();

        TesoreriaEstadoFacultad guardado = tesoreriaEstadoFacultadService.save(estado);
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

    private BigDecimal deuda(ChequeraSerie serie) {
        var deuda = calculateDeudaUseCase.calculateDeudaExtended(serie);
        return deuda == null || deuda.getDeuda() == null ? BigDecimal.ZERO : deuda.getDeuda();
    }
}
