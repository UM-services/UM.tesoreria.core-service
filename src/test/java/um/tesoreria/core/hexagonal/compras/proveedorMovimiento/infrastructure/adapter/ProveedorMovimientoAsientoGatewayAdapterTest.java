package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.MovimientoAsientoCuenta;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaVinculada;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByProveedorMovimientoIdUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProveedorMovimientoAsientoGatewayAdapterTest {

    private final FindAllByProveedorMovimientoIdUseCase porMovimiento =
            mock(FindAllByProveedorMovimientoIdUseCase.class);
    private final FindAllByAsientoUseCase porAsiento = mock(FindAllByAsientoUseCase.class);

    private final ProveedorMovimientoAsientoGatewayAdapter adapter =
            new ProveedorMovimientoAsientoGatewayAdapter(porMovimiento, porAsiento);

    @Test
    void mapeaNumeroCuentaNombreDebitaEImporte() {
        OffsetDateTime fecha = OffsetDateTime.parse("2026-10-08T00:00:00Z");
        when(porMovimiento.findAllByProveedorMovimientoId(20L)).thenReturn(List.of(
                CuentaMovimiento.builder()
                        .numeroCuenta(new BigDecimal("11111"))
                        .debita((byte) 1)
                        .importe(new BigDecimal("100"))
                        .cuenta(CuentaVinculada.builder().nombre("Caja").build())
                        .build()));
        when(porAsiento.findAllByAsiento(fecha, 5, 0, 2)).thenReturn(List.of(
                CuentaMovimiento.builder()
                        .numeroCuenta(new BigDecimal("22222"))
                        .debita((byte) 0)
                        .importe(new BigDecimal("50"))
                        .build()));

        List<MovimientoAsientoCuenta> porMov = adapter.findMovimientosByProveedorMovimientoId(20L);
        assertThat(porMov).singleElement().satisfies(m -> {
            assertThat(m.getNumeroCuenta()).isEqualByComparingTo("11111");
            assertThat(m.getCuentaNombre()).isEqualTo("Caja");
            assertThat(m.getDebita()).isEqualTo((byte) 1);
            assertThat(m.getImporte()).isEqualByComparingTo("100");
        });
        List<MovimientoAsientoCuenta> porAs = adapter.findMovimientosByAsiento(fecha, 5, 0, 2);
        assertThat(porAs).singleElement().satisfies(m -> {
            assertThat(m.getCuentaNombre()).isNull();
            assertThat(m.getDebita()).isEqualTo((byte) 0);
        });
    }

}
