package um.tesoreria.core.hexagonal.compras.compra.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.LockProveedorMovimientosByIdsUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.LockProveedorPagosByProveedorMovimientoIdPagoUseCase;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrdenPagoEliminacionGatewayAdapterTest {

    private final LockProveedorMovimientosByIdsUseCase lockMovimientos = mock(LockProveedorMovimientosByIdsUseCase.class);
    private final LockProveedorPagosByProveedorMovimientoIdPagoUseCase lockPagos =
            mock(LockProveedorPagosByProveedorMovimientoIdPagoUseCase.class);
    private final OrdenPagoEliminacionGatewayAdapter adapter = new OrdenPagoEliminacionGatewayAdapter(lockMovimientos,
            lockPagos, null, null, null, null, null, null, null, null, null, null, null, null, null);

    private static ProveedorPago aplicacion(long factura) {
        return new ProveedorPago(null, 1L, factura, BigDecimal.TEN, null, (byte) 0, null, null);
    }

    @Test
    void bloqueaLaOrdenSusAplicacionesYDespuesSusFacturasSinRepetir() {
        when(lockPagos.lockProveedorPagos(1L)).thenReturn(List.of(aplicacion(20L), aplicacion(10L), aplicacion(20L)));

        adapter.bloquear(1L);

        InOrder orden = inOrder(lockMovimientos, lockPagos);
        orden.verify(lockMovimientos).lockProveedorMovimientosByIds(List.of(1L));
        orden.verify(lockPagos).lockProveedorPagos(1L);
        orden.verify(lockMovimientos).lockProveedorMovimientosByIds(List.of(20L, 10L));
    }

    @Test
    void sinAplicacionesSoloBloqueaLaOrden() {
        when(lockPagos.lockProveedorPagos(2L)).thenReturn(List.of());

        adapter.bloquear(2L);

        verify(lockMovimientos, times(1)).lockProveedorMovimientosByIds(any());
    }
}
