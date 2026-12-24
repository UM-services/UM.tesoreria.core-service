package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.client.tesoreria.mercadopago.PreferenceClient;
import um.tesoreria.core.client.tesoreria.mercadopago.PreferenceVacanteClient;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.PreferenciaMercadoPago;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto.MercadoPagoContextDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MercadoPagoPreferenceGatewayAdapterTest {

    @Mock
    private PreferenceClient preferenceClient;
    @Mock
    private PreferenceVacanteClient preferenceVacanteClient;

    @InjectMocks
    private MercadoPagoPreferenceGatewayAdapter adapter;

    @Test
    void creaPreferenciaYDevuelveResultadoLocal() {
        UMPreferenceMPDto request = UMPreferenceMPDto.builder().build();
        when(preferenceClient.createPreference(request)).thenReturn(MercadoPagoContextDto.builder()
                .preferenceId("pref-1").initPoint("http://init/1").preference("raw").build());

        PreferenciaMercadoPago result = adapter.createPreference(request);

        assertThat(result.preferenceId()).isEqualTo("pref-1");
        assertThat(result.initPoint()).isEqualTo("http://init/1");
        assertThat(result.preference()).isEqualTo("raw");
    }

    @Test
    void respuestaNulaSeConservaNulaYVacanteDelegaElMismoDto() {
        UMPreferenceMPDto request = UMPreferenceMPDto.builder().build();
        when(preferenceClient.createPreference(request)).thenReturn(null);

        assertThat(adapter.createPreference(request)).isNull();

        adapter.createReservaVacantePreference(request);
        ArgumentCaptor<UMPreferenceMPDto> captor = ArgumentCaptor.forClass(UMPreferenceMPDto.class);
        verify(preferenceVacanteClient).createPreference(captor.capture());
        assertThat(captor.getValue()).isSameAs(request);
    }
}
