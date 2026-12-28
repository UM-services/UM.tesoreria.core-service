package um.tesoreria.core.hexagonal.sheet.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.sheet.domain.model.SheetData;
import um.tesoreria.core.hexagonal.sheet.domain.ports.in.SheetUseCase;
import um.tesoreria.core.hexagonal.sheet.domain.ports.out.SheetGateway;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SheetService implements SheetUseCase {

    private final SheetGateway gateway;
    private final Environment environment;

    public String generateIngresos(Integer anho, Integer mes) {
        String path = environment.getProperty("path.files");

        String filename = path + "ingresos" + anho + String.format("%02d", mes) + ".xlsx";

        Workbook book = null;
        CellStyle styleNormal = null;
        CellStyle styleBold = null;
        Sheet sheet = makeWorkbook(book, styleNormal, styleBold, "Ingresos");

        Row row = null;
        int fila = 0;
        row = sheet.createRow(fila);
        this.setCellString(row, 0, "#Facultad", styleBold);
        this.setCellString(row, 1, "Facultad", styleBold);
        this.setCellString(row, 2, "#Sede", styleBold);
        this.setCellString(row, 3, "Sede", styleBold);
        this.setCellString(row, 4, "#Tipo Pago", styleBold);
        this.setCellString(row, 5, "Tipo Pago", styleBold);
        this.setCellString(row, 6, "Periodo", styleBold);
        this.setCellString(row, 7, "Cantidad", styleBold);
        this.setCellString(row, 8, "Total", styleBold);

        Map<Integer, SheetData.FacultadData> facultades = gateway.findAllFacultades().stream().collect(Collectors.toMap(SheetData.FacultadData::getFacultadId, facultad -> facultad));

        Map<Integer, SheetData.GeograficaData> geograficas = gateway.findAllGeograficas().stream().collect(Collectors.toMap(SheetData.GeograficaData::getGeograficaId, geografica -> geografica));

        Map<Integer, SheetData.TipoPagoData> tipos = gateway.findAllTiposPago().stream().collect(Collectors.toMap(SheetData.TipoPagoData::getTipoPagoId, tipoPago -> tipoPago));

        for (SheetData.IngresoPeriodoData ingresoperiodo : gateway.findIngresosByPeriodo(anho, mes)) {
            SheetData.FacultadData facultad = facultades.get(ingresoperiodo.getFacultadId());
            SheetData.GeograficaData geografica = geograficas.get(ingresoperiodo.getGeograficaId());
            SheetData.TipoPagoData tipopago = tipos.get(ingresoperiodo.getTipopagoId());
            row = sheet.createRow(++fila);
            this.setCellInteger(row, 0, ingresoperiodo.getFacultadId(), styleNormal);
            this.setCellString(row, 1, facultad.getNombre(), styleNormal);
            this.setCellInteger(row, 2, ingresoperiodo.getGeograficaId(), styleNormal);
            this.setCellString(row, 3, geografica.getNombre(), styleNormal);
            this.setCellInteger(row, 4, ingresoperiodo.getTipopagoId(), styleNormal);
            this.setCellString(row, 5, tipopago.getNombre(), styleNormal);
            this.setCellString(row, 6, mes + "/" + anho, styleNormal);
            this.setCellInteger(row, 7, ingresoperiodo.getCantidad(), styleNormal);
            this.setCellBigDecimal(row, 8, ingresoperiodo.getTotal(), styleNormal);
        }

        for (int column = 0; column < sheet.getRow(0).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error escribiendo ingresos");
        }
        return filename;
    }

    public String generateDeuda(Integer facultadId, Integer lectivoId, Boolean soloDeudores, List<Integer> tipoChequeraIds) {

        String path = environment.getProperty("path.files");
        String filename = path + "deuda." + facultadId + "." + lectivoId + ".xlsx";

        Workbook book = new XSSFWorkbook();

        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        SheetData.FacultadData facultad = gateway.findFacultadById(facultadId);
        SheetData.LectivoData lectivo = gateway.findLectivoById(lectivoId)
                .orElseThrow(() -> new IllegalStateException("Cannot find Lectivo " + lectivoId));
        Map<Integer, SheetData.LectivoData> lectivos = gateway.findAllLectivos().stream().collect(Collectors.toMap(SheetData.LectivoData::getLectivoId, ciclo -> ciclo));
        // Sincroniza Carreras
        gateway.sincronizarCarrera(facultadId);

        Sheet sheet = book.createSheet("Deuda");
        Row row = null;
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 1, "Facultad", styleNormal);
        this.setCellString(row, 2, facultad.getNombre(), styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 1, "Lectivo", styleNormal);
        this.setCellString(row, 2, lectivo.getNombre(), styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "#", styleBold);
        this.setCellString(row, 1, "Documento", styleBold);
        this.setCellString(row, 2, "Apellido, Nombre", styleBold);
        this.setCellString(row, 3, "Chequera", styleBold);
        this.setCellString(row, 4, "Baja Tesorería", styleBold);
        this.setCellString(row, 5, "Baja Facultad", styleBold);
        this.setCellString(row, 6, "Sede", styleBold);
        this.setCellString(row, 7, "Tipo Chequera", styleBold);
        this.setCellString(row, 8, "Tipo Arancel", styleBold);
        this.setCellString(row, 9, "Fecha Emisión", styleBold);
        this.setCellString(row, 10, "Deuda", styleBold);
        this.setCellString(row, 11, "Cuotas", styleBold);
        this.setCellString(row, 12, "Carrera", styleBold);
        this.setCellString(row, 13, "Curso", styleBold);
        this.setCellString(row, 14, "Personal", styleBold);
        this.setCellString(row, 15, "Institucional", styleBold);
        this.setCellString(row, 16, "Vencimiento 1", styleBold);
        this.setCellString(row, 17, "Importe 1", styleBold);

        Map<String, SheetData.CarreraKeyData> carreras = gateway.findCarreraKeysByFacultad(facultadId).stream().collect(Collectors.toMap(SheetData.CarreraKeyData::getUnified, carrera -> carrera));
        Map<Integer, SheetData.TipoChequeraData> tipos = gateway.findAllTiposChequera().stream().collect(Collectors.toMap(SheetData.TipoChequeraData::getTipoChequeraId, tipo -> tipo));
        List<SheetData.LegajoSaveData> legajosUpdate = new ArrayList<>();

        for (Integer tipochequeraId : tipoChequeraIds) {
            SheetData.TipoChequeraData tipoChequera = new SheetData.TipoChequeraData();
            SheetData.GeograficaData geografica = new SheetData.GeograficaData();
            if (tipos.containsKey(tipochequeraId)) {
                tipoChequera = tipos.get(tipochequeraId);
                if (tipoChequera.getGeograficaId() != null) {
                    geografica = new SheetData.GeograficaData(tipoChequera.getGeograficaId(),
                            tipoChequera.getGeograficaNombre());
                }
            }
            List<SheetData.ChequeraSerieData> chequeraList = gateway.findChequeraSeriesByFacultadLectivoTipo(facultadId, lectivoId, tipochequeraId);
            Map<String, SheetData.ChequeraSerieData> chequeras = chequeraList.stream().collect(Collectors.toMap(SheetData.ChequeraSerieData::getPersonaKey, Function.identity(), (chequera, replacement) -> chequera));
            Map<Long, SheetData.BajaData> bajas = gateway.findBajasByChequeraIds(chequeraList.stream().map(SheetData.ChequeraSerieData::getChequeraId).collect(Collectors.toList())).stream().collect(Collectors.toMap(SheetData.BajaData::getChequeraId, Function.identity(), (baja, replacement) -> baja));
            List<String> keys = new ArrayList<>(chequeras.keySet());
            Map<String, SheetData.LegajoKeyData> legajos = gateway.findLegajoKeysByFacultadAndUnifieds(facultadId, keys).stream().collect(Collectors.toMap(SheetData.LegajoKeyData::getUnified, Function.identity(), (legajo, replacement) -> legajo));
            Map<String, SheetData.LegajoKeyFacultadData> legajosFacultad = gateway.findLegajosFacultadByKeys(facultad.getFacultadId(), keys).stream().collect(Collectors.toMap(SheetData.LegajoKeyFacultadData::getPersonakey, Function.identity(), (legajo, replacement) -> legajo));
            Map<String, SheetData.DomicilioKeyData> domicilios = gateway.findDomiciliosByUnifieds(keys).stream().collect(Collectors.toMap(SheetData.DomicilioKeyData::getUnified, domicilio -> domicilio));

            for (SheetData.PersonaKeyData persona : gateway.findPersonasByUnifieds(keys, List.of("apellido", "nombre"))) {
                SheetData.ChequeraSerieData chequeraSerie = chequeras.get(persona.getUnified());
                SheetData.DeudaChequeraData deudaChequeraDto = gateway.calculateDeuda(chequeraSerie.getFacultadId(), chequeraSerie.getTipoChequeraId(), chequeraSerie.getChequeraSerieId());
                boolean show = true;
                if (soloDeudores) {
                    if (deudaChequeraDto.getDeuda().compareTo(BigDecimal.ZERO) == 0) {
                        show = false;
                    }
                }
                if (show) {
                    Long legajoId = null;
                    if (legajos.containsKey(persona.getUnified())) {
                        legajoId = legajos.get(persona.getUnified()).getLegajoId();
                    }
                    SheetData.LegajoSaveData legajo = null;
                    SheetData.LegajoKeyFacultadData legajoFacultad = legajosFacultad.get(persona.getUnified());
                    if (legajoFacultad != null) {
                        Integer lectivoIdAdd = legajoFacultad.getLectivoId();
                        if (!lectivos.containsKey(lectivoIdAdd)) {
                            lectivoIdAdd = lectivoId;
                        }
                        legajo = SheetData.LegajoSaveData.builder().legajoId(legajoId)
                                .personaId(legajoFacultad.getPersonaId())
                                .documentoId(legajoFacultad.getDocumentoId())
                                .facultadId(legajoFacultad.getFacultadId())
                                .numeroLegajo(legajoFacultad.getNumerolegajo())
                                .fecha(legajoFacultad.getFecha()).lectivoId(lectivoIdAdd)
                                .planId(legajoFacultad.getPlanId())
                                .carreraId(legajoFacultad.getCarreraId()).tieneCarrera((byte) 1)
                                .geograficaId(legajoFacultad.getGeograficaId())
                                .contrasenha(legajoFacultad.getContrasenha())
                                .intercambio(legajoFacultad.getIntercambio()).build();
                        legajosUpdate.add(legajo);
                    }
                    SheetData.ArancelTipoData arancelTipo = new SheetData.ArancelTipoData(null, chequeraSerie.getArancelTipoDescripcion());
                    SheetData.CarreraKeyData carrera = null;
                    if (legajo != null)
                        carrera = carreras.get(legajo.getFacultadId() + "." + legajo.getPlanId() + "." + legajo.getCarreraId());
                    SheetData.DomicilioKeyData domicilio = domicilios.get(persona.getUnified());
                    row = sheet.createRow(++fila);
                    this.setCellInteger(row, 0, fila - 2, styleNormal);
                    this.setCellBigDecimal(row, 1, persona.getPersonaId(), styleNormal);
                    this.setCellString(row, 2, persona.getApellido() + ", " + persona.getNombre(), styleNormal);
                    this.setCellLong(row, 3, chequeraSerie.getChequeraSerieId(), styleNormal);
                    // Baja Tsoreria
                    if (bajas.containsKey(chequeraSerie.getChequeraId())) {
                        SheetData.BajaData baja = bajas.get(chequeraSerie.getChequeraId());
                        this.setCellOffsetDateTime(row, 4, Objects.requireNonNull(baja.getFecha()).withOffsetSameInstant(ZoneOffset.UTC), styleDate);
                    }
                    var bajaFacultad = gateway.findBajaFacultad(facultadId, persona.getPersonaId(),
                            persona.getDocumentoId(), lectivoId).orElse(null);
                    if (bajaFacultad != null) {
                        this.setCellOffsetDateTime(row, 5, Objects.requireNonNull(bajaFacultad.getFecha()).withOffsetSameInstant(ZoneOffset.UTC), styleDate);
                    }
                    this.setCellString(row, 6, geografica.getNombre(), styleNormal);
                    this.setCellString(row, 7, tipoChequera.getNombre(), styleNormal);
                    assert arancelTipo != null;
                    this.setCellString(row, 8, arancelTipo.getDescripcion(), styleNormal);
                    if (chequeraSerie.getFecha() != null) {
                        this.setCellOffsetDateTime(row, 9, Objects.requireNonNull(chequeraSerie.getFecha()).withOffsetSameInstant(ZoneOffset.UTC), styleDate);
                    }
                    this.setCellBigDecimal(row, 10, deudaChequeraDto.getDeuda(), styleNormal);
                    this.setCellInteger(row, 11, deudaChequeraDto.getCuotas(), styleNormal);
                    if (carrera != null) {
                        this.setCellString(row, 12, carrera.getNombre(), styleNormal);
                    }
                    this.setCellInteger(row, 13, chequeraSerie.getCursoId(), styleNormal);
                    if (domicilio != null) {
                        this.setCellString(row, 14, domicilio.getEmailPersonal(), styleNormal);
                        this.setCellString(row, 15, domicilio.getEmailInstitucional(), styleNormal);
                    }
                    if (deudaChequeraDto.getVencimiento1() != null) {
                        this.setCellOffsetDateTime(row, 16, deudaChequeraDto.getVencimiento1().withOffsetSameInstant(ZoneOffset.UTC), styleDate);
                    }
                    this.setCellBigDecimal(row, 17, deudaChequeraDto.getImporte1(), styleNormal);
                }
            }
        }
        // Actualiza los legajos de la tesorería
        gateway.saveLegajos(legajosUpdate);

        for (int column = 0; column < sheet.getRow(2).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando deuda");
        }
        return filename;
    }

    public String generateEjercicioOp(Integer ejercicioId) {
        String path = environment.getProperty("path.files");

        String filename = path + "listaop." + ejercicioId + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("OP");
        Row row = null;
        SheetData.EjercicioData ejercicio = gateway.findEjercicioById(ejercicioId)
                .orElse(new SheetData.EjercicioData());
        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 2, ejercicio.getNombre(), styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Número", styleBold);
        this.setCellString(row, 1, "Fecha", styleBold);
        this.setCellString(row, 2, "Beneficiario", styleBold);
        this.setCellString(row, 3, "Importe", styleBold);
        this.setCellString(row, 4, "Cancelado", styleBold);
        this.setCellString(row, 5, "Concepto", styleBold);
        this.setCellString(row, 6, "Fecha Anulación", styleBold);
        this.setCellString(row, 7, "Sede", styleBold);

        List<SheetData.ProveedorMovimientoData> ordenes = gateway.findOrdenesPago(ejercicio.getFechaInicio().atStartOfDay().atOffset(ZoneOffset.UTC), ejercicio.getFechaFinal().atStartOfDay().atOffset(ZoneOffset.UTC));
        Map<Long, SheetData.ProveedorMovimientoData> ordenes_map = ordenes.stream().collect(Collectors.toMap(SheetData.ProveedorMovimientoData::getNumeroComprobante, Function.identity(), (movimiento, replacement) -> movimiento));
        Map<Integer, SheetData.GeograficaData> geograficas = gateway.findAllGeograficas().stream().collect(Collectors.toMap(SheetData.GeograficaData::getGeograficaId, Function.identity(), (geografica, replacement) -> geografica));
        long orden_minimo = ordenes.stream().mapToLong(SheetData.ProveedorMovimientoData::getNumeroComprobante).min().orElseThrow(NoSuchElementException::new);
        long orden_maximo = ordenes.stream().mapToLong(SheetData.ProveedorMovimientoData::getNumeroComprobante).max().orElseThrow(NoSuchElementException::new);

        for (Long orden_number = orden_minimo; orden_number <= orden_maximo; orden_number++) {
            SheetData.ProveedorMovimientoData movimiento = null;
            if (ordenes_map.containsKey(orden_number)) {
                movimiento = ordenes_map.get(orden_number);
            }
            row = sheet.createRow(++fila);
            this.setCellLong(row, 0, orden_number, styleNormal);
            if (movimiento != null) {
                this.setCellOffsetDateTime(row, 1, Objects.requireNonNull(movimiento.getFechaComprobante()).plusHours(3), styleDate);
                this.setCellString(row, 2, movimiento.getNombreBeneficiario(), styleNormal);
                this.setCellBigDecimal(row, 3, movimiento.getImporte(), styleNormal);
                this.setCellBigDecimal(row, 4, movimiento.getCancelado(), styleNormal);
                this.setCellString(row, 5, movimiento.getConcepto(), styleNormal);
                if (movimiento.getFechaAnulacion() != null) {
                    this.setCellOffsetDateTime(row, 6, movimiento.getFechaAnulacion().plusHours(3), styleDate);
                }
                if (movimiento.getGeograficaId() != null) {
                    SheetData.GeograficaData geografica = geograficas.get(movimiento.getGeograficaId());
                    this.setCellString(row, 7, geografica.getNombre(), styleNormal);
                }
            }
        }

        for (int column = 0; column < sheet.getRow(1).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error  en la generación de deuda");
        }
        return filename;
    }

    public String generateEficienciaPre(Integer facultadId, Integer lectivoId) {
        String path = environment.getProperty("path.files");

        String filename = path + "eficienciapre." + facultadId + "." + lectivoId + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("Eficiencia Pre");
        Row row;
        SheetData.LectivoData lectivo = gateway.findLectivoById(lectivoId)
                .orElse(new SheetData.LectivoData());

        SheetData.FacultadData facultad = gateway.findFacultadById(facultadId);

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, lectivo.getNombre(), styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Facultad", styleBold);
        this.setCellString(row, 1, "Sede", styleBold);
        this.setCellString(row, 2, "Carrera", styleBold);
        this.setCellString(row, 3, "Turno", styleBold);
        this.setCellString(row, 4, "Preuniversitarios", styleBold);
        this.setCellString(row, 5, "Con Chequera", styleBold);
        this.setCellString(row, 6, "Matriculados", styleBold);
        this.setCellString(row, 7, "Deuda", styleBold);

        Map<Integer, SheetData.GeograficaData> geograficas = gateway.findAllGeograficas().stream().collect(Collectors.toMap(SheetData.GeograficaData::getGeograficaId, geografica -> geografica));

        // Matriculados
        Map<String, SheetData.PreunivMatricResumenData> matriculas = gateway.findPreunivMatricResumen(facultad.getFacultadId(), lectivoId).stream().collect(Collectors.toMap(SheetData.PreunivMatricResumenData::getKey, matricula -> matricula));
        // Turnos
        Map<String, SheetData.PreTurnoData> turnos = gateway.findPreTurnos(facultad.getFacultadId(), lectivoId).stream().collect(Collectors.toMap(SheetData.PreTurnoData::getKey, turno -> turno));
        // Sincronizar carreras
        gateway.sincronizarCarrera(facultad.getFacultadId());

        Map<String, SheetData.PlanData> planes = gateway.findPlanesByFacultad(facultad.getFacultadId()).stream().collect(Collectors.toMap(SheetData.PlanData::getPlanKey, plan -> plan));
        Map<String, SheetData.CarreraData> carreras = gateway.findCarrerasByFacultad(facultad.getFacultadId()).stream().collect(Collectors.toMap(SheetData.CarreraData::getCarreraKey, carrera -> carrera));

        Map<String, SheetData.ChequeraPreunivData> chequerasPre = gateway.findChequeraPreunivByFacultadLectivo(facultadId, lectivoId - 1).stream().collect(Collectors.toMap(SheetData.ChequeraPreunivData::getPersonaKey, Function.identity(), (existing, chequera) -> chequera));

        for (SheetData.PreunivResumenData resumen : gateway.findPreunivResumen(facultad.getFacultadId(), lectivoId)) {
            // Recupera lista de alumnos inscriptos en el turno
            List<SheetData.PreunivCarreraData> preInscriptosCarrera = gateway.findPreunivCarrerasByCarrera(facultadId, lectivoId, resumen.getGeograficaId(), resumen.getTurnoId(), resumen.getPlanId(), resumen.getCarreraId());
            List<String> keysFacultad = preInscriptosCarrera.stream().map(pre -> pre.getPersonaId() + "." + pre.getDocumentoId()).collect(Collectors.toList());
            Map<String, SheetData.ChequeraPreunivData> chequerasPreInscriptos = gateway.findChequeraPreunivByFacultadLectivoGeograficaKeys(resumen.getFacultadId(), resumen.getLectivoId() - 1, resumen.getGeograficaId(), keysFacultad).stream().collect(Collectors.toMap(SheetData.ChequeraPreunivData::getPersonaKey, Function.identity(), (existing, chequera) -> chequera));

            // Elimina de chequerasPre todas las chequeras de inscriptos
            chequerasPreInscriptos.keySet().forEach(chequerasPre::remove);

            // Fila
            row = sheet.createRow(++fila);
            this.setCellString(row, 0, facultad.getNombre(), styleNormal);
            if (geograficas.containsKey(resumen.getGeograficaId())) {
                SheetData.GeograficaData geografica = geograficas.get(resumen.getGeograficaId());
                this.setCellString(row, 1, geografica.getNombre(), styleNormal);
            }
            if (carreras.containsKey(resumen.getFacultadId() + "." + resumen.getPlanId() + "." + resumen.getCarreraId())) {
                SheetData.PlanData plan = planes.get(resumen.getFacultadId() + "." + resumen.getPlanId());
                SheetData.CarreraData carrera = carreras.get(resumen.getFacultadId() + "." + resumen.getPlanId() + "." + resumen.getCarreraId());
                String nombreCarrera = "";
                if (plan != null) {
                    nombreCarrera += plan.getNombre();
                }
                if (carrera != null) {
                    nombreCarrera += " / " + carrera.getNombre();
                }
                this.setCellString(row, 2, nombreCarrera, styleBold);
            }
            if (turnos.containsKey(resumen.getFacultadId() + "." + resumen.getLectivoId() + "." + resumen.getGeograficaId() + "." + resumen.getTurnoId())) {
                SheetData.PreTurnoData turno = turnos.get(resumen.getFacultadId() + "." + resumen.getLectivoId() + "." + resumen.getGeograficaId() + "." + resumen.getTurnoId());
                this.setCellString(row, 3, turno.getNombre(), styleNormal);
            }
            this.setCellInteger(row, 4, resumen.getCantidad(), styleNormal);
            this.setCellInteger(row, 5, chequerasPreInscriptos.size(), styleNormal);
            int sinChequera = resumen.getCantidad() - chequerasPreInscriptos.size();
            this.setCellInteger(row, 6, 0, styleNormal);
            if (matriculas.containsKey(resumen.getKey())) {
                SheetData.PreunivMatricResumenData matricula = matriculas.get(resumen.getKey());
                this.setCellInteger(row, 6, matricula.getCantidad(), styleNormal);
            }
            // Calcula Deuda
            BigDecimal deuda = BigDecimal.ZERO;
            for (SheetData.ChequeraPreunivData chequera : chequerasPreInscriptos.values()) {
                try {
                    var serie = gateway.findChequeraSerieByUnique(chequera.getFacultadId(), chequera.getTipoChequeraId(), chequera.getChequeraSerieId()).orElseThrow(() -> new IllegalStateException("Cannot find ChequeraSerie"));
                    deuda = deuda.add(gateway.calculateDeuda(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId()).getDeuda());
                } catch (Exception e) {
                    deuda = deuda.add(gateway.calculateDeudaVacia().getDeuda());
                }
            }
            this.setCellBigDecimal(row, 7, deuda, styleNormal);
            // Lista los alumnos sin chequera
            if (sinChequera > 0) {
                List<String> keys = new ArrayList<>();
                for (String key : keysFacultad)
                    if (!chequerasPreInscriptos.containsKey(key)) keys.add(key);
                for (SheetData.PersonaKeyData persona : gateway.findPersonasByUnifieds(keys, List.of("apellido"))) {
                    row = sheet.createRow(++fila);
                    this.setCellString(row, 2, "(" + persona.getUnified() + ") - " + persona.getApellido() + ", " + persona.getNombre(), styleNormal);
                }
            }
        }

        ++fila;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Chequeras SIN Inscripto", styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Facultad", styleBold);
        this.setCellString(row, 1, "Sede", styleBold);
        this.setCellString(row, 2, "Apellido, Nombre", styleBold);
        this.setCellString(row, 3, "Número", styleBold);
        this.setCellString(row, 4, "Deuda", styleBold);
        for (SheetData.ChequeraPreunivData chequeraPreuniv : chequerasPre.values()) {
            row = sheet.createRow(++fila);
            this.setCellString(row, 0, chequeraPreuniv.getFacultadNombre(), styleNormal);
            this.setCellString(row, 1, chequeraPreuniv.getGeograficaNombre(), styleNormal);
            this.setCellString(row, 2, "(" + chequeraPreuniv.getPersonaKey() + ") - " + chequeraPreuniv.getPersonaApellido() + ", " + chequeraPreuniv.getPersonaNombre(), styleNormal);
            this.setCellString(row, 3, chequeraPreuniv.getChequera(), styleNormal);
            // Calcula Deuda
            BigDecimal deuda = BigDecimal.ZERO;
            try {
                var serie = gateway.findChequeraSerieByUnique(chequeraPreuniv.getFacultadId(), chequeraPreuniv.getTipoChequeraId(), chequeraPreuniv.getChequeraSerieId()).orElseThrow(() -> new IllegalStateException("Cannot find ChequeraSerie"));
                deuda = gateway.calculateDeuda(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId()).getDeuda();
            } catch (Exception e) {
                deuda = gateway.calculateDeudaVacia().getDeuda();
            }
            this.setCellBigDecimal(row, 4, deuda, styleNormal);
        }

        for (int column = 0; column < sheet.getRow(1).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando eficiencia pre");
        }
        return filename;
    }

    public String generateComparativoPre(Integer facultadId, Integer lectivoId) {
        String path = environment.getProperty("path.files");

        String filename = path + "comparativopre." + facultadId + "." + lectivoId + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("Comparativo Pre");
        Row row;
        SheetData.LectivoData lectivo = gateway.findLectivoById(lectivoId)
                .orElse(new SheetData.LectivoData());

        SheetData.FacultadData facultad = gateway.findFacultadById(facultadId);

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Facultad", styleNormal);
        this.setCellString(row, 1, facultad.getNombre(), styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Lectivo", styleNormal);
        this.setCellString(row, 1, lectivo.getNombre(), styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Tesorería", styleBold);
        this.setCellString(row, 7, "Facultad", styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Documento", styleBold);
        this.setCellString(row, 1, "Apellido, Nombre", styleBold);
        this.setCellString(row, 2, "Chequera", styleBold);
        this.setCellString(row, 3, "Sede", styleBold);
        this.setCellString(row, 4, "Tipo Chequera", styleBold);
        this.setCellString(row, 5, "Tipo Arancel", styleBold);
        this.setCellString(row, 6, "Carrera", styleBold);
        this.setCellString(row, 7, "Documento", styleBold);
        this.setCellString(row, 8, "Apellido, Nombre", styleBold);
        this.setCellString(row, 9, "Sede", styleBold);
        this.setCellString(row, 10, "Turno", styleBold);
        this.setCellString(row, 11, "Carrera", styleBold);

        Map<Integer, SheetData.ArancelTipoData> aranceles = gateway.findAllAranceles().stream().collect(Collectors.toMap(SheetData.ArancelTipoData::getArancelTipoId, arancelTipo -> arancelTipo));
        Map<Integer, SheetData.TipoChequeraData> tipos = gateway.findAllTiposChequera().stream().collect(Collectors.toMap(SheetData.TipoChequeraData::getTipoChequeraId, tipo -> tipo));
        Map<Integer, SheetData.GeograficaData> geograficas = gateway.findAllGeograficas().stream().collect(Collectors.toMap(SheetData.GeograficaData::getGeograficaId, geografica -> geografica));
        Map<String, SheetData.CarreraKeyData> carreras = gateway.findCarreraKeysByFacultad(facultad.getFacultadId()).stream().collect(Collectors.toMap(SheetData.CarreraKeyData::getUnified, carrera -> carrera));
        Map<String, SheetData.ChequeraPreunivData> chequeras = gateway.findChequeraPreunivByFacultadLectivo(facultad.getFacultadId(), lectivoId - 1).stream().collect(Collectors.toMap(SheetData.ChequeraPreunivData::getPersonaKey, Function.identity(), (chequera, replacement) -> chequera));
        List<String> keys = new ArrayList<>(chequeras.keySet());
        Map<String, SheetData.PersonaKeyData> personas = gateway.findPersonasByUnifieds(keys, null).stream().collect(Collectors.toMap(SheetData.PersonaKeyData::getUnified, persona -> persona));
        Map<String, SheetData.LegajoKeyData> legajos = gateway.findLegajoKeysByFacultadAndUnifieds(facultad.getFacultadId(), keys).stream().collect(Collectors.toMap(SheetData.LegajoKeyData::getUnified, legajo -> legajo));
        // Turnos
        Map<String, SheetData.PreTurnoData> turnos = gateway.findPreTurnos(facultad.getFacultadId(), lectivoId).stream().collect(Collectors.toMap(SheetData.PreTurnoData::getKey, turno -> turno));
        // Inscriptos preuniversitario
        List<SheetData.PreunivCarreraData> preInscriptosCarrera = gateway.findPreunivCarrerasByLectivo(facultad.getFacultadId(), lectivoId);
        Map<String, SheetData.PreunivCarreraData> preunivs_facultad = preInscriptosCarrera.stream().collect(Collectors.toMap(SheetData.PreunivCarreraData::getUnified, Function.identity(), (inscripcion, replacement) -> inscripcion));
        List<String> keysFacultad = preInscriptosCarrera.stream().map(pre -> pre.getPersonaId() + "." + pre.getDocumentoId()).collect(Collectors.toList());
        // Personas
        Map<String, SheetData.PersonaKeyFacultadData> personas_facultad = gateway.findPersonasFacultadByUnifieds(facultad.getFacultadId(), keysFacultad).stream().collect(Collectors.toMap(SheetData.PersonaKeyFacultadData::getUnified, persona -> persona));

        // Busca diferencias entre facultad y tesoreria
        java.util.Set<String> enFacultad = new java.util.HashSet<>();
        java.util.Set<String> enTesoreria = new java.util.HashSet<>();
        for (SheetData.PersonaKeyData persona : personas.values()) {
            if (personas_facultad.containsKey(persona.getUnified())) enFacultad.add(persona.getUnified());
        }
        for (SheetData.PersonaKeyFacultadData persona : personas_facultad.values()) {
            if (personas.containsKey(persona.getUnified())) enTesoreria.add(persona.getUnified());
        }

        // Llena planilla comunes
        for (SheetData.ChequeraPreunivData chequera : chequeras.values()) {
            SheetData.GeograficaData geografica = geograficas.get(chequera.getGeograficaId());
            SheetData.TipoChequeraData tipoChequera = tipos.get(chequera.getTipoChequeraId());
            SheetData.ArancelTipoData arancelTipo = aranceles.get(chequera.getArancelTipoId());
            SheetData.CarreraKeyData carrera = null;
            SheetData.PersonaKeyData persona = new SheetData.PersonaKeyData();
            Boolean show = false;
            if (personas.containsKey(chequera.getPersonaKey())) {
                persona = personas.get(chequera.getPersonaKey());
                show = enFacultad.contains(persona.getUnified());
            }
            if (show) {
                gateway.sincronizarCarreraAlumno(facultad.getFacultadId(), persona.getPersonaId(), persona.getDocumentoId());
                SheetData.LegajoKeyData legajo = legajos.get(persona.getUnified());
                if (legajo != null)
                    carrera = carreras.get(legajo.getFacultadId() + "." + legajo.getPlanId() + "." + legajo.getCarreraId());
                row = sheet.createRow(++fila);
                this.setCellString(row, 0, chequera.getPersonaKey(), styleNormal);
                this.setCellString(row, 1, persona.getApellido() + ", " + persona.getNombre(), styleNormal);
                this.setCellLong(row, 2, chequera.getChequeraSerieId(), styleNormal);
                this.setCellString(row, 3, geografica.getNombre(), styleNormal);
                this.setCellString(row, 4, tipoChequera.getNombre(), styleNormal);
                this.setCellString(row, 5, arancelTipo.getDescripcion(), styleNormal);
                if (carrera != null) this.setCellString(row, 6, carrera.getNombre(), styleNormal);

                // Datos Facultad
                SheetData.PreunivCarreraData inscripcion = preunivs_facultad.get(chequera.getPersonaKey());
                SheetData.PersonaKeyFacultadData persona_facultad = personas_facultad.get(inscripcion.getUnified());
                this.setCellString(row, 7, chequera.getPersonaKey(), styleNormal);
                this.setCellString(row, 8, persona_facultad.getApellido() + ", " + persona_facultad.getNombre(), styleNormal);
                geografica = geograficas.get(inscripcion.getGeograficaId());
                this.setCellString(row, 9, geografica.getNombre(), styleNormal);
                SheetData.PreTurnoData turno = turnos.get(inscripcion.getFacultadId() + "." + inscripcion.getLectivoId() + "." + inscripcion.getGeograficaId() + "." + inscripcion.getTurnoId());
                this.setCellString(row, 10, turno.getNombre(), styleNormal);
                carrera = carreras.get(inscripcion.getFacultadId() + "." + inscripcion.getPlanId() + "." + inscripcion.getCarreraId());
                if (carrera != null) {
                    this.setCellString(row, 11, carrera.getNombre(), styleNormal);
                }
            }
        }
        // Llena planilla sólo tesoreria
        for (SheetData.ChequeraPreunivData chequera : chequeras.values()) {
            SheetData.GeograficaData geografica = geograficas.get(chequera.getGeograficaId());
            SheetData.TipoChequeraData tipoChequera = tipos.get(chequera.getTipoChequeraId());
            SheetData.ArancelTipoData arancelTipo = aranceles.get(chequera.getArancelTipoId());
            SheetData.CarreraKeyData carrera = null;
            SheetData.PersonaKeyData persona = new SheetData.PersonaKeyData();
            Boolean show = false;
            if (personas.containsKey(chequera.getPersonaKey())) {
                persona = personas.get(chequera.getPersonaKey());
                show = enFacultad.contains(persona.getUnified());
            }
            if (!show) {
                SheetData.LegajoKeyData legajo = legajos.get(persona.getUnified());
                if (legajo != null)
                    carrera = carreras.get(legajo.getFacultadId() + "." + legajo.getPlanId() + "." + legajo.getCarreraId());
                row = sheet.createRow(++fila);
                this.setCellString(row, 0, chequera.getPersonaKey(), styleNormal);
                this.setCellString(row, 1, persona.getApellido() + ", " + persona.getNombre(), styleNormal);
                this.setCellLong(row, 2, chequera.getChequeraSerieId(), styleNormal);
                this.setCellString(row, 3, geografica.getNombre(), styleNormal);
                this.setCellString(row, 4, tipoChequera.getNombre(), styleNormal);
                this.setCellString(row, 5, arancelTipo.getDescripcion(), styleNormal);
                if (carrera != null) this.setCellString(row, 6, carrera.getNombre(), styleNormal);
            }
        }
        // Llena planilla sólo facultad
        for (SheetData.PreunivCarreraData inscripcion : preInscriptosCarrera) {
            Boolean show = false;
            if (personas_facultad.containsKey(inscripcion.getUnified())) {
                SheetData.PersonaKeyFacultadData persona_facultad = personas_facultad.get(inscripcion.getUnified());
                show = enTesoreria.contains(inscripcion.getUnified());
            }
            if (!show) {
                row = sheet.createRow(++fila);
                // Datos Facultad
                SheetData.PersonaKeyFacultadData persona_facultad = personas_facultad.get(inscripcion.getUnified());
                this.setCellString(row, 7, inscripcion.getUnified(), styleNormal);
                this.setCellString(row, 8, persona_facultad.getApellido() + ", " + persona_facultad.getNombre(), styleNormal);
                SheetData.GeograficaData geografica = geograficas.get(inscripcion.getGeograficaId());
                this.setCellString(row, 9, geografica.getNombre(), styleNormal);
                SheetData.PreTurnoData turno = turnos.get(inscripcion.getFacultadId() + "." + inscripcion.getLectivoId() + "." + inscripcion.getGeograficaId() + "." + inscripcion.getTurnoId());
                this.setCellString(row, 10, turno.getNombre(), styleNormal);
                SheetData.CarreraKeyData carrera = carreras.get(inscripcion.getFacultadId() + "." + inscripcion.getPlanId() + "." + inscripcion.getCarreraId());
                this.setCellString(row, 11, carrera.getNombre(), styleNormal);
            }
        }

        for (int column = 0; column < sheet.getRow(3).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando comparativo Pre");
        }
        return filename;
    }

    public String generateMatriculados(Integer facultadId, Integer lectivoId) {
        String path = environment.getProperty("path.files");

        String filename = path + "matriculados." + facultadId + "." + lectivoId + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("Matriculados");
        Row row;
        SheetData.LectivoData lectivo = gateway.findLectivoById(lectivoId)
                .orElse(new SheetData.LectivoData());

        SheetData.FacultadData facultad = gateway.findFacultadById(facultadId);

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Facultad", styleNormal);
        this.setCellString(row, 1, facultad.getNombre(), styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Lectivo", styleNormal);
        this.setCellString(row, 1, lectivo.getNombre(), styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Documento", styleBold);
        this.setCellString(row, 1, "Apellido, Nombre", styleBold);
        this.setCellString(row, 2, "Sede", styleBold);
        this.setCellString(row, 3, "Carrera", styleBold);
        this.setCellString(row, 4, "Fecha Matriculación", styleBold);
        this.setCellString(row, 5, "Intercambio", styleBold);
        this.setCellString(row, 6, "Curso", styleBold);
        this.setCellString(row, 7, "Tipo Chequera", styleBold);
        this.setCellString(row, 8, "Tipo Arancel", styleBold);
        this.setCellString(row, 9, "Chequera", styleBold);
        this.setCellString(row, 10, "Curso", styleBold);

        List<SheetData.InscripcionFacultadData> inscriptos = gateway.findInscripcionesByLectivo(facultadId, lectivoId);
        List<String> unifieds = inscriptos.stream().map(SheetData.InscripcionFacultadData::getPersonaKey).collect(Collectors.toList());
        Map<String, SheetData.PersonaKeyFacultadData> personas = gateway.findPersonasFacultadByUnifieds(facultadId, unifieds).stream().collect(Collectors.toMap(SheetData.PersonaKeyFacultadData::getUnified, Function.identity(), (persona, replacement) -> persona));
        Map<String, SheetData.LegajoKeyFacultadData> legajos = gateway.findLegajosFacultadByKeys(facultadId, unifieds).stream().collect(Collectors.toMap(SheetData.LegajoKeyFacultadData::getLegajoKey, Function.identity(), (legajo, replacemente) -> legajo));
        Map<Integer, SheetData.GeograficaData> geograficas = gateway.findAllGeograficas().stream().collect(Collectors.toMap(SheetData.GeograficaData::getGeograficaId, geografica -> geografica));
        Map<String, SheetData.PlanData> planes = gateway.findPlanesByFacultad(facultadId).stream().collect(Collectors.toMap(SheetData.PlanData::getPlanKey, plan -> plan));
        Map<String, SheetData.CarreraData> carreras = gateway.findCarrerasByFacultad(facultadId).stream().collect(Collectors.toMap(SheetData.CarreraData::getCarreraKey, carrera -> carrera));
        Map<String, SheetData.ChequeraSerieData> chequeras = gateway.findChequeraSeriesByLectivoFacultad(lectivoId, facultadId).stream().collect(Collectors.toMap(SheetData.ChequeraSerieData::getFacultadKey, Function.identity(), (chequera, replacement) -> chequera));
        Map<Integer, SheetData.TipoChequeraData> tipos = gateway.findAllTiposChequera().stream().collect(Collectors.toMap(SheetData.TipoChequeraData::getTipoChequeraId, tipo -> tipo));
        Map<Integer, SheetData.ArancelTipoData> aranceles = gateway.findAllAranceles().stream().collect(Collectors.toMap(SheetData.ArancelTipoData::getArancelTipoId, arancelTipo -> arancelTipo));
        for (SheetData.InscripcionFacultadData inscripcion : inscriptos) {
            row = sheet.createRow(++fila);
            this.setCellString(row, 0, inscripcion.getPersonaKey(), styleNormal);
            if (personas.containsKey(inscripcion.getPersonaKey())) {
                this.setCellString(row, 1, personas.get(inscripcion.getPersonaKey()).apellidonombre(), styleNormal);
            }
            if (geograficas.containsKey(inscripcion.getGeograficaId())) {
                this.setCellString(row, 2, geograficas.get(inscripcion.getGeograficaId()).getNombre(), styleNormal);
            }
            if (carreras.containsKey(inscripcion.getCarreraKey())) {
                this.setCellString(row, 3, planes.get(inscripcion.getPlanKey()).getNombre() + " / " + carreras.get(inscripcion.getCarreraKey()).getNombre(), styleNormal);
            }
            this.setCellOffsetDateTime(row, 4, Objects.requireNonNull(inscripcion.getFecha()), styleDate);

            if (legajos.containsKey(inscripcion.getLegajoKey())) {
                this.setCellString(row, 5, legajos.get(inscripcion.getLegajoKey()).getIntercambio() == 0 ? "No" : "Si", styleNormal);
            }
            this.setCellInteger(row, 6, inscripcion.getCurso(), styleNormal);

            String facultadKey = facultadId + "." + lectivoId + "." + inscripcion.getGeograficaId() + "." + inscripcion.getPersonaKey();
            if (chequeras.containsKey(facultadKey)) {
                SheetData.ChequeraSerieData chequera = chequeras.get(facultadKey);
                this.setCellString(row, 7, tipos.get(chequera.getTipoChequeraId()).getNombre(), styleNormal);
                this.setCellString(row, 8, aranceles.get(getArancel(inscripcion.getPersonaId(), chequera.getArancelTipoId())).getDescripcion(), styleNormal);
                this.setCellLong(row, 9, chequera.getChequeraSerieId(), styleNormal);
                this.setCellInteger(row, 10, chequera.getCursoId(), styleNormal);
            }
        }

        for (int column = 0; column < sheet.getRow(2).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando matriculados");
        }
        return filename;
    }

    public String generateInscriptoCurso(Integer lectivoId) {
        String path = environment.getProperty("path.files");

        String filename = path + "inscriptos." + lectivoId + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("Inscriptos");
        Row row;
        SheetData.LectivoData lectivo = gateway.findLectivoById(lectivoId)
                .orElse(new SheetData.LectivoData());

        Map<Integer, SheetData.GeograficaData> geograficas = gateway.findAllGeograficas().stream().collect(Collectors.toMap(SheetData.GeograficaData::getGeograficaId, geografica -> geografica));

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, lectivo.getNombre(), styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Facultad", styleBold);
        this.setCellString(row, 1, "Sede", styleBold);
        this.setCellString(row, 2, "Carrera", styleBold);
        this.setCellString(row, 3, "Curso", styleBold);
        this.setCellString(row, 4, "Provisoria", styleBold);
        this.setCellString(row, 5, "Cantidad", styleBold);
        this.setCellString(row, 6, "Bajas", styleBold);
        this.setCellString(row, 7, "Egresos", styleBold);

        for (SheetData.FacultadData facultad : gateway.findFacultadesForReport()) {
            Map<String, SheetData.PlanData> planes = gateway.findPlanesByFacultad(facultad.getFacultadId()).stream().collect(Collectors.toMap(SheetData.PlanData::getPlanKey, plan -> plan));
            Map<String, SheetData.CarreraData> carreras = gateway.findCarrerasByFacultad(facultad.getFacultadId()).stream().collect(Collectors.toMap(SheetData.CarreraData::getCarreraKey, carrera -> carrera));
            for (SheetData.InscriptoCursoData curso : gateway.findInscriptosCursoByLectivo(facultad.getFacultadId(), lectivo.getLectivoId())) {
                row = sheet.createRow(++fila);
                this.setCellString(row, 0, facultad.getNombre(), styleNormal);
                if (geograficas.containsKey(curso.getGeograficaId())) {
                    this.setCellString(row, 1, geograficas.get(curso.getGeograficaId()).getNombre(), styleNormal);
                }
                if (carreras.containsKey(curso.getCarreraKey())) {
                    this.setCellString(row, 2, planes.get(curso.getPlanKey()).getNombre() + " / " + carreras.get(curso.getCarreraKey()).getNombre(), styleNormal);
                }

                this.setCellInteger(row, 3, curso.getCurso(), styleNormal);
                this.setCellString(row, 4, curso.getProvisoria() == 1 ? "Sí" : "", styleNormal);
                this.setCellInteger(row, 5, curso.getCantidad(), styleNormal);
                this.setCellInteger(row, 6, curso.getBajas(), styleNormal);
                this.setCellInteger(row, 7, curso.getEgresos(), styleNormal);
            }
        }

        for (int column = 0; column < sheet.getRow(1).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando Inscripto Curso");
        }
        return filename;
    }

    public String generateEjercicioIngreso(Integer ejercicioId) {
        String path = environment.getProperty("path.files");

        String filename = path + "ingresos." + (ejercicioId + 2011) + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle style_normal_red = book.createCellStyle();
        style_normal_red.setFillBackgroundColor(IndexedColors.RED.getIndex());
        style_normal_red.setFillPattern(FillPatternType.LESS_DOTS);
        Font font_normal_red = book.createFont();
        font_normal_red.setBold(false);
        style_normal_red.setFont(font_normal_red);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("Ingresos");
        Row row = null;

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Fecha", styleBold);
        this.setCellString(row, 1, "Pago", styleBold);
        this.setCellString(row, 2, "Asiento", styleBold);
        this.setCellString(row, 3, "Debe", styleBold);
        this.setCellString(row, 4, "Haber", styleBold);

        Map<Integer, SheetData.TipoPagoData> tipos = gateway.findAllTiposPago().stream().collect(Collectors.toMap(SheetData.TipoPagoData::getTipoPagoId, tipo -> tipo));

        SheetData.EjercicioData ejercicio = gateway.findEjercicioById(ejercicioId).orElseThrow(() -> new IllegalStateException("Cannot find Ejercicio " + ejercicioId));
        OffsetDateTime desde = Objects.requireNonNull(ejercicio.getFechaInicio()).atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime hasta = Objects.requireNonNull(ejercicio.getFechaFinal()).atStartOfDay().atOffset(ZoneOffset.UTC);
        for (OffsetDateTime fecha = desde; !fecha.isAfter(hasta); fecha = fecha.plusDays(1)) {
            for (SheetData.TipoPagoAcreditacionData pago : gateway.findTipoPagoAcreditacionesByFecha(fecha)) {
                row = sheet.createRow(++fila);
                // Sumo 1 día para mostrar bien la fecha
                this.setCellOffsetDateTime(row, 0, fecha.plusDays(1), styleDate);
                this.setCellString(row, 1, tipos.get(pago.getTipoPagoId()).getNombre(), styleNormal);
                try {
                    SheetData.IngresoAsientoData asiento = gateway.findIngresoAsientoByUnique(fecha, pago.getTipoPagoId()).orElseThrow(() -> new IllegalStateException("Cannot find IngresoAsiento"));
                    this.setCellInteger(row, 2, asiento.getOrdenContable(), styleNormal);
                    BigDecimal debe = BigDecimal.ZERO;
                    BigDecimal haber = BigDecimal.ZERO;
                    for (SheetData.CuentaMovimientoData movimiento : gateway.findCuentaMovimientosByAsiento(asiento.getFechaContable(), asiento.getOrdenContable(), 0, 2)) {
                        if (movimiento.getComprobanteId() == null || movimiento.getComprobanteId() != 3) {
                            continue;
                        }
                        if (movimiento.getDebita() == 1) {
                            debe = debe.add(movimiento.getImporte()).setScale(2, RoundingMode.HALF_UP);
                        } else {
                            haber = haber.add(movimiento.getImporte()).setScale(2, RoundingMode.HALF_UP);
                        }
                    }
                    this.setCellBigDecimal(row, 3, debe, styleNormal);
                    this.setCellBigDecimal(row, 4, haber, styleNormal);
                    if (debe.compareTo(haber) != 0) {
                        this.setCellBigDecimal(row, 4, haber, style_normal_red);
                    }
                } catch (Exception e) {
                    log.debug("Error cargando asiento ingreso");
                }
            }
        }

        for (int column = 0; column < sheet.getRow(0).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando Ejercicio Ingreso");
        }
        return filename;
    }

    @Transactional
    public String generateSuspendido(Integer facultadId, Integer geograficaId) {
        String path = environment.getProperty("path.files");

        String filename = path + "suspendidos." + facultadId + "." + geograficaId + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle style_normal_red = book.createCellStyle();
        style_normal_red.setFillBackgroundColor(IndexedColors.RED.getIndex());
        style_normal_red.setFillPattern(FillPatternType.LESS_DOTS);
        Font font_normal_red = book.createFont();
        font_normal_red.setBold(false);
        style_normal_red.setFont(font_normal_red);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("Suspendidos");
        Row row = null;

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Documento", styleBold);
        this.setCellString(row, 1, "Apellido, Nombre", styleBold);
        this.setCellString(row, 2, "Correo Personal", styleBold);
        this.setCellString(row, 3, "Correo Institucional", styleBold);
        this.setCellString(row, 4, "Telefono", styleBold);
        this.setCellString(row, 5, "Móvil", styleBold);

        List<SheetData.PersonaSuspendidoData> suspendidos = gateway.findPersonasSuspendidasBySede(facultadId, geograficaId);
        List<String> keys = suspendidos.stream().map(SheetData.PersonaSuspendidoData::personaKey).collect(Collectors.toList());
        Map<String, SheetData.PersonaKeyData> personas = gateway.findPersonasByUnifieds(keys, null).stream().collect(Collectors.toMap(SheetData.PersonaKeyData::getUnified, Function.identity(), (persona, replacement) -> persona));
        Map<String, SheetData.DomicilioKeyData> domicilios = gateway.findDomiciliosByUnifieds(keys).stream().collect(Collectors.toMap(SheetData.DomicilioKeyData::getUnified, Function.identity(), (domicilio, replacemente) -> domicilio));
        Map<Integer, SheetData.LectivoData> lectivos = gateway.findAllLectivos().stream().collect(Collectors.toMap(SheetData.LectivoData::getLectivoId, lectivo -> lectivo));
        Map<Integer, SheetData.FacultadData> facultades = gateway.findAllFacultades().stream().collect(Collectors.toMap(SheetData.FacultadData::getFacultadId, facultad -> facultad));
        Map<Integer, SheetData.TipoChequeraData> tipos = gateway.findAllTiposChequera().stream().collect(Collectors.toMap(SheetData.TipoChequeraData::getTipoChequeraId, tipo -> tipo));

        for (SheetData.PersonaSuspendidoData suspendido : suspendidos) {
            row = sheet.createRow(++fila);
            this.setCellBigDecimal(row, 0, suspendido.getPersonaId(), styleNormal);
            if (personas.containsKey(suspendido.personaKey())) {
                this.setCellString(row, 1, personas.get(suspendido.personaKey()).getApellidoNombre(), styleBold);
            }
            if (domicilios.containsKey(suspendido.personaKey())) {
                SheetData.DomicilioKeyData domicilio = domicilios.get(suspendido.personaKey());
                this.setCellString(row, 2, domicilio.getEmailPersonal(), styleNormal);
                this.setCellString(row, 3, domicilio.getEmailInstitucional(), styleNormal);
                this.setCellString(row, 4, domicilio.getTelefono(), styleNormal);
                this.setCellString(row, 5, domicilio.getMovil(), styleNormal);
            }
            // Lista la deuda
            boolean deudor = false;
            for (SheetData.ChequeraSerieData serie : gateway.findChequeraSeriesByPersona(suspendido.getPersonaId(), suspendido.getDocumentoId())) {
                SheetData.DeudaChequeraData deuda = gateway.calculateDeuda(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId());
                if (deuda.getCuotas() > 0) {
                    deudor = true;
                    row = sheet.createRow(++fila);
                    this.setCellString(row, 1, lectivos.get(serie.getLectivoId()).getNombre(), styleNormal);
                    this.setCellString(row, 2, facultades.get(serie.getFacultadId()).getNombre(), styleNormal);
                    this.setCellString(row, 3, tipos.get(serie.getTipoChequeraId()).getNombre(), styleNormal);
                    this.setCellString(row, 4, MessageFormat.format("Chequera: {0}/{1}/{2}", serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId()), styleNormal);
                    this.setCellString(row, 5, MessageFormat.format("Deuda: {0}/{1}", deuda.getCuotas(), deuda.getDeuda()), styleNormal);
                }
            }
            if (!deudor) {
                gateway.deletePersonaSuspendido(suspendido.getPersonaSuspendidoId());
                fila -= 2;
            }
            ++fila;
        }

        for (int column = 0; column < sheet.getRow(0).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando Suspendidos");
        }
        return filename;
    }

    public String generateContratados(Integer anho, Integer mes) {
        String path = environment.getProperty("path.files");

        String filename = path + "contratados." + anho + "." + mes + ".xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("Contratados");
        Row row = null;

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Documento", styleBold);
        this.setCellString(row, 1, "Apellido, Nombre", styleBold);
        this.setCellString(row, 2, "CUIL", styleBold);
        this.setCellString(row, 3, "Facultad", styleBold);
        this.setCellString(row, 4, "Sede", styleBold);
        this.setCellString(row, 5, "Desde", styleBold);
        this.setCellString(row, 6, "Hasta", styleBold);

        for (SheetData.ContratoPeriodoData contratoPeriodo : gateway.findContratosPeriodoByPeriodo(anho, mes)) {
            row = sheet.createRow(++fila);
            this.setCellBigDecimal(row, 0, contratoPeriodo.getPersonaId(), styleNormal);
            this.setCellString(row, 1, contratoPeriodo.getApellidoNombre(), styleNormal);
            this.setCellString(row, 2, contratoPeriodo.getCuit(), styleNormal);
            this.setCellString(row, 3, contratoPeriodo.getFacultadNombre(), styleNormal);
            this.setCellString(row, 4, contratoPeriodo.getGeograficaNombre(), styleNormal);
            this.setCellOffsetDateTime(row, 5, contratoPeriodo.getDesde(), styleDate);
            this.setCellOffsetDateTime(row, 6, contratoPeriodo.getHasta(), styleDate);
        }

        for (int column = 0; column < sheet.getRow(0).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando Contratados");
        }
        return filename;
    }

    public String generateLibroIva(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        String path = environment.getProperty("path.files");

        String filename = path + "libro." + fechaDesde + "." + fechaHasta + ".xlsx";

        try (Workbook book = generarLibroIvaWorkbook(fechaDesde, fechaHasta)) {
            try (FileOutputStream output = new FileOutputStream(new File(filename))) {
                book.write(output);
                output.flush();
            }
        } catch (Exception e) {
            log.debug("Error generando Libro Iva");
        }
        return filename;
    }

    public byte[] generarLibroIvaXlsx(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        try (Workbook book = generarLibroIvaWorkbook(fechaDesde, fechaHasta);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            book.write(output);
            return output.toByteArray();
        } catch (Exception e) {
            log.error("Error generando Libro Iva", e);
            throw new IllegalStateException("No se pudo generar la planilla de recibos emitidos", e);
        }
    }

    public Workbook generarLibroIvaWorkbook(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("Facturados");
        Row row = null;

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Fecha Recibo", styleBold);
        this.setCellString(row, 1, "Comprobante", styleBold);
        this.setCellString(row, 2, "Punto", styleBold);
        this.setCellString(row, 3, "Número", styleBold);
        this.setCellString(row, 4, "CUIT/DU", styleBold);
        this.setCellString(row, 5, "Apellido Nombre/Razón Social", styleBold);
        this.setCellString(row, 6, "Condición IVA", styleBold);
        this.setCellString(row, 7, "Fecha Pago", styleBold);
        this.setCellString(row, 8, "Importe", styleBold);
        this.setCellString(row, 9, "CAE", styleBold);
        this.setCellString(row, 10, "Vencimiento CAE", styleBold);
        this.setCellString(row, 11, "Estado Envío", styleBold);
        this.setCellString(row, 12, "Facultad", styleBold);
        this.setCellString(row, 13, "Sede", styleBold);
        this.setCellString(row, 14, "Tipo Chequera", styleBold);
        this.setCellString(row, 15, "Periodo", styleBold);

        List<SheetData.FacturacionElectronicaData> facturaciones = gateway.findFacturacionesByPeriodo(fechaDesde, fechaHasta);
        Map<Long, SheetData.EnvioFacturacionData> envios = facturaciones == null || facturaciones.isEmpty()
                ? Map.of()
                : gateway.findEnviosByFacturacionIds(facturaciones.stream()
                        .map(SheetData.FacturacionElectronicaData::getFacturacionElectronicaId)
                        .filter(java.util.Objects::nonNull)
                        .toList()).stream()
                        .collect(Collectors.toMap(SheetData.EnvioFacturacionData::getFacturacionElectronicaId,
                                Function.identity(), (a, b) -> a));
        if (facturaciones != null) {
            for (SheetData.FacturacionElectronicaData facturacionElectronica : facturaciones) {
                var pago = facturacionElectronica.getChequeraPagoId() == null ? null
                        : gateway.findChequeraPagoById(facturacionElectronica.getChequeraPagoId()).orElse(null);
                SheetData.ChequeraSerieData chequeraSerie = null;
                if (pago != null) {
                    try {
                        chequeraSerie = gateway.findChequeraSerieByUnique(pago.getFacultadId(),
                                pago.getTipoChequeraId(), pago.getChequeraSerieId())
                                .orElseThrow(() -> new IllegalStateException("Cannot find ChequeraSerie"));
                    } catch (RuntimeException e) {
                        log.debug("No se encontró chequera para facturación {}: {}",
                                facturacionElectronica.getFacturacionElectronicaId(), e.getMessage());
                    }
                }
                var comprobante = facturacionElectronica.getComprobanteId() == null ? null
                        : gateway.findComprobanteById(
                                facturacionElectronica.getComprobanteId()).orElse(null);
                var cuota = pago;
                row = sheet.createRow(++fila);
                this.setCellOffsetDateTime(row, 0, facturacionElectronica.getFechaRecibo(), styleDate);
                this.setCellString(row, 1, comprobante == null ? "" : comprobante.getDescripcion(), styleNormal);
                if (comprobante != null && comprobante.getPuntoVenta() != null) {
                    this.setCellInteger(row, 2, comprobante.getPuntoVenta(), styleNormal);
                } else {
                    this.setCellString(row, 2, "", styleNormal);
                }
                this.setCellLong(row, 3, facturacionElectronica.getNumeroComprobante(), styleNormal);
                this.setCellString(row, 4, facturacionElectronica.getCuit(), styleNormal);
                this.setCellString(row, 5, valor(facturacionElectronica.getApellido()) + " "
                        + valor(facturacionElectronica.getNombre()), styleNormal);
                this.setCellString(row, 6, facturacionElectronica.getCondicionIva(), styleNormal);
                this.setCellOffsetDateTime(row, 7, pago == null ? null : pago.getFecha(), styleDate);
                this.setCellBigDecimal(row, 8, facturacionElectronica.getImporte(), styleNormal);
                this.setCellString(row, 9, facturacionElectronica.getCae(), styleNormal);
                this.setCellOffsetDateTime(row, 10, facturacionElectronica.getFechaVencimientoCae(), styleDate);
                SheetData.EnvioFacturacionData envio = envios.get(facturacionElectronica.getFacturacionElectronicaId());
                this.setCellString(row, 11, envio == null || envio.getEstado() == null
                        ? ""
                        : envio.getEstado(), styleNormal);
                this.setCellString(row, 12, chequeraSerie == null || chequeraSerie.getFacultadNombre() == null
                        ? ""
                        : valor(chequeraSerie.getFacultadNombre()), styleNormal);
                this.setCellString(row, 13, chequeraSerie == null || chequeraSerie.getGeograficaNombre() == null
                        ? ""
                        : valor(chequeraSerie.getGeograficaNombre()), styleNormal);
                this.setCellString(row, 14, chequeraSerie == null || chequeraSerie.getTipoChequeraNombre() == null
                        ? ""
                        : valor(chequeraSerie.getTipoChequeraNombre()), styleNormal);
                this.setCellString(row, 15, cuota == null
                        ? ""
                        : cuota.getMes() + "/" + cuota.getAnho(), styleNormal);
            }
        }

        for (int column = 0; column < sheet.getRow(0).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        return book;
    }

    private String valor(String value) {
        return value == null ? "" : value;
    }

    public String generateProveedores() {
        String path = environment.getProperty("path.files");

        String filename = path + "proveedores.xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        CellStyle styleDate = book.createCellStyle();
        styleDate.setDataFormat(book.getCreationHelper().createDataFormat().getFormat("dd-MM-yyyy"));

        Sheet sheet = book.createSheet("Proveedores");
        Row row = null;

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "#", styleBold);
        this.setCellString(row, 1, "CUIT", styleBold);
        this.setCellString(row, 2, "Nombre Fantasía", styleBold);
        this.setCellString(row, 3, "Razón Social", styleBold);
        this.setCellString(row, 4, "Orden Cheque", styleBold);
        this.setCellString(row, 5, "Domicilio", styleBold);
        this.setCellString(row, 6, "Teléfono", styleBold);
        this.setCellString(row, 7, "Fax", styleBold);
        this.setCellString(row, 8, "Celular", styleBold);
        this.setCellString(row, 9, "e-mail", styleBold);
        this.setCellString(row, 10, "e-mail interno", styleBold);
        this.setCellString(row, 11, "Cuenta Contable", styleBold);
        this.setCellString(row, 12, "Cuenta Contable", styleBold);
        this.setCellString(row, 13, "Habilitado", styleBold);
        this.setCellString(row, 14, "CBU", styleBold);

        for (SheetData.ProveedorData proveedor : gateway.findAllProveedores()) {
            row = sheet.createRow(++fila);
            this.setCellInteger(row, 0, proveedor.getProveedorId(), styleNormal);
            this.setCellString(row, 1, proveedor.getCuit(), styleNormal);
            this.setCellString(row, 2, proveedor.getNombreFantasia(), styleNormal);
            this.setCellString(row, 3, proveedor.getRazonSocial(), styleNormal);
            this.setCellString(row, 4, proveedor.getOrdenCheque(), styleNormal);
            this.setCellString(row, 5, proveedor.getDomicilio(), styleNormal);
            this.setCellString(row, 6, proveedor.getTelefono(), styleNormal);
            this.setCellString(row, 7, proveedor.getFax(), styleNormal);
            this.setCellString(row, 8, proveedor.getCelular(), styleNormal);
            this.setCellString(row, 9, proveedor.getEmail(), styleNormal);
            this.setCellString(row, 10, proveedor.getEmailInterno(), styleNormal);
            this.setCellBigDecimal(row, 11, proveedor.getNumeroCuenta(), styleNormal);
            this.setCellString(row, 12, proveedor.getCuentaNombre(), styleNormal);
            this.setCellString(row, 13, proveedor.getHabilitado() == 1 ? "Si" : "No", styleNormal);
            this.setCellString(row, 14, proveedor.getCbu(), styleNormal);
        }

        for (int column = 0; column < sheet.getRow(0).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando proveedores");
        }
        return filename;
    }

    public String generateFacturasPendientes(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        // Normaliza fecha_pago antes de leer: el cambio pasó de un UPDATE nativo a JPA para
        // que quede auditado (ver ProveedorPagoSincronizacionService).
        gateway.sincronizarFechaPagoProveedores();

        String path = environment.getProperty("path.files");

        String filename = path + "pendientes.xlsx";

        Workbook book = new XSSFWorkbook();
        CellStyle styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        CellStyle styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        Sheet sheet = book.createSheet("Pendientes");
        Row row = null;

        int fila = -1;
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Facturas Pendientes", styleBold);
        row = sheet.createRow(++fila);
        this.setCellString(row, 0, "Periodo", styleBold);
        this.setCellString(row, 1, format.format(fechaDesde.withOffsetSameInstant(ZoneOffset.UTC)), styleNormal);
        this.setCellString(row, 2, format.format(fechaHasta.withOffsetSameInstant(ZoneOffset.UTC)), styleNormal);

        int columnaRazonSocial = 0;
        int columnaCUIT = 1;
        int columnaCBU = 2;
        int columnaFechaComprobante = 3;
        int columnaTipoComprobante = 4;
        int columnaComprobantePrefijo = 5;
        int columnaComprobanteNumero = 6;
        int columnaImporteFactura = 7;
        int columnaSaldo = 8;
        int columnaFechaVencimiento = 9;
        int columnaObservaciones = 10;
        row = sheet.createRow(++fila);
        this.setCellString(row, columnaRazonSocial, "Razón Social", styleBold);
        this.setCellString(row, columnaCUIT, "CUIT", styleBold);
        this.setCellString(row, columnaCBU, "CBU", styleBold);
        this.setCellString(row, columnaFechaComprobante, "Fecha Comprobante", styleBold);
        this.setCellString(row, columnaTipoComprobante, "Tipo Comprobante", styleBold);
        this.setCellString(row, columnaComprobantePrefijo, "Prefijo", styleBold);
        this.setCellString(row, columnaComprobanteNumero, "Numero", styleBold);
        this.setCellString(row, columnaImporteFactura, "Importe Factura", styleBold);
        this.setCellString(row, columnaSaldo, "Saldo al " + format.format(fechaHasta.withOffsetSameInstant(ZoneOffset.UTC)), styleBold);
        this.setCellString(row, columnaFechaVencimiento, "Fecha Vencimiento", styleBold);
        this.setCellString(row, columnaObservaciones, "Observaciones", styleBold);

        for (SheetData.FacturaPendienteData facturaPendiente : gateway.findFacturasPendientes(fechaDesde, fechaHasta)) {
            BigDecimal importeFactura = facturaPendiente.getImporteFactura();
            BigDecimal importePagado = BigDecimal.ZERO;
            if (facturaPendiente.getImportePagado() != null) {
                importePagado = facturaPendiente.getImportePagado();
            }
            BigDecimal saldo = importeFactura.subtract(importePagado).setScale(2, RoundingMode.HALF_UP);
            log.debug("factura {} - pagado {} - saldo {}", importeFactura, importePagado, saldo);
            if (saldo.compareTo(BigDecimal.ZERO) != 0) {
                row = sheet.createRow(++fila);
                this.setCellString(row, columnaRazonSocial, facturaPendiente.getRazonSocial(), styleNormal);
                this.setCellString(row, columnaCUIT, facturaPendiente.getCuit(), styleNormal);
                this.setCellString(row, columnaCBU, facturaPendiente.getCbu(), styleNormal);
                this.setCellString(row, columnaFechaComprobante, format.format(Objects.requireNonNull(facturaPendiente.getFechaComprobante()).withOffsetSameInstant(ZoneOffset.UTC)), styleNormal);
                this.setCellString(row, columnaTipoComprobante, facturaPendiente.getComprobante(), styleNormal);
                this.setCellInteger(row, columnaComprobantePrefijo, facturaPendiente.getPrefijo(), styleNormal);
                this.setCellLong(row, columnaComprobanteNumero, facturaPendiente.getNumeroComprobante(), styleNormal);
                this.setCellBigDecimal(row, columnaImporteFactura, facturaPendiente.getImporteFactura(), styleNormal);
                this.setCellBigDecimal(row, columnaSaldo, saldo, styleNormal);
                this.setCellString(row, columnaFechaVencimiento, format.format(Objects.requireNonNull(facturaPendiente.getFechaVencimiento()).withOffsetSameInstant(ZoneOffset.UTC)), styleNormal);
                this.setCellString(row, columnaObservaciones, facturaPendiente.getObservaciones(), styleNormal);
            }
        }

        for (int column = 0; column < sheet.getRow(2).getPhysicalNumberOfCells(); column++)
            sheet.autoSizeColumn(column);

        try {
            File file = new File(filename);
            FileOutputStream output = new FileOutputStream(file);
            book.write(output);
            output.flush();
            output.close();
            book.close();
        } catch (Exception e) {
            log.debug("Error generando pendientes");
        }
        return filename;
    }

    private Integer getArancel(BigDecimal personaId, Integer arancelTipoId) {
        BigDecimal[] test = new BigDecimal[]{new BigDecimal(23693840), new BigDecimal(40596925), new BigDecimal(41699055), new BigDecimal(41868947)};
        for (BigDecimal value : test) {
            if (value.compareTo(personaId) == 0) return 1;
        }
        return arancelTipoId;
    }

    private void setCellOffsetDateTime(Row row, int column, OffsetDateTime value, CellStyle style) {
        Cell cell = row.createCell(column);
        if (value != null) {
            cell.setCellValue(new Date(value.toInstant().toEpochMilli()));
        }
        cell.setCellStyle(style);
    }

    private void setCellLong(Row row, int column, Long value, CellStyle style) {
        Cell cell = row.createCell(column);
        if (value != null) {
            cell.setCellValue(value);
        }
        cell.setCellStyle(style);
    }

    private void setCellBigDecimal(Row row, int column, BigDecimal value, CellStyle style) {
        Cell cell = row.createCell(column);
        if (value != null) {
            cell.setCellValue(value.doubleValue());
        }
        cell.setCellStyle(style);
    }

    private void setCellString(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

    private void setCellInteger(Row row, int column, Integer value, CellStyle style) {
        Cell cell = row.createCell(column);
        if (value != null) {
            cell.setCellValue(value);
        }
        cell.setCellStyle(style);
    }

    private Sheet makeWorkbook(Workbook book, CellStyle styleNormal, CellStyle styleBold, String sheetName) {
        book = new XSSFWorkbook();
        styleNormal = book.createCellStyle();
        Font fontNormal = book.createFont();
        fontNormal.setBold(false);
        styleNormal.setFont(fontNormal);

        styleBold = book.createCellStyle();
        Font fontBold = book.createFont();
        fontBold.setBold(true);
        styleBold.setFont(fontBold);

        return book.createSheet(sheetName);
    }

}
