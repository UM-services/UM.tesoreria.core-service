package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.exception.ValorMovimientoException;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ProveedorValorIdsPort;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValorMovimientoExtendedUseCasesTest {
    @Mock ValorMovimientoRepository repository;
    @Mock ProveedorValorIdsPort proveedorValorIds;

    static ValorMovimiento valor(Long id, String estado) {
        return new ValorMovimiento(id, 1, OffsetDateTime.parse("2026-06-30T00:00:00Z"), 5L, null, null,
                new BigDecimal("10"), estado, "Titular", "20-1", 0L, null, null, "",
                null, null);
    }

    @Test
    void porOrdenDePagoConsultaIdsYTomaSoloLosEstadosVigentesOrdenados() {
        when(proveedorValorIds.findValorMovimientoIdsByProveedorMovimientoId(10L)).thenReturn(List.of(3L, 4L));
        when(repository.findAllByValorMovimientoIdInAndEstadoNotAndEstadoNotOrderByFechaContableAscOrdenContableAsc(
                List.of(3L, 4L), "Anulado", "Reemplazado")).thenReturn(List.of(valor(3L, "Emitido")));

        List<ValorMovimiento> resultado = new GetValorMovimientosByOrdenPagoUseCaseImpl(proveedorValorIds, repository)
                .getValorMovimientosByOrdenPago(10L);

        assertThat(resultado).extracting(ValorMovimiento::valorMovimientoId).containsExactly(3L);
    }

    @Test
    void porOrdenSinValoresNoConsultaElRepositorio() {
        when(proveedorValorIds.findValorMovimientoIdsByProveedorMovimientoId(10L)).thenReturn(List.of());
        assertThat(new GetValorMovimientosByOrdenPagoUseCaseImpl(proveedorValorIds, repository)
                .getValorMovimientosByOrdenPago(10L)).isEmpty();
        verify(repository, org.mockito.Mockito.never()).findAllByValorMovimientoIdInAndEstadoNotAndEstadoNotOrderByFechaContableAscOrdenContableAsc(
                any(), any(), any());
    }

    @Test
    void updateReemplazaLosCamposYConservaElIdDeLaRuta() {
        ValorMovimiento actual = valor(5L, "Emitido");
        when(repository.findById(5L)).thenReturn(Optional.of(actual));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        ValorMovimiento cambio = new ValorMovimiento(null, 2, actual.fechaEmision(), 9L, 7L, null,
                new BigDecimal("22"), "Anulado", actual.nombreTitular(), actual.cuitTitular(), 0L,
                null, null, "", OffsetDateTime.parse("2026-10-21T00:00:00Z"), 4);

        ValorMovimiento resultado = new UpdateValorMovimientoUseCaseImpl(repository).updateValorMovimiento(5L, cambio);

        assertThat(resultado.valorMovimientoId()).isEqualTo(5L);
        assertThat(resultado.estado()).isEqualTo("Anulado");
        assertThat(resultado.ordenContableAnulacion()).isEqualTo(4);
        verify(repository).save(resultado);
    }

    @Test
    void updateDeInexistenteLanzaNoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> new UpdateValorMovimientoUseCaseImpl(repository)
                .updateValorMovimiento(99L, valor(null, "Emitido")))
                .isInstanceOf(ValorMovimientoException.class);
    }

    @Test
    void borradosDeleganEnElPuerto() {
        var useCase = new DeleteValorMovimientoUseCaseImpl(repository);
        useCase.deleteByValorMovimientoId(5L);
        useCase.deleteAllByValorMovimientoIdIn(List.of(5L, 6L));
        verify(repository).deleteByValorMovimientoId(5L);
        verify(repository).deleteAllByValorMovimientoIdIn(List.of(5L, 6L));
    }
}
