package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.generator;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.FilaPublicacionSantander;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.SantanderEfectivoFileGenerator;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Arma desde cero la hoja "Publicación" de la "Guía de Cobros Simple v3" de Santander, con las
 * mismas posiciones: en la fila 11 el tipo de publicación (B11) y el acuerdo de recaudación (E11),
 * en la fila 13 los encabezados y desde la fila 14 una fila por cuota (columnas A a L). No lleva el
 * logo ni la hoja de ayuda. Copia el aspecto de la guía: encabezados en rojo Santander con letra
 * blanca y las mismas alineaciones.
 */
@Component
public class SantanderEfectivoXlsxAdapter implements SantanderEfectivoFileGenerator {

    static final String HOJA = "Publicación";

    private static final String[] ENCABEZADOS = {
            "Nombre del cliente", "CUIT / CUIL del cliente", "Número del cliente",
            "Tipo de Documento de Deuda", "Identificación del Documento de Deuda",
            "Fecha de Primer Vencimiento", "Importe de Primer Vencimiento",
            "Fecha de Segundo Vencimiento", "Importe de Segundo Vencimiento",
            "Observaciones", "Email", "Tipo de operación"};
    private static final int[] ANCHOS = {30, 26, 20, 28, 36, 28, 28, 28, 28, 22, 30, 20};

    /** Tipo de publicación con que se propone cargar el archivo (se puede cambiar en la planilla). */
    static final String TIPO_PUBLICACION = "ONLINE";
    private static final String[] TIPOS_PUBLICACION = {"ONLINE", "BATCH", "NUEVA DEUDA BATCH"};
    /** Acuerdo de recaudación de la Universidad de Mendoza: siempre 2. */
    static final int ACUERDO_RECAUDACION = 2;

    /** Posiciones de la guía (índices desde 0): fila 11, encabezados en la 13 y datos desde la 14. */
    private static final int FILA_CABECERA = 10;
    private static final int FILA_ENCABEZADOS = 12;
    private static final int PRIMERA_FILA_DATOS = 13;

    @Override
    public byte[] generar(List<FilaPublicacionSantander> filas) {
        try (Workbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Sheet hoja = libro.createSheet(HOJA);
            for (int columna = 0; columna < ANCHOS.length; columna++) {
                hoja.setColumnWidth(columna, ANCHOS[columna] * 256);
            }
            Estilos estilos = new Estilos((XSSFWorkbook) libro);
            Row encabezados = hoja.createRow(FILA_ENCABEZADOS);
            encabezados.setHeightInPoints(32);
            escribirCabecera(hoja, estilos);
            for (int columna = 0; columna < ENCABEZADOS.length; columna++) {
                celdaTexto(encabezados, columna, ENCABEZADOS[columna], estilos.encabezado);
            }
            for (int i = 0; i < filas.size(); i++) {
                escribirFila(hoja.createRow(PRIMERA_FILA_DATOS + i), filas.get(i), estilos);
            }
            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar la planilla de Santander", e);
        }
    }

    /** Fila 11 de la guía: tipo de publicación (con lista desplegable) y acuerdo de recaudación. */
    private void escribirCabecera(Sheet hoja, Estilos estilos) {
        Row fila = hoja.createRow(FILA_CABECERA);
        fila.setHeightInPoints(22);
        celdaTexto(fila, 0, "Tipo de publicación", estilos.etiqueta);
        celdaTexto(fila, 1, TIPO_PUBLICACION, estilos.valorCabecera);
        celdaTexto(fila, 2, null, estilos.valorCabecera);
        hoja.addMergedRegion(new CellRangeAddress(FILA_CABECERA, FILA_CABECERA, 1, 2));
        celdaTexto(fila, 3, "Acuerdo de Recaudación", estilos.etiqueta);
        Cell acuerdo = fila.createCell(4);
        acuerdo.setCellValue(ACUERDO_RECAUDACION);
        acuerdo.setCellStyle(estilos.valorCabecera);

        DataValidationHelper ayudante = hoja.getDataValidationHelper();
        DataValidationConstraint lista = ayudante.createExplicitListConstraint(TIPOS_PUBLICACION);
        DataValidation validacion = ayudante.createValidation(lista,
                new CellRangeAddressList(FILA_CABECERA, FILA_CABECERA, 1, 1));
        validacion.setShowErrorBox(true);
        hoja.addValidationData(validacion);
    }

    private void escribirFila(Row fila, FilaPublicacionSantander datos, Estilos estilos) {
        texto(fila, 0, datos.nombre(), estilos.textoCentrado);
        texto(fila, 1, datos.cuit(), estilos.textoCentrado);
        numeroOTexto(fila, 2, datos.numeroCliente(), estilos);
        texto(fila, 3, datos.tipoDocumento(), estilos.texto);
        texto(fila, 4, datos.identificacion(), estilos.texto);
        texto(fila, 5, datos.vencimiento1(), estilos.textoDerecha);
        importe(fila, 6, datos.importe1(), estilos.importe);
        texto(fila, 7, datos.vencimiento2(), estilos.textoDerecha);
        importe(fila, 8, datos.importe2(), estilos.importe);
        texto(fila, 9, datos.observaciones(), estilos.texto);
        // Columna 10 (Email): la guía indica que todavía no está disponible.
        texto(fila, 11, datos.operacion(), estilos.texto);
    }

    private void celdaTexto(Row fila, int columna, String valor, CellStyle estilo) {
        Cell celda = fila.createCell(columna);
        if (valor != null) {
            celda.setCellValue(valor);
        }
        celda.setCellStyle(estilo);
    }

    private void texto(Row fila, int columna, String valor, CellStyle estilo) {
        if (valor == null || valor.isEmpty()) {
            return;
        }
        celdaTexto(fila, columna, valor, estilo);
    }

    private void numeroOTexto(Row fila, int columna, String valor, Estilos estilos) {
        if (valor == null || valor.isEmpty()) {
            return;
        }
        if (valor.matches("\\d{1,15}")) {
            Cell celda = fila.createCell(columna);
            celda.setCellValue(Long.parseLong(valor));
            celda.setCellStyle(estilos.entero);
        } else {
            celdaTexto(fila, columna, valor, estilos.texto);
        }
    }

    private void importe(Row fila, int columna, BigDecimal valor, CellStyle estilo) {
        if (valor == null) {
            return;
        }
        Cell celda = fila.createCell(columna);
        celda.setCellValue(valor.setScale(2, RoundingMode.HALF_UP).doubleValue());
        celda.setCellStyle(estilo);
    }

    /**
     * Estilos del libro: encabezado rojo Santander, texto (formato {@code @}, para no perder ceros),
     * entero e importe {@code 0.00}.
     */
    private static final class Estilos {

        final CellStyle encabezado;
        final CellStyle etiqueta;
        final CellStyle valorCabecera;
        final CellStyle texto;
        final CellStyle textoCentrado;
        final CellStyle textoDerecha;
        final CellStyle entero;
        final CellStyle importe;

        Estilos(XSSFWorkbook libro) {
            DataFormat formato = libro.createDataFormat();

            XSSFFont letraEncabezado = libro.createFont();
            letraEncabezado.setBold(true);
            letraEncabezado.setColor(IndexedColors.WHITE.getIndex());

            XSSFCellStyle rojo = libro.createCellStyle();
            rojo.setFillForegroundColor(new XSSFColor(new byte[] {(byte) 0xEC, 0x00, 0x00}, null));
            rojo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            rojo.setFont(letraEncabezado);
            rojo.setAlignment(HorizontalAlignment.CENTER);
            rojo.setVerticalAlignment(VerticalAlignment.CENTER);
            rojo.setWrapText(true);
            encabezado = rojo;

            XSSFFont letraEtiqueta = libro.createFont();
            letraEtiqueta.setBold(true);
            XSSFColor gris = new XSSFColor(new byte[] {(byte) 0xD9, (byte) 0xD9, (byte) 0xD9}, null);

            XSSFCellStyle fondoEtiqueta = libro.createCellStyle();
            fondoEtiqueta.setFillForegroundColor(gris);
            fondoEtiqueta.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            fondoEtiqueta.setFont(letraEtiqueta);
            fondoEtiqueta.setVerticalAlignment(VerticalAlignment.CENTER);
            etiqueta = fondoEtiqueta;

            XSSFCellStyle fondoValor = libro.createCellStyle();
            fondoValor.setFillForegroundColor(gris);
            fondoValor.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            fondoValor.setAlignment(HorizontalAlignment.CENTER);
            fondoValor.setVerticalAlignment(VerticalAlignment.CENTER);
            valorCabecera = fondoValor;

            texto = libro.createCellStyle();
            texto.setDataFormat(formato.getFormat("@"));

            textoCentrado = libro.createCellStyle();
            textoCentrado.setDataFormat(formato.getFormat("@"));
            textoCentrado.setAlignment(HorizontalAlignment.CENTER);

            textoDerecha = libro.createCellStyle();
            textoDerecha.setDataFormat(formato.getFormat("@"));
            textoDerecha.setAlignment(HorizontalAlignment.RIGHT);

            entero = libro.createCellStyle();
            entero.setDataFormat(formato.getFormat("0"));
            entero.setAlignment(HorizontalAlignment.RIGHT);

            importe = libro.createCellStyle();
            importe.setDataFormat(formato.getFormat("0.00"));
            importe.setAlignment(HorizontalAlignment.RIGHT);
        }
    }

}