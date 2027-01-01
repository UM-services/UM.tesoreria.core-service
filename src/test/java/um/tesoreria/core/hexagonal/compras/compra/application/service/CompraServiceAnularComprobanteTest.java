package um.tesoreria.core.hexagonal.compras.compra.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.ComprobanteAnulacionException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.PermisoInsuficienteException;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ComprobanteData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.MovimientoData;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompraServiceAnularComprobanteTest {

    @Mock
    private CompraGateway gateway;
    @Spy
    @InjectMocks
    private CompraService compra;

    private static MovimientoData movimiento(Byte ordenPago, OffsetDateTime fechaAnulacion) {
        return new MovimientoData(123L, null, null, 0, 0L, null, null, null, null, null,
                fechaAnulacion,
                new ComprobanteData(1, ordenPago != null && ordenPago != 0 ? "Orden de Pago" : "Factura A",
                        ordenPago, (byte) 0),
                null);
    }

    private void comprobante(MovimientoData movimiento) {
        when(gateway.findMovimiento(123L)).thenReturn(Optional.of(movimiento));
    }

    @Test
    void unComprobanteYaAnuladoNoSeBorra() {
        comprobante(movimiento((byte) 0, OffsetDateTime.parse("2026-10-05T00:00:00Z")));
        when(gateway.findEntregaDetallesByMovimiento(123L)).thenReturn(List.of());

        assertThatThrownBy(() -> compra.anularComprobante(123L, 5L))
                .isInstanceOfSatisfying(ComprobanteAnulacionException.class,
                        e -> assertThat(e.getMotivos()).containsExactly(ComprobanteAnulacionException.YA_ANULADA));
        verify(compra, never()).deleteComprobante(anyLong());
    }

    @Test
    void conCostosAsignadosNoSeBorra() {
        comprobante(movimiento((byte) 0, null));
        when(gateway.findEntregaDetallesByMovimiento(123L))
                .thenReturn(List.of(new CompraGateway.EntregaDetalleData(1L, 2L, 123L, 1, null, null, null)));

        assertThatThrownBy(() -> compra.anularComprobante(123L, 5L))
                .isInstanceOfSatisfying(ComprobanteAnulacionException.class,
                        e -> assertThat(e.getMotivos()).containsExactly(ComprobanteAnulacionException.COSTOS_ASIGNADOS));
        verify(compra, never()).deleteComprobante(anyLong());
    }

    @Test
    void unaOrdenDePagoSinPrivilegioNoSeBorra() {
        comprobante(movimiento((byte) 1, null));
        when(gateway.findEntregaDetallesByMovimiento(123L)).thenReturn(List.of());
        when(gateway.hasPermission(5L, CompraService.PERMISO_ANULAR_ORDEN_PAGO)).thenReturn(false);

        assertThatThrownBy(() -> compra.anularComprobante(123L, 5L))
                .isInstanceOf(PermisoInsuficienteException.class);
        verify(compra, never()).deleteComprobante(anyLong());
    }

    @Test
    void unaOrdenDePagoConPrivilegioSeBorra() {
        comprobante(movimiento((byte) 1, null));
        when(gateway.findEntregaDetallesByMovimiento(123L)).thenReturn(List.of());
        when(gateway.hasPermission(5L, CompraService.PERMISO_ANULAR_ORDEN_PAGO)).thenReturn(true);
        doNothing().when(compra).deleteComprobante(123L);

        compra.anularComprobante(123L, 5L);

        verify(compra).deleteComprobante(123L);
    }

    @Test
    void unaFacturaNoExigeElPrivilegioDeOrdenDePago() {
        comprobante(movimiento((byte) 0, null));
        when(gateway.findEntregaDetallesByMovimiento(123L)).thenReturn(List.of());
        doNothing().when(compra).deleteComprobante(123L);

        compra.anularComprobante(123L, 5L);

        verify(compra).deleteComprobante(123L);
        verify(gateway, never()).hasPermission(any(), any());
    }
}
