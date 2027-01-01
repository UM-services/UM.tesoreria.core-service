package um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosCabecera;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosMovimiento;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.out.AsientoSueldosGateway;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AsientoSueldosGatewayAdapter implements AsientoSueldosGateway {

    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final DeleteAsientoUseCase deleteAsientoUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    private final GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContableUseCase;

    @Override
    public Optional<AsientoSueldosCabecera> findCabecera(OffsetDateTime fecha, Integer orden) {
        return asientoHeaderUseCase.find(fecha, orden)
                .map(header -> new AsientoSueldosCabecera(header.asientoId(), header.fecha(), header.orden(),
                        header.vinculo(), header.fechaContra(), header.ordenContra(), header.trackId()));
    }

    @Override
    public void createCabecera(OffsetDateTime fecha, Integer orden, String vinculo) {
        asientoHeaderUseCase.create(fecha, orden, vinculo, null);
    }

    @Override
    public void updateCabecera(Long asientoId, OffsetDateTime fecha, Integer orden, String vinculo,
                               OffsetDateTime fechaContra, Integer ordenContra, Long trackId) {
        asientoHeaderUseCase.update(asientoId, fecha, orden, vinculo, fechaContra, ordenContra, trackId);
    }

    @Override
    public void deleteCabecera(Long asientoId) {
        asientoHeaderUseCase.deleteById(asientoId);
    }

    @Override
    public Optional<String> deleteLineasAsiento(OffsetDateTime fecha, Integer orden, Integer comprobanteId) {
        return deleteAsientoUseCase.deleteAsientoComprobante(fecha, orden, comprobanteId);
    }

    @Override
    public List<AsientoSueldosMovimiento> findMovimientosByAsiento(OffsetDateTime fecha, Integer orden,
                                                                   Integer itemDesde, Integer debita) {
        return findAllByAsientoUseCase.findAllByAsiento(fecha, orden, itemDesde, debita).stream()
                .map(movimiento -> new AsientoSueldosMovimiento(
                        movimiento.getCuentaMovimientoId(),
                        movimiento.getFechaContable(),
                        movimiento.getOrdenContable(),
                        movimiento.getItem(),
                        movimiento.getNumeroCuenta(),
                        movimiento.getCuenta() == null ? null : movimiento.getCuenta().getNombre(),
                        movimiento.getDebita(),
                        movimiento.getComprobanteId(),
                        movimiento.getConcepto(),
                        movimiento.getImporte()))
                .toList();
    }

    @Override
    public AsientoSueldosMovimiento createMovimiento(AsientoSueldosMovimiento movimiento) {
        var saved = createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(
                movimiento.fechaContable(),
                movimiento.ordenContable(),
                movimiento.item(),
                movimiento.numeroCuenta(),
                movimiento.debita(),
                movimiento.comprobanteId(),
                movimiento.concepto(),
                movimiento.importe(),
                null,
                null,
                null,
                null,
                null,
                null,
                null);
        return new AsientoSueldosMovimiento(
                saved.getCuentaMovimientoId(),
                saved.getFechaContable(),
                saved.getOrdenContable(),
                saved.getItem(),
                saved.getNumeroCuenta(),
                saved.getCuenta() == null ? null : saved.getCuenta().getNombre(),
                saved.getDebita(),
                saved.getComprobanteId(),
                saved.getConcepto(),
                saved.getImporte());
    }

    @Override
    public Set<BigDecimal> findCuentasExistentes(List<BigDecimal> numerosCuenta) {
        return getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(numerosCuenta).stream()
                .map(cuenta -> cuenta.getNumeroCuenta())
                .collect(Collectors.toSet());
    }

    @Override
    public Integer reservarOrdenContable(OffsetDateTime fecha) {
        return reservarOrdenContableUseCase.reservar(fecha);
    }

    @Override
    public void registrarUsoOrdenContable(OffsetDateTime fecha, Integer orden) {
        reservarOrdenContableUseCase.registrarUso(fecha, orden);
    }
}
