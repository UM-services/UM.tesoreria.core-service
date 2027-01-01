package um.tesoreria.core.hexagonal.contable.asientoInflacion.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.AsientoInflacionResultado;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CoeficienteInflacionData;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMensualInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.EjercicioInflacionData;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.out.AsientoInflacionGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoInflacionServiceTest {

    private static final Integer EJERCICIO = 15;
    private static final LocalDate INICIO = LocalDate.parse("2026-03-01");
    private static final LocalDate FIN = LocalDate.parse("2027-02-28");
    private static final OffsetDateTime FIN_TS = OffsetDateTime.of(2027, 2, 28, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock AsientoInflacionGateway gateway;
    AsientoInflacionService service;

    @BeforeEach
    void preparar() {
        service = new AsientoInflacionService(gateway);
    }

    private EjercicioInflacionData ejercicio(Integer ordenResultado, Integer ordenBienesUso) {
        return new EjercicioInflacionData(EJERCICIO, INICIO, FIN, ordenResultado, ordenBienesUso);
    }

    private void sinCuentasMensuales() {
        lenient().when(gateway.findIngresosByMes(any(), any())).thenReturn(List.of());
        lenient().when(gateway.findGastosByMes(any(), any())).thenReturn(List.of());
        lenient().when(gateway.findBienesUsoByMes(any(), any())).thenReturn(List.of());
        lenient().when(gateway.findCoeficiente(any(), any()))
                .thenReturn(Optional.of(new CoeficienteInflacionData(null, 2026, 3, BigDecimal.ONE)));
    }

    @Test
    void resultadoSinOrdenReservaYGrabaCabecera() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(ejercicio(0, 0));
        when(gateway.reservarOrdenContable(FIN_TS)).thenReturn(7);
        sinCuentasMensuales();

        service.generateAsientoInflacionResultado(EJERCICIO);

        verify(gateway).updateOrdenContableResultado(EJERCICIO, 7);
        verify(gateway).eliminarLineasAsiento(FIN_TS, 7, 1);
        verify(gateway).eliminarCabecera(FIN_TS, 7);
        verify(gateway).guardarCabecera(FIN_TS, 7, "Asiento Inflación");
        verify(gateway, never()).crearLinea(any());
    }

    @Test
    void resultadoConOrdenYaAsignadoNoReserva() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(ejercicio(93, 0));
        sinCuentasMensuales();

        service.generateAsientoInflacionResultado(EJERCICIO);

        verify(gateway, never()).reservarOrdenContable(any());
        verify(gateway).eliminarLineasAsiento(FIN_TS, 93, 1);
        verify(gateway).guardarCabecera(FIN_TS, 93, "Asiento Inflación");
    }

    @Test
    void siElOrdenTieneOtroComprobanteAbortaSinCrearCabecera() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(ejercicio(93, 0));
        sinCuentasMensuales();
        doThrow(new AsientoInflacionConflictoException("otro comprobante"))
                .when(gateway).eliminarLineasAsiento(FIN_TS, 93, 1);

        assertThatThrownBy(() -> service.generateAsientoInflacionResultado(EJERCICIO))
                .isInstanceOf(AsientoInflacionConflictoException.class);
        verify(gateway, never()).guardarCabecera(any(), any(), any());
    }

    @Test
    void bienesUsoSinOrdenReservaYGrabaCabecera() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(ejercicio(0, 0));
        when(gateway.reservarOrdenContable(FIN_TS)).thenReturn(7);
        sinCuentasMensuales();

        service.generateAsientoInflacionBienesUso(EJERCICIO);

        verify(gateway).updateOrdenContableBienesUso(EJERCICIO, 7);
        verify(gateway).eliminarLineasAsiento(FIN_TS, 7, 1);
        verify(gateway).guardarCabecera(FIN_TS, 7, "Asiento Inflación");
    }

    @Test
    void creaLineasConElSentidoYElImporteAbsoluto() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(new EjercicioInflacionData(EJERCICIO,
                LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31"), 5, 0));
        OffsetDateTime fin = OffsetDateTime.of(2026, 3, 31, 0, 0, 0, 0, ZoneOffset.UTC);
        when(gateway.findCoeficiente(anyInt(), anyInt()))
                .thenReturn(Optional.of(new CoeficienteInflacionData(1L, 2026, 3, new BigDecimal("2"))));
        when(gateway.findIngresosByMes(2026, 3)).thenReturn(List.of(
                new CuentaMensualInflacion(new BigDecimal("30000000001"), "Ingreso", new BigDecimal("100"),
                        new BigDecimal("40"))));
        when(gateway.findGastosByMes(2026, 3)).thenReturn(List.of(
                new CuentaMensualInflacion(new BigDecimal("40000000001"), "Gasto", new BigDecimal("30"),
                        new BigDecimal("80"))));

        service.generateAsientoInflacionResultado(EJERCICIO);

        var captor = org.mockito.ArgumentCaptor.forClass(
                um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMovimientoInflacion.class);
        verify(gateway, org.mockito.Mockito.times(2)).crearLinea(captor.capture());
        var gasto = captor.getAllValues().stream()
                .filter(l -> l.getNumeroCuenta().equals(new BigDecimal("40000000001"))).findFirst().orElseThrow();
        var ingreso = captor.getAllValues().stream()
                .filter(l -> l.getNumeroCuenta().equals(new BigDecimal("30000000001"))).findFirst().orElseThrow();
        assertThat(gasto.getImporte()).isEqualByComparingTo("50");
        assertThat(gasto.getDebita()).isEqualTo((byte) 0);
        assertThat(ingreso.getImporte()).isEqualByComparingTo("60");
        assertThat(ingreso.getDebita()).isEqualTo((byte) 1);
    }

    @Test
    void actualizaSoloLaOrdenDeBienesUso() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(new EjercicioInflacionData(EJERCICIO, INICIO, FIN, 7, 0));
        when(gateway.reservarOrdenContable(FIN_TS)).thenReturn(41);
        when(gateway.findCoeficiente(anyInt(), anyInt()))
                .thenReturn(Optional.of(new CoeficienteInflacionData(1L, 2026, 3, BigDecimal.ONE)));
        when(gateway.findBienesUsoByMes(anyInt(), anyInt())).thenReturn(List.of());

        service.generateAsientoInflacionBienesUso(EJERCICIO);

        verify(gateway).updateOrdenContableBienesUso(EJERCICIO, 41);
        verify(gateway, never()).updateOrdenContableResultado(eq(EJERCICIO), any());
    }

    @Test
    void ejercicioBloqueadoNoGrabaNada() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(new EjercicioInflacionData(EJERCICIO, INICIO, FIN, 7, 8, (byte) 1));

        assertThatThrownBy(() -> service.generar(EJERCICIO, VarianteInflacion.RESULTADO))
                .isInstanceOfSatisfying(AsientoInflacionException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(Codigo.EJERCICIO_BLOQUEADO));

        verify(gateway, never()).reservarOrdenContable(any());
        verify(gateway, never()).eliminarLineasAsiento(any(), any(), any());
        verify(gateway, never()).guardarCabecera(any(), any(), any());
        verify(gateway, never()).crearLinea(any());
    }

    @Test
    void generarDevuelveElResumenConLineasYCuadre() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(ejercicio(5, 0));
        when(gateway.findCoeficiente(2026, 3))
                .thenReturn(Optional.of(new CoeficienteInflacionData(1L, 2026, 3, new BigDecimal("2"))));
        when(gateway.findIngresosByMes(2026, 3)).thenReturn(List.of(
                new CuentaMensualInflacion(new BigDecimal("30000000001"), "Ingreso", new BigDecimal("100"),
                        new BigDecimal("40"))));
        when(gateway.findGastosByMes(2026, 3)).thenReturn(List.of(
                new CuentaMensualInflacion(new BigDecimal("40000000001"), "Gasto", new BigDecimal("30"),
                        new BigDecimal("80"))));

        AsientoInflacionResultado resultado = service.generar(EJERCICIO, VarianteInflacion.RESULTADO);

        assertThat(resultado.fecha()).isEqualTo(FIN_TS);
        assertThat(resultado.orden()).isEqualTo(5);
        assertThat(resultado.vinculo()).isEqualTo("Asiento Inflación");
        assertThat(resultado.lineas()).hasSize(2);
        assertThat(resultado.totalDebe()).isEqualByComparingTo("60");
        assertThat(resultado.totalHaber()).isEqualByComparingTo("50");
        assertThat(resultado.cuadra()).isFalse();
    }

    @Test
    void siCoeficienteEsCeroGuardaUnoYUsaUno() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(new EjercicioInflacionData(EJERCICIO,
                LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31"), 5, 0));
        when(gateway.findCoeficiente(2026, 3))
                .thenReturn(Optional.of(new CoeficienteInflacionData(9L, 2026, 3, BigDecimal.ZERO)));
        when(gateway.findIngresosByMes(2026, 3)).thenReturn(List.of(
                new CuentaMensualInflacion(new BigDecimal("30000000001"), "Ingreso", new BigDecimal("100"),
                        new BigDecimal("40"))));
        when(gateway.findGastosByMes(2026, 3)).thenReturn(List.of());

        service.generateAsientoInflacionResultado(EJERCICIO);

        verify(gateway).saveCoeficiente(9L, 2026, 3, BigDecimal.ONE);
        verify(gateway, never()).crearLinea(any());
    }
}
