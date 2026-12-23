package um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.VarianteCierre;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasImputablesUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.SumarPorCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.SumaCuenta;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoCierreGatewayAdapterTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2027, 2, 28, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock GetEjercicioByIdUseCase getEjercicioByIdUseCase;
    @Mock GetCuentasImputablesUseCase getCuentasImputablesUseCase;
    @Mock SumarPorCuentaUseCase sumarPorCuentaUseCase;
    @Mock ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    @Mock AsientoHeaderUseCase asientoHeaderUseCase;
    @Mock CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    @InjectMocks AsientoCierreGatewayAdapter adapter;

    @Test
    void mapeaEjercicioSaldosYCuentasPorRango() {
        when(getEjercicioByIdUseCase.getEjercicioById(15)).thenReturn(Optional.of(
                Ejercicio.builder().fechaInicio(LocalDate.of(2026, 3, 1))
                        .fechaFinal(LocalDate.of(2027, 2, 28)).bloqueado((byte) 0).build()));
        when(getCuentasImputablesUseCase.getCuentasImputables()).thenReturn(List.of(
                Cuenta.builder().numeroCuenta(new BigDecimal("10102040001")).nombre("Banco").build(),
                Cuenta.builder().numeroCuenta(new BigDecimal("30000000001")).nombre("Resultado").build(),
                Cuenta.builder().numeroCuenta(new BigDecimal("49999999999")).nombre("Resultado tope").build(),
                Cuenta.builder().numeroCuenta(new BigDecimal("50000000000")).nombre("Fuera").build()));
        when(sumarPorCuentaUseCase.sumarPorCuenta(FECHA, FECHA, (byte) 0)).thenReturn(List.of(
                new SumaCuenta(new BigDecimal("10102040001"), new BigDecimal("100.00"), BigDecimal.ZERO)));

        var ejercicio = adapter.findEjercicio(15).orElseThrow();
        var resultado = adapter.findCuentasCierre(VarianteCierre.RESULTADO);
        var activoPasivo = adapter.findCuentasCierre(VarianteCierre.ACTIVO_PASIVO);
        var saldos = adapter.sumarPorCuenta(FECHA, FECHA, (byte) 0);

        assertThat(ejercicio.getFechaInicio()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(resultado).extracting(cuenta -> cuenta.numeroCuenta().toPlainString())
                .containsExactly("30000000001", "49999999999");
        assertThat(activoPasivo).extracting(cuenta -> cuenta.numeroCuenta().toPlainString())
                .containsExactly("10102040001");
        assertThat(saldos).singleElement().satisfies(saldo -> {
            assertThat(saldo.debitos()).isEqualByComparingTo("100.00");
            assertThat(saldo.creditos()).isEqualByComparingTo("0");
        });
    }

    @Test
    void delegaCabeceraReservaYLinea() {
        when(reservarOrdenContableUseCase.reservar(FECHA)).thenReturn(8);

        var orden = adapter.reservarOrden(FECHA);
        adapter.crearCabecera(FECHA, 8, "Asiento Cierre Resultado");
        adapter.crearLinea(FECHA, 8, 1, new BigDecimal("10102040001"), (byte) 0,
                "Cierre", new BigDecimal("100.00"));

        assertThat(orden).isEqualTo(8);
        verify(asientoHeaderUseCase).create(FECHA, 8, "Asiento Cierre Resultado", null);
        verify(createCuentaMovimientoUseCase).createCuentaMovimientoCompleto(FECHA, 8, 1,
                new BigDecimal("10102040001"), (byte) 0, 1, "Cierre", new BigDecimal("100.00"),
                null, null, null, null, null, null, null);
    }
}
