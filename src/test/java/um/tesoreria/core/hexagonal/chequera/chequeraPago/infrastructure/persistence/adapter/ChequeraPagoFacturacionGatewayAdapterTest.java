package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FacturacionElectronicaPublicUseCase;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ChequeraPagoFacturacionGatewayAdapterTest {

    private final FacturacionElectronicaPublicUseCase publicUseCase = mock(FacturacionElectronicaPublicUseCase.class);
    private final ChequeraPagoFacturacionGatewayAdapter adapter =
            new ChequeraPagoFacturacionGatewayAdapter(publicUseCase);

    @Test
    void devuelveVacioSinIds() {
        assertThat(adapter.findChequeraPagoIdsFacturados(List.of())).isEmpty();
        assertThat(adapter.findChequeraPagoIdsFacturados(null)).isEmpty();
        verifyNoInteractions(publicUseCase);
    }

    @Test
    void delegaEnElPuertoPublicoDeFacturacionElectronica() {
        when(publicUseCase.findChequeraPagoIdsFacturados(List.of(1L, 2L))).thenReturn(List.of(1L));

        assertThat(adapter.findChequeraPagoIdsFacturados(List.of(1L, 2L))).isEqualTo(Set.of(1L));
    }
}
