package um.tesoreria.core.hexagonal.contable.asientoApertura.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.asientoApertura.application.exception.AsientoAperturaException;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaLinea;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaResultado;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.CuentaApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.EjercicioApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.MovimientoApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.ports.out.AsientoAperturaGateway;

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
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoAperturaServiceTest {

    private static final Integer EJERCICIO = 15;
    private static final OffsetDateTime INICIO =
            OffsetDateTime.of(2026, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime CIERRE_ANTERIOR =
            OffsetDateTime.of(2026, 2, 28, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock AsientoAperturaGateway gateway;

    AsientoAperturaService service;

    @BeforeEach
    void preparar() {
        service = new AsientoAperturaService(gateway);
        lenient().when(gateway.findCuentas(any())).thenReturn(List.of());
    }

    private void ejercicios() {
        lenient().when(gateway.findEjercicio(EJERCICIO)).thenReturn(Optional.of(
                EjercicioApertura.builder().nombre("Ejercicio 2026")
                        .fechaInicio(LocalDate.of(2026, 3, 1))
                        .fechaFinal(LocalDate.of(2027, 2, 28))
                        .bloqueado((byte) 0).build()));
        lenient().when(gateway.findEjercicio(EJERCICIO - 1)).thenReturn(Optional.of(
                EjercicioApertura.builder().nombre("Ejercicio 2025")
                        .fechaInicio(LocalDate.of(2025, 3, 1))
                        .fechaFinal(LocalDate.of(2026, 2, 28))
                        .bloqueado((byte) 0).build()));
    }

    private void referencia() {
        when(gateway.findMovimientos(CIERRE_ANTERIOR, 93, 0, 2)).thenReturn(List.of(
                MovimientoApertura.builder().numeroCuenta(new BigDecimal("10102040001"))
                        .debita((byte) 1).importe(new BigDecimal("100.00")).build(),
                MovimientoApertura.builder().numeroCuenta(new BigDecimal("30101020002"))
                        .debita((byte) 0).importe(new BigDecimal("100.00")).build()));
        lenient().when(gateway.findCuentas(any())).thenReturn(List.of(
                new CuentaApertura(new BigDecimal("10102040001"), "Banco"),
                new CuentaApertura(new BigDecimal("30101020002"), "Ingreso")));
    }

    @Test
    void previewClonaEInvierteDebeHaber() {
        ejercicios();
        referencia();

        AsientoAperturaResultado resultado = service.preview(EJERCICIO, 93);

        assertThat(resultado.fecha()).isEqualTo(INICIO);
        assertThat(resultado.orden()).isNull();
        assertThat(resultado.vinculo()).isEqualTo("Asiento Apertura");
        assertThat(resultado.lineas()).hasSize(2);
        assertThat(resultado.lineas().get(0).nombreCuenta()).isEqualTo("Banco");
        assertThat(resultado.lineas().get(0).debita()).isEqualTo((byte) 0);
        assertThat(resultado.lineas().get(1).nombreCuenta()).isEqualTo("Ingreso");
        assertThat(resultado.lineas().get(1).debita()).isEqualTo((byte) 1);
        assertThat(resultado.totalDebe()).isEqualByComparingTo("100.00");
        assertThat(resultado.totalHaber()).isEqualByComparingTo("100.00");
        assertThat(resultado.cuadra()).isTrue();
    }

    @Test
    void registrarReservaYGrabaCabecera() {
        ejercicios();
        when(gateway.reservarOrden(INICIO)).thenReturn(7);
        List<AsientoAperturaLinea> lineas = List.of(
                new AsientoAperturaLinea(new BigDecimal("10102040001"), "Banco", (byte) 1, new BigDecimal("100.00")),
                new AsientoAperturaLinea(new BigDecimal("30101020002"), "Ingreso", (byte) 0, new BigDecimal("100.00")));

        AsientoAperturaResultado resultado = service.registrar(EJERCICIO, null, lineas);

        assertThat(resultado.orden()).isEqualTo(7);
        assertThat(resultado.cuadra()).isTrue();
        verify(gateway).crearCabecera(INICIO, 7, "Asiento Apertura");
        verify(gateway, times(2)).crearLinea(any(), any(), anyInt(), any(), any(), any(), any());
        verify(gateway).crearLinea(INICIO, 7, 1, new BigDecimal("10102040001"), (byte) 1,
                "Asiento Apertura Ejercicio 2026", new BigDecimal("100.00"));
    }

    @Test
    void referenciaInexistenteFalla() {
        ejercicios();
        when(gateway.findMovimientos(CIERRE_ANTERIOR, 93, 0, 2)).thenReturn(List.of());

        assertThatThrownBy(() -> service.preview(EJERCICIO, 93))
                .isInstanceOf(AsientoAperturaException.class)
                .hasMessageContaining("referencia");
    }

    @Test
    void ejercicioBloqueadoRechaza() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(Optional.of(
                EjercicioApertura.builder().fechaInicio(LocalDate.of(2026, 3, 1))
                        .fechaFinal(LocalDate.of(2027, 2, 28)).bloqueado((byte) 1).build()));

        assertThatThrownBy(() -> service.registrar(EJERCICIO, "Apertura",
                List.of(new AsientoAperturaLinea(BigDecimal.ONE, null, (byte) 1, BigDecimal.TEN))))
                .isInstanceOf(AsientoAperturaException.class)
                .hasMessageContaining("bloqueado");

        verify(gateway, never()).reservarOrden(any());
    }
}
