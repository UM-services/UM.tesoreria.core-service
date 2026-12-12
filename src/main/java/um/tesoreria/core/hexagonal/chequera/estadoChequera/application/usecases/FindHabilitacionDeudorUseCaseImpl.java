package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.FindHabilitacionDeudorUseCase;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.application.service.TesoreriaEstadoFacultadService;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class FindHabilitacionDeudorUseCaseImpl implements FindHabilitacionDeudorUseCase {

    private final ChequeraSerieService chequeraSerieService;
    private final CalculateDeudaUseCase calculateDeudaUseCase;
    private final TesoreriaEstadoFacultadService tesoreriaEstadoFacultadService;

    @Override
    public HabilitacionDeudor find(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        ChequeraSerie serie = chequeraSerieService.findByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        BigDecimal deudaActual = deuda(serie);
        return tesoreriaEstadoFacultadService
                .findOptionalByUnique(serie.getFacultadId(), serie.getPersonaId(), serie.getDocumentoId())
                .map(estado -> new HabilitacionDeudor(
                        true,
                        estado.getTesoreriaEstadoId(),
                        deudaActual,
                        estado.getManual() != null && estado.getManual() == 1,
                        estado.getFechaTope() == null ? null : estado.getFechaTope().toLocalDate(),
                        estado.getObservaciones() == null ? "" : estado.getObservaciones()))
                .orElseGet(() -> new HabilitacionDeudor(false, null, deudaActual, false, null, ""));
    }

    private BigDecimal deuda(ChequeraSerie serie) {
        var deuda = calculateDeudaUseCase.calculateDeudaExtended(serie);
        return deuda == null || deuda.getDeuda() == null ? BigDecimal.ZERO : deuda.getDeuda();
    }
}
