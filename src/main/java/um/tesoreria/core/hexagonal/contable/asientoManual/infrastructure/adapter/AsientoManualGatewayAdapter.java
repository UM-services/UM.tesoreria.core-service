package um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.CabeceraManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.CuentaManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.EjercicioManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.MovimientoManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.ports.out.AsientoManualGateway;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByFechaUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AsientoManualGatewayAdapter implements AsientoManualGateway {

    private final GetEjercicioByFechaUseCase getEjercicioByFechaUseCase;
    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;
    private final CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    private final DeleteAsientoUseCase deleteAsientoUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContableUseCase;

    @Override
    public Optional<EjercicioManual> findEjercicioByFecha(LocalDate fecha) {
        return getEjercicioByFechaUseCase.getEjercicioByFecha(fecha)
                .map(ejercicio -> new EjercicioManual(ejercicio.getBloqueado()));
    }

    @Override
    public Optional<CabeceraManual> findCabecera(OffsetDateTime fecha, Integer orden) {
        return asientoHeaderUseCase.find(fecha, orden)
                .map(cabecera -> new CabeceraManual(cabecera.asientoId(), cabecera.vinculo()));
    }

    @Override
    public void crearCabecera(OffsetDateTime fecha, Integer orden, String vinculo) {
        asientoHeaderUseCase.create(fecha, orden, vinculo, null);
    }

    @Override
    public void eliminarCabecera(Long asientoId) {
        asientoHeaderUseCase.deleteById(asientoId);
    }

    @Override
    public List<MovimientoManual> findMovimientos(OffsetDateTime fecha, Integer orden, Integer itemDesde,
                                                  Integer debita) {
        return findAllByAsientoUseCase.findAllByAsiento(fecha, orden, itemDesde, debita).stream()
                .map(movimiento -> MovimientoManual.builder()
                        .numeroCuenta(movimiento.getNumeroCuenta())
                        .debita(movimiento.getDebita())
                        .importe(movimiento.getImporte())
                        .comprobanteId(movimiento.getComprobanteId())
                        .cuentaNombre(movimiento.getCuenta() == null ? null : movimiento.getCuenta().getNombre())
                        .build())
                .toList();
    }

    @Override
    public List<CuentaManual> findCuentas(List<BigDecimal> numerosCuenta) {
        if (numerosCuenta == null || numerosCuenta.isEmpty()) {
            return List.of();
        }
        return getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(numerosCuenta).stream()
                .map(cuenta -> new CuentaManual(cuenta.getNumeroCuenta(),
                        cuenta.getNombre() == null ? "" : cuenta.getNombre()))
                .toList();
    }

    @Override
    public MovimientoManual crearLinea(OffsetDateTime fecha, Integer orden, Integer item, BigDecimal numeroCuenta,
                                       Byte debita, String concepto, BigDecimal importe) {
        var movimiento = createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(fecha, orden, item,
                numeroCuenta, debita, 1, concepto, importe, null, null, null, null, null, null, null);
        return MovimientoManual.builder()
                .numeroCuenta(movimiento.getNumeroCuenta())
                .debita(movimiento.getDebita())
                .importe(movimiento.getImporte())
                .comprobanteId(movimiento.getComprobanteId())
                .cuentaNombre(movimiento.getCuenta() == null ? null : movimiento.getCuenta().getNombre())
                .build();
    }

    @Override
    public Optional<String> eliminarLineas(OffsetDateTime fecha, Integer orden, Integer comprobanteId) {
        return deleteAsientoUseCase.deleteAsientoComprobante(fecha, orden, comprobanteId);
    }

    @Override
    public Integer reservarOrden(OffsetDateTime fecha) {
        return reservarOrdenContableUseCase.reservar(fecha);
    }

    @Override
    public void registrarUso(OffsetDateTime fecha, Integer orden) {
        reservarOrdenContableUseCase.registrarUso(fecha, orden);
    }
}
