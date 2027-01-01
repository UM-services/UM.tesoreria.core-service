package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDetalleView;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoDetalleViewRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetOrdenPagoDetalleViewByStringsUseCaseImplTest {

    @Test
    void delegatesStringSearch() {
        OrdenPagoDetalleViewRepository repository = mock(OrdenPagoDetalleViewRepository.class);
        List<OrdenPagoDetalleView> expected = List.of(
                OrdenPagoDetalleView.builder().id("1").ordenPagoDetalle("Factura 1").build());
        when(repository.findAllByStrings(List.of("Factura"))).thenReturn(expected);

        assertThat(new GetOrdenPagoDetalleViewByStringsUseCaseImpl(repository)
                .findAllByStrings(List.of("Factura"))).isSameAs(expected);
    }
}
