package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.application.service.ProveedorPagoService;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProveedorPagoExtendedUseCasesTest {
    @Mock ProveedorPagoRepository repository;

    static ProveedorPago pago(Long id) {
        return new ProveedorPago(id, 10L, 20L, new BigDecimal("5"), null, (byte) 0);
    }

    @Test
    void buscaPorListaDeIdsYNoConsultaSiLaListaEstaVacia() {
        when(repository.findAllByIdIn(List.of(1L, 2L))).thenReturn(List.of(pago(1L), pago(2L)));
        var useCase = new GetProveedorPagosByIdsUseCaseImpl(repository);
        assertThat(useCase.getProveedorPagosByIds(List.of(1L, 2L))).hasSize(2);
        assertThat(useCase.getProveedorPagosByIds(List.of())).isEmpty();
        verify(repository).findAllByIdIn(List.of(1L, 2L));
    }

    @Test
    void actualizaConservandoElIdDeLaRuta() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        ProveedorPago cambio = new ProveedorPago(null, 10L, 20L, new BigDecimal("6"), null, (byte) 1);
        ProveedorPago resultado = new UpdateProveedorPagoUseCaseImpl(repository).updateProveedorPago(7L, cambio);
        assertThat(resultado.proveedorPagoId()).isEqualTo(7L);
        assertThat(resultado.importeAplicado()).isEqualByComparingTo("6");
        assertThat(resultado.trazaContable()).isEqualTo((byte) 1);
    }

    @Test
    void borradosDeleganEnElPuerto() {
        var useCase = new DeleteProveedorPagoUseCaseImpl(repository);
        useCase.deleteByProveedorPagoId(7L);
        useCase.deleteAllByProveedorPagoIdIn(List.of(7L, 8L));
        verify(repository).deleteByProveedorPagoId(7L);
        verify(repository).deleteAllByProveedorPagoIdIn(List.of(7L, 8L));
    }

    @Test
    void elServicioExponeLasOperacionesNuevas() {
        ProveedorPago pago = pago(7L);
        var service = new ProveedorPagoService(
                new CreateProveedorPagoUseCaseImpl(repository),
                new GetProveedorPagosByProveedorMovimientoIdPagoUseCaseImpl(repository),
                new GetProveedorPagosByProveedorMovimientoIdFacturaUseCaseImpl(repository),
                new GetProveedorPagosByIdsUseCaseImpl(repository),
                new UpdateProveedorPagoUseCaseImpl(repository),
                new DeleteProveedorPagoUseCaseImpl(repository));
        assertThat(service.findAllByIds(List.of(7L))).isNotNull();
        service.deleteAllByProveedorPagoIdIn(List.of(7L));
        verify(repository).deleteAllByProveedorPagoIdIn(List.of(7L));
    }
}
