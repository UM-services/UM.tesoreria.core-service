package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.EstadoChequera;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.GetEstadoChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.RecalcularPagadoUseCase;

@Service
@RequiredArgsConstructor
public class EstadoChequeraService {

    private final GetEstadoChequeraUseCase getEstadoChequeraUseCase;
    private final RecalcularPagadoUseCase recalcularPagadoUseCase;

    public EstadoChequera getEstadoChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                            Integer alternativaId) {
        return getEstadoChequeraUseCase.getEstadoChequera(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId);
    }

    public int recalcularPagado(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return recalcularPagadoUseCase.recalcular(facultadId, tipoChequeraId, chequeraSerieId);
    }
}