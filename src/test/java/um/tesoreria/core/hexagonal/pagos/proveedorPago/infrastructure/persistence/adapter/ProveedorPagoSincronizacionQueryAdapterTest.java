package um.tesoreria.core.hexagonal.pagos.proveedorPago.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPagoDesincronizado;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.infrastructure.persistence.entity.ProveedorPagoEntity;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.infrastructure.persistence.repository.JpaProveedorPagoRepository;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProveedorPagoSincronizacionQueryAdapterTest {

    @Mock
    JpaProveedorPagoRepository repository;
    @Mock
    GetProveedorValoresByProveedorMovimientoIdUseCase getProveedorValores;
    @Mock
    GetValorMovimientosByIdInUseCase getValorMovimientos;

    @Test
    void usaElDetalleDeMenorOrdenYComparaLaFechaDeEmision() {
        OffsetDateTime pagoFecha = OffsetDateTime.parse("2026-05-11T00:00:00Z");
        OffsetDateTime emision = OffsetDateTime.parse("2026-05-10T00:00:00Z");
        when(repository.findAll()).thenReturn(List.of(
                ProveedorPagoEntity.builder().proveedorPagoId(1L)
                        .proveedorMovimientoIdPago(100L).fechaPago(pagoFecha).build(),
                ProveedorPagoEntity.builder().proveedorPagoId(2L)
                        .proveedorMovimientoIdPago(200L).fechaPago(emision).build()));
        when(getProveedorValores.getProveedorValores(100L)).thenReturn(List.of(
                new um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor(
                        1L, 100L, 2, 20L),
                new um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor(
                        2L, 100L, 1, 10L)));
        when(getProveedorValores.getProveedorValores(200L)).thenReturn(List.of(
                new um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor(
                        3L, 200L, 1, 30L)));
        var vm10 = new um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento(
                10L, 1, emision, 1L, null, null, null, null, null, null, null, null, null, null, null, null);
        var vm30 = new um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento(
                30L, 1, emision, 1L, null, null, null, null, null, null, null, null, null, null, null, null);
        when(getValorMovimientos.getValorMovimientos(List.of(10L))).thenReturn(List.of(vm10));
        when(getValorMovimientos.getValorMovimientos(List.of(30L))).thenReturn(List.of(vm30));

        List<ProveedorPagoDesincronizado> result = new ProveedorPagoSincronizacionQueryAdapter(
                repository, getProveedorValores, getValorMovimientos).findDesincronizados();

        assertThat(result).containsExactly(new ProveedorPagoDesincronizado(1L, emision));
    }
}
