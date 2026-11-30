package um.tesoreria.core.hexagonal.chequera.eliminacion.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DesasignarChequeraUseCaseImplTest {

    @Mock
    private ChequeraSerieService chequeraSerieService;
    @InjectMocks
    private DesasignarChequeraUseCaseImpl useCase;

    @Test
    void desasignaPersonaYDocumentoSinEliminarLaChequera() {
        ChequeraSerie serie = ChequeraSerie.builder()
                .chequeraId(10L)
                .personaId(new BigDecimal("123"))
                .documentoId(1)
                .build();
        when(chequeraSerieService.findByUnique(1, 2, 3L)).thenReturn(serie);

        useCase.desasignar(1, 2, 3L);

        assertThat(serie.getPersonaId()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(serie.getDocumentoId()).isZero();
        verify(chequeraSerieService).update(serie, 10L);
    }

}
