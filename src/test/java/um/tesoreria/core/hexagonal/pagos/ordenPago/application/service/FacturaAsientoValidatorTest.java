package um.tesoreria.core.hexagonal.pagos.ordenPago.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.asiento.application.exception.AsientoException;
import um.tesoreria.core.hexagonal.contable.asiento.application.service.AsientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoEntrega;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoEntregaDetalle;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoFactura;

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

    @Mock AsientoService asientoService;
    @Mock CuentaMovimientoService cuentaMovimientoService;

    private FacturaAsientoValidator validator;

    @BeforeEach
    void setUp() {
        validator = new FacturaAsientoValidator(asientoService, cuentaMovimientoService);
    }

    @Test
    void aceptaFacturaConAsientoFacPropio() {
        lenient().when(asientoService.findByAsiento(FECHA, 20)).thenReturn(null);
        when(cuentaMovimientoService.findAllByAsiento(FECHA, 20, 0, 2)).thenReturn(List.of(
                linea(1L, PROVEEDOR, (byte) 0, "100.00", "Fac: 0002-00000056"),
                linea(2L, ARTICULO, (byte) 1, "100.00", "Fac: 0002-00000056")));

        assertThat(validator.esValida(factura(20))).isTrue();
    }

    @Test
    void rechazaPunteroAAsientoDeAsignacionDeCostos() {
        lenient().when(asientoService.findByAsiento(FECHA, 58)).thenReturn(null);
        when(cuentaMovimientoService.findAllByAsiento(FECHA, 58, 0, 2)).thenReturn(List.of(
                linea(1L, ARTICULO, (byte) 0, "100.00", "Factura C - 0002-00000240 - Asignación de Costos"),
                linea(2L, ARTICULO, (byte) 1, "100.00", "Factura C - 0002-00000240 - Asignación de Costos")));

        assertThat(validator.esValida(factura(58))).isFalse();
    }

    @Test
    void rechazaPunteroASinAsientoOInexistente() {
        when(asientoService.findByAsiento(FECHA, 20)).thenThrow(new AsientoException(FECHA, 20));

        assertThat(validator.esValida(factura(20))).isFalse();
    }

    @Test
    void aceptaEntregaConAsientoDeAsignacionPorElTotalDeSusDetalles() {
        lenient().when(asientoService.findByAsiento(FECHA, 59)).thenReturn(null);
        when(cuentaMovimientoService.findAllByAsiento(FECHA, 59, 0, 2)).thenReturn(List.of(
                linea(1L, ARTICULO, (byte) 0, "100.00", "Factura B - 0005-00238909 - Asignación de Costos"),
                linea(2L, UBICACION, (byte) 1, "100.00", "Factura B - 0005-00238909 - Asignación de Costos")));

        assertThat(validator.esValida(entrega(59))).isTrue();
    }

    @Test
    void rechazaEntregaCuyoPunteroEsUnAsientoManual() {
        lenient().when(asientoService.findByAsiento(FECHA, 69)).thenReturn(null);
        when(cuentaMovimientoService.findAllByAsiento(FECHA, 69, 0, 2)).thenReturn(List.of(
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

    private CuentaMovimiento linea(Long id, BigDecimal cuenta, Byte debita, String importe, String concepto) {
        return CuentaMovimiento.builder()
                .cuentaMovimientoId(id)
                .numeroCuenta(cuenta)
                .debita(debita)
                .importe(new BigDecimal(importe))
                .concepto(concepto)
                .proveedorMovimientoId(104503L)
                .build();
    }

}
