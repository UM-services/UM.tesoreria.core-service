package um.tesoreria.core.hexagonal.contable.balance.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException.Codigo;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ComprobanteReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.CuentaReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.EjercicioReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ProveedorMovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ProveedorPagoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosFila;
import um.tesoreria.core.hexagonal.contable.balance.domain.ports.out.ContabilidadReportesGateway;

class BalanceServiceExcelTest {

    private static final int RANGOS = 6;
    private static final int PEDIDOS_POR_RANGO = 5;

    private ContabilidadReportesGateway gateway;
    private SumasSaldosService sumasSaldos;
    private BalanceService service;
    private EjercicioReporte ejercicio;

    @BeforeEach
    void setUp() {
        gateway = mock(ContabilidadReportesGateway.class);
        sumasSaldos = mock(SumasSaldosService.class);
        service = new BalanceService(gateway, sumasSaldos);
        ejercicio = EjercicioReporte.builder().build();
    }

    @Test
    void sumasSaldosFueraDeEjercicioSeRechaza() {
        OffsetDateTime desde = fecha(2025, 12, 1);
        OffsetDateTime hasta = fecha(2026, 2, 1);
        when(gateway.verifyEjercicio(desde, hasta)).thenReturn(null);

        assertThatThrownBy(() -> service.makeSumasSaldos(desde, hasta))
                .isInstanceOfSatisfying(MayorConsultaException.class, e -> {
                    assertThat(e.getCodigo()).isEqualTo(Codigo.FUERA_DE_EJERCICIO);
                    assertThat(e.getMessage()).isEqualTo("Desde y hasta deben pertenecer al mismo ejercicio");
                });
        verify(sumasSaldos, never()).filas(any(), any(), any());
    }

    @Test
    void rangoInvertidoSeRechazaComoEnElJson() {
        OffsetDateTime desde = fecha(2026, 3, 31);
        OffsetDateTime hasta = fecha(2026, 3, 1);

        assertThatThrownBy(() -> service.makeSumasSaldos(desde, hasta))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.DESDE_POSTERIOR));
        assertThatThrownBy(() -> service.makeMayor(BigDecimal.ONE, desde, hasta))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.DESDE_POSTERIOR));
        verify(gateway, never()).verifyEjercicio(any(), any());
    }

    @Test
    void cuentaInexistenteSeRechazaComoEnElJson() {
        OffsetDateTime desde = fecha(2026, 3, 1);
        OffsetDateTime hasta = fecha(2026, 3, 31);
        when(gateway.verifyEjercicio(desde, hasta)).thenReturn(ejercicio);

        assertThatThrownBy(() -> service.makeMayor(BigDecimal.valueOf(99999999999L), desde, hasta))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.CUENTA_INEXISTENTE));
    }

    @Test
    void mayorFueraDeEjercicioSeRechaza() {
        OffsetDateTime desde = fecha(2025, 12, 1);
        OffsetDateTime hasta = fecha(2026, 2, 1);
        when(gateway.verifyEjercicio(desde, hasta)).thenReturn(null);

        assertThatThrownBy(() -> service.makeMayor(BigDecimal.ONE, desde, hasta))
                .isInstanceOfSatisfying(MayorConsultaException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo(Codigo.FUERA_DE_EJERCICIO));
        verify(gateway, never()).saldoInicial(any(), any(), any());
    }

    @Test
    void sumasSaldosSimultaneosDevuelvenCadaUnoSuLibro() throws Exception {
        for (int rango = 0; rango < RANGOS; rango++) {
            OffsetDateTime desde = fecha(2026, rango + 1, 1);
            OffsetDateTime hasta = fecha(2026, rango + 1, 28);
            when(gateway.verifyEjercicio(desde, hasta)).thenReturn(ejercicio);
            List<SumasSaldosFila> filas = new ArrayList<>();
            for (int cuenta = 0; cuenta <= rango * 40; cuenta++) {
                BigDecimal importe = BigDecimal.valueOf(rango * 1000L + cuenta);
                filas.add(new SumasSaldosFila(BigDecimal.valueOf(10101010000L + cuenta), "Cuenta " + rango + "-" + cuenta,
                        importe, BigDecimal.ZERO, importe, BigDecimal.ONE, importe, BigDecimal.ZERO));
            }
            when(sumasSaldos.filas(ejercicio, desde, hasta)).thenReturn(filas);
        }

        verificarSimultaneos(rango -> service.makeSumasSaldos(fecha(2026, rango + 1, 1), fecha(2026, rango + 1, 28)));
    }

    @Test
    void mayoresSimultaneosDevuelvenCadaUnoSuLibro() throws Exception {
        for (int rango = 0; rango < RANGOS; rango++) {
            BigDecimal numeroCuenta = BigDecimal.valueOf(10101010000L + rango);
            OffsetDateTime desde = fecha(2026, rango + 1, 1);
            OffsetDateTime hasta = fecha(2026, rango + 1, 28);
            when(gateway.verifyEjercicio(desde, hasta)).thenReturn(ejercicio);
            when(gateway.findCuentaByNumero(numeroCuenta)).thenReturn(Optional.of(
                    new CuentaReporte(numeroCuenta, "Cuenta " + rango, (byte) 0)));
            when(gateway.saldoInicial(numeroCuenta, ejercicio, desde))
                    .thenReturn(List.of(BigDecimal.valueOf(rango * 100L), BigDecimal.valueOf(rango)));
            when(gateway.findAllComprobantes()).thenReturn(List.of());
            when(gateway.findMovimientosCuenta(numeroCuenta, desde, hasta, (byte) 0)).thenReturn(List.of());
        }

        verificarSimultaneos(rango -> service.makeMayor(BigDecimal.valueOf(10101010000L + rango),
                fecha(2026, rango + 1, 1), fecha(2026, rango + 1, 28)));
    }

    @Test
    void mayorConComprobanteInexistenteDejaLaCeldaVacia() throws Exception {
        List<Object> fila = filaDelMovimiento(movimiento().comprobanteId(999).build(), List.of());

        assertThat(fila).contains("4=Concepto de prueba", "7=150.0").noneMatch(celda -> celda.toString().startsWith("2="));
    }

    @Test
    void mayorConProveedorInexistenteDejaLaCeldaVacia() throws Exception {
        List<Object> fila = filaDelMovimiento(movimiento().proveedorId(8).proveedorRazonSocial(null).build(), List.of());

        assertThat(fila).contains("2=Factura B", "4=Concepto de prueba").noneMatch(celda -> celda.toString().startsWith("3="));
    }

    @Test
    void mayorConPagoSinOrdenDePagoDejaLasCeldasVacias() throws Exception {
        ProveedorPagoReporte pago = new ProveedorPagoReporte(null);
        List<Object> fila = filaDelMovimiento(movimiento().proveedorMovimientoId(55L).build(), List.of(pago));

        assertThat(fila).contains("2=Factura B", "4=Concepto de prueba")
                .noneMatch(celda -> celda.toString().startsWith("5=") || celda.toString().startsWith("6="));
    }

    @Test
    void mayorConOrdenDePagoSinComprobanteConservaElRestoDeLaOrden() throws Exception {
        ProveedorPagoReporte pago = new ProveedorPagoReporte(55L);
        when(gateway.findProveedorMovimiento(55L)).thenReturn(Optional.of(
                new ProveedorMovimientoReporte(14, 126L, "Beneficiario SA", null)));
        List<Object> fila = filaDelMovimiento(movimiento().proveedorMovimientoId(55L).build(), List.of(pago));

        assertThat(fila).contains("5= / 14 / 126", "6=Beneficiario SA");
    }

    @Test
    void mayorConDatosCompletosLlenaProveedorYOrdenDePago() throws Exception {
        when(gateway.findProveedorMovimiento(55L)).thenReturn(Optional.of(
                new ProveedorMovimientoReporte(14, 126L, "Beneficiario SA", "Orden de Pago")));
        ProveedorPagoReporte pago = new ProveedorPagoReporte(55L);
        MovimientoReporte movimiento = movimiento().proveedorId(8).proveedorRazonSocial("Emergencia SRL")
                .proveedorMovimientoId(55L).build();

        assertThat(filaDelMovimiento(movimiento, List.of(pago)))
                .contains("2=Factura B", "3=Emergencia SRL", "5=Orden de Pago / 14 / 126", "6=Beneficiario SA");
    }

    @Test
    void mayorSinFacturaNoBuscaPagos() throws Exception {
        ProveedorPagoReporte ajeno = new ProveedorPagoReporte(55L);
        List<Object> fila = filaDelMovimiento(movimiento().build(), List.of(ajeno));

        assertThat(fila).noneMatch(celda -> celda.toString().startsWith("5=") || celda.toString().startsWith("6="));
        verify(gateway, never()).findProveedorPagoByFactura(any());
    }

    private static MovimientoReporte.MovimientoReporteBuilder movimiento() {
        return MovimientoReporte.builder().fechaContable(fecha(2026, 3, 2)).ordenContable(7).comprobanteId(1)
                .concepto("Concepto de prueba").importe(BigDecimal.valueOf(150)).debita((byte) 1);
    }

    private List<Object> filaDelMovimiento(MovimientoReporte movimiento,
                                            List<ProveedorPagoReporte> pagosDeLaFactura) throws Exception {
        BigDecimal numeroCuenta = BigDecimal.valueOf(20101090099L);
        OffsetDateTime desde = fecha(2026, 3, 1);
        OffsetDateTime hasta = fecha(2026, 3, 31);
        when(gateway.verifyEjercicio(desde, hasta)).thenReturn(ejercicio);
        when(gateway.findCuentaByNumero(numeroCuenta)).thenReturn(Optional.of(
                new CuentaReporte(numeroCuenta, "Obligaciones", (byte) 0)));
        when(gateway.saldoInicial(numeroCuenta, ejercicio, desde))
                .thenReturn(List.of(BigDecimal.ZERO, BigDecimal.ZERO));
        when(gateway.findAllComprobantes()).thenReturn(List.of(new ComprobanteReporte(1, "Factura B")));
        when(gateway.findMovimientosCuenta(numeroCuenta, desde, hasta, (byte) 0)).thenReturn(List.of(movimiento));
        when(gateway.findProveedorPagoByFactura(any())).thenReturn(pagosDeLaFactura.stream().findFirst());
        when(gateway.findValorMovimientoByContable(any(), any())).thenReturn(Optional.empty());

        List<List<Object>> filas = leer(service.makeMayor(numeroCuenta, desde, hasta));
        return filas.stream().filter(f -> f.contains("4=Concepto de prueba")).findFirst().orElseThrow();
    }

    private static void verificarSimultaneos(Function<Integer, byte[]> pedido) throws Exception {
        List<List<List<Object>>> solos = new ArrayList<>();
        for (int rango = 0; rango < RANGOS; rango++) {
            solos.add(leer(pedido.apply(rango)));
        }
        assertThat(solos).doesNotHaveDuplicates();

        int total = RANGOS * PEDIDOS_POR_RANGO;
        ExecutorService pool = Executors.newFixedThreadPool(total);
        try {
            CountDownLatch largada = new CountDownLatch(1);
            List<Future<byte[]>> respuestas = new ArrayList<>();
            for (int i = 0; i < total; i++) {
                int rango = i % RANGOS;
                Callable<byte[]> tarea = () -> {
                    largada.await();
                    return pedido.apply(rango);
                };
                respuestas.add(pool.submit(tarea));
            }
            largada.countDown();
            for (int i = 0; i < total; i++) {
                assertThat(leer(respuestas.get(i).get(60, TimeUnit.SECONDS))).as("pedido %d", i)
                        .isEqualTo(solos.get(i % RANGOS));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    private static List<List<Object>> leer(byte[] contenido) throws Exception {
        assertThat(contenido).isNotEmpty();
        try (var book = new XSSFWorkbook(new ByteArrayInputStream(contenido))) {
            assertThat(book.getNumberOfSheets()).isEqualTo(1);
            List<List<Object>> filas = new ArrayList<>();
            for (var row : book.getSheetAt(0)) {
                List<Object> valores = new ArrayList<>();
                for (var cell : row) {
                    valores.add(cell.getColumnIndex() + "=" + (cell.getCellType() == CellType.NUMERIC
                            ? cell.getNumericCellValue() : cell.getStringCellValue()));
                }
                filas.add(valores);
            }
            return filas;
        }
    }

    private static OffsetDateTime fecha(int anio, int mes, int dia) {
        return OffsetDateTime.of(anio, mes, dia, 0, 0, 0, 0, ZoneOffset.UTC);
    }
}
