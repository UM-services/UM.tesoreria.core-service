package um.tesoreria.core.hexagonal.chequera.pagarFile.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.pagarFile.domain.model.PagarFileDeuda;
import um.tesoreria.core.hexagonal.chequera.pagarFile.domain.ports.in.PagarFileUseCase;
import um.tesoreria.core.hexagonal.chequera.pagarFile.domain.ports.out.PagarFileDeudaGateway;
import um.tesoreria.core.util.Tool;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@Slf4j
@RequiredArgsConstructor
public class PagarFileService implements PagarFileUseCase {

    private final PagarFileDeudaGateway gateway;
    private final Environment environment;

    @Override
    public String generateFiles(OffsetDateTime desde, OffsetDateTime hasta) throws IOException {
        String path = environment.getProperty("path.files");
        String outputFilename = path + "PAGAR.zip";

        List<Character> meses = List.of('1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C');
        int cantidadLote = 5000;
        int totalRegistros = gateway.countByRango(desde, hasta);
        ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(outputFilename));

        for (Integer lote = 0; lote < (totalRegistros / cantidadLote) + 1; lote++) {
            String filename = path + "PFXG" + lote + meses.get(desde.getMonthValue() - 1)
                    + new DecimalFormat("00").format(OffsetDateTime.now().getDayOfMonth());
            String filenameControl = path + "CFXG" + lote + meses.get(desde.getMonthValue() - 1)
                    + new DecimalFormat("00").format(OffsetDateTime.now().getDayOfMonth());
            log.debug("Filename -> {} Control -> {}", filename, filenameControl);
            BufferedWriter out = new BufferedWriter(new FileWriter(filename));
            String line = "HRFACTURACION";
            line += "FXG";
            OffsetDateTime fecha = Tool.dateAbsoluteArgentina();
            line += fecha.format(DateTimeFormatter.ofPattern("yyMMdd"));
            line += new DecimalFormat("00000").format(lote);
            line += String.format("%1$" + 104 + "s", "");
            out.write(line);
            out.write("\r\n");
            int cantidadRegistros = 0;
            BigDecimal totalVencimiento1 = BigDecimal.ZERO;
            BigDecimal totalVencimiento2 = BigDecimal.ZERO;
            BigDecimal totalVencimiento3 = BigDecimal.ZERO;
            OffsetDateTime lastDate = OffsetDateTime.of(1960, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
            for (PagarFileDeuda deuda : gateway.findByRango(desde, hasta, lote, cantidadLote)) {
                cantidadRegistros++;
                line = new DecimalFormat("00").format(deuda.alternativaId());
                line += deuda.productoId();
                line += new DecimalFormat("00").format(deuda.cuotaId());
                line += "001";
                line += new DecimalFormat("00").format(deuda.facultadId());
                line += new DecimalFormat("000").format(deuda.tipoChequeraId());
                line += new DecimalFormat("00000").format(deuda.chequeraSerieId());
                line += String.format("%1$" + 9 + "s", "");
                line += deuda.vencimiento1().plusHours(3).format(DateTimeFormatter.ofPattern("yyMMdd"));
                line += new DecimalFormat("000000000000").format(deuda.importe1().multiply(new BigDecimal(100)));
                line += deuda.vencimiento2().plusHours(3).format(DateTimeFormatter.ofPattern("yyMMdd"));
                line += new DecimalFormat("000000000000").format(deuda.importe2().multiply(new BigDecimal(100)));
                line += deuda.vencimiento3().plusHours(3).format(DateTimeFormatter.ofPattern("yyMMdd"));
                line += new DecimalFormat("000000000000").format(deuda.importe3().multiply(new BigDecimal(100)));
                line += String.format("%1$" + 50 + "s", "");
                out.write(line);
                out.write("\r\n");
                totalVencimiento1 = totalVencimiento1.add(deuda.importe1());
                totalVencimiento2 = totalVencimiento2.add(deuda.importe2());
                totalVencimiento3 = totalVencimiento3.add(deuda.importe3());
                if (deuda.vencimiento3().plusHours(3).isAfter(lastDate)) {
                    lastDate = deuda.vencimiento3().plusHours(3);
                }
            }
            line = "TRFACTURACION";
            line += new DecimalFormat("00000000").format(cantidadRegistros + 2);
            line += new DecimalFormat("000000000000000000").format(totalVencimiento1.multiply(new BigDecimal(100)));
            line += new DecimalFormat("000000000000000000").format(totalVencimiento2.multiply(new BigDecimal(100)));
            line += new DecimalFormat("000000000000000000").format(totalVencimiento3.multiply(new BigDecimal(100)));
            line += String.format("%1$" + 56 + "s", "");
            out.write(line);
            out.write("\r\n");
            out.close();
            BufferedWriter outControl = new BufferedWriter(new FileWriter(filenameControl));
            line = "HRPASCTRL";
            line += fecha.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            line += "FXG";
            File file = new File(filename);
            line += file.getName();
            line += new DecimalFormat("0000000000").format((cantidadRegistros + 2) * 133L);
            line += String.format("%1$" + 37 + "s", "");
            outControl.write(line);
            outControl.write("\r\n");
            line = "LOTES";
            line += new DecimalFormat("00000").format(lote);
            line += new DecimalFormat("00000000").format(cantidadRegistros + 2);
            line += new DecimalFormat("000000000000000000").format(totalVencimiento1.multiply(new BigDecimal(100)));
            line += new DecimalFormat("000000000000000000").format(totalVencimiento2.multiply(new BigDecimal(100)));
            line += new DecimalFormat("000000000000000000").format(totalVencimiento3.multiply(new BigDecimal(100)));
            line += String.format("%1$" + 3 + "s", "");
            outControl.write(line);
            outControl.write("\r\n");
            line = "FINAL";
            line += new DecimalFormat("00000000").format(cantidadRegistros + 2);
            line += new DecimalFormat("000000000000000000").format(totalVencimiento1.multiply(new BigDecimal(100)));
            line += new DecimalFormat("000000000000000000").format(totalVencimiento2.multiply(new BigDecimal(100)));
            line += new DecimalFormat("000000000000000000").format(totalVencimiento3.multiply(new BigDecimal(100)));
            line += lastDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            outControl.write(line);
            outControl.write("\r\n");
            outControl.close();

            byte[] buffer = new byte[1024];
            log.debug("Deflating {} ...", filename);
            zipOutputStream.putNextEntry(new ZipEntry(new File(filename).getName()));
            FileInputStream fileInputStream = new FileInputStream(filename);
            int len;
            while ((len = fileInputStream.read(buffer)) > 0) {
                zipOutputStream.write(buffer, 0, len);
            }
            fileInputStream.close();
            zipOutputStream.closeEntry();

            log.debug("Deflating {} ...", filenameControl);
            zipOutputStream.putNextEntry(new ZipEntry(new File(filenameControl).getName()));
            fileInputStream = new FileInputStream(filenameControl);
            while ((len = fileInputStream.read(buffer)) > 0) {
                zipOutputStream.write(buffer, 0, len);
            }
            fileInputStream.close();
            zipOutputStream.closeEntry();
        }
        zipOutputStream.close();
        return outputFilename;
    }

}
