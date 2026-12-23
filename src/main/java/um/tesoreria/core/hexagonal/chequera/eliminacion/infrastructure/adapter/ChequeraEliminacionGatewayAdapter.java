package um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.ExistsPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.UpdateChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraSerieEliminacionException;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.out.ChequeraEliminacionGateway;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class ChequeraEliminacionGatewayAdapter implements ChequeraEliminacionGateway {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final UpdateChequeraSerieUseCase updateChequeraSerieUseCase;
    private final ExistsPagosByChequeraUseCase existsPagosByChequeraUseCase;
    private final ChequeraFacadeUseCase chequeraFacadeUseCase;

    @Override
    public void desasignar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        var serie = getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new ChequeraSerieEliminacionException(facultadId, tipoChequeraId, chequeraSerieId));
        serie.setPersonaId(BigDecimal.ZERO);
        serie.setDocumentoId(0);
        updateChequeraSerieUseCase.update(serie, serie.getChequeraId());
    }

    @Override
    public boolean tienePagos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return existsPagosByChequeraUseCase.existsByChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public void eliminar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, String usuarioId) {
        chequeraFacadeUseCase.deleteByChequera(facultadId, tipoChequeraId, chequeraSerieId, usuarioId);
    }
}
