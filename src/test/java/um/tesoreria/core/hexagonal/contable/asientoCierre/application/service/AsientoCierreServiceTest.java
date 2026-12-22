package um.tesoreria.core.hexagonal.contable.asientoCierre.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreLinea;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreResultado;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.CuentaCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.EjercicioCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.SaldoCuenta;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.VarianteCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.ports.out.AsientoCierreGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoCierreServiceTest {

    private static final Integer EJERCICIO = 15;
    private static final OffsetDateTime INICIO =
            OffsetDateTime.of(2026, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime FIN =
            OffsetDateTime.of(2027, 2, 28, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock AsientoCierreGateway gateway;

    AsientoCierreService service;

    @BeforeEach
    void preparar() {
        service = new AsientoCierreService(gateway);
    }

    private void ejercicio() {
        when(gateway.findEjercicio(EJERCICIO)).thenReturn(Optional.of(
                EjercicioCierre.builder()
                        .fechaInicio(LocalDate.of(2026, 3, 1))
                        .fechaFinal(LocalDate.of(2027, 2, 28))
                        .bloqueado((byte) 0).build()));
    }

    private void cuentasYSaldos() {
        lenient().when(gateway.findCuentasCierre(VarianteCierre.RESULTADO)).thenReturn(List.of(
                new CuentaCierre(new BigDecimal("10102040001"), "Banco"),
                new CuentaCierre(new BigDecimal("30101020002"), "Ingresos"),
                new CuentaCierre(new BigDecimal("10102040002"), "Sin saldo")));
        lenient().when(gateway.findCuentasCierre(VarianteCierre.ACTIVO_PASIVO)).thenReturn(List.of(
                new CuentaCierre(new BigDecimal("10102040001"), "Banco")));
        when(gateway.sumarPorCuenta(INICIO, FIN, (byte) 0)).thenReturn(List.of(
                new SaldoCuenta(new BigDecimal("10102040001"), new BigDecimal("100.00"), BigDecimal.ZERO),
                new SaldoCuenta(new BigDecimal("30101020002"), BigDecimal.ZERO, new BigDecimal("100.00")),
                new SaldoCuenta(new BigDecimal("10102040002"), new BigDecimal("50.00"), new BigDecimal("50.00"))));
    }

    @Test
    void previewFiltraSaldoCeroEInvierteElSentido() {
        ejercicio();
        cuentasYSaldos();

        AsientoCierreResultado resultado = service.preview(EJERCICIO, VarianteCierre.RESULTADO);

        assertThat(resultado.fecha()).isEqualTo(FIN);
        assertThat(resultado.vinculo()).isEqualTo("Asiento Cierre Resultado");
        assertThat(resultado.lineas()).hasSize(2);
        assertThat(resultado.lineas().get(0).numeroCuenta()).isEqualByComparingTo("10102040001");
        assertThat(resultado.lineas().get(0).debita()).isEqualTo((byte) 0);
        assertThat(resultado.lineas().get(0).importe()).isEqualByComparingTo("100.00");
        assertThat(resultado.lineas().get(1).numeroCuenta()).isEqualByComparingTo("30101020002");
        assertThat(resultado.lineas().get(1).debita()).isEqualTo((byte) 1);
        assertThat(resultado.totalDebe()).isEqualByComparingTo("100.00");
        assertThat(resultado.totalHaber()).isEqualByComparingTo("100.00");
        assertThat(resultado.cuadra()).isTrue();
    }

    @Test
    void registrarReservaYGrabaCabeceraDeResultado() {
        ejercicio();
        when(gateway.reservarOrden(FIN)).thenReturn(7);
        List<AsientoCierreLinea> lineas = List.of(
                new AsientoCierreLinea(new BigDecimal("10102040001"), "Banco", (byte) 0, new BigDecimal("100.00")),
                new AsientoCierreLinea(new BigDecimal("30101020002"), "Ingresos", (byte) 1, new BigDecimal("100.00")));

        AsientoCierreResultado resultado = service.registrar(EJERCICIO, VarianteCierre.RESULTADO, "Cierre", lineas);

        assertThat(resultado.orden()).isEqualTo(7);
        assertThat(resultado.cuadra()).isTrue();
        verify(gateway).crearCabecera(FIN, 7, "Asiento Cierre Resultado");
        verify(gateway, times(2)).crearLinea(any(), any(), anyInt(), any(), any(), any(), any());
        verify(gateway).crearLinea(FIN, 7, 1, new BigDecimal("10102040001"), (byte) 0,
                "Cierre", new BigDecimal("100.00"));
    }

    @Test
    void previewActivoPasivoUsaSuPropiaListaDeCuentas() {
        ejercicio();
        cuentasYSaldos();

        AsientoCierreResultado resultado = service.preview(EJERCICIO, VarianteCierre.ACTIVO_PASIVO);

        assertThat(resultado.vinculo()).isEqualTo("Asiento Cierre Activo-Pasivo");
        assertThat(resultado.lineas()).hasSize(1);
        assertThat(resultado.lineas().get(0).numeroCuenta()).isEqualByComparingTo("10102040001");
    }
}
