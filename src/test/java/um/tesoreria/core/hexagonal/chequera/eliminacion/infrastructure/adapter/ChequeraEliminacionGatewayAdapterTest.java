package um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.ExistsPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.UpdateChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraSerieEliminacionException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeraEliminacionGatewayAdapterTest {

    @Mock private GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    @Mock private UpdateChequeraSerieUseCase updateChequeraSerieUseCase;
    @Mock private ExistsPagosByChequeraUseCase existsPagosByChequeraUseCase;
    @Mock private ChequeraFacadeUseCase chequeraFacadeUseCase;

    private ChequeraEliminacionGatewayAdapter adapter() {
        return new ChequeraEliminacionGatewayAdapter(getChequeraSerieByUniqueUseCase, updateChequeraSerieUseCase,
                existsPagosByChequeraUseCase, chequeraFacadeUseCase);
    }

    @Test
    void desasignaPersonaYDocumentoYFallaSiNoExisteLaSerie() {
        ChequeraSerie serie = ChequeraSerie.builder().chequeraId(10L)
                .personaId(new BigDecimal("123")).documentoId(1).build();
        when(getChequeraSerieByUniqueUseCase.getByUnique(1, 2, 3L)).thenReturn(Optional.of(serie));
        when(getChequeraSerieByUniqueUseCase.getByUnique(1, 2, 4L)).thenReturn(Optional.empty());

        adapter().desasignar(1, 2, 3L);

        assertThat(serie.getPersonaId()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(serie.getDocumentoId()).isZero();
        verify(updateChequeraSerieUseCase).update(serie, 10L);
        assertThatThrownBy(() -> adapter().desasignar(1, 2, 4L))
                .isInstanceOf(ChequeraSerieEliminacionException.class)
                .hasMessage("Cannot find ChequeraSerie 1/2/4");
    }

    @Test
    void consultaPagosYEliminaPorChequera() {
        when(existsPagosByChequeraUseCase.existsByChequera(1, 2, 3L)).thenReturn(true);
        assertThat(adapter().tienePagos(1, 2, 3L)).isTrue();
        adapter().eliminar(1, 2, 3L, "usuario");
        verify(chequeraFacadeUseCase).deleteByChequera(1, 2, 3L, "usuario");
    }
}
