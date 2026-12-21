package um.tesoreria.core.hexagonal.contable.balance.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException.Codigo;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ComprobanteReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.CuentaReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.EjercicioReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorConsultaRequest;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorConsultaResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorCuentaResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorMovimientoResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.ports.out.ContabilidadReportesGateway;

class MayorConsultaServiceTest {

    private static final BigDecimal CAJA = new BigDecimal("10101010001");
    private static final BigDecimal BANCO = new BigDecimal("10102010001");
    private static final BigDecimal INTEGRADORA = new BigDecimal("10100000000");

    private ContabilidadReportesGateway gateway;
    private MayorConsultaService service;

    private EjercicioReporte ejercicio2025;
    private EjercicioReporte ejercicio2026;

    @BeforeEach
    void setUp() {
        gateway = mock(ContabilidadReportesGateway.class);
        service = new MayorConsultaService(gateway);

        ejercicio2025 = ejercicio(25, "Ejercicio Económico 2025", fecha(2025, 3, 1), fecha(2026, 2, 28));
        ejercicio2026 = ejercicio(26, "Ejercicio Económico 2026", fecha(2026, 3, 1), fecha(2027, 2, 28));
        when(gateway.findAllEjercicios()).thenReturn(List.of(ejercicio2026, ejercicio2025));
        when(gateway.findAllComprobantes()).thenReturn(List.of(new ComprobanteReporte(1, "Factura")));
        when(gateway.findProveedorPagoByFactura(anyLong())).thenReturn(Optional.empty());
        when(gateway.findValorMovimientoByContable(any(), anyInt())).thenReturn(Optional.empty());
    }

    @Test
    void unaCuentaEnUnEjercicioCalculaSaldoInicialAcumuladoYFinal() {
        dado(cuenta(CAJA, 0), saldoInicial(CAJA, ejercicio2026, fecha(2026, 4, 1), "100.00", "40.00"),
                movimiento(CAJA, fecha(2026, 4, 10), 5, 1, "50.00"),
                movimiento(CAJA, fecha(2026, 4, 20), 6, 0, "30.00"));

        MayorConsultaResponse respuesta = service.consultar(
                pedido(fecha(2026, 4, 1), fecha(2026, 6, 30), List.of(CAJA), null, null));

        assertThat(respuesta.cuentas()).hasSize(1);
        MayorCuentaResponse caja = respuesta.cuentas().getFirst();
        assertThat(caja.saldoInicial().saldo()).isEqualByComparingTo("60.00");
        assertThat(caja.movimientos()).extracting(MayorMovimientoResponse::saldo)
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .containsExactly(new BigDecimal("110.00"), new BigDecimal("80.00"));
        assertThat(caja.totalDebe()).isEqualByComparingTo("50.00");
        assertThat(caja.totalHaber()).isEqualByComparingTo("30.00");
        assertThat(caja.saldoFinal()).isEqualByComparingTo("80.00");
        assertThat(caja.movimientos().getFirst().haber()).isNull();
        assertThat(caja.movimientos().get(1).debe()).isNull();
        assertThat(caja.movimientos().getFirst().comprobante()).isEqualTo("Factura");
    }

    @Test
    void unRangoQueCruzaElCierreMantieneElSaldoCorridoEIdentificaElEjercicio() {
        dado(cuenta(CAJA, 0), saldoInicial(CAJA, ejercicio2025, fecha(2025, 12, 1), "0.00", "0.00"),
                movimiento(CAJA, fecha(2026, 2, 27), 8, 1, "100.00"),
                movimiento(CAJA, fecha(2026, 3, 2), 9, 1, "25.00"));

        MayorConsultaResponse respuesta = service.consultar(
                pedido(fecha(2025, 12, 1), fecha(2026, 3, 31), List.of(CAJA), null, null));

        List<MayorMovimientoResponse> movimientos = respuesta.cuentas().getFirst().movimientos();
        assertThat(movimientos).extracting(MayorMovimientoResponse::ejercicioId).containsExactly(25, 26);
        assertThat(movimientos).extracting(MayorMovimientoResponse::ejercicioNombre)
                .containsExactly("Ejercicio Económico 2025", "Ejercicio Económico 2026");
        assertThat(movimientos.get(1).saldo()).isEqualByComparingTo("125.00");
        verify(gateway).saldoInicial(eq(CAJA), eq(ejercicio2025), any());
        verify(gateway, never()).saldoInicial(any(), eq(ejercicio2026), any());
    }

    @Test
    void consultaLosMovimientosSinAsientosDeApertura() {
        dado(cuenta(CAJA, 0), saldoInicial(CAJA, ejercicio2026, fecha(2026, 4, 1), "0", "0"));

        service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30), List.of(CAJA), null, null));

        verify(gateway).findMovimientosCuenta(CAJA, fecha(2026, 4, 1), fecha(2026, 6, 30), (byte) 0);
    }

    @Test
    void rechazaDesdePosteriorAHasta() {
        assertThatThrownBy(() -> service.consultar(
                pedido(fecha(2026, 6, 30), fecha(2026, 4, 1), List.of(CAJA), null, null)))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.DESDE_POSTERIOR));
        verify(gateway, never()).findCuentaByNumero(any());
    }

    @Test
    void rechazaPedidoSinFechas() {
        assertThatThrownBy(() -> service.consultar(pedido(null, null, List.of(CAJA), null, null)))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.FECHAS_REQUERIDAS));
    }

    @Test
    void rechazaFechasFueraDeTodoEjercicio() {
        assertThatThrownBy(() -> service.consultar(
                pedido(fecha(2024, 1, 1), fecha(2024, 2, 1), List.of(CAJA), null, null)))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.FUERA_DE_EJERCICIO));
        assertThatThrownBy(() -> service.consultar(
                pedido(fecha(2026, 4, 1), fecha(2028, 1, 1), List.of(CAJA), null, null)))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.FUERA_DE_EJERCICIO));
    }

    @Test
    void rechazaEjerciciosNoConsecutivos() {
        EjercicioReporte ejercicio2028 = ejercicio(28, "Ejercicio Económico 2028", fecha(2028, 3, 1), fecha(2029, 2, 28));
        when(gateway.findAllEjercicios()).thenReturn(List.of(ejercicio2028, ejercicio2026, ejercicio2025));

        assertThatThrownBy(() -> service.consultar(
                pedido(fecha(2026, 4, 1), fecha(2028, 4, 1), List.of(CAJA), null, null)))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.EJERCICIOS_NO_CONSECUTIVOS));
    }

    @Test
    void unaListaDeCuentasDevuelveUnBloquePorCuentaOrdenado() {
        dado(cuenta(CAJA, 0), saldoInicial(CAJA, ejercicio2026, fecha(2026, 4, 1), "0", "0"));
        dado(cuenta(BANCO, 0), saldoInicial(BANCO, ejercicio2026, fecha(2026, 4, 1), "0", "0"));

        MayorConsultaResponse respuesta = service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30),
                List.of(BANCO, CAJA, new BigDecimal("10102010001.0")), null, null));

        assertThat(respuesta.cuentas()).extracting(MayorCuentaResponse::numeroCuenta)
                .containsExactly(CAJA, BANCO);
    }

    @Test
    void unRangoDeCuentasIncluyeSoloLasImputablesDelIntervalo() {
        CuentaReporte cajaCuenta = cuenta(CAJA, 0);
        CuentaReporte bancoCuenta = cuenta(BANCO, 0);
        CuentaReporte integradora = cuenta(INTEGRADORA, 1);
        CuentaReporte fuera = cuenta(new BigDecimal("20101010001"), 0);
        when(gateway.findAllCuentas()).thenReturn(List.of(fuera, bancoCuenta, integradora, cajaCuenta));
        dado(cajaCuenta, saldoInicial(CAJA, ejercicio2026, fecha(2026, 4, 1), "0", "0"));
        dado(bancoCuenta, saldoInicial(BANCO, ejercicio2026, fecha(2026, 4, 1), "0", "0"));

        MayorConsultaResponse respuesta = service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30),
                null, new BigDecimal("10100000000"), new BigDecimal("10199999999")));

        assertThat(respuesta.cuentas()).extracting(MayorCuentaResponse::numeroCuenta)
                .containsExactly(CAJA, BANCO);
    }

    @Test
    void unRangoSinCuentasSeRechaza() {
        when(gateway.findAllCuentas()).thenReturn(List.of(cuenta(INTEGRADORA, 1)));

        assertThatThrownBy(() -> service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30),
                null, new BigDecimal("10100000000"), new BigDecimal("10199999999"))))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.RANGO_SIN_CUENTAS));
    }

    @Test
    void rechazaSeleccionAmbiguaOVacia() {
        assertThatThrownBy(() -> service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30),
                List.of(CAJA), CAJA, BANCO)))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.SELECCION_INVALIDA));
        assertThatThrownBy(() -> service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30),
                null, null, null)))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.SELECCION_INVALIDA));
        assertThatThrownBy(() -> service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30),
                null, BANCO, CAJA)))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.SELECCION_INVALIDA));
    }

    @Test
    void ceroEnElRangoDeCuentasSeTomaComoNoEnviado() {
        dado(cuenta(CAJA, 0), saldoInicial(CAJA, ejercicio2026, fecha(2026, 4, 1), "0", "0"));

        MayorConsultaResponse respuesta = service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30),
                List.of(CAJA), BigDecimal.ZERO, BigDecimal.ZERO));

        assertThat(respuesta.cuentas()).extracting(MayorCuentaResponse::numeroCuenta).containsExactly(CAJA);
    }

    @Test
    void rechazaUnaCuentaInexistente() {
        when(gateway.findCuentaByNumero(CAJA)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30),
                List.of(CAJA), null, null)))
                .isInstanceOfSatisfying(MayorConsultaException.class, e -> {
                    assertThat(e.getCodigo()).isEqualTo(Codigo.CUENTA_INEXISTENTE);
                    assertThat(e.getMessage()).contains("10101010001");
                });
    }

    @Test
    void unMovimientoSinOrdenDePagoNiValorDejaEsosDatosVacios() {
        dado(cuenta(CAJA, 0), saldoInicial(CAJA, ejercicio2026, fecha(2026, 4, 1), "0", "0"),
                movimiento(CAJA, fecha(2026, 4, 10), 5, 1, "10.00"));

        MayorMovimientoResponse linea = service.consultar(
                        pedido(fecha(2026, 4, 1), fecha(2026, 6, 30), List.of(CAJA), null, null))
                .cuentas().getFirst().movimientos().getFirst();

        assertThat(linea.ordenPago()).isNull();
        assertThat(linea.beneficiario()).isNull();
        assertThat(linea.ordenPagoValor()).isNull();
        assertThat(linea.valor()).isNull();
        assertThat(linea.numeroValor()).isNull();
        assertThat(linea.importeValor()).isNull();
    }

    @Test
    void siElPeriodoArrancaConElEjercicioLaAperturaEsElPrimerMovimientoYElSaldoInicialEsCero() {
        dado(cuenta(CAJA, 0), saldoInicial(CAJA, ejercicio2026, fecha(2026, 3, 1), "999.00", "0.00"),
                movimiento(CAJA, fecha(2026, 3, 2), 5, 1, "10.00"));
        when(gateway.findMovimientosCuenta(eq(CAJA), any(), any(), eq((byte) 1)))
                .thenReturn(List.of(movimiento(CAJA, fecha(2026, 3, 1), 1, 1, "100.00")));

        MayorCuentaResponse caja = service.consultar(
                pedido(fecha(2026, 3, 1), fecha(2026, 3, 31), List.of(CAJA), null, null)).cuentas().getFirst();

        assertThat(caja.saldoInicial().saldo()).isEqualByComparingTo("0.00");
        assertThat(caja.movimientos()).extracting(MayorMovimientoResponse::ordenContable).containsExactly(1, 5);
        assertThat(caja.movimientos()).extracting(MayorMovimientoResponse::saldo)
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .containsExactly(new BigDecimal("100.00"), new BigDecimal("110.00"));
        assertThat(caja.totalDebe()).isEqualByComparingTo("110.00");
        assertThat(caja.saldoFinal()).isEqualByComparingTo("110.00");
        verify(gateway, never()).saldoInicial(any(), any(), any());
    }

    @Test
    void siElPeriodoArrancaDespuesDelInicioLaAperturaNoSeListaComoMovimiento() {
        dado(cuenta(CAJA, 0), saldoInicial(CAJA, ejercicio2026, fecha(2026, 4, 1), "100.00", "0.00"));

        service.consultar(pedido(fecha(2026, 4, 1), fecha(2026, 6, 30), List.of(CAJA), null, null));

        verify(gateway, never()).findMovimientosCuenta(any(), any(), any(), eq((byte) 1));
    }

    private void dado(CuentaReporte cuenta, List<BigDecimal> iniciales, MovimientoReporte... movimientos) {
        when(gateway.findCuentaByNumero(cuenta.numeroCuenta())).thenReturn(Optional.of(cuenta));
        when(gateway.saldoInicial(eq(cuenta.numeroCuenta()), any(EjercicioReporte.class), any()))
                .thenReturn(iniciales);
        when(gateway.findMovimientosCuenta(eq(cuenta.numeroCuenta()), any(), any(), eq((byte) 0)))
                .thenReturn(List.of(movimientos));
    }

    private static List<BigDecimal> saldoInicial(BigDecimal cuenta, EjercicioReporte ejercicio, OffsetDateTime desde,
                                                 String debe, String haber) {
        return List.of(new BigDecimal(debe), new BigDecimal(haber));
    }

    private static CuentaReporte cuenta(BigDecimal numero, int integradora) {
        return new CuentaReporte(numero, "Cuenta " + numero.toPlainString(), (byte) integradora);
    }

    private static MovimientoReporte movimiento(BigDecimal cuenta, OffsetDateTime fecha, int orden, int debita,
                                                String importe) {
        return MovimientoReporte.builder().fechaContable(fecha).ordenContable(orden)
                .debita((byte) debita).importe(new BigDecimal(importe)).comprobanteId(1)
                .concepto("Concepto " + orden).proveedorMovimientoId(100L + orden).build();
    }

    private static EjercicioReporte ejercicio(int id, String nombre, OffsetDateTime inicio, OffsetDateTime fin) {
        return EjercicioReporte.builder().ejercicioId(id).nombre(nombre)
                .fechaInicio(inicio.toLocalDate()).fechaFinal(fin.toLocalDate()).build();
    }

    private static MayorConsultaRequest pedido(OffsetDateTime desde, OffsetDateTime hasta, List<BigDecimal> cuentas,
                                               BigDecimal cuentaDesde, BigDecimal cuentaHasta) {
        return new MayorConsultaRequest(desde, hasta, cuentas, cuentaDesde, cuentaHasta);
    }

    private static OffsetDateTime fecha(int anio, int mes, int dia) {
        return OffsetDateTime.of(anio, mes, dia, 0, 0, 0, 0, ZoneOffset.UTC);
    }
}
