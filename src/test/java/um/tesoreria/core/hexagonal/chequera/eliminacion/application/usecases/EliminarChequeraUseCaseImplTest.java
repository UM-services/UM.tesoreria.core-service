package um.tesoreria.core.hexagonal.chequera.eliminacion.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraConPagosException;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EliminarChequeraUseCaseImplTest {

    @Mock
    private ChequeraPagoService chequeraPagoService;
    @Mock
    private ChequeraFacadeUseCase chequeraService;
    @InjectMocks
    private EliminarChequeraUseCaseImpl useCase;

    @Test
    void conPagosNoEliminaLaChequera() {
        when(chequeraPagoService.tienePagos(1, 2, 3L)).thenReturn(true);

        assertThatThrownBy(() -> useCase.eliminar(1, 2, 3L, "usuario"))
                .isInstanceOf(ChequeraConPagosException.class);

        verify(chequeraService, never()).deleteByChequera(any(), any(), any(), any());
    }

    @Test
    void sinPagosEliminaLaChequera() {
        when(chequeraPagoService.tienePagos(1, 2, 3L)).thenReturn(false);

        useCase.eliminar(1, 2, 3L, "usuario");

        verify(chequeraService).deleteByChequera(1, 2, 3L, "usuario");
    }

}
