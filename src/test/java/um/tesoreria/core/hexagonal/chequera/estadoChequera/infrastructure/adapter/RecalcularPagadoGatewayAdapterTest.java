package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.MarcarPagoCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecalcularPagadoGatewayAdapterTest {

    @Mock private FindPagosByChequeraUseCase findPagosByChequeraUseCase;
    @Mock private MarcarPagoCuotaUseCase marcarPagoCuotaUseCase;

    @Test
    void mapeaLosPagosYDelegaElMarcado() {
        when(findPagosByChequeraUseCase.findPagosByChequera(1, 2, 3L))
                .thenReturn(List.of(ChequeraPago.builder().productoId(4).alternativaId(5).cuotaId(6).build()));
        var adapter = new RecalcularPagadoGatewayAdapter(findPagosByChequeraUseCase, marcarPagoCuotaUseCase);

        var pagos = adapter.findPagos(1, 2, 3L);
        adapter.marcarPago(1, 2, 3L, 4, 5, 6);

        assertThat(pagos).singleElement().satisfies(p -> {
            assertThat(p.getProductoId()).isEqualTo(4);
            assertThat(p.getAlternativaId()).isEqualTo(5);
            assertThat(p.getCuotaId()).isEqualTo(6);
        });
        verify(marcarPagoCuotaUseCase).marcarPago(1, 2, 3L, 4, 5, 6);
    }
}
