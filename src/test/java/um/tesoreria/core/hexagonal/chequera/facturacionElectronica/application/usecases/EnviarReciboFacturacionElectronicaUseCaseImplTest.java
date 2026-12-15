package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.EnviadorReciboPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EnviarReciboFacturacionElectronicaUseCaseImplTest {

    private static final Long USER_ID = 5L;
    private static final Long RECIBO_ID = 12L;
    private static final Integer FACULTAD_ID = 1;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 100L;

    private final SedeAccessPort sedeAccessPort = mock(SedeAccessPort.class);
    private final FacturacionElectronicaDataPort dataPort = mock(FacturacionElectronicaDataPort.class);
    private final EnviadorReciboPort enviadorReciboPort = mock(EnviadorReciboPort.class);

    private final EnviarReciboFacturacionElectronicaUseCaseImpl useCase =
            new EnviarReciboFacturacionElectronicaUseCaseImpl(sedeAccessPort, dataPort, enviadorReciboPort);

    @Test
    void validaSedeYEnviaElRecibo() {
        when(dataPort.findChequeraDeRecibo(RECIBO_ID)).thenReturn(Optional.of(DatosChequera.builder()
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .build()));
        when(enviadorReciboPort.enviar(RECIBO_ID)).thenReturn("Proceso de envío iniciado");

        String result = useCase.enviar(USER_ID, RECIBO_ID);

        assertThat(result).isEqualTo("Proceso de envío iniciado");
        verify(sedeAccessPort).validarChequera(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID);
        verify(enviadorReciboPort).enviar(RECIBO_ID);
    }

    @Test
    void lanzaNotFoundSiNoExisteElRecibo() {
        when(dataPort.findChequeraDeRecibo(RECIBO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.enviar(USER_ID, RECIBO_ID))
                .isInstanceOf(FacturacionElectronicaChequeraNotFoundException.class);
        verifyNoInteractions(sedeAccessPort, enviadorReciboPort);
    }
}
