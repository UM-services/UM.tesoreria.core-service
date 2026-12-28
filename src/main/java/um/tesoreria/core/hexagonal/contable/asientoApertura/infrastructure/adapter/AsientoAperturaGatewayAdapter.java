package um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.CuentaApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.EjercicioApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.MovimientoApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.ports.out.AsientoAperturaGateway;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AsientoAperturaGatewayAdapter implements AsientoAperturaGateway {

    private final GetEjercicioByIdUseCase getEjercicioByIdUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;

    @Override
    public Optional<EjercicioApertura> findEjercicio(Integer ejercicioId) {
        return getEjercicioByIdUseCase.getEjercicioById(ejercicioId)
                .map(ejercicio -> EjercicioApertura.builder()
                        .fechaInicio(ejercicio.getFechaInicio())
                        .fechaFinal(ejercicio.getFechaFinal())
                        .bloqueado(ejercicio.getBloqueado())
                        .nombre(ejercicio.getNombre())
                        .build());
    }

    @Override
    public List<MovimientoApertura> findMovimientos(OffsetDateTime fechaContable, Integer ordenContable,
                                                    Integer itemDesde, Integer debita) {
        return findAllByAsientoUseCase.findAllByAsiento(fechaContable, ordenContable, itemDesde, debita).stream()
                .map(movimiento -> toMovimiento(movimiento.getNumeroCuenta(), movimiento.getDebita(),
                        movimiento.getImporte(),
                        movimiento.getCuenta() == null ? null : movimiento.getCuenta().getNombre()))
                .toList();
    }

    @Override
    public List<CuentaApertura> findCuentas(List<BigDecimal> numerosCuenta) {
        if (numerosCuenta == null || numerosCuenta.isEmpty()) {
            return List.of();
        }
        return getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(numerosCuenta).stream()
                .map(cuenta -> new CuentaApertura(cuenta.getNumeroCuenta(),
                        cuenta.getNombre() == null ? "" : cuenta.getNombre()))
                .toList();
    }

    @Override
    public Integer reservarOrden(OffsetDateTime fecha) {
        return reservarOrdenContableUseCase.reservar(fecha);
    }

    @Override
    public void crearCabecera(OffsetDateTime fecha, Integer orden, String vinculo) {
        asientoHeaderUseCase.create(fecha, orden, vinculo, null);
    }

    @Override
    public MovimientoApertura crearLinea(OffsetDateTime fecha, Integer orden, Integer item, BigDecimal numeroCuenta,
                                         Byte debita, String concepto, BigDecimal importe) {
        var movimiento = createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(fecha, orden, item,
                numeroCuenta, debita, 1, concepto, importe, null, null, null, null, null, null, null);
        return toMovimiento(movimiento.getNumeroCuenta(), movimiento.getDebita(), movimiento.getImporte(),
                movimiento.getCuenta() == null ? null : movimiento.getCuenta().getNombre());
    }

    private MovimientoApertura toMovimiento(BigDecimal numeroCuenta, Byte debita, BigDecimal importe,
                                            String cuentaNombre) {
        return MovimientoApertura.builder()
                .numeroCuenta(numeroCuenta)
                .debita(debita)
                .importe(importe)
                .cuentaNombre(cuentaNombre)
                .build();
    }
}
