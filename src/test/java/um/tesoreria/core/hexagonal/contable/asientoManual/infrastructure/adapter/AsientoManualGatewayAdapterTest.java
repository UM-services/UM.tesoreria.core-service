package um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.adapter;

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
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.CuentaManual;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByFechaUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoManualGatewayAdapterTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 17, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock GetEjercicioByFechaUseCase getEjercicioByFechaUseCase;
    @Mock AsientoHeaderUseCase asientoHeaderUseCase;
    @Mock FindAllByAsientoUseCase findAllByAsientoUseCase;
    @Mock GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;
    @Mock CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    @Mock DeleteAsientoUseCase deleteAsientoUseCase;
    @Mock ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    @InjectMocks AsientoManualGatewayAdapter adapter;

    @Test
    void mapeaEjercicioCabeceraMovimientosYCuentas() {
        when(getEjercicioByFechaUseCase.getEjercicioByFecha(FECHA.toLocalDate())).thenReturn(Optional.of(
                Ejercicio.builder().ejercicioId(15).bloqueado((byte) 1).build()));
        when(asientoHeaderUseCase.find(FECHA, 7)).thenReturn(Optional.of(new AsientoHeaderUseCase.Header(
                3L, FECHA, 7, "Registro de Asiento", null, null, null)));
        when(findAllByAsientoUseCase.findAllByAsiento(FECHA, 7, 0, 2)).thenReturn(List.of(
                CuentaMovimiento.builder().numeroCuenta(new BigDecimal("10102040001"))
                        .debita((byte) 1).importe(new BigDecimal("100.00")).comprobanteId(1)
                        .cuenta(CuentaVinculada.builder().numeroCuenta(new BigDecimal("10102040001"))
                                .nombre("Banco").build()).build()));
        when(getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(List.of(new BigDecimal("10102040001"))))
                .thenReturn(List.of(Cuenta.builder().numeroCuenta(new BigDecimal("10102040001"))
                        .nombre("Banco").build()));

        var ejercicio = adapter.findEjercicioByFecha(FECHA.toLocalDate()).orElseThrow();
        var cabecera = adapter.findCabecera(FECHA, 7).orElseThrow();
        var movimientos = adapter.findMovimientos(FECHA, 7, 0, 2);
        var cuentasVacias = adapter.findCuentas(List.of());
        var cuentas = adapter.findCuentas(List.of(new BigDecimal("10102040001")));

        assertThat(ejercicio.bloqueado()).isEqualTo((byte) 1);
        assertThat(cabecera.asientoId()).isEqualTo(3L);
        assertThat(cabecera.vinculo()).isEqualTo("Registro de Asiento");
        assertThat(movimientos).singleElement().satisfies(movimiento -> {
            assertThat(movimiento.getComprobanteId()).isEqualTo(1);
            assertThat(movimiento.getCuentaNombre()).isEqualTo("Banco");
        });
        assertThat(cuentasVacias).isEmpty();
        assertThat(cuentas).containsExactly(new CuentaManual(
                new BigDecimal("10102040001"), "Banco"));
    }

    @Test
    void delegaCabeceraLineaBorradoReservaYUso() {
        when(deleteAsientoUseCase.deleteAsientoComprobante(FECHA, 7, 1))
                .thenReturn(Optional.of("conflicto"));
        when(reservarOrdenContableUseCase.reservar(FECHA)).thenReturn(9);
        when(createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(FECHA, 9, 1,
                new BigDecimal("10102040001"), (byte) 1, 1, "Ajuste",
                new BigDecimal("100.00"), null, null, null, null, null, null, null))
                .thenReturn(CuentaMovimiento.builder().numeroCuenta(new BigDecimal("10102040001"))
                        .debita((byte) 1).importe(new BigDecimal("100.00")).comprobanteId(1).build());

        adapter.crearCabecera(FECHA, 9, "Registro de Asiento");
        var conflicto = adapter.eliminarLineas(FECHA, 7, 1);
        adapter.eliminarCabecera(3L);
        var orden = adapter.reservarOrden(FECHA);
        var linea = adapter.crearLinea(FECHA, 9, 1, new BigDecimal("10102040001"), (byte) 1,
                "Ajuste", new BigDecimal("100.00"));
        adapter.registrarUso(FECHA, 9);

        assertThat(conflicto).contains("conflicto");
        assertThat(orden).isEqualTo(9);
        assertThat(linea.getNumeroCuenta()).isEqualByComparingTo("10102040001");
        verify(asientoHeaderUseCase).create(FECHA, 9, "Registro de Asiento", null);
        verify(asientoHeaderUseCase).deleteById(3L);
        verify(reservarOrdenContableUseCase).registrarUso(FECHA, 9);
    }
}
