package um.tesoreria.core.service.facade;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoService;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.service.FacultadService;
import um.tesoreria.core.hexagonal.dependencias.geografica.application.service.GeograficaService;
import um.tesoreria.core.hexagonal.personas.documento.application.service.DocumentoService;
import um.tesoreria.core.hexagonal.personas.domicilio.application.service.DomicilioService;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.model.Provincia;
import um.tesoreria.core.service.ProvinciaService;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.util.CuitTool;

/**
 * «Generar Río» (legacy {@code frmContratoAjustar.cmdGenerar}): planilla de alta de
 * beneficiarios para el banco con los contratos vigentes a una fecha de referencia.
 *
 * <p>
 * Reproduce las 24 columnas del export legacy (SQL de {@code clsREPContrato.exportarVigentes})
 * con la misma semántica de INNER JOIN: un contrato sin persona/domicilio/provincia no genera
 * fila. El CUIT se resuelve <b>sólo para el archivo</b> (normalizado a 11 dígitos o generado
 * con documento y sexo); no se modifica el dato de la persona.
 * </p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ContratoRioService {

    private static final String CALLE_POR_DEFECTO = "Boulogne Sur Mer 683";
    private static final String PAIS_NACIMIENTO = "80";
    private static final String ESTADO_CIVIL = "S";
    private static final String CARGO_FUNCION = "9";
    private static final String CONTRATADO = "S";

    private final ContratoService contratoService;
    private final PersonaService personaService;
    private final DomicilioService domicilioService;
    private final ProvinciaService provinciaService;
    private final DocumentoService documentoService;
    private final FacultadService facultadService;
    private final GeograficaService geograficaService;

    public byte[] generar(OffsetDateTime referencia) {
        List<Contrato> contratos = contratoService.getContratosVigentes(referencia);

        try (Workbook book = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            CellStyle bold = styleBold(book);
            CellStyle normal = book.createCellStyle();
            CellStyle date = book.createCellStyle();
            date.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

            Sheet sheet = book.createSheet("Contratos");
            int fila = -1;
            Row row = sheet.createRow(++fila);
            row.createCell(0).setCellValue("Contrato " + referencia.toLocalDate());
            row.getCell(0).setCellStyle(bold);
            sheet.createRow(++fila);
            row = sheet.createRow(++fila);
            String[] headers = { "NumeroDeEmpresa", "TipoDeDocumento", "NumeroDeDocumento", "TitularApellido",
                    "TitularNombre", "TitularFechaNac", "PaisDeNacimiento", "DireccionCalle", "DireccionNumero",
                    "DireccionPiso", "DireccionDpto", "DireccCodPostal", "DireccCodProv", "DDNTelefono", "Telefono",
                    "Sexo", "EstadoCivil", "NumeroInscripcion", "IngresoMensualNeto", "CargoFuncion", "Contratado",
                    "FechaIngreso", "Sucursal", "Sede" };
            for (int columna = 0; columna < headers.length; columna++) {
                row.createCell(columna).setCellValue(headers[columna]);
                row.getCell(columna).setCellStyle(bold);
            }

            for (Contrato contrato : contratos) {
                Fila filaRio = armarFila(contrato);
                if (filaRio == null) {
                    continue;
                }
                row = sheet.createRow(++fila);
                row.createCell(0).setCellValue(" ");
                row.createCell(1).setCellValue(filaRio.tipoDocumento());
                row.createCell(2).setCellValue(contrato.getPersonaId().doubleValue());
                row.createCell(3).setCellValue(mayusculas(filaRio.apellido()));
                row.createCell(4).setCellValue(mayusculas(filaRio.nombre()));
                row.createCell(5).setCellValue(" ");
                row.createCell(6).setCellValue(PAIS_NACIMIENTO);
                row.createCell(7).setCellValue(filaRio.calle());
                row.createCell(8).setCellValue(nulo(filaRio.puerta()));
                row.createCell(9).setCellValue(nulo(filaRio.piso()));
                row.createCell(10).setCellValue(nulo(filaRio.dpto()));
                row.createCell(11).setCellValue(nulo(filaRio.codigoPostal()));
                row.createCell(12).setCellValue(filaRio.codigoProvincia() == null ? 0
                        : filaRio.codigoProvincia().doubleValue());
                row.createCell(13).setCellValue(" ");
                row.createCell(14).setCellValue(nulo(filaRio.telefono()));
                row.createCell(15).setCellValue(nulo(filaRio.sexo()));
                row.createCell(16).setCellValue(ESTADO_CIVIL);
                row.createCell(17).setCellValue(filaRio.cuit());
                row.createCell(18).setCellValue(filaRio.ingresoMensual() == null ? 0D
                        : filaRio.ingresoMensual().doubleValue());
                row.createCell(19).setCellValue(CARGO_FUNCION);
                row.createCell(20).setCellValue(CONTRATADO);
                if (filaRio.fechaIngreso() != null) {
                    row.createCell(21).setCellValue(filaRio.fechaIngreso());
                    row.getCell(21).setCellStyle(date);
                } else {
                    row.createCell(21).setCellValue("");
                }
                row.createCell(22).setCellValue(filaRio.sucursal());
                row.createCell(23).setCellValue(nulo(filaRio.sede()));
            }

            for (int columna = 0; columna < headers.length; columna++) {
                sheet.autoSizeColumn(columna);
            }
            book.write(output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar la planilla de beneficiarios", e);
        }
    }

    private Fila armarFila(Contrato contrato) {
        try {
            Persona persona = personaService.findByUnique(contrato.getPersonaId(), contrato.getDocumentoId());
            Domicilio domicilio = domicilioService.findByUnique(contrato.getPersonaId(), contrato.getDocumentoId());
            Provincia provincia = provinciaService.findByUnique(contrato.getFacultadId(), domicilio.getProvinciaId());
            String tipoDocumento = documentoService.findByDocumentoId(contrato.getDocumentoId()).getNombre();
            String sede = geograficaService.findByGeograficaId(contrato.getGeograficaId())
                    .map(geografica -> geografica.getNombre()).orElse("");
            // Se resuelve la facultad para validar el contrato como en el legacy (INNER JOIN);
            // el nombre no se exporta.
            facultadService.findByFacultadId(contrato.getFacultadId());

            String calle = domicilio.getCalle() == null || domicilio.getCalle().isBlank()
                    ? CALLE_POR_DEFECTO
                    : domicilio.getCalle();
            String cuit = CuitTool.paraArchivo(persona.getCuit(), persona.getPersonaId().toPlainString(),
                    persona.getSexo());

            return new Fila(tipoDocumento, persona.getApellido(), persona.getNombre(), calle,
                    domicilio.getPuerta(), domicilio.getPiso(), domicilio.getDpto(), domicilio.getCodigoPostal(),
                    provincia.getCodigosantander(), domicilio.getTelefono(), persona.getSexo(), cuit,
                    contrato.getCanonMensualSinAjuste(), contrato.getDesde() == null ? null : contrato.getDesde().toLocalDateTime(),
                    sucursal(contrato.getGeograficaId()),
                    sede);
        } catch (RuntimeException e) {
            log.debug("Contrato {} sin datos completos para la planilla Río: {}", contrato.getContratoId(),
                    e.getMessage());
            return null;
        }
    }

    /** Sucursal del banco según la sede, como el CASE del legacy (1 → 467, 2 → 262). */
    private static int sucursal(Integer geograficaId) {
        if (geograficaId == null) {
            return 0;
        }
        return switch (geograficaId) {
            case 1 -> 467;
            case 2 -> 262;
            default -> 0;
        };
    }

    private static CellStyle styleBold(Workbook book) {
        CellStyle style = book.createCellStyle();
        Font font = book.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private static String nulo(String valor) {
        return valor == null ? "" : valor;
    }

    private static String mayusculas(String valor) {
        return valor == null ? "" : valor.toUpperCase();
    }

    private record Fila(String tipoDocumento, String apellido, String nombre, String calle, String puerta,
            String piso, String dpto, String codigoPostal, Integer codigoProvincia, String telefono, String sexo,
            String cuit, BigDecimal ingresoMensual, java.time.LocalDateTime fechaIngreso, int sucursal, String sede) {
    }
}
