package um.tesoreria.core.hexagonal.contable.asientoSueldos.application.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosException;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosCabecera;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosMovimiento;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.ConsultarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.EliminarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.RegistrarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.out.AsientoSueldosGateway;

/**
 * Asiento de sueldos generado por haberes (migración de {@code frmAsiento.frm} de bonos.vb6).
 *
 * <p>Escribe {@code movcon} con {@code comprobanteId = 1} y una cabecera {@code asiento} con el
 * vínculo {@code "Asiento de Sueldos MM/AAAA"}. No reutiliza el asiento manual: éste tiene su
 * propio vínculo y sus propias reglas de número.</p>
 *
 * <p>Paridad: el reemplazo borra las líneas del comprobante y las reinserta, como el legacy; el
 * cuadre se informa pero no se exige, porque el formulario heredado también permitía guardar un
 * asiento descuadrado.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AsientoSueldosService implements RegistrarAsientoSueldosUseCase,
        EliminarAsientoSueldosUseCase, ConsultarAsientoSueldosUseCase {

    private static final int COMPROBANTE_ASIENTO = 1;
    private static final String VINCULO = "Asiento de Sueldos";
    /**
     * Cabecera creada por la pantalla de asiento manual de tesorería sobre un asiento de sueldos
     * del legacy (que no creaba cabecera). Es compatible: el asiento se puede regenerar y la
     * cabecera pasa a tener el vínculo de sueldos.
     */
    private static final String VINCULO_MANUAL = "Registro de Asiento";

    private final AsientoSueldosGateway gateway;

    @Override
    @Transactional
    public AsientoSueldosResultado registrar(OffsetDateTime fecha, Integer numero, String vinculo,
            String concepto, List<AsientoSueldosLinea> lineas) {
        OffsetDateTime f = normalizar(fecha);
        String textoVinculo = textoVinculo(vinculo, f);
        String textoConcepto = concepto == null ? "" : concepto;
        List<AsientoSueldosLinea> validas = validarLineas(lineas);
        validarCuentas(validas);

        Integer orden = numero == null ? gateway.reservarOrdenContable(f) : numero;

        AsientoSueldosCabecera cabecera = cabecera(f, orden);
        if (cabecera != null && !esVinculoSueldos(cabecera.vinculo(), textoVinculo)) {
            throw new AsientoSueldosException(Codigo.ORDEN_AJENO,
                    "El asiento " + f.toLocalDate() + "/" + orden + " tiene otro vínculo ("
                            + cabecera.vinculo() + "); no se reemplaza");
        }

        eliminarLineasAsiento(f, orden);
        guardarCabecera(f, orden, textoVinculo, cabecera);

        List<AsientoSueldosMovimiento> movimientos = new ArrayList<>();
        int item = 0;
        for (AsientoSueldosLinea linea : validas) {
            String conceptoLinea = linea.concepto() == null || linea.concepto().isBlank()
                    ? textoConcepto
                    : linea.concepto();
            movimientos.add(gateway.createMovimiento(new AsientoSueldosMovimiento(
                    null,
                    f,
                    orden,
                    ++item,
                    linea.numeroCuenta(),
                    null,
                    linea.debita(),
                    COMPROBANTE_ASIENTO,
                    conceptoLinea,
                    linea.importe())));
        }

        if (numero != null) {
            gateway.registrarUsoOrdenContable(f, numero);
        }
        return resultado(f, orden, textoVinculo, movimientos);
    }

    @Override
    @Transactional
    public void eliminar(OffsetDateTime fecha, Integer orden) {
        OffsetDateTime f = normalizar(fecha);
        AsientoSueldosCabecera cabecera = cabecera(f, orden);
        if (cabecera != null && !esVinculoSueldos(cabecera.vinculo(), null)) {
            throw new AsientoSueldosException(Codigo.ORDEN_AJENO,
                    "El asiento " + f.toLocalDate() + "/" + orden + " no es un asiento de sueldos");
        }
        List<AsientoSueldosMovimiento> lineas = gateway.findMovimientosByAsiento(f, orden, 0, 2);
        if (lineas.isEmpty() && cabecera == null) {
            throw new AsientoSueldosException(Codigo.ASIENTO_INEXISTENTE,
                    "No existe el asiento " + f.toLocalDate() + "/" + orden);
        }
        eliminarLineasAsiento(f, orden);
        if (cabecera != null) {
            gateway.deleteCabecera(cabecera.asientoId());
        }
    }

    @Override
    public AsientoSueldosResultado consultar(OffsetDateTime fecha, Integer orden) {
        OffsetDateTime f = normalizar(fecha);
        AsientoSueldosCabecera cabecera = cabecera(f, orden);
        List<AsientoSueldosMovimiento> lineas = gateway.findMovimientosByAsiento(f, orden, 0, 2);
        if (lineas.isEmpty() && cabecera == null) {
            throw new AsientoSueldosException(Codigo.ASIENTO_INEXISTENTE,
                    "No existe el asiento " + f.toLocalDate() + "/" + orden);
        }
        String vinculo = cabecera == null ? null : cabecera.vinculo();
        return resultado(f, orden, vinculo, lineas);
    }

    private AsientoSueldosCabecera cabecera(OffsetDateTime fecha, Integer orden) {
        if (orden == null) {
            return null;
        }
        return gateway.findCabecera(fecha, orden).orElse(null);
    }

    private void eliminarLineasAsiento(OffsetDateTime fecha, Integer orden) {
        gateway.deleteLineasAsiento(fecha, orden, COMPROBANTE_ASIENTO)
                .ifPresent(mensaje -> {
                    throw new AsientoSueldosConflictoException(mensaje);
                });
    }

    private void guardarCabecera(OffsetDateTime fecha, Integer orden, String vinculo,
                                 AsientoSueldosCabecera existente) {
        if (existente == null) {
            gateway.createCabecera(fecha, orden, vinculo);
            return;
        }
        gateway.updateCabecera(existente.asientoId(), fecha, orden, vinculo, existente.fechaContra(),
                existente.ordenContra(), existente.trackId());
    }

    private void validarCuentas(List<AsientoSueldosLinea> lineas) {
        Set<BigDecimal> numeros = lineas.stream()
                .map(AsientoSueldosLinea::numeroCuenta)
                .collect(Collectors.toSet());
        Set<BigDecimal> existentes = gateway.findCuentasExistentes(new ArrayList<>(numeros));
        List<BigDecimal> faltantes = numeros.stream().filter(numero -> !existentes.contains(numero)).toList();
        if (!faltantes.isEmpty()) {
            throw new AsientoSueldosException(Codigo.CUENTA_INEXISTENTE,
                    "Cuentas inexistentes: " + faltantes.stream().map(BigDecimal::toPlainString)
                            .collect(Collectors.joining(", ")));
        }
    }

    private static List<AsientoSueldosLinea> validarLineas(List<AsientoSueldosLinea> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new AsientoSueldosException(Codigo.SIN_LINEAS, "El asiento no tiene líneas");
        }
        for (AsientoSueldosLinea linea : lineas) {
            if (linea.numeroCuenta() == null || linea.numeroCuenta().signum() <= 0) {
                throw new AsientoSueldosException(Codigo.LINEA_INVALIDA, "Hay una línea sin cuenta");
            }
            if (linea.debita() == null || (linea.debita() != 0 && linea.debita() != 1)) {
                throw new AsientoSueldosException(Codigo.LINEA_INVALIDA,
                        "La línea de la cuenta " + linea.numeroCuenta() + " no indica Debe/Haber");
            }
            if (linea.importe() == null || linea.importe().signum() <= 0) {
                throw new AsientoSueldosException(Codigo.LINEA_INVALIDA,
                        "El importe de la cuenta " + linea.numeroCuenta() + " debe ser mayor que cero");
            }
        }
        return lineas;
    }

    private static boolean esVinculoSueldos(String existente, String solicitado) {
        if (existente == null || existente.isBlank()) {
            return true;
        }
        if (existente.startsWith(VINCULO)) {
            return true;
        }
        // El legacy no creaba cabecera; si alguien la creó desde el asiento manual, es compatible.
        if (VINCULO_MANUAL.equals(existente)) {
            return true;
        }
        return Objects.equals(existente, solicitado);
    }

    private static String textoVinculo(String vinculo, OffsetDateTime fecha) {
        if (vinculo != null && !vinculo.isBlank()) {
            return vinculo;
        }
        return VINCULO + " " + String.format("%02d", fecha.getMonthValue()) + "/" + fecha.getYear();
    }

    private static OffsetDateTime normalizar(OffsetDateTime fecha) {
        if (fecha == null) {
            throw new AsientoSueldosException(Codigo.LINEA_INVALIDA, "Debe indicar la fecha contable");
        }
        return fecha.toLocalDate().atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    private static AsientoSueldosResultado resultado(OffsetDateTime fecha, Integer orden, String vinculo,
            List<AsientoSueldosMovimiento> movimientos) {
        BigDecimal debe = movimientos.stream()
                .filter(movimiento -> movimiento.debita() != null && movimiento.debita() == 1)
                .map(AsientoSueldosMovimiento::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal haber = movimientos.stream()
                .filter(movimiento -> movimiento.debita() == null || movimiento.debita() == 0)
                .map(AsientoSueldosMovimiento::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<AsientoSueldosLinea> lineas = movimientos.stream()
                .map(movimiento -> new AsientoSueldosLinea(movimiento.numeroCuenta(),
                        movimiento.nombreCuenta(), movimiento.debita(), movimiento.importe(),
                        movimiento.concepto()))
                .toList();
        return new AsientoSueldosResultado(fecha, orden, vinculo, debe, haber, debe.compareTo(haber) == 0, lineas);
    }
}
