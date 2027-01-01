package um.tesoreria.core.hexagonal.chequera.chequera.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out.ChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out.LegacyChequeraGateway;

@ExtendWith(MockitoExtension.class)
class MailChequeraServiceTest {

    @Mock
    private ChequeraGateway gateway;
    @Mock
    private LegacyChequeraGateway legacyGateway;
    @Mock
    private ChequeraService chequeraService;
    @Mock
    private CorreoEventPublisher correoEventPublisher;

    @InjectMocks
    private MailChequeraService service;

    @Test
    void sendCuotaResuelveElIdYPublicaElEvento() {
        when(gateway.findCuotaByUnique(1, 2, 3L, 4, 1, 1))
                .thenReturn(ChequeraCuotaData.builder().chequeraCuotaId(9L).build());

        String mensaje = service.sendCuota(1, 2, 3L, 1, 4, 1, false, true);

        assertThat(mensaje).isEqualTo(MailChequeraService.MENSAJE_ENVIO);
        verify(correoEventPublisher).publicarCuota(9L);
    }

}
