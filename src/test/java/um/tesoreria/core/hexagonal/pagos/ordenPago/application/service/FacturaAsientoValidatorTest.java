package um.tesoreria.core.hexagonal.pagos.ordenPago.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoEntrega;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoEntregaDetalle;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoFactura;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoCuentaMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoContableGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacturaAsientoValidatorTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.of(2026, 11, 19, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final BigDecimal PROVEEDOR = new BigDecimal("20101090099");
    private static final BigDecimal ARTICULO = new BigDecimal("40102980004");
    private static final BigDecimal UBICACION = new BigDecimal("40102510015");

    @Mock
    OrdenPagoContableGateway contableGateway;

    private FacturaAsientoValidator validator;

    @BeforeEach
    void setUp() {
        validator = new FacturaAsientoValidator(contableGateway);
    }

    @Test
    void aceptaFacturaConAsientoFacPropio() {
        lenient().when(contableGateway.existeAsiento(FECHA, 20)).thenReturn(true);
        when(contableGateway.findLineasAsiento(FECHA, 20)).thenReturn(List.of(
                linea(1L, PROVEEDOR, (byte) 0, "100.00", "Fac: 0002-00000056"),
                linea(2L, ARTICULO, (byte) 1, "100.00", "Fac: 0002-00000056")));

        assertThat(validator.esValida(factura(20))).isTrue();
    }

    @Test
    void rechazaPunteroAAsientoDeAsignacionDeCostos() {
        lenient().when(contableGateway.existeAsiento(FECHA, 58)).thenReturn(true);
        when(contableGateway.findLineasAsiento(FECHA, 58)).thenReturn(List.of(
                linea(1L, ARTICULO, (byte) 0, "100.00", "Factura C - 0002-00000240 - Asignación de Costos"),
                linea(2L, ARTICULO, (byte) 1, "100.00", "Factura C - 0002-00000240 - Asignación de Costos")));

        assertThat(validator.esValida(factura(58))).isFalse();
    }

    @Test
    void rechazaPunteroASinAsientoOInexistente() {
        when(contableGateway.existeAsiento(FECHA, 20)).thenReturn(false);

        assertThat(validator.esValida(factura(20))).isFalse();
    }

    @Test
    void aceptaEntregaConAsientoDeAsignacionPorElTotalDeSusDetalles() {
        lenient().when(contableGateway.existeAsiento(FECHA, 59)).thenReturn(true);
        when(contableGateway.findLineasAsiento(FECHA, 59)).thenReturn(List.of(
                linea(1L, ARTICULO, (byte) 0, "100.00", "Factura B - 0005-00238909 - Asignación de Costos"),
                linea(2L, UBICACION, (byte) 1, "100.00", "Factura B - 0005-00238909 - Asignación de Costos")));

        assertThat(validator.esValida(entrega(59))).isTrue();
    }

    @Test
    void rechazaEntregaCuyoPunteroEsUnAsientoManual() {
        lenient().when(contableGateway.existeAsiento(FECHA, 69)).thenReturn(true);
        when(contableGateway.findLineasAsiento(FECHA, 69)).thenReturn(List.of(
                linea(1L, new BigDecimal("10104010002"), (byte) 1, "100.00", "FCS : Informe de recaudación"),
                linea(2L, new BigDecimal("30101010004"), (byte) 0, "100.00", "FCS : Informe de recaudación")));

        assertThat(validator.esValida(entrega(69))).isFalse();
    }

    private ContextoFactura factura(Integer orden) {
        return new ContextoFactura(104503L, 5, (byte) 0, 3304, new BigDecimal("100.00"),
                PROVEEDOR, FECHA, orden, List.of());
    }

    private ContextoEntrega entrega(Integer orden) {
        return new ContextoEntrega(92764L, 4, (byte) 0, 827, FECHA, orden,
                List.of(new ContextoEntregaDetalle(19, 1L, new BigDecimal("100.00"),
                        ARTICULO, UBICACION, "Rectorado", "Monitoreo")));
    }

    private OrdenPagoCuentaMovimiento linea(Long id, BigDecimal cuenta, Byte debita, String importe, String concepto) {
        return OrdenPagoCuentaMovimiento.builder()
                .cuentaMovimientoId(id)
                .numeroCuenta(cuenta)
                .debita(debita)
                .importe(new BigDecimal(importe))
                .concepto(concepto)
                .proveedorMovimientoId(104503L)
                .build();
    }

}
