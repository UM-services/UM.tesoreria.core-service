package um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.adapter;

import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaVinculada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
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
class AsientoAperturaGatewayAdapterTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock GetEjercicioByIdUseCase getEjercicioByIdUseCase;
    @Mock FindAllByAsientoUseCase findAllByAsientoUseCase;
    @Mock GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;
    @Mock ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    @Mock AsientoHeaderUseCase asientoHeaderUseCase;
    @Mock CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    @InjectMocks AsientoAperturaGatewayAdapter adapter;

    @Test
    void mapeaEjercicioMovimientosYCuentas() {
        when(getEjercicioByIdUseCase.getEjercicioById(15)).thenReturn(Optional.of(
                Ejercicio.builder().ejercicioId(15).nombre("Ejercicio 2026")
                        .fechaInicio(LocalDate.of(2026, 3, 1))
                        .fechaFinal(LocalDate.of(2027, 2, 28))
                        .bloqueado((byte) 0).build()));
        when(findAllByAsientoUseCase.findAllByAsiento(FECHA, 7, 0, 2)).thenReturn(List.of(
                CuentaMovimiento.builder().numeroCuenta(new BigDecimal("10102040001"))
                        .debita((byte) 1).importe(new BigDecimal("100.00"))
                        .cuenta(CuentaVinculada.builder().numeroCuenta(new BigDecimal("10102040001"))
                                .nombre("Banco").build()).build(),
                CuentaMovimiento.builder().numeroCuenta(new BigDecimal("30101020002"))
                        .debita((byte) 0).importe(new BigDecimal("100.00")).build()));
        when(getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(List.of(new BigDecimal("30101020002"))))
                .thenReturn(List.of(Cuenta.builder().numeroCuenta(new BigDecimal("30101020002")).build()));

        var ejercicio = adapter.findEjercicio(15).orElseThrow();
        var movimientos = adapter.findMovimientos(FECHA, 7, 0, 2);
        var cuentasVacias = adapter.findCuentas(List.of());
        var cuentas = adapter.findCuentas(List.of(new BigDecimal("30101020002")));

        assertThat(ejercicio.getNombre()).isEqualTo("Ejercicio 2026");
        assertThat(ejercicio.getFechaInicio()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(movimientos).hasSize(2);
        assertThat(movimientos.get(0).getCuentaNombre()).isEqualTo("Banco");
        assertThat(movimientos.get(1).getCuentaNombre()).isNull();
        assertThat(cuentasVacias).isEmpty();
        assertThat(cuentas).singleElement().satisfies(cuenta -> {
            assertThat(cuenta.numeroCuenta()).isEqualByComparingTo("30101020002");
            assertThat(cuenta.nombre()).isEmpty();
        });
    }

    @Test
    void delegaCabeceraReservaYLinea() {
        when(reservarOrdenContableUseCase.reservar(FECHA)).thenReturn(7);
        when(createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(FECHA, 7, 1,
                new BigDecimal("10102040001"), (byte) 1, 1, "Apertura",
                new BigDecimal("100.00"), null, null, null, null, null, null, null))
                .thenReturn(CuentaMovimiento.builder().cuentaMovimientoId(9L).fechaContable(FECHA)
                        .ordenContable(7).item(1).numeroCuenta(new BigDecimal("10102040001")).debita((byte) 1)
                        .comprobanteId(1).concepto("Apertura").importe(new BigDecimal("100.00")).build());

        var orden = adapter.reservarOrden(FECHA);
        adapter.crearCabecera(FECHA, 7, "Asiento Apertura");
        var linea = adapter.crearLinea(FECHA, 7, 1, new BigDecimal("10102040001"), (byte) 1,
                "Apertura", new BigDecimal("100.00"));

        assertThat(orden).isEqualTo(7);
        assertThat(linea.getNumeroCuenta()).isEqualByComparingTo("10102040001");
        assertThat(linea.getDebita()).isEqualTo((byte) 1);
        assertThat(linea.getImporte()).isEqualByComparingTo("100.00");
        verify(asientoHeaderUseCase).create(FECHA, 7, "Asiento Apertura", null);
    }
}
