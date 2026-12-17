package um.tesoreria.core.service;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.comprobante.infrastructure.persistence.entity.ComprobanteEntity;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.model.FacturacionElectronica;
import um.tesoreria.core.service.facade.SheetService;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SheetServiceLibroIvaTest {

    @Mock
    private FacturacionElectronicaService facturacionElectronicaService;
    @Mock
    private ChequeraSerieService chequeraSerieService;
    @Mock
    private EnvioFacturacionRepository envioFacturacionRepository;
    @InjectMocks
    private SheetService sheetService;

    @Test
    void generaXlsxConLaHojaYLasDieciseisColumnasDelLibroIva() throws Exception {
        OffsetDateTime desde = OffsetDateTime.parse("2026-12-01T00:00:00Z");
        OffsetDateTime hasta = OffsetDateTime.parse("2026-12-15T23:59:59.999999Z");
        var cuota = ChequeraCuotaEntity.builder()
                .mes(3)
                .anho(2026)
                .build();
        var pago = ChequeraPagoEntity.builder()
                .chequeraPagoId(7L)
                .facultadId(1)
                .tipoChequeraId(2)
                .chequeraSerieId(100L)
                .fecha(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                .chequeraCuota(cuota)
                .build();
        var factura = FacturacionElectronica.builder()
                .facturacionElectronicaId(12L)
                .chequeraPagoId(7L)
                .comprobanteId(3)
                .numeroComprobante(1000L)
                .comprobante(ComprobanteEntity.builder()
                        .comprobanteId(3)
                        .descripcion("Factura C")
                        .puntoVenta(1)
                        .build())
                .chequeraPago(pago)
                .apellido("Pérez")
                .nombre("Ana")
                .cuit("20123456789")
                .condicionIva("Consumidor Final")
                .importe(new BigDecimal("1500.50"))
                .cae("12345678901234")
                .fechaRecibo(OffsetDateTime.parse("2026-12-15T00:00:00Z"))
                .fechaVencimientoCae(OffsetDateTime.parse("2026-12-25T00:00:00Z"))
                .build();
        when(facturacionElectronicaService.findAllByPeriodo(desde, hasta)).thenReturn(List.of(factura));
        when(envioFacturacionRepository.findByFacturacionElectronicaIds(List.of(12L)))
                .thenReturn(List.of(EnvioFacturacion.builder()
                        .facturacionElectronicaId(12L)
                        .estado(EstadoEnvioFacturacion.ENVIADA)
                        .intentos(1)
                        .build()));
        when(chequeraSerieService.findByUnique(1, 2, 100L)).thenReturn(ChequeraSerie.builder()
                .facultadId(1)
                .tipoChequeraId(2)
                .chequeraSerieId(100L)
                .facultad(Facultad.builder().nombre("Ingeniería").build())
                .geografica(new Geografica(1, "Centro", (byte) 0))
                .tipoChequera(TipoChequera.builder().nombre("Cuota").build())
                .build());

        byte[] bytes = sheetService.generarLibroIvaXlsx(desde, hasta);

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
        when(facturacionElectronicaService.findAllByPeriodo(desde, hasta)).thenReturn(List.of());

        byte[] bytes = sheetService.generarLibroIvaXlsx(desde, hasta);

        try (XSSFWorkbook book = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = book.getSheet("Facturados");
            assertThat(sheet.getPhysicalNumberOfRows()).isEqualTo(1);
            assertThat(sheet.getRow(0).getPhysicalNumberOfCells()).isEqualTo(16);
        }
    }
}
