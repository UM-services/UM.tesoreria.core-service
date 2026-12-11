package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.parser;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.application.exception.ImportacionPagoException;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.CanalImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.LineaImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.ParserArchivoPago;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Parser del archivo de pagos en efectivo de Santander (Excel con las hojas
 * {@code Datos generales del pago} e {@code Instrumentos de pago}).
 *
 * <p>Cada fila de "Datos generales del pago" es un comprobante pagado. La columna
 * {@code Descripción de comprobante} trae los 15 caracteres del id de factura que se publicó en el
 * archivo de "generar archivos" (el mismo que PagoMisCuentas): facultad (2), tipo de chequera (3),
 * serie (5), alternativa (2), producto (1) y cuota (2).</p>
 *
 * <p>{@code Importe del pago} es el total del pago y se repite en cada comprobante del mismo
 * {@code Id de pago}; el importe de cada comprobante sale de {@code Saldo de deuda}. Con un solo
 * comprobante se toma el importe del pago. Con varios se reparte en el orden del archivo: cada
 * comprobante recibe como máximo su saldo y el último absorbe lo que sobre, de modo que lo imputado
 * siempre suma lo que informó el banco.</p>
 *
 * <p>La fecha de acreditación y la marca salen de la hoja de instrumentos, cruzando por
 * {@code Id de pago}. Se localizan las columnas por el texto del encabezado, no por la posición.</p>
 */
@Component
public class SantanderEfectivoFileParser implements ParserArchivoPago {

    static final int TIPO_PAGO_ID = 19;
    static final int LONGITUD_ID_FACTURA = 15;

    private static final String HOJA_PAGOS = "datos generales del pago";
    private static final String HOJA_INSTRUMENTOS = "instrumentos de pago";
    private static final int MAX_FILAS_ENCABEZADO = 40;
    private static final ZoneOffset ZONE = ZoneOffset.UTC;
    private static final DateTimeFormatter[] FORMATOS_FECHA = {
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("yyyyMMdd")
    };

    @Override
    public CanalImportacion canal() {
        return CanalImportacion.SANTANDER_EFECTIVO;
    }

    @Override
    public List<LineaImportacion> parsear(String filename, byte[] contenido) {
        try (Workbook libro = new XSSFWorkbook(new ByteArrayInputStream(contenido))) {
            Sheet pagos = hoja(libro, HOJA_PAGOS, 0);
            Sheet instrumentos = hoja(libro, HOJA_INSTRUMENTOS, 1);
            Map<String, Acreditacion> acreditaciones = acreditaciones(instrumentos);
            return lineas(pagos, acreditaciones);
        } catch (IOException | RuntimeException e) {
            if (e instanceof ImportacionPagoException importacion) {
                throw importacion;
            }
            throw new ImportacionPagoException(
                    "El archivo no es un Excel (.xlsx) válido de Santander: " + e.getMessage(), e);
        }
    }

    private List<LineaImportacion> lineas(Sheet hoja, Map<String, Acreditacion> acreditaciones) {
        Encabezado encabezado = encabezado(hoja, "id de pago", "descripcion de comprobante");
        int colId = encabezado.columna("id de pago");
        int colComprobante = encabezado.columna("descripcion de comprobante");
        int colFecha = encabezado.columna("fecha de pago");
        int colImporte = encabezado.columna("importe del pago");
        int colSaldo = encabezado.opcional("saldo de deuda");

        Map<String, List<Fila>> porPago = new LinkedHashMap<>();
        for (int i = encabezado.fila() + 1; i <= hoja.getLastRowNum(); i++) {
            Row row = hoja.getRow(i);
            if (row == null) {
                continue;
            }
            String idPago = texto(celda(row, colId));
            String comprobante = idFactura(celda(row, colComprobante));
            if (idPago.isEmpty() || comprobante == null) {
                continue;
            }
            porPago.computeIfAbsent(idPago, clave -> new ArrayList<>()).add(new Fila(
                    i + 1,
                    idPago,
                    comprobante,
                    fecha(celda(row, colFecha)),
                    importe(celda(row, colImporte)),
                    importe(celda(row, colSaldo))));
        }

        List<LineaImportacion> lineas = new ArrayList<>();
        porPago.values().forEach(grupo -> repartir(grupo, acreditaciones, lineas));
        lineas.sort((a, b) -> Integer.compare(a.getNumeroLinea(), b.getNumeroLinea()));
        return lineas;
    }

    private void repartir(List<Fila> grupo, Map<String, Acreditacion> acreditaciones,
                          List<LineaImportacion> destino) {
        BigDecimal total = grupo.get(0).importePago() == null ? BigDecimal.ZERO : grupo.get(0).importePago();
        BigDecimal restante = total;
        for (int i = 0; i < grupo.size(); i++) {
            Fila fila = grupo.get(i);
            BigDecimal importe;
            if (grupo.size() == 1) {
                importe = total;
            } else if (i == grupo.size() - 1) {
                importe = restante;
            } else {
                BigDecimal saldo = fila.saldo() == null ? restante : fila.saldo();
                importe = saldo.min(restante);
            }
            restante = restante.subtract(importe);

            Acreditacion acreditacion = acreditaciones.get(fila.idPago());
            OffsetDateTime fechaAcreditacion = acreditacion != null && acreditacion.fecha() != null
                    ? acreditacion.fecha() : fila.fechaPago();
            destino.add(LineaImportacion.builder()
                    .numeroLinea(fila.numeroLinea())
                    .referencia(fila.comprobante())
                    .facultadId(entero(fila.comprobante(), 0, 2))
                    .tipoChequeraId(entero(fila.comprobante(), 2, 5))
                    .chequeraSerieId(Long.valueOf(fila.comprobante().substring(5, 10)))
                    .alternativaId(entero(fila.comprobante(), 10, 12))
                    .productoId(entero(fila.comprobante(), 12, 13))
                    .cuotaId(entero(fila.comprobante(), 13, 15))
                    .fechaPago(fila.fechaPago())
                    .importe(importe)
                    .fechaAcreditacion(fechaAcreditacion)
                    .marcaAcreditacion(acreditacion == null ? null : acreditacion.marca())
                    .tipoPagoId(TIPO_PAGO_ID)
                    .build());
        }
    }

    private Map<String, Acreditacion> acreditaciones(Sheet hoja) {
        Map<String, Acreditacion> mapa = new HashMap<>();
        if (hoja == null) {
            return mapa;
        }
        Encabezado encabezado = encabezado(hoja, "id de pago", "fecha de acreditacion");
        int colId = encabezado.columna("id de pago");
        int colFecha = encabezado.columna("fecha de acreditacion");
        int colEstado = encabezado.opcional("tipo de estado - estado del instrumento");
        for (int i = encabezado.fila() + 1; i <= hoja.getLastRowNum(); i++) {
            Row row = hoja.getRow(i);
            if (row == null) {
                continue;
            }
            String idPago = texto(celda(row, colId));
            if (idPago.isEmpty()) {
                continue;
            }
            mapa.putIfAbsent(idPago, new Acreditacion(fecha(celda(row, colFecha)),
                    marca(texto(celda(row, colEstado)))));
        }
        return mapa;
    }

    /**
     * El estado viene como {@code "[] ACREDITADO  - FINAL"}: lo que está entre corchetes es la marca
     * de acreditación (vacía para efectivo, igual que en la guía de Santander).
     */
    static String marca(String estado) {
        if (estado == null) {
            return null;
        }
        int abre = estado.indexOf('[');
        int cierra = estado.indexOf(']');
        if (abre < 0 || cierra <= abre) {
            return null;
        }
        String marca = estado.substring(abre + 1, cierra).trim();
        return marca.isEmpty() ? null : marca;
    }

    private Sheet hoja(Workbook libro, String nombre, int alternativa) {
        for (int i = 0; i < libro.getNumberOfSheets(); i++) {
            if (normalizar(libro.getSheetName(i)).equals(nombre)) {
                return libro.getSheetAt(i);
            }
        }
        return alternativa < libro.getNumberOfSheets() ? libro.getSheetAt(alternativa) : null;
    }

    private Encabezado encabezado(Sheet hoja, String... obligatorias) {
        if (hoja == null) {
            throw new ImportacionPagoException("El archivo no tiene la hoja esperada");
        }
        int limite = Math.min(hoja.getLastRowNum(), MAX_FILAS_ENCABEZADO);
        for (int i = 0; i <= limite; i++) {
            Row row = hoja.getRow(i);
            if (row == null) {
                continue;
            }
            Map<String, Integer> columnas = new HashMap<>();
            for (Cell cell : row) {
                String titulo = normalizar(texto(cell));
                if (!titulo.isEmpty()) {
                    columnas.putIfAbsent(titulo, cell.getColumnIndex());
                }
            }
            boolean completo = true;
            for (String obligatoria : obligatorias) {
                completo &= columnas.containsKey(obligatoria);
            }
            if (completo) {
                return new Encabezado(i, columnas);
            }
        }
        throw new ImportacionPagoException("No se encontró el encabezado esperado ("
                + String.join(", ", obligatorias) + ") en la hoja " + hoja.getSheetName());
    }

    private Cell celda(Row row, int columna) {
        return columna < 0 ? null : row.getCell(columna);
    }

    private String idFactura(Cell cell) {
        String valor = texto(cell);
        if (valor.isEmpty() || !valor.chars().allMatch(Character::isDigit)) {
            return null;
        }
        if (valor.length() > LONGITUD_ID_FACTURA) {
            return null;
        }
        // Si Excel guardó el id como número se perdieron los ceros de la izquierda.
        return "0".repeat(LONGITUD_ID_FACTURA - valor.length()) + valor;
    }

    private Integer entero(String valor, int desde, int hasta) {
        return Integer.valueOf(valor.substring(desde, hasta));
    }

    private BigDecimal importe(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        String valor = texto(cell).replace("$", "").replace(" ", "");
        if (valor.isEmpty()) {
            return null;
        }
        if (valor.contains(",")) {
            valor = valor.replace(".", "").replace(',', '.');
        }
        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private OffsetDateTime fecha(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate().atStartOfDay().atOffset(ZONE);
        }
        String valor = texto(cell);
        if (valor.length() > 10) {
            valor = valor.substring(0, 10);
        }
        for (DateTimeFormatter formato : FORMATOS_FECHA) {
            try {
                return LocalDate.parse(valor, formato).atStartOfDay().atOffset(ZONE);
            } catch (RuntimeException e) {
                // se prueba el siguiente formato
            }
        }
        return null;
    }

    private String texto(Cell cell) {
        if (cell == null) {
            return "";
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> new BigDecimal(cell.getNumericCellValue()).toBigInteger().toString();
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }

    private String normalizar(String valor) {
        return Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .trim();
    }

    private record Fila(int numeroLinea, String idPago, String comprobante, OffsetDateTime fechaPago,
                        BigDecimal importePago, BigDecimal saldo) {
    }

    private record Acreditacion(OffsetDateTime fecha, String marca) {
    }

    private record Encabezado(int fila, Map<String, Integer> columnas) {

        int columna(String titulo) {
            Integer indice = columnas.get(titulo);
            if (indice == null) {
                throw new ImportacionPagoException("Falta la columna \"" + titulo + "\" en el archivo");
            }
            return indice;
        }

        int opcional(String titulo) {
            Integer indice = columnas.get(titulo);
            return indice == null ? -1 : indice;
        }
    }

}