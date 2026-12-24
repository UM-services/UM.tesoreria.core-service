package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.PagoAplicado;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ValorAplicado;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.model.Bancaria;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdFacturaUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.Valor;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProveedorMovimientoPagosGatewayAdapterTest {

    private final GetProveedorPagosByProveedorMovimientoIdFacturaUseCase pagos =
            mock(GetProveedorPagosByProveedorMovimientoIdFacturaUseCase.class);
    private final GetProveedorValoresByProveedorMovimientoIdUseCase proveedorValores =
            mock(GetProveedorValoresByProveedorMovimientoIdUseCase.class);
    private final GetValorMovimientosByIdInUseCase valorMovimientos =
            mock(GetValorMovimientosByIdInUseCase.class);
    private final GetValorByIdUseCase valorById = mock(GetValorByIdUseCase.class);
    private final GetBancariaByIdUseCase bancariaById = mock(GetBancariaByIdUseCase.class);

    private final ProveedorMovimientoPagosGatewayAdapter adapter = new ProveedorMovimientoPagosGatewayAdapter(
            pagos, proveedorValores, valorMovimientos, valorById, bancariaById);

    @Test
    void mapeaPagosYValoresConConceptoYBancaria() {
        when(pagos.getProveedorPagosByFactura(1L)).thenReturn(List.of(
                new ProveedorPago(7L, 10L, 1L, new BigDecimal("40"), OffsetDateTime.parse("2026-06-30T00:00:00Z"),
                        (byte) 1)));
        when(proveedorValores.getProveedorValores(10L)).thenReturn(List.of(
                new ProveedorValor(1L, 10L, 1, 9L)));
        when(valorMovimientos.getValorMovimientos(List.of(9L))).thenReturn(List.of(
                new ValorMovimiento(9L, 2, null, 1L, 5L, null, new BigDecimal("100"),
                        "Emitido", "Titular", "20-1", 0L, null, null, "")));
        when(valorById.getValorById(2)).thenReturn(Optional.of(
                new Valor(2, "Efectivo", "Caja", 0, 0, null, BigDecimal.ONE)));
        when(bancariaById.getBancariaById(5L)).thenReturn(Bancaria.builder()
                .bancariaId(5L).banco("Banco").numero("123").build());

        PagoAplicado pago = adapter.findPagosByFactura(1L).getFirst();
        assertThat(pago.getProveedorPagoId()).isEqualTo(7L);
        assertThat(pago.getProveedorMovimientoIdPago()).isEqualTo(10L);
        assertThat(pago.getImporteAplicado()).isEqualByComparingTo("40");

        ValorAplicado valor = adapter.findValoresByProveedorMovimientoId(10L).getFirst();
        assertThat(valor.getValorMovimientoId()).isEqualTo(9L);
        assertThat(valor.getConcepto()).isEqualTo("Efectivo");
        assertThat(valor.getBanco()).isEqualTo("Banco");
        assertThat(valor.getNumeroBancaria()).isEqualTo("123");
    }

}
