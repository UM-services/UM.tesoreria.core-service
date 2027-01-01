package um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.CuentaCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.EjercicioCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.SaldoCuenta;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.VarianteCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.ports.out.AsientoCierreGateway;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasImputablesUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.SumarPorCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AsientoCierreGatewayAdapter implements AsientoCierreGateway {

    private static final BigDecimal RESULTADO_DESDE = new BigDecimal(30000000000L);
    private static final BigDecimal RESULTADO_HASTA = new BigDecimal(49999999999L);
    private static final BigDecimal ACTIVO_PASIVO_DESDE = new BigDecimal(10000000000L);
    private static final BigDecimal ACTIVO_PASIVO_HASTA = new BigDecimal(29999999999L);

    private final GetEjercicioByIdUseCase getEjercicioByIdUseCase;
    private final GetCuentasImputablesUseCase getCuentasImputablesUseCase;
    private final SumarPorCuentaUseCase sumarPorCuentaUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;

    @Override
    public Optional<EjercicioCierre> findEjercicio(Integer ejercicioId) {
        return getEjercicioByIdUseCase.getEjercicioById(ejercicioId)
                .map(ejercicio -> EjercicioCierre.builder()
                        .fechaInicio(ejercicio.getFechaInicio())
                        .fechaFinal(ejercicio.getFechaFinal())
                        .bloqueado(ejercicio.getBloqueado())
                        .build());
    }

    @Override
    public List<CuentaCierre> findCuentasCierre(VarianteCierre variante) {
        BigDecimal desde = variante == VarianteCierre.RESULTADO ? RESULTADO_DESDE : ACTIVO_PASIVO_DESDE;
        BigDecimal hasta = variante == VarianteCierre.RESULTADO ? RESULTADO_HASTA : ACTIVO_PASIVO_HASTA;
        return getCuentasImputablesUseCase.getCuentasImputables().stream()
                .filter(cuenta -> cuenta.getNumeroCuenta() != null)
                .filter(cuenta -> cuenta.getNumeroCuenta().compareTo(desde) >= 0
                        && cuenta.getNumeroCuenta().compareTo(hasta) <= 0)
                .map(cuenta -> new CuentaCierre(cuenta.getNumeroCuenta(), cuenta.getNombre()))
                .toList();
    }

    @Override
    public List<SaldoCuenta> sumarPorCuenta(OffsetDateTime desde, OffsetDateTime hasta, Byte apertura) {
        return sumarPorCuentaUseCase.sumarPorCuenta(desde, hasta, apertura).stream()
                .map(suma -> new SaldoCuenta(suma.numeroCuenta(), suma.debitos(), suma.creditos()))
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
    public void crearLinea(OffsetDateTime fecha, Integer orden, Integer item, BigDecimal numeroCuenta,
                           Byte debita, String concepto, BigDecimal importe) {
        createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(fecha, orden, item, numeroCuenta, debita,
                1, concepto, importe, null, null, null, null, null, null, null);
    }
}
