package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FindChequeraDeReciboUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.SedeAccessUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.ChequeraEnvioFacturacion;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnvioFacturacionGatewayAdapterTest {

    @Mock
    private FindChequeraDeReciboUseCase findChequeraDeReciboUseCase;
    @Mock
    private SedeAccessUseCase sedeAccessUseCase;

    @Test
    void mapeaLaChequeraYDelegaLasValidacionesDeSede() {
        when(findChequeraDeReciboUseCase.findChequeraDeRecibo(12L))
                .thenReturn(Optional.of(new FindChequeraDeReciboUseCase.Chequera(1, 2, 100L)));
        var adapter = new EnvioFacturacionGatewayAdapter(findChequeraDeReciboUseCase, sedeAccessUseCase);

        assertThat(adapter.findChequeraDeRecibo(12L))
                .contains(new ChequeraEnvioFacturacion(1, 2, 100L));
        adapter.validarChequera(5L, 1, 2, 100L);
        adapter.validarAlcanceGlobal(5L);

        verify(sedeAccessUseCase).validarChequera(5L, 1, 2, 100L);
        verify(sedeAccessUseCase).validarAlcanceGlobal(5L);
    }
}
