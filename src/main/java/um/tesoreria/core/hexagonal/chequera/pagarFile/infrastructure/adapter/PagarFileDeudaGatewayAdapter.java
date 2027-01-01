package um.tesoreria.core.hexagonal.chequera.pagarFile.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.ChequeraCuotaDeudaQueryUseCase;
import um.tesoreria.core.hexagonal.chequera.pagarFile.domain.model.PagarFileDeuda;
import um.tesoreria.core.hexagonal.chequera.pagarFile.domain.ports.out.PagarFileDeudaGateway;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PagarFileDeudaGatewayAdapter implements PagarFileDeudaGateway {

    private final ChequeraCuotaDeudaQueryUseCase queryUseCase;

    @Override
    public int countByRango(OffsetDateTime desde, OffsetDateTime hasta) {
        return queryUseCase.findAllByRango(desde, hasta, false, null, null).size();
    }

    @Override
    public List<PagarFileDeuda> findByRango(OffsetDateTime desde, OffsetDateTime hasta, int page, int size) {
        return queryUseCase.findAllByRango(desde, hasta, true, page, size).stream()
                .map(deuda -> new PagarFileDeuda(deuda.getAlternativaId(), deuda.getProductoId(),
                        deuda.getCuotaId(), deuda.getFacultadId(), deuda.getTipoChequeraId(),
                        deuda.getChequeraSerieId(), deuda.getVencimiento1(), deuda.getImporte1(),
                        deuda.getVencimiento2(), deuda.getImporte2(), deuda.getVencimiento3(),
                        deuda.getImporte3()))
                .toList();
    }

}
