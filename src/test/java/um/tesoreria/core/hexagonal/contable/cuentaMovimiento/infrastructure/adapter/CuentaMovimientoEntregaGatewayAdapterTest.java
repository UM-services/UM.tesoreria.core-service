package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaDetalle;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaDetallesByProveedorMovimientoIdUseCase;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuentaMovimientoEntregaGatewayAdapterTest {

    private static final OffsetDateTime FECHA_A = OffsetDateTime.parse("2026-01-02T00:00:00Z");
    private static final OffsetDateTime FECHA_B = OffsetDateTime.parse("2026-01-01T00:00:00Z");

    @Mock GetEntregaDetallesByProveedorMovimientoIdUseCase getEntregaDetalles;
    @Mock GetEntregaByIdUseCase getEntregaById;
    @InjectMocks CuentaMovimientoEntregaGatewayAdapter adapter;

    private EntregaDetalle detalle(Long entregaId) {
        return EntregaDetalle.builder().entregaId(entregaId).build();
    }

    @Test
    void devuelveEntregasDistintasOrdenadasPorFechaYOrden() {
        when(getEntregaDetalles.getEntregaDetallesByProveedorMovimientoId(10L))
                .thenReturn(List.of(detalle(2L), detalle(1L), detalle(2L)));
        when(getEntregaById.getEntregaById(1L)).thenReturn(Optional.of(
                Entrega.builder().entregaId(1L).fechaContable(FECHA_A).ordenContable(1).build()));
        when(getEntregaById.getEntregaById(2L)).thenReturn(Optional.of(
                Entrega.builder().entregaId(2L).fechaContable(FECHA_B).ordenContable(5).build()));

        var resultado = adapter.findAllDetalleByProveedorMovimientoId(10L, false);

        assertThat(resultado).extracting(e -> e.fechaContable(), e -> e.ordenContable())
                .containsExactly(org.assertj.core.groups.Tuple.tuple(FECHA_B, 5),
                        org.assertj.core.groups.Tuple.tuple(FECHA_A, 1));
    }

    @Test
    void excluyeEntregasAnuladasCuandoSePidenSoloActivas() {
        when(getEntregaDetalles.getEntregaDetallesByProveedorMovimientoIds(List.of(10L, 11L)))
                .thenReturn(List.of(detalle(1L), detalle(2L)));
        when(getEntregaById.getEntregaById(1L)).thenReturn(Optional.of(
                Entrega.builder().entregaId(1L).fechaContable(FECHA_A).ordenContable(1).anulada((byte) 1).build()));
        when(getEntregaById.getEntregaById(2L)).thenReturn(Optional.of(
                Entrega.builder().entregaId(2L).fechaContable(FECHA_B).ordenContable(2).anulada((byte) 0).build()));

        var resultado = adapter.findAllDetalleByProveedorMovimientoIds(List.of(10L, 11L), true);

        assertThat(resultado).singleElement().satisfies(asiento -> {
            assertThat(asiento.fechaContable()).isEqualTo(FECHA_B);
            assertThat(asiento.ordenContable()).isEqualTo(2);
        });
    }
}
