package um.tesoreria.core.hexagonal.chequera.eliminacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.DesasignarChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.out.ChequeraEliminacionGateway;

@Component
@RequiredArgsConstructor
public class DesasignarChequeraUseCaseImpl implements DesasignarChequeraUseCase {

    private final ChequeraEliminacionGateway gateway;

    @Override
    @Transactional
    public void desasignar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        gateway.desasignar(facultadId, tipoChequeraId, chequeraSerieId);
    }
}
