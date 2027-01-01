package um.tesoreria.core.hexagonal.compras.compra.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.AsientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.BancoMovimientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ComprobanteData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.LineaAsiento;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.MovimientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ValorData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ValorMovimientoData;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompraServiceAddValoresBancariaTest {

    static final BigDecimal CUENTA_BANCARIA = new BigDecimal("11101010001");
    static final OffsetDateTime FECHA = OffsetDateTime.parse("2026-10-23T00:00:00Z");

    @Mock
    CompraGateway gateway;

    ValorMovimientoData valorMovimiento() {
        return new ValorMovimientoData(null, 3, FECHA, 77L, 8L, null,
                new BigDecimal("1500.00"), "Emitido", "", "", 0L, null, null, "", null, null);
    }

    void preparar(BigDecimal cuentaBancaria) {
        when(gateway.findLastProveedorValorByMovimiento(1L)).thenReturn(Optional.empty());
        when(gateway.findMovimiento(1L)).thenReturn(Optional.of(new MovimientoData(1L, null, null,
                1, 2L, new BigDecimal("1500.00"), BigDecimal.ZERO, FECHA, null, null, null,
                new ComprobanteData(9, "Factura", (byte) 0, (byte) 0), null)));
        when(gateway.nextAsiento(FECHA)).thenReturn(new AsientoData(FECHA, 4));
        org.mockito.Mockito.lenient().when(gateway.findValor(3)).thenReturn(Optional.of(
                new ValorData(3, "Cheque", "Cheque", null)));
        when(gateway.findBancariaNumeroCuenta(8L)).thenReturn(cuentaBancaria);
        org.mockito.Mockito.lenient().when(gateway.createValorMovimiento(any())).thenAnswer(inv -> {
            ValorMovimientoData v = inv.getArgument(0);
            return new ValorMovimientoData(50L, v.valorId(), v.fechaEmision(), v.numero(),
                    v.bancariaIdOrigen(), v.fechaEfectivizacion(), v.importe(), v.estado(),
                    v.nombreTitular(), v.cuitTitular(), v.reemplazo(), v.fechaContable(),
                    v.ordenContable(), v.letras(), v.fechaContableAnulacion(),
                    v.ordenContableAnulacion());
        });
        org.mockito.Mockito.lenient().when(gateway.nextBancoMovimientoOrden(8L, FECHA)).thenReturn(1L);
        org.mockito.Mockito.lenient().when(gateway.createBancoMovimiento(any())).thenReturn(1L);
    }

    @Test
    void pagarConUnaCuentaBancariaImputaElAsientoASuCuentaContableYRegistraElLibroBanco() {
        preparar(CUENTA_BANCARIA);
        CompraService compra = new CompraService(gateway);

        compra.addValores(1L, List.of(valorMovimiento()));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<LineaAsiento>> asiento = ArgumentCaptor.forClass(List.class);
        verify(gateway).saveAsiento(eq(FECHA), eq(4), eq(1L), anyString(), asiento.capture());
        assertThat(asiento.getValue()).extracting(LineaAsiento::numeroCuenta).contains(CUENTA_BANCARIA);
        ArgumentCaptor<BancoMovimientoData> libro = ArgumentCaptor.forClass(BancoMovimientoData.class);
        verify(gateway).createBancoMovimiento(libro.capture());
        assertThat(libro.getValue().numeroCuenta()).isEqualByComparingTo(CUENTA_BANCARIA);
        assertThat(libro.getValue().tipo()).isEqualTo("Cheque");
    }

    @Test
    void unaCuentaBancariaSinCuentaContableRompeElPagoConNullPointerPorEsoLaApiLaExige() {
        preparar(null);
        CompraService compra = new CompraService(gateway);
        List<ValorMovimientoData> valores = List.of(valorMovimiento());
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> compra.addValores(1L, valores))
                .isInstanceOf(NullPointerException.class);
    }
}
