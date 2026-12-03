package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.generator;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.FilaPublicacionSantander;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.TipoPublicacionSantander;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que la hoja respete las posiciones de la guía: tipo de publicación y acuerdo en la fila 11,
 * encabezados en la 13 y datos desde la 14.
 */
class SantanderEfectivoXlsxAdapterTest {

    private final SantanderEfectivoXlsxAdapter adapter = new SantanderEfectivoXlsxAdapter();
    private final DataFormatter formato = new DataFormatter();

    @Test
    void armaElEncabezadoYUnaFilaPorCuota() throws IOException {
        byte[] bytes = adapter.generar(List.of(
                        fila("PEREZ JUAN", "060020012301101", "15/03/2026", "123.45", "25/03/2026", "150.00"),
                        fila("GOMEZ ANA", "060020012401101", "15/03/2026", "200.00", null, null)),
                TipoPublicacionSantander.ONLINE);

        try (XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet hoja = libro.getSheet("Publicación");
            assertThat(formato.formatCellValue(hoja.getRow(10).getCell(0))).isEqualTo("Tipo de publicación");
            assertThat(formato.formatCellValue(hoja.getRow(10).getCell(1))).isEqualTo("ONLINE");
            assertThat(formato.formatCellValue(hoja.getRow(10).getCell(3))).isEqualTo("Acuerdo de Recaudación");
            assertThat(hoja.getRow(10).getCell(4).getNumericCellValue()).isEqualTo(2.0);
            assertThat(hoja.getDataValidations()).isEmpty();

            assertThat(formato.formatCellValue(hoja.getRow(12).getCell(0))).isEqualTo("Nombre del cliente");
            assertThat(formato.formatCellValue(hoja.getRow(12).getCell(11))).isEqualTo("Tipo de operación");

            Row primera = hoja.getRow(13);
            assertThat(formato.formatCellValue(primera.getCell(0))).isEqualTo("PEREZ JUAN");
            assertThat(formato.formatCellValue(primera.getCell(1))).isEqualTo("20457193658");
            assertThat(primera.getCell(2).getNumericCellValue()).isEqualTo(45719365.0);
            assertThat(formato.formatCellValue(primera.getCell(3))).isEqualTo("FC");
            assertThat(formato.formatCellValue(primera.getCell(4))).isEqualTo("060020012301101");
            assertThat(formato.formatCellValue(primera.getCell(5))).isEqualTo("15/03/2026");
            assertThat(primera.getCell(6).getNumericCellValue()).isEqualTo(123.45);
            assertThat(formato.formatCellValue(primera.getCell(7))).isEqualTo("25/03/2026");
            assertThat(primera.getCell(8).getNumericCellValue()).isEqualTo(150.0);
            assertThat(formato.formatCellValue(primera.getCell(9))).isEqualTo("03/2026");
            assertThat(formato.formatCellValue(primera.getCell(11))).isEqualTo("Alta");

            Row segunda = hoja.getRow(14);
            assertThat(formato.formatCellValue(segunda.getCell(0))).isEqualTo("GOMEZ ANA");
            assertThat(segunda.getCell(7)).isNull();
            assertThat(segunda.getCell(8)).isNull();

            assertThat(hoja.getRow(15)).isNull();
            assertThat(hoja.getLastRowNum()).isEqualTo(14);
        }
    }

    @Test
    void sinFilasDejaLaCabeceraYElEncabezado() throws IOException {
        byte[] bytes = adapter.generar(List.of(), TipoPublicacionSantander.ONLINE);

        try (XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet hoja = libro.getSheet("Publicación");
            assertThat(hoja.getLastRowNum()).isEqualTo(12);
            assertThat(hoja.getRow(13)).isNull();
            assertThat(formato.formatCellValue(hoja.getRow(12).getCell(11))).isEqualTo("Tipo de operación");
            assertThat(formato.formatCellValue(hoja.getRow(10).getCell(1))).isEqualTo("ONLINE");
        }
    }

    @Test
    void escribeElTipoDePublicacionElegidoSinListaDesplegable() throws IOException {
        byte[] bytes = adapter.generar(List.of(), TipoPublicacionSantander.BATCH);

        try (XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet hoja = libro.getSheet("Publicación");
            assertThat(formato.formatCellValue(hoja.getRow(10).getCell(1))).isEqualTo("BATCH");
            assertThat(hoja.getDataValidations()).isEmpty();
        }
    }

    @Test
    void sinTipoDePublicacionEscribeOnline() throws IOException {
        byte[] bytes = adapter.generar(List.of(), null);

        try (XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertThat(formato.formatCellValue(libro.getSheet("Publicación").getRow(10).getCell(1)))
                    .isEqualTo("ONLINE");
        }
    }

    private FilaPublicacionSantander fila(String nombre, String identificacion, String venc1, String importe1,
                                          String venc2, String importe2) {
        return new FilaPublicacionSantander(nombre, "20457193658", "45719365", "FC", identificacion,
                venc1, new BigDecimal(importe1), venc2, importe2 == null ? null : new BigDecimal(importe2),
                "03/2026", "Alta");
    }

}