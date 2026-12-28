package um.tesoreria.core.hexagonal.contable.contabilidad.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.AsientoContable;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.CuentaMovimientoData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EjercicioContable;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.SaldosCuenta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public interface ContabilidadUseCase {

    EjercicioContable verifyEjercicio(OffsetDateTime desde, OffsetDateTime hasta);

    List<BigDecimal> saldoInicial(BigDecimal cuenta, EjercicioContable ejercicio, OffsetDateTime desde);

    default List<BigDecimal> saldoInicial(BigDecimal cuenta, LocalDate fechaInicio, OffsetDateTime desde) {
        return saldoInicial(cuenta, EjercicioContable.builder().fechaInicio(fechaInicio).build(), desde);
    }

    List<BigDecimal> saldoPeriodo(BigDecimal numeroCuenta, OffsetDateTime desde, OffsetDateTime hasta, Byte apertura);

    Map<BigDecimal, SaldosCuenta> saldosPorCuenta(EjercicioContable ejercicio, OffsetDateTime desde,
                                                  OffsetDateTime hasta);

    default Map<BigDecimal, SaldosCuenta> saldosPorCuenta(LocalDate fechaInicio, OffsetDateTime desde,
                                                          OffsetDateTime hasta) {
        return saldosPorCuenta(EjercicioContable.builder().fechaInicio(fechaInicio).build(), desde, hasta);
    }

    AsientoContable nextAsiento(OffsetDateTime fechaContable, List<AsientoContable> asientos);

    Boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable);

    Boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer comprobanteId);

    Boolean deleteAsientoDesde(OffsetDateTime fechaContable, Integer ordenContable, Integer item);

    void contraAsiento(OffsetDateTime fechaContable, Integer ordenContable, AsientoContable asientoInternalContra);

    void saveAsiento(OffsetDateTime fechaContable, Integer ordenContable, Long proveedorMovimientoId, String vinculo,
                     List<CuentaMovimientoData> cuentaMovimientos);

    Boolean ajusteAsientoCosto(Long proveedorMovimientoIdFactura);

}
