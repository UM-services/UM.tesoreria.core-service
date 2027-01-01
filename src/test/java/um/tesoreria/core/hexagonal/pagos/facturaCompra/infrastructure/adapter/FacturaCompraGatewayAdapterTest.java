package um.tesoreria.core.hexagonal.pagos.facturaCompra.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.CreateProveedorArticuloFacturaUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticulosByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.CreateProveedorMovimientoFacturaUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.FindProveedorMovimientoByComprobanteUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.CuentaMovimientoFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorMovimientoFacturaCommand;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacturaCompraGatewayAdapterTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 19, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock GetProveedorByIdUseCase getProveedorByIdUseCase;
    @Mock GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    @Mock GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    @Mock FindProveedorMovimientoByComprobanteUseCase findProveedorMovimientoByComprobanteUseCase;
    @Mock CreateProveedorMovimientoFacturaUseCase createProveedorMovimientoFacturaUseCase;
    @Mock GetProveedorArticulosByProveedorMovimientoIdUseCase getProveedorArticulosByProveedorMovimientoIdUseCase;
    @Mock CreateProveedorArticuloFacturaUseCase createProveedorArticuloFacturaUseCase;
    @Mock GetArticuloByIdUseCase getArticuloByIdUseCase;
    @Mock ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    @Mock AsientoHeaderUseCase asientoHeaderUseCase;
    @Mock CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    @Mock FindAllByAsientoUseCase findAllByAsientoUseCase;
    @Mock GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;

    @InjectMocks FacturaCompraGatewayAdapter adapter;

    @Test
    void creaLaCabeceraContableYElMovimientoConLosParametrosEsperados() {
        adapter.createAsientoHeader(FECHA, 10, "Factura de Compra 0001-00000001");
        verify(asientoHeaderUseCase).create(FECHA, 10, "Factura de Compra 0001-00000001", null);

        when(createProveedorMovimientoFacturaUseCase.create(
                new CreateProveedorMovimientoFacturaUseCase.Request(1, "Proveedor", 4, FECHA, FECHA,
                        1, 1L, new BigDecimal("100"), BigDecimal.ZERO, new BigDecimal("100"),
                        new BigDecimal("100"), BigDecimal.ZERO, FECHA, 10, "Compra", (byte) 0,
                        (byte) 0, null)))
                .thenReturn(um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento
                        .builder().proveedorMovimientoId(100L).proveedorId(1).nombreBeneficiario("Proveedor")
                        .comprobanteId(4).prefijo(1).numeroComprobante(1L).fechaComprobante(FECHA)
                        .fechaVencimiento(FECHA).neto(new BigDecimal("100")).importe(new BigDecimal("100"))
                        .concepto("Compra").fechaContable(FECHA).ordenContable(10).build());
        var command = new ProveedorMovimientoFacturaCommand(1, "Proveedor", 4, FECHA, FECHA, 1, 1L,
                new BigDecimal("100"), BigDecimal.ZERO, new BigDecimal("100"), new BigDecimal("100"),
                BigDecimal.ZERO, FECHA, 10, "Compra", (byte) 0, (byte) 0, null);

        var result = adapter.createMovimiento(command);

        assertThat(result.proveedorMovimientoId()).isEqualTo(100L);
        assertThat(result.ordenContable()).isEqualTo(10);
        verify(createProveedorMovimientoFacturaUseCase).create(
                new CreateProveedorMovimientoFacturaUseCase.Request(1, "Proveedor", 4, FECHA, FECHA,
                        1, 1L, new BigDecimal("100"), BigDecimal.ZERO, new BigDecimal("100"),
                        new BigDecimal("100"), BigDecimal.ZERO, FECHA, 10, "Compra", (byte) 0,
                        (byte) 0, null));
    }

    @Test
    void creaLaLineaDeCuentaMovimientoConLosNueveCamposYRecuperaElNombreDeCuenta() {
        when(createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(
                FECHA, 10, 1, new BigDecimal("20101090099"), (byte) 1, 4, "Fac: 0001-00000001",
                new BigDecimal("100"), null, null, null, 100L, null, null, null))
                .thenReturn(CuentaMovimiento.builder().cuentaMovimientoId(7L).fechaContable(FECHA)
                        .ordenContable(10).item(1).numeroCuenta(new BigDecimal("20101090099")).debita((byte) 1)
                        .comprobanteId(4).concepto("Fac: 0001-00000001").importe(new BigDecimal("100"))
                        .proveedorMovimientoId(100L).build());
        var linea = new CuentaMovimientoFactura(null, FECHA, 10, 1, new BigDecimal("20101090099"), (byte) 1,
                4, "Fac: 0001-00000001", new BigDecimal("100"), 100L, null);

        var result = adapter.createCuentaMovimiento(linea);

        assertThat(result.cuentaMovimientoId()).isEqualTo(7L);
        assertThat(result.numeroCuenta()).isEqualByComparingTo("20101090099");
        assertThat(result.proveedorMovimientoId()).isEqualTo(100L);
    }

    @Test
    void buscaLosNombresDeLasCuentasYLosMovimientosDelAsiento() {
        when(getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(List.of(new BigDecimal("1"),
                new BigDecimal("2")))).thenReturn(List.of(
                Cuenta.builder().numeroCuenta(new BigDecimal("1")).nombre("Caja").build(),
                Cuenta.builder().numeroCuenta(new BigDecimal("2")).nombre(null).build()));
        when(findAllByAsientoUseCase.findAllByAsiento(FECHA, 10, 0, 2)).thenReturn(List.of(
                CuentaMovimiento.builder().cuentaMovimientoId(1L).numeroCuenta(new BigDecimal("1"))
                        .debita((byte) 1).importe(new BigDecimal("100")).comprobanteId(4).build()));

        var nombres = adapter.findCuentaNombres(List.of(new BigDecimal("1"), new BigDecimal("2")));
        var lineas = adapter.findCuentaMovimientosByAsiento(FECHA, 10, 0, 2);

        assertThat(nombres).isEqualTo(Map.of(new BigDecimal("1"), "Caja", new BigDecimal("2"), ""));
        assertThat(lineas).hasSize(1);
        assertThat(lineas.get(0).numeroCuenta()).isEqualByComparingTo("1");
    }
}
