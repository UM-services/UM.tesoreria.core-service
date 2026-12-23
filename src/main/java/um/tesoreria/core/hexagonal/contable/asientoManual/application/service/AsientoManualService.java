package um.tesoreria.core.hexagonal.contable.asientoManual.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.contable.asientoManual.application.exception.AsientoManualConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoManual.application.exception.AsientoManualException;
import um.tesoreria.core.hexagonal.contable.asientoManual.application.exception.AsientoManualException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualLinea;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualResultado;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.CabeceraManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.CuentaManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.EjercicioManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.MovimientoManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.ports.in.AsientoManualUseCase;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.ports.out.AsientoManualGateway;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Asiento Contable manual (legacy {@code frmAsiento} / {@code clsCtlContable.saveAsiento}).
 *
 * <p>Paridad: vínculo "Registro de Asiento", líneas con {@code comprobanteId = 1}, concepto y
 * número manual opcional. Diferencias deliberadas: el número se reserva con el asignador y no se
 * permite pisar un asiento existente (el legacy hacía upsert).</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AsientoManualService implements AsientoManualUseCase {

    private static final int COMPROBANTE_ASIENTO = 1;
    private static final String VINCULO = "Registro de Asiento";

    private final AsientoManualGateway gateway;

    @Override
    @Transactional
    public AsientoManualResultado registrar(OffsetDateTime fecha, Integer numero, String concepto,
                                            List<AsientoManualLinea> lineas) {
        OffsetDateTime f = normalizar(fecha);
        validarEjercicio(f);
        List<AsientoManualLinea> validas = validarLineas(lineas);

        Integer orden;
        if (numero != null) {
            if (!ordenLibre(f, numero)) {
                throw new AsientoManualException(Codigo.ORDEN_OCUPADO,
                        "El asiento " + numero + " de " + f.toLocalDate() + " ya existe");
            }
            orden = numero;
        } else {
            orden = gateway.reservarOrden(f);
        }

        gateway.crearCabecera(f, orden, VINCULO);
        List<MovimientoManual> movimientos = crearLineas(f, orden, concepto, validas);
        if (numero != null) {
            gateway.registrarUso(f, numero);
        }
        return resultado(f, orden, VINCULO, movimientos);
    }

    @Override
    public AsientoManualResultado consultar(OffsetDateTime fecha, Integer orden) {
        OffsetDateTime f = normalizar(fecha);
        String vinculo = vinculo(f, orden);
        if (vinculo != null && !VINCULO.equals(vinculo)) {
            throw new AsientoManualException(Codigo.ASIENTO_INEXISTENTE,
                    "El asiento " + orden + " de " + f.toLocalDate() + " no es un asiento manual");
        }
        List<MovimientoManual> movimientos = lineasManuales(f, orden);
        if (movimientos.isEmpty()) {
            throw new AsientoManualException(Codigo.ASIENTO_INEXISTENTE,
                    "No existe el asiento manual " + orden + " de " + f.toLocalDate());
        }
        return resultado(f, orden, vinculo, movimientos);
    }

    @Override
    @Transactional
    public void eliminar(OffsetDateTime fecha, Integer orden) {
        OffsetDateTime f = normalizar(fecha);
        validarEjercicio(f);
        String vinculo = vinculo(f, orden);
        if (vinculo != null && !VINCULO.equals(vinculo)) {
            throw new AsientoManualException(Codigo.ASIENTO_INEXISTENTE,
                    "El asiento " + orden + " de " + f.toLocalDate() + " no es un asiento manual");
        }
        if (vinculo == null && lineasManuales(f, orden).isEmpty()) {
            throw new AsientoManualException(Codigo.ASIENTO_INEXISTENTE,
                    "No existe el asiento manual " + orden + " de " + f.toLocalDate());
        }

        Optional<String> conflicto = gateway.eliminarLineas(f, orden, COMPROBANTE_ASIENTO);
        if (conflicto.isPresent()) {
            throw new AsientoManualConflictoException(conflicto.get());
        }
        gateway.findCabecera(f, orden)
                .map(CabeceraManual::asientoId)
                .ifPresent(gateway::eliminarCabecera);
    }

    @Override
    public List<AsientoManualLinea> importar(InputStream archivo) {
        List<AsientoManualLinea> lineas = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(archivo)) {
            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                Row header = sheet.getRow(0);
                if (header == null) {
                    continue;
                }
                int colCuenta = -1;
                int colDebe = -1;
                int colHaber = -1;
                for (int c = 0; c < header.getLastCellNum(); c++) {
                    String nombre = texto(header.getCell(c));
                    if (nombre == null) {
                        continue;
                    }
                    switch (nombre.toLowerCase(Locale.ROOT).trim()) {
                        case "cuenta" -> colCuenta = c;
                        case "debe" -> colDebe = c;
                        case "haber" -> colHaber = c;
                        default -> {
                        }
                    }
                }
                if (colCuenta < 0) {
                    continue;
                }
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) {
                        continue;
                    }
                    BigDecimal cuenta = numero(row.getCell(colCuenta));
                    if (cuenta == null || cuenta.signum() <= 0) {
                        continue;
                    }
                    BigDecimal debe = colDebe >= 0 ? numero(row.getCell(colDebe)) : null;
                    BigDecimal haber = colHaber >= 0 ? numero(row.getCell(colHaber)) : null;
                    if (debe != null && debe.signum() > 0) {
                        lineas.add(new AsientoManualLinea(cuenta, null, (byte) 1, debe));
                    } else if (haber != null && haber.signum() > 0) {
                        lineas.add(new AsientoManualLinea(cuenta, null, (byte) 0, haber));
                    }
                }
            }
            return lineas;
        } catch (IOException | RuntimeException e) {
            throw new AsientoManualException(Codigo.IMPORTACION_INVALIDA,
                    "No se pudo leer la planilla de asientos", e);
        }
    }

    private List<MovimientoManual> crearLineas(OffsetDateTime fecha, Integer orden, String concepto,
                                               List<AsientoManualLinea> lineas) {
        List<MovimientoManual> movimientos = new ArrayList<>();
        int item = 0;
        for (AsientoManualLinea linea : lineas) {
            movimientos.add(gateway.crearLinea(fecha, orden, ++item, linea.numeroCuenta(), linea.debita(),
                    concepto == null ? "" : concepto, linea.importe()));
        }
        return movimientos;
    }

    private List<MovimientoManual> lineasManuales(OffsetDateTime fecha, Integer orden) {
        return gateway.findMovimientos(fecha, orden, 0, 2).stream()
                .filter(movimiento -> Objects.equals(movimiento.getComprobanteId(), COMPROBANTE_ASIENTO))
                .toList();
    }

    private void validarEjercicio(OffsetDateTime fecha) {
        EjercicioManual ejercicio = gateway.findEjercicioByFecha(fecha.toLocalDate())
                .orElseThrow(() -> new AsientoManualException(Codigo.EJERCICIO_INEXISTENTE,
                        "No hay ejercicio para la fecha " + fecha.toLocalDate()));
        if (Byte.valueOf((byte) 1).equals(ejercicio.bloqueado())) {
            throw new AsientoManualException(Codigo.EJERCICIO_BLOQUEADO,
                    "El ejercicio de la fecha " + fecha.toLocalDate() + " está bloqueado");
        }
    }

    private List<AsientoManualLinea> validarLineas(List<AsientoManualLinea> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new AsientoManualException(Codigo.SIN_LINEAS, "El asiento no tiene líneas");
        }
        for (AsientoManualLinea linea : lineas) {
            if (linea.numeroCuenta() == null || linea.debita() == null
                    || (linea.debita() != 0 && linea.debita() != 1)
                    || linea.importe() == null || linea.importe().signum() == 0) {
                throw new AsientoManualException(Codigo.LINEA_INVALIDA,
                        "Línea inválida: cuenta, debe/haber e importe son obligatorios (importe distinto de 0)");
            }
        }
        return lineas;
    }

    private boolean ordenLibre(OffsetDateTime fecha, Integer orden) {
        if (vinculo(fecha, orden) != null) {
            return false;
        }
        return gateway.findMovimientos(fecha, orden, 0, 2).isEmpty();
    }

    private String vinculo(OffsetDateTime fecha, Integer orden) {
        return gateway.findCabecera(fecha, orden)
                .map(CabeceraManual::vinculo)
                .orElse(null);
    }

    private AsientoManualResultado resultado(OffsetDateTime fecha, Integer orden, String vinculo,
                                             List<MovimientoManual> movimientos) {
        Map<BigDecimal, String> nombres = nombres(movimientos);
        List<AsientoManualLinea> lineas = movimientos.stream()
                .map(movimiento -> new AsientoManualLinea(
                        movimiento.getNumeroCuenta(),
                        nombre(movimiento, nombres),
                        movimiento.getDebita(),
                        movimiento.getImporte()))
                .toList();
        BigDecimal debe = total(lineas, (byte) 1);
        BigDecimal haber = total(lineas, (byte) 0);
        return new AsientoManualResultado(fecha, orden, vinculo, debe, haber,
                debe.compareTo(haber) == 0, lineas);
    }

    private Map<BigDecimal, String> nombres(List<MovimientoManual> movimientos) {
        List<BigDecimal> cuentas = movimientos.stream()
                .map(MovimientoManual::getNumeroCuenta)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (cuentas.isEmpty()) {
            return Map.of();
        }
        return gateway.findCuentas(cuentas).stream()
                .filter(cuenta -> cuenta.numeroCuenta() != null)
                .collect(Collectors.toMap(CuentaManual::numeroCuenta, CuentaManual::nombre,
                        (primero, segundo) -> primero));
    }

    private static String nombre(MovimientoManual movimiento, Map<BigDecimal, String> nombres) {
        if (movimiento.getCuentaNombre() != null) {
            return movimiento.getCuentaNombre();
        }
        return nombres.get(movimiento.getNumeroCuenta());
    }

    private static BigDecimal total(List<AsientoManualLinea> lineas, byte debita) {
        return lineas.stream()
                .filter(linea -> linea.debita() != null && linea.debita() == debita)
                .map(AsientoManualLinea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static OffsetDateTime normalizar(OffsetDateTime fecha) {
        if (fecha == null) {
            throw new AsientoManualException(Codigo.LINEA_INVALIDA, "La fecha contable es obligatoria");
        }
        return fecha.withOffsetSameInstant(ZoneOffset.UTC)
                .toLocalDate()
                .atStartOfDay()
                .atOffset(ZoneOffset.UTC);
    }

    private static String texto(Cell cell) {
        return cell == null ? null : new DataFormatter().formatCellValue(cell);
    }

    private static BigDecimal numero(Cell cell) {
        if (cell == null) {
            return null;
        }
        CellType tipo = cell.getCellType();
        if (tipo == CellType.FORMULA) {
            tipo = cell.getCachedFormulaResultType();
        }
        if (tipo == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        if (tipo == CellType.STRING) {
            String valor = cell.getStringCellValue().trim();
            if (valor.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(valor.replace(",", "."));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
