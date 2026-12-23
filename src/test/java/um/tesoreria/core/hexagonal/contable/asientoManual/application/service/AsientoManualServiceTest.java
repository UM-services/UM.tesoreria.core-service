package um.tesoreria.core.hexagonal.contable.asientoManual.application.service;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.asientoManual.application.exception.AsientoManualConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoManual.application.exception.AsientoManualException;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualLinea;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualResultado;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.CabeceraManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.EjercicioManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.MovimientoManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.ports.out.AsientoManualGateway;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoManualServiceTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 17, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock AsientoManualGateway gateway;

    AsientoManualService service;

    @BeforeEach
    void preparar() {
        service = new AsientoManualService(gateway);
        lenient().when(gateway.findCuentas(any())).thenReturn(List.of());
        lenient().when(gateway.crearLinea(any(), any(), any(), any(), any(), any(), any()))
                .thenAnswer(invocacion -> MovimientoManual.builder()
                        .numeroCuenta(invocacion.getArgument(3))
                        .debita(invocacion.getArgument(4))
                        .importe(invocacion.getArgument(6))
                        .comprobanteId(1)
                        .build());
    }

    private void ejercicioHabilitado() {
        when(gateway.findEjercicioByFecha(FECHA.toLocalDate()))
                .thenReturn(Optional.of(new EjercicioManual((byte) 0)));
    }

    private List<AsientoManualLinea> lineas() {
        return List.of(
                new AsientoManualLinea(new BigDecimal("10102040001"), null, (byte) 1, new BigDecimal("100.00")),
                new AsientoManualLinea(new BigDecimal("30101020002"), null, (byte) 0, new BigDecimal("100.00")));
    }

    @Test
    void registraConOrdenReservadoYCabeceraPropia() {
        ejercicioHabilitado();
        when(gateway.reservarOrden(FECHA)).thenReturn(7);

        AsientoManualResultado resultado = service.registrar(FECHA, null, "Ajuste", lineas());

        assertThat(resultado.orden()).isEqualTo(7);
        assertThat(resultado.totalDebe()).isEqualByComparingTo("100.00");
        assertThat(resultado.totalHaber()).isEqualByComparingTo("100.00");
        assertThat(resultado.cuadra()).isTrue();
        verify(gateway).crearCabecera(FECHA, 7, "Registro de Asiento");
        verify(gateway, org.mockito.Mockito.times(2)).crearLinea(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void conNumeroManualLibreNoReservaYRegistraUso() {
        ejercicioHabilitado();
        when(gateway.findCabecera(FECHA, 9)).thenReturn(Optional.empty());
        when(gateway.findMovimientos(FECHA, 9, 0, 2)).thenReturn(List.of());

        AsientoManualResultado resultado = service.registrar(FECHA, 9, "Ajuste", lineas());

        assertThat(resultado.orden()).isEqualTo(9);
        verify(gateway, never()).reservarOrden(any());
        verify(gateway).registrarUso(FECHA, 9);
    }

    @Test
    void conNumeroManualOcupadoRechaza() {
        ejercicioHabilitado();
        when(gateway.findCabecera(FECHA, 9)).thenReturn(Optional.of(
                new CabeceraManual(1L, "Registro de Asiento")));

        assertThatThrownBy(() -> service.registrar(FECHA, 9, "Ajuste", lineas()))
                .isInstanceOf(AsientoManualException.class)
                .hasMessageContaining("ya existe");

        verify(gateway, never()).reservarOrden(any());
        verify(gateway, never()).crearCabecera(any(), any(), any());
    }

    @Test
    void ejercicioBloqueadoRechaza() {
        when(gateway.findEjercicioByFecha(FECHA.toLocalDate()))
                .thenReturn(Optional.of(new EjercicioManual((byte) 1)));

        assertThatThrownBy(() -> service.registrar(FECHA, null, "Ajuste", lineas()))
                .isInstanceOf(AsientoManualException.class)
                .hasMessageContaining("bloqueado");

        verify(gateway, never()).reservarOrden(any());
    }

    @Test
    void importaPlanillaConEncabezadosCuentaDebeHaber() throws Exception {
        byte[] archivo;
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            var hoja = workbook.createSheet("Asiento");
            var encabezado = hoja.createRow(0);
            encabezado.createCell(0).setCellValue("cuenta");
            encabezado.createCell(1).setCellValue("debe");
            encabezado.createCell(2).setCellValue("haber");
            var fila1 = hoja.createRow(1);
            fila1.createCell(0).setCellValue(10102040001d);
            fila1.createCell(1).setCellValue(150.0);
            var fila2 = hoja.createRow(2);
            fila2.createCell(0).setCellValue(30101020002d);
            fila2.createCell(2).setCellValue(150.0);
            workbook.write(salida);
            archivo = salida.toByteArray();
        }

        List<AsientoManualLinea> lineas = service.importar(new ByteArrayInputStream(archivo));

        assertThat(lineas).hasSize(2);
        assertThat(lineas.get(0).numeroCuenta()).isEqualByComparingTo("10102040001");
        assertThat(lineas.get(0).debita()).isEqualTo((byte) 1);
        assertThat(lineas.get(0).importe()).isEqualByComparingTo("150.0");
        assertThat(lineas.get(1).debita()).isEqualTo((byte) 0);
    }

    @Test
    void consultaInexistenteDevuelveError() {
        when(gateway.findCabecera(FECHA, 7)).thenReturn(Optional.empty());
        when(gateway.findMovimientos(FECHA, 7, 0, 2)).thenReturn(List.of());

        assertThatThrownBy(() -> service.consultar(FECHA, 7))
                .isInstanceOf(AsientoManualException.class)
                .hasMessageContaining("No existe");
    }

    @Test
    void eliminaSoloElAsientoManual() {
        ejercicioHabilitado();
        when(gateway.findCabecera(FECHA, 7)).thenReturn(Optional.of(
                new CabeceraManual(3L, "Registro de Asiento")));
        when(gateway.eliminarLineas(FECHA, 7, 1)).thenReturn(Optional.empty());

        service.eliminar(FECHA, 7);

        verify(gateway).eliminarLineas(FECHA, 7, 1);
        verify(gateway).eliminarCabecera(3L);
    }

    @Test
    void eliminarConLineasAjenasTraduceConflicto() {
        ejercicioHabilitado();
        when(gateway.findCabecera(FECHA, 7)).thenReturn(Optional.of(
                new CabeceraManual(3L, "Registro de Asiento")));
        when(gateway.eliminarLineas(FECHA, 7, 1)).thenReturn(Optional.of("El asiento tiene líneas de otro comprobante"));

        assertThatThrownBy(() -> service.eliminar(FECHA, 7))
                .isInstanceOf(AsientoManualConflictoException.class)
                .hasMessageContaining("otro comprobante");

        verify(gateway, never()).eliminarCabecera(any());
    }
}
