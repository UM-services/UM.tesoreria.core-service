package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoCoreService;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.CreateReservaVacanteContextUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CreateReservaVacanteContextUseCaseImpl implements CreateReservaVacanteContextUseCase {

    private final MercadoPagoCoreService mercadoPagoCoreService;

    @Override
    public Long create(UUID reservaVacanteId, OffsetDateTime vencimiento, BigDecimal importe) {
        return mercadoPagoCoreService.createContextVacante(reservaVacanteId, vencimiento, importe)
                .getMercadoPagoContextId();
    }
}
