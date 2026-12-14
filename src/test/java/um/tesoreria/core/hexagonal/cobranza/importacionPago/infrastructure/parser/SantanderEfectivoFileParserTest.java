package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.parser;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.application.exception.ImportacionPagoException;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.CanalImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.LineaImportacion;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SantanderEfectivoFileParserTest {

    private final SantanderEfectivoFileParser parser = new SantanderEfectivoFileParser();

    @Test
    void esElParserDelCanalSantanderEfectivo() {
        assertThat(parser.canal()).isEqualTo(CanalImportacion.SANTANDER_EFECTIVO);
    }

    @Test
    void parseaUnPagoConDosComprobantesRepartiendoPorSaldo() throws IOException {
        byte[] archivo = libro(
                new String[][]{
                        {"2026121011303675000", "020023151201202", "2026-12-10", "2100", "1100"},
                        {"2026121011303675000", "049410003801901", "2026-12-10", "2100", "1000"}},
                new String[][]{{"2026121011303675000", "2026-12-10", "[] ACREDITADO  - FINAL"}});

        List<LineaImportacion> lineas = parser.parsear("E3051859446600010200058.xlsx", archivo);

        assertThat(lineas).hasSize(2);
        LineaImportacion primera = lineas.get(0);
        assertThat(primera.getNumeroLinea()).isEqualTo(13);
        assertThat(primera.getReferencia()).isEqualTo("020023151201202");
        assertThat(primera.getFacultadId()).isEqualTo(2);
        assertThat(primera.getTipoChequeraId()).isEqualTo(2);
        assertThat(primera.getChequeraSerieId()).isEqualTo(31512L);
        assertThat(primera.getAlternativaId()).isEqualTo(1);
        assertThat(primera.getProductoId()).isEqualTo(2);
        assertThat(primera.getCuotaId()).isEqualTo(2);
        assertThat(primera.getImporte()).isEqualByComparingTo(new BigDecimal("1100"));
        assertThat(primera.getFechaPago()).isEqualTo(OffsetDateTime.parse("2026-12-10T00:00:00Z"));
        assertThat(primera.getFechaAcreditacion()).isEqualTo(OffsetDateTime.parse("2026-12-10T00:00:00Z"));
        assertThat(primera.getMarcaAcreditacion()).isNull();
        assertThat(primera.getTipoPagoId()).isEqualTo(19);

        LineaImportacion segunda = lineas.get(1);
        assertThat(segunda.getNumeroLinea()).isEqualTo(14);
        assertThat(segunda.getFacultadId()).isEqualTo(4);
        assertThat(segunda.getTipoChequeraId()).isEqualTo(941);
        assertThat(segunda.getChequeraSerieId()).isEqualTo(38L);
        assertThat(segunda.getProductoId()).isEqualTo(9);
        assertThat(segunda.getCuotaId()).isEqualTo(1);
        assertThat(segunda.getImporte()).isEqualByComparingTo(new BigDecimal("1000"));
    }

    @Test
    void conUnSoloComprobanteImputaElImporteDelPago() throws IOException {
        byte[] archivo = libro(
                new String[][]{{"P1", "020023151201202", "2026-12-10", "600", "1100"}},
                new String[][]{{"P1", "2026-12-11", "[] ACREDITADO  - FINAL"}});

        List<LineaImportacion> lineas = parser.parsear("a.xlsx", archivo);

        assertThat(lineas).hasSize(1);
        assertThat(lineas.get(0).getImporte()).isEqualByComparingTo(new BigDecimal("600"));
        assertThat(lineas.get(0).getFechaAcreditacion()).isEqualTo(OffsetDateTime.parse("2026-12-11T00:00:00Z"));
    }

    @Test
    void elUltimoComprobanteAbsorbeLoQueSobraParaSumarElTotalDelBanco() throws IOException {
        byte[] archivo = libro(
                new String[][]{
                        {"P1", "020023151201202", "2026-12-10", "2300", "1100"},
                        {"P1", "049410003801901", "2026-12-10", "2300", "1000"}},
                new String[][]{});

        List<LineaImportacion> lineas = parser.parsear("a.xlsx", archivo);

        assertThat(lineas.get(0).getImporte()).isEqualByComparingTo(new BigDecimal("1100"));
        assertThat(lineas.get(1).getImporte()).isEqualByComparingTo(new BigDecimal("1200"));
        assertThat(lineas.get(1).getFechaAcreditacion()).isEqualTo(lineas.get(1).getFechaPago());
    }

    @Test
    void ignoraLasFilasSinIdDeFacturaValido() throws IOException {
        byte[] archivo = libro(
                new String[][]{
                        {"P1", "ABC", "2026-12-10", "100", "100"},
                        {"P2", "", "2026-12-10", "100", "100"},
                        {"P3", "020023151201202", "2026-12-10", "100", "100"}},
                new String[][]{});

        assertThat(parser.parsear("a.xlsx", archivo)).hasSize(1);
    }

    @Test
    void tomaLaMarcaDeAcreditacionDeLosCorchetes() {
        assertThat(SantanderEfectivoFileParser.marca("[] ACREDITADO  - FINAL")).isNull();
        assertThat(SantanderEfectivoFileParser.marca("[P] PENDIENTE - TRANSITORIO")).isEqualTo("P");
        assertThat(SantanderEfectivoFileParser.marca("sin corchetes")).isNull();
        assertThat(SantanderEfectivoFileParser.marca(null)).isNull();
    }

    @Test
    void rechazaUnArchivoQueNoEsExcel() {
        byte[] texto = "no es un excel".getBytes(StandardCharsets.UTF_8);

        assertThatThrownBy(() -> parser.parsear("a.xlsx", texto))
                .isInstanceOf(ImportacionPagoException.class);
    }

    @Test
    void rechazaUnExcelSinElEncabezadoEsperado() throws IOException {
        XSSFWorkbook libro = new XSSFWorkbook();
        libro.createSheet("Datos generales del pago").createRow(0).createCell(0).setCellValue("otra cosa");
        byte[] archivo = bytes(libro);

        assertThatThrownBy(() -> parser.parsear("a.xlsx", archivo))
                .isInstanceOf(ImportacionPagoException.class)
                .hasMessageContaining("encabezado");
    }

    /**
     * Arma un libro como el de Santander: encabezado en la fila 12 (índice 11) y datos desde la 13.
     * Pagos: idPago, comprobante, fechaPago, importePago, saldo. Instrumentos: idPago, acreditación, estado.
     */
    private byte[] libro(String[][] pagos, String[][] instrumentos) throws IOException {
        XSSFWorkbook libro = new XSSFWorkbook();
        Sheet hojaPagos = libro.createSheet("Datos generales del pago");
        hojaPagos.createRow(0).createCell(0).setCellValue("Santander");
        fila(hojaPagos.createRow(11), "Id de pago", "Cuit del cliente", "Razón social cliente", "Nro. de cliente",
                "Fecha de pago", "Tipo de comprobante", "Descripción de comprobante", "Fecha de vencimiento",
                "Importe del pago", "Saldo de deuda", "Sucursal recaudadora");
        int numero = 12;
        for (String[] pago : pagos) {
            fila(hojaPagos.createRow(numero++), pago[0], "20245987251", "LUENGO MARCELO", "000000024598725",
                    pago[2], "FC", pago[1], "2026-12-11", pago[3], pago[4], "0068");
        }
        Sheet hojaInstrumentos = libro.createSheet("Instrumentos de pago");
        fila(hojaInstrumentos.createRow(11), "Id de pago", "Cuit del cliente", "Razón social cliente",
                "Nro. de cliente", "Fecha de pago", "Descripción forma de pago", "Nro. de instrumento de pago",
                "Importe del instrumento de pago", "Fecha de acreditación", "Fecha vto. cpd", "Número de cheque",
                "Tipo de estado - Estado del instrumento");
        numero = 12;
        for (String[] instrumento : instrumentos) {
            fila(hojaInstrumentos.createRow(numero++), instrumento[0], "20245987251", "LUENGO MARCELO",
                    "000000024598725", "2026-12-10", "EFECTIVO", "0", "2100", instrumento[1], "", "00000000",
                    instrumento[2]);
        }
        return bytes(libro);
    }

    private void fila(Row row, String... valores) {
        for (int i = 0; i < valores.length; i++) {
            row.createCell(i).setCellValue(valores[i]);
        }
    }

    private byte[] bytes(XSSFWorkbook libro) throws IOException {
        try (libro; ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            libro.write(salida);
            return salida.toByteArray();
        }
    }

}