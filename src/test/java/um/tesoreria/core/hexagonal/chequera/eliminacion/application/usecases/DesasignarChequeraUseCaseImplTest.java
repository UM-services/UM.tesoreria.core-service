package um.tesoreria.core.hexagonal.chequera.eliminacion.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.out.ChequeraEliminacionGateway;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DesasignarChequeraUseCaseImplTest {

    @Mock
    private ChequeraEliminacionGateway gateway;
    @InjectMocks
    private DesasignarChequeraUseCaseImpl useCase;

    @Test
    void delegaElDesasignadoEnElGateway() {
        useCase.desasignar(1, 2, 3L);

        verify(gateway).desasignar(1, 2, 3L);
    }
}
