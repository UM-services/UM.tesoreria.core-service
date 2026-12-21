package um.tesoreria.core.hexagonal.compras.facturaPendiente.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorDatosFacturaPendiente;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedoresDatosFacturaPendienteUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.FacturaPendienteMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetFacturaPendienteMovimientosUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.model.Comprobante;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByFacturasUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaFacturaPendienteRepositoryAdapterTest {

    @Mock
    private GetFacturaPendienteMovimientosUseCase movimientos;
    @Mock
    private GetProveedoresDatosFacturaPendienteUseCase proveedores;
    @Mock
    private GetAllComprobantesUseCase comprobantes;
    @Mock
    private GetProveedorPagosByFacturasUseCase pagos;

    @Test
    void componeYOrdenaComoLaConsultaNativeAnterior() {
        var desde = OffsetDateTime.parse("2025-01-01T00:00:00Z");
        var hasta = OffsetDateTime.parse("2025-12-31T23:59:59Z");
        var fecha1 = OffsetDateTime.parse("2025-03-01T00:00:00Z");
        var fecha2 = OffsetDateTime.parse("2025-04-01T00:00:00Z");
        var vencimiento = OffsetDateTime.parse("2025-05-01T00:00:00Z");
        when(movimientos.getFacturaPendienteMovimientos(desde, hasta)).thenReturn(List.of(
                new FacturaPendienteMovimiento(1L, 2, 1, fecha1, vencimiento, "Obs 1", 14, 100L, new BigDecimal("120")),
                new FacturaPendienteMovimiento(2L, 1, 2, fecha2, vencimiento, "Obs 2", 14, 101L, new BigDecimal("200")),
                new FacturaPendienteMovimiento(3L, 3, 1, fecha1, vencimiento, "Sin proveedor", 14, 102L, new BigDecimal("50")),
                new FacturaPendienteMovimiento(4L, 1, 99, fecha1, vencimiento, "Sin comprobante", 14, 103L, new BigDecimal("60")),
                new FacturaPendienteMovimiento(5L, 1, 1, fecha1, vencimiento, "Sin pago", 14, 104L, new BigDecimal("70"))));
        when(proveedores.getDatosByProveedorIds(any())).thenReturn(List.of(
                new ProveedorDatosFacturaPendiente(1, "Razón uno", "30-1", "CBU1"),
                new ProveedorDatosFacturaPendiente(2, "Razón dos", "30-2", "CBU2")));
        when(comprobantes.getAllComprobantes()).thenReturn(List.of(
                Comprobante.builder().comprobanteId(1).descripcion("Factura").debita((byte) 1).build(),
                Comprobante.builder().comprobanteId(2).descripcion("Nota").debita((byte) 0).build()));
        when(pagos.getProveedorPagosByFacturas(any(), org.mockito.ArgumentMatchers.eq(hasta))).thenReturn(List.of(
                new ProveedorPago(10L, 20L, 1L, new BigDecimal("40"), fecha1, (byte) 0),
                new ProveedorPago(11L, 21L, 1L, new BigDecimal("35.50"), fecha1, (byte) 0),
                new ProveedorPago(12L, 22L, 2L, null, fecha1, (byte) 0)));

        var adapter = new JpaFacturaPendienteRepositoryAdapter(movimientos, proveedores, comprobantes, pagos);
        var resultado = adapter.findFacturasPendientes(desde, hasta);

        assertThat(resultado).extracting("proveedorMovimientoId").containsExactly(5L, 2L, 1L);
        var primera = resultado.getFirst();
        assertThat(primera.getRazonSocial()).isEqualTo("Razón uno");
        assertThat(primera.getCuit()).isEqualTo("30-1");
        assertThat(primera.getCbu()).isEqualTo("CBU1");
        assertThat(primera.getComprobante()).isEqualTo("Factura");
        assertThat(primera.getDebita()).isEqualTo((byte) 1);
        assertThat(primera.getObservaciones()).isEqualTo("Sin pago");
        assertThat(primera.getImporteFactura()).isEqualByComparingTo("70");
        assertThat(primera.getImportePagado()).isNull();
        var conPago = resultado.get(1);
        assertThat(conPago.getComprobante()).isEqualTo("Nota");
        assertThat(conPago.getDebita()).isEqualTo((byte) 0);
        assertThat(conPago.getImportePagado()).isNull();
        assertThat(resultado.get(2).getImportePagado()).isEqualByComparingTo("75.50");
    }

    @Test
    void sinMovimientosDevuelveVacio() {
        var desde = OffsetDateTime.parse("2025-01-01T00:00:00Z");
        var hasta = OffsetDateTime.parse("2025-12-31T23:59:59Z");
        when(movimientos.getFacturaPendienteMovimientos(desde, hasta)).thenReturn(List.of());
        var adapter = new JpaFacturaPendienteRepositoryAdapter(movimientos, proveedores, comprobantes, pagos);
        assertThat(adapter.findFacturasPendientes(desde, hasta)).isEmpty();
    }

}
