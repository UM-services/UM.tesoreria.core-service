package um.tesoreria.core.hexagonal.pagos.proveedorValor.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.application.exception.ProveedorValorException;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.application.service.ProveedorValorService;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ProveedorValorRepository;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ValorMovimientoOrdenPort;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProveedorValorUseCasesTest {
    @Mock ProveedorValorRepository repository;
    @Mock ValorMovimientoOrdenPort ordenPort;

    static ProveedorValor pv(Long id, Long valorId) {
        return new ProveedorValor(id, 10L, 1, valorId);
    }

    @Test
    void ordenaPorValorIdYNumeroComoElLegacy() {
        when(repository.findAllByProveedorMovimientoId(10L)).thenReturn(List.of(pv(1L, 100L), pv(2L, 50L)));
        when(ordenPort.findOrdenByValorMovimientoIds(List.of(100L, 50L))).thenReturn(Map.of(
                100L, new ValorMovimientoOrdenPort.ValorOrden(2, 10L),
                50L, new ValorMovimientoOrdenPort.ValorOrden(1, 20L)));

        List<ProveedorValor> resultado = new GetProveedorValoresByProveedorMovimientoIdUseCaseImpl(repository, ordenPort)
                .getProveedorValores(10L);

        assertThat(resultado).extracting(ProveedorValor::valorMovimientoId).containsExactly(50L, 100L);
    }

    @Test
    void conUnSoloValorNoConsultaElOrden() {
        when(repository.findAllByProveedorMovimientoId(10L)).thenReturn(List.of(pv(1L, 100L)));
        assertThat(new GetProveedorValoresByProveedorMovimientoIdUseCaseImpl(repository, ordenPort)
                .getProveedorValores(10L)).hasSize(1);
    }

    @Test
    void consultasYExcepciones() {
        ProveedorValor pv = pv(7L, 100L);
        when(repository.findAllByValorMovimientoId(100L)).thenReturn(List.of(pv));
        when(repository.findFirstByValorMovimientoId(100L)).thenReturn(Optional.of(pv));
        when(repository.findFirstByValorMovimientoId(99L)).thenReturn(Optional.empty());
        when(repository.findFirstByProveedorMovimientoIdOrderByOrdenDesc(10L)).thenReturn(Optional.of(pv));
        when(repository.findFirstByProveedorMovimientoIdOrderByOrdenDesc(99L)).thenReturn(Optional.empty());
        when(repository.findByProveedorValorId(7L)).thenReturn(Optional.of(pv));
        when(repository.findByProveedorValorId(99L)).thenReturn(Optional.empty());
        when(repository.findAllByProveedorMovimientoId(10L)).thenReturn(List.of(pv));

        var service = new ProveedorValorService(
                new CreateProveedorValorUseCaseImpl(repository),
                new GetProveedorValoresByProveedorMovimientoIdUseCaseImpl(repository, ordenPort),
                new GetProveedorValoresByValorMovimientoIdUseCaseImpl(repository),
                new GetProveedorValorByValorMovimientoIdUseCaseImpl(repository),
                new GetProveedorValorByIdUseCaseImpl(repository),
                new GetLastProveedorValorByProveedorMovimientoIdUseCaseImpl(repository),
                new GetProveedorValorIdsByProveedorMovimientoIdUseCaseImpl(repository),
                new DeleteProveedorValorUseCaseImpl(repository));

        assertThat(service.findAllByValorMovimientoId(100L)).containsExactly(pv);
        assertThat(service.findByValorMovimientoId(100L)).isSameAs(pv);
        assertThatThrownBy(() -> service.findByValorMovimientoId(99L)).isInstanceOf(ProveedorValorException.class);
        assertThat(service.findLastByProveedorMovimientoId(10L)).isSameAs(pv);
        assertThatThrownBy(() -> service.findLastByProveedorMovimientoId(99L)).isInstanceOf(ProveedorValorException.class);
        assertThat(service.findByProveedorValorId(7L)).isSameAs(pv);
        assertThatThrownBy(() -> service.findByProveedorValorId(99L)).isInstanceOf(ProveedorValorException.class);
        assertThat(service.findAllIdsByProveedorMovimientoId(10L)).containsExactly(100L);
        service.deleteByProveedorValorId(7L);
        service.deleteAllByProveedorValorIdIn(List.of(7L, 8L));
        verify(repository).deleteByProveedorValorId(7L);
        verify(repository).deleteAllByProveedorValorIdIn(List.of(7L, 8L));
    }

    @Test
    void valorMovimientoOrdenAdapterUsaPuertoPublico() {
        var getValores = org.mockito.Mockito.mock(
                um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase.class);
        var adaptador = new um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.persistence.adapter
                .ValorMovimientoOrdenAdapter(getValores);
        when(getValores.getValorMovimientos(List.of(100L))).thenReturn(List.of(
                new ValorMovimiento(100L, 2, null, 10L, null, null, BigDecimal.ONE, "Emitido", "", "", 0L, null, null, "")));
        assertThat(adaptador.findOrdenByValorMovimientoIds(List.of(100L)).get(100L))
                .isEqualTo(new ValorMovimientoOrdenPort.ValorOrden(2, 10L));
        assertThat(adaptador.findOrdenByValorMovimientoIds(List.of())).isEmpty();
    }
}
