package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.exception.CuentaMovimientoException;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.LineaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.SumaCuenta;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.*;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoEntregaGateway;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimientoAsiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoAsientoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CuentaMovimientoService {

    private final CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    private final UpdateCuentaMovimientoUseCase updateCuentaMovimientoUseCase;
    private final FindByCuentaMovimientoIdUseCase findByCuentaMovimientoIdUseCase;
    private final FindAllByNumeroCuentaUseCase findAllByNumeroCuentaUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final FindAllByNumeroCuentaAndFechaContableBetweenAndAperturaUseCase findAllByNumeroCuentaAndFechaContableBetweenAndAperturaUseCase;
    private final SumarPorCuentaUseCase sumarPorCuentaUseCase;
    private final FindLineasByFechaContableUseCase findLineasByFechaContableUseCase;
    private final CountByFechaContableUseCase countByFechaContableUseCase;
    private final FindLineasByAsientoUseCase findLineasByAsientoUseCase;
    private final FindLastByFechaUseCase findLastByFechaUseCase;
    private final DeleteByCuentaMovimientoIdUseCase deleteByCuentaMovimientoIdUseCase;
    private final DeleteAllByCuentaMovimientoIdInUseCase deleteAllByCuentaMovimientoIdInUseCase;
    private final DeleteAsientoUseCase deleteAsientoUseCase;
    private final CuentaMovimientoEntregaGateway entregaGateway;
    private final CuentaMovimientoAsientoRepository cuentaMovimientoAsientoRepository;

    public CuentaMovimiento createCuentaMovimiento(CuentaMovimiento cuentaMovimiento) {
        return createCuentaMovimientoUseCase.createCuentaMovimiento(cuentaMovimiento);
    }

    public CuentaMovimiento updateCuentaMovimiento(CuentaMovimiento newCuentaMovimiento, Long cuentaMovimientoId) {
        return updateCuentaMovimientoUseCase.updateCuentaMovimiento(newCuentaMovimiento, cuentaMovimientoId);
    }

    public CuentaMovimiento findByCuentaMovimientoId(Long cuentaMovimientoId) {
        return findByCuentaMovimientoIdUseCase.findByCuentaMovimientoId(cuentaMovimientoId)
                .orElseThrow(() -> new CuentaMovimientoException(cuentaMovimientoId));
    }

    public List<CuentaMovimiento> findAllByNumeroCuenta(BigDecimal numeroCuenta, Boolean onlyOne) {
        return findAllByNumeroCuentaUseCase.findAllByNumeroCuenta(numeroCuenta, onlyOne);
    }

    public List<CuentaMovimiento> findAllByAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer itemDesde, Integer debita) {
        return findAllByAsientoUseCase.findAllByAsiento(fechaContable, ordenContable, itemDesde, debita);
    }

    public List<CuentaMovimiento> findAllByNumeroCuentaAndFechaContableBetweenAndApertura(BigDecimal numeroCuenta, OffsetDateTime desde, OffsetDateTime hasta, Byte apertura) {
        return findAllByNumeroCuentaAndFechaContableBetweenAndAperturaUseCase.findAllByNumeroCuentaAndFechaContableBetweenAndApertura(numeroCuenta, desde, hasta, apertura);
    }

    public List<SumaCuenta> sumarPorCuenta(OffsetDateTime desde, OffsetDateTime hasta, Byte apertura) {
        return sumarPorCuentaUseCase.sumarPorCuenta(desde, hasta, apertura);
    }

    /** Líneas de todas las cuentas con {@code desde <= fechaContable < hasta}, sin relaciones, como mucho {@code limite}. */
    public List<LineaMovimiento> findLineasByFechaContable(OffsetDateTime desde, OffsetDateTime hasta, int limite) {
        return findLineasByFechaContableUseCase.findLineasByFechaContable(desde, hasta, limite);
    }

    public long countByFechaContable(OffsetDateTime desde, OffsetDateTime hasta) {
        return countByFechaContableUseCase.countByFechaContable(desde, hasta);
    }

    /** Líneas de un asiento con {@code desde <= fechaContable < hasta}, sin relaciones, ordenadas por ítem. */
    public List<LineaMovimiento> findLineasByAsiento(OffsetDateTime desde, OffsetDateTime hasta, Integer ordenContable) {
        return findLineasByAsientoUseCase.findLineasByAsiento(desde, hasta, ordenContable);
    }

    public CuentaMovimiento findLastByFecha(OffsetDateTime fechaContable) {
        log.debug("Processing CuentaMovimientoService.findLastByFecha -> {}", fechaContable);
        return findLastByFechaUseCase.findLastByFecha(fechaContable);
    }

    @Transactional
    public void deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
        deleteAsientoUseCase.deleteAsiento(fechaContable, ordenContable);
    }

    /** Borra sólo las líneas del comprobante; aborta si hay líneas ajenas. */
    @Transactional
    public void deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer comprobanteId) {
        deleteAsientoUseCase.deleteAsiento(fechaContable, ordenContable, comprobanteId);
    }

    @Transactional
    public void deleteByCuentaMovimientoId(Long cuentaMovimientoId) {
        deleteByCuentaMovimientoIdUseCase.deleteByCuentaMovimientoId(cuentaMovimientoId);
    }

    @Transactional
    public void deleteAllByCuentaMovimientoIdIn(List<Long> cuentaMovimientoIds) {
        log.debug("Processing deleteAllByCuentaMovimientoIdIn");
        deleteAllByCuentaMovimientoIdInUseCase.deleteAllByCuentaMovimientoIdIn(cuentaMovimientoIds);
    }

    private List<CuentaMovimientoAsiento> getCuentaMovimientoAsientos(List<String> asientos) {
        java.util.Comparator<CuentaMovimientoAsiento> comparator = java.util.Comparator
                .comparing(CuentaMovimientoAsiento::getFechaContable,
                        java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder()))
                .thenComparing(CuentaMovimientoAsiento::getOrdenContable,
                        java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder()))
                .thenComparing(CuentaMovimientoAsiento::getDebita,
                        java.util.Comparator.nullsFirst(java.util.Comparator.reverseOrder()))
                .thenComparing(CuentaMovimientoAsiento::getItem,
                        java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder()));
        return cuentaMovimientoAsientoRepository.findAllByAsientoIn(asientos).stream()
                .sorted(comparator).toList();
    }

    public List<CuentaMovimientoAsiento> findAllEntregaDetalleByProveedorMovimientoId(Long proveedorMovimientoId) throws tools.jackson.core.JacksonException {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        List<String> asientos = entregaGateway.findAllDetalleByProveedorMovimientoId(proveedorMovimientoId, false).stream()
                .map(e -> dateTimeFormatter.format(e.fechaContable()) + "." + e.ordenContable())
                .collect(Collectors.toList());
        return getCuentaMovimientoAsientos(asientos);
    }

    public List<CuentaMovimientoAsiento> findAllEntregaDetalleByProveedorMovimientoIds(List<Long> proveedorMovimientoIds) throws tools.jackson.core.JacksonException {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        List<String> asientos = entregaGateway.findAllDetalleByProveedorMovimientoIds(proveedorMovimientoIds, false).stream()
                .map(e -> dateTimeFormatter.format(e.fechaContable()) + "." + e.ordenContable())
                .collect(Collectors.toList());
        return getCuentaMovimientoAsientos(asientos);
    }
}