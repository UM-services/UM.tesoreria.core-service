package um.tesoreria.core.hexagonal.contable.asientoSueldos.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosException;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosCabecera;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosMovimiento;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.out.AsientoSueldosGateway;

@ExtendWith(MockitoExtension.class)
class AsientoSueldosServiceTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock
    private AsientoSueldosGateway gateway;

    private AsientoSueldosService service;

    @BeforeEach
    void preparar() {
        service = new AsientoSueldosService(gateway);
        lenient().doAnswer(invocacion -> {
            List<BigDecimal> numeros = invocacion.getArgument(0);
            return new HashSet<>(numeros);
        }).when(gateway).findCuentasExistentes(any());
        lenient().when(gateway.findCabecera(eq(FECHA), any())).thenReturn(Optional.empty());
        lenient().when(gateway.findMovimientosByAsiento(eq(FECHA), any(), eq(0), eq(2)))
                .thenReturn(List.of());
        lenient().when(gateway.deleteLineasAsiento(any(), any(), any())).thenReturn(Optional.empty());
        lenient().when(gateway.createMovimiento(any()))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    private List<AsientoSueldosLinea> lineas() {
        return List.of(
                new AsientoSueldosLinea(new BigDecimal("20101010002"), null, (byte) 0,
                        new BigDecimal("100.00"), "Sueldos 11/2026"),
                new AsientoSueldosLinea(new BigDecimal("30101020002"), null, (byte) 1,
                        new BigDecimal("100.00"), "Sueldos 11/2026"));
    }

    private AsientoSueldosCabecera cabecera(Long id, String vinculo) {
        return new AsientoSueldosCabecera(id, FECHA, 9, vinculo, null, null, null);
    }

    private AsientoSueldosMovimiento movimiento(Long id, BigDecimal cuenta, Byte debita) {
        return new AsientoSueldosMovimiento(id, FECHA, 7, id.intValue(), cuenta, null, debita, 1,
                "Sueldos 11/2026", new BigDecimal("100.00"));
    }

    @Test
    void registraConOrdenReservadoYCabeceraDeSueldos() {
        when(gateway.reservarOrdenContable(FECHA)).thenReturn(7);

        AsientoSueldosResultado resultado = service.registrar(FECHA, null, null, "Sueldos 11/2026", lineas());

        assertThat(resultado.orden()).isEqualTo(7);
        assertThat(resultado.vinculo()).isEqualTo("Asiento de Sueldos 11/2026");
        assertThat(resultado.totalDebe()).isEqualByComparingTo("100.00");
        assertThat(resultado.totalHaber()).isEqualByComparingTo("100.00");
        assertThat(resultado.cuadra()).isTrue();
        assertThat(resultado.lineas()).hasSize(2);
        verify(gateway).createCabecera(FECHA, 7, "Asiento de Sueldos 11/2026");
        verify(gateway).deleteLineasAsiento(FECHA, 7, 1);
        verify(gateway, never()).registrarUsoOrdenContable(any(), any());
    }

    @Test
    void conNumeroManualReutilizaElOrdenYRegistraUso() {
        AsientoSueldosResultado resultado = service.registrar(FECHA, 9, null, "Sueldos 11/2026", lineas());

        assertThat(resultado.orden()).isEqualTo(9);
        verify(gateway, never()).reservarOrdenContable(any());
        verify(gateway).registrarUsoOrdenContable(FECHA, 9);
        verify(gateway).deleteLineasAsiento(FECHA, 9, 1);
    }

    @Test
    void rechazaAsientoConOtroVinculo() {
        when(gateway.findCabecera(FECHA, 9))
                .thenReturn(Optional.of(cabecera(1L, "Asiento Apertura")));

        assertThatThrownBy(() -> service.registrar(FECHA, 9, null, "Sueldos 11/2026", lineas()))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(AsientoSueldosException.Codigo.ORDEN_AJENO));

        verify(gateway, never()).deleteLineasAsiento(any(), any(), any());
        verify(gateway, never()).createCabecera(any(), any(), any());
    }

    @Test
    void aceptaLaCabeceraCreadaDesdeElAsientoManual() {
        when(gateway.findCabecera(FECHA, 9))
                .thenReturn(Optional.of(cabecera(3L, "Registro de Asiento")));

        AsientoSueldosResultado resultado = service.registrar(FECHA, 9, null, "Sueldos 11/2026", lineas());

        assertThat(resultado.orden()).isEqualTo(9);
        verify(gateway).deleteLineasAsiento(FECHA, 9, 1);
        verify(gateway).updateCabecera(3L, FECHA, 9, "Asiento de Sueldos 11/2026", null, null, null);
    }

    @Test
    void rechazaCuentaInexistente() {
        doReturn(Set.of(new BigDecimal("20101010002"))).when(gateway).findCuentasExistentes(any());

        assertThatThrownBy(() -> service.registrar(FECHA, null, null, "Sueldos 11/2026", lineas()))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(AsientoSueldosException.Codigo.CUENTA_INEXISTENTE));

        verify(gateway, never()).deleteLineasAsiento(any(), any(), any());
    }

    @Test
    void rechazaAsientoSinLineas() {
        assertThatThrownBy(() -> service.registrar(FECHA, 9, null, "Sueldos", List.of()))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(AsientoSueldosException.Codigo.SIN_LINEAS));
    }

    @Test
    void eliminaSoloSuAsiento() {
        when(gateway.findMovimientosByAsiento(FECHA, 7, 0, 2)).thenReturn(List.of(
                movimiento(1L, new BigDecimal("20101010002"), (byte) 0)));

        service.eliminar(FECHA, 7);

        verify(gateway).deleteLineasAsiento(FECHA, 7, 1);
        verify(gateway, never()).deleteCabecera(any());
    }

    @Test
    void eliminaCabeceraDeSueldos() {
        when(gateway.findCabecera(FECHA, 7))
                .thenReturn(Optional.of(new AsientoSueldosCabecera(3L, FECHA, 7,
                        "Asiento de Sueldos 11/2026", null, null, null)));
        when(gateway.findMovimientosByAsiento(FECHA, 7, 0, 2)).thenReturn(List.of());

        service.eliminar(FECHA, 7);

        verify(gateway).deleteCabecera(3L);
    }

    @Test
    void noEliminaUnAsientoAjeno() {
        when(gateway.findCabecera(FECHA, 7))
                .thenReturn(Optional.of(new AsientoSueldosCabecera(3L, FECHA, 7,
                        "Asiento Apertura", null, null, null)));

        assertThatThrownBy(() -> service.eliminar(FECHA, 7))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(AsientoSueldosException.Codigo.ORDEN_AJENO));

        verify(gateway, never()).deleteLineasAsiento(any(), any(), any());
    }

    @Test
    void traduceConflictoDeLineasEnConflicto() {
        when(gateway.findMovimientosByAsiento(FECHA, 7, 0, 2)).thenReturn(List.of(
                movimiento(1L, new BigDecimal("20101010002"), (byte) 0)));
        when(gateway.deleteLineasAsiento(FECHA, 7, 1))
                .thenReturn(Optional.of("El asiento tiene líneas de otro comprobante"));

        assertThatThrownBy(() -> service.eliminar(FECHA, 7))
                .isInstanceOf(AsientoSueldosConflictoException.class)
                .hasMessageContaining("otro comprobante");
    }

    @Test
    void consultarSinAsientoLanzaInexistente() {
        when(gateway.findMovimientosByAsiento(FECHA, 77, 0, 2)).thenReturn(List.of());

        assertThatThrownBy(() -> service.consultar(FECHA, 77))
                .isInstanceOfSatisfying(AsientoSueldosException.class,
                        ex -> assertThat(ex.getCodigo())
                                .isEqualTo(AsientoSueldosException.Codigo.ASIENTO_INEXISTENTE));
    }

    @Test
    void consultarDevuelveLineasYCuadre() {
        when(gateway.findMovimientosByAsiento(eq(FECHA), eq(7), eq(0), eq(2))).thenReturn(List.of(
                movimiento(1L, new BigDecimal("20101010002"), (byte) 0),
                movimiento(2L, new BigDecimal("30101020002"), (byte) 1)));

        AsientoSueldosResultado resultado = service.consultar(FECHA, 7);

        assertThat(resultado.cuadra()).isTrue();
        assertThat(resultado.lineas()).hasSize(2);
        assertThat(resultado.vinculo()).isNull();
    }
}
