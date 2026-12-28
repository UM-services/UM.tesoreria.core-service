package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.model.OrdenPagoPreparado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.service.OrdenPagoPreparador;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoArticulo;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoFactura;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoValor;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoBancaria;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoComprobante;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoContexto;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoCuentaMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEjercicio;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFactura;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoProveedor;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResultado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoSolicitud;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoTipoValor;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoValor;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoContableGateway;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoReferenciaGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Paridad con {@code clsCtlCompras.savePago}: una reserva de asiento por valor, el comprobante de la
 * OP en las líneas de valor y el registro de pagos/cancelados por factura.
 */
@ExtendWith(MockitoExtension.class)
class CreateOrdenPagoUseCaseImplTest {

    private static final OffsetDateTime FECHA_OP = OffsetDateTime.of(2026, 11, 13, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime FECHA_FACTURA = OffsetDateTime.of(2026, 11, 10, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final BigDecimal TOTAL = new BigDecimal("555854.06");
    private static final BigDecimal IMPUESTO = new BigDecimal("4707.67");
    private static final BigDecimal TRANSFERENCIA = new BigDecimal("551146.39");
    private static final BigDecimal CUENTA_PROVEEDOR = new BigDecimal("20101090099");
    private static final BigDecimal CUENTA_ARTICULO = new BigDecimal("40102980004");
    private static final BigDecimal CUENTA_IMPUESTO = new BigDecimal("20101010009");
    private static final BigDecimal CUENTA_BANCO = new BigDecimal("10102040001");
    private static final Long OP_ID = 104249L;
    private static final Long FACTURA_ID = 104222L;
    private static final String VINCULO = "Pago 0015-00004086 - DOLTIN S.R.L. (30-12345678-9)";

    @Mock
    private OrdenPagoPreparador preparador;
    @Mock
    private OrdenPagoReferenciaGateway referenciaGateway;
    @Mock
    private OrdenPagoContableGateway contableGateway;

    private CreateOrdenPagoUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateOrdenPagoUseCaseImpl(preparador, referenciaGateway, contableGateway);
    }

    @Test
    void registraParidadSavePagoConUnAsientoPorValor() {
        OrdenPagoSolicitud solicitud = solicitud();
        preparar(solicitud, facturaContabilizada());

        when(referenciaGateway.createMovimiento(any())).thenAnswer(invocation -> {
            OrdenPagoMovimiento ordenPago = invocation.getArgument(0);
            ordenPago.setProveedorMovimientoId(OP_ID);
            return ordenPago;
        });
        when(contableGateway.reservarOrdenContable(FECHA_OP)).thenReturn(70, 71);
        when(referenciaGateway.findEjercicioByFecha(any(LocalDate.class))).thenReturn(Optional.of(ejercicio()));
        when(referenciaGateway.getValorById(6)).thenReturn(impuesto());
        when(referenciaGateway.getValorById(5)).thenReturn(transferencia());
        when(referenciaGateway.getBancariaById(8L)).thenReturn(bancaria());
        when(contableGateway.siguienteOrdenBanco(8L, FECHA_OP)).thenReturn(1L);
        when(referenciaGateway.existsTrazaContableByFactura(FACTURA_ID)).thenReturn(false);
        AtomicLong valorId = new AtomicLong(84023L);
        when(contableGateway.crearValorMovimiento(any())).thenAnswer(invocation -> {
            OrdenPagoValorMovimiento valorMovimiento = invocation.getArgument(0);
            valorMovimiento.setValorMovimientoId(valorId.getAndIncrement());
            return valorMovimiento;
        });

        OrdenPagoResultado resultado = useCase.create(solicitud);

        assertThat(resultado.proveedorMovimientoId()).isEqualTo(OP_ID);
        assertThat(resultado.prefijo()).isEqualTo(15);
        assertThat(resultado.numeroComprobante()).isEqualTo(4086L);
        assertThat(resultado.importe()).isEqualByComparingTo(TOTAL);
        assertThat(resultado.cancelado()).isEqualByComparingTo(TOTAL);
        assertThat(resultado.valorMovimientoIds()).containsExactly(84023L, 84024L);
        assertThat(resultado.asientos()).hasSize(2);

        verify(contableGateway, times(2)).reservarOrdenContable(FECHA_OP);

        ArgumentCaptor<Integer> ordenes = ArgumentCaptor.forClass(Integer.class);
        verify(contableGateway, times(2)).crearAsiento(eq(FECHA_OP), ordenes.capture(), eq(VINCULO));
        assertThat(ordenes.getAllValues()).containsExactly(70, 71);

        ArgumentCaptor<OrdenPagoCuentaMovimiento> lineas = ArgumentCaptor.forClass(OrdenPagoCuentaMovimiento.class);
        verify(contableGateway, times(4)).crearCuentaMovimiento(lineas.capture());
        assertThat(lineas.getAllValues()).extracting(OrdenPagoCuentaMovimiento::getComprobanteId).containsOnly(6);
        assertThat(lineas.getAllValues()).extracting(OrdenPagoCuentaMovimiento::getProveedorMovimientoId).containsOnly(OP_ID);
        assertThat(lineas.getAllValues()).extracting(OrdenPagoCuentaMovimiento::getItem).containsExactly(1, 2, 1, 2);
        assertThat(lineas.getAllValues().getFirst().getNumeroCuenta()).isEqualByComparingTo(CUENTA_PROVEEDOR);
        assertThat(lineas.getAllValues().getFirst().getDebita()).isEqualTo((byte) 1);
        assertThat(lineas.getAllValues().get(1).getNumeroCuenta()).isEqualByComparingTo(CUENTA_IMPUESTO);
        assertThat(lineas.getAllValues().get(1).getDebita()).isEqualTo((byte) 0);
        assertThat(lineas.getAllValues().get(3).getNumeroCuenta()).isEqualByComparingTo(CUENTA_BANCO);

        ArgumentCaptor<OrdenPagoValorMovimiento> valores = ArgumentCaptor.forClass(OrdenPagoValorMovimiento.class);
        verify(contableGateway, times(2)).crearValorMovimiento(valores.capture());
        assertThat(valores.getAllValues()).extracting(OrdenPagoValorMovimiento::getEstado).containsOnly("Emitido");
        assertThat(valores.getAllValues()).extracting(OrdenPagoValorMovimiento::getFechaContable).containsOnly(FECHA_OP);
        assertThat(valores.getAllValues()).extracting(OrdenPagoValorMovimiento::getOrdenContable).containsExactly(70, 71);

        verify(contableGateway).crearProveedorValor(OP_ID, 1, 84023L);
        verify(contableGateway).crearProveedorValor(OP_ID, 2, 84024L);

        verify(contableGateway).crearProveedorPago(eq(OP_ID), eq(FACTURA_ID),
                argThat(importe -> importe.compareTo(TOTAL) == 0), eq(FECHA_OP), eq((byte) 1));

        verify(referenciaGateway, times(2)).updateMovimientoCancelado(anyLong(), any(BigDecimal.class));
        verify(referenciaGateway, never()).updateMovimientoAsiento(anyLong(), any(), anyInt());
        verify(contableGateway, never()).actualizarAsientoEntrega(anyLong(), any(), anyInt());
    }

    @Test
    void completaElAsientoDeLaFacturaCuandoNoTieneOrdenContable() {
        OrdenPagoSolicitud solicitud = solicitud();
        preparar(solicitud, facturaSinAsiento());

        when(referenciaGateway.createMovimiento(any())).thenAnswer(invocation -> {
            OrdenPagoMovimiento ordenPago = invocation.getArgument(0);
            ordenPago.setProveedorMovimientoId(OP_ID);
            return ordenPago;
        });
        when(contableGateway.reservarOrdenContable(FECHA_OP)).thenReturn(70, 71, 72);
        when(referenciaGateway.findEjercicioByFecha(any(LocalDate.class))).thenReturn(Optional.of(ejercicio()));
        when(referenciaGateway.getValorById(6)).thenReturn(impuesto());
        when(referenciaGateway.getValorById(5)).thenReturn(transferencia());
        when(referenciaGateway.getBancariaById(8L)).thenReturn(bancaria());
        when(contableGateway.siguienteOrdenBanco(8L, FECHA_OP)).thenReturn(1L);
        when(referenciaGateway.existsTrazaContableByFactura(FACTURA_ID)).thenReturn(true);
        when(contableGateway.crearValorMovimiento(any())).thenAnswer(invocation -> invocation.getArgument(0));

        OrdenPagoResultado resultado = useCase.create(solicitud);

        assertThat(resultado.asientos()).hasSize(3);
        verify(contableGateway, times(3)).reservarOrdenContable(FECHA_OP);

        verify(referenciaGateway).updateMovimientoAsiento(FACTURA_ID, FECHA_OP, 72);
        verify(contableGateway).crearAsiento(eq(FECHA_OP), eq(70), eq(VINCULO));
        verify(contableGateway).crearAsiento(eq(FECHA_OP), eq(71), eq(VINCULO));
        verify(contableGateway).crearAsiento(eq(FECHA_OP), eq(72), eq(VINCULO));

        ArgumentCaptor<OrdenPagoCuentaMovimiento> lineas = ArgumentCaptor.forClass(OrdenPagoCuentaMovimiento.class);
        verify(contableGateway, times(6)).crearCuentaMovimiento(lineas.capture());
        assertThat(lineas.getAllValues().stream()
                .filter(linea -> Integer.valueOf(4).equals(linea.getComprobanteId()))
                .toList()).hasSize(2);
        assertThat(lineas.getAllValues().stream()
                .filter(linea -> FACTURA_ID.equals(linea.getProveedorMovimientoId()))
                .count()).isEqualTo(2);

        verify(contableGateway).crearProveedorPago(eq(OP_ID), eq(FACTURA_ID),
                argThat(importe -> importe.compareTo(TOTAL) == 0), eq(FECHA_OP), eq((byte) 0));
    }

    @Test
    void rechazaElAltaSiElPreparadorEncuentraErrores() {
        OrdenPagoSolicitud solicitud = solicitud();
        when(preparador.preparar(solicitud)).thenReturn(new OrdenPagoPreparado(
                proveedor(), comprobante(), ejercicio(), List.of(), List.of(), contexto(facturaContabilizada()),
                TOTAL, TOTAL, 15, 4086L, List.of("ERROR: Asiento NO CUADRA")));

        assertThatThrownBy(() -> useCase.create(solicitud))
                .isInstanceOf(OrdenPagoValidacionException.class)
                .hasMessageContaining("ERROR: Asiento NO CUADRA");

        verify(referenciaGateway, never()).createMovimiento(any());
        verify(contableGateway, never()).reservarOrdenContable(any());
    }

    @Test
    void bloqueaLasFacturasAntesDePreparar() {
        OrdenPagoSolicitud solicitud = solicitud();
        when(preparador.preparar(solicitud)).thenReturn(new OrdenPagoPreparado(
                proveedor(), comprobante(), ejercicio(), List.of(), List.of(), contexto(facturaContabilizada()),
                TOTAL, TOTAL, 15, 4086L, List.of("ERROR: Asiento NO CUADRA")));

        assertThatThrownBy(() -> useCase.create(solicitud)).isInstanceOf(OrdenPagoValidacionException.class);

        org.mockito.InOrder orden = org.mockito.Mockito.inOrder(referenciaGateway, preparador);
        orden.verify(referenciaGateway).bloquearMovimientos(List.of(FACTURA_ID));
        orden.verify(preparador).preparar(solicitud);
    }

    @Test
    void rechazaAntesDeEscribirSiLaFacturaPendienteDeAsientoNoCuadra() {
        OrdenPagoSolicitud solicitud = solicitud();
        ContextoFactura sinArticulos = new ContextoFactura(FACTURA_ID, 4, (byte) 0, 4484, TOTAL, CUENTA_PROVEEDOR,
                null, 0, List.of());
        preparar(solicitud, sinArticulos);

        assertThatThrownBy(() -> useCase.create(solicitud))
                .isInstanceOf(OrdenPagoValidacionException.class)
                .hasMessageContaining("Asiento NO CUADRA")
                .hasMessageContaining("factura");

        verify(referenciaGateway, never()).createMovimiento(any());
        verify(referenciaGateway, never()).updateMovimientoCancelado(any(), any());
        verify(referenciaGateway, never()).updateMovimientoAsiento(any(), any(), any());
        verify(contableGateway, never()).crearProveedorPago(any(), any(), any(), any(), any());
        verify(contableGateway, never()).crearAsiento(any(), any(), any());
        verify(contableGateway, never()).crearCuentaMovimiento(any());
        verify(contableGateway, never()).reservarOrdenContable(any());
    }

    private void preparar(OrdenPagoSolicitud solicitud, ContextoFactura factura) {
        when(preparador.preparar(solicitud)).thenReturn(new OrdenPagoPreparado(proveedor(), comprobante(), ejercicio(),
                List.of(proveedorMovimiento(factura.ordenContable())), List.of(new OrdenPagoFactura(FACTURA_ID, TOTAL)),
                contexto(factura), TOTAL, TOTAL, 15, 4086L, List.of()));
    }

    private OrdenPagoSolicitud solicitud() {
        return new OrdenPagoSolicitud(4484, 6, FECHA_OP, FECHA_OP, TOTAL,
                "Compra de insumos de limpieza - SRC.", (byte) 0, (byte) 0, null, null, false, null, null,
                List.of(new OrdenPagoFactura(FACTURA_ID, TOTAL)),
                List.of(new OrdenPagoValor(6, 2026111304L, FECHA_OP, null, IMPUESTO, null, "TITULAR", "20111111112", ""),
                        new OrdenPagoValor(5, 69557253L, FECHA_OP, null, TRANSFERENCIA, 8L, "TITULAR", "20111111112", "")));
    }

    private ContextoFactura facturaContabilizada() {
        return factura(FECHA_FACTURA, 20);
    }

    private ContextoFactura facturaSinAsiento() {
        return factura(null, 0);
    }

    private ContextoFactura factura(OffsetDateTime fechaContable, Integer ordenContable) {
        return new ContextoFactura(FACTURA_ID, 4, (byte) 0, 4484, TOTAL, CUENTA_PROVEEDOR, fechaContable,
                ordenContable, List.of(new ContextoArticulo(CUENTA_ARTICULO, TOTAL)));
    }

    private OrdenPagoContexto contexto(ContextoFactura factura) {
        return new OrdenPagoContexto(4484, 6, (byte) 1, CUENTA_PROVEEDOR, 15, 4086L, FECHA_OP, null,
                List.of(factura), List.of(),
                List.of(new ContextoValor(null, 6, IMPUESTO, FECHA_OP, null, null, CUENTA_IMPUESTO, 0),
                        new ContextoValor(null, 5, TRANSFERENCIA, FECHA_OP, null, null, CUENTA_BANCO, 1)));
    }

    private OrdenPagoProveedor proveedor() {
        return OrdenPagoProveedor.builder()
                .proveedorId(4484)
                .razonSocial("DOLTIN S.R.L.")
                .cuit("30-12345678-9")
                .numeroCuenta(CUENTA_PROVEEDOR)
                .build();
    }

    private OrdenPagoComprobante comprobante() {
        return OrdenPagoComprobante.builder()
                .comprobanteId(6)
                .descripcion("Orden de Pago")
                .ordenPago((byte) 1)
                .debita((byte) 1)
                .build();
    }

    private OrdenPagoEjercicio ejercicio() {
        return new OrdenPagoEjercicio(15, (byte) 0);
    }

    private OrdenPagoMovimiento proveedorMovimiento(Integer ordenContable) {
        return OrdenPagoMovimiento.builder()
                .proveedorMovimientoId(FACTURA_ID)
                .proveedorId(4484)
                .comprobanteId(4)
                .importe(TOTAL)
                .cancelado(BigDecimal.ZERO)
                .fechaContable(ordenContable != null && ordenContable > 0 ? FECHA_FACTURA : null)
                .ordenContable(ordenContable)
                .build();
    }

    private OrdenPagoTipoValor impuesto() {
        return new OrdenPagoTipoValor(6, "Impuesto a las Ganancias RECTORADO", "Tributo", CUENTA_IMPUESTO);
    }

    private OrdenPagoTipoValor transferencia() {
        return new OrdenPagoTipoValor(5, "Transferencia", "Transferencia", null);
    }

    private OrdenPagoBancaria bancaria() {
        return new OrdenPagoBancaria(8L, null, null, CUENTA_BANCO);
    }
}
