package um.tesoreria.core.hexagonal.consultas.application.service;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultaReporteXlsxService {

    private final Environment environment;

    public String generar(ConsultaReporte reporte, String nombreArchivo) {
        String path = environment.getProperty("path.files", "/tmp/");
        String filename = path + nombreArchivo + "-" + System.currentTimeMillis() + ".xlsx";

        try (Workbook book = new XSSFWorkbook()) {
            CellStyle bold = book.createCellStyle();
            Font boldFont = book.createFont();
            boldFont.setBold(true);
            bold.setFont(boldFont);

            CellStyle dateStyle = book.createCellStyle();
            dateStyle.setDataFormat(book.createDataFormat().getFormat("dd/MM/yyyy"));

            Sheet sheet = book.createSheet("Reporte");
            int fila = 0;
            Row title = sheet.createRow(fila);
            setCell(title, 0, reporte.getTitulo(), bold);

            fila++;
            Row header = sheet.createRow(fila);
            for (int columna = 0; columna < reporte.getColumnas().size(); columna++) {
                setCell(header, columna, reporte.getColumnas().get(columna), bold);
            }

            for (List<Object> valores : reporte.getFilas()) {
                fila++;
                Row row = sheet.createRow(fila);
                for (int columna = 0; columna < valores.size(); columna++) {
                    setCell(row, columna, valores.get(columna), dateStyle);
                }
            }

            for (int columna = 0; columna < reporte.getColumnas().size(); columna++) {
                sheet.autoSizeColumn(columna);
            }

            File file = new File(filename);
            try (FileOutputStream output = new FileOutputStream(file)) {
                book.write(output);
            }
            return filename;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el reporte " + reporte.getTitulo(), e);
        }
    }

    private void setCell(Row row, int columna, Object valor, CellStyle style) {
        Cell cell = row.createCell(columna);
        if (valor == null) {
            cell.setCellValue("");
        } else if (valor instanceof Number number) {
            cell.setCellValue(number.doubleValue());
        } else if (valor instanceof BigDecimal decimal) {
            cell.setCellValue(decimal.doubleValue());
        } else if (valor instanceof OffsetDateTime fecha) {
            cell.setCellValue(Date.from(fecha.atZoneSameInstant(ZoneId.systemDefault()).toInstant()));
            cell.setCellStyle(style);
        } else {
            cell.setCellValue(valor.toString());
        }
    }

}
