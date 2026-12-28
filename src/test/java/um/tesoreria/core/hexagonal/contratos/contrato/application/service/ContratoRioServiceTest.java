package um.tesoreria.core.hexagonal.contratos.contrato.application.service;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoDocumentoData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoDomicilioData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPersonaData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoProvinciaData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoExternoGateway;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratoRioServiceTest {

    private static final OffsetDateTime REFERENCIA = OffsetDateTime.parse("2026-12-01T00:00:00Z");

    @Mock
    private ContratoService contratoService;
    @Mock
    private ContratoExternoGateway externo;
    @InjectMocks
    private ContratoRioService service;

    @Test
    void generaLaPlanillaConLasVeinticuatroColumnas() throws Exception {
        Contrato contrato = Contrato.builder().contratoId(7L).personaId(new BigDecimal("100")).documentoId(2)
                .facultadId(1).geograficaId(1).canonMensualSinAjuste(new BigDecimal("1000"))
                .desde(REFERENCIA).build();
        when(contratoService.getContratosVigentes(REFERENCIA)).thenReturn(List.of(contrato));
        when(externo.findPersona(new BigDecimal("100"), 2)).thenReturn(new ContratoPersonaData(5L,
                new BigDecimal("100"), 2, "Perez", "Ana", "F", "27123456789", "072"));
        when(externo.findDomicilio(new BigDecimal("100"), 2)).thenReturn(new ContratoDomicilioData(null,
                "123", null, null, "5500", "261", 3));
        when(externo.findProvincia(1, 3)).thenReturn(new ContratoProvinciaData(5));
        when(externo.findDocumento(2)).thenReturn(new ContratoDocumentoData("DNI"));
        when(externo.findSedeNombre(1)).thenReturn("Sede Central");

        byte[] content = service.generar(REFERENCIA);

        assertThat(content).isNotEmpty();
        try (XSSFWorkbook book = new XSSFWorkbook(new ByteArrayInputStream(content))) {
            var sheet = book.getSheet("Contratos");
            assertThat(sheet.getRow(2).getPhysicalNumberOfCells()).isEqualTo(24);
            Row row = sheet.getRow(3);
            assertThat(row.getCell(1).getStringCellValue()).isEqualTo("DNI");
            assertThat(row.getCell(7).getStringCellValue()).isEqualTo("Boulogne Sur Mer 683");
            assertThat(row.getCell(12).getNumericCellValue()).isEqualTo(5.0);
            assertThat(row.getCell(22).getNumericCellValue()).isEqualTo(467.0);
            assertThat(row.getCell(23).getStringCellValue()).isEqualTo("Sede Central");
        }
    }
}
