package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoPreferenceGateway;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoChequeraCuota;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.FindByMercadoPagoContextIdUseCase;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendReservaVacantePreferenceUseCaseImplTest {

    private static final Long CONTEXTO_ID = 77L;

    @Mock private FindByMercadoPagoContextIdUseCase findByMercadoPagoContextIdUseCase;
    @Mock private MercadoPagoPreferenceGateway preferenceGateway;

    @InjectMocks private SendReservaVacantePreferenceUseCaseImpl useCase;

    @Test
    void enviaLaPreferenciaConElContextoPersistidoYLimpiaAsociacionesAnidadas() {
        UUID reservaId = UUID.randomUUID();
        Object payload = new Object();
        var contexto = MercadoPagoContext.builder()
                .mercadoPagoContextId(CONTEXTO_ID)
                .reservaVacanteId(reservaId)
                .importe(new BigDecimal("10000"))
                .activo((byte) 1)
                .chequeraCuota(MercadoPagoChequeraCuota.builder().build())
                .build();
        when(findByMercadoPagoContextIdUseCase.findByMercadoPagoContextId(CONTEXTO_ID)).thenReturn(contexto);

        useCase.send(CONTEXTO_ID, payload);

        ArgumentCaptor<UMPreferenceMPDto> captor = ArgumentCaptor.forClass(UMPreferenceMPDto.class);
        verify(preferenceGateway).createReservaVacantePreference(captor.capture());
        var dto = captor.getValue();
        assertThat(dto.getMercadoPagoContext().getMercadoPagoContextId()).isEqualTo(CONTEXTO_ID);
        assertThat(dto.getMercadoPagoContext().getReservaVacanteId()).isEqualTo(reservaId);
        assertThat(dto.getMercadoPagoContext().getChequeraCuota()).isNull();
        assertThat(dto.getMercadoPagoContext().getReservaVacante()).isNull();
        assertThat(dto.getReservaVacante()).isSameAs(payload);
    }
}
