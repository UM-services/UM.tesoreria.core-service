package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.EstadoChequera;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudorSolicitud;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.FindHabilitacionDeudorUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.GetEstadoChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.RecalcularPagadoUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.SaveHabilitacionDeudorUseCase;

@Service
@RequiredArgsConstructor
public class EstadoChequeraService {

    private final GetEstadoChequeraUseCase getEstadoChequeraUseCase;
    private final RecalcularPagadoUseCase recalcularPagadoUseCase;
    private final FindHabilitacionDeudorUseCase findHabilitacionDeudorUseCase;
    private final SaveHabilitacionDeudorUseCase saveHabilitacionDeudorUseCase;

    public EstadoChequera getEstadoChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                            Integer alternativaId) {
        return getEstadoChequeraUseCase.getEstadoChequera(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId);
    }

    public int recalcularPagado(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return recalcularPagadoUseCase.recalcular(facultadId, tipoChequeraId, chequeraSerieId);
    }

    public HabilitacionDeudor findHabilitacionDeudor(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId) {
        return findHabilitacionDeudorUseCase.find(facultadId, tipoChequeraId, chequeraSerieId);
    }

    public HabilitacionDeudor saveHabilitacionDeudor(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId,
                                                     HabilitacionDeudorSolicitud solicitud) {
        return saveHabilitacionDeudorUseCase.save(facultadId, tipoChequeraId, chequeraSerieId, solicitud);
    }
}