package um.tesoreria.core.hexagonal.chequera.eliminacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraConPagosException;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.EliminarChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;

@Component
@RequiredArgsConstructor
public class EliminarChequeraUseCaseImpl implements EliminarChequeraUseCase {

    private final ChequeraPagoService chequeraPagoService;
    private final ChequeraFacadeUseCase chequeraService;

    @Override
    @Transactional
    public void eliminar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, String usuarioId) {
        if (chequeraPagoService.tienePagos(facultadId, tipoChequeraId, chequeraSerieId)) {
            throw new ChequeraConPagosException(facultadId, tipoChequeraId, chequeraSerieId);
        }
        chequeraService.deleteByChequera(facultadId, tipoChequeraId, chequeraSerieId, usuarioId);
    }

}
