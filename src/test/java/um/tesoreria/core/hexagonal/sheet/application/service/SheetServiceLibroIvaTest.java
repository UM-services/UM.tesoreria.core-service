package um.tesoreria.core.hexagonal.sheet.application.service;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;
import um.tesoreria.core.hexagonal.sheet.domain.model.SheetData;
import um.tesoreria.core.hexagonal.sheet.domain.ports.out.SheetGateway;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SheetServiceLibroIvaTest {

    @Mock
    private SheetGateway gateway;
    @Mock
    private Environment environment;

    private SheetService newService() {
        return new SheetService(gateway, environment);
    }

    @Test
    void generaXlsxConLaHojaYLasDieciseisColumnasDelLibroIva() throws Exception {
        OffsetDateTime desde = OffsetDateTime.parse("2026-12-01T00:00:00Z");
        OffsetDateTime hasta = OffsetDateTime.parse("2026-12-15T23:59:59.999999Z");
        when(gateway.findFacturacionesByPeriodo(desde, hasta)).thenReturn(List.of(
                new SheetData.FacturacionElectronicaData(12L, 7L, 3,
                        OffsetDateTime.parse("2026-12-15T00:00:00Z"), 1000L, "20123456789",
                        "Pérez", "Ana", "Consumidor Final", new BigDecimal("1500.50"),
                        "12345678901234", OffsetDateTime.parse("2026-12-25T00:00:00Z"))));
        when(gateway.findChequeraPagoById(7L)).thenReturn(Optional.of(
                new SheetData.ChequeraPagoData(7L, 1, 2, 100L,
                        OffsetDateTime.parse("2026-12-10T00:00:00Z"), 3, 2026)));
        when(gateway.findComprobanteById(3)).thenReturn(Optional.of(
                new SheetData.ComprobanteData("Factura C", 1)));
        when(gateway.findEnviosByFacturacionIds(List.of(12L))).thenReturn(List.of(
                new SheetData.EnvioFacturacionData(12L, "ENVIADA")));
        when(gateway.findChequeraSerieByUnique(1, 2, 100L)).thenReturn(Optional.of(
                new SheetData.ChequeraSerieData(10L, 1, 2, 100L, null, null, null, null, null, null,
                        null, null, "Ingeniería", "Centro", "Cuota")));

        byte[] bytes = newService().generarLibroIvaXlsx(desde, hasta);

        try (XSSFWorkbook book = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = book.getSheet("Facturados");
            assertThat(sheet).isNotNull();
            assertThat(sheet.getRow(0).getPhysicalNumberOfCells()).isEqualTo(16);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("Fecha Recibo");
            assertThat(sheet.getRow(0).getCell(11).getStringCellValue()).isEqualTo("Estado Envío");
            assertThat(sheet.getRow(0).getCell(15).getStringCellValue()).isEqualTo("Periodo");
            assertThat(sheet.getRow(1).getCell(1).getStringCellValue()).isEqualTo("Factura C");
            assertThat(sheet.getRow(1).getCell(2).getNumericCellValue()).isEqualTo(1.0);
            assertThat(sheet.getRow(1).getCell(5).getStringCellValue()).isEqualTo("Pérez Ana");
            assertThat(sheet.getRow(1).getCell(8).getNumericCellValue()).isEqualTo(1500.50);
            assertThat(sheet.getRow(1).getCell(9).getStringCellValue()).isEqualTo("12345678901234");
            assertThat(sheet.getRow(1).getCell(11).getStringCellValue()).isEqualTo("ENVIADA");
            assertThat(sheet.getRow(1).getCell(12).getStringCellValue()).isEqualTo("Ingeniería");
            assertThat(sheet.getRow(1).getCell(13).getStringCellValue()).isEqualTo("Centro");
            assertThat(sheet.getRow(1).getCell(14).getStringCellValue()).isEqualTo("Cuota");
            assertThat(sheet.getRow(1).getCell(15).getStringCellValue()).isEqualTo("3/2026");
        }
    }

    @Test
    void rangoSinDatosDevuelveSoloEncabezados() throws Exception {
        OffsetDateTime desde = OffsetDateTime.parse("2026-12-01T00:00:00Z");
        OffsetDateTime hasta = OffsetDateTime.parse("2026-12-15T00:00:00Z");
        when(gateway.findFacturacionesByPeriodo(desde, hasta)).thenReturn(List.of());

        byte[] bytes = newService().generarLibroIvaXlsx(desde, hasta);

        try (XSSFWorkbook book = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = book.getSheet("Facturados");
            assertThat(sheet.getPhysicalNumberOfRows()).isEqualTo(1);
            assertThat(sheet.getRow(0).getPhysicalNumberOfCells()).isEqualTo(16);
        }
    }
}
