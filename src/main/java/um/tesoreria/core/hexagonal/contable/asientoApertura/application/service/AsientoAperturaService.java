package um.tesoreria.core.hexagonal.contable.asientoApertura.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.contable.asientoApertura.application.exception.AsientoAperturaException;
import um.tesoreria.core.hexagonal.contable.asientoApertura.application.exception.AsientoAperturaException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaLinea;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaResultado;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.CuentaApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.EjercicioApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.MovimientoApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.ports.in.AsientoAperturaUseCase;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.ports.out.AsientoAperturaGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Asiento de apertura (legacy {@code frmAsientoApertura}): clona el asiento de cierre del ejercicio
 * anterior, invierte Debe/Haber y lo guarda al inicio del ejercicio actual.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AsientoAperturaService implements AsientoAperturaUseCase {

    private static final String VINCULO = "Asiento Apertura";

    private final AsientoAperturaGateway gateway;

    @Override
    public AsientoAperturaResultado preview(Integer ejercicioId, Integer referencia) {
        EjercicioApertura ejercicio = ejercicio(ejercicioId);
        if (referencia == null) {
            throw new AsientoAperturaException(Codigo.REFERENCIA_INVALIDA,
                    "Falta el asiento de referencia (cierre del ejercicio anterior)");
        }
        EjercicioApertura anterior = gateway.findEjercicio(ejercicioId - 1)
                .orElseThrow(() -> new AsientoAperturaException(Codigo.EJERCICIO_ANTERIOR_INEXISTENTE,
                        "No existe el ejercicio anterior " + (ejercicioId - 1)));

        List<MovimientoApertura> referenciaLineas = gateway.findMovimientos(
                fecha(anterior.getFechaFinal()), referencia, 0, 2);
        if (referenciaLineas.isEmpty()) {
            throw new AsientoAperturaException(Codigo.REFERENCIA_INVALIDA,
                    "El asiento de referencia " + referencia + " de " + anterior.getFechaFinal()
                            + " no existe o no tiene líneas");
        }

        Map<BigDecimal, String> nombres = nombres(referenciaLineas);
        List<AsientoAperturaLinea> lineas = referenciaLineas.stream()
                .map(movimiento -> new AsientoAperturaLinea(
                        movimiento.getNumeroCuenta(),
                        nombre(movimiento, nombres),
                        (byte) (1 - movimiento.getDebita()),
                        movimiento.getImporte()))
                .toList();

        return resultado(fecha(ejercicio.getFechaInicio()), null, lineas);
    }

    @Override
    @Transactional
    public AsientoAperturaResultado registrar(Integer ejercicioId, String concepto,
                                              List<AsientoAperturaLinea> lineas) {
        EjercicioApertura ejercicio = ejercicio(ejercicioId);
        if (Byte.valueOf((byte) 1).equals(ejercicio.getBloqueado())) {
            throw new AsientoAperturaException(Codigo.EJERCICIO_BLOQUEADO,
                    "El ejercicio " + ejercicioId + " está bloqueado");
        }
        List<AsientoAperturaLinea> validas = validarLineas(lineas);
        OffsetDateTime fecha = fecha(ejercicio.getFechaInicio());
        Integer orden = gateway.reservarOrden(fecha);

        gateway.crearCabecera(fecha, orden, VINCULO);
        String conceptoLinea = (concepto == null || concepto.isBlank())
                ? "Asiento Apertura " + ejercicio.getNombre()
                : concepto;
        crearLineas(fecha, orden, conceptoLinea, validas);
        return resultado(fecha, orden, validas);
    }

    private List<MovimientoApertura> crearLineas(OffsetDateTime fecha, Integer orden, String concepto,
                                                 List<AsientoAperturaLinea> lineas) {
        List<MovimientoApertura> movimientos = new ArrayList<>();
        int item = 0;
        for (AsientoAperturaLinea linea : lineas) {
            movimientos.add(gateway.crearLinea(fecha, orden, ++item, linea.numeroCuenta(), linea.debita(),
                    concepto, linea.importe()));
        }
        return movimientos;
    }

    private EjercicioApertura ejercicio(Integer ejercicioId) {
        return gateway.findEjercicio(ejercicioId)
                .orElseThrow(() -> new AsientoAperturaException(Codigo.EJERCICIO_INEXISTENTE,
                        "No existe el ejercicio " + ejercicioId));
    }

    private List<AsientoAperturaLinea> validarLineas(List<AsientoAperturaLinea> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new AsientoAperturaException(Codigo.SIN_LINEAS, "El asiento de apertura no tiene líneas");
        }
        for (AsientoAperturaLinea linea : lineas) {
            if (linea.numeroCuenta() == null || linea.debita() == null
                    || (linea.debita() != 0 && linea.debita() != 1)
                    || linea.importe() == null || linea.importe().signum() == 0) {
                throw new AsientoAperturaException(Codigo.LINEA_INVALIDA, "Línea inválida en el asiento de apertura");
            }
        }
        return lineas;
    }

    private AsientoAperturaResultado resultado(OffsetDateTime fecha, Integer orden,
                                               List<AsientoAperturaLinea> lineas) {
        BigDecimal debe = total(lineas, (byte) 1);
        BigDecimal haber = total(lineas, (byte) 0);
        return new AsientoAperturaResultado(fecha, orden, VINCULO, debe, haber,
                debe.compareTo(haber) == 0, lineas);
    }

    private Map<BigDecimal, String> nombres(List<MovimientoApertura> movimientos) {
        List<BigDecimal> cuentas = movimientos.stream()
                .map(MovimientoApertura::getNumeroCuenta)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (cuentas.isEmpty()) {
            return Map.of();
        }
        return gateway.findCuentas(cuentas).stream()
                .filter(cuenta -> cuenta.numeroCuenta() != null)
                .collect(Collectors.toMap(CuentaApertura::numeroCuenta, CuentaApertura::nombre,
                        (primero, segundo) -> primero));
    }

    private static String nombre(MovimientoApertura movimiento, Map<BigDecimal, String> nombres) {
        if (movimiento.getCuentaNombre() != null) {
            return movimiento.getCuentaNombre();
        }
        return nombres.get(movimiento.getNumeroCuenta());
    }

    private static BigDecimal total(List<AsientoAperturaLinea> lineas, byte debita) {
        return lineas.stream()
                .filter(linea -> linea.debita() != null && linea.debita() == debita)
                .map(AsientoAperturaLinea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static OffsetDateTime fecha(LocalDate fecha) {
        return fecha.atStartOfDay().atOffset(ZoneOffset.UTC);
    }
}
