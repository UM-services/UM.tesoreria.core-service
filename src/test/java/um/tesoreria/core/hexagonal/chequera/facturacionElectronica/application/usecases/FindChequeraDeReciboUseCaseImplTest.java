package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FindChequeraDeReciboUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindChequeraDeReciboUseCaseImplTest {

    @Mock
    private FacturacionElectronicaDataPort dataPort;

    @Test
    void mapeaLaChequeraDelReciboYPropagaAusencia() {
        when(dataPort.findChequeraDeRecibo(12L)).thenReturn(Optional.of(DatosChequera.builder()
                .facultadId(1).tipoChequeraId(2).chequeraSerieId(100L).build()));
        when(dataPort.findChequeraDeRecibo(99L)).thenReturn(Optional.empty());
        var useCase = new FindChequeraDeReciboUseCaseImpl(dataPort);

        var result = useCase.findChequeraDeRecibo(12L);
        assertThat(result).contains(new FindChequeraDeReciboUseCase.Chequera(1, 2, 100L));
        assertThat(useCase.findChequeraDeRecibo(99L)).isEmpty();
    }
}
