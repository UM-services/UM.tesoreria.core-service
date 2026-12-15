package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeleteDelegacionFacturacionElectronicaUseCaseImplTest {

    private static final Long USER_ID = 5L;
    private static final Integer FACULTAD_ID = 1;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 100L;

    private final SedeAccessPort sedeAccessPort = mock(SedeAccessPort.class);
    private final FacturacionElectronicaDataPort dataPort = mock(FacturacionElectronicaDataPort.class);
    private final DelegacionFacturacionElectronicaRepository repository =
            mock(DelegacionFacturacionElectronicaRepository.class);

    private final DeleteDelegacionFacturacionElectronicaUseCaseImpl useCase =
            new DeleteDelegacionFacturacionElectronicaUseCaseImpl(sedeAccessPort, dataPort, repository);

    @Test
    void eliminaDelegacionExistente() {
        when(dataPort.findChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(DatosChequera.builder().chequeraId(55L).build()));
        when(repository.findByChequeraId(55L)).thenReturn(Optional.of(
                DelegacionFacturacionElectronica.builder()
                        .chequeraFacturacionElectronicaId(9L)
                        .chequeraId(55L)
                        .build()));

        useCase.delete(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID);

        verify(sedeAccessPort).validarChequera(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID);
        verify(repository).deleteById(9L);
    }

    @Test
    void respondeNotFoundSiNoHayDelegacion() {
        when(dataPort.findChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(DatosChequera.builder().chequeraId(55L).build()));
        when(repository.findByChequeraId(55L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.delete(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .isInstanceOf(FacturacionElectronicaChequeraNotFoundException.class)
                .hasMessage("SIN Datos");
        verify(repository, never()).deleteById(9L);
    }
}
