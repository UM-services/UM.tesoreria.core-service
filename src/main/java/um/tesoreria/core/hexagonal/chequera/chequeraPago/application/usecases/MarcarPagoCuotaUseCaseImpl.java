package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.MarcarPagoCuotaUseCase;

@Component
@RequiredArgsConstructor
public class MarcarPagoCuotaUseCaseImpl implements MarcarPagoCuotaUseCase {

    private final ChequeraPagoService chequeraPagoService;

    @Override
    public void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                           Integer productoId, Integer alternativaId, Integer cuotaId) {
        chequeraPagoService.marcarPago(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId);
    }
}
