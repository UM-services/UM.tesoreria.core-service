package um.tesoreria.core.hexagonal.contable.balance.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException.Codigo;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.CuentaReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.EjercicioReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SaldosCuenta;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosFila;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosRequest;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.ports.out.ContabilidadReportesGateway;
import um.tesoreria.core.hexagonal.contable.balance.domain.service.BalanceFechas;

class SumasSaldosServiceTest {

    private static final BigDecimal CAJA = new BigDecimal("10101010001");
    private static final BigDecimal PROVEEDORES = new BigDecimal("21101010001");
    private static final BigDecimal SIN_MOVIMIENTOS = new BigDecimal("31101010001");
    private static final OffsetDateTime DESDE = fecha(2026, 4, 1);
    private static final OffsetDateTime HASTA = fecha(2026, 4, 30);

    private ContabilidadReportesGateway gateway;
    private SumasSaldosService service;
    private EjercicioReporte ejercicio;

    @BeforeEach
    void setUp() {
        gateway = mock(ContabilidadReportesGateway.class);
        service = new SumasSaldosService(gateway);
        ejercicio = EjercicioReporte.builder().build();
        when(gateway.verifyEjercicio(DESDE, HASTA)).thenReturn(ejercicio);
        when(gateway.findCuentasImputables()).thenReturn(List.of(cuenta(CAJA, "Caja"),
                cuenta(PROVEEDORES, "Proveedores"), cuenta(SIN_MOVIMIENTOS, "Sin movimientos")));
        when(gateway.saldosPorCuenta(ejercicio, DESDE, HASTA)).thenReturn(Map.of(
                BalanceFechas.claveCuenta(CAJA),
                new SaldosCuenta(new BigDecimal("100.50"), new BigDecimal("20.25"), new BigDecimal("30.25"), new BigDecimal("10")),
                BalanceFechas.claveCuenta(PROVEEDORES),
                new SaldosCuenta(BigDecimal.ZERO, new BigDecimal("80"), new BigDecimal("10"), new BigDecimal("40"))));
    }

    @Test
    void cadaCuentaSaleConSuSaldoDeudorOAcreedor() {
        SumasSaldosResponse respuesta = service.consultar(new SumasSaldosRequest(DESDE, HASTA));

        assertThat(respuesta.cuentas()).extracting(SumasSaldosFila::nombre)
                .containsExactly("Caja", "Proveedores", "Sin movimientos");
        SumasSaldosFila caja = respuesta.cuentas().get(0);
        assertThat(caja.saldoDeudor()).isEqualByComparingTo("100.50");
        assertThat(caja.saldoAcreedor()).isEqualByComparingTo("0");
        SumasSaldosFila proveedores = respuesta.cuentas().get(1);
        assertThat(proveedores.saldoDeudor()).isEqualByComparingTo("0");
        assertThat(proveedores.saldoAcreedor()).isEqualByComparingTo("110");
        SumasSaldosFila vacia = respuesta.cuentas().get(2);
        assertThat(vacia.inicialDebitos()).isEqualByComparingTo("0");
        assertThat(vacia.saldoDeudor()).isEqualByComparingTo("0");
        assertThat(vacia.saldoAcreedor()).isEqualByComparingTo("0");
    }

    @Test
    void consultarNoRecalculaGradosNiLimpiaNombres() {
        service.consultar(new SumasSaldosRequest(DESDE, HASTA));

        verify(gateway).verifyEjercicio(DESDE, HASTA);
        verify(gateway).findCuentasImputables();
        verify(gateway).saldosPorCuenta(ejercicio, DESDE, HASTA);
        verifyNoMoreInteractions(gateway);
    }

    @Test
    void losTotalesSumanCadaColumna() {
        SumasSaldosResponse.Totales totales = service.consultar(new SumasSaldosRequest(DESDE, HASTA)).totales();

        assertThat(totales.inicialDebitos()).isEqualByComparingTo("100.50");
        assertThat(totales.inicialCreditos()).isEqualByComparingTo("100.25");
        assertThat(totales.debitos()).isEqualByComparingTo("40.25");
        assertThat(totales.creditos()).isEqualByComparingTo("50");
        assertThat(totales.saldoDeudor()).isEqualByComparingTo("100.50");
        assertThat(totales.saldoAcreedor()).isEqualByComparingTo("110");
    }

    @Test
    void rechazaFechasInvalidas() {
        assertThatThrownBy(() -> service.consultar(new SumasSaldosRequest(null, HASTA)))
                .isInstanceOfSatisfying(MayorConsultaException.class, e -> assertThat(e.getCodigo()).isEqualTo(Codigo.FECHAS_REQUERIDAS));
        assertThatThrownBy(() -> service.consultar(new SumasSaldosRequest(HASTA, DESDE)))
                .isInstanceOfSatisfying(MayorConsultaException.class, e -> assertThat(e.getCodigo()).isEqualTo(Codigo.DESDE_POSTERIOR));
        OffsetDateTime otraHasta = fecha(2027, 4, 30);
        when(gateway.verifyEjercicio(DESDE, otraHasta)).thenReturn(null);
        assertThatThrownBy(() -> service.consultar(new SumasSaldosRequest(DESDE, otraHasta)))
                .isInstanceOfSatisfying(MayorConsultaException.class, e -> assertThat(e.getCodigo()).isEqualTo(Codigo.FUERA_DE_EJERCICIO));
        verify(gateway, never()).saldosPorCuenta(any(), any(), any());
    }

    private static CuentaReporte cuenta(BigDecimal numero, String nombre) {
        return new CuentaReporte(numero, nombre, (byte) 0);
    }

    private static OffsetDateTime fecha(int anio, int mes, int dia) {
        return OffsetDateTime.of(anio, mes, dia, 0, 0, 0, 0, ZoneOffset.UTC);
    }
}
