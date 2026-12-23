package um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.adapter;

import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaVinculada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosMovimiento;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoSueldosGatewayAdapterTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock AsientoHeaderUseCase asientoHeaderUseCase;
    @Mock DeleteAsientoUseCase deleteAsientoUseCase;
    @Mock FindAllByAsientoUseCase findAllByAsientoUseCase;
    @Mock CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    @Mock GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;
    @Mock ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    @InjectMocks AsientoSueldosGatewayAdapter adapter;

    @Test
    void mapeaCabeceraLineasYCruceDeCuentas() {
        when(asientoHeaderUseCase.find(FECHA, 7)).thenReturn(Optional.of(new AsientoHeaderUseCase.Header(
                3L, FECHA, 7, "Asiento de Sueldos 11/2026", null, null, null)));
        when(deleteAsientoUseCase.deleteAsientoComprobante(FECHA, 7, 1))
                .thenReturn(Optional.of("conflicto"));
        when(findAllByAsientoUseCase.findAllByAsiento(FECHA, 7, 0, 2)).thenReturn(List.of(
                CuentaMovimiento.builder().cuentaMovimientoId(1L).fechaContable(FECHA).ordenContable(7)
                        .item(1).numeroCuenta(new BigDecimal("20101010002")).debita((byte) 1)
                        .comprobanteId(1).concepto("Sueldos").importe(new BigDecimal("100"))
                        .cuenta(CuentaVinculada.builder().numeroCuenta(new BigDecimal("20101010002"))
                                .nombre("Sueldos a pagar").build()).build()));
        when(getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(List.of(new BigDecimal("20101010002"))))
                .thenReturn(List.of(Cuenta.builder().numeroCuenta(new BigDecimal("20101010002")).build()));
        when(reservarOrdenContableUseCase.reservar(FECHA)).thenReturn(7);

        var cabecera = adapter.findCabecera(FECHA, 7).orElseThrow();
        var conflicto = adapter.deleteLineasAsiento(FECHA, 7, 1);
        var lineas = adapter.findMovimientosByAsiento(FECHA, 7, 0, 2);
        var cuentas = adapter.findCuentasExistentes(List.of(new BigDecimal("20101010002")));
        var orden = adapter.reservarOrdenContable(FECHA);

        assertThat(cabecera.asientoId()).isEqualTo(3L);
        assertThat(cabecera.vinculo()).isEqualTo("Asiento de Sueldos 11/2026");
        assertThat(conflicto).contains("conflicto");
        assertThat(lineas).singleElement().satisfies(linea -> {
            assertThat(linea.nombreCuenta()).isEqualTo("Sueldos a pagar");
            assertThat(linea.importe()).isEqualByComparingTo("100");
        });
        assertThat(cuentas).containsExactly(new BigDecimal("20101010002"));
        assertThat(orden).isEqualTo(7);
    }

    @Test
    void creaMovimientoYDelegaCabeceraYReservaDeUso() {
        when(createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(
                FECHA, 7, 1, new BigDecimal("20101010002"), (byte) 0, 1, "Sueldos",
                new BigDecimal("100"), null, null, null, null, null, null, null))
                .thenReturn(CuentaMovimiento.builder().cuentaMovimientoId(9L).fechaContable(FECHA)
                        .ordenContable(7).item(1).numeroCuenta(new BigDecimal("20101010002")).debita((byte) 0)
                        .comprobanteId(1).concepto("Sueldos").importe(new BigDecimal("100")).build());

        var result = adapter.createMovimiento(new AsientoSueldosMovimiento(null, FECHA, 7, 1,
                new BigDecimal("20101010002"), null, (byte) 0, 1, "Sueldos", new BigDecimal("100")));
        adapter.createCabecera(FECHA, 7, "Asiento de Sueldos 11/2026");
        adapter.updateCabecera(3L, FECHA, 7, "Asiento de Sueldos 11/2026", FECHA, 8, 9L);
        adapter.deleteCabecera(3L);
        adapter.registrarUsoOrdenContable(FECHA, 7);

        assertThat(result.cuentaMovimientoId()).isEqualTo(9L);
        verify(asientoHeaderUseCase).create(FECHA, 7, "Asiento de Sueldos 11/2026", null);
        verify(asientoHeaderUseCase).update(3L, FECHA, 7, "Asiento de Sueldos 11/2026", FECHA, 8, 9L);
        verify(asientoHeaderUseCase).deleteById(3L);
        verify(reservarOrdenContableUseCase).registrarUso(FECHA, 7);
    }
}
