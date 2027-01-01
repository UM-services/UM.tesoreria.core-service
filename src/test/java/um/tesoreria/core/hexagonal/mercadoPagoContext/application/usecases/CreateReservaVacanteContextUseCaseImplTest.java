package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoCoreService;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateReservaVacanteContextUseCaseImplTest {

    @Mock private MercadoPagoCoreService mercadoPagoCoreService;

    @InjectMocks private CreateReservaVacanteContextUseCaseImpl useCase;

    @Test
    void devuelveElIdDelContextoRecienCreado() {
        UUID reservaId = UUID.randomUUID();
        OffsetDateTime vencimiento = OffsetDateTime.parse("2027-02-20T02:59:59Z");
        when(mercadoPagoCoreService.createContextVacante(reservaId, vencimiento, new BigDecimal("10000")))
                .thenReturn(MercadoPagoContext.builder()
                        .mercadoPagoContextId(77L)
                        .reservaVacanteId(reservaId)
                        .build());

        var contextId = useCase.create(reservaId, vencimiento, new BigDecimal("10000"));

        assertThat(contextId).isEqualTo(77L);
    }
}
