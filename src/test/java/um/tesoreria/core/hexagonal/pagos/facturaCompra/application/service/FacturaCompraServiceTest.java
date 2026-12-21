package um.tesoreria.core.hexagonal.pagos.facturaCompra.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.application.exception.FacturaCompraException;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ArticuloFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ComprobanteFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.CuentaMovimientoFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompra;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompraArticulo;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompraDetalle;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompraResultado;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorArticuloFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorMovimientoFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorMovimientoFacturaCommand;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.ports.out.FacturaCompraGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacturaCompraServiceTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 19, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final Long ARTICULO_ID = 10L;

    @Mock
    private FacturaCompraGateway gateway;

    private FacturaCompraService service;

    @BeforeEach
    void preparar() {
        service = new FacturaCompraService(gateway);
        lenient().when(gateway.createCuentaMovimiento(any()))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
        lenient().when(gateway.findCuentaNombres(any())).thenReturn(Map.of());
    }

    private ProveedorFactura proveedor() {
        return new ProveedorFactura(1, "Proveedor Test", new BigDecimal("20101090099"));
    }

    private ComprobanteFactura comprobante(byte debita) {
        return new ComprobanteFactura(4, "Factura B", debita);
    }

    private ArticuloFactura articulo() {
        return new ArticuloFactura(ARTICULO_ID, "Artículo Test", new BigDecimal("30101020002"), (byte) 0);
    }

    private FacturaCompra factura(BigDecimal total, BigDecimal precioFinal) {
        return new FacturaCompra(1, 4, 1, 1L, FECHA, FECHA,
                total, total, "Compra de insumos", null,
                List.of(new FacturaCompraArticulo(ARTICULO_ID, "Insumos",
                        BigDecimal.ONE, precioFinal, precioFinal)));
    }

    private void prepararAlta() {
        when(gateway.findProveedor(1)).thenReturn(Optional.of(proveedor()));
        when(gateway.findComprobante(4)).thenReturn(Optional.of(comprobante((byte) 1)));
        when(gateway.findMovimientoByComprobante(1, 4, 1, 1L)).thenReturn(Optional.empty());
        when(gateway.reservarOrdenContable(FECHA)).thenReturn(10);
        when(gateway.createMovimiento(any())).thenAnswer(invocacion -> {
            ProveedorMovimientoFacturaCommand command = invocacion.getArgument(0);
            return new ProveedorMovimientoFactura(
                    100L,
                    command.proveedorId(),
                    command.nombreBeneficiario(),
                    command.comprobanteId(),
                    command.prefijo(),
                    command.numeroComprobante(),
                    command.fechaComprobante(),
                    command.fechaVencimiento(),
                    command.neto(),
                    command.importe(),
                    command.concepto(),
                    command.geograficaId(),
                    command.fechaContable(),
                    command.ordenContable());
        });
        when(gateway.findArticulo(ARTICULO_ID)).thenReturn(Optional.of(articulo()));
    }

    @Test
    void registraFacturaConAsientoYArticulos() {
        prepararAlta();

        FacturaCompraResultado resultado = service.registrar(factura(new BigDecimal("100.00"),
                new BigDecimal("100.00")));

        assertThat(resultado.proveedorMovimientoId()).isEqualTo(100L);
        assertThat(resultado.ordenContable()).isEqualTo(10);
        assertThat(resultado.vinculo()).isEqualTo("Factura de Compra 0001-00000001");
        assertThat(resultado.totalDebe()).isEqualByComparingTo("100.00");
        assertThat(resultado.totalHaber()).isEqualByComparingTo("100.00");
        assertThat(resultado.cuadra()).isTrue();
        assertThat(resultado.lineas()).hasSize(2);
        verify(gateway).createAsientoHeader(FECHA, 10, "Factura de Compra 0001-00000001");

        ArgumentCaptor<CuentaMovimientoFactura> lineas = ArgumentCaptor.forClass(CuentaMovimientoFactura.class);
        verify(gateway, times(2)).createCuentaMovimiento(lineas.capture());
        assertThat(lineas.getAllValues()).allSatisfy(linea ->
                assertThat(linea.proveedorMovimientoId()).isEqualTo(100L));

        ArgumentCaptor<ProveedorArticuloFactura> articulo = ArgumentCaptor.forClass(ProveedorArticuloFactura.class);
        verify(gateway).saveArticulo(articulo.capture());
        assertThat(articulo.getValue().proveedorMovimientoId()).isEqualTo(100L);
        assertThat(articulo.getValue().orden()).isEqualTo(1);
        assertThat(articulo.getValue().precioUnitario()).isEqualByComparingTo("-100.00");
        assertThat(articulo.getValue().precioFinal()).isEqualByComparingTo("-100.00");
    }

    @Test
    void rechazaSiLaSumaDeArticulosNoCoincideConElTotal() {
        assertThatThrownBy(() -> service.registrar(factura(new BigDecimal("100.00"),
                new BigDecimal("90.00"))))
                .isInstanceOf(FacturaCompraException.class)
                .hasMessageContaining("no coincide");

        verify(gateway, never()).createMovimiento(any());
        verify(gateway, never()).createAsientoHeader(any(), any(), any());
    }

    @Test
    void rechazaFacturaDuplicada() {
        when(gateway.findProveedor(1)).thenReturn(Optional.of(proveedor()));
        when(gateway.findComprobante(4)).thenReturn(Optional.of(comprobante((byte) 1)));
        when(gateway.findMovimientoByComprobante(1, 4, 1, 1L))
                .thenReturn(Optional.of(new ProveedorMovimientoFactura(99L, 1, "Proveedor Test", 4, 1, 1L,
                        FECHA, FECHA, BigDecimal.ONE, BigDecimal.ONE, "x", null, FECHA, 1)));

        assertThatThrownBy(() -> service.registrar(factura(new BigDecimal("100.00"),
                new BigDecimal("100.00"))))
                .isInstanceOf(FacturaCompraException.class)
                .hasMessageContaining("ya existe");

        verify(gateway, never()).createMovimiento(any());
        verify(gateway, never()).createAsientoHeader(any(), any(), any());
    }

    @Test
    void consultaDetalleConArticulosYLineas() {
        ProveedorMovimientoFactura movimiento = new ProveedorMovimientoFactura(
                100L, 1, "Proveedor Test", 4, 1, 1L, FECHA, FECHA, new BigDecimal("-100.00"),
                new BigDecimal("-100.00"), "Compra", null, FECHA, 10);
        when(gateway.findMovimientoById(100L)).thenReturn(Optional.of(movimiento));
        when(gateway.findArticulos(100L)).thenReturn(List.of(new ProveedorArticuloFactura(
                null, 100L, 1, ARTICULO_ID, BigDecimal.ONE, "Insumos", new BigDecimal("-100.00"),
                new BigDecimal("-100.00"), BigDecimal.ZERO, BigDecimal.ZERO, null)));
        when(gateway.findComprobante(4)).thenReturn(Optional.of(comprobante((byte) 1)));
        when(gateway.findArticulo(ARTICULO_ID)).thenReturn(Optional.of(articulo()));
        when(gateway.findCuentaMovimientosByAsiento(FECHA, 10, 0, 2)).thenReturn(List.of(
                new CuentaMovimientoFactura(null, FECHA, 10, 1, new BigDecimal("20101090099"), (byte) 1,
                        4, "Fac: 0001-00000001", new BigDecimal("100.00"), 100L, null),
                new CuentaMovimientoFactura(null, FECHA, 10, 2, new BigDecimal("30101020002"), (byte) 0,
                        4, "Fac: 0001-00000001", new BigDecimal("100.00"), 100L, "Cuenta Artículo")));
        when(gateway.findCuentaNombres(List.of(new BigDecimal("20101090099"), new BigDecimal("30101020002"))))
                .thenReturn(Map.of(new BigDecimal("20101090099"), "Cuenta Proveedor",
                        new BigDecimal("30101020002"), "Cuenta Artículo"));

        FacturaCompraDetalle detalle = service.consultar(100L);

        assertThat(detalle.proveedorMovimientoId()).isEqualTo(100L);
        assertThat(detalle.comprobanteDescripcion()).isEqualTo("Factura B");
        assertThat(detalle.articulos()).hasSize(1);
        assertThat(detalle.articulos().get(0).articuloNombre()).isEqualTo("Artículo Test");
        assertThat(detalle.lineas()).hasSize(2);
        assertThat(detalle.lineas().get(0).nombreCuenta()).isEqualTo("Cuenta Proveedor");
        assertThat(detalle.lineas().get(1).nombreCuenta()).isEqualTo("Cuenta Artículo");
    }

    @Test
    void consultaPorComprobanteConLaClaveDeUnicidad() {
        ProveedorMovimientoFactura movimiento = new ProveedorMovimientoFactura(
                101L, 1, "Proveedor Test", 4, 1, 1L, FECHA, FECHA, new BigDecimal("100.00"),
                new BigDecimal("100.00"), "Compra", null, null, null);
        when(gateway.findMovimientoByComprobante(1, 4, 1, 1L)).thenReturn(Optional.of(movimiento));
        when(gateway.findArticulos(101L)).thenReturn(List.of());
        when(gateway.findComprobante(4)).thenReturn(Optional.of(comprobante((byte) 1)));

        FacturaCompraDetalle detalle = service.consultarPorComprobante(1, 4, 1, 1L);

        assertThat(detalle.proveedorMovimientoId()).isEqualTo(101L);
        assertThat(detalle.prefijo()).isEqualTo(1);
        assertThat(detalle.numeroComprobante()).isEqualTo(1L);
        assertThat(detalle.articulos()).isEmpty();
    }

    @Test
    void consultaPorComprobanteInexistenteDevuelveNotFound() {
        when(gateway.findMovimientoByComprobante(1, 4, 1, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consultarPorComprobante(1, 4, 1, 1L))
                .isInstanceOf(FacturaCompraException.class)
                .hasMessageContaining("No existe la factura");
    }

    @Test
    void existeDelegaEnLaClaveDeUnicidad() {
        when(gateway.findMovimientoByComprobante(1, 4, 1, 1L))
                .thenReturn(Optional.of(new ProveedorMovimientoFactura(99L, 1, "Proveedor Test", 4, 1, 1L,
                        FECHA, FECHA, BigDecimal.ONE, BigDecimal.ONE, "x", null, FECHA, 1)));

        assertThat(service.existe(1, 4, 1, 1L)).isTrue();
    }

    @Test
    void elRegistroEsTransaccional() throws NoSuchMethodException {
        var method = FacturaCompraService.class.getMethod("registrar", FacturaCompra.class);

        assertThat(method.getAnnotation(Transactional.class)).isNotNull();
    }
}
