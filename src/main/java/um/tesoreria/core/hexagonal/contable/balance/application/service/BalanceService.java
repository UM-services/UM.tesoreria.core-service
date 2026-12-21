package um.tesoreria.core.hexagonal.contable.balance.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException.Codigo;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ComprobanteReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.CuentaReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.EjercicioReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosFila;
import um.tesoreria.core.hexagonal.contable.balance.domain.ports.out.ContabilidadReportesGateway;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class BalanceService {

    private final ContabilidadReportesGateway gateway;
    private final SumasSaldosService sumasSaldosService;

    public byte[] makeSumasSaldos(OffsetDateTime desde, OffsetDateTime hasta) {
        EjercicioReporte ejercicio = ejercicioDe(desde, hasta);
        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);

        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        Sheet sheet = book.createSheet("Balance");
        Row row = null;
        int filaExcel = -1;
        row = sheet.createRow(++filaExcel);
        this.setCellString(row, 0, "Desde " + format.format(desde), style_normal);
        row = sheet.createRow(++filaExcel);
        this.setCellString(row, 0, "Hasta " + format.format(hasta), style_normal);
        row = sheet.createRow(++filaExcel);
        this.setCellString(row, 0, "#Cuenta", style_normal);
        this.setCellString(row, 1, "Cuenta", style_normal);
        this.setCellString(row, 2, "S.Inicial Débitos", style_normal);
        this.setCellString(row, 3, "S.Inicial Créditos", style_normal);
        this.setCellString(row, 4, "Débitos", style_normal);
        this.setCellString(row, 5, "Créditos", style_normal);
        this.setCellString(row, 6, "Saldo Deudor", style_normal);
        this.setCellString(row, 7, "Saldo Acreedor", style_normal);

        for (SumasSaldosFila fila : sumasSaldosService.filas(ejercicio, desde, hasta)) {
            row = sheet.createRow(++filaExcel);
            this.setCellBigDecimal(row, 0, fila.numeroCuenta(), style_normal);
            this.setCellString(row, 1, fila.nombre(), style_normal);
            this.setCellBigDecimal(row, 2, fila.inicialDebitos(), style_normal);
            this.setCellBigDecimal(row, 3, fila.inicialCreditos(), style_normal);
            this.setCellBigDecimal(row, 4, fila.debitos(), style_normal);
            this.setCellBigDecimal(row, 5, fila.creditos(), style_normal);
            this.setCellBigDecimal(row, 6, fila.saldoDeudor(), style_normal);
            this.setCellBigDecimal(row, 7, fila.saldoAcreedor(), style_normal);
        }
        for (int column = 0; column < sheet.getRow(2).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);
        return toBytes(book);
    }

    public byte[] makeMayor(BigDecimal numeroCuenta, OffsetDateTime desde, OffsetDateTime hasta) {
        EjercicioReporte ejercicio = ejercicioDe(desde, hasta);
        CuentaReporte cuenta = gateway.findCuentaByNumero(numeroCuenta)
                .orElseThrow(() -> new MayorConsultaException(Codigo.CUENTA_INEXISTENTE,
                        "No existe la cuenta " + numeroCuenta.toPlainString()));
        Map<Integer, ComprobanteReporte> comprobantes = gateway.findAllComprobantes().stream()
                .collect(Collectors.toMap(ComprobanteReporte::comprobanteId, Function.identity(),
                        (comprobante, replacement) -> comprobante));

        Workbook book = new XSSFWorkbook();
        CellStyle style_normal = book.createCellStyle();
        Font font_normal = book.createFont();
        font_normal.setBold(false);
        style_normal.setFont(font_normal);
        CellStyle style_bold = book.createCellStyle();
        Font font_bold = book.createFont();
        font_bold.setBold(true);
        style_bold.setFont(font_bold);

        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        Sheet sheet = book.createSheet("Mayor");
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Cuenta", style_bold);
        this.setCellBigDecimal(row, 1, numeroCuenta, style_normal);
        this.setCellString(row, 2, cuenta.nombre(), style_normal);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Desde " + format.format(desde), style_normal);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Hasta " + format.format(hasta), style_normal);

        BigDecimal saldo = BigDecimal.ZERO;
        int columnaFecha = 0;
        int columnaAsiento = 1;
        int columnaComprobante = 2;
        int columnaProveedor = 3;
        int columnaConcepto = 4;
        int columnaOrdenPago = 5;
        int columnaBeneficiario = 6;
        int columnaDebe = 7;
        int columnaHaber = 8;
        int columnaSaldo = 9;
        int columnaOrdenPagoValor = 10;
        int columnaValor = 11;
        int columnaNumero = 12;
        int columnaImporte = 13;

        row = sheet.createRow(++fila);
        this.setCellString(row, columnaOrdenPago, "Inicial", style_bold);
        List<BigDecimal> iniciales = gateway.saldoInicial(numeroCuenta, ejercicio, desde);
        this.setCellBigDecimal(row, columnaDebe, iniciales.get(0), style_normal);
        this.setCellBigDecimal(row, columnaHaber, iniciales.get(1), style_normal);
        saldo = saldo.add(iniciales.get(0)).setScale(2, RoundingMode.HALF_UP);
        saldo = saldo.subtract(iniciales.get(1)).setScale(2, RoundingMode.HALF_UP);
        this.setCellBigDecimal(row, columnaSaldo, saldo, style_normal);

        row = sheet.createRow(++fila);
        this.setCellString(row, columnaFecha, "Fecha", style_bold);
        this.setCellString(row, columnaAsiento, "Asiento", style_bold);
        this.setCellString(row, columnaComprobante, "Comprobante", style_bold);
        this.setCellString(row, columnaProveedor, "Proveedor", style_bold);
        this.setCellString(row, columnaConcepto, "Concepto", style_bold);
        this.setCellString(row, columnaOrdenPago, "Orden Pago / Pago", style_bold);
        this.setCellString(row, columnaBeneficiario, "Beneficiario", style_bold);
        this.setCellString(row, columnaDebe, "Debe", style_bold);
        this.setCellString(row, columnaHaber, "Haber", style_bold);
        this.setCellString(row, columnaSaldo, "Saldo", style_bold);
        this.setCellString(row, columnaOrdenPagoValor, "Orden Pago", style_bold);
        this.setCellString(row, columnaValor, "Valor", style_bold);
        this.setCellString(row, columnaNumero, "Numero", style_bold);
        this.setCellString(row, columnaImporte, "Importe", style_bold);

        for (MovimientoReporte cuentaMovimiento : gateway.findMovimientosCuenta(numeroCuenta, desde, hasta,
                (byte) 0)) {
            row = sheet.createRow(++fila);
            this.setCellString(row, columnaFecha,
                    format.format(Objects.requireNonNull(cuentaMovimiento.getFechaContable())
                            .withOffsetSameInstant(ZoneOffset.UTC)), style_normal);
            this.setCellInteger(row, columnaAsiento, cuentaMovimiento.getOrdenContable(), style_normal);
            ComprobanteReporte comprobante = comprobantes.get(cuentaMovimiento.getComprobanteId());
            if (comprobante != null) {
                this.setCellString(row, columnaComprobante, comprobante.descripcion(), style_normal);
            }
            if (cuentaMovimiento.getProveedorId() != null && cuentaMovimiento.getProveedorId() != 0
                    && cuentaMovimiento.getProveedorRazonSocial() != null) {
                this.setCellString(row, columnaProveedor, cuentaMovimiento.getProveedorRazonSocial(), style_normal);
            }
            this.setCellString(row, columnaConcepto, cuentaMovimiento.getConcepto(), style_normal);

            if (cuentaMovimiento.getProveedorMovimientoId() != null) {
                var proveedorPago = gateway.findProveedorPagoByFactura(cuentaMovimiento.getProveedorMovimientoId());
                if (proveedorPago.isPresent() && proveedorPago.get().proveedorMovimientoIdPago() != null) {
                    var orden = gateway.findProveedorMovimiento(proveedorPago.get().proveedorMovimientoIdPago());
                    if (orden.isPresent()) {
                        var pm = orden.get();
                        String descripcionOP = pm.comprobanteDescripcion() == null ? "" : pm.comprobanteDescripcion();
                        String ordenPago = descripcionOP + " / " + pm.prefijo() + " / " + pm.numeroComprobante();
                        this.setCellString(row, columnaOrdenPago, ordenPago, style_normal);
                        this.setCellString(row, columnaBeneficiario, pm.nombreBeneficiario(), style_normal);
                    } else {
                        log.debug("Sin Orden Pago");
                    }
                }
            }

            if (cuentaMovimiento.getDebita() == 1) {
                this.setCellBigDecimal(row, columnaDebe, cuentaMovimiento.getImporte(), style_normal);
                saldo = saldo.add(cuentaMovimiento.getImporte()).setScale(2, RoundingMode.HALF_UP);
            } else {
                this.setCellBigDecimal(row, columnaHaber, cuentaMovimiento.getImporte(), style_normal);
                saldo = saldo.subtract(cuentaMovimiento.getImporte()).setScale(2, RoundingMode.HALF_UP);
            }
            this.setCellBigDecimal(row, columnaSaldo, saldo, style_normal);
            var valorMovimiento = gateway.findValorMovimientoByContable(cuentaMovimiento.getFechaContable(),
                    cuentaMovimiento.getOrdenContable());
            if (valorMovimiento.isPresent()) {
                var vm = valorMovimiento.get();
                var proveedorValor = gateway.findProveedorValorByValorMovimientoId(vm.valorMovimientoId());
                if (proveedorValor.isPresent()) {
                    var pv = proveedorValor.get();
                    var proveedorMovimiento = gateway.findProveedorMovimiento(pv.proveedorMovimientoId());
                    if (proveedorMovimiento.isPresent()) {
                        var pm = proveedorMovimiento.get();
                        var valor = gateway.findValorById(vm.valorId());
                        if (valor.isPresent()) {
                            this.setCellString(row, columnaOrdenPagoValor,
                                    pm.prefijo() + "/" + pm.numeroComprobante(), style_normal);
                            this.setCellString(row, columnaValor, valor.get().concepto(), style_normal);
                            this.setCellLong(row, columnaNumero, vm.numero(), style_normal);
                            this.setCellBigDecimal(row, columnaImporte, vm.importe(), style_normal);
                        } else {
                            log.debug("Sin Tipo");
                        }
                    } else {
                        log.debug("Sin Orden Pago");
                    }
                } else {
                    log.debug("Sin Pago");
                }
            } else {
                log.debug("Sin Valor");
            }
        }
        for (int column = 0; column < sheet.getRow(4).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);
        return toBytes(book);
    }

    private EjercicioReporte ejercicioDe(OffsetDateTime desde, OffsetDateTime hasta) {
        if (desde.isAfter(hasta))
            throw new MayorConsultaException(Codigo.DESDE_POSTERIOR,
                    "La fecha desde no puede ser posterior a hasta");
        EjercicioReporte ejercicio = gateway.verifyEjercicio(desde, hasta);
        if (ejercicio == null)
            throw new MayorConsultaException(Codigo.FUERA_DE_EJERCICIO,
                    "Desde y hasta deben pertenecer al mismo ejercicio");
        return ejercicio;
    }

    private byte[] toBytes(Workbook book) {
        try (book; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            book.write(output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo generar el Excel", e);
        }
    }

    private void setCellLong(Row row, int column, Long value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void setCellInteger(Row row, int column, Integer value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void setCellString(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void setCellBigDecimal(Row row, int column, BigDecimal value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value.doubleValue());
        cell.setCellStyle(style);
    }
}
