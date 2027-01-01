package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorMovimientoIdsByProveedorArticuloIdsUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticulosByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.PagoAplicado;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorMovimientoEntity;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.mapper.ProveedorMovimientoMapper;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository.JpaProveedorMovimientoRepository;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.GetClavesMovimientoContableUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaAjusteCosto;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregasAjusteCostoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdFacturaUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaProveedorMovimientoRepositoryAdapterTest {

    @Mock JpaProveedorMovimientoRepository jpa;
    @Mock GetProveedorPagosByProveedorMovimientoIdFacturaUseCase getPagos;
    @Mock GetEntregasAjusteCostoUseCase getEntregas;
    @Mock GetProveedorMovimientoIdsByProveedorArticuloIdsUseCase getMovimientosIds;
    @Mock GetClavesMovimientoContableUseCase getClaves;
    ProveedorMovimientoMapper mapper = new ProveedorMovimientoMapper();
    private final GetComprobanteByIdUseCase getComprobante = mock(GetComprobanteByIdUseCase.class);
    private final GetProveedorByIdUseCase getProveedor = mock(GetProveedorByIdUseCase.class);
    private final GetGeograficaByIdUseCase getGeografica = mock(GetGeograficaByIdUseCase.class);
    private final GetProveedorArticulosByProveedorMovimientoIdUseCase getArticulos =
            mock(GetProveedorArticulosByProveedorMovimientoIdUseCase.class);

    @Test
    void ajusteDeCostoConservaLasCondicionesDeLaConsultaAnterior() {
        var corte = OffsetDateTime.of(2023, 3, 1, 0, 0, 0, 0, java.time.ZoneOffset.UTC);
        var fecha1 = OffsetDateTime.parse("2023-04-01T10:00:00Z");
        var fecha2 = OffsetDateTime.parse("2023-05-01T10:00:00Z");
        var fecha3 = OffsetDateTime.parse("2023-06-01T10:00:00Z");
        when(getEntregas.getEntregasAjusteCosto(corte)).thenReturn(List.of(
                new EntregaAjusteCosto(10L, fecha1, 5),
                new EntregaAjusteCosto(11L, fecha2, 6),
                new EntregaAjusteCosto(12L, fecha3, 7),
                new EntregaAjusteCosto(13L, fecha3, 8)));
        when(getClaves.getClavesDesde(corte)).thenReturn(Map.of(
                fecha1, Set.of(5), fecha2, Set.of(6), fecha3, Set.of(7)));
        when(getMovimientosIds.getProveedorMovimientoIdsByProveedorArticuloIds(Set.of(10L, 11L, 12L)))
                .thenReturn(Map.of(10L, 100L, 11L, 101L, 12L, 102L));
        when(jpa.findFechasComprobanteDesde(corte)).thenReturn(Map.of(
                100L, fecha1.plusHours(1),
                101L, fecha2,
                102L, fecha3.plusHours(2)));
        var adapter = adapter();

        assertThat(adapter.findDistinctProveedorMovimientoIdsForCostAdjustment()).containsExactly(100L, 102L);
    }

    @Test
    void findByIdEnriqueceLosPagosAplicadosConLaOrdenDePago() {
        ProveedorMovimientoEntity facturaEntity = ProveedorMovimientoEntity.builder()
                .proveedorMovimientoId(1L).importe(new BigDecimal("100")).cancelado(new BigDecimal("40")).build();
        ProveedorMovimientoEntity ordenEntity = ProveedorMovimientoEntity.builder()
                .proveedorMovimientoId(10L).nombreBeneficiario("Proveedor SA").prefijo(14)
                .numeroComprobante(126L).importe(new BigDecimal("40")).cancelado(BigDecimal.ZERO).build();
        when(jpa.findByProveedorMovimientoId(1L)).thenReturn(Optional.of(facturaEntity));
        when(jpa.findByProveedorMovimientoId(10L)).thenReturn(Optional.of(ordenEntity));
        when(getPagos.getProveedorPagosByFactura(1L)).thenReturn(java.util.List.of(
                new ProveedorPago(7L, 10L, 1L, new BigDecimal("40"),
                        OffsetDateTime.parse("2026-06-30T00:00:00Z"), (byte) 0)));

        var adapter = adapter();
        ProveedorMovimiento movimiento = adapter.findById(1L).orElseThrow();

        assertThat(movimiento.getOrdenPagos()).hasSize(1);
        PagoAplicado pago = movimiento.getOrdenPagos().getFirst();
        assertThat(pago.getProveedorPagoId()).isEqualTo(7L);
        assertThat(pago.getImporteAplicado()).isEqualByComparingTo("40");
        assertThat(pago.getOrdenPago()).isNotNull();
        assertThat(pago.getOrdenPago().proveedorMovimientoId()).isEqualTo(10L);
        assertThat(pago.getOrdenPago().prefijo()).isEqualTo(14);
        assertThat(pago.getOrdenPago().numeroComprobante()).isEqualTo(126L);
        assertThat(pago.getOrdenPago().nombreBeneficiario()).isEqualTo("Proveedor SA");
    }

    @Test
    void ordenPagoSeBuscaYEditaSoloLosDatosDescriptivos() {
        ProveedorMovimientoEntity entity = ProveedorMovimientoEntity.builder()
                .proveedorMovimientoId(10L)
                .proveedorId(3)
                .comprobanteId(6)
                .prefijo(2025)
                .numeroComprobante(15L)
                .nombreBeneficiario("Viejo")
                .concepto("Concepto viejo")
                .importe(new BigDecimal("1500.00"))
                .build();
        when(jpa.findByProveedorMovimientoIdAndComprobanteId(10L, 6)).thenReturn(Optional.of(entity));
        when(jpa.findByProveedorMovimientoIdAndComprobanteId(99L, 6)).thenReturn(Optional.empty());
        when(jpa.saveAndFlush(any(ProveedorMovimientoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        var adapter = adapter();

        assertThat(adapter.findOrdenPagoById(10L)).isPresent();
        assertThat(adapter.findOrdenPagoById(99L)).isEmpty();

        var actualizado = adapter.updateOrdenPagoDatos(10L, "Nuevo", "Concepto nuevo").orElseThrow();

        assertThat(actualizado.nombreBeneficiario()).isEqualTo("Nuevo");
        assertThat(actualizado.concepto()).isEqualTo("Concepto nuevo");
        assertThat(actualizado.importe()).isEqualByComparingTo("1500.00");
    }

    private JpaProveedorMovimientoRepositoryAdapter adapter() {
        return new JpaProveedorMovimientoRepositoryAdapter(jpa, mapper, getPagos, getEntregas, getMovimientosIds,
                getClaves, getComprobante, getProveedor, getGeografica, getArticulos);
    }
}
