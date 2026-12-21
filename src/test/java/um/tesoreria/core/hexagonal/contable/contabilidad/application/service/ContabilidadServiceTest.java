package um.tesoreria.core.hexagonal.contable.contabilidad.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.contabilidad.application.exception.ContableException;
import um.tesoreria.core.hexagonal.contable.contabilidad.application.exception.EjercicioBloqueadoException;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.AsientoContable;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.CuentaMovimientoData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EjercicioContable;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EntregaData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EntregaDetalleData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.ProveedorArticuloData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.ProveedorMovimientoData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.ports.out.ContabilidadGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContabilidadServiceTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.of(2026, 6, 30, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock
    private ContabilidadGateway gateway;
    @InjectMocks
    private ContabilidadService service;

    @Test
    void verifyEjercicioRechazaFechasFueraDelEjercicio() {
        var ejercicio = ejercicio((byte) 0);
        when(gateway.findEjercicioByFecha(LocalDate.of(2026, 6, 30))).thenReturn(Optional.of(ejercicio));

        assertThat(service.verifyEjercicio(FECHA, FECHA)).isSameAs(ejercicio);
        assertThat(service.verifyEjercicio(FECHA.minusYears(1), FECHA)).isNull();
        assertThat(service.verifyEjercicio(FECHA, FECHA.plusYears(2))).isNull();
    }

    @Test
    void deleteAsientoConEjercicioBloqueadoDevuelveFalseYNoBorra() {
        when(gateway.findEjercicioByFecha(LocalDate.of(2026, 6, 30)))
                .thenReturn(Optional.of(ejercicio((byte) 1)));

        assertThat(service.deleteAsiento(FECHA, 5)).isFalse();
        verify(gateway, never()).deleteCuentaMovimientoAsiento(any(), any());
        verify(gateway, never()).deleteAsiento(any(), any());
    }

    @Test
    void deleteAsientoConEjercicioAbiertoBorraLineasYCabecera() {
        when(gateway.findEjercicioByFecha(LocalDate.of(2026, 6, 30)))
                .thenReturn(Optional.of(ejercicio((byte) 0)));

        assertThat(service.deleteAsiento(FECHA, 5)).isTrue();
        verify(gateway).deleteCuentaMovimientoAsiento(FECHA, 5);
        verify(gateway).deleteAsiento(FECHA, 5);
    }

    @Test
    void saveAsientoCreaCabeceraYAsignaItemYProveedorMovimiento() {
        when(gateway.findEjercicioByFecha(LocalDate.of(2026, 6, 30)))
                .thenReturn(Optional.of(ejercicio((byte) 0)));
        var linea = CuentaMovimientoData.builder().numeroCuenta(new BigDecimal("11010100001"))
                .debita((byte) 1).importe(BigDecimal.TEN).build();

        service.saveAsiento(FECHA, 7, 99L, "Factura", List.of(linea));

        verify(gateway).createAsiento(FECHA, 7, "Factura", null);
        assertThat(linea.getItem()).isEqualTo(1);
        assertThat(linea.getFechaContable()).isEqualTo(FECHA);
        assertThat(linea.getOrdenContable()).isEqualTo(7);
        assertThat(linea.getProveedorMovimientoId()).isEqualTo(99L);
        verify(gateway).createCuentaMovimiento(linea);
    }

    @Test
    void saveAsientoConEjercicioBloqueadoLanzaExcepcion() {
        when(gateway.findEjercicioByFecha(LocalDate.of(2026, 6, 30)))
                .thenReturn(Optional.of(ejercicio((byte) 1)));

        assertThatThrownBy(() -> service.saveAsiento(FECHA, 7, null, "Factura", List.of()))
                .isInstanceOf(EjercicioBloqueadoException.class);
        verify(gateway, never()).createAsiento(any(), any(), any(), any());
    }

    @Test
    void contraAsientoReservaOrdenMarcaContraYEspejaLineas() {
        OffsetDateTime fechaContra = FECHA.plusDays(1);
        var original = CuentaMovimientoData.builder().cuentaMovimientoId(4L).item(1)
                .fechaContable(FECHA).ordenContable(5).numeroCuenta(new BigDecimal("11010100001"))
                .debita((byte) 1).importe(BigDecimal.TEN).build();
        when(gateway.hasContra(FECHA, 5)).thenReturn(false);
        when(gateway.existsComprobanteTipoTransaccion(99)).thenReturn(true);
        when(gateway.findAllByAsiento(FECHA, 5, 0, 2)).thenReturn(List.of(original));
        when(gateway.reservarOrdenContable(fechaContra)).thenReturn(8);

        var contra = new AsientoContable(fechaContra, 0, BigDecimal.ZERO, BigDecimal.ZERO);
        service.contraAsiento(FECHA, 5, contra);

        verify(gateway).markContra(FECHA, 5, fechaContra, 8);
        verify(gateway).createAsiento(fechaContra, 8, "Contraasiento de ASIENTO 30/06/2026 - 5", null);
        assertThat(original.getCuentaMovimientoId()).isNull();
        assertThat(original.getFechaContable()).isEqualTo(fechaContra);
        assertThat(original.getOrdenContable()).isEqualTo(8);
        assertThat(original.getDebita()).isZero();
        verify(gateway).createCuentaMovimiento(original);
    }

    @Test
    void contraAsientoRechazaSiYaTieneContraasiento() {
        when(gateway.hasContra(FECHA, 5)).thenReturn(true);

        assertThatThrownBy(() -> service.contraAsiento(FECHA, 5,
                new AsientoContable(FECHA.plusDays(1), 0, BigDecimal.ZERO, BigDecimal.ZERO)))
                .isInstanceOf(ContableException.class);
    }

    @Test
    void ajusteAsientoCostoMueveAsientoDeEntregaALaFechaDelComprobante() {
        OffsetDateTime fechaComprobante = OffsetDateTime.of(2026, 4, 15, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime fechaOrigen = OffsetDateTime.of(2026, 4, 10, 0, 0, 0, 0, ZoneOffset.UTC);
        when(gateway.findProveedorMovimientoIdsForCostAdjustment()).thenReturn(List.of(20L));
        when(gateway.findProveedorMovimiento(20L)).thenReturn(Optional.of(ProveedorMovimientoData.builder()
                .proveedorMovimientoId(20L).fechaComprobante(fechaComprobante)
                .proveedorArticulos(List.of(new ProveedorArticuloData(30L))).build()));
        when(gateway.findEntregaDetallesByProveedorArticuloId(30L))
                .thenReturn(List.of(EntregaDetalleData.builder().entregaDetalleId(40L).entregaId(50L)
                        .proveedorArticuloId(30L).build()));
        when(gateway.findEntrega(50L)).thenReturn(Optional.of(EntregaData.builder().entregaId(50L)
                .fechaContable(fechaOrigen).ordenContable(9).build()));
        when(gateway.reservarOrdenContable(fechaComprobante)).thenReturn(12);
        when(gateway.findAllByAsiento(fechaOrigen, 9, 0, 2))
                .thenReturn(List.of(CuentaMovimientoData.builder().cuentaMovimientoId(7L).build()));

        assertThat(service.ajusteAsientoCosto(20L)).isTrue();

        verify(gateway).updateEntregaAsiento(50L, null, 0);
        verify(gateway).moveCuentaMovimiento(7L, fechaComprobante, 12);
        verify(gateway).updateEntregaAsiento(50L, fechaComprobante, 12);
    }

    private static EjercicioContable ejercicio(byte bloqueado) {
        return EjercicioContable.builder()
                .ejercicioId(15)
                .fechaInicio(LocalDate.of(2026, 3, 1))
                .fechaFinal(LocalDate.of(2027, 2, 28))
                .bloqueado(bloqueado)
                .build();
    }

}
