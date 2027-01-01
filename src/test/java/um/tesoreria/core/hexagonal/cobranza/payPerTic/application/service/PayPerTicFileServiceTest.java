package um.tesoreria.core.hexagonal.cobranza.payPerTic.application.service;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.env.MockEnvironment;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.ChequeraAlternativaFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.ChequeraSerieFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.CuotaDeudaPayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.DomicilioFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PersonaFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.CuotaDeudaPayPerTicUseCase;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.PayPerTicUseCase;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out.PayPerTicFileGateway;

import java.io.FileInputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayPerTicFileServiceTest {

    @Test
    void generaElXlsxConLasCuotasQueTienenPersona(@TempDir Path tempDir) throws Exception {
        CuotaDeudaPayPerTicUseCase cuotas = mock(CuotaDeudaPayPerTicUseCase.class);
        PayPerTicUseCase payPerTic = mock(PayPerTicUseCase.class);
        PayPerTicFileGateway gateway = mock(PayPerTicFileGateway.class);
        OffsetDateTime desde = OffsetDateTime.of(2026, 4, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime hasta = OffsetDateTime.of(2026, 4, 30, 0, 0, 0, 0, ZoneOffset.UTC);
        CuotaDeudaPayPerTic cuota = CuotaDeudaPayPerTic.builder()
                .facultadId(12).tipoChequeraId(5).chequeraSerieId(123L)
                .productoId(1).alternativaId(2).cuotaId(3).mes(4).anho(2026)
                .vencimiento1(desde.plusDays(10)).importe1(new BigDecimal("250.50"))
                .vencimiento2(desde.plusDays(20))
                .build();
        when(cuotas.findAllByVencimiento1Between(desde, hasta)).thenReturn(List.of(cuota));
        when(gateway.findChequeraSerie(12, 5, 123L)).thenReturn(Optional.of(new ChequeraSerieFileData(
                new BigDecimal("777"), 1)));
        when(gateway.findPersona(new BigDecimal("777"), 1)).thenReturn(Optional.of(new PersonaFileData(
                99L, new BigDecimal("777"), 1, "Pérez", "Ana")));
        when(gateway.findChequeraAlternativa(12, 5, 123L, 1, 2))
                .thenReturn(Optional.of(new ChequeraAlternativaFileData("Matrícula")));
        when(gateway.findDomicilio(new BigDecimal("777"), 1))
                .thenReturn(Optional.of(new DomicilioFileData("ana@example.com")));
        MockEnvironment environment = new MockEnvironment()
                .withProperty("path.files", tempDir.toString() + "/");
        PayPerTicFileService service = new PayPerTicFileService(cuotas, payPerTic, gateway, environment);

        String output = service.generate(desde, hasta);

        assertThat(output).isEqualTo(tempDir + "/pay_per_tic.xlsx");
        assertThat(Files.size(Path.of(output))).isPositive();
        try (var input = new FileInputStream(output); var book = new XSSFWorkbook(input)) {
            var sheet = book.getSheet("Lista");
            assertThat(sheet.getRow(0).getLastCellNum()).isEqualTo((short) 23);
            assertThat(sheet.getRow(1).getCell(0).getStringCellValue())
                    .isEqualTo("1200500123102003");
            assertThat(sheet.getRow(1).getCell(2).getStringCellValue()).isEqualTo("1/3/4/2026");
            assertThat(sheet.getRow(1).getCell(3).getStringCellValue()).isEqualTo("Matrícula: 3 Periodo: 4/2026");
            assertThat(sheet.getRow(1).getCell(5).getNumericCellValue()).isEqualTo(250.5);
            assertThat(sheet.getRow(1).getCell(17).getStringCellValue()).isEqualTo("Pérez, Ana");
            assertThat(sheet.getRow(1).getCell(18).getStringCellValue()).isEqualTo("ana@example.com");
            assertThat(sheet.getRow(1).getCell(22).getStringCellValue()).isEqualTo("777");
        }
        verify(gateway).findDomicilio(new BigDecimal("777"), 1);
    }

    @Test
    void omiteCuotasSinPersonaYUsaTituloVacioSiFaltaAlternativa(@TempDir Path tempDir) throws Exception {
        CuotaDeudaPayPerTicUseCase cuotas = mock(CuotaDeudaPayPerTicUseCase.class);
        PayPerTicUseCase payPerTic = mock(PayPerTicUseCase.class);
        PayPerTicFileGateway gateway = mock(PayPerTicFileGateway.class);
        OffsetDateTime desde = OffsetDateTime.of(2026, 4, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime hasta = OffsetDateTime.of(2026, 4, 30, 0, 0, 0, 0, ZoneOffset.UTC);
        CuotaDeudaPayPerTic sinPersona = CuotaDeudaPayPerTic.builder()
                .facultadId(12).tipoChequeraId(5).chequeraSerieId(1L).productoId(1).alternativaId(0).cuotaId(1)
                .mes(4).anho(2026).vencimiento1(desde).vencimiento2(desde).importe1(BigDecimal.TEN).build();
        CuotaDeudaPayPerTic conPersonaSinAlternativa = CuotaDeudaPayPerTic.builder()
                .facultadId(12).tipoChequeraId(5).chequeraSerieId(2L).productoId(1).alternativaId(0).cuotaId(2)
                .mes(4).anho(2026).vencimiento1(desde).vencimiento2(desde).importe1(BigDecimal.TEN).build();
        when(cuotas.findAllByVencimiento1Between(desde, hasta))
                .thenReturn(List.of(sinPersona, conPersonaSinAlternativa));
        when(gateway.findChequeraSerie(12, 5, 1L)).thenReturn(Optional.empty());
        when(gateway.findChequeraSerie(12, 5, 2L))
                .thenReturn(Optional.of(new ChequeraSerieFileData(new BigDecimal("10"), 1)));
        when(gateway.findPersona(new BigDecimal("10"), 1)).thenReturn(Optional.of(
                new PersonaFileData(7L, new BigDecimal("10"), 1, "Sin", "Alternativa")));
        when(gateway.findPersona(null, null)).thenReturn(Optional.empty());
        when(gateway.findChequeraAlternativa(12, 5, 2L, 1, 0)).thenReturn(Optional.empty());
        when(gateway.findDomicilio(new BigDecimal("10"), 1)).thenReturn(Optional.empty());
        MockEnvironment environment = new MockEnvironment()
                .withProperty("path.files", tempDir.toString() + "/");
        PayPerTicFileService service = new PayPerTicFileService(cuotas, payPerTic, gateway, environment);

        String output = service.generate(desde, hasta);

        try (var input = new FileInputStream(output); var book = new XSSFWorkbook(input)) {
            var sheet = book.getSheet("Lista");
            assertThat(sheet.getLastRowNum()).isEqualTo(1);
            assertThat(sheet.getRow(1).getCell(3).getStringCellValue()).isEqualTo(": 2 Periodo: 4/2026");
        }
    }

}
