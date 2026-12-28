package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.model.OrdenPagoDirectaPreparado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.service.OrdenPagoDirectaPreparador;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoGasto;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoValor;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoBancaria;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoBancoMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoComprobante;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoCuentaMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDirectaContexto;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDirectaGasto;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDirectaSolicitud;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEjercicio;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResultado;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Paridad de {@code clsCtlCompras.saveDirecto}: reserva del encabezado, un asiento por valor,
 * gastos al debe con la obligación al haber, conn {@code comprobanteId = 1} y sin facturas.
 */
@ExtendWith(MockitoExtension.class)
class CreateOrdenPagoDirectaUseCaseImplTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.of(2026, 11, 21, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final Long ORDEN_PAGO_ID = 104454L;
    private static final Integer PREFIJO = 15;
    private static final Long NUMERO = 4170L;
    private static final BigDecimal CUENTA_OBLIGACION = new BigDecimal("20101090099");
    private static final BigDecimal CUENTA_GASTO = new BigDecimal("40102980004");
    private static final BigDecimal CUENTA_IMPUESTO = new BigDecimal("20101010009");
    private static final BigDecimal CUENTA_BANCO = new BigDecimal("10102040001");
    private static final BigDecimal TOTAL = new BigDecimal("100.00");
    private static final BigDecimal IMPUESTO = new BigDecimal("10.00");
    private static final BigDecimal TRANSFERENCIA = new BigDecimal("90.00");
    private static final Long IMPUESTO_ID = 84190L;
    private static final Long TRANSFERENCIA_ID = 84191L;

    @Mock
    private OrdenPagoDirectaPreparador preparador;
    @Mock
    private OrdenPagoReferenciaGateway referenciaGateway;
    @Mock
    private OrdenPagoContableGateway contableGateway;

    private CreateOrdenPagoDirectaUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateOrdenPagoDirectaUseCaseImpl(preparador, referenciaGateway, contableGateway);
    }

    @Test
    void registraElEncabezadoConGastosYUnAsientoPorValor() {
        when(preparador.preparar(any())).thenReturn(preparado());
        when(contableGateway.reservarOrdenContable(FECHA)).thenReturn(3, 4, 5);
        when(referenciaGateway.createMovimiento(any())).thenReturn(ordenPago());
        when(referenciaGateway.findEjercicioByFecha(LocalDate.of(2026, 11, 21)))
                .thenReturn(Optional.of(ejercicio()));
        when(referenciaGateway.getValorById(6)).thenReturn(impuesto());
        when(referenciaGateway.getValorById(5)).thenReturn(transferencia());
        when(contableGateway.crearValorMovimiento(any())).thenReturn(
                valorMovimiento(IMPUESTO_ID, 6, 4, IMPUESTO, null),
                valorMovimiento(TRANSFERENCIA_ID, 5, 5, TRANSFERENCIA, 8L));
        when(referenciaGateway.getBancariaById(8L)).thenReturn(bancaria());
        when(contableGateway.siguienteOrdenBanco(8L, FECHA)).thenReturn(2L);

        OrdenPagoResultado resultado = useCase.createDirecta(solicitud());

        assertThat(resultado.proveedorMovimientoId()).isEqualTo(ORDEN_PAGO_ID);
        assertThat(resultado.prefijo()).isEqualTo(PREFIJO);
        assertThat(resultado.numeroComprobante()).isEqualTo(NUMERO);

        // Orden de pago: sin proveedor, con asiento propio y el importe de los gastos.
        ArgumentCaptor<OrdenPagoMovimiento> ordenPago = ArgumentCaptor.forClass(OrdenPagoMovimiento.class);
        verify(referenciaGateway).createMovimiento(ordenPago.capture());
        assertThat(ordenPago.getValue().getProveedorId()).isNull();
        assertThat(ordenPago.getValue().getNombreBeneficiario()).isEqualTo("Smoke M4 OP directa");
        assertThat(ordenPago.getValue().getComprobanteId()).isEqualTo(6);
        assertThat(ordenPago.getValue().getPrefijo()).isEqualTo(PREFIJO);
        assertThat(ordenPago.getValue().getNumeroComprobante()).isEqualTo(NUMERO);
        assertThat(ordenPago.getValue().getFechaContable()).isEqualTo(FECHA);
        assertThat(ordenPago.getValue().getOrdenContable()).isEqualTo(3);
        assertThat(ordenPago.getValue().getImporte()).isEqualByComparingTo(TOTAL);
        assertThat(ordenPago.getValue().getCancelado()).isEqualByComparingTo(TOTAL);

        // Tres asientos: encabezado con "Asiento OP Directa" y uno por valor.
        verify(contableGateway).crearAsiento(FECHA, 3, "Asiento OP Directa");
        verify(contableGateway).crearAsiento(FECHA, 4, "Pago 0015-00004170");
        verify(contableGateway).crearAsiento(FECHA, 5, "Pago 0015-00004170");
        verify(contableGateway, times(3)).crearAsiento(any(), any(), any());

        // Seis líneas de asiento: gasto/obligación y las dos de cada valor, todas con comprobanteId 1.
        ArgumentCaptor<OrdenPagoCuentaMovimiento> lineas = ArgumentCaptor.forClass(OrdenPagoCuentaMovimiento.class);
        verify(contableGateway, times(6)).crearCuentaMovimiento(lineas.capture());
        assertThat(lineas.getAllValues())
                .extracting(OrdenPagoCuentaMovimiento::getOrdenContable, OrdenPagoCuentaMovimiento::getNumeroCuenta,
                        OrdenPagoCuentaMovimiento::getDebita, OrdenPagoCuentaMovimiento::getComprobanteId)
                .containsExactly(tuple(3, CUENTA_GASTO, (byte) 1, 1),
                        tuple(3, CUENTA_OBLIGACION, (byte) 0, 1),
                        tuple(4, CUENTA_OBLIGACION, (byte) 1, 1),
                        tuple(4, CUENTA_IMPUESTO, (byte) 0, 1),
                        tuple(5, CUENTA_OBLIGACION, (byte) 1, 1),
                        tuple(5, CUENTA_BANCO, (byte) 0, 1));
        assertThat(lineas.getAllValues())
                .allSatisfy(linea -> assertThat(linea.getProveedorMovimientoId()).isEqualTo(ORDEN_PAGO_ID));
        assertThat(lineas.getAllValues().get(0).getImporte()).isEqualByComparingTo(TOTAL);
        assertThat(lineas.getAllValues().get(2).getImporte()).isEqualByComparingTo(IMPUESTO);
        assertThat(lineas.getAllValues().get(4).getImporte()).isEqualByComparingTo(TRANSFERENCIA);

        // Valores con el asiento recién reservado y la orden incremental del comprobante.
        ArgumentCaptor<OrdenPagoValorMovimiento> valores = ArgumentCaptor.forClass(OrdenPagoValorMovimiento.class);
        verify(contableGateway, times(2)).crearValorMovimiento(valores.capture());
        assertThat(valores.getAllValues())
                .extracting(OrdenPagoValorMovimiento::getValorId, OrdenPagoValorMovimiento::getFechaContable,
                        OrdenPagoValorMovimiento::getOrdenContable, OrdenPagoValorMovimiento::getEstado)
                .containsExactly(tuple(6, FECHA, 4, "Emitido"), tuple(5, FECHA, 5, "Emitido"));

        verify(contableGateway).crearProveedorValor(ORDEN_PAGO_ID, 1, IMPUESTO_ID);
        verify(contableGateway).crearProveedorValor(ORDEN_PAGO_ID, 2, TRANSFERENCIA_ID);

        // Sólo la transferencia genera movimiento bancario.
        ArgumentCaptor<OrdenPagoBancoMovimiento> banco = ArgumentCaptor.forClass(OrdenPagoBancoMovimiento.class);
        verify(contableGateway).crearBancoMovimiento(banco.capture());
        assertThat(banco.getValue().bancariaId()).isEqualTo(8L);
        assertThat(banco.getValue().orden()).isEqualTo(2L);
        assertThat(banco.getValue().tipo()).isEqualTo("Transferencias");
        assertThat(banco.getValue().importe()).isEqualByComparingTo(TRANSFERENCIA);
        assertThat(banco.getValue().numeroCuenta()).isEqualByComparingTo(CUENTA_BANCO);
        assertThat(banco.getValue().ordenContable()).isEqualTo(5);
        assertThat(banco.getValue().valorMovimientoId()).isEqualTo(TRANSFERENCIA_ID);

        // La orden de pago directa no paga facturas.
        verify(referenciaGateway, never()).updateMovimientoCancelado(any(), any());
        verify(referenciaGateway, never()).updateMovimientoAsiento(any(), any(), any());
    }

    @Test
    void rechazaElAltaSiElPreparadorEncuentraErrores() {
        when(preparador.preparar(any())).thenReturn(preparadoConErrores());

        assertThatThrownBy(() -> useCase.createDirecta(solicitud()))
                .isInstanceOf(OrdenPagoValidacionException.class)
                .hasMessageContaining("ERROR: Diferencia entre VALORES y TOTAL");

        verifyNoInteractions(contableGateway, referenciaGateway);
    }

    private OrdenPagoDirectaSolicitud solicitud() {
        return new OrdenPagoDirectaSolicitud("Smoke M4 OP directa", FECHA, FECHA, TOTAL, "Smoke M4",
                (byte) 0, (byte) 0, null, null, false,
                List.of(new OrdenPagoDirectaGasto(CUENTA_GASTO, TOTAL)),
                List.of(new OrdenPagoValor(6, 1L, FECHA, null, IMPUESTO, null, "TITULAR", "20111111112", ""),
                        new OrdenPagoValor(5, 1L, FECHA, null, TRANSFERENCIA, 8L, "TITULAR", "20111111112", "")));
    }

    private OrdenPagoDirectaPreparado preparado() {
        return new OrdenPagoDirectaPreparado(comprobante(), ejercicio(), contexto(),
                TOTAL, TOTAL, PREFIJO, NUMERO, List.of());
    }

    private OrdenPagoDirectaPreparado preparadoConErrores() {
        return new OrdenPagoDirectaPreparado(comprobante(), ejercicio(), contexto(),
                TOTAL, TOTAL, PREFIJO, NUMERO, List.of("ERROR: Diferencia entre VALORES y TOTAL"));
    }

    private OrdenPagoDirectaContexto contexto() {
        return new OrdenPagoDirectaContexto(6, (byte) 1, PREFIJO, NUMERO, FECHA, null, 0, null,
                CUENTA_OBLIGACION, TOTAL,
                List.of(new ContextoGasto(CUENTA_GASTO, TOTAL)),
                List.of(new ContextoValor(null, 6, IMPUESTO, FECHA, null, null, CUENTA_IMPUESTO, 0),
                        new ContextoValor(null, 5, TRANSFERENCIA, FECHA, null, null, CUENTA_BANCO, 1)));
    }

    private OrdenPagoMovimiento ordenPago() {
        return OrdenPagoMovimiento.builder()
                .proveedorMovimientoId(ORDEN_PAGO_ID)
                .nombreBeneficiario("Smoke M4 OP directa")
                .comprobanteId(6)
                .prefijo(PREFIJO)
                .numeroComprobante(NUMERO)
                .importe(TOTAL)
                .cancelado(BigDecimal.ZERO)
                .fechaContable(FECHA)
                .ordenContable(3)
                .build();
    }

    private OrdenPagoValorMovimiento valorMovimiento(Long id, Integer valorId, Integer orden, BigDecimal importe,
                                                     Long bancariaIdOrigen) {
        return OrdenPagoValorMovimiento.builder()
                .valorMovimientoId(id)
                .valorId(valorId)
                .fechaEmision(FECHA)
                .numero(1L)
                .bancariaIdOrigen(bancariaIdOrigen)
                .importe(importe)
                .estado("Emitido")
                .nombreTitular("TITULAR")
                .cuitTitular("20111111112")
                .reemplazo(0L)
                .fechaContable(FECHA)
                .ordenContable(orden)
                .letras("")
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
