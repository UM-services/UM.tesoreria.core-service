package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RecalcularPagadoUseCaseImplTest {

    private final ChequeraPagoService chequeraPagoService = mock(ChequeraPagoService.class);

    private final RecalcularPagadoUseCaseImpl useCase = new RecalcularPagadoUseCaseImpl(chequeraPagoService);

    // protects=recalcula el pagado una vez por cuota distinta, aunque haya varios pagos de la misma cuota;
    // fails_when=marca cuotas repetidas, ignora el producto/alternativa/cuota del pago o no devuelve el total.
    @Test
    void recalculaUnaVezPorCuotaDistinta() {
        when(chequeraPagoService.findAllByChequera(1, 2, 10L)).thenReturn(List.of(
                pago(3, 1, 1),
                pago(3, 1, 1),
                pago(3, 1, 2)));

        int cuotas = useCase.recalcular(1, 2, 10L);

        assertThat(cuotas).isEqualTo(2);
        verify(chequeraPagoService, times(1)).marcarPago(1, 2, 10L, 3, 1, 1);
        verify(chequeraPagoService, times(1)).marcarPago(1, 2, 10L, 3, 1, 2);
    }

    // protects=una chequera sin pagos no dispara ningún recálculo;
    // fails_when=recorre cuotas o llama al servicio sin pagos registrados.
    @Test
    void sinPagosNoRecalculaNada() {
        when(chequeraPagoService.findAllByChequera(anyInt(), anyInt(), anyLong())).thenReturn(List.of());

        int cuotas = useCase.recalcular(1, 2, 10L);

        assertThat(cuotas).isZero();
        verify(chequeraPagoService, never()).marcarPago(anyInt(), anyInt(), anyLong(), anyInt(), anyInt(), anyInt());
    }

    private ChequeraPago pago(Integer productoId, Integer alternativaId, Integer cuotaId) {
        return ChequeraPago.builder()
                .facultadId(1)
                .tipoChequeraId(2)
                .chequeraSerieId(10L)
                .productoId(productoId)
                .alternativaId(alternativaId)
                .cuotaId(cuotaId)
                .build();
    }
}
