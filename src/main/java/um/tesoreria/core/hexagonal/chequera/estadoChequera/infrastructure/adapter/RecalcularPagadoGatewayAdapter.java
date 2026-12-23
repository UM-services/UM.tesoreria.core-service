package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.MarcarPagoCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.RecalcularPagoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.RecalcularPagadoGateway;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RecalcularPagadoGatewayAdapter implements RecalcularPagadoGateway {

    private final FindPagosByChequeraUseCase findPagosByChequeraUseCase;
    private final MarcarPagoCuotaUseCase marcarPagoCuotaUseCase;

    @Override
    public List<RecalcularPagoEstado> findPagos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return findPagosByChequeraUseCase.findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(pago -> RecalcularPagoEstado.builder()
                        .productoId(pago.getProductoId())
                        .alternativaId(pago.getAlternativaId())
                        .cuotaId(pago.getCuotaId())
                        .build())
                .toList();
    }

    @Override
    public void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                           Integer productoId, Integer alternativaId, Integer cuotaId) {
        marcarPagoCuotaUseCase.marcarPago(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                cuotaId);
    }
}
