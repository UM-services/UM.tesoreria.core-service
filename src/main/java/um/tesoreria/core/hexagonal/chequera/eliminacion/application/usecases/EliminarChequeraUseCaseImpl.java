package um.tesoreria.core.hexagonal.chequera.eliminacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraConPagosException;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.EliminarChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.out.ChequeraEliminacionGateway;

@Component
@RequiredArgsConstructor
public class EliminarChequeraUseCaseImpl implements EliminarChequeraUseCase {

    private final ChequeraEliminacionGateway gateway;

    @Override
    @Transactional
    public void eliminar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, String usuarioId) {
        if (gateway.tienePagos(facultadId, tipoChequeraId, chequeraSerieId)) {
            throw new ChequeraConPagosException(facultadId, tipoChequeraId, chequeraSerieId);
        }
        gateway.eliminar(facultadId, tipoChequeraId, chequeraSerieId, usuarioId);
    }
}
