package um.tesoreria.core.hexagonal.contable.asientoSueldos.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.tesoreria.core.hexagonal.contable.asiento.application.service.AsientoService;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.entity.AsientoEntity;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosException;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.tesoreria.core.hexagonal.contable.cuenta.application.service.CuentaService;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;

@ExtendWith(MockitoExtension.class)
class AsientoSueldosServiceTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock AsientoService asientoService;
    @Mock CuentaMovimientoService cuentaMovimientoService;
    @Mock CuentaService cuentaService;
    @Mock ReservarOrdenContableUseCase reservarOrdenContable;

    AsientoSueldosService service;

    @BeforeEach
    void preparar() {
        service = new AsientoSueldosService(asientoService, cuentaMovimientoService, cuentaService,
                reservarOrdenContable);
        lenient().when(cuentaService.findAllByNumeroCuentaIn(any())).thenAnswer(invocacion -> {
            List<BigDecimal> numeros = invocacion.getArgument(0);
            return numeros.stream().map(numero -> Cuenta.builder().numeroCuenta(numero).nombre("Cuenta").build())
                    .toList();
        });
        lenient().when(cuentaMovimientoService.createCuentaMovimiento(any()))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    private List<AsientoSueldosLinea> lineas() {
        return List.of(
                new AsientoSueldosLinea(new BigDecimal("20101010002"), null, (byte) 0,
                        new BigDecimal("100.00"), "Sueldos 11/2026"),
                new AsientoSueldosLinea(new BigDecimal("30101020002"), null, (byte) 1,
                        new BigDecimal("100.00"), "Sueldos 11/2026"));
    }

    @Test
    void registraConOrdenReservadoYCabeceraDeSueldos() {
        when(reservarOrdenContable.reservar(FECHA)).thenReturn(7);

        AsientoSueldosResultado resultado = service.registrar(FECHA, null, null, "Sueldos 11/2026", lineas());

        assertThat(resultado.orden()).isEqualTo(7);
        assertThat(resultado.vinculo()).isEqualTo("Asiento de Sueldos 11/2026");
        assertThat(resultado.totalDebe()).isEqualByComparingTo("100.00");
        assertThat(resultado.totalHaber()).isEqualByComparingTo("100.00");
        assertThat(resultado.cuadra()).isTrue();
        assertThat(resultado.lineas()).hasSize(2);

        ArgumentCaptor<AsientoEntity> cabecera = ArgumentCaptor.forClass(AsientoEntity.class);
        verify(asientoService).add(cabecera.capture());
        assertThat(cabecera.getValue().getVinculo()).isEqualTo("Asiento de Sueldos 11/2026");
        verify(cuentaMovimientoService).deleteAsiento(FECHA, 7, 1);
        verify(reservarOrdenContable, never()).registrarUso(any(), any());
    }

    @Test
    void conNumeroManualReutilizaElOrdenYRegistraUso() {
        AsientoSueldosResultado resultado = service.registrar(FECHA, 9, null, "Sueldos 11/2026", lineas());

        assertThat(resultado.orden()).isEqualTo(9);
        verify(reservarOrdenContable, never()).reservar(any());
        verify(reservarOrdenContable).registrarUso(FECHA, 9);
        verify(cuentaMovimientoService).deleteAsiento(FECHA, 9, 1);
    }

    @Test
    void rechazaAsientoConOtroVinculo() {
        when(asientoService.findByAsiento(FECHA, 9)).thenReturn(AsientoEntity.builder()
                .asientoId(1L).fecha(FECHA).orden(9).vinculo("Asiento Apertura").build());

        assertThatThrownBy(() -> service.registrar(FECHA, 9, null, "Sueldos 11/2026", lineas()))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(AsientoSueldosException.Codigo.ORDEN_AJENO));

        verify(cuentaMovimientoService, never()).deleteAsiento(any(), any(), any());
        verify(asientoService, never()).add(any());
    }

    @Test
    void aceptaLaCabeceraCreadaDesdeElAsientoManual() {
        when(asientoService.findByAsiento(FECHA, 9)).thenReturn(AsientoEntity.builder()
                .asientoId(3L).fecha(FECHA).orden(9).vinculo("Registro de Asiento").build());

        AsientoSueldosResultado resultado = service.registrar(FECHA, 9, null, "Sueldos 11/2026", lineas());

        assertThat(resultado.orden()).isEqualTo(9);
        verify(cuentaMovimientoService).deleteAsiento(FECHA, 9, 1);
        verify(asientoService).update(any(AsientoEntity.class), eq(3L));
    }

    @Test
    void rechazaCuentaInexistente() {
        doReturn(List.of(Cuenta.builder().numeroCuenta(new BigDecimal("20101010002")).nombre("Cuenta").build()))
                .when(cuentaService).findAllByNumeroCuentaIn(any());

        assertThatThrownBy(() -> service.registrar(FECHA, null, null, "Sueldos 11/2026", lineas()))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(AsientoSueldosException.Codigo.CUENTA_INEXISTENTE));

        verify(cuentaMovimientoService, never()).deleteAsiento(any(), any(), any());
    }

    @Test
    void rechazaAsientoSinLineas() {
        assertThatThrownBy(() -> service.registrar(FECHA, 9, null, "Sueldos", List.of()))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(AsientoSueldosException.Codigo.SIN_LINEAS));
    }

    @Test
    void eliminaSoloSuAsiento() {
        when(cuentaMovimientoService.findAllByAsiento(FECHA, 7, 0, 2)).thenReturn(List.of(
                CuentaMovimiento.builder().cuentaMovimientoId(1L).fechaContable(FECHA).ordenContable(7)
                        .comprobanteId(1).build()));

        service.eliminar(FECHA, 7);

        verify(cuentaMovimientoService).deleteAsiento(FECHA, 7, 1);
        verify(asientoService, never()).deleteByAsientoId(any());
    }

    @Test
    void eliminaCabeceraDeSueldos() {
        when(asientoService.findByAsiento(FECHA, 7)).thenReturn(AsientoEntity.builder()
                .asientoId(3L).fecha(FECHA).orden(7).vinculo("Asiento de Sueldos 11/2026").build());
        when(cuentaMovimientoService.findAllByAsiento(FECHA, 7, 0, 2)).thenReturn(List.of());

        service.eliminar(FECHA, 7);

        verify(asientoService).deleteByAsientoId(3L);
    }

    @Test
    void noEliminaUnAsientoAjeno() {
        when(asientoService.findByAsiento(FECHA, 7)).thenReturn(AsientoEntity.builder()
                .asientoId(3L).fecha(FECHA).orden(7).vinculo("Asiento Apertura").build());

        assertThatThrownBy(() -> service.eliminar(FECHA, 7))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(AsientoSueldosException.Codigo.ORDEN_AJENO));

        verify(cuentaMovimientoService, never()).deleteAsiento(any(), any(), any());
    }

    @Test
    void consultarSinAsientoLanzaInexistente() {
        when(cuentaMovimientoService.findAllByAsiento(FECHA, 77, 0, 2)).thenReturn(List.of());

        assertThatThrownBy(() -> service.consultar(FECHA, 77))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo())
                                .isEqualTo(AsientoSueldosException.Codigo.ASIENTO_INEXISTENTE));
    }

    @Test
    void consultarDevuelveLineasYCuadre() {
        when(cuentaMovimientoService.findAllByAsiento(eq(FECHA), eq(7), eq(0), eq(2))).thenReturn(List.of(
                CuentaMovimiento.builder().cuentaMovimientoId(1L).fechaContable(FECHA).ordenContable(7)
                        .item(1).numeroCuenta(new BigDecimal("20101010002")).debita((byte) 0)
                        .importe(new BigDecimal("100.00")).comprobanteId(1).build(),
                CuentaMovimiento.builder().cuentaMovimientoId(2L).fechaContable(FECHA).ordenContable(7)
                        .item(2).numeroCuenta(new BigDecimal("30101020002")).debita((byte) 1)
                        .importe(new BigDecimal("100.00")).comprobanteId(1).build()));

        AsientoSueldosResultado resultado = service.consultar(FECHA, 7);

        assertThat(resultado.cuadra()).isTrue();
        assertThat(resultado.lineas()).hasSize(2);
        assertThat(resultado.vinculo()).isNull();
    }
}
