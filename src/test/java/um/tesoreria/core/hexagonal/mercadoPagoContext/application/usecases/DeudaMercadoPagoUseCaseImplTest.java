package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoCoreService;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoProperties;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DeudaMercadoPagoUseCaseImplTest {

    private final MercadoPagoProperties properties = new MercadoPagoProperties();
    private final MercadoPagoCoreService coreService = mock(MercadoPagoCoreService.class);
    private final DeudaMercadoPagoUseCaseImpl useCase = new DeudaMercadoPagoUseCaseImpl(properties, coreService);

    @Test
    void exponeLaConfiguracionPreferenceOnDeuda() {
        properties.setPreferenceOnDeuda(false);
        assertThat(useCase.isPreferenceOnDeuda()).isFalse();

        properties.setPreferenceOnDeuda(true);
        assertThat(useCase.isPreferenceOnDeuda()).isTrue();
    }

    @Test
    void desenvuelveElContextoDeMakePreferenceYMakeContextCuota() {
        MercadoPagoContext context = MercadoPagoContext.builder()
                .mercadoPagoContextId(9L)
                .importe(new BigDecimal("25.00"))
                .build();
        when(coreService.makePreference(1L)).thenReturn(UMPreferenceMPDto.builder()
                .mercadoPagoContext(context).build());
        when(coreService.makeContextCuota(2L)).thenReturn(UMPreferenceMPDto.builder()
                .mercadoPagoContext(context).build());
        when(coreService.makeContextCuota(3L)).thenReturn(null);

        assertThat(useCase.makePreference(1L)).isSameAs(context);
        assertThat(useCase.makeContextCuota(2L)).isSameAs(context);
        assertThat(useCase.makeContextCuota(3L)).isNull();
    }

}
